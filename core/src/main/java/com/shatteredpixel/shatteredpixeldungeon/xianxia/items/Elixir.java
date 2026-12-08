/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Blindweed;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;
import com.shatteredpixel.shatteredpixeldungeon.plants.Fadeleaf;
import com.shatteredpixel.shatteredpixeldungeon.plants.Firebloom;
import com.shatteredpixel.shatteredpixeldungeon.plants.Icecap;
import com.shatteredpixel.shatteredpixeldungeon.plants.Mageroyal;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sorrowmoss;
import com.shatteredpixel.shatteredpixeldungeon.plants.Starflower;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfClairvoyance;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfDeepSleep;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfFear;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfIntuition;
import com.shatteredpixel.shatteredpixeldungeon.plants.Stormvine;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Art;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.ArtsBook;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.DaoBook;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Injury;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Qi;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Realm;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaHooks;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Xianxia: 단약 (elixirs, 0.7, owner). Pills with one effect each; most are refined in the alchemy pot from two
 * spirit herbs (vanilla seeds), the rare ones only drop. Every pill trains the alchemy art, and the alchemy art
 * makes pills stronger (+4% per rank power). One random pill lies on every regular floor; monsters drop a few.
 * The qi gathering pill (SpiritPill) stays its own class.
 */
public abstract class Elixir extends Item {

	public static final String AC_TAKE = "TAKE";

	{
		stackable = true;
		defaultAction = AC_TAKE;
	}

	/** icon index in the pill row */
	protected abstract int icon();

	protected boolean canTake(Hero h) {
		return true;
	}

	protected abstract void take(Hero h);

	/** the alchemy art's boost */
	protected static float potency(Hero h) {
		return 1f + 0.04f * ArtsBook.get(h).power(Art.ALCHEMY);
	}

	@Override
	public int image() {
		return icon() < 12 ? ItemSpriteSheet.XIANXIA_PILLS + icon() : ItemSpriteSheet.XIANXIA_PILLS2 + icon() - 12;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_TAKE);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_TAKE)) return Messages.get(Elixir.class, "ac_take");
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (!action.equals(AC_TAKE)) return;
		if (!canTake(hero)) return;
		detach(hero.belongings.backpack);
		hero.spend(1f);
		hero.busy();
		hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.DRINK);
		take(hero);
		XianxiaHooks.train(Art.ALCHEMY);
		updateQuickslot();
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public int value() {
		return 25 * quantity;
	}

	@Override
	public String desc() {
		String recipe = Messages.get(this, "recipe");
		return Messages.get(this, "desc") + (recipe.contains("!!!") ? "" : "\n\n" + recipe);
	}

	private static void healBy(Hero h, int amount) {
		int heal = Math.min(h.HT - h.HP, amount);
		if (heal > 0) {
			h.HP += heal;
			h.sprite.showStatus(CharSprite.POSITIVE, "+%dHP", heal);
		}
		h.sprite.emitter().burst(Speck.factory(Speck.HEALING), 3);
	}

	// ---- loot ----

	private static final Class<?>[] COMMON = {HealingPill.class, QiPill.class, FastingPill.class, ClearHeartPill.class,
			VajraPill.class, SwiftPill.class, FuryPill.class, InvisPill.class, SensePill.class, AntidotePill.class, BloodPill.class};
	private static final Class<?>[] RARE = {InsightPill.class, BreakthroughPill.class, MarrowPill.class,
			FoundationPill.class, RootPill.class, QiCapPill.class};
	private static final Class<?>[] PRECIOUS = {GoldenCorePill.class, RevivalPill.class};

	/** a random pill for a floor or a kill: mostly common, sometimes rare, very seldom precious */
	public static Item randomPill() {
		int roll = Random.Int(100);
		Class<?>[] pool = roll < 4 ? PRECIOUS : roll < 22 ? RARE : COMMON;
		try {
			return (Item) pool[Random.Int(pool.length)].newInstance();
		} catch (Exception e) {
			return new HealingPill();
		}
	}

	/** a boss's pill: rare or precious */
	public static Item precious() {
		Class<?>[] pool = Random.Int(3) == 0 ? PRECIOUS : RARE;
		try {
			return (Item) pool[Random.Int(pool.length)].newInstance();
		} catch (Exception e) {
			return new InsightPill();
		}
	}

	// ========== the pills ==========

	/** 요상단: heals 30% and closes wounds (bleeding, poison, cripple) */
	public static class HealingPill extends Elixir {
		@Override protected int icon() { return 0; }
		@Override protected void take(Hero h) {
			healBy(h, Math.round(h.HT * 0.3f * potency(h)));
			Buff.detach(h, Bleeding.class);
			Buff.detach(h, Poison.class);
			Buff.detach(h, Cripple.class);
		}
	}

	/** 회기단: restores half the qi pool */
	public static class QiPill extends Elixir {
		@Override protected int icon() { return 1; }
		@Override protected void take(Hero h) {
			Qi qi = Qi.get(h);
			qi.gain(qi.max() * 0.5f * potency(h));
			h.sprite.emitter().burst(Speck.factory(Speck.BLUE_LIGHT), 6);
		}
	}

	/** 벽곡단: the classic cultivator's meal, as filling as a ration */
	public static class FastingPill extends Elixir {
		@Override protected int icon() { return 2; }
		@Override protected void take(Hero h) {
			Buff.affect(h, Hunger.class).satisfy(Hunger.HUNGRY);
			XianxiaHooks.onFoodEaten(h);
		}
	}

	/** 청심단: clears the mind: heals the tribulation injury and every harmful state */
	public static class ClearHeartPill extends Elixir {
		@Override protected int icon() { return 3; }
		@Override protected void take(Hero h) {
			Buff.detach(h, Injury.class);
			PotionOfHealing.cure(h);
			for (Buff b : h.buffs().toArray(new Buff[0])) {
				if (b.type == Buff.buffType.NEGATIVE) b.detach();
			}
			h.sprite.emitter().burst(Speck.factory(Speck.CALM), 6);
		}
	}

	/** 금강단: a shield of a quarter of max HP */
	public static class VajraPill extends Elixir {
		@Override protected int icon() { return 4; }
		@Override protected void take(Hero h) {
			Buff.affect(h, Barrier.class).setShield(Math.round(h.HT * 0.25f * potency(h)));
			h.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 6);
		}
	}

	/** 경신단: haste */
	public static class SwiftPill extends Elixir {
		@Override protected int icon() { return 5; }
		@Override protected void take(Hero h) {
			Buff.prolong(h, Haste.class, 15f * potency(h));
		}
	}

	/** 폭기단: +30% damage for 20 turns, burns 10% of current HP */
	public static class FuryPill extends Elixir {
		@Override protected int icon() { return 6; }
		@Override protected void take(Hero h) {
			int cost = h.HP / 10;
			if (cost > 0) h.damage(cost, this);
			Buff.prolong(h, Fury.class, 20f * potency(h));
		}
	}

	public static class Fury extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
		}
		public static final float DAMAGE = 1.3f;
		@Override public int icon() { return BuffIndicator.FURY; }
		@Override public float iconFadePercent() { return Math.max(0, (20f - visualcooldown()) / 20f); }
	}

	/** 오도단: insight: the main method +80 progress, every art +5 experience */
	public static class InsightPill extends Elixir {
		@Override protected int icon() { return 7; }
		@Override protected void take(Hero h) {
			DaoBook.get(h).addExp(80f * potency(h));
			ArtsBook book = ArtsBook.get(h);
			for (Art a : Art.values()) book.addExp(a, 5f * potency(h));
			h.sprite.emitter().burst(Speck.factory(Speck.STAR), 6);
		}
	}

	/** 파경단: the next tribulation's lightning is 40% weaker */
	public static class BreakthroughPill extends Elixir {
		@Override protected int icon() { return 8; }
		@Override protected void take(Hero h) {
			Buff.affect(h, BreakAid.class);
			GLog.p(Messages.get(BreakthroughPill.class, "taken"));
		}
	}

	public static class BreakAid extends Buff {
		{
			type = buffType.POSITIVE;
			revivePersists = true;
		}
		public static final float FACTOR = 0.6f;
		@Override public int icon() { return BuffIndicator.UPGRADE; }
		@Override public String desc() { return Messages.get(this, "desc"); }

		/** the tribulation ended either way */
		public static void spent(Hero h) {
			Buff.detach(h, BreakAid.class);
		}
	}

	/** 세수단: washes the marrow: +4 max HP for good */
	public static class MarrowPill extends Elixir {
		@Override protected int icon() { return 9; }
		@Override protected void take(Hero h) {
			Marrow m = Buff.affect(h, Marrow.class);
			m.hp += Math.round(4 * potency(h));
			h.updateHT(true);
			GLog.p(Messages.get(MarrowPill.class, "taken", m.hp));
		}
	}

	public static class Marrow extends Buff {
		{
			revivePersists = true;
		}
		public int hp = 0;
		public static int bonus(Hero h) {
			Marrow m = h.buff(Marrow.class);
			return m == null ? 0 : m.hp;
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("hp", hp); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); hp = b.getInt("hp"); }
	}

	/** 구전금단: nine-turn golden pill: full health and a whole level of cultivation */
	public static class GoldenCorePill extends Elixir {
		@Override protected int icon() { return 10; }
		@Override protected void take(Hero h) {
			healBy(h, h.HT);
			Qi.get(h).refill();
			if (Realm.isPeak(h.lvl) && h.exp >= h.maxExp()) {
				GLog.w(Messages.get(SpiritPill.class, "bottleneck"));
			} else {
				h.earnExp(h.maxExp(), GoldenCorePill.class);
			}
			GameScene.flash(0x80FFE080);
		}
		@Override public int value() { return 150 * quantity; }
	}

	/** 환혼단: kept in the pack; brings the hero back from death once (XianxiaHooks.tryRevive) */
	public static class RevivalPill extends Elixir {
		@Override protected int icon() { return 11; }
		@Override protected boolean canTake(Hero h) {
			GLog.i(Messages.get(RevivalPill.class, "passive"));
			return false;
		}
		@Override protected void take(Hero h) { }
		@Override public int value() { return 150 * quantity; }
		@Override public ArrayList<String> actions(Hero hero) {
			ArrayList<String> actions = super.actions(hero);
			actions.remove(AC_TAKE);
			return actions;
		}

		/** Hero.die: true if a pill saved the hero */
		public static boolean revive(Hero h) {
			RevivalPill pill = h.belongings.getItem(RevivalPill.class);
			if (pill == null) return false;
			pill.detach(h.belongings.backpack);
			h.HP = h.HT / 2;
			PotionOfHealing.cure(h);
			Buff.detach(h, Injury.class);
			Buff.prolong(h, Invulnerability.class, Invulnerability.DURATION);
			GameScene.flash(0x80FF8040);
			Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
			GLog.p(Messages.get(RevivalPill.class, "revived"));
			if (h.sprite != null) h.sprite.emitter().burst(Speck.factory(Speck.HEALING), 10);
			return true;
		}
	}

	// ========== recipes (alchemy pot) ==========

	static class PillRecipe extends Recipe.SimpleRecipe {
		@SuppressWarnings("unchecked")
		PillRecipe(Class<? extends Item> a, Class<? extends Item> b, int cost, Class<? extends Item> out) {
			inputs = new Class[]{a, b};
			inQuantity = new int[]{1, 1};
			this.cost = cost;
			output = out;
			outQuantity = 1;
		}
	}

	/** two-ingredient recipes, added to Recipe.twoIngredientRecipes */
	public static Recipe[] recipes() {
		return new Recipe[]{
				new PillRecipe(Sungrass.Seed.class, Earthroot.Seed.class, 2, HealingPill.class),
				new PillRecipe(Mageroyal.Seed.class, Stormvine.Seed.class, 2, QiPill.class),
				new PillRecipe(Earthroot.Seed.class, Fadeleaf.Seed.class, 1, FastingPill.class),
				new PillRecipe(Mageroyal.Seed.class, Icecap.Seed.class, 3, ClearHeartPill.class),
				new PillRecipe(Earthroot.Seed.class, Icecap.Seed.class, 2, VajraPill.class),
				new PillRecipe(Swiftthistle.Seed.class, Fadeleaf.Seed.class, 2, SwiftPill.class),
				new PillRecipe(Firebloom.Seed.class, Blindweed.Seed.class, 2, FuryPill.class),
				new PillRecipe(Starflower.Seed.class, Mageroyal.Seed.class, 4, InsightPill.class),
				new PillRecipe(SpiritPill.class, Starflower.Seed.class, 6, BreakthroughPill.class),
				new PillRecipe(SpiritPill.class, Sungrass.Seed.class, 5, MarrowPill.class),
				//0.9: more pills, and the spirit herbs (영약) as ingredients
				new PillRecipe(Blindweed.Seed.class, Fadeleaf.Seed.class, 2, InvisPill.class),
				new PillRecipe(Stormvine.Seed.class, Blindweed.Seed.class, 2, SensePill.class),
				new PillRecipe(Sorrowmoss.Seed.class, Sungrass.Seed.class, 2, AntidotePill.class),
				new PillRecipe(SpiritHerb.BloodGrass.class, Sungrass.Seed.class, 3, BloodPill.class),
				new PillRecipe(SpiritHerb.Ginseng.class, SpiritPill.class, 5, FoundationPill.class),
				new PillRecipe(SpiritHerb.NineLeaf.class, SpiritHerb.Lingzhi.class, 8, RootPill.class),
				new PillRecipe(SpiritHerb.SnowLotus.class, Mageroyal.Seed.class, 5, QiCapPill.class),
				new PillRecipe(SpiritHerb.Lingzhi.class, SpiritHerb.VermilionFruit.class, 10, GoldenCorePill.class),
				new PillRecipe(SpiritHerb.SnowLotus.class, SpiritHerb.Ginseng.class, 10, RevivalPill.class),
				//formation disks (진반): a runestone and a seed
				new PillRecipe(StoneOfBlast.class, Firebloom.Seed.class, 4, FormationDisk.Killing.class),
				new PillRecipe(StoneOfDeepSleep.class, Earthroot.Seed.class, 4, FormationDisk.Trapping.class),
				new PillRecipe(StoneOfIntuition.class, Mageroyal.Seed.class, 4, FormationDisk.Gathering.class),
				new PillRecipe(StoneOfClairvoyance.class, Sungrass.Seed.class, 4, FormationDisk.Guardian.class),
				new PillRecipe(StoneOfFear.class, Blindweed.Seed.class, 4, FormationDisk.Illusion.class),
		};
	}

	// ========== 0.9 pills ==========

	/** 은형단: invisibility */
	public static class InvisPill extends Elixir {
		@Override protected int icon() { return 12; }
		@Override protected void take(Hero h) {
			Buff.affect(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility.class, 20f * potency(h));
			h.sprite.emitter().burst(Speck.factory(Speck.SMOKE), 6);
		}
	}

	/** 신식단: divine sense, every creature on the floor for a while */
	public static class SensePill extends Elixir {
		@Override protected int icon() { return 13; }
		@Override protected void take(Hero h) {
			Buff.affect(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision.class, 30f * potency(h));
			Dungeon.observe();
		}
	}

	/** 벽독단: cures poison and wards off poison and foul gases */
	public static class AntidotePill extends Elixir {
		@Override protected int icon() { return 14; }
		@Override protected void take(Hero h) {
			Buff.detach(h, Poison.class);
			Buff.prolong(h, Antidote.class, 60f * potency(h));
			h.sprite.emitter().burst(Speck.factory(Speck.CALM), 6);
		}
	}

	public static class Antidote extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
			immunities.add(Poison.class);
			immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas.class);
			immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas.class);
			immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion.class);
			immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StenchGas.class);
		}
		@Override public int icon() { return BuffIndicator.IMMUNITY; }
		@Override public float iconFadePercent() { return Math.max(0, (60f - visualcooldown()) / 60f); }
	}

	/** 혈기단: blood and qi flow back over time (60% of max HP) */
	public static class BloodPill extends Elixir {
		@Override protected int icon() { return 15; }
		@Override protected void take(Hero h) {
			int total = Math.round(h.HT * 0.6f * potency(h));
			Buff.affect(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing.class).setHeal(total, 0f, Math.max(1, total / 20));
		}
	}

	/** 축기단: lays the foundation: the main method +200 progress and a full pool of qi */
	public static class FoundationPill extends Elixir {
		@Override protected int icon() { return 16; }
		@Override protected void take(Hero h) {
			DaoBook.get(h).addExp(200f * potency(h));
			Qi.get(h).refill();
			h.sprite.emitter().burst(Speck.factory(Speck.STAR), 8);
		}
	}

	/** 세령단: washes the spirit roots: +0.2 purity for good (at most +1) */
	public static class RootPill extends Elixir {
		@Override protected int icon() { return 17; }
		@Override protected void take(Hero h) {
			com.shatteredpixel.shatteredpixeldungeon.xianxia.SpiritRoot r = com.shatteredpixel.shatteredpixeldungeon.xianxia.SpiritRoot.get(h);
			if (r == null) return;
			r.refine(0.2f);
			h.updateHT(false);
			GLog.p(Messages.get(RootPill.class, "taken", Math.round(r.purity() * 100)));
			h.sprite.emitter().burst(Speck.factory(Speck.UP), 6);
		}
	}

	/** 태청단: widens the sea of qi: max qi +10 for good */
	public static class QiCapPill extends Elixir {
		@Override protected int icon() { return 18; }
		@Override protected void take(Hero h) {
			QiCap c = Buff.affect(h, QiCap.class);
			c.amount += Math.round(10 * potency(h));
			GLog.p(Messages.get(QiCapPill.class, "taken", c.amount));
			h.sprite.emitter().burst(Speck.factory(Speck.BLUE_LIGHT), 6);
		}
	}

	public static class QiCap extends Buff {
		{
			revivePersists = true;
		}
		public int amount = 0;
		public static int bonus(Hero h) {
			QiCap c = h.buff(QiCap.class);
			return c == null ? 0 : c.amount;
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("amount", amount); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); amount = b.getInt("amount"); }
	}
}
