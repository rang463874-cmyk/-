#!/usr/bin/env python3
"""The hero's spell and slash effects from the owner's sheet (Dec 9 2026).

Input:  tools/xianxiaart/fx_art/player_fx.png (1536x1024, transparent with a soft glow; rows wood, fire, earth, metal,
        water x columns bolt, long bolt (with trail), small impact, big impact; bottom row: straight slash, ring slash)
Output: core/src/main/assets/effects/xianxia_spell_<element>_<0..3>.png, xianxia_slash_line.png, xianxia_slash_ring.png
        (one sample per art pixel, PITCH source px, glow under ALPHA_CUT dropped, trimmed); fx_art/player_preview.png
Read by xianxia/HeroFx. Re-run: python3 tools/xianxiaart/make_player_fx.py
"""
import os

import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(ROOT, "fx_art", "player_fx.png")
OUT = os.path.join(ROOT, "..", "..", "core", "src", "main", "assets", "effects")
PITCH = 6.4
ALPHA_CUT = 60

ROWS = [("wood", 15, 165), ("fire", 165, 320), ("earth", 312, 465), ("metal", 458, 622), ("water", 622, 780)]
COLS = [(190, 420), (420, 720), (770, 1010), (1070, 1410)]
SLASHES = [("line", (110, 790, 770, 985)), ("ring", (775, 780, 1425, 990))]


def cut(im, box):
    c = im.crop(box)
    a = np.array(c).astype(float)
    a[:, :, :3] *= a[:, :, 3:] / 255  # premultiply, so the box average doesn't pull in the white of empty pixels
    w, h = round(c.width / PITCH), round(c.height / PITCH)
    d = np.array(Image.fromarray(a.astype(np.uint8), "RGBA").resize((w, h), Image.BOX)).astype(float)
    al = d[:, :, 3]
    rgb = np.where(al[..., None] > 0, d[:, :, :3] * 255 / np.maximum(al[..., None], 1), 0)
    al = np.where(al < ALPHA_CUT, 0, np.minimum(255, al * 1.3))
    out = Image.fromarray(np.dstack([np.clip(rgb, 0, 255), al]).astype(np.uint8), "RGBA")
    return out.crop(out.getbbox())


def main():
    im = Image.open(SRC).convert("RGBA")
    pics = []
    for name, y0, y1 in ROWS:
        for i, (x0, x1) in enumerate(COLS):
            p = cut(im, (x0, y0, x1, y1))
            p.save(os.path.join(OUT, "xianxia_spell_%s_%d.png" % (name, i)))
            pics.append(p)
    for name, box in SLASHES:
        p = cut(im, box)
        p.save(os.path.join(OUT, "xianxia_slash_%s.png" % name))
        pics.append(p)
        print(name, p.size)
    w = sum(p.width * 3 + 6 for p in pics[:4]) + 20
    h = sum(max(p.height for p in pics[i:i + 4]) * 3 + 6 for i in range(0, 20, 4)) + max(p.height for p in pics[20:]) * 3 + 6
    prev = Image.new("RGBA", (max(w, sum(p.width * 3 + 6 for p in pics[20:])), h), (40, 40, 40, 255))
    y = 0
    for row in [pics[i:i + 4] for i in range(0, 20, 4)] + [pics[20:]]:
        x = 0
        for p in row:
            b = p.resize((p.width * 3, p.height * 3), Image.NEAREST)
            prev.paste(b, (x, y), b)
            x += b.width + 6
        y += max(p.height for p in row) * 3 + 6
    prev.save(os.path.join(ROOT, "fx_art", "player_preview.png"))


if __name__ == "__main__":
    main()
