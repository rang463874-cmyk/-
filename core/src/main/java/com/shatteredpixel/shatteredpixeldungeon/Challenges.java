/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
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
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon;

import com.shatteredpixel.shatteredpixeldungeon.items.Dewdrop;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;

public class Challenges {

	//Some of these internal IDs are outdated and don't represent what these challenges do
	public static final int NO_FOOD				= 1;
	public static final int NO_ARMOR			= 2;
	public static final int NO_HEALING			= 4;
	public static final int NO_HERBALISM		= 8;
	public static final int SWARM_INTELLIGENCE	= 16;
	public static final int DARKNESS			= 32;
	public static final int NO_SCROLLS		    = 64;
	public static final int CHAMPION_ENEMIES	= 128;
	public static final int STRONGER_BOSSES 	= 256;

	//Xianxia: cultivation challenges, shown once unlocked by rebirth (xianxia/XianxiaChallenges)
	public static final int HEAVEN_WRATH        = 512;
	public static final int DRY_MERIDIANS       = 1024;
	public static final int NO_PILLS            = 2048;
	public static final int MORTAL_DUST         = 4096;
	public static final int UPPER_MIGHT         = 8192;

	public static final int MAX_VALUE           = 16383; //Xianxia: was 511
	public static final int MAX_CHALS           = 9; //Xianxia: the randomizer only rolls the vanilla nine

	public static final String[] NAME_IDS = {
			"champion_enemies",
			"stronger_bosses",
			"no_food",
			"no_armor",
			"no_healing",
			"no_herbalism",
			"swarm_intelligence",
			"darkness",
			"no_scrolls",
			"heaven_wrath", "dry_meridians", "no_pills", "mortal_dust", "upper_might" //Xianxia
	};

	public static final int[] MASKS = {
			CHAMPION_ENEMIES, STRONGER_BOSSES, NO_FOOD, NO_ARMOR, NO_HEALING, NO_HERBALISM, SWARM_INTELLIGENCE, DARKNESS, NO_SCROLLS,
			HEAVEN_WRATH, DRY_MERIDIANS, NO_PILLS, MORTAL_DUST, UPPER_MIGHT //Xianxia
	};

	//Xianxia: the cultivation challenges stay hidden until rebirth unlocks them
	public static boolean shown(int mask){
		return mask < HEAVEN_WRATH || com.shatteredpixel.shatteredpixeldungeon.xianxia.Rebirth.unlocked(
				com.shatteredpixel.shatteredpixeldungeon.xianxia.Rebirth.Content.CHALLENGES);
	}

	public static int activeChallenges(){
		return activeChallenges(Dungeon.challenges);
	}

	public static int activeChallenges(int mask){
		int chCount = 0;
		for (int ch : Challenges.MASKS){
			if ((mask & ch) != 0) chCount++;
		}
		return chCount;
	}

	public static boolean isItemBlocked( Item item ){

		if (Dungeon.isChallenged(NO_HERBALISM) && item instanceof Dewdrop){
			return true;
		}

		return false;

	}

}