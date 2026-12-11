#!/usr/bin/env python3
"""Xianxia: draws the mod's item icons into rows 32-33 of items.png (ItemSpriteSheet XIANXIA = xy(1, 33),
XIANXIA_PILLS = xy(1, 34)). Re-run after editing; it rebuilds both rows. ItemSpriteSheet.TX_HEIGHT must equal the
PNG height (656); rows 34-35 hold herbs, more pills and formation disks."""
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

# ---- 0.10: rows 35-36 = formation disks +0..22, rows 37-38 = pills (Elixir.icon 19..37) ----
def disk2(c, rim, mark):
    """a formation disk with a coloured rim (tier) and a mark in the middle"""
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
    d.ellipse((1, 1, 14, 14), fill=(40, 30, 20, 255))
    d.ellipse((2, 2, 13, 13), fill=rim)
    d.ellipse((4, 4, 11, 11), outline=c)
    for (x, y) in ((7, 3), (8, 3), (7, 12), (8, 12), (3, 7), (3, 8), (12, 7), (12, 8)):
        d.point((x, y), fill=c)
    if mark == 'dot':
        d.ellipse((6, 6, 9, 9), fill=c)
    elif mark == 'star':
        d.line((7, 5, 8, 10), fill=c); d.line((5, 7, 10, 8), fill=c); d.point((7, 7), fill=(255, 255, 255, 255))
    elif mark == 'sword':
        d.line((7, 4, 7, 10), fill=c); d.line((5, 9, 9, 9), fill=c)
    elif mark == 'cross':
        d.line((5, 5, 10, 10), fill=c); d.line((10, 5, 5, 10), fill=c)
    elif mark == 'ring':
        d.ellipse((6, 6, 9, 9), outline=c)
    elif mark == 'bolt':
        d.line((8, 4, 6, 8), fill=c); d.line((6, 8, 9, 8), fill=c); d.line((9, 8, 7, 11), fill=c)
    elif mark == 'flame':
        d.polygon([(7, 4), (10, 10), (5, 10)], fill=c)
    elif mark == 'leaf':
        d.ellipse((5, 6, 10, 9), fill=c); d.line((5, 10, 10, 5), fill=(40, 30, 20, 255))
    elif mark == 'wave':
        d.line((5, 7, 6, 6), fill=c); d.line((6, 6, 8, 8), fill=c); d.line((8, 8, 10, 6), fill=c)
    elif mark == 'block':
        d.rectangle((6, 6, 9, 9), fill=c)
    return im

LOW, MID, HIGH = (150, 120, 70, 255), (120, 130, 150, 255), (210, 170, 60, 255)
DISKS2 = [  # FormationDisk.icon() 5..22
    ((240, 240, 200, 255), LOW, 'ring'),     # 5 five elements
    ((200, 220, 255, 255), MID, 'star'),     # 6 big dipper
    ((220, 200, 120, 255), MID, 'cross'),    # 7 nine palaces
    ((255, 80, 60, 255), HIGH, 'sword'),     # 8 zhuxian sword
    ((180, 200, 255, 255), HIGH, 'star'),    # 9 starfield
    ((120, 60, 160, 255), HIGH, 'block'),    # 10 heaven seal
    ((240, 240, 230, 255), MID, 'sword'),    # 11 ten thousand swords
    ((200, 200, 200, 255), MID, 'cross'),    # 12 geng metal
    ((70, 160, 60, 255), MID, 'leaf'),       # 13 wood bind
    ((120, 230, 140, 255), MID, 'ring'),     # 14 green emperor
    ((170, 230, 255, 255), MID, 'dot'),      # 15 ice seal
    ((60, 100, 200, 255), MID, 'wave'),      # 16 weak water
    ((255, 150, 40, 255), MID, 'flame'),     # 17 bagua furnace
    ((255, 60, 30, 255), HIGH, 'flame'),     # 18 vermilion bird
    ((200, 150, 80, 255), MID, 'block'),     # 19 earth wall
    ((110, 80, 50, 255), MID, 'dot'),        # 20 kunlun gravity
    ((255, 240, 120, 255), HIGH, 'bolt'),    # 21 nine heavens thunder
    ((190, 110, 255, 255), MID, 'bolt'),     # 22 purple thunder prison
]
PILLS3 = [  # Elixir.icon() 19..37
    ((200, 230, 255, 255), (255, 255, 255, 255)),  # 19 crystal
    ((250, 200, 220, 255), (255, 255, 255, 255)),  # 20 nascent
    ((150, 130, 230, 255), (230, 220, 255, 255)),  # 21 soul
    ((230, 180, 80, 255), (255, 240, 180, 255)),   # 22 life
    ((120, 220, 230, 255), (240, 255, 255, 255)),  # 23 divine
    ((255, 230, 140, 255), (255, 255, 230, 255)),  # 24 nine gates
    ((255, 200, 60, 255), (255, 120, 60, 255)),    # 25 great revival
    ((190, 190, 200, 255), (255, 255, 255, 255)),  # 26 iron skin
    ((230, 230, 240, 255), (200, 220, 255, 255)),  # 27 sword heart
    ((90, 200, 90, 255), (220, 255, 200, 255)),    # 28 regrowth
    ((40, 110, 50, 255), (160, 240, 160, 255)),    # 29 purge
    ((150, 210, 255, 255), (240, 250, 255, 255)),  # 30 frost heart
    ((30, 70, 170, 255), (120, 180, 255, 255)),    # 31 ocean
    ((230, 60, 20, 255), (255, 200, 60, 255)),     # 32 blaze
    ((255, 170, 40, 255), (255, 250, 200, 255)),   # 33 pure yang
    ((160, 110, 60, 255), (230, 200, 140, 255)),   # 34 meridian
    ((130, 100, 70, 255), (220, 220, 200, 255)),   # 35 unmoving
    ((150, 80, 230, 255), (240, 220, 255, 255)),   # 36 thunder essence
    ((90, 60, 160, 255), (255, 255, 160, 255)),    # 37 tribulation ward
    ((200, 40, 40, 255), (255, 170, 160, 255)),    # 38 qi-blood (0.14 MonsterLoot)
    ((60, 150, 60, 255), (200, 255, 190, 255)),    # 39 greenwood antidote
    ((240, 150, 50, 255), (255, 240, 200, 255)),   # 40 spirit qi
    ((70, 70, 85, 255), (200, 200, 215, 255)),     # 41 temper
    ((170, 120, 230, 255), (250, 240, 255, 255)),  # 42 clear soul
    ((150, 200, 170, 255), (255, 255, 240, 255)),  # 43 clarity (0.18 BossLoot)
    ((100, 80, 200, 255), (230, 210, 255, 255)),   # 44 qimen sense
    ((150, 120, 80, 255), (210, 230, 255, 255)),   # 45 iron vein
    ((160, 20, 50, 255), (255, 190, 200, 255)),    # 46 return soul
    ((255, 110, 30, 255), (255, 250, 170, 255)),   # 47 avatar tribulation
    ((120, 190, 110, 255), (250, 240, 170, 255)),  # 48 longevity (0.24)
    ((240, 220, 150, 255), (140, 230, 140, 255)),  # 49 source of life (0.24)
]

# ---- 0.11: rows 39-40 = talismans (Talisman.icon 0..28) ----
def talisman(paper, ink, rim, glyph):
    """a vertical talisman strip with a glyph; rim marks the grade"""
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
    d.rectangle((4, 1, 11, 14), fill=(40, 25, 15, 255))
    d.rectangle((5, 2, 10, 13), fill=paper)
    if rim:
        d.rectangle((5, 2, 10, 13), outline=rim)
    d.line((6, 3, 9, 3), fill=ink)                       # header stroke
    if glyph == 'flame':
        d.polygon([(7, 5), (9, 10), (6, 10)], fill=ink)
    elif glyph == 'drop':
        d.ellipse((6, 6, 9, 10), fill=ink); d.point((7, 5), fill=ink)
    elif glyph == 'bolt':
        d.line((8, 5, 6, 8), fill=ink); d.line((6, 8, 9, 8), fill=ink); d.line((9, 8, 7, 11), fill=ink)
    elif glyph == 'shield':
        d.polygon([(6, 5), (9, 5), (9, 8), (7, 11), (6, 8)], fill=ink)
    elif glyph == 'wing':
        d.line((6, 9, 9, 5), fill=ink); d.line((6, 7, 8, 5), fill=ink); d.line((7, 10, 9, 7), fill=ink)
    elif glyph == 'circle':
        d.ellipse((6, 5, 9, 9), outline=ink); d.line((7, 10, 8, 12), fill=ink)
    elif glyph == 'cross':
        d.line((6, 5, 9, 9), fill=ink); d.line((9, 5, 6, 9), fill=ink); d.line((7, 11, 8, 11), fill=ink)
    elif glyph == 'eye':
        d.ellipse((6, 6, 9, 8), outline=ink); d.point((7, 7), fill=ink); d.point((8, 7), fill=ink)
    else:  # 'lines'
        for y in (5, 7, 9, 11):
            d.line((6, y, 9, y), fill=ink)
    d.line((7, 12, 8, 12), fill=ink)
    return im

P0, P1, P2 = (235, 205, 90, 255), (225, 230, 245, 255), (150, 225, 185, 255)
R2 = (230, 180, 40, 255)
RED, GOLD, CYAN, VIOLET, GREEN, CRIMSON, GREY, ORANGE = (200, 30, 30, 255), (180, 120, 20, 255), (40, 150, 200, 255), \
    (130, 60, 190, 255), (40, 110, 60, 255), (150, 0, 40, 255), (90, 90, 100, 255), (230, 110, 20, 255)
TALISMANS = [  # Talisman.icon() 0..28: (tier, ink, glyph)
    (0, RED, 'flame'), (0, CYAN, 'drop'), (0, ORANGE, 'bolt'), (0, GOLD, 'shield'), (0, GREEN, 'wing'),
    (1, GOLD, 'cross'), (1, GOLD, 'circle'), (0, GOLD, 'lines'), (2, GOLD, 'flame'),
    (0, CYAN, 'wing'), (1, CYAN, 'eye'), (1, CYAN, 'drop'), (2, CYAN, 'circle'),
    (1, VIOLET, 'shield'), (0, VIOLET, 'circle'), (0, VIOLET, 'cross'), (1, VIOLET, 'eye'),
    (1, GREEN, 'flame'), (2, GREEN, 'eye'), (1, GREEN, 'lines'), (2, GREEN, 'cross'),
    (2, CRIMSON, 'lines'), (1, CRIMSON, 'cross'), (1, CRIMSON, 'circle'),
    (0, GREY, 'eye'), (0, GREY, 'lines'), (1, GREY, 'circle'),
    (1, ORANGE, 'bolt'), (2, ORANGE, 'shield'),
]

need = (ROW + 9) * 16
if im.size[1] < need:
    big = Image.new('RGBA', (im.size[0], need)); big.paste(im, (0, 0)); im = big
im.paste(Image.new('RGBA', (256, 32)), (0, (ROW + 2) * 16))
for i, k in enumerate(HERBS):
    im.paste(herb(k), (i * 16, (ROW + 2) * 16))
for i, (c, hi) in enumerate(PILLS2):
    im.paste(pill(c, hi), ((7 + i) * 16, (ROW + 2) * 16))
im.paste(Image.new('RGBA', (256, 64)), (0, (ROW + 3) * 16))
for i, c in enumerate(DISKS):
    im.paste(disk(c), (i * 16, (ROW + 3) * 16))
for j, (c, rim, mark) in enumerate(DISKS2):
    k = 5 + j
    im.paste(disk2(c, rim, mark), ((k % 16) * 16, (ROW + 3 + k // 16) * 16))
for j, (c, hi) in enumerate(PILLS3):
    im.paste(pill(c, hi), ((j % 16) * 16, (ROW + 5 + j // 16) * 16))
im.paste(Image.new('RGBA', (256, 32)), (0, (ROW + 7) * 16))
for j, (t, ink, g) in enumerate(TALISMANS):
    paper = (P0, P1, P2)[t]
    im.paste(talisman(paper, ink, R2 if t == 2 else None, g), ((j % 16) * 16, (ROW + 7 + j // 16) * 16))
im.save(PNG)
print('items.png', im.size)

# ---- 0.13: treasures (법보), ItemSpriteSheet.TREASURES = xy(1, 42), Treasure.icon 0..89, rows 42-47 ----
OUT = (30, 20, 15, 255)

def treasure(shape, c, a, tier):
    """one treasure: a shape in colour c with accent a; grades 6+ get a halo, 9 a white one"""
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
    if tier >= 6:
        halo = (255, 255, 255, 90) if tier == 9 else (a[0], a[1], a[2], 70)
        d.ellipse((0, 0, 15, 15), fill=halo)
    if shape == 'sword':
        d.line((3, 12, 12, 3), fill=OUT, width=3); d.line((3, 12, 12, 3), fill=c)
        d.line((3, 9, 6, 12), fill=a); d.point((2, 13), fill=a)
    elif shape == 'twin':
        d.line((2, 12, 11, 3), fill=c); d.line((4, 13, 13, 4), fill=a)
        d.line((2, 10, 4, 12), fill=OUT); d.line((4, 11, 6, 13), fill=OUT)
    elif shape == 'shield':
        d.polygon([(3, 3), (12, 3), (12, 8), (7, 13), (3, 8)], fill=c, outline=OUT); d.line((7, 4, 7, 11), fill=a)
    elif shape == 'gourd':
        d.ellipse((4, 7, 11, 14), fill=c, outline=OUT); d.ellipse((5, 3, 10, 8), fill=c, outline=OUT)
        d.line((7, 1, 8, 2), fill=a); d.line((4, 8, 11, 8), fill=a)
    elif shape == 'boots':
        d.polygon([(4, 3), (8, 3), (8, 10), (12, 10), (12, 13), (4, 13)], fill=c, outline=OUT); d.line((5, 7, 7, 7), fill=a)
    elif shape == 'bell':
        d.polygon([(7, 3), (11, 6), (12, 12), (3, 12), (4, 6)], fill=c, outline=OUT); d.point((7, 13), fill=a); d.line((4, 10, 11, 10), fill=a)
    elif shape == 'bag':
        d.ellipse((3, 5, 12, 14), fill=c, outline=OUT); d.line((5, 4, 10, 4), fill=a); d.line((6, 3, 9, 3), fill=OUT)
    elif shape == 'cauldron':
        d.ellipse((3, 5, 12, 12), fill=c, outline=OUT); d.line((2, 6, 13, 6), fill=a)
        d.line((4, 12, 4, 14), fill=OUT); d.line((11, 12, 11, 14), fill=OUT); d.line((7, 2, 7, 4), fill=(220, 220, 220, 160))
    elif shape == 'furnace':
        d.rectangle((4, 4, 11, 13), fill=c, outline=OUT); d.rectangle((6, 9, 9, 12), fill=a); d.polygon([(3, 4), (7, 1), (12, 4)], fill=c, outline=OUT)
    elif shape == 'brush':
        d.line((4, 13, 11, 4), fill=OUT, width=2); d.line((4, 13, 11, 4), fill=c); d.polygon([(10, 5), (13, 2), (12, 6)], fill=a)
    elif shape == 'ink':
        d.rectangle((3, 6, 12, 12), fill=c, outline=OUT); d.ellipse((5, 7, 10, 10), fill=OUT); d.point((7, 8), fill=a)
    elif shape == 'fan':
        d.pieslice((1, 3, 14, 16), 200, 340, fill=c, outline=OUT)
        for x in (4, 7, 10): d.line((7, 13, x, 5), fill=a)
    elif shape == 'disk':
        d.ellipse((2, 2, 13, 13), fill=c, outline=OUT); d.ellipse((5, 5, 10, 10), outline=a); d.point((7, 7), fill=a)
    elif shape == 'compass':
        d.ellipse((2, 2, 13, 13), fill=c, outline=OUT); d.line((7, 3, 8, 12), fill=a); d.point((7, 4), fill=(220, 30, 30, 255))
    elif shape == 'hammer':
        d.line((5, 13, 9, 6), fill=OUT, width=2); d.polygon([(6, 3), (13, 6), (11, 9), (4, 6)], fill=c, outline=OUT); d.point((9, 6), fill=a)
    elif shape == 'anvil':
        d.polygon([(2, 5), (13, 5), (11, 8), (10, 12), (5, 12), (4, 8)], fill=c, outline=OUT); d.line((4, 6, 11, 6), fill=a)
    elif shape == 'tablet':
        d.rounded_rectangle((3, 2, 12, 14), 2, fill=c, outline=OUT) if hasattr(d, 'rounded_rectangle') else d.rectangle((3, 2, 12, 14), fill=c, outline=OUT)
        d.line((5, 5, 10, 5), fill=a); d.line((5, 8, 10, 8), fill=a); d.line((5, 11, 10, 11), fill=a)
    elif shape == 'banner':
        d.line((4, 1, 4, 14), fill=OUT); d.polygon([(5, 2), (13, 2), (11, 6), (13, 10), (5, 10)], fill=c, outline=OUT); d.point((8, 6), fill=a)
    elif shape == 'flag':
        d.line((4, 1, 4, 14), fill=OUT); d.rectangle((5, 2, 12, 8), fill=c, outline=OUT); d.ellipse((7, 3, 10, 7), fill=a)
    elif shape == 'needles':
        for x in (4, 7, 10): d.line((x, 2, x + 2, 13), fill=c); d.point((x, 2), fill=a)
    elif shape == 'pearl':
        d.ellipse((4, 4, 11, 11), fill=c, outline=OUT); d.point((6, 6), fill=(255, 255, 255, 255)); d.point((9, 10), fill=a)
    elif shape == 'pearls':
        for (x, y) in ((3, 3), (8, 4), (5, 9), (10, 9)): d.ellipse((x, y, x + 4, y + 4), fill=c, outline=OUT); d.point((x + 1, y + 1), fill=a)
    elif shape == 'bowl':
        d.chord((2, 2, 13, 13), 0, 180, fill=c, outline=OUT); d.line((2, 7, 13, 7), fill=a); d.line((6, 13, 9, 13), fill=OUT)
    elif shape == 'mirror':
        d.ellipse((3, 2, 12, 11), fill=OUT); d.ellipse((4, 3, 11, 10), fill=c); d.point((6, 5), fill=(255, 255, 255, 255))
        d.line((7, 11, 7, 14), fill=a)
    elif shape == 'bamboo':
        d.rectangle((6, 1, 9, 14), fill=c, outline=OUT); d.line((6, 5, 9, 5), fill=OUT); d.line((6, 10, 9, 10), fill=OUT)
        d.line((11, 3, 12, 6), fill=a); d.line((12, 6, 11, 8), fill=a)
    elif shape == 'net':
        for i in range(3, 14, 3): d.line((i, 2, i, 13), fill=c); d.line((2, i, 13, i), fill=c)
        d.point((8, 8), fill=a)
    elif shape == 'seal':
        d.rectangle((3, 7, 12, 13), fill=c, outline=OUT); d.rectangle((6, 3, 9, 7), fill=c, outline=OUT); d.line((5, 10, 10, 10), fill=a)
    elif shape == 'cover':
        d.chord((2, 3, 13, 16), 180, 360, fill=c, outline=OUT); d.point((7, 2), fill=a); d.line((3, 9, 12, 9), fill=a)
    elif shape == 'boat':
        d.polygon([(1, 9), (14, 9), (11, 13), (4, 13)], fill=c, outline=OUT); d.line((7, 2, 7, 9), fill=OUT)
        d.polygon([(8, 3), (12, 8), (8, 8)], fill=a)
    elif shape == 'whip':
        d.line((3, 13, 6, 10), fill=OUT, width=2); d.line((6, 10, 12, 3), fill=c, width=2); d.point((12, 2), fill=a)
        for k in range(7, 12, 2): d.point((k, 13 - k + 2), fill=a)
    elif shape == 'scroll':
        d.rectangle((2, 4, 13, 11), fill=c, outline=OUT); d.line((2, 3, 2, 12), fill=a); d.line((13, 3, 13, 12), fill=a)
        d.line((5, 7, 10, 7), fill=OUT); d.line((5, 9, 9, 9), fill=OUT)
    elif shape == 'coins':
        for (x, y) in ((2, 8), (7, 9), (5, 3)): d.ellipse((x, y, x + 6, y + 6), fill=c, outline=OUT); d.rectangle((x + 2, y + 2, x + 4, y + 4), fill=OUT)
        d.point((12, 3), fill=a)
    elif shape == 'wheel':
        d.ellipse((2, 2, 13, 13), outline=c, width=2); d.line((7, 2, 7, 13), fill=c); d.line((2, 7, 13, 7), fill=c)
        d.point((7, 7), fill=a); d.point((1, 4), fill=a); d.point((14, 10), fill=a)
    elif shape == 'silk':
        d.line((2, 4, 13, 6), fill=c, width=2); d.line((2, 9, 13, 11), fill=c, width=2); d.point((5, 5), fill=a); d.point((10, 10), fill=a)
    elif shape == 'ball':
        d.ellipse((3, 3, 12, 12), fill=c, outline=OUT); d.line((3, 7, 12, 8), fill=a); d.line((7, 3, 8, 12), fill=a)
    elif shape == 'tree':
        d.line((7, 8, 7, 14), fill=OUT, width=2)
        for (x, y) in ((4, 3), (8, 2), (2, 6), (10, 6), (6, 5)): d.ellipse((x, y, x + 3, y + 3), fill=c)
        d.point((5, 4), fill=a); d.point((11, 7), fill=a)
    elif shape == 'lotus':
        for x in (3, 6, 9): d.polygon([(x, 12), (x + 2, 4), (x + 4, 12)], fill=c, outline=OUT)
        d.line((3, 12, 12, 12), fill=a)
    elif shape == 'taiji':
        d.ellipse((2, 2, 13, 13), fill=(240, 240, 240, 255), outline=OUT); d.pieslice((2, 2, 13, 13), 90, 270, fill=OUT)
        d.ellipse((5, 2, 10, 7), fill=OUT); d.ellipse((5, 8, 10, 13), fill=(240, 240, 240, 255))
        d.point((7, 4), fill=(240, 240, 240, 255)); d.point((7, 10), fill=OUT)
    elif shape == 'book':
        d.rectangle((3, 2, 12, 13), fill=c, outline=OUT); d.line((4, 2, 4, 13), fill=a); d.rectangle((7, 4, 10, 6), fill=a)
    elif shape == 'board':
        d.rectangle((2, 3, 13, 13), fill=c, outline=OUT)
        for k in (5, 8, 11): d.line((k, 3, k, 13), fill=OUT); d.line((2, k, 13, k), fill=OUT)
        d.point((5, 5), fill=(240, 240, 240, 255)); d.point((8, 8), fill=a)
    elif shape == 'slip':
        for x in (3, 6, 9): d.rectangle((x, 2, x + 2, 13), fill=c, outline=OUT)
        d.line((2, 5, 13, 5), fill=a); d.line((2, 10, 13, 10), fill=a)
    elif shape == 'dipper':
        for (x, y) in ((2, 4), (5, 3), (8, 4), (10, 7), (9, 10), (12, 12), (6, 11)): d.ellipse((x, y, x + 2, y + 2), fill=c)
        d.point((3, 5), fill=a)
    elif shape == 'map':
        d.polygon([(2, 3), (6, 2), (10, 3), (13, 2), (13, 12), (10, 13), (6, 12), (2, 13)], fill=c, outline=OUT)
        d.line((4, 6, 11, 9), fill=a); d.line((5, 10, 8, 5), fill=a)
    elif shape == 'light':
        cols = [(230, 40, 40, 255), (240, 200, 40, 255), (60, 200, 80, 255), (60, 120, 230, 255), (240, 240, 240, 255)]
        for k, cc in enumerate(cols): d.line((7, 13, 1 + k * 3, 2), fill=cc)
    elif shape == 'ship':
        d.polygon([(1, 8), (14, 8), (12, 12), (3, 12)], fill=c, outline=OUT); d.rectangle((5, 3, 10, 7), fill=a, outline=OUT)
        d.line((1, 13, 14, 13), fill=(120, 180, 255, 180))
    elif shape == 'jade':
        d.ellipse((2, 2, 13, 13), fill=c, outline=OUT); d.ellipse((6, 6, 9, 9), fill=(0, 0, 0, 0), outline=OUT); d.point((4, 5), fill=a)
    return im

BRZ, IRON, JADE, GOLD2, RED2, BLUE2, VIO2, BONE, WOOD, SILV, BLK = (180, 110, 50, 255), (110, 115, 125, 255), \
    (120, 200, 150, 255), (240, 200, 60, 255), (210, 50, 40, 255), (70, 120, 220, 255), (150, 80, 210, 255), \
    (225, 215, 190, 255), (140, 90, 50, 255), (200, 210, 225, 255), (40, 35, 50, 255)
WHT, CYN = (245, 245, 245, 255), (90, 220, 240, 255)
TREASURES = [  # Treasure.icon() 0..89 = (shape, colour, accent); the grade is icon // 10 + 1
    ('sword', SILV, CYN), ('shield', SILV, GOLD2), ('gourd', RED2, GOLD2), ('boots', WOOD, CYN), ('bell', BRZ, VIO2),
    ('bag', GOLD2, RED2), ('cauldron', BRZ, RED2), ('brush', WOOD, BLK), ('fan', RED2, GOLD2), ('compass', WOOD, GOLD2),
    ('sword', IRON, GOLD2), ('fan', GOLD2, WOOD), ('tablet', JADE, BLK), ('banner', BONE, BLK), ('needles', VIO2, WHT),
    ('pearl', BLUE2, CYN), ('furnace', JADE, RED2), ('ink', JADE, BLK), ('hammer', BLK, RED2), ('disk', WOOD, JADE),
    ('sword', SILV, BLUE2), ('bowl', VIO2, GOLD2), ('disk', JADE, BLUE2), ('bamboo', JADE, CYN), ('net', VIO2, WHT),
    ('mirror', GOLD2, SILV), ('cauldron', GOLD2, RED2), ('brush', WHT, CYN), ('furnace', RED2, GOLD2), ('disk', GOLD2, BLK),
    ('seal', GOLD2, RED2), ('cover', RED2, GOLD2), ('banner', BLK, RED2), ('flag', WHT, JADE), ('twin', WHT, BLK),
    ('boat', SILV, CYN), ('furnace', VIO2, GOLD2), ('brush', VIO2, BLK), ('cauldron', RED2, BLK), ('flag', BLUE2, GOLD2),
    ('twin', RED2, SILV), ('mirror', SILV, CYN), ('bag', VIO2, GOLD2), ('whip', GOLD2, CYN), ('scroll', BONE, BLUE2),
    ('sword', VIO2, BLK), ('cauldron', JADE, GOLD2), ('brush', GOLD2, BLK), ('furnace', WHT, RED2), ('disk', BLK, VIO2),
    ('dipper', GOLD2, WHT), ('coins', GOLD2, WHT), ('fan', RED2, VIO2), ('pearls', BLUE2, WHT), ('banner', GOLD2, RED2),
    ('banner', BLK, VIO2), ('furnace', BLK, CYN), ('brush', RED2, BLK), ('furnace', GOLD2, RED2), ('map', BONE, BLUE2),
    ('wheel', RED2, GOLD2), ('silk', CYN, WHT), ('gourd', RED2, VIO2), ('whip', GOLD2, RED2), ('cover', GOLD2, RED2),
    ('ship', SILV, GOLD2), ('furnace', GOLD2, WHT), ('book', BONE, GOLD2), ('anvil', SILV, GOLD2), ('disk', BLUE2, WHT),
    ('scroll', JADE, GOLD2), ('book', WOOD, GOLD2), ('ball', RED2, GOLD2), ('map', JADE, GOLD2), ('tree', JADE, GOLD2),
    ('light', WHT, WHT), ('cauldron', GOLD2, BLUE2), ('brush', SILV, GOLD2), ('furnace', BLUE2, GOLD2), ('board', WOOD, BLK),
    ('taiji', WHT, BLK), ('banner', VIO2, GOLD2), ('bell', GOLD2, BLK), ('sword', RED2, BLK), ('jade', JADE, WHT),
    ('lotus', BLK, VIO2), ('cauldron', BLK, WHT), ('slip', GOLD2, RED2), ('hammer', GOLD2, WHT), ('disk', BLK, WHT),
    # 0.18: the lower bosses' treasures (BossLoot), icons 90..94, grades 1..5
    ('lotus', WHT, JADE), ('compass', GOLD2, BLK), ('ball', BLUE2, CYN), ('pearls', RED2, BLK), ('wheel', GOLD2, RED2),
]
assert len(TREASURES) == 95
TIER_OF = lambda j: j // 10 + 1 if j < 90 else j - 89
need = (ROW + 15) * 16
if im.size[1] < need:
    big = Image.new('RGBA', (im.size[0], need)); big.paste(im, (0, 0)); im = big
im.paste(Image.new('RGBA', (256, 96)), (0, (ROW + 9) * 16))
for j, (sh, c, a) in enumerate(TREASURES):
    im.paste(treasure(sh, c, a, TIER_OF(j)), ((j % 16) * 16, (ROW + 9 + j // 16) * 16))
im.save(PNG)

# ---- 0.14: lower monsters' loot, ItemSpriteSheet.MONSTER_LOOT = xy(1, 48): materials +0..4, treasure materials +5..9 ----
def loot(kind):
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
    if kind == 'grass':      # 화혈초: red-veined blades
        for x, h in ((5, 3), (7, 1), (9, 2), (11, 4)):
            d.line((x, 13, x, h + 2), fill=(30, 20, 15, 255), width=2)
            d.line((x, 13, x, h + 2), fill=(170, 30, 40, 255))
        d.line((4, 13, 12, 13), fill=(80, 50, 30, 255))
    elif kind == 'sap':      # 목심수액: green drop in a vial
        d.rectangle((6, 2, 9, 4), fill=(140, 100, 60, 255))
        d.ellipse((3, 4, 12, 14), fill=(30, 20, 15, 255)); d.ellipse((4, 5, 11, 13), fill=(80, 190, 90, 255))
        d.point((6, 7), fill=(230, 255, 220, 255))
    elif kind == 'powder':   # 호미분말: a tied pouch with orange dust
        d.polygon([(4, 6), (11, 6), (13, 13), (2, 13)], fill=(30, 20, 15, 255))
        d.polygon([(5, 7), (10, 7), (12, 12), (3, 12)], fill=(240, 150, 60, 255))
        d.line((6, 5, 9, 5), fill=(120, 80, 40, 255)); d.point((7, 3), fill=(255, 220, 140, 255)); d.point((10, 2), fill=(255, 220, 140, 255))
    elif kind == 'marrow':   # 흑철골수: dark bone
        d.line((4, 12, 11, 4), fill=(30, 20, 15, 255), width=4)
        d.line((4, 12, 11, 4), fill=(90, 95, 110, 255), width=2)
        for c in ((3, 11), (5, 13), (10, 3), (12, 5)):
            d.ellipse((c[0] - 1, c[1] - 1, c[0] + 1, c[1] + 1), fill=(120, 125, 140, 255))
    elif kind == 'herb':     # 몽환영초: violet flower
        d.line((8, 14, 8, 7), fill=(60, 120, 60, 255))
        for c in ((6, 5), (10, 5), (8, 3), (8, 7)):
            d.ellipse((c[0] - 2, c[1] - 2, c[0] + 1, c[1] + 1), fill=(180, 120, 240, 255))
        d.point((8, 5), fill=(255, 250, 200, 255))
    elif kind == 'shard':    # 철검편: broken blade
        d.polygon([(3, 13), (6, 13), (12, 4), (10, 2)], fill=(30, 20, 15, 255))
        d.polygon([(4, 12), (6, 12), (11, 4), (10, 3)], fill=(200, 205, 220, 255))
        d.line((4, 12, 10, 3), fill=(255, 255, 255, 255))
    elif kind == 'rattan':   # 등나무: coiled vine
        d.ellipse((2, 3, 13, 13), outline=(30, 20, 15, 255), width=3)
        d.ellipse((3, 4, 12, 12), outline=(150, 110, 60, 255), width=1)
        d.ellipse((5, 6, 10, 10), outline=(90, 140, 60, 255), width=1)
    elif kind == 'pearl':    # 요주: glowing orange pearl
        d.ellipse((3, 3, 12, 12), fill=(30, 20, 15, 255)); d.ellipse((4, 4, 11, 11), fill=(255, 170, 70, 255))
        d.ellipse((5, 5, 7, 7), fill=(255, 245, 220, 255))
    elif kind == 'plate':    # 판금: iron plate with rivets
        d.rectangle((2, 4, 13, 12), fill=(30, 20, 15, 255)); d.rectangle((3, 5, 12, 11), fill=(110, 115, 130, 255))
        for c in ((4, 6), (11, 6), (4, 10), (11, 10)):
            d.point(c, fill=(220, 220, 230, 255))
    elif kind == 'core':     # 만년 고왕의 내단: golden core with a dark heart
        d.ellipse((2, 2, 13, 13), fill=(30, 20, 15, 255)); d.ellipse((3, 3, 12, 12), fill=(240, 190, 50, 255))
        d.ellipse((6, 6, 9, 9), fill=(90, 40, 110, 255)); d.point((5, 4), fill=(255, 250, 220, 255)); d.point((4, 5), fill=(255, 250, 220, 255))
    else:                    # 허상수정: pale crystal
        d.polygon([(8, 1), (12, 6), (8, 14), (4, 6)], fill=(30, 20, 15, 255))
        d.polygon([(8, 2), (11, 6), (8, 13), (5, 6)], fill=(200, 180, 255, 200))
        d.line((8, 3, 8, 11), fill=(250, 245, 255, 255))
    return im

LOOT = ['grass', 'sap', 'powder', 'marrow', 'herb', 'shard', 'rattan', 'pearl', 'plate', 'crystal', 'core']
need = (ROW + 16) * 16
if im.size[1] < need:
    big = Image.new('RGBA', (im.size[0], need)); big.paste(im, (0, 0)); im = big
im.paste(Image.new('RGBA', (256, 16)), (0, (ROW + 15) * 16))
for j, k in enumerate(LOOT):
    im.paste(loot(k), (j * 16, (ROW + 15) * 16))
im.save(PNG)
print('items.png', im.size)

# ---- 0.16: storage pouches (저물대), ItemSpriteSheet.STORAGE_POUCH = xy(1, 49), StoragePouch.tier 1..5 -> +0..4 ----
def pouch(cloth, tie, gem):
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
    d.polygon([(4, 5), (11, 5), (14, 13), (12, 15), (3, 15), (1, 13)], fill=(30, 20, 15, 255))
    d.polygon([(5, 6), (10, 6), (13, 13), (11, 14), (4, 14), (2, 13)], fill=cloth)
    d.line((3, 11, 12, 11), fill=tuple(max(0, v - 40) if i < 3 else 255 for i, v in enumerate(cloth)))
    d.polygon([(5, 1), (10, 1), (11, 4), (4, 4)], fill=(30, 20, 15, 255))
    d.polygon([(6, 2), (9, 2), (10, 3), (5, 3)], fill=cloth)
    d.line((4, 5, 11, 5), fill=tie)
    if gem is not None:
        d.ellipse((6, 8, 9, 11), fill=(30, 20, 15, 255)); d.rectangle((7, 9, 8, 10), fill=gem)
    return im

def world(sea, land, glow):
    # 소세계/대세계: a folded little world, an orb with seas, land and a halo
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
    d.ellipse((0, 0, 15, 15), fill=glow[:3] + (90,))
    d.ellipse((2, 2, 13, 13), fill=(20, 20, 35, 255))
    d.ellipse((3, 3, 12, 12), fill=sea)
    d.polygon([(4, 6), (7, 4), (9, 6), (7, 8)], fill=land)
    d.polygon([(8, 9), (11, 8), (11, 11), (9, 11)], fill=land)
    d.point((5, 4), fill=(255, 255, 255, 255)); d.point((4, 5), fill=(255, 255, 255, 200))
    return im

POUCHES = [
    ((150, 110, 70, 255), (90, 60, 30, 255), None),                       # 1 하품 저물대: plain hemp
    ((120, 150, 90, 255), (200, 180, 80, 255), None),                     # 2 중품 저물대: green, gold tie
    ((80, 110, 170, 255), (220, 200, 90, 255), (180, 230, 255, 255)),     # 3 상품 저물대: blue, jade
]
WORLDS = [
    ((60, 120, 200, 255), (90, 170, 80, 255), (150, 220, 255, 255)),      # 4 소세계
    ((120, 60, 180, 255), (230, 200, 90, 255), (255, 230, 140, 255)),     # 5 대세계
]
need = (ROW + 17) * 16
if im.size[1] < need:
    big = Image.new('RGBA', (im.size[0], need)); big.paste(im, (0, 0)); im = big
im.paste(Image.new('RGBA', (256, 16)), (0, (ROW + 16) * 16))
for j, (c, t, g) in enumerate(POUCHES):
    im.paste(pouch(c, t, g), (j * 16, (ROW + 16) * 16))
for j, (sea, land, glow) in enumerate(WORLDS):
    im.paste(world(sea, land, glow), ((len(POUCHES) + j) * 16, (ROW + 16) * 16))
im.save(PNG)
print('items.png', im.size)

# ---- 0.18: the lower bosses' materials, MONSTER_LOOT +11..15, and the thunder nest's shard at +21 (row 49, col 5) ----
def boss_loot(kind):
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
    O = (30, 20, 15, 255)
    if kind == 'lotus':        # 부패 지맥 연꽃: a murky pink lotus on dark water
        d.ellipse((2, 10, 13, 14), fill=(60, 70, 40, 255))
        for c in ((5, 8), (10, 8), (7, 5), (8, 9)):
            d.ellipse((c[0] - 2, c[1] - 2, c[0] + 2, c[1] + 2), fill=O)
        for c in ((5, 8), (10, 8), (7, 5), (8, 9)):
            d.ellipse((c[0] - 1, c[1] - 2, c[0] + 1, c[1] + 1), fill=(200, 130, 150, 255))
        d.point((7, 7), fill=(230, 220, 120, 255))
    elif kind == 'cloud':      # 둔갑 자운초: violet herb with a cloud wisp
        d.line((8, 14, 8, 6), fill=(70, 120, 70, 255))
        d.line((8, 10, 5, 8), fill=(70, 120, 70, 255)); d.line((8, 9, 11, 7), fill=(70, 120, 70, 255))
        d.ellipse((3, 1, 9, 5), fill=(170, 140, 230, 255)); d.ellipse((7, 2, 13, 6), fill=(200, 180, 250, 255))
    elif kind == 'stoneheart': # 천년 동력 영석심: a cut blue core in a bronze ring
        d.ellipse((2, 2, 13, 13), fill=O); d.ellipse((3, 3, 12, 12), fill=(180, 120, 60, 255))
        d.polygon([(8, 4), (11, 8), (8, 12), (5, 8)], fill=(90, 190, 255, 255))
        d.point((7, 6), fill=(255, 255, 255, 255))
    elif kind == 'soulflower': # 혈제 응혼화: a crimson flower with a ghostly heart
        d.line((8, 14, 8, 8), fill=(60, 90, 50, 255))
        for c in ((5, 6), (11, 6), (8, 3), (8, 8)):
            d.ellipse((c[0] - 2, c[1] - 2, c[0] + 2, c[1] + 2), fill=(170, 20, 40, 255))
        d.ellipse((7, 5, 9, 7), fill=(220, 220, 255, 255))
    elif kind == 'fruit':      # 삼재 겁화 선과: a fiery fruit with three flames
        d.ellipse((3, 5, 12, 14), fill=O); d.ellipse((4, 6, 11, 13), fill=(255, 120, 30, 255))
        d.ellipse((5, 7, 7, 9), fill=(255, 240, 160, 255))
        for x, c in ((5, (120, 220, 160, 255)), (8, (255, 80, 40, 255)), (11, (140, 170, 255, 255))):
            d.line((x, 5, x, 2), fill=c)
    else:                      # 뇌정 파편: a yellow thunder shard
        d.polygon([(9, 1), (4, 8), (8, 8), (6, 15), (12, 6), (8, 6)], fill=O)
        d.polygon([(9, 2), (5, 8), (8, 8), (7, 13), (11, 6), (8, 6)], fill=(255, 230, 90, 255))
    return im

for j, k in enumerate(['lotus', 'cloud', 'stoneheart', 'soulflower', 'fruit']):
    im.paste(Image.new('RGBA', (16, 16)), ((11 + j) * 16, (ROW + 15) * 16))
    im.paste(boss_loot(k), ((11 + j) * 16, (ROW + 15) * 16))
im.paste(Image.new('RGBA', (16, 16)), (5 * 16, (ROW + 16) * 16))
im.paste(boss_loot('thunder'), (5 * 16, (ROW + 16) * 16))
im.save(PNG)
print('items.png', im.size)

# ---- 0.22: 영물낭 (spirit satchel), ItemSpriteSheet.SPIRIT_SATCHEL = row 49 col 6 ----
def satchel():
    im = Image.new('RGBA', (16, 16)); d = ImageDraw.Draw(im)
    O = (30, 20, 15, 255)
    d.polygon([(3, 5), (12, 5), (14, 14), (1, 14)], fill=O)
    d.polygon([(4, 6), (11, 6), (13, 13), (2, 13)], fill=(70, 130, 80, 255))      # jade-green cloth
    d.line((3, 10, 12, 10), fill=(50, 100, 60, 255))
    d.rectangle((5, 2, 10, 5), fill=O); d.rectangle((6, 3, 9, 4), fill=(70, 130, 80, 255))
    d.line((4, 5, 11, 5), fill=(220, 190, 90, 255))                                # gold cord
    d.line((7, 8, 7, 12), fill=(120, 200, 110, 255))                               # a leaf
    d.ellipse((7, 7, 10, 10), fill=(140, 220, 120, 255))
    d.rectangle((3, 11, 5, 13), fill=(230, 210, 140, 255)); d.point((4, 12), fill=(200, 40, 40, 255))  # a talisman tip
    return im

im.paste(Image.new('RGBA', (16, 16)), (6 * 16, (ROW + 16) * 16))
im.paste(satchel(), (6 * 16, (ROW + 16) * 16))
im.save(PNG)
print('items.png', im.size)
