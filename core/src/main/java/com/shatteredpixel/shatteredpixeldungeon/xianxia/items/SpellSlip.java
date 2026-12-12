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
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Spell;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/**
 * Xianxia: 법술 옥간 (a jade slip holding one spell, 0.7). Pressing it to the brow learns the spell; it is used up.
 * A spell already known gives a little spell art experience instead. The icon shows the grade.
 */
public class SpellSlip extends Item {

	public static final String AC_READ = "READ";

	public Spell spell = Spell.QI_BOLT;

	{
		image = ItemSpriteSheet.SPELL_SLIP;
		defaultAction = AC_READ;
	}

	public SpellSlip() {
	}

	public SpellSlip(Spell s) {
		spell = s;
	}

	@Override
	public int image() {
		return ItemSpriteSheet.SPELL_SLIP + Math.max(0, Math.min(3, spell.grade));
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
		if (book.knows(spell)) {
			GLog.w(Messages.get(this, "already"));
			return;
		}
		String why = spell.lockReason(hero);
		if (why != null) {
			GLog.w(Messages.get(this, "cannot", spell.title()) + " " + why);
			return;
		}
		detach(hero.belongings.backpack);
		hero.spend(1f);
		hero.busy();
		hero.sprite.operate(hero.pos);
		Sample.INSTANCE.play(Assets.Sounds.READ);
		if (book.learn(spell)) {
			GLog.p(Messages.get(this, "learned", spell.title()));
			String lock = spell.lockReason(hero);
			if (lock != null) GLog.w(lock);
			else if (book.slottedCount() < DaoBook.slots(hero)) {
				book.toggle(spell);
				GLog.i(Messages.get(this, "slotted", spell.title()));
			}
		} else {
			com.shatteredpixel.shatteredpixeldungeon.xianxia.ArtsBook.get(hero)
					.addExp(com.shatteredpixel.shatteredpixeldungeon.xianxia.Art.SPELL, 15f);
			GLog.i(Messages.get(this, "known", spell.title()));
		}
	}

	@Override
	public String name() {
		return Messages.get(this, "name", spell.title());
	}

	@Override
	public String desc() {
		Hero h = Dungeon.hero;
		StringBuilder sb = new StringBuilder(Messages.get(this, "desc"));
		if (h != null) {
			sb.append("\n\n").append(spell.desc(h));
			if (DaoBook.get(h).knows(spell)) sb.append("\n\n").append(Messages.get(this, "already"));
			else {
				String lock = spell.lockReason(h);
				if (lock != null) sb.append("\n\n").append(lock);
			}
		} else {
			sb.append("\n\n").append(spell.flavor());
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
		return item instanceof SpellSlip && ((SpellSlip) item).spell == spell;
	}

	@Override
	public int value() {
		return 30 + 50 * spell.grade;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("spell", spell.name());
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		try {
			spell = Spell.valueOf(bundle.getString("spell"));
		} catch (Exception e) {
			spell = Spell.QI_BOLT;
		}
	}
}
