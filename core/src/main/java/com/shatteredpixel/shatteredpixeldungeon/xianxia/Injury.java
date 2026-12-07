/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;

//Xianxia: the wound of a failed tribulation (owner: falling in the tribulation = injury and lost cultivation,
//not death). Damage dealt x0.75 and no new breakthrough while it lasts.
public class Injury extends FlavourBuff {

	public static final float DURATION = 100f;
	public static final float DAMAGE_FACTOR = 0.75f;

	{
		type = buffType.NEGATIVE;
		announced = true;
		revivePersists = true;
	}

	@Override
	public int icon() {
		return BuffIndicator.WEAKNESS;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(0.8f, 0.2f, 0.2f);
	}

	@Override
	public float iconFadePercent() {
		return Math.max(0, (DURATION - visualcooldown()) / DURATION);
	}

	@Override
	public String desc() {
		return super.desc() + "\n\n" + com.shatteredpixel.shatteredpixeldungeon.messages.Messages.get(this, "turns", dispTurns());
	}
}
