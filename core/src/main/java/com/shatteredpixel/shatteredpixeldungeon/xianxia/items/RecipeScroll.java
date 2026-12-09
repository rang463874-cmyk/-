package com.shatteredpixel.shatteredpixeldungeon.xianxia.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

/** 0.21: a secret recipe (비전 제조법) on a jade slip: reading it lets the hero brew one higher pill, talisman or disk */
public class RecipeScroll extends Item {

	public static final String AC_READ = "READ";

	private String out = null;

	{
		stackable = false;
		defaultAction = AC_READ;
	}

	public RecipeScroll() { }

	public RecipeScroll(Class<?> out) {
		this.out = out.getName();
	}

	/** a secret recipe the hero doesn't know yet (kind -1 = any), or null if they know them all */
	public static RecipeScroll random(int kind) {
		Elixir.PillRecipe r = RecipeGuide.randomUnknown(kind);
		return r == null ? null : new RecipeScroll(r.out());
	}

	public Class<?> output() {
		if (out == null) {
			Elixir.PillRecipe r = RecipeGuide.randomUnknown(-1);
			if (r == null) r = RecipeGuide.secrets().get(0);
			out = r.out().getName();
		}
		try {
			return Class.forName(out);
		} catch (Exception e) {
			return Elixir.FoundationPill.class;
		}
	}

	public Elixir.PillRecipe recipe() {
		return RecipeGuide.secretFor(output());
	}

	public int kind() { return RecipeGuide.kindOf(output()); }

	private String outName() {
		try {
			return ((Item) output().newInstance()).name();
		} catch (Exception e) {
			return "?";
		}
	}

	@Override public int image() { return ItemSpriteSheet.ALCH_PAGE; }

	@Override
	public ItemSprite.Glowing glowing() {
		switch (kind()) {
			case 1: return new ItemSprite.Glowing(0xFFCC44, 2f);
			case 2: return new ItemSprite.Glowing(0x66CCFF, 2f);
			default: return new ItemSprite.Glowing(0x66FF88, 2f);
		}
	}

	@Override public boolean isIdentified() { return true; }
	@Override public boolean isUpgradable() { return false; }

	@Override
	public int value() {
		Elixir.PillRecipe r = recipe();
		return 30 + 5 * (r == null ? 6 : r.energy());
	}

	@Override
	public String name() {
		return Messages.get(RecipeScroll.class, "name_" + kind(), outName());
	}

	@Override
	public String desc() {
		Elixir.PillRecipe r = recipe();
		StringBuilder in = new StringBuilder();
		if (r != null) {
			for (Item i : r.getIngredients()) {
				if (in.length() > 0) in.append(" + ");
				in.append(i.name());
			}
		}
		String s = Messages.get(RecipeScroll.class, "desc", outName(), in.toString(), r == null ? 0 : r.energy());
		if (RecipeGuide.knows(output())) s += "\n\n" + Messages.get(RecipeScroll.class, "known");
		return s;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> a = super.actions(hero);
		a.add(AC_READ);
		return a;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_READ)) return Messages.get(RecipeScroll.class, "ac_read");
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (!action.equals(AC_READ)) return;
		if (!RecipeGuide.learn(hero, output())) {
			GLog.w(Messages.get(RecipeScroll.class, "already", outName()));
			return;
		}
		detach(hero.belongings.backpack);
		GLog.p(Messages.get(RecipeScroll.class, "learned", outName()));
		if (hero.sprite != null) hero.sprite.operate(hero.pos);
		hero.spendAndNext(1f);
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		if (out != null) bundle.put("out", out);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		out = bundle.contains("out") ? bundle.getString("out") : null;
	}
}
