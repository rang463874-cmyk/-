/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityLevel;

//Xianxia: the upper realm (상계), floors 27..46, reached only by the ascension (상계 비승) on floor 26.
//Placeholder: the city's look and rooms with the halls' monsters under CelestialMight; generation tables that are
//indexed by depth read XianxiaHooks.genDepth (21..24) here. Its own art, monsters and bosses come later.
public class UpperRealmLevel extends CityLevel {

	{
		color1 = 0xd9c58a;
		color2 = 0xfff6d6;
	}

	@Override
	public Mob createMob() {
		Mob mob = super.createMob();
		if (mob != null) CelestialMight.apply(mob);
		return mob;
	}

	@Override
	protected int standardRooms(boolean forceMax) {
		return super.standardRooms(forceMax) + 1;
	}
}
