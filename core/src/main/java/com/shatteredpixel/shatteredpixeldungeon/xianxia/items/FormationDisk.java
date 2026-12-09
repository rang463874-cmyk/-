/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Art;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.ArtsBook;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Formation;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Realm;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.SpiritRoot;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaHooks;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Xianxia: 진반 (formation disks, 0.9, owner). Set on a tile in sight within RANGE: a formation field of radius 2
 * (3 from formation rank 3) holds there for 15 + 3 x formation power turns. Setting one trains the formation art.
 * Made in the alchemy pot from a runestone and a seed (Elixir.recipes), sometimes found.
 */
public abstract class FormationDisk extends Item {

	public static final String AC_SET = "SET";
	public static final int RANGE = 4;

	{
		stackable = true;
		defaultAction = AC_SET;
	}

	protected abstract int icon();

	protected abstract Class<? extends Formation.Field> field();

	/** 0.10: 0 = lower realms' formations, 1 = middle (golden core..nascent soul), 2 = the high formations */
	public int tier() { return 0; }

	/** 0.10: an element formation is stronger for a hero with that spirit root */
	protected SpiritRoot.Element element() { return null; }

	public static int tierRealmLevel(int tier) {
		return tier == 0 ? 0 : tier == 1 ? Realm.CORE_FORMATION.first : Realm.SOUL_FORMATION.first;
	}

	@Override
	public int image() {
		return ItemSpriteSheet.FORMATION_DISKS + icon();
	}

	public static float power(Hero h) {
		return ArtsBook.get(h).power(Art.FORMATION);
	}

	public static int radius(Hero h) {
		return power(h) >= 3 ? 3 : 2;
	}

	public int radiusFor(Hero h) {
		return radius(h) + (tier() >= 2 ? 1 : 0) + Treasure.formationRadius(h) + com.shatteredpixel.shatteredpixeldungeon.xianxia.ArtPerks.formationRadius(h);
	}

	public float strengthFor(Hero h) {
		float s = (1f + power(h) + Treasure.formationStrength(h)) * com.shatteredpixel.shatteredpixeldungeon.xianxia.ArtPerks.formationStrength(h);
		SpiritRoot.Element e = element();
		SpiritRoot root = SpiritRoot.get(h);
		if (e != null && root != null && root.has(e)) s *= 1.25f;
		return s;
	}

	public static int duration(Hero h) {
		return Math.round((15 + 3 * power(h)) * com.shatteredpixel.shatteredpixeldungeon.xianxia.ArtPerks.formationTurns(h)) + Treasure.formationTurns(h);
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_SET);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_SET)) return Messages.get(FormationDisk.class, "ac_set");
		return super.actionName(action, hero);
	}

	@Override
	public void execute(final Hero hero, String action) {
		super.execute(hero, action);
		if (!action.equals(AC_SET)) return;
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect(Integer cell) {
				if (cell == null) return;
				if (hero.lvl < tierRealmLevel(tier())) {
					GLog.w(Messages.get(FormationDisk.class, "too_weak", Realm.of(tierRealmLevel(tier())).title()));
					return;
				}
				if (!Dungeon.level.heroFOV[cell] || Dungeon.level.solid[cell] || Dungeon.level.distance(hero.pos, cell) > RANGE) {
					GLog.w(Messages.get(FormationDisk.class, "bad_cell"));
					return;
				}
				set(hero, cell);
			}

			@Override
			public String prompt() {
				return Messages.get(FormationDisk.class, "prompt");
			}
		});
	}

	private void set(Hero hero, int cell) {
		if (com.watabou.utils.Random.Float() < com.shatteredpixel.shatteredpixeldungeon.xianxia.ArtPerks.keepDisk(hero)) {
			GLog.p(Messages.get(com.shatteredpixel.shatteredpixeldungeon.xianxia.ArtPerks.class, "disk_kept", name()));
		} else {
			detach(hero.belongings.backpack);
		}
		int r = radiusFor(hero), turns = duration(hero);
		int w = Dungeon.level.width();
		int cx = cell % w, cy = cell / w;
		Formation.Field f = null;
		for (int y = cy - r; y <= cy + r; y++) {
			for (int x = cx - r; x <= cx + r; x++) {
				if (x <= 0 || y <= 0 || x >= w - 1 || y >= Dungeon.level.height() - 1) continue;
				int c = x + y * w;
				if (Dungeon.level.solid[c] || Dungeon.level.distance(cell, c) > r) continue;
				f = Blob.seed(c, turns, field());
				if (Dungeon.level.heroFOV[c]) CellEmitter.get(c).burst(Speck.factory(Speck.LIGHT), 2);
			}
		}
		if (f != null) {
			f.strength = Math.max(f.strength, strengthFor(hero));
			GameScene.add(f);
		}
		XianxiaHooks.train(Art.FORMATION);
		Treasure.onCraft(hero, Treasure.FORMATION);
		GLog.i(Messages.get(FormationDisk.class, "set", name()));
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		hero.sprite.operate(cell);
		hero.spendAndNext(1f);
	}

	@Override
	public String desc() {
		Hero h = Dungeon.hero;
		String s = Messages.get(this, "desc");
		if (tier() > 0) s += "\n\n" + Messages.get(FormationDisk.class, "tier", Realm.of(tierRealmLevel(tier())).title());
		if (element() != null) s += "\n\n" + Messages.get(FormationDisk.class, "element", element().title());
		if (h != null) s += "\n\n" + Messages.get(FormationDisk.class, "stats", radiusFor(h), duration(h));
		return s;
	}

	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
	@Override public int value() { return 40 * quantity; }

	//public for the catalog
	public static final Class<?>[] ALL = {Killing.class, Trapping.class, Gathering.class, Guardian.class, Illusion.class,
			FiveElements.class, BigDipper.class, NinePalaces.class, ZhuxianSword.class, Starfield.class, HeavenSeal.class,
			TenThousandSwords.class, GengMetal.class, WoodBind.class, GreenEmperor.class, IceSeal.class, WeakWater.class,
			BaguaFurnace.class, VermilionBird.class, EarthWall.class, KunlunGravity.class, NineHeavensThunder.class,
			ThunderPrison.class};

	/** a random disk for the current floor: middle formations from floor 11, the high ones only in the upper realm */
	public static Item randomDisk() {
		int maxTier = XianxiaHooks.isUpper(Dungeon.depth) ? 2 : Dungeon.depth >= 11 ? 1 : 0;
		ArrayList<FormationDisk> pool = new ArrayList<>();
		for (Class<?> c : ALL) {
			try {
				FormationDisk d = (FormationDisk) c.newInstance();
				if (d.tier() <= maxTier) pool.add(d);
			} catch (Exception ignored) { }
		}
		return pool.isEmpty() ? new Killing() : Random.element(pool);
	}

	public static class Killing extends FormationDisk {
		@Override protected int icon() { return 0; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.Killing.class; }
	}

	public static class Trapping extends FormationDisk {
		@Override protected int icon() { return 1; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.Trapping.class; }
	}

	public static class Gathering extends FormationDisk {
		@Override protected int icon() { return 2; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.Gathering.class; }
	}

	public static class Guardian extends FormationDisk {
		@Override protected int icon() { return 3; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.Guardian.class; }
	}

	public static class Illusion extends FormationDisk {
		@Override protected int icon() { return 4; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.Illusion.class; }
	}

	public static class FiveElements extends FormationDisk {
		@Override protected int icon() { return 5; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.FiveElements.class; }
	}

	public static class BigDipper extends FormationDisk {
		@Override protected int icon() { return 6; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.BigDipper.class; }
		@Override public int tier() { return 1; }
		@Override public int value() { return 60 * quantity; }
	}

	public static class NinePalaces extends FormationDisk {
		@Override protected int icon() { return 7; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.NinePalaces.class; }
		@Override public int tier() { return 1; }
		@Override public int value() { return 60 * quantity; }
	}

	public static class ZhuxianSword extends FormationDisk {
		@Override protected int icon() { return 8; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.ZhuxianSword.class; }
		@Override public int tier() { return 2; }
		@Override public int value() { return 120 * quantity; }
	}

	public static class Starfield extends FormationDisk {
		@Override protected int icon() { return 9; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.Starfield.class; }
		@Override public int tier() { return 2; }
		@Override public int value() { return 120 * quantity; }
	}

	public static class HeavenSeal extends FormationDisk {
		@Override protected int icon() { return 10; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.HeavenSeal.class; }
		@Override public int tier() { return 2; }
		@Override public int value() { return 120 * quantity; }
	}

	public static class TenThousandSwords extends FormationDisk {
		@Override protected int icon() { return 11; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.TenThousandSwords.class; }
		@Override public int tier() { return 1; }
		@Override protected SpiritRoot.Element element() { return SpiritRoot.Element.METAL; }
		@Override public int value() { return 60 * quantity; }
	}

	public static class GengMetal extends FormationDisk {
		@Override protected int icon() { return 12; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.GengMetal.class; }
		@Override public int tier() { return 1; }
		@Override protected SpiritRoot.Element element() { return SpiritRoot.Element.METAL; }
		@Override public int value() { return 60 * quantity; }
	}

	public static class WoodBind extends FormationDisk {
		@Override protected int icon() { return 13; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.WoodBind.class; }
		@Override public int tier() { return 1; }
		@Override protected SpiritRoot.Element element() { return SpiritRoot.Element.WOOD; }
		@Override public int value() { return 60 * quantity; }
	}

	public static class GreenEmperor extends FormationDisk {
		@Override protected int icon() { return 14; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.GreenEmperor.class; }
		@Override public int tier() { return 1; }
		@Override protected SpiritRoot.Element element() { return SpiritRoot.Element.WOOD; }
		@Override public int value() { return 60 * quantity; }
	}

	public static class IceSeal extends FormationDisk {
		@Override protected int icon() { return 15; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.IceSeal.class; }
		@Override public int tier() { return 1; }
		@Override protected SpiritRoot.Element element() { return SpiritRoot.Element.WATER; }
		@Override public int value() { return 60 * quantity; }
	}

	public static class WeakWater extends FormationDisk {
		@Override protected int icon() { return 16; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.WeakWater.class; }
		@Override public int tier() { return 1; }
		@Override protected SpiritRoot.Element element() { return SpiritRoot.Element.WATER; }
		@Override public int value() { return 60 * quantity; }
	}

	public static class BaguaFurnace extends FormationDisk {
		@Override protected int icon() { return 17; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.BaguaFurnace.class; }
		@Override public int tier() { return 1; }
		@Override protected SpiritRoot.Element element() { return SpiritRoot.Element.FIRE; }
		@Override public int value() { return 60 * quantity; }
	}

	public static class VermilionBird extends FormationDisk {
		@Override protected int icon() { return 18; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.VermilionBird.class; }
		@Override public int tier() { return 2; }
		@Override protected SpiritRoot.Element element() { return SpiritRoot.Element.FIRE; }
		@Override public int value() { return 120 * quantity; }
	}

	public static class EarthWall extends FormationDisk {
		@Override protected int icon() { return 19; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.EarthWall.class; }
		@Override public int tier() { return 1; }
		@Override protected SpiritRoot.Element element() { return SpiritRoot.Element.EARTH; }
		@Override public int value() { return 60 * quantity; }
	}

	public static class KunlunGravity extends FormationDisk {
		@Override protected int icon() { return 20; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.KunlunGravity.class; }
		@Override public int tier() { return 1; }
		@Override protected SpiritRoot.Element element() { return SpiritRoot.Element.EARTH; }
		@Override public int value() { return 60 * quantity; }
	}

	public static class NineHeavensThunder extends FormationDisk {
		@Override protected int icon() { return 21; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.NineHeavensThunder.class; }
		@Override public int tier() { return 2; }
		@Override protected SpiritRoot.Element element() { return SpiritRoot.Element.THUNDER; }
		@Override public int value() { return 120 * quantity; }
	}

	public static class ThunderPrison extends FormationDisk {
		@Override protected int icon() { return 22; }
		@Override protected Class<? extends Formation.Field> field() { return Formation.ThunderPrison.class; }
		@Override public int tier() { return 1; }
		@Override protected SpiritRoot.Element element() { return SpiritRoot.Element.THUNDER; }
		@Override public int value() { return 60 * quantity; }
	}
}
