#!/usr/bin/env python3
"""
Processes the 6-pose storybook bear character sheet into clean 512x512 transparent WebP
sprites in app/src/main/assets/bear/ + a pixel-aligned blinking frame (bear_idle_blink.webp).

Steps per cell:
1. Flood-fill from outer border to remove pure/near-white background while preserving
   inner whites (book pages, pillow, A+ paper, nightcap).
2. Remove detached English speech bubbles (top-right area of each cell) using connected
   components analysis so they never clash with the app's Vietnamese speech bubbles.
3. Anti-alias / feather border alpha slightly for smooth edges on pastel backgrounds.
4. Autocrop and center inside a uniform 512x512 transparent canvas.
5. Generate bear_idle_blink.webp by sampling exact surrounding fur color over the two eyes
   and drawing curved closed eyelids in the exact dark brown ink color.
"""
from collections import deque
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
SRC_IMAGE = Path("/home/antigravity/upload/727cad6a-98e7-4c22-ab12-ecf1f10c4c7f/Gemini_Generated_Image_hezku4hezku4hezk.png")
OUT_DIR = ROOT / "app" / "src" / "main" / "assets" / "bear"

# (row, col, output_name, bubble_mask_box_frac (x0, y0, x1, y1))
# bubble_mask_box_frac defines the region where speech-bubble components live
POSES = [
    (0, 0, "bear_idle",      (0.62, 0.00, 1.00, 0.44)),
    (0, 1, "bear_learn",     (0.62, 0.00, 1.00, 0.62)),
    (0, 2, "bear_think",     (0.66, 0.00, 1.00, 0.56)),
    (1, 0, "bear_celebrate", (0.64, 0.00, 1.00, 0.44)),
    (1, 1, "bear_encourage", (0.58, 0.00, 1.00, 0.46)),
    (1, 2, "bear_sleep",     (0.64, 0.00, 1.00, 0.48)),
]


def flood_fill_bg(rgba: np.ndarray, threshold: int = 238) -> np.ndarray:
    """Flood-fill near-white background starting from all 4 image borders."""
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

    # Soften 1px fringe adjacent to background where pixel is very bright
    near_bg = np.zeros((h, w), dtype=bool)
    near_bg[1:, :] |= visited[:-1, :]
    near_bg[:-1, :] |= visited[1:, :]
    near_bg[:, 1:] |= visited[:, :-1]
    near_bg[:, :-1] |= visited[:, 1:]
    fringe = near_bg & (~visited) & (r >= 215) & (g >= 215) & (b >= 215)
    out[fringe, 3] = (out[fringe, 3] * 0.35).astype(np.uint8)
    return out


def remove_speech_bubble_components(rgba: np.ndarray, box_frac: tuple[float, float, float, float]) -> np.ndarray:
    """Remove detached speech-bubble components and any bottom-right watermark sparkle."""
    h, w, _ = rgba.shape
    bx0, by0, bx1, by1 = int(box_frac[0] * w), int(box_frac[1] * h), int(box_frac[2] * w), int(box_frac[3] * h)
    opaque = rgba[:, :, 3] > 20
    labels = np.zeros((h, w), dtype=np.int32)
    cur = 0
    out = rgba.copy()

    for y in range(h):
        for x in range(w):
            if opaque[y, x] and labels[y, x] == 0:
                cur += 1
                q = deque([(y, x)])
                labels[y, x] = cur
                pts = []
                while q:
                    cy, cx = q.popleft()
                    pts.append((cy, cx))
                    for ny, nx in ((cy - 1, cx), (cy + 1, cx), (cy, cx - 1), (cy, cx + 1)):
                        if 0 <= ny < h and 0 <= nx < w and opaque[ny, nx] and labels[ny, nx] == 0:
                            labels[ny, nx] = cur
                            q.append((ny, nx))
                ys = [p[0] for p in pts]
                xs = [p[1] for p in pts]
                mean_y = sum(ys) / len(ys)
                mean_x = sum(xs) / len(xs)
                in_bubble_box = (len(pts) < 22000 and bx0 <= mean_x <= bx1 and by0 <= mean_y <= by1)
                in_watermark_corner = (len(pts) < 800 and mean_x > 0.82 * w and mean_y > 0.78 * h)
                if in_bubble_box or in_watermark_corner:
                    for py, px in pts:
                        out[py, px, 3] = 0
    return out


def center_to_canvas(im: Image.Image, canvas_size: int = 512, padding: int = 24) -> Image.Image:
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


def create_blink_frame(idle_512: Image.Image) -> Image.Image:
    """Detect the two dark eye dots in the face region of bear_idle and paint closed smiling arcs."""
    arr = np.array(idle_512)
    h, w, _ = arr.shape
    r, g, b, a = arr[:, :, 0], arr[:, :, 1], arr[:, :, 2], arr[:, :, 3]
    is_dark = (a > 200) & (r < 95) & (g < 75) & (b < 65)

    face_y0, face_y1 = int(h * 0.34), int(h * 0.52)
    face_x0, face_x1 = int(w * 0.35), int(w * 0.68)

    visited = np.zeros((h, w), dtype=bool)
    eye_candidates = []
    for y in range(face_y0, face_y1):
        for x in range(face_x0, face_x1):
            if is_dark[y, x] and not visited[y, x]:
                q = deque([(y, x)])
                visited[y, x] = True
                pts = []
                while q:
                    cy, cx = q.popleft()
                    pts.append((cy, cx))
                    for ny, nx in ((cy - 1, cx), (cy + 1, cx), (cy, cx - 1), (cy, cx + 1)):
                        if face_y0 <= ny < face_y1 and face_x0 <= nx < face_x1 and is_dark[ny, nx] and not visited[ny, nx]:
                            visited[ny, nx] = True
                            q.append((ny, nx))
                if 40 <= len(pts) <= 650:
                    ys = [p[0] for p in pts]
                    xs = [p[1] for p in pts]
                    bw = max(xs) - min(xs) + 1
                    bh = max(ys) - min(ys) + 1
                    aspect = bw / max(1, bh)
                    if 0.55 <= aspect <= 1.65:
                        eye_candidates.append((sum(xs) / len(xs), sum(ys) / len(ys), bw, bh, len(pts)))

    best_pair = None
    best_score = 1e9
    for i in range(len(eye_candidates)):
        for j in range(i + 1, len(eye_candidates)):
            x1, y1, w1, h1, _ = eye_candidates[i]
            x2, y2, w2, h2, _ = eye_candidates[j]
            dx = abs(x1 - x2)
            dy = abs(y1 - y2)
            if 40 <= dx <= 120 and dy <= 20:
                score = dy + abs(w1 - w2) + abs(h1 - h2)
                if score < best_score:
                    best_score = score
                    best_pair = (eye_candidates[i], eye_candidates[j])

    blink = idle_512.copy()
    if best_pair is not None:
        draw = ImageDraw.Draw(blink)
        for ex, ey, ew, eh, _ in best_pair:
            sy = max(0, int(ey - eh - 5))
            sx = int(ex)
            fur_rgb = tuple(int(c) for c in arr[sy, sx, :3])
            pad_x = max(ew // 2 + 4, 10)
            pad_y = max(eh // 2 + 4, 10)
            draw.ellipse(
                [ex - pad_x, ey - pad_y, ex + pad_x, ey + pad_y],
                fill=(fur_rgb[0], fur_rgb[1], fur_rgb[2], 255)
            )
            arc_r = max(ew // 2 + 3, 9)
            draw.arc(
                [ex - arc_r, ey - arc_r // 2, ex + arc_r, ey + arc_r],
                start=200,
                end=340,
                fill=(78, 48, 34, 255),
                width=4
            )
        print(f"Detected eyes for blink frame: {[(round(p[0]), round(p[1])) for p in best_pair]}")
    else:
        print("Warning: Could not auto-detect eye pair; blink frame copied as-is.")

    return blink


def main() -> None:
    OUT_DIR.mkdir(parents=True, exist_ok=True)
    sheet = Image.open(SRC_IMAGE).convert("RGBA")
    sw, sh = sheet.size
    cell_w = sw // 3
    cell_h = sh // 2
    print(f"Loaded sheet {sw}x{sh} -> cell {cell_w}x{cell_h}")

    for row, col, name, bubble_box in POSES:
        x0 = col * cell_w
        y0 = row * cell_h
        cell = sheet.crop((x0, y0, x0 + cell_w, y0 + cell_h))
        rgba = np.array(cell)
        rgba = flood_fill_bg(rgba, threshold=236)
        rgba = remove_speech_bubble_components(rgba, bubble_box)
        clean_im = center_to_canvas(Image.fromarray(rgba), canvas_size=512, padding=20)
        out_path = OUT_DIR / f"{name}.webp"
        clean_im.save(out_path, format="WEBP", quality=92, method=6)
        print(f"Saved {out_path.name} ({out_path.stat().st_size // 1024} KB)")

        if name == "bear_idle":
            blink_im = create_blink_frame(clean_im)
            blink_path = OUT_DIR / "bear_idle_blink.webp"
            blink_im.save(blink_path, format="WEBP", quality=92, method=6)
            print(f"Saved {blink_path.name} ({blink_path.stat().st_size // 1024} KB)")


if __name__ == "__main__":
    main()
