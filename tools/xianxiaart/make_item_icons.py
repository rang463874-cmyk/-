#!/usr/bin/env python3
"""Xianxia: draws the mod's item icons into a new row of items.png (row 32, ItemSpriteSheet XIANXIA = xy(1, 33)).
Re-run after editing; it rebuilds the whole row. ItemSpriteSheet.TX_HEIGHT must equal the PNG height (528)."""
import os
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
PNG = os.path.join(HERE, '..', '..', 'core', 'src', 'main', 'assets', 'sprites', 'items.png')
ROW = 32

def manual(c1, c2):
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
    d.rectangle((3, 1, 13, 14), fill=(30, 20, 15, 255))          # outline
    d.rectangle((4, 2, 12, 13), fill=c1)                          # cover
    d.rectangle((4, 2, 5, 13), fill=c2)                           # binding
    d.line((5, 4, 5, 4), fill=(255, 240, 200, 255))
    d.line((5, 7, 5, 7), fill=(255, 240, 200, 255))
    d.line((5, 10, 5, 10), fill=(255, 240, 200, 255))
    d.rectangle((7, 4, 11, 8), fill=(235, 220, 170, 255))         # title label
    d.line((8, 5, 10, 5), fill=(60, 40, 30, 255)); d.line((8, 7, 10, 7), fill=(60, 40, 30, 255))
    d.line((13, 3, 13, 13), fill=(220, 210, 190, 255))            # pages
    return im

def pill(c, hi):
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
    d.ellipse((3, 3, 12, 12), fill=(40, 20, 10, 255))
    d.ellipse((4, 4, 11, 11), fill=c)
    d.ellipse((5, 5, 7, 7), fill=hi)
    d.point((9, 10), fill=(255, 255, 255, 120))
    return im

icons = [
    manual((70, 110, 190, 255), (230, 190, 70, 255)),   # +0 orthodox manual
    manual((150, 30, 40, 255), (40, 20, 20, 255)),       # +1 demonic manual
    manual((70, 130, 60, 255), (150, 100, 50, 255)),     # +2 yao manual
    manual((240, 230, 200, 255), (250, 210, 80, 255)),   # +3 immortal manual (after ascension)
    pill((230, 150, 40, 255), (255, 240, 170, 255)),     # +4 qi gathering pill
    manual((120, 100, 80, 255), (60, 50, 40, 255)),      # +5 wanderer manual (산수)
]

im = Image.open(PNG).convert('RGBA')
need = (ROW + 1) * 16
if im.size[1] < need:
    big = Image.new('RGBA', (im.size[0], need)); big.paste(im, (0, 0)); im = big
im.paste(Image.new('RGBA', (256, 16)), (0, ROW * 16))
for i, ic in enumerate(icons):
    im.paste(ic, (i * 16, ROW * 16))
im.save(PNG)
print('items.png', im.size)
