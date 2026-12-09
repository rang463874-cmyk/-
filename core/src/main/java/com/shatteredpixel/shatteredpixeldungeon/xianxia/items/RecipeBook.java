package com.shatteredpixel.shatteredpixeldungeon.xianxia.items;

import com.shatteredpixel.shatteredpixeldungeon.items.journal.AlchemyPage;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

/** 0.20: a recipe book (비전서): picking it up adds its page to the alchemy guide for good, like a guide page */
public class RecipeBook extends AlchemyPage {

	private int index() {
		for (int i = 0; i < RecipeGuide.PAGES.length; i++) if (RecipeGuide.PAGES[i].equals(page())) return i;
		return 0;
	}

	@Override
	public int image() {
		return RecipeGuide.icons()[index()];
	}

	@Override
	public String name() {
		return Messages.get(RecipeBook.class, "name_" + index());
	}

	@Override
	public String desc() {
		return Messages.get(RecipeBook.class, "desc");
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return new ItemSprite.Glowing(0xFFEE99, 1.5f);
	}
}
