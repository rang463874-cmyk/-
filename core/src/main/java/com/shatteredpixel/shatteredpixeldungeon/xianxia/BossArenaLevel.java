/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Imp;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.ImpShopRoom;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.LowerBosses;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.UpperMobs;
import com.watabou.noosa.audio.Music;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Xianxia 0.18: the lower realm's boss floors (5, 10, 15, 20, 25), replacing the vanilla boss levels (owner's boss
 * book). One square hall in the region's tiles, the way down at the bottom, the way up at the top behind the boss;
 * the boss waits in the middle and seals the floor once it fights. Each floor has its boss's features: purifying
 * stones in a polluted pool (5), the eight gates (10), three power towers (15), the blood altar (20), four pillars
 * of cover under the tribulation clouds (25). Floor 20 keeps the imp's shop beside the hall.
 */
public class BossArenaLevel extends Level {

	public static final int W = 21, H = 25;
	public static final int LEFT = 2, TOP = 4, RIGHT = 18, BOTTOM = 20;
	public static final int CX = 10, CY = 12;

	private ImpShopRoom impShop;

	{
		color1 = 0x403020;
		color2 = 0x908060;
		viewDistance = 10;
	}

	/** the map's width on the current depth (floor 20 is wider for the imp's shop); fine during build too */
	public static int mapWidth() {
		return Dungeon.depth == 20 ? 30 : W;
	}

	public static int cell(int x, int y) {
		return x + y * mapWidth();
	}

	public static int center() {
		return cell(CX, CY);
	}

	public static int entranceCell() {
		return cell(CX, BOTTOM + 2);
	}

	public static int exitCell() {
		return cell(CX, TOP - 2);
	}

	/** floor 5: the purifying spirit stones (정화 영석) */
	public static int[] purifyCells() {
		return new int[]{cell(CX - 5, CY - 5), cell(CX + 5, CY - 5), cell(CX - 5, CY + 5), cell(CX + 5, CY + 5), cell(CX, CY + 6)};
	}

	/** floor 10: the eight gates (팔문), in the order 휴 생 상 두 경(景) 사 경(驚) 개, round the hall */
	public static int[] gateCells() {
		return new int[]{cell(CX, BOTTOM - 1), cell(LEFT + 1, BOTTOM - 1), cell(LEFT + 1, CY), cell(LEFT + 1, TOP + 1),
				cell(CX, TOP + 1), cell(RIGHT - 1, TOP + 1), cell(RIGHT - 1, CY), cell(RIGHT - 1, BOTTOM - 1)};
	}

	/** floor 15: the metal, fire and thunder towers */
	public static int[] towerCells() {
		return new int[]{cell(LEFT + 1, TOP + 1), cell(RIGHT - 1, TOP + 1), cell(RIGHT - 1, BOTTOM - 1)};
	}

	/** floor 25: where the three calamity remnants rise */
	public static int[] remnantCells() {
		return new int[]{cell(CX - 6, CY - 4), cell(CX + 6, CY - 4), cell(CX, CY + 6)};
	}

	public static int[] pillarCells() {
		return new int[]{cell(CX - 3, CY - 3), cell(CX + 3, CY - 3), cell(CX - 3, CY + 3), cell(CX + 3, CY + 3)};
	}

	/** open tiles along the hall's walls, for summons that walk to the middle */
	public static ArrayList<Integer> edgeCells() {
		ArrayList<Integer> out = new ArrayList<>();
		for (int x = LEFT; x <= RIGHT; x++) {
			out.add(cell(x, TOP));
			out.add(cell(x, BOTTOM));
		}
		for (int y = TOP + 1; y < BOTTOM; y++) {
			out.add(cell(LEFT, y));
			out.add(cell(RIGHT, y));
		}
		return out;
	}

	public static boolean inHall(int c) {
		int w = mapWidth();
		int x = c % w, y = c / w;
		return x >= LEFT && x <= RIGHT && y >= TOP && y <= BOTTOM;
	}

	public static boolean active() {
		return Dungeon.level instanceof BossArenaLevel;
	}

	private static int region() {
		return Math.min(5, Math.max(1, Dungeon.depth / 5));
	}

	@Override
	public String tilesTex() {
		switch (region()) {
			case 1: return Assets.Environment.TILES_SEWERS;
			case 2: return Assets.Environment.TILES_PRISON;
			case 3: return Assets.Environment.TILES_CAVES;
			case 4: return Assets.Environment.TILES_CITY;
			default: return Assets.Environment.TILES_HALLS;
		}
	}

	@Override
	public String waterTex() {
		switch (region()) {
			case 1: return Assets.Environment.WATER_SEWERS;
			case 2: return Assets.Environment.WATER_PRISON;
			case 3: return Assets.Environment.WATER_CAVES;
			case 4: return Assets.Environment.WATER_CITY;
			default: return Assets.Environment.WATER_HALLS;
		}
	}

	@Override
	public void playLevelMusic() {
		boolean boss = UpperMobs.bossAlive(this);
		switch (region()) {
			case 1: Music.INSTANCE.play(boss ? Assets.Music.SEWERS_BOSS : Assets.Music.SEWERS_TENSE, true); break;
			case 2: Music.INSTANCE.play(boss ? Assets.Music.PRISON_BOSS : Assets.Music.PRISON_TENSE, true); break;
			case 3: Music.INSTANCE.play(boss ? Assets.Music.CAVES_BOSS : Assets.Music.CAVES_TENSE, true); break;
			case 4: Music.INSTANCE.play(boss ? Assets.Music.CITY_BOSS : Assets.Music.CITY_TENSE, true); break;
			default: Music.INSTANCE.play(boss ? Assets.Music.HALLS_BOSS : Assets.Music.HALLS_TENSE, true); break;
		}
	}

	private void put(int x, int y, int t) {
		map[x + y * mapWidth()] = t;
	}

	@Override
	protected boolean build() {
		int w = mapWidth();
		setSize(w, H);
		for (int i = 0; i < length(); i++) map[i] = Terrain.WALL;
		for (int y = TOP; y <= BOTTOM; y++) {
			for (int x = LEFT; x <= RIGHT; x++) {
				put(x, y, Random.Int(9) == 0 ? Terrain.EMPTY_DECO : Terrain.EMPTY);
			}
		}
		//the ways in and out
		put(CX, TOP - 1, Terrain.EMPTY);
		put(CX, TOP - 2, Terrain.EXIT);
		put(CX, BOTTOM + 1, Terrain.EMPTY);
		put(CX, BOTTOM + 2, Terrain.ENTRANCE);

		switch (Dungeon.depth) {
			case 5: //a polluted pool: water and mud everywhere but the purifying stones
				for (int y = TOP; y <= BOTTOM; y++) {
					for (int x = LEFT; x <= RIGHT; x++) {
						if (Random.Int(5) < 2) put(x, y, Terrain.WATER);
						else if (Random.Int(6) == 0) put(x, y, Terrain.GRASS);
					}
				}
				for (int c : purifyCells()) map[c] = Terrain.EMPTY_SP;
				break;
			case 10: //a pavilion: eight gate tiles, pillars round the middle
				for (int c : gateCells()) map[c] = Terrain.EMPTY_SP;
				for (int c : pillarCells()) map[c] = Terrain.STATUE;
				break;
			case 15: //ruins of an old foundry
				for (int i = 0; i < 14; i++) {
					int x = Random.IntRange(LEFT + 2, RIGHT - 2), y = Random.IntRange(TOP + 2, BOTTOM - 2);
					if (Math.abs(x - CX) + Math.abs(y - CY) > 3) put(x, y, Terrain.EMBERS);
				}
				put(CX - 4, CY, Terrain.STATUE);
				put(CX + 4, CY, Terrain.STATUE);
				break;
			case 20: //the great temple: a blood circle round the altar
				for (int y = CY - 2; y <= CY + 2; y++) {
					for (int x = CX - 2; x <= CX + 2; x++) {
						if (Math.abs(x - CX) == 2 || Math.abs(y - CY) == 2) put(x, y, Terrain.EMPTY_SP);
					}
				}
				put(CX, CY, Terrain.PEDESTAL);
				for (int c : pillarCells()) map[c] = Terrain.EMPTY;
				put(CX - 6, CY - 6, Terrain.STATUE);
				put(CX + 6, CY - 6, Terrain.STATUE);
				put(CX - 6, CY + 6, Terrain.STATUE);
				put(CX + 6, CY + 6, Terrain.STATUE);
				buildShop();
				break;
			default: //25: the altar of the tribulation, embers in a ring, four pillars of cover
				for (int y = TOP; y <= BOTTOM; y++) {
					for (int x = LEFT; x <= RIGHT; x++) {
						int dx = x - CX, dy = y - CY, r2 = dx * dx + dy * dy;
						if (r2 >= 49 && r2 <= 56) put(x, y, Terrain.EMBERS);
					}
				}
				for (int c : pillarCells()) map[c] = Terrain.STATUE;
				break;
		}

		transitions.add(new LevelTransition(this, entranceCell(), LevelTransition.Type.REGULAR_ENTRANCE));
		transitions.add(new LevelTransition(this, exitCell(), LevelTransition.Type.REGULAR_EXIT));
		return true;
	}

	//floor 20: the imp's shop, a room east of the hall that fills once the boss is dead and the imp's quest is done
	private void buildShop() {
		for (int y = 7; y <= H - 2; y++) {
			for (int x = RIGHT + 2; x <= RIGHT + 9; x++) put(x, y, Terrain.EMPTY_SP);
		}
		put(RIGHT + 1, 10, Terrain.DOOR);
		impShop = new ImpShopRoom();
		impShop.set(RIGHT + 1, 6, RIGHT + 10, 14);
		put((impShop.left + impShop.right) / 2, 10, Terrain.PEDESTAL);
		impShop.paint(this);
	}

	/** LowerBoss.die: the shop opens */
	public void onBossDefeated() {
		if (impShop != null && Imp.Quest.earnedShop() && !impShop.shopSpawned()) spawnShop();
	}

	private void spawnShop() {
		while (impShop.spacesNeeded() >= 7 * (impShop.height() - 2) && impShop.bottom < H - 1) impShop.bottom++;
		impShop.spawnShop(this);
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	protected void createMobs() {
		Mob boss = LowerBosses.forDepth(Dungeon.depth);
		if (boss == null) return;
		boss.pos = center();
		if (Dungeon.depth == 20 || solid[boss.pos]) boss.pos = cell(CX, CY - 3);
		mobs.add(boss);
		if (Dungeon.depth == 15) {
			int[] towers = towerCells();
			for (int i = 0; i < towers.length; i++) {
				LowerBosses.PowerTower t = new LowerBosses.PowerTower();
				t.kind = i;
				t.pos = towers[i];
				mobs.add(t);
			}
		}
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	protected void createItems() {
	}

	@Override
	public int randomRespawnCell(Char ch) {
		for (int i = 0; i < 50; i++) {
			int c = cell(Random.IntRange(LEFT, RIGHT), Random.IntRange(CY + 3, BOTTOM));
			if (passable[c] && Actor.findChar(c) == null) return c;
		}
		return cell(CX, BOTTOM + 1);
	}

	private static final String IMP_SHOP = "imp_shop";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		if (impShop != null) bundle.put(IMP_SHOP, impShop);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(IMP_SHOP)) {
			impShop = (ImpShopRoom) bundle.get(IMP_SHOP);
			if (Imp.Quest.earnedShop() && !impShop.shopSpawned() && !UpperMobs.bossAlive(this)) spawnShop();
		}
	}
}
