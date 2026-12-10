#!/usr/bin/env python3
"""NPC sheets from the owner's pixel-art pictures (Gemini output, 1024px, flat grey-blue background, sparkle mark).

Input:  tools/xianxiaart/npc_art/<name>.png
Output: core/src/main/assets/sprites/xianxia_<name>.png: one row of FRAMES frames (fw x fh each):
          0 idle, 1 idle (breathing: body 1px down), 2 attack wind-up (1px back), 3 attack (2px forward),
          4 die (squashed to 2/3), 5 die (squashed to 1/3)
        tools/xianxiaart/npc_art/preview.png (every sheet x4 on grey)
Read by xianxia/mobs/NpcSprites (frame width = texture width / 6, drawn scaled to a target height).
Re-run after adding or changing pictures: python3 tools/xianxiaart/make_npc_sprites.py
"""
import os
import sys

import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, ROOT)
import make_hero_sprites as hero  # noqa: E402  (native_pitch)

ART = os.path.join(ROOT, "npc_art")
OUT = os.path.join(ROOT, "..", "..", "core", "src", "main", "assets", "sprites")
FRAMES = 6

# source px per art pixel, found by eye (the autocorrelation locks on the wrong multiple for some pictures)
PICTURES = {
    "orthodox_merchant": 16.0,   # 만보루 집사
    "demonic_merchant": 12.0,    # 암시장 귀면상인
    "yao_merchant": 12.0,        # 만요 상회 대장 (normal form)
    "yao_beast": 12.0,           # 만요 상회 대장 (beast form)
    # 0.21.6: the five lower bosses
    "boss_rotmire": 16.0,        # 부패 용맥의 탕괴 (floor 5)
    "boss_qimen": 16.0,          # 기문 둔갑 도사 (floor 10)
    "boss_puppet": 16.0,         # 천공 고철 영괴 (floor 15)
    "boss_blood": 16.0,          # 만혼 혈제 (floor 20)
    "boss_calamity": 12.0,       # 겁화 천존 (floor 25)
    # 0.21.7: lower-realm monsters (docs/MONSTER_ART_TODO.md 1..6); None = the detected pitch
    "mob_bandit": 16.0,          # 산적 수련생
    "mob_vine": None,            # 목령 덩굴괴
    "mob_qifox": 12.0,           # 식기 요호
    "mob_ironbear": 12.0,        # 철갑 웅괴
    "mob_illusion": 12.0,        # 환영 술사 (and its clones)
    "mob_straggler": 12.0,       # 검수 패잔병
    # 0.21.8: 7..11 (green screen; the golem and its flag came as one picture, split at x 1000)
    "mob_bloodshade": None,      # 혈영마 (and its ghost)
    "mob_leygolem": None,        # 지맥 석괴
    "mob_leyflag": None,         # 진기
    "mob_pillmutant": None,      # 단독 변이체
    "mob_hexer": None,           # 백골도인
    "mob_thunderjiao": 12.0,     # 뇌전교
    # 0.22.2: 12, 13 and the four symbols event room (grey backgrounds; the corner sparkle painted out when copied)
    "mob_avatar": None,          # 천마의 화신
    "mob_remnant": None,         # 태고 고신의 잔재
    "mob_guardian": None,        # 사상 진법 수호자
    "statue_dragon": None,       # 청룡 석상
    "statue_tiger": None,        # 백호 석상
    "statue_bird": None,         # 주작 석상
    "statue_tortoise": None,     # 현무 석상
    "brazier": None,             # 청명향 화로
    "gu_jar": None,              # 만독 고독의 항아리
    "gu_insect": None,           # 고충
    "gu_king": None,             # 만년 고왕
    "power_tower": None,         # 동력탑
    "pilgrim_a": None,           # 광신 수련생 (1)
    "pilgrim_b": None,           # 광신 수련생 (2)
    "ghost_soldier": None,       # 원혼 병사
    "remnant_wind": None,        # 풍재 잔상
    "remnant_fire": None,        # 화재 잔상
    "remnant_thunder": None,     # 뇌재 잔상
    "sword_cultivator": None,    # 검수
    "up_talisman": None,         # 부록사 (from here on: chunky pixel art at vanilla dot size)
    "up_formation": None,        # 진법사
    "up_bloodcult": None,        # 혈마 수사
    "up_corpse": None,           # 연시 수사
    "up_jiangshi": None,         # 강시
    "up_souldevourer": None,     # 탈혼 수사
    "up_bloodwolf": None,        # 혈랑
    "up_ninetail": None,         # 구미호
    "boss_flooddragon": None,    # 교룡왕
    "boss_bloodsea": None,       # 혈해마존
    "boss_swordimmortal": None,  # 검선
    "up_thunderhawk": None,      # 뇌응
    "bagua_pillar": None,        # 팔괘 진법 기둥
    "blood_doll": None,          # 혈영 인형
    "orthodox_pursuer": None,    # 만보루 호법
    "demonic_pursuer": None,     # 암시장 추살자
    "yao_hunter": None,          # 만요 상회 사냥꾼
    "spirit_fox": None,          # 야생 영호
    "iron_cub": None,            # 철갑 아기곰
    "summon_golem": None,        # 석괴
    "summon_flower": None,       # 화정
    "summon_insect": None,       # 독충
    "summon_wraith": None,       # 원귀
    "inner_beast": None,         # 심상 영수
    "rift_core": None,           # 균열 코어
    "echo": None,                # 과거 잔상
    "lightning_rod": None,       # 피뢰 영석
}

# islands smaller than this share of the biggest part are dropped (default 3%); the guardian's four orbs and the
# remnant's floating shards are parts of the picture
ISLAND = {"mob_guardian": 0.002, "mob_remnant": 0.004}


def cut(a, island=0.03):
    """RGBA: the flat background cleared by colour distance only (white robes stay), specks dropped."""
    border = np.concatenate([a[0], a[-1], a[:, 0], a[:, -1]]).astype(int)
    bg = np.median(border, 0)
    keep = np.abs(a.astype(int) - bg).sum(2) >= 45
    if bg[1] - max(bg[0], bg[2]) > 100:
        # 0.21.8: a green screen; its blend into the edges is dropped too (teal keeps its blue, yellow its red)
        ai = a.astype(int)
        keep &= ~(ai[..., 1] - np.maximum(ai[..., 0], ai[..., 2]) > 50)
    rows, cols = keep.shape
    lab = np.zeros((rows, cols), int)
    sizes = {}
    n = 0
    for r in range(rows):
        for c in range(cols):
            if keep[r, c] and not lab[r, c]:
                n += 1
                st, cnt = [(r, c)], 0
                while st:
                    y, x = st.pop()
                    if y < 0 or x < 0 or y >= rows or x >= cols or not keep[y, x] or lab[y, x]:
                        continue
                    lab[y, x] = n
                    cnt += 1
                    st += [(y + 1, x), (y - 1, x), (y, x + 1), (y, x - 1)]
                sizes[n] = cnt
    big = max(sizes.values())
    for k, sz in sizes.items():
        if sz < big * island:
            keep[lab == k] = False
    out = np.zeros((rows, cols, 4), np.uint8)
    out[..., :3] = a
    out[..., 3] = keep * 255
    ys, xs = np.where(keep)
    return out[ys.min():ys.max() + 1, xs.min():xs.max() + 1]


def squash(a, share):
    h = a.shape[0]
    keep = max(1, round(h * share))
    idx = np.linspace(0, h - 1, keep).round().astype(int)
    return a[idx]


def put(frame, art, dx=0, dy=0):
    """art bottom-centred in the frame, shifted by dx/dy"""
    fh, fw = frame.shape[:2]
    h, w = art.shape[:2]
    x0 = (fw - w) // 2 + dx
    y0 = fh - h + dy
    for y in range(h):
        for x in range(w):
            if art[y, x, 3] and 0 <= y0 + y < fh and 0 <= x0 + x < fw:
                frame[y0 + y, x0 + x] = art[y, x]
    return frame


def breathe(art):
    """the upper body 1px lower (the bottom quarter, the feet, stays)"""
    h = art.shape[0]
    feet = max(2, h // 4)
    out = np.zeros_like(art)
    out[h - feet:] = art[h - feet:]
    out[1:h - feet + 1] = np.where(art[:h - feet, :, 3:4] > 0, art[:h - feet], out[1:h - feet + 1])
    return out


def sheet(art):
    h, w = art.shape[:2]
    fw, fh = w + 4, h + 1
    frames = [np.zeros((fh, fw, 4), np.uint8) for _ in range(FRAMES)]
    put(frames[0], art)
    put(frames[1], breathe(art))
    put(frames[2], art, dx=-1)
    put(frames[3], art, dx=2)
    put(frames[4], squash(art, 2 / 3))
    put(frames[5], squash(art, 1 / 3))
    return np.concatenate(frames, 1), fw, fh


def main():
    previews = []
    for name, pitch in PICTURES.items():
        art = cut(hero.native_pitch(os.path.join(ART, name + ".png"), pitch), ISLAND.get(name, 0.03))
        sh, fw, fh = sheet(art)
        Image.fromarray(sh, "RGBA").save(os.path.join(OUT, "xianxia_" + name + ".png"))
        previews.append(sh)
        print("built", name, "frame", fw, "x", fh)
    pw = max(p.shape[1] for p in previews)
    ph = sum(p.shape[0] + 2 for p in previews)
    prev = Image.new("RGBA", (pw, ph), (90, 90, 90, 255))
    y = 0
    for p in previews:
        prev.alpha_composite(Image.fromarray(p, "RGBA"), (0, y))
        y += p.shape[0] + 2
    prev.resize((pw * 4, ph * 4), Image.NEAREST).save(os.path.join(ART, "preview.png"))


if __name__ == "__main__":
    main()
