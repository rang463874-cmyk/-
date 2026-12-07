/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.PastLifeEcho;
import com.watabou.utils.Random;

/**
 * Xianxia: the samsara realm (branch Samsara.BRANCH, same depth as its gate): a round hall with a ring of embers
 * in the region's tiles, where the past-life echo waits in the middle. The stairs lead back to the floor's exit.
 */
public class SamsaraLevel extends Level {

	private static final int W = 17, H = 17;
	private static final int LEFT = 2, TOP = 2, RIGHT = 14, BOTTOM = 14;

	{
		color1 = 0x302050;
		color2 = 0x8060c0;
		viewDistance = 8;
	}

	public static int arrivalCell() {
		return BOTTOM * W + W / 2;
	}

	public static int portalCell() {
		return (BOTTOM + 1) * W + W / 2;
	}

	private static int centerCell() {
		return ((TOP + BOTTOM) / 2 - 1) * W + W / 2;
	}

	private static int region() {
		if (XianxiaHooks.isUpper(Dungeon.depth)) return 4;
		return Math.min(5, Math.max(1, (Dungeon.depth + 4) / 5));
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
	protected boolean build() {
		setSize(W, H);
		for (int i = 0; i < length(); i++) map[i] = Terrain.WALL;
		int cx = W / 2, cy = (TOP + BOTTOM) / 2 - 1;
		for (int y = TOP; y <= BOTTOM; y++) {
			for (int x = LEFT; x <= RIGHT; x++) {
				int dx = x - cx, dy = y - cy;
				int r2 = dx * dx + dy * dy;
				if (r2 > 46) continue;
				map[y * W + x] = Random.Int(7) == 0 ? Terrain.EMPTY_DECO : Terrain.EMPTY;
				if (r2 >= 30 && r2 <= 34) map[y * W + x] = Terrain.EMBERS;
			}
		}
		for (int y = cy; y <= BOTTOM; y++) if (map[y * W + cx] == Terrain.WALL) map[y * W + cx] = Terrain.EMPTY;
		int[] pillars = {(cy - 3) * W + cx - 3, (cy - 3) * W + cx + 3, (cy + 3) * W + cx - 3, (cy + 3) * W + cx + 3};
		for (int p : pillars) map[p] = Terrain.STATUE;
		map[centerCell()] = Terrain.EMPTY_SP;

		map[portalCell()] = Terrain.ENTRANCE;
		transitions.add(new LevelTransition(this, portalCell(), LevelTransition.Type.BRANCH_ENTRANCE,
				Dungeon.depth, 0, LevelTransition.Type.REGULAR_EXIT));
		return true;
	}

	@Override
	public Mob createMob() {
		return null;
	}

	@Override
	protected void createMobs() {
		if (Samsara.cleared(Dungeon.depth)) return;
		PastLifeEcho echo = new PastLifeEcho();
		echo.pos = centerCell();
		mobs.add(echo);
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
		return arrivalCell() - W;
	}
}
