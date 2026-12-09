/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.DaoBook;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Qi;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Realm;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/**
 * Xianxia 0.21: 정제 요단, a refined yao core from the yao guild's shelves (the chief swallows them in its beast form; the
 * ones left on the floor are a won raid's spoils). Absorbing one restores half the qi bar and feeds the main method;
 * a yao cultivator also takes a quarter of a level from it.
 */
public class YaoCore extends Item {

	public static final String AC_ABSORB = "ABSORB";

	{
		stackable = true;
		defaultAction = AC_ABSORB;
	}

	@Override public int image() { return ItemSpriteSheet.MONSTER_LOOT + 10; }
	@Override public ItemSprite.Glowing glowing() { return new ItemSprite.Glowing(0xFF8030); }
	@Override public boolean isUpgradable() { return false; }
	@Override public boolean isIdentified() { return true; }
	@Override public int value() { return 40 * quantity; }

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> a = super.actions(hero);
		a.add(AC_ABSORB);
		return a;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_ABSORB)) return Messages.get(this, "ac_absorb");
		return super.actionName(action, hero);
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (!action.equals(AC_ABSORB)) return;
		detach(hero.belongings.backpack);
		Qi q = Qi.get(hero);
		if (q != null) q.gain(q.max() / 2f);
		DaoBook.get(hero).addExp(15f);
		if (hero.heroClass == HeroClass.YAO && !(Realm.isPeak(hero.lvl) && hero.exp >= hero.maxExp())) {
			hero.earnExp(Math.max(1, hero.maxExp() / 4), YaoCore.class);
		}
		if (hero.sprite != null) {
			hero.sprite.operate(hero.pos);
			hero.sprite.emitter().burst(Speck.factory(Speck.STAR), 6);
		}
		Sample.INSTANCE.play(Assets.Sounds.DRINK);
		GLog.p(Messages.get(this, "absorbed"));
		hero.spendAndNext(1f);
	}
}
