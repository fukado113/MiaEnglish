#!/usr/bin/env python3
"""
Slices the two 2x2 MiA character & MiA-Bear duo sprite sheets into 8 clean 512x512
transparent WebP images in app/src/main/assets/mia/.
"""
from collections import deque
from pathlib import Path
import numpy as np
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
OUT_DIR = ROOT / "app" / "src" / "main" / "assets" / "mia"

SHEET_1 = Path("/home/antigravity/.gemini/jetski/brain/v1/default/jetski_remote_agents_3p_devbox/cffa440a-10d6-4a5c-97cb-00e94ce2f045/mia_poses_sheet_1_1797234083927.jpg")
SHEET_2 = Path("/home/antigravity/.gemini/jetski/brain/v1/default/jetski_remote_agents_3p_devbox/cffa440a-10d6-4a5c-97cb-00e94ce2f045/mia_bear_duo_sheet_2_1797234091926.jpg")

JOBS = [
    (SHEET_1, 0, 0, "mia_wave"),
    (SHEET_1, 0, 1, "mia_celebrate"),
    (SHEET_1, 1, 0, "mia_think"),
    (SHEET_1, 1, 1, "mia_sing"),
    (SHEET_2, 0, 0, "mia_hug_bear"),
    (SHEET_2, 0, 1, "mia_highfive_bear"),
    (SHEET_2, 1, 0, "mia_read_bear"),
    (SHEET_2, 1, 1, "mia_sleep_bear"),
]


def flood_fill_bg(rgba: np.ndarray, threshold: int = 238) -> np.ndarray:
    h, w, _ = rgba.shape
    r, g, b = rgba[:, :, 0].astype(int), rgba[:, :, 1].astype(int), rgba[:, :, 2].astype(int)
    is_white = (r >= threshold) & (g >= threshold) & (b >= threshold) & (np.abs(r - g) < 18) & (np.abs(g - b) < 18)

    visited = np.zeros((h, w), dtype=bool)
    q = deque()
    for x in range(w):
        if is_white[0, x]:
            visited[0, x] = True
            q.append((0, x))
        if is_white[h - 1, x]:
            visited[h - 1, x] = True
            q.append((h - 1, x))
    for y in range(h):
        if is_white[y, 0]:
            visited[y, 0] = True
            q.append((y, 0))
        if is_white[y, w - 1]:
            visited[y, w - 1] = True
            q.append((y, w - 1))

    while q:
        cy, cx = q.popleft()
        for ny, nx in ((cy - 1, cx), (cy + 1, cx), (cy, cx - 1), (cy, cx + 1)):
            if 0 <= ny < h and 0 <= nx < w and not visited[ny, nx] and is_white[ny, nx]:
                visited[ny, nx] = True
                q.append((ny, nx))

    out = rgba.copy()
    out[visited, 3] = 0

    near_bg = np.zeros((h, w), dtype=bool)
    near_bg[1:, :] |= visited[:-1, :]
    near_bg[:-1, :] |= visited[1:, :]
    near_bg[:, 1:] |= visited[:, :-1]
    near_bg[:, :-1] |= visited[:, 1:]
    fringe = near_bg & (~visited) & (r >= 210) & (g >= 210) & (b >= 210)
    out[fringe, 3] = (out[fringe, 3] * 0.35).astype(np.uint8)
    return out


def center_to_canvas(im: Image.Image, canvas_size: int = 512, padding: int = 18) -> Image.Image:
    bbox = im.getbbox()
    if not bbox:
        return Image.new("RGBA", (canvas_size, canvas_size), (0, 0, 0, 0))
    cropped = im.crop(bbox)
    cw, ch = cropped.size
    max_dim = canvas_size - 2 * padding
    scale = min(max_dim / cw, max_dim / ch)
    nw, nh = max(1, int(cw * scale)), max(1, int(ch * scale))
    resized = cropped.resize((nw, nh), Image.Resampling.LANCZOS)
    canvas = Image.new("RGBA", (canvas_size, canvas_size), (0, 0, 0, 0))
    ox = (canvas_size - nw) // 2
    oy = (canvas_size - nh) // 2
    canvas.paste(resized, (ox, oy), resized)
    return canvas


def main() -> None:
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    cache = {}
    for sheet_path, row, col, name in JOBS:
        if sheet_path not in cache:
            cache[sheet_path] = Image.open(sheet_path).convert("RGBA")
        sheet = cache[sheet_path]
        sw, sh = sheet.size
        cw, ch = sw // 2, sh // 2
        cell = sheet.crop((col * cw, row * ch, (col + 1) * cw, (row + 1) * ch))
        rgba = flood_fill_bg(np.array(cell), threshold=236)
        clean = center_to_canvas(Image.fromarray(rgba), canvas_size=512, padding=18)
        out_path = OUT_DIR / f"{name}.webp"
        clean.save(out_path, format="WEBP", quality=92, method=6)
        print(f"Saved {out_path.name} ({out_path.stat().st_size // 1024} KB)")


if __name__ == "__main__":
    main()
