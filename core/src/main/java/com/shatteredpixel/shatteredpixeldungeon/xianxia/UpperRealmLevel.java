/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.UpperMobs;
import com.watabou.utils.Reflection;
import java.util.ArrayList;

import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.levels.CityLevel;

//Xianxia: the upper realm (상계), floors 27..46, reached only by the ascension (상계 비승) on floor 26.
//The city's look and rooms (own art later) with the upper realm's own monsters and bosses (xianxia.mobs.UpperMobs);
//generation tables that are indexed by depth read XianxiaHooks.genDepth (21..24) here. CelestialMight is kept
//for mobs from 0.2 saves.
public class UpperRealmLevel extends CityLevel {

	{
		color1 = 0xd9c58a;
		color2 = 0xfff6d6;
	}

	private ArrayList<Class<? extends Mob>> upperToSpawn = new ArrayList<>();

	//the upper realm's own monsters (xianxia.mobs): orthodox cultivators, demonic cultivators, yao beasts
	@Override
	public Mob createMob() {
		if (upperToSpawn.isEmpty()) upperToSpawn = UpperMobs.rotation(Dungeon.depth);
		Mob m = Reflection.newInstance(upperToSpawn.remove(0));
		ChampionEnemy.rollForChampion(m);
		return m;
	}

	@Override
	protected void createMobs() {
		super.createMobs();
		UpperMobs.decorate(this, Dungeon.depth);
	}

	@Override
	protected int standardRooms(boolean forceMax) {
		return super.standardRooms(forceMax) + 1;
	}
}
