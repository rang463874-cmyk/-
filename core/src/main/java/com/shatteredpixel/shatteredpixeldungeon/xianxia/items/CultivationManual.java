/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Qi;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Technique;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.DaoBook;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Spell;

import java.util.ArrayList;

//Xianxia: the class's cultivation manual (공법서). Every cultivator starts with it; its action lists the class
//techniques with their cost and casts the chosen one. Can't be dropped or lost.
public class CultivationManual extends Item {

	public static final String AC_TECHNIQUE = "TECHNIQUE";
	public static final String AC_DAO = "DAO";
	public static final String AC_BURN = "BURN_LIFE"; //0.24: 연수, burning years for strength

	{
		image = ItemSpriteSheet.MANUAL_ORTHODOX;
		defaultAction = AC_TECHNIQUE;
		unique = true;
		bones = false;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.remove(AC_DROP);
		actions.remove(AC_THROW);
		actions.add(AC_TECHNIQUE);
		actions.add(AC_DAO);
		com.shatteredpixel.shatteredpixeldungeon.xianxia.Lifespan l = com.shatteredpixel.shatteredpixeldungeon.xianxia.Lifespan.get(hero);
		if (l != null && !l.eternal()) actions.add(AC_BURN);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_TECHNIQUE)) return Messages.get(this, "ac_technique");
		if (action.equals(AC_DAO)) return Messages.get(this, "ac_dao");
		if (action.equals(AC_BURN)) return Messages.get(this, "ac_burn");
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_TECHNIQUE)) {
			showTechniques(hero);
		} else if (action.equals(AC_DAO)) {
			GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.xianxia.WndDao());
		} else if (action.equals(AC_BURN)) {
			final int cost = Math.round(com.shatteredpixel.shatteredpixeldungeon.xianxia.Lifespan.burnCost(hero));
			GameScene.show(new WndOptions(new com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite(this),
					Messages.get(this, "burn_title"), Messages.get(this, "burn_prompt", cost),
					Messages.get(this, "burn_yes"), Messages.get(this, "burn_no")) {
				@Override
				protected void onSelect(int index) {
					if (index == 0) com.shatteredpixel.shatteredpixeldungeon.xianxia.Lifespan.burnLife(hero);
				}
			});
		}
	}

	//the class techniques, then the spells in the slots (WndDao); long press puts one on the spell quickslots
	private void showTechniques(final Hero hero){
		GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.xianxia.WndCasts(hero, this));
	}

	private String kindKey(){
		Hero hero = Dungeon.hero;
		if (hero == null) return "ORTHODOX";
		if (Qi.immortal(hero)) return "IMMORTAL";
		if (hero.heroClass == HeroClass.DEMONIC) return "DEMONIC";
		if (hero.heroClass == HeroClass.YAO) return "YAO";
		if (hero.heroClass == HeroClass.WANDERER) return "WANDERER";
		return "ORTHODOX";
	}

	@Override
	public int image() {
		switch (kindKey()){
			case "IMMORTAL": return ItemSpriteSheet.MANUAL_IMMORTAL;
			case "DEMONIC":  return ItemSpriteSheet.MANUAL_DEMONIC;
			case "YAO":      return ItemSpriteSheet.MANUAL_YAO;
			case "WANDERER": return ItemSpriteSheet.MANUAL_WANDERER;
			default:         return ItemSpriteSheet.MANUAL_ORTHODOX;
		}
	}

	@Override
	public String name() {
		return Messages.get(this, "name_" + kindKey());
	}

	@Override
	public String desc() {
		StringBuilder sb = new StringBuilder(Messages.get(this, "desc_" + kindKey()));
		Hero hero = Dungeon.hero;
		if (hero != null){
			sb.append("\n\n").append(Messages.get(this, "known"));
			for (Technique t : Technique.known(hero)){
				sb.append("\n_- ").append(t.title()).append("_ (").append(t.cost).append(")");
			}
			com.shatteredpixel.shatteredpixeldungeon.xianxia.Gongfa main = DaoBook.get(hero).main();
			if (main != null) sb.append("\n\n").append(Messages.get(this, "main_line", main.title(), DaoBook.get(hero).layer(main)));
			String rebirth = com.shatteredpixel.shatteredpixeldungeon.xianxia.Rebirth.summary();
			if (rebirth != null) sb.append("\n\n").append(rebirth);
			com.shatteredpixel.shatteredpixeldungeon.xianxia.SpiritRoot root = hero.buff(com.shatteredpixel.shatteredpixeldungeon.xianxia.SpiritRoot.class);
			if (root != null) sb.append("\n\n").append(root.summary());
			com.shatteredpixel.shatteredpixeldungeon.xianxia.Origin origin = hero.buff(com.shatteredpixel.shatteredpixeldungeon.xianxia.Origin.class);
			if (origin != null && origin.chosen) sb.append("\n\n").append(origin.summary());
			String chal = com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaChallenges.summary();
			if (chal != null) sb.append("\n\n").append(chal);
		}
		return sb.toString();
	}

	@Override
	public boolean keptThroughLostInventory() {
		return true;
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
		return 0;
	}
}
