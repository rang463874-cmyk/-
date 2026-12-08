/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.EarthParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

/**
 * Xianxia: 진법 (formations, 0.9, owner). A formation disk (items/FormationDisk) lays one of these fields on the
 * floor: every tile holds the turns it has left, and each turn the field acts on whoever stands in it. Its strength
 * is set when it is laid, from the formation art. Each kind is its own Blob class, so two kinds can overlap.
 */
public class Formation {

	public static abstract class Field extends Blob {

		/** set by the disk when laid (1 + formation art power) */
		public float strength = 1f;

		protected abstract void affect(Char ch);

		@Override
		protected void evolve() {
			int w = Dungeon.level.width();
			for (int i = area.left; i < area.right; i++) {
				for (int j = area.top; j < area.bottom; j++) {
					int cell = i + j * w;
					if (cur[cell] > 0) {
						off[cell] = cur[cell] - 1;
						volume += off[cell];
						Char ch = Actor.findChar(cell);
						if (ch != null && ch.isAlive()) affect(ch);
					} else {
						off[cell] = 0;
					}
				}
			}
		}

		protected static boolean foe(Char ch) {
			return ch.alignment == Char.Alignment.ENEMY;
		}

		protected static boolean friend(Char ch) {
			return ch instanceof Hero || ch.alignment == Char.Alignment.ALLY;
		}

		protected static boolean big(Char ch) {
			return ch.properties().contains(Char.Property.BOSS) || ch.properties().contains(Char.Property.MINIBOSS);
		}

		@Override
		public String tileDesc() {
			return Messages.get(this, "desc");
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("strength", strength);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			strength = Math.max(1f, bundle.getFloat("strength"));
		}
	}

	/** 살진: killing formation, hurts every foe inside each turn */
	public static class Killing extends Field {
		@Override protected void affect(Char ch) {
			if (!foe(ch)) return;
			int dmg = Math.round((2 + Dungeon.scalingDepth() * 0.6f) * (0.8f + 0.2f * strength));
			ch.damage(dmg, this);
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(Speck.factory(Speck.RED_LIGHT), 0.5f);
		}
	}

	/** 곤진: trapping formation, foes inside can't move (bosses are slowed instead) */
	public static class Trapping extends Field {
		@Override protected void affect(Char ch) {
			if (!foe(ch)) return;
			if (big(ch)) Buff.prolong(ch, Cripple.class, 2f);
			else Buff.prolong(ch, Roots.class, 2f);
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(EarthParticle.FACTORY, 0.4f);
		}
	}

	/** 취령진: spirit gathering formation, the hero meditates faster and regains qi inside */
	public static class Gathering extends Field {
		@Override protected void affect(Char ch) {
			if (ch instanceof Hero && ((Hero) ch).heroClass.isXianxia()) Qi.get((Hero) ch).gain(0.3f * strength);
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(Speck.factory(Speck.BLUE_LIGHT), 0.5f);
		}
		/** XianxiaHooks.meditationFactor */
		public static float meditationMult(Hero h) {
			Gathering g = Dungeon.level == null ? null : (Gathering) Dungeon.level.blobs.get(Gathering.class);
			if (g == null || g.volume <= 0 || g.cur[h.pos] <= 0) return 1f;
			return 1.5f + 0.1f * g.strength;
		}
	}

	/** 호산진: guardian formation, the hero and allies inside gain a shield each turn (up to 1/5 of max HP) */
	public static class Guardian extends Field {
		@Override protected void affect(Char ch) {
			if (!friend(ch)) return;
			Barrier b = Buff.affect(ch, Barrier.class);
			int cap = Math.max(5, ch.HT / 5);
			int add = Math.min(Math.round(1 + 0.5f * strength), cap - b.shielding());
			if (add > 0) b.incShield(add);
			else if (b.shielding() <= 0) b.detach();
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(Speck.factory(Speck.LIGHT), 0.6f);
		}
	}

	/** 미혼진: illusion formation, foes inside stumble about dazed */
	public static class Illusion extends Field {
		@Override protected void affect(Char ch) {
			if (foe(ch) && !big(ch)) Buff.prolong(ch, Vertigo.class, 2f);
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(Speck.factory(Speck.CONFUSION), 0.6f);
		}
	}
}
