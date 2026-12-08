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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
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

		/** the killing formation's damage per turn, scaled by depth and strength */
		protected float base() {
			return (2 + Dungeon.scalingDepth() * 0.6f) * (0.8f + 0.2f * strength);
		}

		protected void hurt(Char ch, float mult) {
			int dmg = Math.max(1, Math.round(base() * mult));
			ch.damage(dmg, this);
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
			hurt(ch, 1f);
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

	/** 호산대진: guardian formation, the hero and allies inside gain a shield each turn (up to 1/5 of max HP) */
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

	/** 미혹진: illusion formation, foes inside stumble about dazed */
	public static class Illusion extends Field {
		@Override protected void affect(Char ch) {
			if (foe(ch) && !big(ch)) Buff.prolong(ch, Vertigo.class, 2f);
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(Speck.factory(Speck.CONFUSION), 0.6f);
		}
	}

	// ========== 0.10: the owner's formations by realm ==========

	/** 소오행진: five flags in a cycle: allies inside are shielded, foes inside crippled */
	public static class FiveElements extends Field {
		@Override protected void affect(Char ch) {
			if (friend(ch)) shield(ch, 1 + 0.3f * strength, 10);
			else if (foe(ch)) Buff.prolong(ch, Cripple.class, 2f);
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(Speck.factory(Speck.LIGHT), 0.8f);
		}
	}

	/** shields a friend each turn up to HT / capDiv */
	static void shield(Char ch, float amount, int capDiv) {
		Barrier b = Buff.affect(ch, Barrier.class);
		int cap = Math.max(5, ch.HT / capDiv);
		int add = Math.min(Math.round(amount), cap - b.shielding());
		if (add > 0) b.incShield(add);
		else if (b.shielding() <= 0) b.detach();
	}

	/** 천강북두진: the Dipper's light binds the allies' strikes: foes inside are exposed (vulnerable) and scorched */
	public static class BigDipper extends Field {
		@Override protected void affect(Char ch) {
			if (!foe(ch)) return;
			Buff.prolong(ch, Vulnerable.class, 2f);
			hurt(ch, 0.4f);
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(Speck.factory(Speck.STAR), 0.6f);
		}
	}

	/** 구궁팔괘진: twisted directions cut foes off from one another: blinded, and the maze grinds them */
	public static class NinePalaces extends Field {
		@Override protected void affect(Char ch) {
			if (!foe(ch)) return;
			if (!big(ch)) Buff.prolong(ch, Blindness.class, 2f);
			if (!big(ch) && com.watabou.utils.Random.Int(5) == 0) Buff.prolong(ch, Vertigo.class, 2f);
			hurt(ch, 0.7f);
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(Speck.factory(Speck.CONFUSION), 0.6f);
		}
	}

	/** 주선검진: the four swords cut space itself: heavy damage to every foe inside */
	public static class ZhuxianSword extends Field {
		@Override protected void affect(Char ch) {
			if (foe(ch)) hurt(ch, 3f);
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(Speck.factory(Speck.RED_LIGHT), 1f);
		}
	}

	/** 주천성두대진: a little universe of 365 stars crushes foes: damage, weakness and slowness */
	public static class Starfield extends Field {
		@Override protected void affect(Char ch) {
			if (!foe(ch)) return;
			hurt(ch, 2f);
			Buff.prolong(ch, Weakness.class, 2f);
			Buff.prolong(ch, Slow.class, 2f);
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(Speck.factory(Speck.STAR), 1f);
		}
	}

	/** 봉천쇄지대진: heaven sealed, earth locked: foes can't move (bosses crippled and slowed) and their arts are hexed */
	public static class HeavenSeal extends Field {
		@Override protected void affect(Char ch) {
			if (!foe(ch)) return;
			if (big(ch)) {
				Buff.prolong(ch, Cripple.class, 2f);
				Buff.prolong(ch, Slow.class, 2f);
			} else {
				Buff.prolong(ch, Roots.class, 2f);
			}
			Buff.prolong(ch, Hex.class, 2f);
			hurt(ch, 0.5f);
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(EarthParticle.FACTORY, 0.8f);
		}
	}

	// ========== 0.10: the owner's formations by element ==========

	/** 만검귀종진 (metal): ten thousand sword lights rain down: strong damage */
	public static class TenThousandSwords extends Field {
		@Override protected void affect(Char ch) {
			if (foe(ch)) hurt(ch, 1.6f);
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(Speck.factory(Speck.LIGHT), 1f);
		}
	}

	/** 경금살진 (metal): tears off foes' shields; every step inside is cut by unseen blades */
	public static class GengMetal extends Field {
		private final java.util.HashMap<Integer, Integer> lastPos = new java.util.HashMap<>();
		@Override protected void affect(Char ch) {
			if (!foe(ch)) return;
			Buff.detach(ch, Barrier.class);
			Integer was = lastPos.put(ch.id(), ch.pos);
			hurt(ch, was != null && was != ch.pos ? 1.5f : 0.3f);
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(Speck.factory(Speck.LIGHT), 0.5f);
		}
	}

	/** 만목속박진 (wood): roots and vines bind foes and drink their strength for the hero */
	public static class WoodBind extends Field {
		@Override protected void affect(Char ch) {
			if (!foe(ch)) return;
			if (big(ch)) Buff.prolong(ch, Cripple.class, 2f);
			else Buff.prolong(ch, Roots.class, 2f);
			int dmg = Math.max(1, Math.round(base() * 0.5f));
			ch.damage(dmg, this);
			Hero h = Dungeon.hero;
			if (h != null && h.isAlive() && h.HP < h.HT) h.HP = Math.min(h.HT, h.HP + Math.max(1, dmg / 2));
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle.GENERAL, 0.5f);
		}
	}

	/** 청제장생진 (wood): the green emperor's long life: allies inside heal and regain qi */
	public static class GreenEmperor extends Field {
		@Override protected void affect(Char ch) {
			if (!friend(ch)) return;
			if (ch.HP < ch.HT) {
				ch.HP = Math.min(ch.HT, ch.HP + Math.max(1, Math.round(ch.HT * (0.01f + 0.004f * strength))));
				if (ch.sprite != null && ch.sprite.visible) ch.sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
			}
			if (ch instanceof Hero && ((Hero) ch).heroClass.isXianxia()) Qi.get((Hero) ch).gain(0.2f * strength);
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(Speck.factory(Speck.HEALING), 0.6f);
		}
	}

	/** 현빙봉천진 (water): near absolute cold: foes are chilled and may freeze solid */
	public static class IceSeal extends Field {
		@Override protected void affect(Char ch) {
			if (!foe(ch)) return;
			Buff.prolong(ch, Chill.class, 3f);
			if (!big(ch) && com.watabou.utils.Random.Int(7) == 0) Buff.prolong(ch, Frost.class, 2f);
			hurt(ch, 0.4f);
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle.FACTORY, 0.6f);
		}
	}

	/** 약수침륜진 (water): a sea of weak water: nothing flies, foes sink, slowed and crippled */
	public static class WeakWater extends Field {
		@Override protected void affect(Char ch) {
			if (!foe(ch)) return;
			Buff.detach(ch, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation.class);
			Buff.prolong(ch, Slow.class, 2f);
			Buff.prolong(ch, Cripple.class, 2f);
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(Speck.factory(Speck.STEAM), 0.5f);
		}
	}

	/** 팔괘연단진 (fire): the ground becomes a furnace: the longer a foe stays, the hotter it burns */
	public static class BaguaFurnace extends Field {
		private final java.util.HashMap<Integer, Integer> turns = new java.util.HashMap<>();
		@Override protected void affect(Char ch) {
			if (!foe(ch)) return;
			int t = turns.containsKey(ch.id()) ? turns.get(ch.id()) + 1 : 0;
			turns.put(ch.id(), t);
			hurt(ch, Math.min(3f, 0.6f * (1f + 0.3f * t)));
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle.FACTORY, 0.5f);
		}
	}

	/** 주작분천진 (fire): the vermilion bird's undying flame: foes inside catch fire and are struck by falling flame */
	public static class VermilionBird extends Field {
		@Override protected void affect(Char ch) {
			if (!foe(ch)) return;
			if (!ch.isImmune(Burning.class)) Buff.affect(ch, Burning.class).reignite(ch, 3f);
			hurt(ch, com.watabou.utils.Random.Int(3) == 0 ? 2f : 1f);
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle.FACTORY, 1f);
		}
	}

	/** 후토부동진 (earth): the earth swallows every blow: the hero takes 40% less damage inside, allies are shielded */
	public static class EarthWall extends Field {
		@Override protected void affect(Char ch) {
			if (ch instanceof Hero) Buff.prolong(ch, EarthWard.class, 1.5f);
			else if (friend(ch)) shield(ch, 1 + 0.5f * strength, 5);
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(EarthParticle.FACTORY, 0.6f);
		}
	}

	public static class EarthWard extends com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff {
		{
			type = buffType.POSITIVE;
		}
		@Override public int icon() { return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.ARMOR; }
		@Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(0.8f, 0.6f, 0.3f); }
		/** XianxiaHooks.heroDamageTaken */
		public static float mult(Hero h) {
			return h.buff(EarthWard.class) != null ? 0.6f : 1f;
		}
	}

	/** 곤륜중력진 (earth): gravity many times over: foes crawl, too heavy to lift their weapons */
	public static class KunlunGravity extends Field {
		@Override protected void affect(Char ch) {
			if (!foe(ch)) return;
			Buff.prolong(ch, Cripple.class, 2f);
			Buff.prolong(ch, Weakness.class, 2f);
			if (!big(ch)) Buff.prolong(ch, Slow.class, 2f);
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(EarthParticle.FACTORY, 0.8f);
		}
	}

	/** 구천신뢰진 (thunder): divine lightning without pause: foes are struck, demons and the undead twice as hard */
	public static class NineHeavensThunder extends Field {
		@Override protected void affect(Char ch) {
			if (!foe(ch) || com.watabou.utils.Random.Int(2) != 0) return;
			float m = 2f;
			if (Char.hasProp(ch, Char.Property.DEMONIC) || Char.hasProp(ch, Char.Property.UNDEAD)) m *= 2f;
			hurt(ch, m);
			if (ch.sprite != null && ch.sprite.visible) {
				ch.sprite.flash();
				ch.sprite.centerEmitter().burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle.FACTORY, 6);
				com.watabou.noosa.audio.Sample.INSTANCE.play(com.shatteredpixel.shatteredpixeldungeon.Assets.Sounds.LIGHTNING, 0.5f);
			}
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle.FACTORY, 0.6f);
		}
	}

	/** 자소뇌옥진 (thunder): a prison of lightning chains: foes are shocked and now and then paralysed */
	public static class ThunderPrison extends Field {
		@Override protected void affect(Char ch) {
			if (!foe(ch)) return;
			hurt(ch, 0.8f);
			if (!big(ch) && com.watabou.utils.Random.Int(4) == 0) Buff.prolong(ch, Paralysis.class, 1f);
			if (ch.sprite != null && ch.sprite.visible) {
				ch.sprite.centerEmitter().burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle.FACTORY, 3);
			}
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle.FACTORY, 0.8f);
		}
	}
}
