/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

//Xianxia: the yao cultivator's true form (본체 변신): melee damage and armour up for a while.
public class BeastForm extends FlavourBuff {

	public static final float DURATION = 20f;

	{
		type = buffType.POSITIVE;
		announced = true;
	}

	//set when cast: immortal qi makes it stronger
	public float power = 1f;

	public float damageMult(){
		return 1f + 0.4f * power;
	}

	public int armor(){
		return Math.round(3 * power);
	}

	@Override
	public int icon() {
		return BuffIndicator.FURY;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(0.4f, 0.9f, 0.3f);
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, (DURATION - visualcooldown()) / DURATION);
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", Math.round((damageMult()-1)*100), armor(), dispTurns());
	}

	@Override
	public void storeInBundle(com.watabou.utils.Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("power", power);
	}

	@Override
	public void restoreFromBundle(com.watabou.utils.Bundle bundle) {
		super.restoreFromBundle(bundle);
		power = bundle.contains("power") ? bundle.getFloat("power") : 1f;
	}
}
