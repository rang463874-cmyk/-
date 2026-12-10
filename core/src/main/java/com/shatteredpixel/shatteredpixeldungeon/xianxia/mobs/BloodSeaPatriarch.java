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

//Xianxia: 혈해마존 (blood sea patriarch), the demonic boss of floor 36. A sea of blood on a chessboard, a soul
//chain that drags the hero in and tears out qi, refined corpses; enraged, it devours its own corpses to heal.
public class BloodSeaPatriarch extends UpperBoss {
	{
		spriteClass = NpcSprites.UpBloodSeaPatriarch.class;
		properties.add(Property.DEMONIC);
	}
	private static final int SEA = 0, CHAIN = 1, CORPSES = 2, FEAST = 3;
	@Override public Faction faction() { return Faction.DEMONIC; }
	@Override public int tintColor() { return 0x8B0000; }
	@Override public float tintStrength() { return 0.6f; }
	@Override public float tintScale() { return 1.5f; }
	@Override protected int skillCount() { return 4; }
	@Override protected String skillKey(int s) { return s == SEA ? "sea" : s == CHAIN ? "chain" : s == CORPSES ? "corpses" : "feast"; }
	@Override protected int cooldown(int s) { return s == CORPSES ? 10 : s == FEAST ? 12 : 4; }
	@Override protected int[] prepare(int s, Char target) {
		switch (s) {
			case SEA: return checker(target.pos, 4);
			case CHAIN:
				if (Dungeon.level.distance(pos, target.pos) < 2) return null;
				int[] l = line(target.pos, 8);
				return l.length > 0 ? l : null;
			case CORPSES: return countMinions() < 4 && !freeNeighbours().isEmpty() ? new int[0] : null;
			default: return enraged() && HP < HT && countMinions() > 0 ? new int[0] : null;
		}
	}
	@Override protected void release(int s, int[] cells) {
		if (s == SEA) {
			for (int c : cells) {
				Char ch = strike(c, 1f);
				if (ch != null && ch.isAlive()) Buff.affect(ch, Bleeding.class).set(skillMin() / 2f);
				CellEmitter.get(c).burst(BloodParticle.BURST, 4);
			}
		} else if (s == CHAIN) {
			for (int c : cells) {
				Char ch = strike(c, 0.8f);
				if (ch == null || !ch.isAlive()) continue;
				if (ch == Dungeon.hero) {
					float took = Qi.get(Dungeon.hero).drain(6 + tier / 3f);
					HP = Math.min(HT, HP + Math.round(took * 4));
				}
				//pulled to the boss
				Ballistica back = new Ballistica(ch.pos, pos, Ballistica.PROJECTILE);
				int dest = ch.pos;
				for (int i = 1; i < back.path.size(); i++) {
					int p = back.path.get(i);
					if (p == pos || Actor.findChar(p) != null || !Dungeon.level.passable[p]) break;
					dest = p;
				}
				if (dest != ch.pos) {
					ch.sprite.move(ch.pos, dest);
					ch.move(dest);
					Dungeon.level.occupyCell(ch);
					if (ch == Dungeon.hero) Dungeon.observe();
				}
				break;
			}
		} else if (s == CORPSES) {
			ArrayList<Integer> free = freeNeighbours();
			for (int i = 0; i < 2 && !free.isEmpty(); i++) {
				Jiangshi j = new Jiangshi();
				j.master = id();
				summon(j, free.remove(Random.Int(free.size())));
			}
		} else {
			int healed = 0;
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (m instanceof Jiangshi && m.isAlive()) {
					CellEmitter.get(m.pos).burst(BloodParticle.BURST, 8);
					m.die(this);
					healed += HT * 8 / 100;
				}
			}
			HP = Math.min(HT, HP + healed);
			if (sprite != null) sprite.emitter().burst(Speck.factory(Speck.HEALING), 5);
		}
	}
}
