/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Samsara;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaChallenges;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaHooks;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * Xianxia: 전생의 메아리 (echo of a past life), the guardian of the samsara realm. The heart demon's skills, but
 * in the hero's own path (a wanderer meets a random one), and stats scaled for the gate's floor.
 */
public class PastLifeEcho extends HeartDemon {

	private int depth;

	public PastLifeEcho() {
		super();
		depth = Dungeon.depth;
		applyStats(true);
	}

	@Override
	protected void ensureForms() {
		if (forms != null) return;
		HeroClass own = Dungeon.hero != null ? Dungeon.hero.heroClass : HeroClass.ORTHODOX;
		if (own != HeroClass.ORTHODOX && own != HeroClass.DEMONIC && own != HeroClass.YAO) {
			HeroClass[] paths = {HeroClass.ORTHODOX, HeroClass.DEMONIC, HeroClass.YAO};
			own = paths[Random.Int(3)];
		}
		forms = new HeroClass[]{own, own};
	}

	private boolean upper() {
		return XianxiaHooks.isUpper(depth);
	}

	@Override
	protected void applyStats(boolean setHP) {
		if (depth <= 0) depth = Math.max(1, Dungeon.depth);
		if (upper()) {
			super.applyStats(setHP);
			if (setHP) {
				HT = Math.max(1, HT / 2);
				HP = HT;
			}
			return;
		}
		if (setHP) {
			HT = Math.round((40 + 18 * depth) * XianxiaChallenges.upperMight());
			HP = HT;
		}
		defenseSkill = 8 + depth;
		EXP = 10 + 2 * depth;
	}

	@Override
	public int baseMin() {
		return upper() ? super.baseMin() : 2 + depth / 2;
	}

	@Override
	public int baseMax() {
		return upper() ? super.baseMax() : 6 + Math.round(depth * 1.1f);
	}

	@Override
	public int attackSkill(Char target) {
		return upper() ? super.attackSkill(target) : 14 + 2 * depth;
	}

	@Override
	public int drRoll() {
		return upper() ? super.drRoll() : Random.NormalIntRange(0, 2 + depth / 3);
	}

	@Override
	public String description() {
		ensureForms();
		return Messages.get(this, "desc_echo", Messages.get(HeartDemon.class, "path_" + forms[0].name().toLowerCase()));
	}

	@Override
	public void die(Object cause) {
		super.die(cause);
		if (Dungeon.hero != null) Samsara.onCleared(Dungeon.hero);
	}

	@Override
	public void storeInBundle(Bundle b) {
		super.storeInBundle(b);
		b.put("echo_depth", depth);
	}

	@Override
	public void restoreFromBundle(Bundle b) {
		super.restoreFromBundle(b);
		depth = b.getInt("echo_depth");
		applyStats(false);
	}
}
