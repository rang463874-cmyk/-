/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * Xianxia: 윤회 비경 (the samsara realm), only for reborn heroes (Rebirth.Content.SAMSARA). On one floor of every
 * region (GATE_DEPTHS) a gate of rebirth (SamsaraGate, a visible trap) opens somewhere on the hero's first visit;
 * stepping on it leads to a side floor (branch BRANCH, SamsaraLevel) where an echo of the hero's past life waits
 * (mobs/PastLifeEcho). Beating it gives the boss rewards plus insight into every art. The gate is spent after.
 */
public class Samsara {

	public static final int BRANCH = 7;
	public static final int[] GATE_DEPTHS = {3, 8, 13, 18, 23, 29, 34, 39, 44};
	public static final float ART_INSIGHT = 25f;

	public static boolean gateDepth(int depth) {
		for (int d : GATE_DEPTHS) if (d == depth) return true;
		return false;
	}

	/** the per-run record, kept on the hero */
	public static class State extends Buff {
		{
			revivePersists = true;
		}

		public java.util.HashSet<Integer> gates = new java.util.HashSet<>();
		public java.util.HashSet<Integer> cleared = new java.util.HashSet<>();

		@Override
		public boolean act() {
			diactivate();
			return true;
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("gates", toArray(gates));
			bundle.put("cleared", toArray(cleared));
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			gates.clear();
			cleared.clear();
			if (bundle.contains("gates")) for (int d : bundle.getIntArray("gates")) gates.add(d);
			if (bundle.contains("cleared")) for (int d : bundle.getIntArray("cleared")) cleared.add(d);
		}

		private static int[] toArray(java.util.HashSet<Integer> set) {
			int[] a = new int[set.size()];
			int i = 0;
			for (int d : set) a[i++] = d;
			return a;
		}
	}

	public static State state(Hero h) {
		State s = h.buff(State.class);
		return s != null ? s : Buff.affect(h, State.class);
	}

	public static boolean cleared(int depth) {
		return Dungeon.hero != null && state(Dungeon.hero).cleared.contains(depth);
	}

	/** every hero turn: opens this floor's gate on the first visit */
	public static void tick(Hero h) {
		if (Dungeon.branch != 0 || !gateDepth(Dungeon.depth) || !Rebirth.unlocked(Rebirth.Content.SAMSARA)) return;
		if (!(Dungeon.level instanceof RegularLevel)) return;
		State s = state(h);
		if (s.gates.contains(Dungeon.depth)) return;
		Level level = Dungeon.level;
		int cell = -1;
		for (int tries = 0; tries < 500 && cell == -1; tries++) {
			int c = Random.Int(level.length());
			if (level.map[c] != Terrain.EMPTY || level.heaps.get(c) != null || Actor.findChar(c) != null
					|| level.getTransition(c) != null || level.traps.get(c) != null) continue;
			if (level.distance(c, h.pos) < 4) continue;
			cell = c;
		}
		if (cell == -1) return; //try again next turn
		s.gates.add(Dungeon.depth);
		level.setTrap(new SamsaraGate().reveal(), cell);
		Level.set(cell, Terrain.TRAP);
		GameScene.updateMap(cell);
		GLog.p(Messages.get(Samsara.class, "gate_opened"));
	}

	public static void travel() {
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = Dungeon.depth;
		InterlevelScene.returnBranch = BRANCH;
		InterlevelScene.returnPos = SamsaraLevel.arrivalCell();
		Game.switchScene(InterlevelScene.class);
	}

	/** the echo fell */
	public static void onCleared(Hero h) {
		state(h).cleared.add(Dungeon.depth);
		ArtsBook book = ArtsBook.get(h);
		for (Art a : Art.values()) book.addExp(a, ART_INSIGHT * Rebirth.artsMult());
		GLog.p(Messages.get(Samsara.class, "cleared", Math.round(ART_INSIGHT)));
	}
}
