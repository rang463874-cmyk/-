#!/usr/bin/env python3
"""Xianxia: draws the mod's item icons into rows 32-33 of items.png (ItemSpriteSheet XIANXIA = xy(1, 33),
XIANXIA_PILLS = xy(1, 34)). Re-run after editing; it rebuilds both rows. ItemSpriteSheet.TX_HEIGHT must equal the
PNG height (576); rows 34-35 hold herbs, more pills and formation disks."""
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

def slip(c, cord):
    """jade slip (옥간): a bundle of jade strips tied with a cord"""
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
    d.rectangle((2, 2, 13, 13), fill=(20, 30, 25, 255))
    dark = tuple(max(0, v - 50) for v in c[:3]) + (255,)
    for i in range(5):
        x = 3 + i * 2
        d.rectangle((x, 3, x + 1, 12), fill=c)
        d.line((x + 1, 3, x + 1, 12), fill=dark)
    d.line((3, 5, 12, 5), fill=cord); d.line((3, 10, 12, 10), fill=cord)
    d.point((4, 4), fill=(255, 255, 255, 200))
    return im

GRADES = [  # yellow, mystic, earth, heaven
    ((200, 170, 60, 255), (120, 80, 30, 255)),
    ((90, 70, 170, 255), (190, 170, 240, 255)),
    ((150, 100, 50, 255), (230, 190, 90, 255)),
    ((245, 240, 220, 255), (250, 200, 60, 255)),
]
JADES = [((150, 200, 120, 255), (200, 60, 40, 255)), ((120, 160, 220, 255), (240, 230, 160, 255)),
         ((200, 170, 90, 255), (120, 40, 30, 255)), ((240, 240, 230, 255), (240, 190, 50, 255))]

icons = [
    manual((70, 110, 190, 255), (230, 190, 70, 255)),   # +0 orthodox manual
    manual((150, 30, 40, 255), (40, 20, 20, 255)),       # +1 demonic manual
    manual((70, 130, 60, 255), (150, 100, 50, 255)),     # +2 yao manual
    manual((240, 230, 200, 255), (250, 210, 80, 255)),   # +3 immortal manual (after ascension)
    pill((230, 150, 40, 255), (255, 240, 170, 255)),     # +4 qi gathering pill
    manual((120, 100, 80, 255), (60, 50, 40, 255)),      # +5 wanderer manual (산수)
] + [manual(c1, c2) for c1, c2 in GRADES] + [slip(c, k) for c, k in JADES]   # +6..9 method manuals, +10..13 slips

PILLS = [  # row 33 = ItemSpriteSheet.XIANXIA_PILLS, Elixir.icon()
    ((220, 60, 60, 255), (255, 190, 180, 255)),    # 0 healing
    ((80, 150, 230, 255), (200, 230, 255, 255)),   # 1 qi
    ((200, 180, 120, 255), (250, 240, 200, 255)),  # 2 fasting
    ((120, 220, 200, 255), (230, 255, 250, 255)),  # 3 clear heart
    ((210, 170, 40, 255), (255, 240, 150, 255)),   # 4 vajra
    ((150, 230, 90, 255), (230, 255, 200, 255)),   # 5 swift
    ((200, 50, 20, 255), (255, 160, 60, 255)),     # 6 fury
    ((150, 90, 220, 255), (230, 200, 255, 255)),   # 7 insight
    ((90, 60, 200, 255), (255, 230, 120, 255)),    # 8 breakthrough
    ((240, 240, 240, 255), (255, 255, 255, 255)),  # 9 marrow
    ((255, 200, 30, 255), (255, 255, 210, 255)),   # 10 golden core
    ((60, 200, 120, 255), (255, 255, 255, 255)),   # 11 revival
]

UPPER = [  # row 33 +12..14 = ItemSpriteSheet.UPPER_MANUAL: immortal, divine, saint grade manuals
    ((120, 220, 230, 255), (255, 255, 255, 255)),
    ((230, 120, 200, 255), (255, 230, 120, 255)),
    ((255, 215, 90, 255), (180, 40, 40, 255)),
]

im = Image.open(PNG).convert('RGBA')
need = (ROW + 2) * 16
if im.size[1] < need:
    big = Image.new('RGBA', (im.size[0], need)); big.paste(im, (0, 0)); im = big
im.paste(Image.new('RGBA', (256, 16)), (0, ROW * 16))
for i, ic in enumerate(icons):
    im.paste(ic, (i * 16, ROW * 16))
im.paste(Image.new('RGBA', (256, 16)), (0, (ROW + 1) * 16))
for i, (c, hi) in enumerate(PILLS):
    im.paste(pill(c, hi), (i * 16, (ROW + 1) * 16))
for i, (c1, c2) in enumerate(UPPER):
    im.paste(manual(c1, c2), ((12 + i) * 16, (ROW + 1) * 16))
# ---- 0.9: row 34 = spirit herbs (+0..6) and more pills (+7..13), row 35 = formation disks (+0..4) ----
def herb(kind):
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
    O = (30, 20, 10, 255)
    if kind == 'ginseng':
        d.line((8, 2, 8, 5), fill=(60, 140, 50, 255)); d.ellipse((5, 1, 11, 4), fill=(80, 170, 60, 255))
        d.polygon([(6, 5), (10, 5), (11, 10), (8, 14), (5, 10)], fill=(230, 200, 140, 255), outline=O)
        d.line((6, 11, 4, 14), fill=(210, 180, 120, 255)); d.line((10, 11, 12, 14), fill=(210, 180, 120, 255))
    elif kind == 'lingzhi':
        d.pieslice((2, 3, 14, 13), 180, 360, fill=(150, 50, 40, 255), outline=O)
        d.arc((4, 5, 12, 11), 180, 360, fill=(220, 150, 60, 255))
        d.rectangle((7, 8, 9, 14), fill=(200, 170, 120, 255), outline=O)
    elif kind == 'lotus':
        for x0 in (3, 6, 9):
            d.ellipse((x0, 4, x0 + 4, 12), fill=(245, 245, 255, 255), outline=(150, 170, 210, 255))
        d.ellipse((6, 8, 10, 12), fill=(255, 230, 120, 255))
        d.line((4, 13, 12, 13), fill=(80, 150, 90, 255))
    elif kind == 'fruit':
        d.ellipse((3, 4, 13, 14), fill=(220, 40, 30, 255), outline=O)
        d.ellipse((5, 6, 7, 8), fill=(255, 170, 150, 255)); d.line((8, 1, 8, 4), fill=(90, 60, 30, 255))
        d.ellipse((8, 1, 12, 3), fill=(70, 160, 60, 255))
    elif kind == 'blood':
        for x0, h in ((4, 4), (7, 2), (10, 5)):
            d.polygon([(x0, 14), (x0 + 2, h), (x0 + 3, 14)], fill=(170, 20, 40, 255), outline=(80, 10, 20, 255))
    elif kind == 'dragon':
        d.ellipse((3, 3, 13, 14), fill=(200, 110, 20, 255), outline=O)
        for y in (6, 9, 12):
            d.line((5, y, 11, y), fill=(240, 180, 40, 255))
        d.point((6, 5), fill=(255, 255, 200, 255))
    elif kind == 'nineleaf':
        d.line((8, 14, 8, 4), fill=(50, 120, 50, 255))
        for i, (x, y) in enumerate(((5, 4), (11, 4), (4, 7), (12, 7), (5, 10), (11, 10), (8, 2), (6, 12), (10, 12))):
            d.ellipse((x - 1, y - 1, x + 1, y + 1), fill=(110, 220, 110, 255))
    return im

def disk(c):
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
    d.ellipse((1, 1, 14, 14), fill=(40, 30, 20, 255))
    d.ellipse((2, 2, 13, 13), fill=(150, 120, 70, 255))
    d.ellipse((4, 4, 11, 11), outline=c)
    d.line((7, 3, 8, 3), fill=c); d.line((7, 12, 8, 12), fill=c); d.line((3, 7, 3, 8), fill=c); d.line((12, 7, 12, 8), fill=c)
    d.ellipse((6, 6, 9, 9), fill=c)
    return im

HERBS = ['ginseng', 'lingzhi', 'lotus', 'fruit', 'blood', 'dragon', 'nineleaf']
PILLS2 = [  # Elixir.icon() 12..18
    ((150, 150, 170, 255), (240, 240, 255, 255)),  # 12 invis
    ((90, 200, 240, 255), (255, 255, 255, 255)),   # 13 sense
    ((60, 140, 60, 255), (200, 255, 180, 255)),    # 14 antidote
    ((170, 20, 40, 255), (255, 140, 140, 255)),    # 15 blood
    ((200, 160, 90, 255), (255, 240, 200, 255)),   # 16 foundation
    ((240, 120, 240, 255), (255, 230, 255, 255)),  # 17 root washing
    ((40, 90, 200, 255), (180, 220, 255, 255)),    # 18 qi cap
]
DISKS = [(230, 50, 40, 255), (150, 110, 50, 255), (80, 170, 255, 255), (250, 230, 120, 255), (200, 120, 230, 255)]

need = (ROW + 4) * 16
if im.size[1] < need:
    big = Image.new('RGBA', (im.size[0], need)); big.paste(im, (0, 0)); im = big
im.paste(Image.new('RGBA', (256, 32)), (0, (ROW + 2) * 16))
for i, k in enumerate(HERBS):
    im.paste(herb(k), (i * 16, (ROW + 2) * 16))
for i, (c, hi) in enumerate(PILLS2):
    im.paste(pill(c, hi), ((7 + i) * 16, (ROW + 2) * 16))
for i, c in enumerate(DISKS):
    im.paste(disk(c), (i * 16, (ROW + 3) * 16))
im.save(PNG)
print('items.png', im.size)
