#!/usr/bin/env python3
"""
Generates all Android launcher icons (mipmap-mdpi through mipmap-xxxhdpi,
both square ic_launcher.png and circular ic_launcher_round.png, plus adaptive
foreground) from the user's MiA reference image.
"""
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
SRC = Path("/home/antigravity/upload/8819e05f-3b1b-4799-84df-6ecab6b1cda1/1797233876836.png")
RES_DIR = ROOT / "app" / "src" / "main" / "res"

DENSITIES = {
    "mipmap-mdpi": 48,
    "mipmap-hdpi": 72,
    "mipmap-xhdpi": 96,
    "mipmap-xxhdpi": 144,
    "mipmap-xxxhdpi": 192,
}


def make_square_icon(src_im: Image.Image, size: int) -> Image.Image:
    # Warm pastel cream background so MiA pops beautifully on any launcher wallpaper
    bg = Image.new("RGBA", (size, size), (255, 248, 236, 255))
    # Subtle soft amber ring border
    draw = ImageDraw.Draw(bg)
    margin = max(2, size // 24)
    draw.rounded_rectangle(
        [margin, margin, size - margin, size - margin],
        radius=size // 5,
        fill=(255, 245, 224, 255),
        outline=(255, 183, 3, 255),
        width=max(2, size // 32),
    )
    # Crop tightly around MiA's head/shoulders for crisp icon visibility
    w, h = src_im.size
    crop = src_im.crop((int(w * 0.12), int(h * 0.06), int(w * 0.88), int(h * 0.82)))
    inner = int(size * 0.86)
    fg = crop.resize((inner, inner), Image.Resampling.LANCZOS)
    offset = (size - inner) // 2
    bg.paste(fg, (offset, offset + max(1, size // 24)), fg)
    return bg


def make_round_icon(square_im: Image.Image) -> Image.Image:
    size = square_im.size[0]
    mask = Image.new("L", (size, size), 0)
    draw = ImageDraw.Draw(mask)
    draw.ellipse([0, 0, size - 1, size - 1], fill=255)
    out = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    out.paste(square_im, (0, 0), mask)
    return out


def main() -> None:
    src_im = Image.open(SRC).convert("RGBA")
    for folder, px in DENSITIES.items():
        d = RES_DIR / folder
        d.mkdir(parents=True, exist_ok=True)
        sq = make_square_icon(src_im, px)
        sq.save(d / "ic_launcher.png", format="PNG")
        rd = make_round_icon(sq)
        rd.save(d / "ic_launcher_round.png", format="PNG")
    print("Generated all mipmap launcher icons from MiA image!")


if __name__ == "__main__":
    main()
