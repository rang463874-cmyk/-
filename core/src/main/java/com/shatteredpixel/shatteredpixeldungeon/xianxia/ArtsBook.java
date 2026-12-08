/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

//Xianxia: the hero's arts (기예): rank and experience of each Art, and the running art trial.
//An invisible buff on the hero, so it is saved with the hero.
public class ArtsBook extends Buff {

	{
		revivePersists = true;
		actPriority = HERO_PRIO - 1;
	}

	private int[] rank = new int[Art.values().length];
	private float[] exp = new float[Art.values().length];

	//the art trial in progress: -1 = none
	private int trialArt = -1;
	private int trialLeft;
	private int trialTurns;

	//the level whose bottleneck was already announced
	public int toldPeak;

	public static ArtsBook get(Hero hero){
		return Buff.affect(hero, ArtsBook.class);
	}

	public int rank(Art a){ return rank[a.ordinal()]; }
	public float exp(Art a){ return exp[a.ordinal()]; }

	//rank + exp/100: 0..9, drives the passive effects
	public float power(Art a){
		return rank[a.ordinal()] + exp[a.ordinal()] / Art.MAX_EXP;
	}

	//ranks can't pass the hero's realm (owner: ranks follow the realms)
	public int rankCap(){
		return Realm.of(((Hero)target).lvl).ordinal();
	}

	public boolean canStartTrial(Art a){
		return trialArt == -1
				&& exp[a.ordinal()] >= Art.MAX_EXP
				&& rank[a.ordinal()] < Math.min(rankCap(), Art.MAX_RANK);
	}

	public Art trial(){ return trialArt == -1 ? null : Art.values()[trialArt]; }
	public int trialLeft(){ return trialLeft; }
	public int trialTurns(){ return trialTurns; }

	public void startTrial(Art a){
		if (!canStartTrial(a)) return;
		trialArt = a.ordinal();
		trialLeft = a.trialCount(rank(a));
		trialTurns = a.trialTurns(rank(a));
		GLog.h(Messages.get(this, "trial_start", a.title(), trialLeft, trialTurns));
	}

	//one use of an art. mult scales the experience (e.g. big damage, rare events)
	public void train(Art a, float mult){
		int i = a.ordinal();
		if (trialArt == i){
			trialLeft--;
			if (trialLeft <= 0) passTrial(a);
			return;
		}
		if (exp[i] >= Art.MAX_EXP) return;
		float gain = a.expPerUse * mult / (1f + 0.35f*rank[i]);
		gain *= a.growthMult(((Hero)target).heroClass) * DaoBook.artsMult(target)
				* com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Treasure.artsMult((Hero)target);
		exp[i] = Math.min(Art.MAX_EXP, exp[i] + gain);
		if (exp[i] >= Art.MAX_EXP){
			if (rank[i] < Math.min(rankCap(), Art.MAX_RANK)){
				GLog.p(Messages.get(this, "exp_full", a.title()));
			} else {
				GLog.i(Messages.get(this, "exp_full_capped", a.title()));
			}
		}
	}

	private void passTrial(Art a){
		int i = a.ordinal();
		trialArt = -1;
		rank[i]++;
		exp[i] = 0;
		GLog.p(Messages.get(this, "trial_pass", a.title(), Art.rankName(rank[i])));
		if (target.sprite != null){
			target.sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "rank_up"));
		}
	}

	private void failTrial(){
		Art a = Art.values()[trialArt];
		trialArt = -1;
		exp[a.ordinal()] = Art.MAX_EXP/2f;
		GLog.n(Messages.get(this, "trial_fail", a.title()));
	}

	public void cancelTrial(){
		if (trialArt != -1) failTrial();
	}

	@Override
	public boolean act() {
		if (trialArt != -1){
			trialTurns--;
			if (trialTurns <= 0) failTrial();
		}

		//formation: the eye for hidden traps and doors
		float form = power(Art.FORMATION);
		if (form > 0 && target instanceof Hero && Random.Float() < 0.03f*form){
			((Hero) target).search(false);
		}

		spend(TICK);
		return true;
	}

	//dev tools / debugging
	public void addExp(Art a, float amount){
		int i = a.ordinal();
		exp[i] = Math.min(Art.MAX_EXP, exp[i] + amount);
	}

	private static final String RANK = "rank";
	private static final String EXP = "exp";
	private static final String TRIAL_ART = "trial_art";
	private static final String TRIAL_LEFT = "trial_left";
	private static final String TRIAL_TURNS = "trial_turns";
	private static final String TOLD_PEAK = "told_peak";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(RANK, rank);
		bundle.put(EXP, exp);
		bundle.put(TRIAL_ART, trialArt);
		bundle.put(TRIAL_LEFT, trialLeft);
		bundle.put(TRIAL_TURNS, trialTurns);
		bundle.put(TOLD_PEAK, toldPeak);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		int[] r = bundle.getIntArray(RANK);
		float[] e = bundle.getFloatArray(EXP);
		//arts added later keep 0
		if (r != null) System.arraycopy(r, 0, rank, 0, Math.min(r.length, rank.length));
		if (e != null) System.arraycopy(e, 0, exp, 0, Math.min(e.length, exp.length));
		trialArt = bundle.getInt(TRIAL_ART);
		if (trialArt >= Art.values().length) trialArt = -1;
		trialLeft = bundle.getInt(TRIAL_LEFT);
		trialTurns = bundle.getInt(TRIAL_TURNS);
		toldPeak = bundle.getInt(TOLD_PEAK);
	}

	@Override
	public boolean attachTo(Char target) {
		return target instanceof Hero && super.attachTo(target);
	}
}
