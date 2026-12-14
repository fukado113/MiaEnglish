#!/usr/bin/env python3
"""
Downloads crisp 512px open-source Google Noto Color Emoji / 3D-style illustration PNGs
for all 200 vocabulary items + 20 topic icons and converts them to compact WebP
in app/src/main/assets/images/<id>.webp for instant 0ms offline chibi/cartoon display.
"""
import asyncio
import json
import subprocess
import tempfile
from pathlib import Path
import urllib.request

ROOT = Path(__file__).resolve().parent.parent
ASSETS = ROOT / "app" / "src" / "main" / "assets"
LESSONS_JSON = ASSETS / "lessons.json"
IMAGES_DIR = ASSETS / "images"


def emoji_to_codepoints(emoji: str) -> str:
    # Strip variation selector fe0f for Noto filename matching
    cps = [f"{ord(c):x}" for c in emoji if ord(c) != 0xFE0F]
    return "_".join(cps)


def download_and_convert(item_id: str, emoji: str, tmp_dir: Path) -> bool:
    out_webp = IMAGES_DIR / f"{item_id}.webp"
    if out_webp.exists() and out_webp.stat().st_size > 300:
        return True

    cp_no_fe0f = emoji_to_codepoints(emoji)
    cp_full = "_".join(f"{ord(c):x}" for c in emoji)

    urls = [
        f"https://raw.githubusercontent.com/googlefonts/noto-emoji/main/png/512/emoji_u{cp_no_fe0f}.png",
        f"https://raw.githubusercontent.com/googlefonts/noto-emoji/main/png/512/emoji_u{cp_full}.png",
        f"https://cdn.jsdelivr.net/gh/twitter/twemoji@14.0.2/assets/72x72/{cp_no_fe0f.replace('_', '-')}.png",
    ]

    png_path = tmp_dir / f"{item_id}.png"
    for url in urls:
        try:
            req = urllib.request.Request(url, headers={"User-Agent": "MiaEnglish/2.0"})
            with urllib.request.urlopen(req, timeout=10) as resp:
                if resp.status == 200:
                    png_path.write_bytes(resp.read())
                    break
        except Exception:
            continue

    if not png_path.exists():
        return False

    cmd = [
        "ffmpeg", "-y", "-loglevel", "error",
        "-i", str(png_path),
        "-vf", "scale=256:256:flags=lanczos",
        "-c:v", "libwebp",
        "-quality", "88",
        str(out_webp),
    ]
    subprocess.run(cmd, check=True)
    png_path.unlink(missing_ok=True)
    return True


def main() -> None:
    IMAGES_DIR.mkdir(parents=True, exist_ok=True)
    with open(LESSONS_JSON, "r", encoding="utf-8") as f:
        data = json.load(f)

    targets = [(t["id"], t["iconEmoji"]) for t in data["topics"]] + [
        (i["id"], i["iconEmoji"]) for i in data["items"]
    ]

    ok = 0
    missing = []
    with tempfile.TemporaryDirectory() as tmp:
        tmp_dir = Path(tmp)
        for item_id, emoji in targets:
            if download_and_convert(item_id, emoji, tmp_dir):
                ok += 1
            else:
                missing.append((item_id, emoji))

    print(f"Downloaded & converted {ok}/{len(targets)} crisp illustration WebPs.")
    if missing:
        print(f"Missing ({len(missing)}): {missing[:10]}")


if __name__ == "__main__":
    main()
