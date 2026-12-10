"""The owner's hero select illustrations (splash_art/<class>.png, 16:9) -> splashes/<class>.jpg (800x450).

The Gemini sparkle in the bottom-right corner is filled in from its border."""
import os
import numpy as np
from PIL import Image, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "..", "..", "core", "src", "main", "assets", "splashes")
CLASSES = ["orthodox", "demonic", "yao", "wanderer"]


SPARKLE = (0.911, 0.836)   # the star's centre, the same spot in every Gemini picture
R = 0.0215                  # its half width, of the picture's width
P = 1.0                     # star outline |x/r|^p + |y/r|^p <= 1 (1 = a diamond around its spikes)


def erase_sparkle(im):
    """The star is a nearly opaque grey, so it is filled in from its border (diffusion) instead of un-blended."""
    a = np.array(im).astype(np.float64)
    H, W = a.shape[:2]
    cx, cy, r = int(W * SPARKLE[0]), int(H * SPARKLE[1]), W * R
    n = int(r) + 4
    yy, xx = np.mgrid[-n:n + 1, -n:n + 1]
    mask = (np.abs(xx) / r) ** P + (np.abs(yy) / r) ** P <= 1.0
    reg = a[cy - n:cy + n + 1, cx - n:cx + n + 1]
    reg[mask] = reg[~mask].mean(axis=0)
    for _ in range(400):
        avg = (np.roll(reg, 1, 0) + np.roll(reg, -1, 0) + np.roll(reg, 1, 1) + np.roll(reg, -1, 1)) / 4
        reg[mask] = avg[mask]
    # a little grain so the fill isn't a smooth blob
    rng = np.random.default_rng(1)
    reg[mask] += rng.normal(0, 4, (mask.sum(), 1))
    a[cy - n:cy + n + 1, cx - n:cx + n + 1] = reg
    return Image.fromarray(np.clip(a, 0, 255).astype(np.uint8)), (cx, cy)


def main():
    for c in CLASSES:
        im = Image.open(os.path.join(HERE, "splash_art", c + ".png")).convert("RGB")
        im, spot = erase_sparkle(im)
        im = im.resize((800, 450), Image.LANCZOS)
        im.save(os.path.join(OUT, c + ".jpg"), quality=92)
        print("built", c, "sparkle at", spot)


if __name__ == "__main__":
    main()
