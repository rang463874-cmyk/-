/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

//Xianxia: the twelve arts (기예). They rise by use (The Elder Scrolls / Pathos style), every class can learn all of
//them. Each art has experience 0..100 inside its rank; at 100 the hero may take a short trial (count successful
//uses before the time runs out) to reach the next rank. Ranks are named after the realms and can't pass the hero's
//realm (owner, Dec 7 2026).
public enum Art {

	//              exp/use  trial: base, +per rank, turns
	SWORD           (4f,     5, 2, 150),
	WEAPONRY        (4f,     5, 2, 150),
	FIST            (4f,     5, 2, 150),
	HIDDEN_WEAPON   (5f,     4, 1, 200),
	GUARD           (3f,     5, 2, 200),
	MOVEMENT        (5f,     3, 1, 200),
	SPELL           (8f,     3, 1, 300),
	TALISMAN        (25f,    1, 0, 1000),
	FORMATION       (20f,    1, 0, 1000),
	ALCHEMY         (20f,    1, 0, 1000),
	BEAST           (3f,     5, 2, 300),
	BLOOD           (5f,     3, 1, 200);

	public static final float MAX_EXP = 100f;
	public static final int MAX_RANK = Realm.values().length - 1;

	public final float expPerUse;
	private final int trialBase, trialPerRank, trialTurns;

	Art(float expPerUse, int trialBase, int trialPerRank, int trialTurns){
		this.expPerUse = expPerUse;
		this.trialBase = trialBase;
		this.trialPerRank = trialPerRank;
		this.trialTurns = trialTurns;
	}

	//successful uses the trial for the next rank asks for
	public int trialCount(int rank){
		if (trialPerRank == 0) return trialBase + rank/3;
		return trialBase + trialPerRank*rank;
	}

	public int trialTurns(int rank){
		return trialTurns + trialTurns*rank/4;
	}

	//class arts (주수 기예): experience x1.5
	public boolean favoredBy(HeroClass cls){
		if (cls == null) return false;
		switch (cls){
			case ORTHODOX:
				return this == SWORD || this == TALISMAN || this == FORMATION || this == ALCHEMY;
			case DEMONIC:
				return this == BLOOD || this == HIDDEN_WEAPON || this == SPELL || this == TALISMAN;
			case YAO:
				return this == FIST || this == MOVEMENT || this == BEAST || this == GUARD;
			//the wanderer has no class arts; every art grows 20% faster instead (growthMult)
			default:
				return false;
		}
	}

	//experience multiplier for this class: class arts x1.5, the wanderer x1.2 on everything
	public float growthMult(HeroClass cls){
		if (favoredBy(cls)) return 1.5f;
		if (cls == HeroClass.WANDERER) return 1.2f;
		return 1f;
	}

	public String title(){
		return Messages.get(Art.class, name());
	}

	public String desc(){
		return Messages.get(Art.class, name() + "_desc");
	}

	public String howTo(){
		return Messages.get(Art.class, name() + "_how");
	}

	public static String rankName(int rank){
		return Realm.values()[Math.max(0, Math.min(MAX_RANK, rank))].title();
	}
}
