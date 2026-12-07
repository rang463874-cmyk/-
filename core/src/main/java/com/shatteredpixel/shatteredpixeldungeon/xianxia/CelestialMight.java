/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;

//Xianxia: the upper realm's pressure on its monsters. Until the upper realm has its own monsters (the owner will
//design them), the halls' monsters are reused and scaled by how far up the hero is (tier 1 on floor 27 ..
//20 on floor 46): more health once, more damage, accuracy and evasion. Built on ChampionEnemy, whose factors are
//already wired into combat; it has no aura.
public class CelestialMight extends ChampionEnemy {

	{
		color = 0xFFE680;
		rays = 0;
	}

	private int tier;
	private boolean boosted;

	public void setTier(int tier){
		this.tier = Math.max(1, tier);
		if (!boosted && target != null){
			boosted = true;
			target.HT = Math.round(target.HT * (2f + 0.25f * this.tier));
			target.HP = target.HT;
			if (target instanceof Mob){
				((Mob) target).maxLvl = Hero.MAX_LEVEL;
			}
		}
	}

	public static void apply(Mob mob){
		int tier = Dungeon.depth - XianxiaHooks.UPPER_FIRST + 1;
		CelestialMight m = new CelestialMight();
		m.attachTo(mob);
		m.setTier(tier);
	}

	@Override
	public void fx(boolean on) {
		//no aura
	}

	@Override
	public float meleeDamageFactor() {
		return 1.6f + 0.12f * tier;
	}

	@Override
	public float evasionAndAccuracyFactor() {
		return 1.8f + 0.08f * tier;
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", tier);
	}

	@Override
	public boolean attachTo(Char target) {
		return target instanceof Mob && super.attachTo(target);
	}

	private static final String TIER = "tier";
	private static final String BOOSTED = "boosted";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(TIER, tier);
		bundle.put(BOOSTED, boosted);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		tier = bundle.getInt(TIER);
		boosted = bundle.getBoolean(BOOSTED);
	}
}
