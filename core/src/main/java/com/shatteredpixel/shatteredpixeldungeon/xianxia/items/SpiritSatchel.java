/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.items;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.bags.Bag;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.ArtsBook;

/**
 * Xianxia 0.22 (owner, Dec 10 2026): 영물낭, a side bag for spirit herbs, talismans and formation disks, in every
 * cultivator's start kit (older saves get it once from XianxiaHooks.tick).
 */
public class SpiritSatchel extends Bag {

	{
		image = ItemSpriteSheet.SPIRIT_SATCHEL;
	}

	public static boolean holds(Item item) {
		return item instanceof SpiritHerb || item instanceof Talisman || item instanceof FormationDisk;
	}

	@Override
	public boolean canHold(Item item) {
		return holds(item) && super.canHold(item);
	}

	@Override
	public int capacity() {
		return 30;
	}

	@Override
	public int value() {
		return 30;
	}

	/** once per run */
	public static void grant(Hero h) {
		if (h == null || !h.heroClass.isXianxia()) return;
		ArtsBook b = ArtsBook.get(h);
		if (b.satchelGiven) return;
		b.satchelGiven = true;
		if (h.belongings.getItem(SpiritSatchel.class) == null) new SpiritSatchel().collect();
	}
}
