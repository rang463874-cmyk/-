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

	public static int duration(Hero h) {
		return Math.round(15 + 3 * power(h));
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
		detach(hero.belongings.backpack);
		int r = radius(hero), turns = duration(hero);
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
			f.strength = Math.max(f.strength, 1f + power(hero));
			GameScene.add(f);
		}
		XianxiaHooks.train(Art.FORMATION);
		GLog.i(Messages.get(FormationDisk.class, "set", name()));
		Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
		hero.sprite.operate(cell);
		hero.spendAndNext(1f);
	}

	@Override
	public String desc() {
		Hero h = Dungeon.hero;
		String s = Messages.get(this, "desc");
		if (h != null) s += "\n\n" + Messages.get(FormationDisk.class, "stats", radius(h), duration(h));
		return s;
	}

	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
	@Override public int value() { return 40 * quantity; }

	public static Item randomDisk() {
		switch (Random.Int(5)) {
			case 0: return new Killing();
			case 1: return new Trapping();
			case 2: return new Gathering();
			case 3: return new Guardian();
			default: return new Illusion();
		}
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
}
