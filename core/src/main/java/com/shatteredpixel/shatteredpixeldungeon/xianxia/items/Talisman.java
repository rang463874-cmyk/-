/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Levitation;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.EarthParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Art;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.ArtsBook;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Injury;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Qi;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Realm;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Tribulation;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaHooks;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.SpiritSummon;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;

/**
 * Xianxia: 부적 (talismans, 0.11, owner's list). A law fragment pressed onto paper or jade: burnt once, it acts at
 * once. Grades: 하품 (anyone), 중품 (core formation and up), 상품 선부 (soul formation and up), the same gates as the
 * formation tiers. Burning one trains the talisman art, and the art makes every talisman stronger (+6% per power).
 * Seven special lines from the owner's book plus five basic elemental ones. Made in the alchemy pot from a scroll and
 * a seed or spirit herb (the 상품 ones are only found).
 */
public abstract class Talisman extends Item {

	public static final String AC_BURN = "BURN";
	public static final int RANGE = 8;

	public enum Target { SELF, ENEMY, CELL, PASSIVE }

	{
		stackable = true;
		defaultAction = AC_BURN;
	}

	protected abstract int icon();

	/** 0 = 하품, 1 = 중품, 2 = 상품 */
	protected int tier() { return 0; }

	/** 0.19: the grade for the talisman trial */
	public int grade() { return tier(); }

	protected Target target() { return Target.SELF; }

	/** the effect; returns the time it takes (1 turn usually) */
	protected abstract float burn(Hero h, Integer cell);

	/** CELL talismans: whether this cell is a fitting target */
	protected boolean fits(Hero h, int cell) { return true; }

	@Override
	public int image() {
		return ItemSpriteSheet.TALISMANS + icon();
	}

	public static float power(Hero h) {
		return ArtsBook.get(h).power(Art.TALISMAN);
	}

	protected static float potency(Hero h) {
		return (1f + 0.06f * power(h)) * Treasure.talismanMult(h) * com.shatteredpixel.shatteredpixeldungeon.xianxia.ArtPerks.talismanMult(h);
	}

	/** a damage roll at this depth, scaled by the art */
	protected static int dmg(Hero h, float mult) {
		int d = Dungeon.scalingDepth();
		int lo = Math.round((4 + d * 1.5f) * mult * potency(h));
		int hi = Math.round((8 + d * 3f) * mult * potency(h));
		return Math.max(1, Random.NormalIntRange(Math.max(1, lo), Math.max(1, hi)));
	}

	protected static boolean big(Char ch) {
		return Char.hasProp(ch, Char.Property.BOSS) || Char.hasProp(ch, Char.Property.MINIBOSS);
	}

	public static int realmLevel(int tier) {
		return FormationDisk.tierRealmLevel(tier);
	}

	public boolean usableBy(Hero h) {
		return h.lvl >= realmLevel(tier());
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (target() != Target.PASSIVE) actions.add(AC_BURN);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_BURN)) return Messages.get(Talisman.class, "ac_burn");
		return super.actionName(action, hero);
	}

	@Override
	public void execute(final Hero hero, String action) {
		super.execute(hero, action);
		if (!action.equals(AC_BURN)) return;
		if (!usableBy(hero)) {
			GLog.w(Messages.get(Talisman.class, "too_weak", Realm.of(realmLevel(tier())).title()));
			return;
		}
		if (target() == Target.SELF) {
			if (choose(hero)) return;
			use(hero, null);
			return;
		}
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect(Integer cell) {
				if (cell == null) return;
				if (!Dungeon.level.heroFOV[cell] || Dungeon.level.distance(hero.pos, cell) > RANGE || cell == hero.pos) {
					GLog.w(Messages.get(Talisman.class, "bad_cell"));
					return;
				}
				if (target() == Target.ENEMY) {
					Char ch = Actor.findChar(cell);
					if (ch == null || ch == hero || ch.alignment != Char.Alignment.ENEMY) {
						GLog.w(Messages.get(Talisman.class, "no_enemy"));
						return;
					}
				} else if (!fits(hero, cell)) {
					GLog.w(Messages.get(Talisman.this, "no_fit"));
					return;
				}
				use(hero, cell);
			}

			@Override
			public String prompt() {
				return Messages.get(Talisman.class, "prompt");
			}
		});
	}

	/** SELF talismans with a choice open a window here and call use() themselves; true if they did */
	protected boolean choose(Hero hero) {
		return false;
	}

	protected void use(Hero hero, Integer cell) {
		//0.13: a talisman craft aid may keep the talisman whole
		if (com.watabou.utils.Random.Float() < Treasure.keepTalismanChance(hero) + com.shatteredpixel.shatteredpixeldungeon.xianxia.ArtPerks.keepTalisman(hero)) {
			GLog.p(Messages.get(Treasure.class, "kept", name()));
		} else {
			detach(hero.belongings.backpack);
		}
		Treasure.onCraft(hero, Treasure.TALISMAN);
		updateQuickslot();
		GLog.i(Messages.get(Talisman.class, "burnt", name()));
		Sample.INSTANCE.play(Assets.Sounds.READ);
		hero.sprite.operate(cell == null ? hero.pos : cell);
		XianxiaHooks.train(Art.TALISMAN, 1f + tier());
		com.shatteredpixel.shatteredpixeldungeon.xianxia.ArtPerks.onTalisman(hero); //0.19
		com.shatteredpixel.shatteredpixeldungeon.xianxia.ArtsBook.get(hero).onTalismanBurnt(this); //0.19: the talisman trial
		com.shatteredpixel.shatteredpixeldungeon.xianxia.GimmickRooms.onQiUsed(hero); //0.18: a talisman's flare lights the mist
		float time = burn(hero, cell);
		hero.spendAndNext(time);
	}

	@Override
	public String desc() {
		StringBuilder s = new StringBuilder(Messages.get(this, "desc"));
		s.append("\n\n").append(Messages.get(Talisman.class, "grade_" + tier()));
		if (tier() > 0) s.append(" ").append(Messages.get(Talisman.class, "needs", Realm.of(realmLevel(tier())).title()));
		String recipe = Messages.get(this, "recipe");
		s.append("\n\n").append(recipe.contains("!!!") ? Messages.get(Talisman.class, "found_only") : recipe);
		return s.toString();
	}

	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
	@Override public int value() { return (30 + 40 * tier()) * quantity; }

	// ---- helpers ----

	protected static ArrayList<Mob> enemiesInSight() {
		ArrayList<Mob> list = new ArrayList<>();
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m.alignment == Char.Alignment.ENEMY && m.isAlive() && Dungeon.level.heroFOV[m.pos]) list.add(m);
		}
		return list;
	}

	/** every enemy on the floor that isn't a boss loses track of the hero */
	protected static void forget(boolean wholeFloor) {
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m.alignment != Char.Alignment.ENEMY || big(m)) continue;
			if (!wholeFloor && !Dungeon.level.heroFOV[m.pos]) continue;
			if (m.state == m.HUNTING) {
				m.wanderTo(Dungeon.level.randomDestination(m));
			}
		}
	}

	protected static void strike(Char ch) {
		if (ch.sprite == null || ch.sprite.parent == null || !ch.sprite.visible) return;
		if (ch.sprite == null || ch.sprite.parent == null) return;
		PointF to = DungeonTilemap.tileCenterToWorld(ch.pos);
		ArrayList<Lightning.Arc> arcs = new ArrayList<>();
		arcs.add(new Lightning.Arc(new PointF(to.x + Random.Float(-6, 6), to.y - 80), to));
		ch.sprite.parent.addToFront(new Lightning(arcs, null));
		Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
	}

	protected static void burst(int cell, com.watabou.noosa.particles.Emitter.Factory f, int n) {
		if (Dungeon.level.heroFOV[cell] && com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon.scene() instanceof GameScene) CellEmitter.get(cell).burst(f, n);
	}

	// ---- loot ----

	public static final Class<?>[] ALL = { //public for the catalog
			FireT.class, FrostT.class, ThunderT.class, WardT.class, SwiftT.class,
			KarmaTransfer.class, Fortune.class, KarmaSever.class, BorrowedLife.class,
			Bloom.class, MirrorFlower.class, Oblivion.class, ReturnLight.class,
			Sumeru.class, EarthPrison.class, InvertedGates.class, VoidMirror.class,
			HeartDemon.class, SoulExile.class, GhostParade.class, Possession.class,
			Decree.class, Silence.class, KarmaChain.class,
			FleshMask.class, HiddenRealm.class, FalseDeath.class,
			LesserTribulation.class, LeyBurst.class};

	/** a random talisman for the current floor: 중품 from floor 11, 상품 only in the upper realm; the basic ones twice as likely */
	public static Item randomTalisman() {
		int maxTier = XianxiaHooks.isUpper(Dungeon.depth) ? 2 : Dungeon.depth >= 11 ? 1 : 0;
		ArrayList<Talisman> pool = new ArrayList<>();
		for (int i = 0; i < ALL.length; i++) {
			try {
				Talisman t = (Talisman) ALL[i].newInstance();
				if (t.tier() > maxTier) continue;
				pool.add(t);
				if (i < 5) pool.add((Talisman) ALL[i].newInstance());
			} catch (Exception ignored) { }
		}
		return pool.isEmpty() ? new FireT() : Random.element(pool);
	}

	// ========== basic talismans (하품) ==========

	/** 화염부: a burst of fire on one foe */
	public static class FireT extends Talisman {
		@Override protected int icon() { return 0; }
		@Override protected Target target() { return Target.ENEMY; }
		@Override protected float burn(Hero h, Integer cell) {
			Char ch = Actor.findChar(cell);
			ch.damage(dmg(h, 1f), this);
			if (ch.isAlive() && !ch.isImmune(Burning.class)) Buff.affect(ch, Burning.class).reignite(ch, 4f);
			burst(cell, FlameParticle.FACTORY, 10);
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
			return 1f;
		}
	}

	/** 한빙부: freezing cold on one foe */
	public static class FrostT extends Talisman {
		@Override protected int icon() { return 1; }
		@Override protected Target target() { return Target.ENEMY; }
		@Override protected float burn(Hero h, Integer cell) {
			Char ch = Actor.findChar(cell);
			ch.damage(dmg(h, 0.8f), this);
			if (ch.isAlive()) {
				Buff.prolong(ch, Chill.class, 6f);
				if (!big(ch) && Random.Int(3) == 0) Buff.prolong(ch, Frost.class, 3f);
			}
			burst(cell, SnowParticle.FACTORY, 10);
			return 1f;
		}
	}

	/** 뇌전부: a bolt of lightning on one foe, stuns the weaker ones */
	public static class ThunderT extends Talisman {
		@Override protected int icon() { return 2; }
		@Override protected Target target() { return Target.ENEMY; }
		@Override protected float burn(Hero h, Integer cell) {
			Char ch = Actor.findChar(cell);
			strike(ch);
			ch.damage(dmg(h, 1.2f), this);
			if (ch.isAlive() && !big(ch)) Buff.prolong(ch, Paralysis.class, 1f);
			return 1f;
		}
	}

	/** 호신부: a protective shield of a fifth of max HP */
	public static class WardT extends Talisman {
		@Override protected int icon() { return 3; }
		@Override protected float burn(Hero h, Integer cell) {
			Buff.affect(h, Barrier.class).setShield(Math.round(h.HT * 0.2f * potency(h)));
			Buff.detach(h, Cripple.class);
			h.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 6);
			return 1f;
		}
	}

	/** 신행부: walking like the wind, haste */
	public static class SwiftT extends Talisman {
		@Override protected int icon() { return 4; }
		@Override protected float burn(Hero h, Integer cell) {
			Buff.prolong(h, Haste.class, 10f * potency(h));
			return 1f;
		}
	}

	// ========== 2.1 karma and fate (인과·운명) ==========

	/** 이화접목부: hands your wounds and harmful states over to a foe */
	public static class KarmaTransfer extends Talisman {
		@Override protected int icon() { return 5; }
		@Override protected int tier() { return 1; }
		@Override protected Target target() { return Target.ENEMY; }
		@Override protected float burn(Hero h, Integer cell) {
			Char ch = Actor.findChar(cell);
			int amount = Math.min(h.HT - h.HP, Math.round(h.HT * 0.4f * potency(h)));
			boolean cursed = false;
			for (Buff b : h.buffs().toArray(new Buff[0])) {
				if (b.type == Buff.buffType.NEGATIVE && !(b instanceof Tribulation)) { b.detach(); cursed = true; }
			}
			Buff.detach(h, Injury.class);
			if (amount > 0) {
				h.HP += amount;
				h.sprite.showStatus(CharSprite.POSITIVE, "+%dHP", amount);
				ch.damage(amount, this);
			}
			if (cursed && ch.isAlive()) {
				Buff.prolong(ch, Weakness.class, 10f);
				Buff.prolong(ch, Vulnerable.class, 10f);
				Buff.prolong(ch, Cripple.class, 10f);
			}
			if (h.buff(Tribulation.class) != null) {
				Elixir.TribulationWard w = Buff.affect(h, Elixir.TribulationWard.class);
				w.charges = Math.min(Elixir.TribulationWard.MAX, w.charges + 2);
			}
			burst(cell, ShadowParticle.UP, 8);
			h.sprite.emitter().burst(Speck.factory(Speck.HEALING), 4);
			return 1f;
		}
	}

	/** 기흉화길부: piles up ill luck around you, then turns it into one sure dodge and one sure deadly blow */
	public static class Fortune extends Talisman {
		@Override protected int icon() { return 6; }
		@Override protected int tier() { return 1; }
		@Override protected float burn(Hero h, Integer cell) {
			Luck l = Buff.affect(h, Luck.class, Luck.DURATION);
			l.dodge = true;
			l.strike = true;
			h.sprite.emitter().burst(Speck.factory(Speck.STAR), 8);
			return 1f;
		}
	}

	public static class Luck extends FlavourBuff {
		public static final float DURATION = 50f;
		{ type = buffType.POSITIVE; announced = true; }
		public boolean dodge, strike;
		@Override public int icon() { return BuffIndicator.UPGRADE; }
		@Override public void tintIcon(Image icon) { icon.hardlight(1f, 0.85f, 0.2f); }
		@Override public float iconFadePercent() { return Math.max(0, (DURATION - visualcooldown()) / DURATION); }
		@Override public String desc() { return Messages.get(this, "desc", dodge ? 1 : 0, strike ? 1 : 0, dispTurns()); }

		/** Hero.defenseSkill: the next attack misses for sure */
		public static boolean sureDodge(Hero h) {
			Luck l = h.buff(Luck.class);
			if (l == null || !l.dodge) return false;
			l.dodge = false;
			if (!l.strike) l.detach();
			return true;
		}

		/** Hero.attackSkill / damageRoll: the next blow lands on the weak spot */
		public static boolean sureStrike(Hero h) {
			Luck l = h.buff(Luck.class);
			return l != null && l.strike;
		}

		/** XianxiaHooks.onHeroHit */
		public static void struck(Hero h) {
			Luck l = h.buff(Luck.class);
			if (l == null || !l.strike) return;
			l.strike = false;
			if (!l.dodge) l.detach();
		}

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("dodge", dodge); b.put("strike", strike); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); dodge = b.getBoolean("dodge"); strike = b.getBoolean("strike"); }
	}

	/** 인과단절부: erases every trace you left: no enemy on the floor (bosses aside) knows where you are */
	public static class KarmaSever extends Talisman {
		@Override protected int icon() { return 7; }
		@Override protected float burn(Hero h, Integer cell) {
			forget(true);
			Buff.affect(h, Invisibility.class, 5f * potency(h));
			h.sprite.emitter().burst(Speck.factory(Speck.SMOKE), 8);
			return 1f;
		}
	}

	/** 차명환수부: burns your life span for the strength of a realm above, then leaves you aged and weak */
	public static class BorrowedLife extends Talisman {
		@Override protected int icon() { return 8; }
		@Override protected int tier() { return 2; }
		@Override protected float burn(Hero h, Integer cell) {
			Buff.prolong(h, Borrowed.class, Borrowed.DURATION * potency(h));
			h.sprite.emitter().burst(FlameParticle.FACTORY, 12);
			GameScene.flash(0x60FF4020);
			return 1f;
		}
	}

	public static class Borrowed extends FlavourBuff {
		public static final float DURATION = 20f;
		public static final float DAMAGE = 1.8f, ACCURACY = 1.4f, EVASION = 1.3f, TAKEN = 0.7f;
		{ type = buffType.POSITIVE; announced = true; }
		@Override public int icon() { return BuffIndicator.FURY; }
		@Override public void tintIcon(Image icon) { icon.hardlight(1f, 0.85f, 0.3f); }
		@Override public float iconFadePercent() { return Math.max(0, (DURATION - visualcooldown()) / DURATION); }
		@Override public void detach() {
			super.detach();
			if (target instanceof Hero && target.isAlive()) {
				Buff.affect(target, Injury.class, Injury.DURATION);
				Buff.prolong(target, Weakness.class, 30f);
				GLog.w(Messages.get(Borrowed.class, "aged"));
			}
		}
		public static boolean on(Hero h) { return h.buff(Borrowed.class) != null; }
	}

	// ========== 2.2 time and memory (시간·기억) ==========

	/** 찰나방화부: time flows a hundredfold: a seed on the ground ripens into a spirit herb, a foe's weapon and armor rot */
	public static class Bloom extends Talisman {
		@Override protected int icon() { return 9; }
		@Override protected Target target() { return Target.CELL; }
		private static Item seedAt(int cell) {
			Heap heap = Dungeon.level.heaps.get(cell);
			if (heap == null || heap.type != Heap.Type.HEAP) return null;
			for (Item i : heap.items) if (i instanceof Plant.Seed) return i;
			return null;
		}
		@Override protected boolean fits(Hero h, int cell) {
			Char ch = Actor.findChar(cell);
			return (ch != null && ch.alignment == Char.Alignment.ENEMY) || seedAt(cell) != null;
		}
		@Override protected float burn(Hero h, Integer cell) {
			Char ch = Actor.findChar(cell);
			if (ch != null && ch.alignment == Char.Alignment.ENEMY) {
				Buff.detach(ch, Barrier.class);
				Buff.prolong(ch, Weakness.class, 20f * potency(h));
				Buff.prolong(ch, Vulnerable.class, 20f * potency(h));
				ch.damage(dmg(h, 0.5f), this);
			} else {
				Heap heap = Dungeon.level.heaps.get(cell);
				Item seed = seedAt(cell);
				if (heap != null && seed != null) {
					heap.remove(seed.quantity() > 1 ? seed.split(1) : seed);
					Dungeon.level.drop(SpiritHerb.randomHerb(), cell).sprite.drop();
					GLog.p(Messages.get(Bloom.class, "ripened"));
				}
			}
			burst(cell, Speck.factory(Speck.STAR), 8);
			return 1f;
		}
	}

	/** 경화수월부: one second feels like ten years: weaker foes collapse in a long illusion */
	public static class MirrorFlower extends Talisman {
		@Override protected int icon() { return 10; }
		@Override protected int tier() { return 1; }
		@Override protected Target target() { return Target.ENEMY; }
		@Override protected float burn(Hero h, Integer cell) {
			Char ch = Actor.findChar(cell);
			if (big(ch)) {
				ch.damage(dmg(h, 1f), this);
				if (ch.isAlive()) { Buff.prolong(ch, Vertigo.class, 4f); Buff.prolong(ch, Paralysis.class, 1f); }
			} else {
				ch.damage(Math.max(1, Math.round(ch.HT * 0.25f * potency(h))), this);
				if (ch.isAlive()) Buff.prolong(ch, Paralysis.class, 8f * potency(h));
			}
			burst(cell, Speck.factory(Speck.CONFUSION), 8);
			return 1f;
		}
	}

	/** 망천망각부: the river of forgetting: the foe forgets you and its arts turn on it */
	public static class Oblivion extends Talisman {
		@Override protected int icon() { return 11; }
		@Override protected int tier() { return 1; }
		@Override protected Target target() { return Target.ENEMY; }
		@Override protected float burn(Hero h, Integer cell) {
			Char ch = Actor.findChar(cell);
			ch.damage(dmg(h, 0.8f), this);
			if (ch.isAlive()) {
				Buff.prolong(ch, Hex.class, 30f);
				Buff.prolong(ch, Weakness.class, 20f);
				Buff.prolong(ch, Sealed.class, 6f * potency(h));
				if (!big(ch) && ch instanceof Mob) {
					Mob m = (Mob) ch;
					m.wanderTo(Dungeon.level.randomDestination(m));
				}
			}
			burst(cell, Speck.factory(Speck.STEAM), 8);
			return 1f;
		}
	}

	/** 회광반조부: kept in the pack; at the deadly blow it turns body and qi back to ten turns before */
	public static class ReturnLight extends Talisman {
		@Override protected int icon() { return 12; }
		@Override protected int tier() { return 2; }
		@Override protected Target target() { return Target.PASSIVE; }
		@Override protected float burn(Hero h, Integer cell) { return 0f; }

		/** XianxiaHooks.tryRevive */
		public static boolean revive(Hero h) {
			ReturnLight t = h.belongings.getItem(ReturnLight.class);
			if (t == null || !t.usableBy(h)) return false;
			t.detach(h.belongings.backpack);
			Trace tr = h.buff(Trace.class);
			int hp = tr == null ? 0 : tr.oldestHP();
			h.HP = Math.max(1, Math.min(h.HT, hp > 0 ? hp : h.HT / 2));
			if (tr != null && h.heroClass.isXianxia()) {
				Qi q = Qi.get(h);
				q.gain(Math.max(0, tr.oldestQi() - q.current()));
			}
			Buff.prolong(h, Invulnerability.class, 1f);
			GameScene.flash(0x80C0E0FF);
			Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
			GLog.p(Messages.get(ReturnLight.class, "returned"));
			return true;
		}
	}

	/** invisible: the hero's health and qi over the last 10 turns, for the returning light (not saved) */
	public static class Trace extends Buff {
		private final int[] hp = new int[10];
		private final int[] qi = new int[10];
		private int idx = 0, filled = 0;

		public static void record(Hero h) {
			Trace t = h.buff(Trace.class);
			if (t == null) t = Buff.affect(h, Trace.class);
			t.hp[t.idx] = h.HP;
			t.qi[t.idx] = h.heroClass.isXianxia() ? Qi.get(h).current() : 0;
			t.idx = (t.idx + 1) % t.hp.length;
			t.filled = Math.min(t.hp.length, t.filled + 1);
		}

		int oldestHP() { return filled == 0 ? 0 : hp[filled < hp.length ? 0 : idx]; }
		int oldestQi() { return filled == 0 ? 0 : qi[filled < qi.length ? 0 : idx]; }
	}

	// ========== 2.3 space (공간·차원) ==========

	/** 수미개자부: a mountain kept the size of a bead, restored above the foes: crushes everything in 3x3 */
	public static class Sumeru extends Talisman {
		@Override protected int icon() { return 13; }
		@Override protected int tier() { return 1; }
		@Override protected Target target() { return Target.CELL; }
		@Override protected boolean fits(Hero h, int cell) { return !Dungeon.level.solid[cell]; }
		@Override protected float burn(Hero h, Integer cell) {
			for (int n : PathFinder.NEIGHBOURS9) {
				int c = cell + n;
				if (c < 0 || c >= Dungeon.level.length()) continue;
				burst(c, EarthParticle.FACTORY, 6);
				Char ch = Actor.findChar(c);
				if (ch == null || ch == h || ch.alignment == Char.Alignment.ALLY) continue;
				ch.damage(dmg(h, 2.5f), this);
				if (ch.isAlive() && !big(ch)) Buff.prolong(ch, Paralysis.class, 2f);
			}
			PixelScene.shake(3, 0.5f);
			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			return 1f;
		}
	}

	/** 화지위뢰부: a circle drawn on the ground becomes a prison cut off from the world */
	public static class EarthPrison extends Talisman {
		@Override protected int icon() { return 14; }
		@Override protected Target target() { return Target.ENEMY; }
		@Override protected float burn(Hero h, Integer cell) {
			Char ch = Actor.findChar(cell);
			Buff.prolong(ch, Roots.class, (big(ch) ? 3f : 10f) * potency(h));
			Buff.prolong(ch, Hex.class, 10f);
			Buff.detach(ch, Levitation.class);
			burst(cell, EarthParticle.FACTORY, 10);
			return 1f;
		}
	}

	/** 문호도치부: scrambles every way in and out: the foes in sight are flung elsewhere on the floor (or you, if none) */
	public static class InvertedGates extends Talisman {
		@Override protected int icon() { return 15; }
		@Override protected float burn(Hero h, Integer cell) {
			boolean any = false;
			for (Mob m : enemiesInSight()) {
				if (big(m)) continue;
				if (ScrollOfTeleportation.teleportChar(m)) any = true;
			}
			if (!any) ScrollOfTeleportation.teleportChar(h);
			return 1f;
		}
	}

	/** 허공경면부: mirror films in the air: the next 3 ranged attacks are sent back to the attacker */
	public static class VoidMirror extends Talisman {
		@Override protected int icon() { return 16; }
		@Override protected int tier() { return 1; }
		@Override protected float burn(Hero h, Integer cell) {
			Mirror m = Buff.affect(h, Mirror.class);
			m.charges = 3;
			m.left = Math.round(30 * potency(h));
			h.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 8);
			return 1f;
		}
	}

	public static class Mirror extends Buff {
		{ type = buffType.POSITIVE; announced = true; }
		public int charges = 0, left = 0;
		@Override public boolean act() {
			if (--left <= 0 || charges <= 0) detach();
			spend(TICK);
			return true;
		}
		@Override public int icon() { return BuffIndicator.ARMOR; }
		@Override public void tintIcon(Image icon) { icon.hardlight(0.7f, 0.9f, 1f); }
		@Override public String iconTextDisplay() { return Integer.toString(charges); }
		@Override public String desc() { return Messages.get(this, "desc", charges, left); }
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("charges", charges); b.put("left", left); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); charges = b.getInt("charges"); left = b.getInt("left"); }
	}

	// ========== 2.4 soul and heart demon (영혼·심마) ==========

	/** 심마인화부: drags out the foe's heart demon: weaker foes go mad and turn on their own */
	public static class HeartDemon extends Talisman {
		@Override protected int icon() { return 17; }
		@Override protected int tier() { return 1; }
		@Override protected Target target() { return Target.ENEMY; }
		@Override protected float burn(Hero h, Integer cell) {
			Char ch = Actor.findChar(cell);
			if (big(ch)) {
				ch.damage(dmg(h, 1.5f), this);
				if (ch.isAlive()) Buff.prolong(ch, Vertigo.class, 3f);
			} else {
				Buff.prolong(ch, Amok.class, 10f * potency(h));
				Buff.prolong(ch, Weakness.class, 10f);
			}
			burst(cell, ShadowParticle.CURSE, 10);
			return 1f;
		}
	}

	/** 생혼출규부: knocks the soul out of the body: the shell falls, the soul is defenceless */
	public static class SoulExile extends Talisman {
		@Override protected int icon() { return 18; }
		@Override protected int tier() { return 2; }
		@Override protected Target target() { return Target.ENEMY; }
		@Override protected float burn(Hero h, Integer cell) {
			Char ch = Actor.findChar(cell);
			if (big(ch)) {
				Buff.prolong(ch, Weakness.class, 10f);
				Buff.prolong(ch, Vulnerable.class, 10f);
			} else {
				Buff.prolong(ch, Paralysis.class, 6f * potency(h));
				Buff.prolong(ch, Vulnerable.class, 12f);
			}
			burst(cell, ShadowParticle.UP, 10);
			return 1f;
		}
	}

	/** 백귀야행부: frees the ghosts sealed inside: vengeful wraiths fight for you, the foes nearby are blinded and stripped */
	public static class GhostParade extends Talisman {
		@Override protected int icon() { return 19; }
		@Override protected int tier() { return 1; }
		@Override protected float burn(Hero h, Integer cell) {
			for (Mob m : enemiesInSight()) {
				if (Dungeon.level.distance(h.pos, m.pos) > 4) continue;
				Buff.prolong(m, Blindness.class, 3f);
				Buff.prolong(m, Weakness.class, 8f);
				Buff.detach(m, Barrier.class);
			}
			ArrayList<Integer> spots = new ArrayList<>();
			for (int n : PathFinder.NEIGHBOURS8) {
				int c = h.pos + n;
				if (Dungeon.level.passable[c] && Actor.findChar(c) == null) spots.add(c);
			}
			Collections.shuffle(spots);
			for (int i = 0; i < Math.min(3, spots.size()); i++) {
				SpiritSummon w = new SpiritSummon.Wraith().setup(h, potency(h));
				w.pos = spots.get(i);
				GameScene.add(w);
				burst(w.pos, ShadowParticle.CURSE, 6);
			}
			Sample.INSTANCE.play(Assets.Sounds.GHOST);
			return 1f;
		}
	}

	/** 탈사기생부: plants a strand of your divine sense in a weaker foe: it fights for you, then burns out and bursts */
	public static class Possession extends Talisman {
		@Override protected int icon() { return 20; }
		@Override protected int tier() { return 2; }
		@Override protected Target target() { return Target.ENEMY; }
		@Override protected float burn(Hero h, Integer cell) {
			Char ch = Actor.findChar(cell);
			if (big(ch) || !(ch instanceof Mob)) {
				ch.damage(dmg(h, 2f), this);
				if (ch.isAlive()) Buff.prolong(ch, Paralysis.class, 2f);
			} else {
				AllyBuff.affectAndLoot((Mob) ch, h, Possessed.class);
				Possessed p = ch.buff(Possessed.class);
				if (p != null) p.left = Math.round(30 * potency(h));
			}
			burst(cell, ShadowParticle.UP, 10);
			return 1f;
		}
	}

	public static class Possessed extends AllyBuff {
		public int left = 30;
		{ type = buffType.NEUTRAL; }
		@Override public boolean act() {
			if (--left <= 0) {
				int dmg = Math.max(1, target.HT / 3);
				for (int n : PathFinder.NEIGHBOURS8) {
					Char c = Actor.findChar(target.pos + n);
					if (c != null && c.alignment == Char.Alignment.ENEMY) c.damage(dmg, this);
				}
				burst(target.pos, FlameParticle.FACTORY, 12);
				Sample.INSTANCE.play(Assets.Sounds.BLAST);
				target.die(this);
				detach();
				return true;
			}
			spend(TICK);
			return true;
		}
		@Override public int icon() { return BuffIndicator.CORRUPT; }
		@Override public void tintIcon(Image icon) { icon.hardlight(0.6f, 0.4f, 1f); }
		@Override public String desc() { return Messages.get(this, "desc", left); }
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("left", left); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); left = b.getInt("left"); }
	}

	// ========== 2.5 law and prohibition (법칙·금제) ==========

	/** 언출법수부: declare one prohibition and heaven enforces it */
	public static class Decree extends Talisman {
		@Override protected int icon() { return 21; }
		@Override protected int tier() { return 2; }
		private int rule = 0;
		@Override protected boolean choose(final Hero hero) {
			GameScene.show(new WndOptions(new com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite(this),
					Messages.titleCase(name()), Messages.get(Decree.class, "choose"),
					Messages.get(Decree.class, "rule_fire"), Messages.get(Decree.class, "rule_move"), Messages.get(Decree.class, "rule_harm")) {
				@Override
				protected void onSelect(int index) {
					rule = index;
					use(hero, null);
				}
			});
			return true;
		}
		@Override protected float burn(Hero h, Integer cell) {
			switch (rule) {
				case 0: {
					Blob fire = Dungeon.level.blobs.get(Fire.class);
					if (fire != null) fire.fullyClear();
					for (Char c : Actor.chars()) Buff.detach(c, Burning.class);
					Buff.prolong(h, NoFire.class, NoFire.DURATION);
					break;
				}
				case 1:
					for (Mob m : enemiesInSight()) {
						Buff.detach(m, Levitation.class);
						if (big(m)) Buff.prolong(m, Cripple.class, 8f);
						else Buff.prolong(m, Roots.class, 8f * potency(h));
					}
					break;
				default:
					for (Mob m : enemiesInSight()) {
						Buff.affect(m, Charm.class, 8f * potency(h)).object = h.id();
					}
			}
			GLog.p(Messages.get(Decree.class, "declared_" + rule));
			GameScene.flash(0x60FFFFFF);
			return 1f;
		}
	}

	public static class NoFire extends FlavourBuff {
		public static final float DURATION = 50f;
		{
			type = buffType.POSITIVE;
			announced = true;
			immunities.add(Burning.class);
			immunities.add(Fire.class);
		}
		@Override public int icon() { return BuffIndicator.IMMUNITY; }
		@Override public void tintIcon(Image icon) { icon.hardlight(1f, 0.5f, 0.3f); }
		@Override public float iconFadePercent() { return Math.max(0, (DURATION - visualcooldown()) / DURATION); }
	}

	/** 금법침묵부: seals the foe's 36 acupoints: it can't use any art (bosses' skills stop) for a while */
	public static class Silence extends Talisman {
		@Override protected int icon() { return 22; }
		@Override protected int tier() { return 1; }
		@Override protected Target target() { return Target.ENEMY; }
		@Override protected float burn(Hero h, Integer cell) {
			Char ch = Actor.findChar(cell);
			Buff.prolong(ch, Sealed.class, (big(ch) ? 8f : 15f) * potency(h));
			Buff.prolong(ch, Hex.class, 15f);
			burst(cell, Speck.factory(Speck.RED_LIGHT), 8);
			return 1f;
		}
	}

	/** sealed meridians: UpperBoss skills don't charge and don't start */
	public static class Sealed extends FlavourBuff {
		{ type = buffType.NEGATIVE; announced = true; }
		@Override public int icon() { return BuffIndicator.HEX; }
		@Override public void tintIcon(Image icon) { icon.hardlight(1f, 0.2f, 0.2f); }
		public static boolean on(Char ch) { return ch.buff(Sealed.class) != null; }
	}

	/** 등가교환부: a red chain of karma: half of all the foe deals you is dealt back to it */
	public static class KarmaChain extends Talisman {
		@Override protected int icon() { return 23; }
		@Override protected int tier() { return 1; }
		@Override protected Target target() { return Target.ENEMY; }
		@Override protected float burn(Hero h, Integer cell) {
			Char ch = Actor.findChar(cell);
			Buff.prolong(ch, Chained.class, 20f * potency(h));
			burst(cell, Speck.factory(Speck.RED_LIGHT), 8);
			return 1f;
		}
	}

	public static class Chained extends FlavourBuff {
		{ type = buffType.NEGATIVE; announced = true; }
		@Override public int icon() { return BuffIndicator.HEX; }
		@Override public void tintIcon(Image icon) { icon.hardlight(1f, 0.4f, 0.4f); }
	}

	/** XianxiaHooks.heroDamageTaken: the mirror and the karma chain; returns the damage the hero still takes */
	public static int onHeroHurt(Hero h, int dmg, Object src) {
		if (!(src instanceof Char) || src == h || dmg <= 0) return dmg;
		Char attacker = (Char) src;
		Mirror m = h.buff(Mirror.class);
		if (m != null && m.charges > 0 && attacker.isAlive() && !Dungeon.level.adjacent(h.pos, attacker.pos)) {
			m.charges--;
			if (m.charges <= 0) m.detach();
			if (h.sprite != null) h.sprite.showStatus(CharSprite.POSITIVE, Messages.get(Mirror.class, "reflected"));
			attacker.damage(dmg, m);
			return 0;
		}
		if (attacker.buff(Chained.class) != null && attacker.isAlive()) {
			attacker.damage(Math.max(1, dmg / 2), attacker.buff(Chained.class));
		}
		return dmg;
	}

	// ========== 2.6 disguise and deceit (위장·기만) ==========

	/** 화피환골부: a perfect second skin: foes in sight take you for one of their own */
	public static class FleshMask extends Talisman {
		@Override protected int icon() { return 24; }
		@Override protected float burn(Hero h, Integer cell) {
			forget(false);
			Buff.affect(h, Invisibility.class, 30f * potency(h));
			h.sprite.emitter().burst(Speck.factory(Speck.SMOKE), 8);
			return 1f;
		}
	}

	/** 식기장경부: hide your realm (foes notice you far later) or bluff a realm above (weaker foes flee) */
	public static class HiddenRealm extends Talisman {
		@Override protected int icon() { return 25; }
		private int mode = 0;
		@Override protected boolean choose(final Hero hero) {
			GameScene.show(new WndOptions(new com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite(this),
					Messages.titleCase(name()), Messages.get(HiddenRealm.class, "choose"),
					Messages.get(HiddenRealm.class, "mode_hide"), Messages.get(HiddenRealm.class, "mode_bluff")) {
				@Override
				protected void onSelect(int index) {
					mode = index;
					use(hero, null);
				}
			});
			return true;
		}
		@Override protected float burn(Hero h, Integer cell) {
			if (mode == 0) {
				Buff.prolong(h, Concealed.class, Concealed.DURATION * potency(h));
			} else {
				for (Mob m : enemiesInSight()) {
					if (big(m)) Buff.prolong(m, Weakness.class, 5f);
					else Buff.affect(m, Terror.class, 10f * potency(h)).object = h.id();
				}
				GameScene.flash(0x40FFE080);
			}
			return 1f;
		}
	}

	public static class Concealed extends FlavourBuff {
		public static final float DURATION = 150f;
		public static final float STEALTH = 4f;
		{ type = buffType.POSITIVE; announced = true; }
		@Override public int icon() { return BuffIndicator.INVISIBLE; }
		@Override public void tintIcon(Image icon) { icon.hardlight(0.6f, 0.6f, 0.6f); }
		@Override public float iconFadePercent() { return Math.max(0, (DURATION - visualcooldown()) / DURATION); }
		/** Char.stealth */
		public static float stealth(Char ch) {
			return ch.buff(Concealed.class) != null ? STEALTH : 0f;
		}
	}

	/** 가사탈태부: heart, breath and qi stop: you lie as a corpse for 5 turns, untouchable, every foe turns away */
	public static class FalseDeath extends Talisman {
		@Override protected int icon() { return 26; }
		@Override protected int tier() { return 1; }
		@Override protected float burn(Hero h, Integer cell) {
			forget(true);
			Buff.prolong(h, Invulnerability.class, 6f);
			Buff.affect(h, Invisibility.class, 10f);
			int heal = Math.min(h.HT - h.HP, Math.round(h.HT * 0.25f * potency(h)));
			if (heal > 0) h.HP += heal;
			GLog.i(Messages.get(FalseDeath.class, "lie"));
			return 5f;
		}
	}

	// ========== 2.7 calamity (자연 재해·천도 대행) ==========

	/** 소천겁부: a compressed tribulation: real heavenly lightning on one foe, measured by its strength */
	public static class LesserTribulation extends Talisman {
		@Override protected int icon() { return 27; }
		@Override protected int tier() { return 1; }
		@Override protected Target target() { return Target.ENEMY; }
		@Override protected float burn(Hero h, Integer cell) {
			Char ch = Actor.findChar(cell);
			strike(ch);
			int d = dmg(h, 1.5f) + Math.round(ch.HT * (big(ch) ? 0.05f : 0.15f));
			ch.damage(d, this);
			if (ch.isAlive() && !big(ch)) Buff.prolong(ch, Paralysis.class, 1f);
			burst(cell, SparkParticle.FACTORY, 12);
			return 1f;
		}
	}

	/** 지맥폭발부: dams the earth's vein and lets it burst: an earthquake and fire around the chosen spot */
	public static class LeyBurst extends Talisman {
		@Override protected int icon() { return 28; }
		@Override protected int tier() { return 2; }
		@Override protected Target target() { return Target.CELL; }
		@Override protected boolean fits(Hero h, int cell) { return !Dungeon.level.solid[cell]; }
		@Override protected float burn(Hero h, Integer cell) {
			int w = Dungeon.level.width();
			int cx = cell % w, cy = cell / w;
			for (int y = cy - 3; y <= cy + 3; y++) {
				for (int x = cx - 3; x <= cx + 3; x++) {
					if (x <= 0 || y <= 0 || x >= w - 1 || y >= Dungeon.level.height() - 1) continue;
					int c = x + y * w;
					if (Dungeon.level.solid[c] || Dungeon.level.distance(cell, c) > 3) continue;
					burst(c, EarthParticle.FACTORY, 3);
					Char ch = Actor.findChar(c);
					if (ch != null && ch != h && ch.alignment != Char.Alignment.ALLY) {
						ch.damage(dmg(h, 2f), this);
						if (ch.isAlive() && !big(ch)) Buff.prolong(ch, Paralysis.class, 2f);
					}
					if (c != h.pos && Dungeon.level.flamable[c] && Random.Int(3) == 0) {
						GameScene.add(Blob.seed(c, 4, Fire.class));
					}
				}
			}
			PixelScene.shake(5, 0.8f);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
			return 1f;
		}
	}
}
