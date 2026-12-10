/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

//Xianxia: the class resource (owner, Dec 7 2026): spirit power (영력, orthodox), demonic qi (마기, demonic),
//yao power (요력, yao); after the ascension to the upper realm all three become immortal qi (선기), with a larger
//pool, faster gain, stronger techniques and a passive edge (XianxiaHooks: +10% damage dealt, -10% taken).
//Also holds the fractional progress of meditation (cultivation exp while resting).
public class Qi extends Buff {

	public enum Kind {
		SPIRIT  (0x66CCFF),
		DEMONIC (0xCC2233),
		YAO     (0x66CC44),
		WANDERER(0xC8A878),
		IMMORTAL(0xFFE680);

		public final int color;
		Kind(int color){ this.color = color; }

		public String title(){
			return Messages.get(Qi.class, "kind_" + name());
		}
	}

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	private float qi;
	private float passive;     //fractional passive regen
	public float cultivation;  //fractional meditation exp
	public int meditated;      //meditation turns, for the status text

	public static Qi get(Hero hero){
		return Buff.affect(hero, Qi.class);
	}

	public static boolean immortal(Hero hero){
		return hero.lvl >= Realm.TRIBULATION.first;
	}

	public Kind kind(){
		Hero hero = (Hero) target;
		if (immortal(hero)) return Kind.IMMORTAL;
		if (hero.heroClass == HeroClass.DEMONIC) return Kind.DEMONIC;
		if (hero.heroClass == HeroClass.YAO) return Kind.YAO;
		if (hero.heroClass == HeroClass.WANDERER) return Kind.WANDERER;
		return Kind.SPIRIT;
	}

	public int max(){
		Hero hero = (Hero) target;
		int m = 20 + 8 * Realm.of(hero.lvl).ordinal();
		if (kind() == Kind.IMMORTAL) m = Math.round(m * 1.5f);
		m = Math.round(m * Rebirth.qiMult() * SpiritRoot.qiMult(hero) * Origin.qiMult(hero) * Destiny.qiMult(hero) * XianxiaChallenges.qiMult()
				* DaoBook.qiMult(hero) * com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.BoundlessSea.mult(hero));
		return m + com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.QiCap.bonus(hero);
	}

	public int current(){
		return (int) qi;
	}

	public void gain(float amount){
		qi = Math.min(max(), qi + amount);
		BuffIndicator.refreshHero();
	}

	public boolean pay(int amount){ //not "spend": that is Actor time
		//0.18: the reverse vein room: using qi fills it
		if (GimmickRooms.reversed(target)){
			gain(amount);
			return true;
		}
		GimmickRooms.onQiUsed(target);
		amount = com.shatteredpixel.shatteredpixeldungeon.xianxia.items.BossLoot.qiCost(target, amount); //0.18: turbid taint, the lotus mirror
		if (qi < amount) return false;
		qi -= amount;
		if (target instanceof com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero) com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.FactionMobs.BloodDebt.collect((com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero) target); //0.21: the blood debt
		BuffIndicator.refreshHero();
		return true;
	}

	//taken by force (soul-devouring enemies); returns how much was taken
	public float drain(float amount){
		float took = Math.min(qi, amount);
		qi -= took;
		BuffIndicator.refreshHero();
		return took;
	}

	public void refill(){
		qi = max();
	}

	//per turn: spirit power and immortal qi fill by themselves
	@Override
	public boolean act() {
		Kind k = kind();
		float rate = 0;
		if (k == Kind.SPIRIT) rate = 0.25f;
		else if (k == Kind.IMMORTAL) rate = 0.34f;
		else if (k == Kind.WANDERER) rate = 0.15f;
		rate = Destiny.qiRate(target, rate); //0.23: 순환 기맥
		rate += com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.LowerEvents.HeartVictory.qiBonus(target); //0.14: the heart demon overcome
		rate += com.shatteredpixel.shatteredpixeldungeon.xianxia.items.BossLoot.qiTick(target); //0.18: the lotus mirror
		if (com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.LowerMobs.VoidTouched.on(target)) rate = 0; //the ancient remnant's void
		if (GimmickRooms.reversed(target)){ //0.18: in the reverse vein qi drains away while it isn't used
			drain(1);
			spend(TICK);
			return true;
		}
		if (rate > 0 && qi < max()){
			passive += rate;
			if (passive >= 1){
				gain((int) passive);
				passive -= (int) passive;
			}
		}
		spend(TICK);
		return true;
	}

	//one turn of meditation (rest): extra resource
	public void onRest(){
		Kind k = kind();
		if (k == Kind.SPIRIT || k == Kind.IMMORTAL) gain(1);
		else if (k == Kind.YAO || k == Kind.WANDERER) gain(0.5f);
	}

	public void onHit(){
		Kind k = kind();
		if (k == Kind.YAO) gain(1);
		else if (k == Kind.DEMONIC) gain(0.5f);
		else if (k == Kind.IMMORTAL || k == Kind.WANDERER) gain(0.5f);
	}

	public void onStruck(int damage){
		if (kind() == Kind.DEMONIC && damage > 0){
			gain(damage * 20f / target.HT); //1 per 5% of max health
		}
	}

	public void onKill(){
		Kind k = kind();
		if (k == Kind.DEMONIC) gain(4);
		else if (k == Kind.YAO) gain(3);
		else if (k == Kind.IMMORTAL || k == Kind.WANDERER) gain(2);
		else gain(1);
	}

	public void onFood(){
		Kind k = kind();
		if (k == Kind.YAO) gain(15);
		else if (k == Kind.IMMORTAL || k == Kind.WANDERER) gain(5);
	}

	@Override
	public int icon() {
		return BuffIndicator.RECHARGING;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(kind().color);
	}

	@Override
	public float iconFadePercent() {
		return 1f - qi / Math.max(1f, max());
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString(current());
	}

	@Override
	public String name() {
		return kind().title();
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc_" + kind().name(), current(), max());
	}

	private static final String QI = "qi";
	private static final String PASSIVE = "passive";
	private static final String CULTIVATION = "cultivation";
	private static final String MEDITATED = "meditated";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(QI, qi);
		bundle.put(PASSIVE, passive);
		bundle.put(CULTIVATION, cultivation);
		bundle.put(MEDITATED, meditated);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		qi = bundle.getFloat(QI);
		passive = bundle.getFloat(PASSIVE);
		cultivation = bundle.getFloat(CULTIVATION);
		meditated = bundle.getInt(MEDITATED);
	}

	@Override
	public boolean attachTo(Char target) {
		return target instanceof Hero && super.attachTo(target);
	}
}
