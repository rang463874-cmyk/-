/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Qi;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Xianxia: 교룡왕 (flood dragon king), the yao boss of floor 31. Tail sweeps around it, rolling torrents that
//leave water behind, calls wolves and hawks; enraged, it heals while it lies in water.
public class FloodDragonKing extends UpperBoss {
	{ spriteClass = NpcSprites.UpFloodDragonKing.class; }
	private static final int TAIL = 0, TORRENT = 1, CALL = 2;
	@Override public Faction faction() { return Faction.YAO; }
	@Override public int tintColor() { return 0x30A0B0; }
	@Override public float tintScale() { return 1.6f; }
	@Override protected float hpFactor() { return 1.1f; }
	@Override protected int skillCount() { return 3; }
	@Override protected String skillKey(int s) { return s == TAIL ? "tail" : s == TORRENT ? "torrent" : "call"; }
	@Override protected int cooldown(int s) { return s == CALL ? 9 : 4; }
	@Override protected int[] prepare(int s, Char target) {
		if (s == TAIL) return Dungeon.level.distance(pos, target.pos) <= 2 ? donut(1, 2) : null;
		if (s == CALL) return countMinions() < 4 && !freeNeighbours().isEmpty() ? new int[0] : null;
		return null;
	}
	@Override protected int[][] prepareWaves(int s, Char target) {
		if (s != TORRENT) return null;
		if (Dungeon.level.distance(pos, target.pos) < 2) return new int[0][];
		return bandWaves(target.pos, 9, 2);
	}
	@Override protected void release(int s, int[] cells) {
		if (s == TAIL) {
			for (int c : cells) {
				Char ch = strike(c, 1.2f);
				if (ch != null && ch.isAlive()) Buff.prolong(ch, Cripple.class, 3f);
				CellEmitter.get(c).burst(Speck.factory(Speck.DUST), 3);
			}
		} else if (s == TORRENT) {
			for (int c : cells) {
				strike(c, 1f);
				int t = Dungeon.level.map[c];
				if (t == Terrain.EMPTY || t == Terrain.GRASS || t == Terrain.EMPTY_DECO || t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS) {
					Dungeon.level.set(c, Terrain.WATER);
					GameScene.updateMap(c);
				}
				CellEmitter.get(c).burst(Speck.factory(Speck.STEAM), 3);
			}
		} else {
			ArrayList<Integer> free = freeNeighbours();
			for (int i = 0; i < 2 && !free.isEmpty(); i++) {
				UpperMob m = Random.Int(2) == 0 ? new BloodWolf() : new ThunderHawk();
				markMinion(m);
				summon(m, free.remove(Random.Int(free.size())));
			}
		}
	}
	@Override protected boolean act() {
		if (enraged() && isAlive() && Dungeon.level.water[pos] && HP < HT) {
			int heal = Math.max(1, HT / 50);
			HP = Math.min(HT, HP + heal);
			if (sprite != null) sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
		}
		return super.act();
	}
}
