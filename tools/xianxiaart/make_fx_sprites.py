#!/usr/bin/env python3
"""Lower boss attack effects from the owner's pixel-art pictures (Dec 9 2026; tier 5 added in 0.21.5).

Input:  tools/xianxiaart/fx_art/boss<N>_<name>.png
Output: core/src/main/assets/effects/xianxia_boss_fx_<N>.png (one cut-out picture each, one pixel per art pixel)
        tools/xianxiaart/fx_art/preview.png
Read by xianxia/BossFx. Re-run: python3 tools/xianxiaart/make_fx_sprites.py
"""
import os
import sys

from PIL import Image

ROOT = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ROOT)
import make_hero_sprites as hero  # noqa: E402
import make_npc_sprites as npc  # noqa: E402

ART = os.path.join(ROOT, "fx_art")
OUT = os.path.join(ROOT, "..", "..", "core", "src", "main", "assets", "effects")

# tier -> (picture, source px per art pixel, found by eye)
PICTURES = {
    1: ("boss1_rot", 32.0),     # 부패 용맥의 탕괴: toxic vortex
    2: ("boss2_qimen", 16.0),   # 기문 둔갑 도사: bagua orb
    3: ("boss3_puppet", 32.0),  # 천공 고철 영괴: golden lance
    4: ("boss4_blood", 16.0),   # 만혼 혈제: blood vortex
    5: ("boss5_calamity", 16.0),  # 겁화 천존: fire vortex with purple lightning
}


def main():
    outs = []
    for tier, (name, pitch) in sorted(PICTURES.items()):
        a = npc.cut(hero.native_pitch(os.path.join(ART, name + ".png"), pitch))
        im = Image.fromarray(a, "RGBA")
        im.save(os.path.join(OUT, "xianxia_boss_fx_%d.png" % tier))
        outs.append(im)
        print(tier, name, im.size)
    w = sum(i.width * 4 + 8 for i in outs)
    h = max(i.height * 4 for i in outs)
    p = Image.new("RGBA", (w, h), (60, 60, 60, 255))
    x = 0
    for i in outs:
        big = i.resize((i.width * 4, i.height * 4), Image.NEAREST)
        p.paste(big, (x, 0), big)
        x += big.width + 8
    p.save(os.path.join(ART, "preview.png"))


if __name__ == "__main__":
    main()
