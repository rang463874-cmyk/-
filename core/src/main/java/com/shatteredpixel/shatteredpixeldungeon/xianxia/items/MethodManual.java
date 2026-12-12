/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.DaoBook;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Gongfa;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/**
 * Xianxia: 공법 비급 (a cultivation method manual, 0.7, owner: methods other than the starting one are learned from
 * manuals). Reading it learns the method (WndDao lists it from then on); it is used up. One already known is
 * worth a little cultivation instead. The icon shows the grade.
 */
public class MethodManual extends Item {

	public static final String AC_READ = "READ";

	public Gongfa method = Gongfa.BREATHING;

	{
		image = ItemSpriteSheet.METHOD_MANUAL;
		defaultAction = AC_READ;
		unique = false;
	}

	public MethodManual() {
	}

	public MethodManual(Gongfa g) {
		method = g;
	}

	@Override
	public int image() {
		if (method.grade >= 4) return ItemSpriteSheet.UPPER_MANUAL + Math.min(2, method.grade - 4);
		return ItemSpriteSheet.METHOD_MANUAL + Math.max(0, method.grade);
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_READ);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_READ)) return Messages.get(this, "ac_read");
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (!action.equals(AC_READ)) return;
		DaoBook book = DaoBook.get(hero);
		//0.24.2 (owner): a manual/slip that can't be learned yet, or is already known, stays in the pack
		if (book.knows(method)) {
			GLog.w(Messages.get(this, "already"));
			return;
		}
		String why = method.lockReason(hero);
		if (why != null) {
			GLog.w(Messages.get(this, "cannot", method.title()) + " " + why);
			return;
		}
		detach(hero.belongings.backpack);
		hero.spend(1f);
		hero.busy();
		hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.READ);
		if (book.learn(method)) {
			GLog.p(Messages.get(this, "learned", method.title()));
			String lock = method.lockReason(hero);
			if (lock != null) GLog.w(lock);
		} else {
			book.addExp(20f);
			GLog.i(Messages.get(this, "known", method.title()));
		}
	}

	@Override
	public String name() {
		return Messages.get(this, "name", method.title());
	}

	@Override
	public String desc() {
		Hero h = Dungeon.hero;
		StringBuilder sb = new StringBuilder(Messages.get(this, "desc"));
		sb.append("\n\n").append(method.flavor());
		sb.append("\n\n").append(Messages.get(this, "info",
				method.element == null ? Messages.get(com.shatteredpixel.shatteredpixeldungeon.xianxia.Spell.class, "el_none") : method.element.title(),
				Gongfa.gradeName(method.grade)));
		if (h != null) {
			if (DaoBook.get(h).knows(method)) sb.append("\n").append(Messages.get(this, "already"));
			else {
				String lock = method.lockReason(h);
				if (lock != null) sb.append("\n").append(lock);
			}
		}
		return sb.toString();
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
	public boolean isSimilar(Item item) {
		return item instanceof MethodManual && ((MethodManual) item).method == method;
	}

	@Override
	public int value() {
		return 40 + 60 * method.grade;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("method", method.name());
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		try {
			method = Gongfa.valueOf(bundle.getString("method"));
		} catch (Exception e) {
			method = Gongfa.BREATHING;
		}
	}
}
