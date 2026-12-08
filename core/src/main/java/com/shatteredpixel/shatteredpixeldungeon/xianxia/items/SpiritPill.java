/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Art;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Realm;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaHooks;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

//Xianxia: the qi gathering pill (취기단), the basic spirit medicine (영약): taking one gives half a level of
//cultivation (x1.5 for the yao, who digest spirit medicine best). Owner: levels should come from cultivation and
//medicine more than from killing. One lies on every regular floor (two in the upper realm), monsters drop a few.
public class SpiritPill extends Item {

	public static final String AC_TAKE = "TAKE";
	public static final float TIME_TO_TAKE = 1f;

	{
		image = ItemSpriteSheet.SPIRIT_PILL;
		stackable = true;
		defaultAction = AC_TAKE;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_TAKE);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_TAKE)) return Messages.get(this, "ac_take");
		return super.actionName(action, hero);
	}

	public static int expFor(Hero hero){
		float e = hero.maxExp() * 0.5f;
		if (hero.heroClass == HeroClass.YAO) e *= 1.5f;
		return Math.max(1, Math.round(e));
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_TAKE)) {
			if (Realm.isPeak(hero.lvl) && hero.exp >= hero.maxExp()){
				GLog.w(Messages.get(this, "bottleneck"));
				return;
			}
			detach(hero.belongings.backpack);
			int exp = expFor(hero);
			hero.spend(TIME_TO_TAKE);
			hero.busy();
			hero.sprite.operate(hero.pos);
			Sample.INSTANCE.play(Assets.Sounds.DRINK);
			hero.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(exp), FloatingText.EXPERIENCE);
			GLog.p(Messages.get(this, "taken"));
			XianxiaHooks.train(Art.ALCHEMY);
			hero.earnExp(exp, SpiritPill.class);
			com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.prolong(hero, Gathered.class, Gathered.DURATION); //0.10: cultivation x2
			com.shatteredpixel.shatteredpixeldungeon.xianxia.DaoBook.get(hero).addExp(30f); //a pill also feeds the main method
		}
	}

	@Override
	public String desc() {
		return super.desc();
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
		return 25 * quantity;
	}

	/** 0.10 (owner's 취기단): the gathered qi doubles meditation for a while */
	public static class Gathered extends com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff {
		public static final float DURATION = 100f;
		{
			type = buffType.POSITIVE;
			announced = true;
		}
		@Override public int icon() { return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.RECHARGING; }
		@Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(0.6f, 1f, 0.6f); }
		@Override public float iconFadePercent() { return Math.max(0, (DURATION - visualcooldown()) / DURATION); }
		/** XianxiaHooks.meditationFactor */
		public static float mult(Hero h) {
			return h.buff(Gathered.class) != null ? 2f : 1f;
		}
	}
}
