/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

//Xianxia: cultivation realms (경지). The hero's level is split into realms; the last level of every realm but the
//last one is a bottleneck: experience stops there until the hero breaks through (Tribulation).
//Owner's ladder (Dec 7 2026): 10 levels per realm up to soul transformation, then the ascension to the upper realm,
//then 20 levels per realm, and true immortal -> daluo at level 150.
public enum Realm {

	QI_REFINING     (1,   10),
	FOUNDATION      (11,  20),
	CORE_FORMATION  (21,  30),
	NASCENT_SOUL    (31,  40),
	SOUL_FORMATION  (41,  50),
	//the ascension to the upper realm (상계 비승) is the breakthrough out of SOUL_FORMATION
	TRIBULATION     (51,  70),
	GREAT_VEHICLE   (71,  90),
	TRUE_IMMORTAL   (91,  150),
	DALUO           (151, Realm.MAX_LEVEL);

	public static final int MAX_LEVEL = 200;

	public final int first, last;

	Realm(int first, int last){
		this.first = first;
		this.last = last;
	}

	public static Realm of(int lvl){
		for (Realm r : values()){
			if (lvl <= r.last) return r;
		}
		return DALUO;
	}

	public Realm next(){
		return this == DALUO ? null : values()[ordinal()+1];
	}

	//true at the last level of a realm that has a next one
	public static boolean isPeak(int lvl){
		Realm r = of(lvl);
		return r != DALUO && lvl == r.last;
	}

	//the breakthrough out of soul formation is the ascension to the upper realm
	public static boolean isAscension(int lvl){
		return isPeak(lvl) && of(lvl) == SOUL_FORMATION;
	}

	public String title(){
		return Messages.get(Realm.class, name());
	}

	//"연기기 3층", "축기기 중기", "결단기 대원만"
	public static String fullName(int lvl){
		Realm r = of(lvl);
		int span = r.last - r.first + 1;
		int idx = lvl - r.first; //0-based within the realm
		String stage;
		if (r == QI_REFINING){
			stage = Messages.get(Realm.class, "layer", idx+1);
		} else if (lvl == r.last && r != DALUO){
			stage = Messages.get(Realm.class, "peak");
		} else if (idx < span/3){
			stage = Messages.get(Realm.class, "early");
		} else if (idx < 2*span/3){
			stage = Messages.get(Realm.class, "middle");
		} else {
			stage = Messages.get(Realm.class, "late");
		}
		return Messages.get(Realm.class, "full", r.title(), stage);
	}
}
