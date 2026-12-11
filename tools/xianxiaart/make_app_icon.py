#!/usr/bin/env python3
"""The launcher icon from the owner's picture (icon/app_icon.png, 1024x1024: a stone-framed bagua on black),
for the main and debug builds.

- the picture is cropped to the stone frame (CROP); the Gemini sparkle lies outside it
- ic_launcher.png (legacy, 48dp): the frame with its outer corners made transparent (rounded square)
- adaptive icon (108dp layers): background = the picture's black, foreground = the frame at FG_DP centred,
  monochrome = the bright bagua (gold trigrams, white plates, yin-yang) as a white silhouette
Re-run: python3 tools/xianxiaart/make_app_icon.py
"""
import os

from PIL import Image, ImageDraw, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
RES = [os.path.join(HERE, "..", "..", "android", "src", s, "res") for s in ("main", "debug")]
SRC = os.path.join(HERE, "icon", "app_icon.png")
DENSITY = {"ldpi": 0.75, "mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3, "xxxhdpi": 4}
CROP = (122, 122, 902, 902)
RADIUS = 0.2  # rounded corners, share of the side
FG_DP = 78


def main():
    full = Image.open(SRC).convert("RGBA")
    bg = full.getpixel((8, 8))[:3] + (255,)
    src = full.crop(CROP)
    n = src.width
    mask = Image.new("L", (n * 4, n * 4), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, n * 4 - 1, n * 4 - 1), radius=int(n * 4 * RADIUS), fill=255)
    mask = mask.resize((n, n), Image.LANCZOS)
    rounded = src.copy()
    rounded.putalpha(mask)
    # monochrome: the bright bagua inside the frame
    lum = src.convert("L")
    inner = Image.new("L", (n, n), 0)
    m = int(n * 0.11)
    ImageDraw.Draw(inner).rectangle((m, m, n - m, n - m), fill=255)
    alpha = lum.point(lambda v: 255 if v > 175 else 0).filter(ImageFilter.MedianFilter(5))
    alpha = Image.composite(alpha, Image.new("L", (n, n), 0), inner)
    mono_full = Image.new("RGBA", (n, n), (255, 255, 255, 0))
    mono_full.putalpha(alpha)
    for res in RES:
        for dens, f in DENSITY.items():
            d = os.path.join(res, "mipmap-" + dens)
            os.makedirs(d, exist_ok=True)
            size = round(48 * f)
            rounded.resize((size, size), Image.LANCZOS).save(os.path.join(d, "ic_launcher.png"))
            if dens == "ldpi":
                continue
            layer = round(108 * f)
            fg = round(FG_DP * f)
            off = (layer - fg) // 2
            Image.new("RGBA", (layer, layer), bg).save(os.path.join(d, "ic_launcher_background.png"))
            front = Image.new("RGBA", (layer, layer), (0, 0, 0, 0))
            piece = rounded.resize((fg, fg), Image.LANCZOS)
            front.paste(piece, (off, off), piece)
            front.save(os.path.join(d, "ic_launcher_foreground.png"))
            mono = Image.new("RGBA", (layer, layer), (0, 0, 0, 0))
            mm = mono_full.resize((fg, fg), Image.LANCZOS)
            mono.paste(mm, (off, off), mm)
            mono.save(os.path.join(d, "ic_launcher_monochrome.png"))
    print("app icon written")


if __name__ == "__main__":
    main()
