/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

//Xianxia: the twelve arts (기예). They rise by use (The Elder Scrolls / Pathos style), every class can learn all of
//them. Each art has experience 0..100 inside its rank; at 100 the hero may take a trial to reach the next rank.
//Ranks are named after the realms and can't pass the hero's realm (owner, Dec 7 2026). 0.19 (owner): each kind of
//art has its own trial (TrialKind) and every rank reached gives a special effect (ArtPerks).
public enum Art {

	//              exp/use
	SWORD           (4f),
	WEAPONRY        (4f),
	FIST            (4f),
	HIDDEN_WEAPON   (5f),
	GUARD           (3f),
	MOVEMENT        (5f),
	SPELL           (8f),
	TALISMAN        (25f),
	FORMATION       (20f),
	ALCHEMY         (20f),
	BEAST           (3f),
	BLOOD           (5f),
	//0.22 (owner): 영식, growing spirit herbs with the planting spells (xianxia/Herbalism)
	HERBALISM       (12f);

	public static final float MAX_EXP = 100f;
	public static final int MAX_RANK = Realm.values().length - 1;

	public final float expPerUse;

	Art(float expPerUse){
		this.expPerUse = expPerUse;
	}

	/** 0.19 (owner): how the trial for the next rank goes */
	public enum TrialKind {
		INNER,      //combat arts: a duel with the art's phantom in the inner world (심상 세계)
		COMPREHEND, //spells: learn spells of a higher grade, then cast one
		CHAIN,      //talismans: burn different talismans one after another in time
		EYE,        //formations: find the hidden formation eye on the floor
		PILL,       //alchemy: brew one of the pills the furnace asks for
		HARVEST     //0.22 herbalism: harvest spirit herbs from the hero's own garden in time
	}

	public TrialKind trialKind(){
		switch (this){
			case SPELL:     return TrialKind.COMPREHEND;
			case TALISMAN:  return TrialKind.CHAIN;
			case FORMATION: return TrialKind.EYE;
			case ALCHEMY:   return TrialKind.PILL;
			case HERBALISM: return TrialKind.HARVEST;
			default:        return TrialKind.INNER;
		}
	}

	// ---- the spell art: grade and number of known spells for the trial from a rank ----
	private static final int[] SPELL_GRADE = {0, 1, 1, 2, 2, 3, 3, 3};
	private static final int[] SPELL_COUNT = {1, 1, 2, 1, 2, 1, 2, 3};

	public static int spellGrade(int rank){ return SPELL_GRADE[Math.max(0, Math.min(SPELL_GRADE.length - 1, rank))]; }
	public static int spellCount(int rank){ return SPELL_COUNT[Math.max(0, Math.min(SPELL_COUNT.length - 1, rank))]; }

	// ---- the talisman art: different talismans to burn, the lowest grade one of them must reach ----
	public static int chainCount(int rank){ return 2 + (rank + 1) / 2; }
	public static int chainGrade(int rank){ return rank >= 6 ? 2 : rank >= 3 ? 1 : 0; }
	public static int chainTurns(int rank){ return 300 + 25 * rank; }

	// ---- the formation art ----
	public static int eyeTurns(int rank){ return 300 + 40 * rank; }

	// ---- the herbalism art: herbs to harvest from the garden ----
	public static int harvestCount(int rank){ return 3 + rank; }
	public static int harvestTurns(int rank){ return 400 + 50 * rank; }

	// ---- the alchemy art ----
	public static int pillTurns(int rank){ return 1500 + 100 * rank; }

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
