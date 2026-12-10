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
	private int trialLeft;      //talismans still to burn
	private int trialTurns;     //turns left, -1 = no time limit
	private java.util.HashSet<String> burnt = new java.util.HashSet<>(); //talisman trial: kinds burnt
	private boolean gradeMet;   //talisman trial: one of the required grade burnt
	private int eyeCell = -1, eyeDepth, eyeBranch; //formation trial
	private boolean eyeShown;
	private String[] pills = new String[0];        //alchemy trial: the pills the furnace asks for

	//the level whose bottleneck was already announced
	public int toldPeak;

	//0.19: once-per-floor rank effects (depth x 100 + branch)
	public int guardSave = -1, bloodSave = -1;
	//0.22: the spirit satchel was handed out (start kit, or once for older saves)
	public boolean satchelGiven = false;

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

	/** exp full, rank below the cap, no other trial running */
	public boolean readyFor(Art a){
		return trialArt == -1
				&& exp[a.ordinal()] >= Art.MAX_EXP
				&& rank[a.ordinal()] < Math.min(rankCap(), Art.MAX_RANK);
	}

	/** ready and the trial's own condition holds (the spell art's known spells, a floor for the formation eye) */
	public boolean canStartTrial(Art a){
		if (!readyFor(a)) return false;
		switch (a.trialKind()){
			case COMPREHEND: return knownOfGrade(Art.spellGrade(rank(a))) >= Art.spellCount(rank(a));
			case EYE:        return eyeFloor();
			case INNER:      return InnerWorld.canEnter();
			default:         return true;
		}
	}

	/** how many spells of at least this grade the hero has learned */
	public int knownOfGrade(int grade){
		DaoBook b = target.buff(DaoBook.class);
		if (b == null) return 0;
		int n = 0;
		for (Spell s : Spell.values()) if (s.grade >= grade && b.knows(s)) n++;
		return n;
	}

	private static boolean eyeFloor(){
		return Dungeon.branch == 0 && Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
	}

	public Art trial(){ return trialArt == -1 ? null : Art.values()[trialArt]; }
	public int trialLeft(){ return trialLeft; }
	public int trialTurns(){ return trialTurns; }
	public String[] trialPills(){ return pills; }
	public boolean trialGradeMet(){ return gradeMet; }

	/** the formation trial: rough distance to the eye, -1 if not on its floor */
	public int eyeDistance(){
		if (eyeCell < 0 || Dungeon.depth != eyeDepth || Dungeon.branch != eyeBranch || Dungeon.level == null) return -1;
		return Dungeon.level.distance(target.pos, eyeCell);
	}

	public void startTrial(Art a){
		if (!canStartTrial(a)) return;
		Hero h = (Hero) target;
		int r = rank(a);
		trialArt = a.ordinal();
		trialTurns = -1;
		switch (a.trialKind()){
			case INNER:
				GLog.h(Messages.get(this, "trial_inner", a.title()));
				InnerWorld.enter(h, a);
				break;
			case COMPREHEND:
				GLog.h(Messages.get(this, "trial_spell", a.title(), Gongfa.gradeName(Art.spellGrade(r))));
				break;
			case CHAIN:
				burnt.clear();
				gradeMet = Art.chainGrade(r) == 0;
				trialLeft = Art.chainCount(r);
				trialTurns = Art.chainTurns(r);
				GLog.h(Messages.get(this, "trial_chain", a.title(), trialLeft, trialTurns));
				break;
			case EYE:
				if (!placeEye(h)){
					trialArt = -1;
					GLog.w(Messages.get(this, "trial_no_eye"));
					return;
				}
				trialTurns = Art.eyeTurns(r);
				GLog.h(Messages.get(this, "trial_eye", a.title(), trialTurns));
				break;
			case HARVEST:
				trialLeft = Art.harvestCount(r);
				trialTurns = Art.harvestTurns(r);
				GLog.h(Messages.get(this, "trial_harvest", a.title(), trialLeft, trialTurns));
				break;
			case PILL:
				pills = pickPills(r);
				trialTurns = Art.pillTurns(r);
				GLog.h(Messages.get(this, "trial_pill", a.title(), pillNames(), trialTurns));
				break;
		}
	}

	// ---- formation eye ----

	private boolean placeEye(Hero h){
		if (!eyeFloor()) return false;
		com.shatteredpixel.shatteredpixeldungeon.levels.Level l = Dungeon.level;
		com.watabou.utils.PathFinder.buildDistanceMap(h.pos, com.watabou.utils.BArray.or(l.passable, l.avoid, null));
		java.util.ArrayList<Integer> far = new java.util.ArrayList<>(), mid = new java.util.ArrayList<>();
		for (int c = 0; c < l.length(); c++){
			int d = com.watabou.utils.PathFinder.distance[c];
			if (d == Integer.MAX_VALUE || !l.passable[c] || l.getTransition(c) != null) continue;
			if (d >= 20 && d <= 70) far.add(c);
			else if (d >= 8) mid.add(c);
		}
		java.util.ArrayList<Integer> pool = far.isEmpty() ? mid : far;
		if (pool.isEmpty()) return false;
		eyeCell = Random.element(pool);
		eyeDepth = Dungeon.depth;
		eyeBranch = Dungeon.branch;
		eyeShown = false;
		return true;
	}

	private int revealRange(){
		return 2 + rank(Art.FORMATION) / 2;
	}

	// ---- alchemy ----

	private String[] pickPills(int r){
		java.util.ArrayList<Class<? extends com.shatteredpixel.shatteredpixeldungeon.items.Item>> all =
				com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.pillsByCost();
		int n = all.size();
		if (n == 0) return new String[0];
		int lo = Math.min(n - 1, r * n / 10), hi = Math.min(n, Math.max(lo + 3, (r + 3) * n / 10));
		java.util.ArrayList<Class<?>> window = new java.util.ArrayList<>(all.subList(lo, hi));
		java.util.Collections.shuffle(window, new java.util.Random(Random.Long()));
		int k = Math.min(3, window.size());
		String[] out = new String[k];
		for (int i = 0; i < k; i++) out[i] = window.get(i).getName();
		return out;
	}

	public String pillNames(){
		StringBuilder sb = new StringBuilder();
		for (String p : pills){
			try {
				com.shatteredpixel.shatteredpixeldungeon.items.Item it = (com.shatteredpixel.shatteredpixeldungeon.items.Item) Class.forName(p).newInstance();
				if (sb.length() > 0) sb.append(", ");
				sb.append(it.name());
			} catch (Exception e){
				//skip
			}
		}
		return sb.toString();
	}

	// ---- trial hooks ----

	/** Talisman.use */
	public void onTalismanBurnt(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Talisman t){
		Art a = trial();
		if (a == null || a.trialKind() != Art.TrialKind.CHAIN) return;
		if (t.grade() >= Art.chainGrade(rank(a))) gradeMet = true;
		if (burnt.add(t.getClass().getName())) trialLeft--;
		else GLog.w(Messages.get(this, "chain_same"));
		if (trialLeft <= 0 && gradeMet) passTrial(a);
		else if (trialLeft <= 0) GLog.w(Messages.get(this, "chain_grade", Messages.get(ArtsBook.class, "tgrade_" + Art.chainGrade(rank(a)))));
	}

	/** Spell.paid */
	public void onSpellCast(Spell s){
		Art a = trial();
		if (a == null || a.trialKind() != Art.TrialKind.COMPREHEND) return;
		if (s.grade >= Art.spellGrade(rank(a))) passTrial(a);
	}

	/** Elixir.PillRecipe.brew */
	public void onBrewed(com.shatteredpixel.shatteredpixeldungeon.items.Item res){
		Art a = trial();
		if (a == null || a.trialKind() != Art.TrialKind.PILL || res == null) return;
		for (String p : pills) if (p.equals(res.getClass().getName())){
			passTrial(a);
			return;
		}
	}

	/** 0.22 Herbalism: a herb of the hero's garden ripened */
	public void onHarvest(){
		Art a = trial();
		if (a == null || a.trialKind() != Art.TrialKind.HARVEST) return;
		if (--trialLeft <= 0) passTrial(a);
	}

	/** InnerWorld: the duel ended */
	public void onInnerResult(boolean won){
		Art a = trial();
		if (a == null || a.trialKind() != Art.TrialKind.INNER) return;
		if (won) passTrial(a);
		else failTrial();
	}

	//one use of an art. mult scales the experience (e.g. big damage, rare events)
	public void train(Art a, float mult){
		int i = a.ordinal();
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
		eyeCell = -1;
		rank[i]++;
		exp[i] = 0;
		GLog.p(Messages.get(this, "trial_pass", a.title(), Art.rankName(rank[i])));
		GLog.p(Messages.get(this, "perk_gained", ArtPerks.line(a, rank[i])));
		if (target.sprite != null){
			target.sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "rank_up"));
		}
	}

	private void failTrial(){
		Art a = Art.values()[trialArt];
		trialArt = -1;
		eyeCell = -1;
		exp[a.ordinal()] = Art.MAX_EXP/2f;
		GLog.n(Messages.get(this, "trial_fail", a.title()));
	}

	public void cancelTrial(){
		if (trialArt != -1) failTrial();
	}

	@Override
	public boolean act() {
		Art a = trial();
		if (a != null){
			if (a.trialKind() == Art.TrialKind.EYE){
				int d = eyeDistance();
				if (d < 0){
					failTrial(); //left the floor
				} else if (d == 0){
					passTrial(a);
				} else if (d <= revealRange()){
					if (!eyeShown){
						eyeShown = true;
						GLog.p(Messages.get(this, "eye_found"));
					}
					com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.targetedCell(eyeCell, 0.7f);
				}
			}
			if (trial() != null && trialTurns > 0){
				trialTurns--;
				if (trialTurns <= 0) failTrial();
			}
		}

		//formation: the eye for hidden traps and doors
		float form = power(Art.FORMATION);
		if (form > 0 && target instanceof Hero && Random.Float() < 0.03f*form*ArtPerks.searchMult((Hero) target)
				&& searchable((Hero) target)){
			((Hero) target).search(false);
		}

		spend(TICK);
		return true;
	}

	/** right after a floor change this buff can act before the hero has looked around: its field of view is still
	 *  sized for the old floor (a 17x17 side floor -> a big floor crashed Hero.search), so skip the search until it matches */
	private static boolean searchable(Hero h){
		return Dungeon.level != null && h.fieldOfView != null && h.fieldOfView.length == Dungeon.level.length()
				&& h.pos >= 0 && h.pos < Dungeon.level.length();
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
	private static final String TRIAL_V = "trial_v";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(RANK, rank);
		bundle.put(EXP, exp);
		bundle.put(TRIAL_ART, trialArt);
		bundle.put(TRIAL_LEFT, trialLeft);
		bundle.put(TRIAL_TURNS, trialTurns);
		bundle.put(TOLD_PEAK, toldPeak);
		bundle.put(TRIAL_V, 19);
		bundle.put("burnt", burnt.toArray(new String[0]));
		bundle.put("grade_met", gradeMet);
		bundle.put("eye_cell", eyeCell);
		bundle.put("eye_depth", eyeDepth);
		bundle.put("eye_branch", eyeBranch);
		bundle.put("eye_shown", eyeShown);
		bundle.put("pills", pills);
		bundle.put("guard_save", guardSave);
		bundle.put("blood_save", bloodSave);
		bundle.put("satchel_given", satchelGiven);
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
		//trials from before 0.19 (count uses) are dropped without a penalty
		if (!bundle.contains(TRIAL_V)) trialArt = -1;
		burnt.clear();
		if (bundle.contains("burnt")) java.util.Collections.addAll(burnt, bundle.getStringArray("burnt"));
		gradeMet = bundle.getBoolean("grade_met");
		eyeCell = bundle.contains("eye_cell") ? bundle.getInt("eye_cell") : -1;
		eyeDepth = bundle.getInt("eye_depth");
		eyeBranch = bundle.getInt("eye_branch");
		eyeShown = bundle.getBoolean("eye_shown");
		pills = bundle.contains("pills") ? bundle.getStringArray("pills") : new String[0];
		guardSave = bundle.contains("guard_save") ? bundle.getInt("guard_save") : -1;
		bloodSave = bundle.contains("blood_save") ? bundle.getInt("blood_save") : -1;
		satchelGiven = bundle.getBoolean("satchel_given");
	}

	@Override
	public boolean attachTo(Char target) {
		return target instanceof Hero && super.attachTo(target);
	}
}
