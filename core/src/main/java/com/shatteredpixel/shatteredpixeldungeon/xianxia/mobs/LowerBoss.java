/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.BossArenaLevel;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaChallenges;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaHooks;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.BossLoot;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.DaoLoot;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.SpiritPill;
import com.watabou.utils.Random;

/**
 * Xianxia 0.18: the lower realm's five bosses (floors 5..25, owner's boss book), on the telegraph framework of the
 * upper realm's bosses. `tier` holds the floor (1..26) and the stats follow it like the vanilla bosses they
 * replace. Fighting seals the arena (no stairs); death opens it and counts as the vanilla boss for badges and
 * scores. Each drops its own treasure, pill and alchemy material (BossLoot).
 */
public abstract class LowerBoss extends UpperBoss {

	public LowerBoss() {
		super();
		tier = Math.max(1, Math.min(26, Dungeon.depth));
		applyStats(true);
	}

	@Override
	protected void applyStats(boolean setHP) {
		if (setHP) {
			HT = Math.round((30 + 16 * tier + 0.4f * tier * tier) * hpFactor());
			HP = HT;
		}
		defenseSkill = Math.round((4 + 1.1f * tier) * defFactor());
		EXP = 2 * tier;
	}

	@Override
	public int baseMin() { return Math.max(1, Math.round((1 + 0.6f * tier) * dmgFactor())); }

	@Override
	public int baseMax() { return Math.max(3, Math.round((4 + 1.2f * tier) * dmgFactor())); }

	@Override
	public int attackSkill(Char target) {
		return Math.round((10 + 1.4f * tier) * accFactor());
	}

	@Override
	public int drRoll() {
		return Random.NormalIntRange(0, Math.round((1 + 0.4f * tier) * armorFactor()));
	}

	@Override
	public void notice() {
		super.notice();
		if (BossArenaLevel.active() && !Dungeon.level.locked && isAlive()) {
			Dungeon.level.seal();
			Dungeon.level.playLevelMusic();
		}
	}

	@Override
	protected void dropRewards() {
		if (XianxiaChallenges.pillsAllowed()) XianxiaHooks.dropAt(new SpiritPill().quantity(2), pos);
		XianxiaHooks.dropAt(DaoLoot.random(Dungeon.depth, 1), pos);
		BossLoot.dropFor(this);
		com.shatteredpixel.shatteredpixeldungeon.items.Item recipe = com.shatteredpixel.shatteredpixeldungeon.xianxia.items.RecipeScroll.random(-1); //0.21: a secret recipe
		if (recipe != null) XianxiaHooks.dropAt(recipe, pos);
	}

	@Override
	public void die(Object cause) {
		super.die(cause);
		if (Dungeon.level.locked) Dungeon.level.unseal();
		GameScene.bossSlain();
		Badges.validateBossSlain();
		int i = Math.max(0, Math.min(4, tier / 5 - 1));
		Statistics.bossScores[i] += 1000;
		if (Dungeon.level instanceof BossArenaLevel) {
			((BossArenaLevel) Dungeon.level).onBossDefeated();
			Dungeon.level.playLevelMusic();
		}
	}
}
