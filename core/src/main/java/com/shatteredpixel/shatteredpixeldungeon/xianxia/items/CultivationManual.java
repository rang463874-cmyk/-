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

import java.util.ArrayList;

//Xianxia: the class's cultivation manual (공법서). Every cultivator starts with it; its action lists the class
//techniques with their cost and casts the chosen one. Can't be dropped or lost.
public class CultivationManual extends Item {

	public static final String AC_TECHNIQUE = "TECHNIQUE";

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
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_TECHNIQUE)) return Messages.get(this, "ac_technique");
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_TECHNIQUE)) {
			showTechniques(hero);
		}
	}

	private void showTechniques(final Hero hero){
		final ArrayList<Technique> list = Technique.known(hero);
		final Qi qi = Qi.get(hero);
		String[] options = new String[list.size()];
		for (int i = 0; i < list.size(); i++){
			Technique t = list.get(i);
			options[i] = Messages.get(this, "option", t.title(), t.cost, qi.kind().title());
		}
		GameScene.show(new WndOptions(new com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite(this),
				name(), Messages.get(this, "pick", qi.kind().title(), qi.current(), qi.max()), options){
			@Override
			protected boolean enabled(int index) {
				return list.get(index).usable(hero);
			}

			@Override
			protected boolean hasInfo(int index) {
				return true;
			}

			@Override
			protected void onInfo(int index) {
				Technique t = list.get(index);
				GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage(
						new com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite(CultivationManual.this),
						t.title(), t.desc(hero)));
			}

			@Override
			protected void onSelect(int index) {
				list.get(index).use(hero);
			}
		});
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
