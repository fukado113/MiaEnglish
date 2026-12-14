#!/usr/bin/env python3
"""
Generate all offline OGG (Opus 32kbps, Mono, 24kHz) audio assets for MiA's Sunny English v2.0.
Includes:
- 40+ warm Vietnamese dialogues for 4-5yo (20 praises, 10 gentle try-agains, 10 Bear taps, 8 transitions, 3 bridges)
- 4 slower, clearer English lead-in phrases + 200 vocabulary words + 200 example sentences
- Gentle music-box BGM loop (audio/bgm/sunny_loop.ogg) + 4 SFX chimes
"""

import asyncio
import json
import math
import struct
import subprocess
import tempfile
import wave
from pathlib import Path

import edge_tts

from vieneu import Vieneu

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "app" / "src" / "main" / "assets"
LESSONS_JSON = ASSETS / "lessons.json"
AUDIO_EN = ASSETS / "audio" / "en"
AUDIO_VI = ASSETS / "audio" / "vi"
AUDIO_SFX = ASSETS / "audio" / "sfx"
AUDIO_BGM = ASSETS / "audio" / "bgm"

VIENEU_VOICE = "Ngọc Linh"

EN_VOICE = "en-US-AnaNeural"
EN_RATE = "-24%"
EN_SENTENCE_RATE = "-15%"

VI_SCRIPTS = {
    # Welcome
    "vi_welcome_1.ogg": "Oa, chào Mi A yêu dấu nhé!",
    "vi_welcome_2.ogg": "Hôm nay, mình cùng chơi tiếng Anh với bạn Gấu nha.",
    # Goodbye / Sleep (3 beats)
    "vi_bye_1.ogg": "Tạm biệt Mi A yêu dấu nhé.",
    "vi_bye_2.ogg": "Hôm nay, con học rất là ngoan và giỏi luôn đó.",
    "vi_bye_3.ogg": "Bây giờ, mình cùng nghỉ mắt, hẹn gặp lại vào ngày mai nha!",
    # Praise WITHOUT name (12 phrases - warm, natural pacing)
    "vi_praise_1.ogg": "Oa, giỏi quá đi mất thôi!",
    "vi_praise_2.ogg": "Đúng rồi nè! Con làm tốt lắm nha.",
    "vi_praise_3.ogg": "Ồ, tuyệt vời luôn nè! Con giỏi thật đấy.",
    "vi_praise_4.ogg": "[cười] Hoan hô, chính xác luôn rồi!",
    "vi_praise_5.ogg": "Oa, xuất sắc quá đi mất!",
    "vi_praise_6.ogg": "Ồ, con tìm nhanh và chính xác thật đấy!",
    "vi_praise_7.ogg": "Chà, ba mẹ mà thấy, là tự hào về con lắm luôn đó!",
    "vi_praise_8.ogg": "Con học giỏi thế này, ba mẹ yêu con lắm nha!",
    "vi_praise_9.ogg": "[cười] Chính xác rồi! Bạn Gấu vỗ tay khen con nè!",
    "vi_praise_10.ogg": "Ồ, con thông minh quá đi mất thôi!",
    "vi_praise_11.ogg": "Đúng rồi nè! Thưởng cho con một ngôi sao lấp lánh nha.",
    "vi_praise_12.ogg": "Cứ thế phát huy nhé, ba mẹ sẽ vui và tự hào lắm đấy!",
    # Praise WITH name (8 phrases - controlled by NameFrequencyGuard)
    "vi_praise_name_1.ogg": "[cười] Oa, Mi A giỏi quá đi mất!",
    "vi_praise_name_2.ogg": "Hoan hô Mi A nhé! Con làm đúng rồi nè.",
    "vi_praise_name_3.ogg": "Ồ, Mi A của ba mẹ thông minh quá đi!",
    "vi_praise_name_4.ogg": "Mi A học giỏi thế này, ba mẹ tự hào lắm luôn đó!",
    "vi_praise_name_5.ogg": "Ôi, ba mẹ yêu Mi A nhiều lắm! Con cố gắng học, giỏi quá đi thôi.",
    "vi_praise_name_6.ogg": "Mi A ơi, bạn Gấu thích học tiếng Anh cùng con lắm!",
    "vi_praise_name_7.ogg": "Mi A giỏi thật đấy! Ba mẹ chắc chắn rất tự hào về con.",
    "vi_praise_name_8.ogg": "[cười] Ôi, Mi A tìm đúng rồi, siêu quá đi mất!",
    # Transition leads (8 phrases - NO name, clear pause)
    "vi_next_1.ogg": "Nào, mình làm câu tiếp theo nhé.",
    "vi_next_2.ogg": "Bây giờ, mình sang câu mới nào.",
    "vi_next_3.ogg": "Thử thêm một hình nữa nha con.",
    "vi_next_4.ogg": "Con nghe kỹ câu tiếp theo nhé.",
    "vi_next_5.ogg": "Mình cùng khám phá hình tiếp theo nha.",
    "vi_next_6.ogg": "Để xem, câu này có làm khó được con không nhé!",
    "vi_next_7.ogg": "Con sẵn sàng chưa nào? Câu mới đây!",
    "vi_next_8.ogg": "Nào, mình cùng chơi tiếp nha!",
    # Vietnamese find-bridges before English lead-in (3 phrases)
    "vi_find_bridge_1.ogg": "Nào, con hãy tìm hình.",
    "vi_find_bridge_2.ogg": "Đố con biết, đâu là.",
    "vi_find_bridge_3.ogg": "Mình cùng tìm nhé.",
    # Gentle Try again (10 phrases - warm, never harsh)
    "vi_try_1.ogg": "Ưm, chưa đúng rồi nè. Không sao đâu, mình nghe lại nhé.",
    "vi_try_2.ogg": "Ồ, suýt nữa là đúng rồi đó! Con thử lại nha.",
    "vi_try_3.ogg": "Gần đúng rồi nè, mình nghe lại một chút nha con.",
    "vi_try_4.ogg": "Không sao đâu, con nghe lại cùng bạn Gấu nhé.",
    "vi_try_5.ogg": "Con cố gắng lắm rồi! Mình thử lại một lần nữa nha.",
    "vi_try_6.ogg": "Á à, nhầm một xíu thôi, con chọn lại nhé!",
    "vi_try_7.ogg": "Bạn Gấu tin con làm được mà, con nghe kỹ lại nha!",
    "vi_try_8.ogg": "Chậm lại một chút, rồi nghe lại cùng bạn Gấu nhé.",
    "vi_try_9.ogg": "Con ngoan lắm, mình cùng nghe lại từ này nha.",
    "vi_try_10.ogg": "Không sao hết, ba mẹ vẫn khen con, vì con chịu khó thử nè!",
    # Effort star
    "vi_effort_star.ogg": "Con cố gắng tốt lắm! Bạn Gấu tặng con một ngôi sao cố gắng nhé.",
    # Sunny Bear taps (10 rotating phrases)
    "vi_bear_1.ogg": "[cười] Hi hi, nhột quá đi mất thôi!",
    "vi_bear_2.ogg": "Bạn Gấu thích học tiếng Anh cùng con lắm đó!",
    "vi_bear_3.ogg": "Con chạm vào từng hình, để nghe tiếng Anh nhé.",
    "vi_bear_4.ogg": "Mi A ơi, hôm nay con ngoan quá đi!",
    "vi_bear_5.ogg": "Cố lên nhé, bạn Gấu luôn cổ vũ cho con ở đây nè!",
    "vi_bear_6.ogg": "Mình cùng sưu tập thật nhiều ngôi sao lấp lánh nha!",
    "vi_bear_7.ogg": "Con học chăm thế này, ba mẹ thương con nhất trên đời luôn!",
    "vi_bear_8.ogg": "Mỗi ngày học một chút, Mi A sẽ nói tiếng Anh siêu giỏi luôn đó!",
    "vi_bear_9.ogg": "[cười] Bạn Gấu lúc nào cũng ở đây chơi cùng con nè!",
    "vi_bear_10.ogg": "Mình cùng trồng thật nhiều bông hoa xinh trong vườn nha!",
    # Speak mode prompts
    "vi_speak_prompt.ogg": "Con bấm nút micro, rồi đọc to cùng bạn Gấu nhé!",
    "vi_speak_try_1.ogg": "Ưm, gần đúng rồi đó! Con nghe lại, rồi đọc chậm theo nhé.",
    "vi_speak_sample_seq.ogg": "Đây là giọng mẫu để ba mẹ kiểm tra nhịp ngắt câu.",
}

EN_LEADS = {
    "en_lead_can_you_find.ogg": "Can you find",
    "en_lead_lets_find.ogg": "Let's find",
    "en_lead_where_is_the.ogg": "Where is the",
    "en_lead_touch_the.ogg": "Touch the",
}


def convert_to_ogg(input_path: Path, output_path: Path, bitrate: str = "32k", tempo: float = 1.0) -> None:
    output_path.parent.mkdir(parents=True, exist_ok=True)
    cmd = [
        "ffmpeg", "-y", "-loglevel", "error",
        "-i", str(input_path),
    ]
    if abs(tempo - 1.0) > 0.01:
        cmd += ["-filter:a", f"atempo={tempo:.2f}"]
    cmd += [
        "-c:a", "libopus",
        "-b:a", bitrate,
        "-ac", "1",
        "-ar", "24000",
        str(output_path),
    ]
    subprocess.run(cmd, check=True)


def synth_vieneu_all(tmp_dir: Path) -> None:
    pending = [
        (fname, text)
        for fname, text in VI_SCRIPTS.items()
        if not (AUDIO_VI / fname).exists() or (AUDIO_VI / fname).stat().st_size <= 200
    ]
    if not pending:
        print("All Vietnamese VieNeu-TTS files already present.")
        return

    print(f"Synthesizing {len(pending)} Vietnamese files with VieNeu-TTS ({VIENEU_VOICE}, atempo=0.90)...")
    vieneu = Vieneu()
    for fname, text in pending:
        out_ogg = AUDIO_VI / fname
        wav_path = tmp_dir / f"{out_ogg.stem}.wav"
        audio = vieneu.infer(text, voice=VIENEU_VOICE, temperature=0.72)
        vieneu.save(audio, str(wav_path))
        convert_to_ogg(wav_path, out_ogg, bitrate="40k", tempo=0.90)
        wav_path.unlink(missing_ok=True)
    print("VieNeu-TTS Vietnamese synthesis complete!")


async def synth_one_edge(sem: asyncio.Semaphore, text: str, voice: str, rate: str, out_ogg: Path, tmp_dir: Path) -> None:
    if out_ogg.exists() and out_ogg.stat().st_size > 200:
        return
    async with sem:
        mp3_path = tmp_dir / (out_ogg.stem + ".mp3")
        for attempt in range(3):
            try:
                communicate = edge_tts.Communicate(text=text, voice=voice, rate=rate)
                await communicate.save(str(mp3_path))
                convert_to_ogg(mp3_path, out_ogg)
                mp3_path.unlink(missing_ok=True)
                return
            except Exception as e:
                if attempt == 2:
                    raise RuntimeError(f"Failed TTS for {out_ogg.name}: {e}") from e
                await asyncio.sleep(1.0 + attempt)


def write_synth_wav(path: Path, notes: list[tuple[float, float, float]], sample_rate: int = 24000) -> None:
    samples = []
    for freq, dur_sec, amp in notes:
        n = int(sample_rate * dur_sec)
        for i in range(n):
            t = i / sample_rate
            env = math.sin(math.pi * min(1.0, t / 0.02)) * math.exp(-3.2 * t / dur_sec)
            val = amp * env * (0.82 * math.sin(2 * math.pi * freq * t) + 0.18 * math.sin(4 * math.pi * freq * t))
            samples.append(max(-32767, min(32767, int(val * 32767))))
    with wave.open(str(path), "w") as wf:
        wf.setnchannels(1)
        wf.setsampwidth(2)
        wf.setframerate(sample_rate)
        wf.writeframes(struct.pack("<" + "h" * len(samples), *samples))


def generate_sfx_and_bgm(tmp_dir: Path) -> None:
    AUDIO_SFX.mkdir(parents=True, exist_ok=True)
    AUDIO_BGM.mkdir(parents=True, exist_ok=True)

    sfx_defs = {
        "pop.ogg": [(660.0, 0.06, 0.35), (880.0, 0.07, 0.25)],
        "chime.ogg": [(523.25, 0.12, 0.35), (659.25, 0.12, 0.35), (783.99, 0.15, 0.35), (1046.5, 0.30, 0.40)],
        "gentle.ogg": [(440.0, 0.16, 0.28), (523.25, 0.22, 0.25)],
        "lullaby.ogg": [(523.25, 0.35, 0.22), (440.0, 0.35, 0.22), (392.0, 0.45, 0.22), (329.63, 0.60, 0.20)],
    }
    for name, notes in sfx_defs.items():
        out_ogg = AUDIO_SFX / name
        if out_ogg.exists() and out_ogg.stat().st_size > 200:
            continue
        wav_path = tmp_dir / f"{name}.wav"
        write_synth_wav(wav_path, notes)
        convert_to_ogg(wav_path, out_ogg)
        wav_path.unlink(missing_ok=True)

    bgm_out = AUDIO_BGM / "sunny_loop.ogg"
    if not bgm_out.exists() or bgm_out.stat().st_size < 1000:
        # Gentle music-box C - G - Am - F arpeggio loop (~12 seconds)
        chords = [
            [261.63, 329.63, 392.00, 523.25, 392.00, 329.63],  # C
            [196.00, 293.66, 392.00, 493.88, 392.00, 293.66],  # G
            [220.00, 261.63, 329.63, 440.00, 329.63, 261.63],  # Am
            [174.61, 261.63, 349.23, 440.00, 349.23, 261.63],  # F
        ]
        bgm_notes = []
        for _ in range(2):
            for chord in chords:
                for f in chord:
                    bgm_notes.append((f, 0.38, 0.16))
        wav_bgm = tmp_dir / "sunny_loop.wav"
        write_synth_wav(wav_bgm, bgm_notes)
        convert_to_ogg(wav_bgm, bgm_out, bitrate="48k")
        wav_bgm.unlink(missing_ok=True)


async def main() -> None:
    with open(LESSONS_JSON, "r", encoding="utf-8") as f:
        data = json.load(f)

    items = data["items"]
    print(f"Loaded {len(items)} vocabulary items.")

    sem = asyncio.Semaphore(6)
    with tempfile.TemporaryDirectory() as tmp:
        tmp_dir = Path(tmp)
        generate_sfx_and_bgm(tmp_dir)
        print("SFX and BGM generated.")

        synth_vieneu_all(tmp_dir)

        tasks = []
        for fname, text in EN_LEADS.items():
            tasks.append(synth_one_edge(sem, text, EN_VOICE, EN_RATE, AUDIO_EN / fname, tmp_dir))

        for item in items:
            item_id = item["id"]
            tasks.append(synth_one_edge(sem, item["en"], EN_VOICE, EN_RATE, AUDIO_EN / f"{item_id}.ogg", tmp_dir))
            tasks.append(synth_one_edge(sem, item["sentence"], EN_VOICE, EN_SENTENCE_RATE, AUDIO_EN / f"{item_id}_sent.ogg", tmp_dir))

        print(f"Synthesizing {len(tasks)} English TTS audio files (skipping existing)...")
        await asyncio.gather(*tasks)
        print("All audio files generated successfully!")


if __name__ == "__main__":
    asyncio.run(main())
