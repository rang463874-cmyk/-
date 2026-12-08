/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaHooks;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

//Xianxia 0.16 (owner): storage pouches (저물대) sold in the shops. Each grade multiplies the backpack's room
//(x2, x3, x5, ...); buying a higher grade on a later floor replaces the one worn. Owner's names (0.16.1): 하품/중품/상품
//저물대, then the small world (소세계) and the great world (대세계). The grade lives on the backpack
//(Belongings.Backpack.pouch), so it is restored before the bag's items are, and the pouch itself is used up.
public class StoragePouch extends Item {

	//backpack room multiplier per grade 1..5 (grade 0 = the plain backpack)
	public static final int[] MULT = {1, 2, 3, 5, 10, 20};
	public static final int MAX_TIER = MULT.length - 1;

	public int tier = 1;

	{
		image = ItemSpriteSheet.STORAGE_POUCH;
		unique = true;
	}

	public StoragePouch tier(int t){
		tier = Math.max(1, Math.min(MAX_TIER, t));
		image = ItemSpriteSheet.STORAGE_POUCH + tier - 1;
		return this;
	}

	/** Belongings.Backpack.capacity: the base room (20) times the worn pouch's multiplier */
	public static int capacity(int base, int pouch){
		return base * MULT[Math.max(0, Math.min(MAX_TIER, pouch))];
	}

	public static int worn(Hero h){
		return h == null ? 0 : h.belongings.backpack.pouch;
	}

	/** the grade a shop on this floor sells: 하품 6, 중품 11, 상품 16 and the imp's shop, 소세계 27/32, 대세계 37/42 */
	public static int tierForDepth(int depth){
		if (XianxiaHooks.isUpper(depth)) return depth >= 37 ? 5 : 4;
		if (depth >= 16) return 3;
		if (depth >= 11) return 2;
		return 1;
	}

	/** ShopRoom.generateItems: this floor's pouch, unless the hero already wears one as good */
	public static Item forShop(){
		int t = tierForDepth(Dungeon.depth);
		if (Dungeon.hero != null && worn(Dungeon.hero) >= t) return null;
		return new StoragePouch().tier(t);
	}

	@Override
	public boolean doPickUp(Hero hero, int pos) {
		Belongings.Backpack bag = hero.belongings.backpack;
		if (tier <= bag.pouch) {
			GLog.i(Messages.get(this, "not_better"));
			return super.doPickUp(hero, pos);
		}
		int old = bag.pouch;
		bag.pouch = tier;
		Catalog.setSeen(getClass());
		GameScene.pickUp(this, pos);
		Sample.INSTANCE.play(Assets.Sounds.ITEM);
		GLog.p(Messages.get(this, old == 0 ? "worn" : "replaced", name(), bag.capacity()));
		hero.spendAndNext(pickupDelay());
		QuickSlotButton.refresh();
		return true;
	}

	@Override
	public String name() {
		return Messages.get(this, "name_" + tier);
	}

	@Override
	public String desc() {
		Hero h = Dungeon.hero;
		String d = Messages.get(this, tier >= 4 ? "desc_world" : "desc", MULT[tier], 20 * MULT[tier]);
		if (h != null) {
			int w = worn(h);
			d += "\n\n" + (w >= tier ? Messages.get(this, "have_better") : Messages.get(this, "current", 20 * MULT[w]));
		}
		return d;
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
		return (20 + 20 * tier) * quantity;
	}

	private static final String TIER = "tier";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(TIER, tier);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		tier(bundle.getInt(TIER));
	}
}
