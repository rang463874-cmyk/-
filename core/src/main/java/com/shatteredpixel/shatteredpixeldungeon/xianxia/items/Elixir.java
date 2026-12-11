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
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAggression;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfBlast;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfBlink;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfFlock;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfShock;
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
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Lifespan;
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
		return (1f + 0.04f * ArtsBook.get(h).power(Art.ALCHEMY)) * Treasure.alchemyMult(h) * com.shatteredpixel.shatteredpixeldungeon.xianxia.ArtPerks.pillMult(h);
	}

	@Override
	public int image() {
		if (icon() < 12) return ItemSpriteSheet.XIANXIA_PILLS + icon();
		if (icon() < 19) return ItemSpriteSheet.XIANXIA_PILLS2 + icon() - 12;
		return ItemSpriteSheet.XIANXIA_PILLS3 + icon() - 19;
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
		com.shatteredpixel.shatteredpixeldungeon.xianxia.ArtPerks.onPill(hero); //0.19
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

	static void healBy(Hero h, int amount) {
		int heal = Math.min(h.HT - h.HP, amount);
		if (heal > 0) {
			h.HP += heal;
			h.sprite.showStatus(CharSprite.POSITIVE, "+%dHP", heal);
		}
		h.sprite.emitter().burst(Speck.factory(Speck.HEALING), 3);
	}

	// ---- loot ----

	private static final Class<?>[] COMMON = {HealingPill.class, QiPill.class, FastingPill.class, ClearHeartPill.class,
			VajraPill.class, SwiftPill.class, FuryPill.class, InvisPill.class, SensePill.class, AntidotePill.class, BloodPill.class,
			IronSkinPill.class, SwordHeartPill.class, PurgePill.class, FrostHeartPill.class, OceanPill.class, BlazePill.class,
			PureYangPill.class, UnmovingPill.class, ThunderPill.class};
	private static final Class<?>[] RARE = {InsightPill.class, BreakthroughPill.class, MarrowPill.class,
			FoundationPill.class, RootPill.class, QiCapPill.class, CrystalPill.class, NascentPill.class, SoulPill.class,
			LifePill.class, RegrowthPill.class, MeridianPill.class, TribulationWardPill.class, LongevityPill.class};
	private static final Class<?>[] PRECIOUS = {GoldenCorePill.class, RevivalPill.class, DivinePill.class, SourcePill.class};
	/** 0.10: the immortal pills (선단) only lie in the upper realm */
	private static final Class<?>[] PRECIOUS_UPPER = {GoldenCorePill.class, RevivalPill.class, DivinePill.class,
			NineGatePill.class, GreatRevivalPill.class, SourcePill.class};

	/** 0.16: every pill in book order, for the catalog */
	public static final Class<?>[] ALL = {HealingPill.class, QiPill.class, FastingPill.class, ClearHeartPill.class, VajraPill.class,
			SwiftPill.class, FuryPill.class, InsightPill.class, BreakthroughPill.class, MarrowPill.class, GoldenCorePill.class,
			RevivalPill.class, InvisPill.class, SensePill.class, AntidotePill.class, BloodPill.class, FoundationPill.class,
			RootPill.class, QiCapPill.class, CrystalPill.class, NascentPill.class, DivinePill.class, NineGatePill.class,
			SoulPill.class, LifePill.class, GreatRevivalPill.class, IronSkinPill.class, SwordHeartPill.class, RegrowthPill.class,
			PurgePill.class, FrostHeartPill.class, OceanPill.class, BlazePill.class, PureYangPill.class, MeridianPill.class,
			UnmovingPill.class, ThunderPill.class, TribulationWardPill.class, LongevityPill.class, SourcePill.class};

	private static Class<?>[] precious(int depth) {
		return XianxiaHooks.isUpper(depth) ? PRECIOUS_UPPER : PRECIOUS;
	}

	/** a random pill for a floor or a kill: mostly common, sometimes rare, very seldom precious */
	public static Item randomPill() {
		int roll = Random.Int(100);
		Class<?>[] pool = roll < 4 ? precious(Dungeon.depth) : roll < 22 ? RARE : COMMON;
		try {
			return (Item) pool[Random.Int(pool.length)].newInstance();
		} catch (Exception e) {
			return new HealingPill();
		}
	}

	/** a boss's pill: rare or precious */
	public static Item precious() {
		Class<?>[] pool = Random.Int(3) == 0 ? precious(Dungeon.depth) : RARE;
		try {
			return (Item) pool[Random.Int(pool.length)].newInstance();
		} catch (Exception e) {
			return new InsightPill();
		}
	}

	// ========== the pills ==========

	/** 회춘단: heals 30% and closes wounds (bleeding, poison, cripple) */
	public static class HealingPill extends Elixir {
		@Override protected int icon() { return 0; }
		@Override protected void take(Hero h) {
			healBy(h, Math.round(h.HT * 0.3f * potency(h)));
			Buff.detach(h, Bleeding.class);
			Buff.detach(h, Poison.class);
			Buff.detach(h, Cripple.class);
		}
	}

	/** 보원단: restores half the qi pool */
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

	/** 강진단: the next tribulation's lightning is 40% weaker */
	public static class BreakthroughPill extends Elixir {
		@Override protected int icon() { return 8; }
		@Override protected void take(Hero h) {
			BreakAid.grant(h, BreakAid.FACTOR);
			GLog.p(Messages.get(BreakthroughPill.class, "taken"));
		}
	}

	public static class BreakAid extends Buff {
		{
			type = buffType.POSITIVE;
			revivePersists = true;
		}
		public static final float FACTOR = 0.6f;
		/** 0.10: realm pills taken at the right bottleneck ease it more; the lowest factor wins */
		public float factor = FACTOR;
		@Override public int icon() { return BuffIndicator.UPGRADE; }
		@Override public String desc() { return Messages.get(this, "desc", Math.round((1f - factor) * 100)); }
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("factor", factor); }
		@Override public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			factor = b.contains("factor") ? b.getFloat("factor") : FACTOR;
		}

		/** Tribulation.strike */
		public static float factor(Hero h) {
			BreakAid a = h.buff(BreakAid.class);
			return a == null ? 1f : a.factor;
		}

		public static void grant(Hero h, float factor) {
			BreakAid a = Buff.affect(h, BreakAid.class);
			a.factor = Math.min(a.factor, factor);
		}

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
				if (Realm.of(h.lvl) == Realm.FOUNDATION) RealmPill.ease(h, 0.4f);
				else GLog.w(Messages.get(SpiritPill.class, "bottleneck"));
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

		Class<? extends Item> out() { return output; }
		int energy() { return cost; }

		/** 0.21: the higher recipes (pills of 6+ energy, middle and greater talismans and disks) must be learned first */
		public boolean secret() {
			return RecipeGuide.isSecret(this);
		}

		@Override
		public boolean testIngredients(java.util.ArrayList<Item> ingredients) {
			return super.testIngredients(ingredients) && (!secret() || RecipeGuide.knows(output));
		}

		//0.13: the worn craft aids: a second pill or talisman now and then, and they refine with each craft
		@Override
		public Item brew(java.util.ArrayList<Item> ingredients) {
			Item res = super.brew(ingredients);
			Hero h = com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;
			if (res == null || h == null) return res;
			float extra = 0;
			ArtsBook.get(h).onBrewed(res); //0.19: the alchemy trial
			if (res instanceof Elixir) extra = Treasure.extraPillChance(h) + com.shatteredpixel.shatteredpixeldungeon.xianxia.ArtPerks.extraPill(h);
			else if (res instanceof Talisman) { extra = Treasure.keepTalismanChance(h) / 2f; Treasure.onCraft(h, Treasure.TALISMAN); }
			else if (res instanceof FormationDisk) Treasure.onCraft(h, Treasure.FORMATION);
			if (extra > 0 && com.watabou.utils.Random.Float() < extra) {
				res.quantity(res.quantity() + 1);
				com.shatteredpixel.shatteredpixeldungeon.utils.GLog.p(com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(Treasure.class, "extra"));
			}
			return res;
		}
	}

	/** 0.19: the pills of the plain pill recipes, cheapest first (the alchemy trial's targets) */
	public static java.util.ArrayList<Class<? extends Item>> pillsByCost() {
		java.util.ArrayList<PillRecipe> list = new java.util.ArrayList<>();
		for (Recipe r : recipes()) {
			if (r instanceof PillRecipe && Elixir.class.isAssignableFrom(((PillRecipe) r).out())) list.add((PillRecipe) r);
		}
		java.util.Collections.sort(list, (a, b) -> a.energy() - b.energy());
		java.util.ArrayList<Class<? extends Item>> out = new java.util.ArrayList<>();
		for (PillRecipe r : list) if (!out.contains(r.out())) out.add(r.out());
		return out;
	}

	/** two-ingredient recipes, added to Recipe.twoIngredientRecipes */
	public static Recipe[] recipes() {
		Recipe[] base = new Recipe[]{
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
				new PillRecipe(SpiritHerb.Lingzhi.class, Sungrass.Seed.class, 4, LongevityPill.class), //0.24
				new PillRecipe(SpiritHerb.Lingzhi.class, SpiritPill.class, 9, SourcePill.class), //0.24
				new PillRecipe(SpiritHerb.SnowLotus.class, SpiritHerb.Ginseng.class, 10, RevivalPill.class),
				//formation disks (진반): a runestone and a seed
				new PillRecipe(StoneOfBlast.class, Firebloom.Seed.class, 4, FormationDisk.Killing.class),
				new PillRecipe(StoneOfDeepSleep.class, Earthroot.Seed.class, 4, FormationDisk.Trapping.class),
				new PillRecipe(StoneOfIntuition.class, Mageroyal.Seed.class, 4, FormationDisk.Gathering.class),
				new PillRecipe(StoneOfClairvoyance.class, Sungrass.Seed.class, 4, FormationDisk.Guardian.class),
				new PillRecipe(StoneOfFear.class, Blindweed.Seed.class, 4, FormationDisk.Illusion.class),
				//0.10: the owner's pills by realm and by element
				new PillRecipe(SpiritPill.class, Icecap.Seed.class, 6, CrystalPill.class),
				new PillRecipe(SpiritHerb.VermilionFruit.class, SpiritPill.class, 8, NascentPill.class),
				new PillRecipe(SpiritHerb.NineLeaf.class, Mageroyal.Seed.class, 5, SoulPill.class),
				new PillRecipe(SpiritHerb.Ginseng.class, SpiritHerb.Lingzhi.class, 8, LifePill.class),
				new PillRecipe(SpiritHerb.DragonFruit.class, SpiritHerb.NineLeaf.class, 12, DivinePill.class),
				new PillRecipe(Earthroot.Seed.class, Stormvine.Seed.class, 2, IronSkinPill.class),
				new PillRecipe(Firebloom.Seed.class, Stormvine.Seed.class, 3, SwordHeartPill.class),
				new PillRecipe(SpiritHerb.Ginseng.class, Sungrass.Seed.class, 5, RegrowthPill.class),
				new PillRecipe(SpiritHerb.SnowLotus.class, Sorrowmoss.Seed.class, 5, PurgePill.class),
				new PillRecipe(Icecap.Seed.class, Fadeleaf.Seed.class, 3, FrostHeartPill.class),
				new PillRecipe(Mageroyal.Seed.class, Fadeleaf.Seed.class, 3, OceanPill.class),
				new PillRecipe(Firebloom.Seed.class, SpiritHerb.BloodGrass.class, 4, BlazePill.class),
				new PillRecipe(Firebloom.Seed.class, Sungrass.Seed.class, 3, PureYangPill.class),
				new PillRecipe(Earthroot.Seed.class, SpiritHerb.Ginseng.class, 4, MeridianPill.class),
				new PillRecipe(Earthroot.Seed.class, Swiftthistle.Seed.class, 2, UnmovingPill.class),
				new PillRecipe(Stormvine.Seed.class, Swiftthistle.Seed.class, 3, ThunderPill.class),
				new PillRecipe(Stormvine.Seed.class, SpiritPill.class, 5, TribulationWardPill.class),
				//0.10: the owner's formations (disks: a runestone and a seed or a spirit herb)
				new PillRecipe(StoneOfFlock.class, Earthroot.Seed.class, 3, FormationDisk.FiveElements.class),
				new PillRecipe(StoneOfIntuition.class, Starflower.Seed.class, 6, FormationDisk.BigDipper.class),
				new PillRecipe(StoneOfBlink.class, Blindweed.Seed.class, 6, FormationDisk.NinePalaces.class),
				new PillRecipe(StoneOfBlast.class, Swiftthistle.Seed.class, 6, FormationDisk.TenThousandSwords.class),
				new PillRecipe(StoneOfAggression.class, Blindweed.Seed.class, 6, FormationDisk.GengMetal.class),
				new PillRecipe(StoneOfDeepSleep.class, SpiritHerb.BloodGrass.class, 6, FormationDisk.WoodBind.class),
				new PillRecipe(StoneOfClairvoyance.class, SpiritHerb.Ginseng.class, 6, FormationDisk.GreenEmperor.class),
				new PillRecipe(StoneOfFear.class, Icecap.Seed.class, 6, FormationDisk.IceSeal.class),
				new PillRecipe(StoneOfDeepSleep.class, Icecap.Seed.class, 6, FormationDisk.WeakWater.class),
				new PillRecipe(StoneOfBlast.class, SpiritHerb.VermilionFruit.class, 6, FormationDisk.BaguaFurnace.class),
				new PillRecipe(StoneOfClairvoyance.class, Earthroot.Seed.class, 6, FormationDisk.EarthWall.class),
				new PillRecipe(StoneOfAggression.class, Earthroot.Seed.class, 6, FormationDisk.KunlunGravity.class),
				new PillRecipe(StoneOfShock.class, Stormvine.Seed.class, 6, FormationDisk.ThunderPrison.class),
				//0.11: talismans (부적): a scroll for the paper and a seed or spirit herb for the ink
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution.class, Firebloom.Seed.class, 3, Talisman.FireT.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfLullaby.class, Icecap.Seed.class, 3, Talisman.FrostT.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging.class, Stormvine.Seed.class, 3, Talisman.ThunderT.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse.class, Earthroot.Seed.class, 3, Talisman.WardT.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation.class, Swiftthistle.Seed.class, 3, Talisman.SwiftT.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging.class, Sungrass.Seed.class, 3, Talisman.Bloom.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation.class, Fadeleaf.Seed.class, 3, Talisman.InvertedGates.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMirrorImage.class, Fadeleaf.Seed.class, 3, Talisman.FleshMask.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTerror.class, Blindweed.Seed.class, 3, Talisman.HiddenRealm.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping.class, Blindweed.Seed.class, 3, Talisman.KarmaSever.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfLullaby.class, Earthroot.Seed.class, 3, Talisman.EarthPrison.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse.class, Sungrass.Seed.class, 5, Talisman.KarmaTransfer.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify.class, Starflower.Seed.class, 5, Talisman.Fortune.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfLullaby.class, Fadeleaf.Seed.class, 5, Talisman.MirrorFlower.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify.class, Sorrowmoss.Seed.class, 5, Talisman.Oblivion.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMirrorImage.class, Icecap.Seed.class, 5, Talisman.VoidMirror.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRage.class, Blindweed.Seed.class, 5, Talisman.HeartDemon.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTerror.class, Sorrowmoss.Seed.class, 5, Talisman.GhostParade.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse.class, Mageroyal.Seed.class, 5, Talisman.Silence.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution.class, SpiritHerb.BloodGrass.class, 5, Talisman.KarmaChain.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfLullaby.class, Sorrowmoss.Seed.class, 5, Talisman.FalseDeath.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRetribution.class, Stormvine.Seed.class, 5, Talisman.LesserTribulation.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMagicMapping.class, Earthroot.Seed.class, 5, Talisman.Sumeru.class),
				//0.20: the last pills, the 상품 talismans and the great formations get recipes too
				new PillRecipe(SpiritHerb.DragonFruit.class, SpiritHerb.VermilionFruit.class, 15, NineGatePill.class),
				new PillRecipe(SpiritHerb.DragonFruit.class, SpiritHerb.SnowLotus.class, 16, GreatRevivalPill.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRage.class, SpiritHerb.BloodGrass.class, 8, Talisman.BorrowedLife.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse.class, SpiritHerb.SnowLotus.class, 8, Talisman.ReturnLight.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTerror.class, MonsterLoot.DreamHerb.class, 8, Talisman.SoulExile.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMirrorImage.class, MonsterLoot.FoxTailPowder.class, 8, Talisman.Possession.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify.class, SpiritHerb.Lingzhi.class, 8, Talisman.Decree.class),
				new PillRecipe(com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging.class, SpiritHerb.VermilionFruit.class, 8, Talisman.LeyBurst.class),
				new PillRecipe(StoneOfBlast.class, MonsterLoot.SwordShard.class, 12, FormationDisk.ZhuxianSword.class),
				new PillRecipe(StoneOfIntuition.class, MonsterLoot.FoxPearl.class, 12, FormationDisk.Starfield.class),
				new PillRecipe(StoneOfClairvoyance.class, MonsterLoot.IronPlate.class, 12, FormationDisk.HeavenSeal.class),
				new PillRecipe(StoneOfBlast.class, SpiritHerb.DragonFruit.class, 12, FormationDisk.VermilionBird.class),
				new PillRecipe(StoneOfShock.class, BossLoot.ThunderShard.class, 12, FormationDisk.NineHeavensThunder.class),
		};

		Recipe[] loot0 = MonsterLoot.recipes(); //0.14: the lower monsters' materials
		Recipe[] boss = BossLoot.recipes(); //0.18: the lower bosses' materials
		Recipe[] loot = java.util.Arrays.copyOf(loot0, loot0.length + boss.length);
		System.arraycopy(boss, 0, loot, loot0.length, boss.length);
		Recipe[] all = java.util.Arrays.copyOf(base, base.length + loot.length);
		System.arraycopy(loot, 0, all, base.length, loot.length);
		all = java.util.Arrays.copyOf(all, all.length + 1);
		all[all.length - 1] = new TreasureForge(); //0.20: treasures (법보)
		return all;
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

	/** 축기단: lays the foundation: the main method +200 progress and a full pool of qi; at the peak of qi
	 *  refining it eases the tribulation into foundation building */
	public static class FoundationPill extends RealmPill {
		@Override protected int icon() { return 16; }
		@Override protected Realm realm() { return Realm.QI_REFINING; }
		@Override protected float methodExp() { return 200f; }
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

	/** 0.24 연수단: +5% of the lifespan limit in years (15 at least) */
	public static class LongevityPill extends Elixir {
		@Override protected int icon() { return 48; }
		@Override protected void take(Hero h) {
			Lifespan.addYears(h, Lifespan.share(h, 0.05f, 15f) * potency(h));
		}
		@Override public int value() { return 60 * quantity; }
	}

	/** 0.24 수원단: the source of life: the lifespan limit +10% for good */
	public static class SourcePill extends Elixir {
		@Override protected int icon() { return 49; }
		@Override protected void take(Hero h) {
			Lifespan.addShare(h, 0.1f * potency(h));
		}
		@Override public int value() { return 150 * quantity; }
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

	// ========== 0.10: the owner's pills by realm ==========

	/** a breakthrough pill (돌파단): progress for the main method and a full sea of qi; taken at the peak of its realm
	 *  it loosens that bottleneck: the next tribulation strikes much softer */
	public static abstract class RealmPill extends Elixir {
		protected abstract Realm realm();
		protected float methodExp() { return 120f * (realm().ordinal() + 1); }
		protected float easeFactor() { return 0.5f; }

		@Override protected void take(Hero h) {
			DaoBook.get(h).addExp(methodExp() * potency(h));
			Qi.get(h).refill();
			if (Realm.isPeak(h.lvl) && Realm.of(h.lvl) == realm()) {
				ease(h, easeFactor());
			} else if (Realm.of(h.lvl).ordinal() < realm().ordinal()) {
				//too strong for this body: the surplus qi tears at the meridians
				int cost = h.HP / 5;
				if (cost > 0) h.damage(cost, this);
				GLog.w(Messages.get(RealmPill.class, "too_strong"));
			}
			h.sprite.emitter().burst(Speck.factory(Speck.STAR), 8);
		}

		static void ease(Hero h, float factor) {
			BreakAid.grant(h, factor);
			GLog.p(Messages.get(RealmPill.class, "eased", Math.round((1f - BreakAid.factor(h)) * 100)));
		}

		@Override public String desc() {
			String into = realm() == Realm.SOUL_FORMATION
					? Messages.get(com.shatteredpixel.shatteredpixeldungeon.xianxia.Tribulation.class, "name_ascension")
					: Realm.values()[realm().ordinal() + 1].title();
			return super.desc() + "\n\n" + Messages.get(RealmPill.class, "realm", into,
					Math.round((1f - easeFactor()) * 100));
		}
	}

	/** 응정단: crystallises the qi on the foundation; eases the way into the core realm */
	public static class CrystalPill extends RealmPill {
		@Override protected int icon() { return 19; }
		@Override protected Realm realm() { return Realm.FOUNDATION; }
	}

	/** 화영단: breaks the golden core so a nascent soul can be conceived */
	public static class NascentPill extends RealmPill {
		@Override protected int icon() { return 20; }
		@Override protected Realm realm() { return Realm.CORE_FORMATION; }
		@Override public int value() { return 80 * quantity; }
	}

	/** 화신단: merges the nascent soul with the laws of heaven and earth */
	public static class DivinePill extends RealmPill {
		@Override protected int icon() { return 23; }
		@Override protected Realm realm() { return Realm.NASCENT_SOUL; }
		@Override protected float easeFactor() { return 0.45f; }
		@Override public int value() { return 120 * quantity; }
	}

	/** 구규선단: turns the nine openings into immortal ones: the ascension's bottleneck, and an immortal body
	 *  (max HP +10, max qi +10 for good) */
	public static class NineGatePill extends RealmPill {
		@Override protected int icon() { return 24; }
		@Override protected Realm realm() { return Realm.SOUL_FORMATION; }
		@Override protected float easeFactor() { return 0.4f; }
		@Override protected void take(Hero h) {
			super.take(h);
			Buff.affect(h, Marrow.class).hp += 10;
			Buff.affect(h, QiCap.class).amount += 10;
			h.updateHT(true);
			GameScene.flash(0x80FFF0C0);
		}
		@Override public int value() { return 200 * quantity; }
	}

	/** 양혼단: nourishes the soul: qi flows back by itself and the mind can't be shaken, 150 turns */
	public static class SoulPill extends Elixir {
		@Override protected int icon() { return 21; }
		@Override protected void take(Hero h) {
			Buff.prolong(h, SoulNourish.class, 150f * potency(h));
			h.sprite.emitter().burst(Speck.factory(Speck.CALM), 6);
		}
	}

	public static class SoulNourish extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
			immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror.class);
			immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread.class);
			immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm.class);
			immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok.class);
			immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo.class);
		}
		@Override public boolean act() {
			if (target instanceof Hero && ((Hero) target).heroClass.isXianxia()) Qi.get((Hero) target).gain(0.3f);
			return super.act();
		}
		@Override public int icon() { return BuffIndicator.MIND_VISION; }
		@Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(0.6f, 0.8f, 1f); }
		@Override public float iconFadePercent() { return Math.max(0, (150f - visualcooldown()) / 150f); }
	}

	/** 속명단: a thread of life for 300 turns: the first deadly blow leaves the hero standing with 30% health */
	public static class LifePill extends Elixir {
		@Override protected int icon() { return 22; }
		@Override protected void take(Hero h) {
			Buff.prolong(h, LifeThread.class, 300f * potency(h));
			h.sprite.emitter().burst(Speck.factory(Speck.HEALING), 4);
		}
		@Override public int value() { return 60 * quantity; }
	}

	public static class LifeThread extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
		}
		@Override public int icon() { return BuffIndicator.HEALING; }
		@Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(1f, 0.8f, 0.3f); }
		@Override public float iconFadePercent() { return Math.max(0, (300f - visualcooldown()) / 300f); }

		public static boolean save(Hero h) {
			LifeThread t = h.buff(LifeThread.class);
			if (t == null) return false;
			t.detach();
			h.HP = Math.max(1, Math.round(h.HT * 0.3f));
			Buff.prolong(h, Invulnerability.class, 1f);
			GLog.p(Messages.get(LifeThread.class, "saved"));
			if (h.sprite != null) h.sprite.emitter().burst(Speck.factory(Speck.HEALING), 6);
			return true;
		}
	}

	/** 태을환혼단: the legendary immortal revival: kept in the pack, brings the hero back with full health and qi */
	public static class GreatRevivalPill extends Elixir {
		@Override protected int icon() { return 25; }
		@Override protected boolean canTake(Hero h) {
			GLog.i(Messages.get(GreatRevivalPill.class, "passive"));
			return false;
		}
		@Override protected void take(Hero h) { }
		@Override public int value() { return 300 * quantity; }
		@Override public ArrayList<String> actions(Hero hero) {
			ArrayList<String> actions = super.actions(hero);
			actions.remove(AC_TAKE);
			return actions;
		}

		static boolean revive(Hero h) {
			GreatRevivalPill pill = h.belongings.getItem(GreatRevivalPill.class);
			if (pill == null) return false;
			pill.detach(h.belongings.backpack);
			h.HP = h.HT;
			Qi.get(h).refill();
			PotionOfHealing.cure(h);
			Buff.detach(h, Injury.class);
			Buff.prolong(h, Invulnerability.class, Invulnerability.DURATION * 1.5f);
			GameScene.flash(0x80FFF0A0);
			Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
			GLog.p(Messages.get(GreatRevivalPill.class, "revived"));
			if (h.sprite != null) h.sprite.emitter().burst(Speck.factory(Speck.HEALING), 12);
			return true;
		}
	}

	/** XianxiaHooks.tryRevive: the thread of life first, then the revival pills (the common one before the immortal one) */
	public static boolean reviveAny(Hero h) {
		return LifeThread.save(h) || RevivalPill.revive(h) || GreatRevivalPill.revive(h); //XianxiaHooks.tryRevive puts the returning light talisman after the thread
	}

	// ========== 0.10: the owner's pills by element ==========

	/** shared timed buff with a fading icon */
	public static abstract class PillBuff extends FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
		}
		protected abstract float full();
		@Override public float iconFadePercent() { return Math.max(0, (full() - visualcooldown()) / full()); }
	}

	/** 경금단 (metal): skin like steel, extra armor for 30 turns */
	public static class IronSkinPill extends Elixir {
		@Override protected int icon() { return 26; }
		@Override protected void take(Hero h) {
			Buff.prolong(h, IronSkin.class, IronSkin.DURATION * potency(h));
			h.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 6);
		}
	}

	public static class IronSkin extends PillBuff {
		public static final float DURATION = 30f;
		@Override protected float full() { return DURATION; }
		@Override public int icon() { return BuffIndicator.ARMOR; }
		@Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(0.9f, 0.9f, 0.6f); }
		/** XianxiaHooks.drBonus */
		public static int armor(Hero h) {
			if (h.buff(IronSkin.class) == null) return 0;
			return Random.IntRange(2 + h.lvl / 6, 4 + h.lvl / 3);
		}
	}

	/** 태백검심단 (metal): a sword heart, every attack ignores armor for 25 turns */
	public static class SwordHeartPill extends Elixir {
		@Override protected int icon() { return 27; }
		@Override protected void take(Hero h) {
			Buff.prolong(h, SwordHeart.class, SwordHeart.DURATION * potency(h));
			h.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 6);
		}
	}

	public static class SwordHeart extends PillBuff {
		public static final float DURATION = 25f;
		@Override protected float full() { return DURATION; }
		@Override public int icon() { return BuffIndicator.WEAPON; }
		@Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(1f, 1f, 0.7f); }
		/** Char.attack: the hero's armor roll against the enemy */
		public static boolean pierces(com.shatteredpixel.shatteredpixeldungeon.actors.Char attacker) {
			return attacker instanceof Hero && attacker.buff(SwordHeart.class) != null;
		}
	}

	/** 생생조화단 (wood): flesh and bone grow back like plants: all health over a few turns, wounds closed */
	public static class RegrowthPill extends Elixir {
		@Override protected int icon() { return 28; }
		@Override protected void take(Hero h) {
			int total = Math.round(h.HT * potency(h));
			Buff.affect(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing.class).setHeal(total, 0.12f, 2);
			Buff.detach(h, Bleeding.class);
			Buff.detach(h, Cripple.class);
			Buff.detach(h, Injury.class);
			h.sprite.emitter().burst(Speck.factory(Speck.HEALING), 6);
		}
		@Override public int value() { return 50 * quantity; }
	}

	/** 만독해액단 (wood): neutralises every poison; immune for 100 turns and resistant for good */
	public static class PurgePill extends Elixir {
		@Override protected int icon() { return 29; }
		@Override protected void take(Hero h) {
			Buff.detach(h, Poison.class);
			Buff.detach(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion.class);
			Buff.prolong(h, Antidote.class, 100f * potency(h));
			if (h.buff(PoisonWard.class) == null) {
				Buff.affect(h, PoisonWard.class);
				GLog.p(Messages.get(PurgePill.class, "ward"));
			}
			h.sprite.emitter().burst(Speck.factory(Speck.CALM), 6);
		}
	}

	/** permanent: poison and foul gases do half as much */
	public static class PoisonWard extends Buff {
		{
			revivePersists = true;
			resistances.add(Poison.class);
			resistances.add(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas.class);
			resistances.add(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas.class);
			resistances.add(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion.class);
		}
	}

	/** 현빙청심단 (water): ice-cold calm: puts out fire and rage, and keeps them away for 60 turns */
	public static class FrostHeartPill extends Elixir {
		@Override protected int icon() { return 30; }
		@Override protected void take(Hero h) {
			Buff.detach(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning.class);
			Buff.detach(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok.class);
			Buff.detach(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror.class);
			Buff.detach(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm.class);
			Buff.detach(h, Injury.class);
			Buff.prolong(h, ColdHeart.class, ColdHeart.DURATION * potency(h));
			h.sprite.emitter().burst(Speck.factory(Speck.STEAM), 6);
		}
	}

	public static class ColdHeart extends PillBuff {
		public static final float DURATION = 60f;
		{
			immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning.class);
			immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire.class);
			immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok.class);
			immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror.class);
			immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm.class);
		}
		@Override protected float full() { return DURATION; }
		@Override public int icon() { return BuffIndicator.IMMUNITY; }
		@Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(0.5f, 0.8f, 1f); }
	}

	/** 창해무량단 (water): the dantian as wide as the sea: max qi doubled and filled, 30 turns */
	public static class OceanPill extends Elixir {
		@Override protected int icon() { return 31; }
		@Override protected void take(Hero h) {
			Buff.prolong(h, BoundlessSea.class, BoundlessSea.DURATION * potency(h));
			Qi.get(h).refill();
			h.sprite.emitter().burst(Speck.factory(Speck.BLUE_LIGHT), 8);
		}
	}

	public static class BoundlessSea extends PillBuff {
		public static final float DURATION = 30f;
		@Override protected float full() { return DURATION; }
		@Override public int icon() { return BuffIndicator.RECHARGING; }
		@Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(0.3f, 0.6f, 1f); }
		/** Qi.max */
		public static float mult(Hero h) {
			return h.buff(BoundlessSea.class) != null ? 2f : 1f;
		}
		@Override public void detach() {
			super.detach();
			if (target instanceof Hero) Qi.get((Hero) target).gain(0); //clamps to the normal pool
		}
	}

	/** 적염폭기단 (fire): forbidden: burns qi to fight a realm above (damage +60%, accuracy +30%, evasion +20% for
	 *  15 turns), costs a fifth of health, leaves the hero weak and drained */
	public static class BlazePill extends Elixir {
		@Override protected int icon() { return 32; }
		@Override protected void take(Hero h) {
			int cost = h.HP / 5;
			if (cost > 0) h.damage(cost, this);
			Buff.prolong(h, Blaze.class, Blaze.DURATION * potency(h));
			h.sprite.emitter().burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle.FACTORY, 10);
		}
	}

	public static class Blaze extends PillBuff {
		public static final float DURATION = 15f;
		public static final float DAMAGE = 1.6f, ACCURACY = 1.3f, EVASION = 1.2f;
		@Override protected float full() { return DURATION; }
		@Override public int icon() { return BuffIndicator.FURY; }
		@Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(1f, 0.4f, 0.1f); }
		@Override public void detach() {
			super.detach();
			if (target instanceof Hero && target.isAlive()) {
				Buff.prolong(target, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness.class, 20f);
				Qi qi = Qi.get((Hero) target);
				qi.drain(qi.current());
			}
		}
		public static boolean on(Hero h) {
			return h.buff(Blaze.class) != null;
		}
	}

	/** 순양단 (fire): pure yang: burns away curses on worn gear, chill and hexes; no cold for 60 turns */
	public static class PureYangPill extends Elixir {
		@Override protected int icon() { return 33; }
		@Override protected void take(Hero h) {
			boolean any = com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRemoveCurse.uncurse(h,
					h.belongings.weapon, h.belongings.armor, h.belongings.artifact, h.belongings.misc, h.belongings.ring);
			Buff.detach(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill.class);
			Buff.detach(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost.class);
			Buff.detach(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex.class);
			Buff.detach(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness.class);
			Buff.detach(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Degrade.class);
			Buff.prolong(h, PureYang.class, PureYang.DURATION * potency(h));
			if (any) GLog.p(Messages.get(PureYangPill.class, "uncursed"));
			h.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 8);
		}
	}

	public static class PureYang extends PillBuff {
		public static final float DURATION = 60f;
		{
			immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill.class);
			immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost.class);
			immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Freezing.class);
		}
		@Override protected float full() { return DURATION; }
		@Override public int icon() { return BuffIndicator.IMMUNITY; }
		@Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(1f, 0.7f, 0.3f); }
	}

	/** 후토진원단 (earth): settles torn meridians: heals the tribulation injury, and the next failed tribulation
	 *  costs neither experience nor an injury */
	public static class MeridianPill extends Elixir {
		@Override protected int icon() { return 34; }
		@Override protected void take(Hero h) {
			Buff.detach(h, Injury.class);
			Buff.affect(h, MeridianAnchor.class);
			GLog.p(Messages.get(MeridianPill.class, "taken"));
			h.sprite.emitter().burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.EarthParticle.FACTORY, 6);
		}
	}

	public static class MeridianAnchor extends Buff {
		{
			type = buffType.POSITIVE;
			revivePersists = true;
		}
		@Override public int icon() { return BuffIndicator.UPGRADE; }
		@Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(0.8f, 0.6f, 0.3f); }
		@Override public String desc() { return Messages.get(this, "desc"); }
		/** Tribulation.fail: true if the anchor took the loss */
		public static boolean absorbs(Hero h) {
			MeridianAnchor a = h.buff(MeridianAnchor.class);
			if (a == null) return false;
			a.detach();
			return true;
		}
	}

	/** 금강부동단 (earth): feet one with the earth: can't be knocked back, stunned, crippled or slowed, 40 turns */
	public static class UnmovingPill extends Elixir {
		@Override protected int icon() { return 35; }
		@Override protected void take(Hero h) {
			Buff.detach(h, Cripple.class);
			Buff.detach(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow.class);
			Buff.detach(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis.class);
			Buff.detach(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo.class);
			Buff.prolong(h, Unmoving.class, Unmoving.DURATION * potency(h));
			h.sprite.emitter().burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.EarthParticle.FACTORY, 6);
		}
	}

	public static class Unmoving extends PillBuff {
		public static final float DURATION = 40f;
		{
			immunities.add(Cripple.class);
			immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow.class);
			immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis.class);
			immunities.add(com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo.class);
		}
		@Override protected float full() { return DURATION; }
		@Override public int icon() { return BuffIndicator.ARMOR; }
		@Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(0.8f, 0.6f, 0.3f); }
		/** WandOfBlastWave.throwChar */
		public static boolean holds(com.shatteredpixel.shatteredpixeldungeon.actors.Char ch) {
			return ch.buff(Unmoving.class) != null || ch.buff(MonsterLoot.Tempered.class) != null;
		}
	}

	/** 자소뇌정단 (thunder): lightning in the nerves: haste, evasion +40% and accuracy +20% for 30 turns */
	public static class ThunderPill extends Elixir {
		@Override protected int icon() { return 36; }
		@Override protected void take(Hero h) {
			Buff.prolong(h, Haste.class, 10f * potency(h));
			Buff.prolong(h, ThunderEssence.class, ThunderEssence.DURATION * potency(h));
			h.sprite.emitter().burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle.FACTORY, 10);
		}
	}

	public static class ThunderEssence extends PillBuff {
		public static final float DURATION = 30f;
		public static final float EVASION = 1.4f, ACCURACY = 1.2f;
		@Override protected float full() { return DURATION; }
		@Override public int icon() { return BuffIndicator.HASTE; }
		@Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(0.8f, 0.5f, 1f); }
		public static boolean on(Hero h) {
			return h.buff(ThunderEssence.class) != null;
		}
	}

	/** 피겁단 (thunder): drinks in the tribulation's lightning: the next 3 strikes on the hero are absorbed */
	public static class TribulationWardPill extends Elixir {
		@Override protected int icon() { return 37; }
		@Override protected void take(Hero h) {
			TribulationWard w = Buff.affect(h, TribulationWard.class);
			w.charges = Math.min(TribulationWard.MAX, w.charges + 3);
			GLog.p(Messages.get(TribulationWardPill.class, "taken", w.charges));
			h.sprite.emitter().burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle.FACTORY, 8);
		}
	}

	public static class TribulationWard extends Buff {
		public static final int MAX = 6;
		{
			type = buffType.POSITIVE;
			revivePersists = true;
		}
		public int charges = 0;
		@Override public int icon() { return BuffIndicator.LIGHT; }
		@Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(0.7f, 0.5f, 1f); }
		@Override public String iconTextDisplay() { return Integer.toString(charges); }
		@Override public String desc() { return Messages.get(this, "desc", charges); }
		/** Tribulation.strike: true if this strike on the hero was absorbed */
		public static boolean absorb(Hero h) {
			TribulationWard w = h.buff(TribulationWard.class);
			if (w == null || w.charges <= 0) return false;
			if (--w.charges <= 0) w.detach();
			if (h.sprite != null) h.sprite.showStatus(CharSprite.POSITIVE, Messages.get(TribulationWard.class, "absorbed"));
			return true;
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("charges", charges); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); charges = b.getInt("charges"); }
	}
}
