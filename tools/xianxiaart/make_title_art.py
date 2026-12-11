#!/usr/bin/env python3
"""The owner's title picture (title_art/title_src.png, 756x1344) -> interfaces/title_art.jpg.

The Gemini sparkle (bottom right) is filled in by diffusion and the lower half is darkened a little so the
menu buttons read well. The logo ends at about y = 578 (TitleScene.TITLE_ART_LOGO_BOTTOM).
Re-run: python3 tools/xianxiaart/make_title_art.py
"""
import os

import numpy as np
from PIL import Image, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(HERE, "title_art", "title_src.png")
OUT = os.path.join(HERE, "..", "..", "core", "src", "main", "assets", "interfaces", "title_art.jpg")
SPARKLES = [(642, 1213, 36), (640, 1240, 10)]  # x, y, radius


def diffuse(a, mask, rounds=400):
    a = a.copy()
    a[mask] = 0
    known = (~mask).astype(np.float32)
    acc = a * known[..., None]
    w = known.copy()
    for _ in range(rounds):
        acc2 = (np.roll(acc, 1, 0) + np.roll(acc, -1, 0) + np.roll(acc, 1, 1) + np.roll(acc, -1, 1)) / 4
        w2 = (np.roll(w, 1, 0) + np.roll(w, -1, 0) + np.roll(w, 1, 1) + np.roll(w, -1, 1)) / 4
        acc = np.where(mask[..., None], acc2, a)
        w = np.where(mask, w2, 1.0)
    fill = acc / np.maximum(w, 1e-6)[..., None]
    return np.where(mask[..., None], fill, a)


def main():
    img = np.asarray(Image.open(SRC).convert("RGB")).astype(np.float32)
    h, w = img.shape[:2]
    yy, xx = np.mgrid[0:h, 0:w]
    mask = np.zeros((h, w), bool)
    for x, y, r in SPARKLES:
        mask |= (xx - x) ** 2 + (yy - y) ** 2 <= r * r
    img = diffuse(img, mask)
    # a little noise in the filled spot so it isn't a flat smear
    rng = np.random.default_rng(1)
    img[mask] += rng.normal(0, 4, (mask.sum(), 3))
    dark = np.clip((yy - 640) / 260.0, 0, 1) * 0.22
    img = img * (1 - dark[..., None])
    Image.fromarray(img.clip(0, 255).astype(np.uint8)).save(OUT, quality=92)
    print("title art written", w, h)


if __name__ == "__main__":
    main()
