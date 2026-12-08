/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaHooks;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * Xianxia: the upper realm's own monsters (floors 27..46). Three factions, as the owner asked: orthodox
 * cultivators (수선자), demonic cultivators (마도 수선자) and yao beasts (요수). Stats grow with the tier
 * (1 on floor 27 .. 20 on floor 46); each kind scales them with its own factors. Ranged attacks are drawn
 * as magic bolts without a sprite zap (the borrowed vanilla sprites cast their char in their zap code).
 */
public abstract class UpperMob extends Mob implements UpperSprites.Tinted {

	public enum Faction { ORTHODOX, DEMONIC, YAO }

	protected int tier = 1;

	{
		maxLvl = Hero.MAX_LEVEL;
		loot = Generator.Category.GOLD;
		lootChance = 0.3f;
	}

	public UpperMob() {
		super();
		tier = tierFor(Dungeon.depth);
		applyStats(true);
	}

	public int tier() { return tier; }

	public static int tierFor(int depth) {
		return Math.max(1, Math.min(20, depth - XianxiaHooks.UPPER_FIRST + 1));
	}

	public abstract Faction faction();

	// ---- per kind factors ----
	protected float hpFactor() { return 1f; }
	protected float dmgFactor() { return 1f; }
	protected float accFactor() { return 1f; }
	protected float defFactor() { return 1f; }
	protected float armorFactor() { return 1f; }

	protected void applyStats(boolean setHP) {
		if (setHP) {
			HT = Math.round((90 + 10 * tier) * hpFactor() * com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaChallenges.upperMight());
			HP = HT;
		}
		defenseSkill = Math.round((30 + tier) * defFactor());
		EXP = 25 + tier;
	}

	public int baseMin() { return Math.round((14 + tier) * dmgFactor() * com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaChallenges.upperMight()); }
	public int baseMax() { return Math.round((28 + 2 * tier) * dmgFactor() * com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaChallenges.upperMight()); }

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(baseMin(), baseMax());
	}

	@Override
	public int attackSkill(Char target) {
		return Math.round((45 + 2 * tier) * accFactor());
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Math.round(Random.NormalIntRange(4 + tier / 2, 12 + tier) * armorFactor());
	}

	// ---- ranged bolts ----

	protected boolean hasClearShot(Char target) {
		return target != null && new Ballistica(pos, target.pos, Ballistica.MAGIC_BOLT).collisionPos == target.pos;
	}

	/** fires a bolt at the target; returns false while the bolt is flying (next() is called when it lands) */
	protected boolean castBolt(final Char target, int boltType) {
		spend(attackDelay());
		if (sprite != null && (sprite.visible || target.sprite != null && target.sprite.visible)) {
			sprite.turnTo(pos, target.pos);
			MagicMissile.boltFromChar(sprite.parent, boltType, sprite, target.pos, () -> {
				boltLands(target);
				next();
			});
			return false;
		}
		boltLands(target);
		return true;
	}

	private void boltLands(Char target) {
		if (!target.isAlive()) return;
		if (hit(this, target, true)) {
			onBoltHit(target);
			if (target == Dungeon.hero && !target.isAlive()) {
				Dungeon.fail(this);
				GLog.n(Messages.get(UpperMob.class, "bolt_kill", name()));
			}
		} else if (target.sprite != null) {
			target.sprite.showStatus(CharSprite.NEUTRAL, target.defenseVerb());
		}
	}

	/** what a bolt that hits does; damage included */
	protected void onBoltHit(Char target) {
		target.damage(Math.max(0, damageRoll() - target.drRoll()), this);
	}

	/** a summon: no exp, no loot */
	public void noRewards() {
		EXP = 0;
		lootChance = 0;
	}

	// ---- looks ----

	@Override
	public float tintScale() { return 1f; }

	private static final String TIER = "tier";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(TIER, tier);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		tier = bundle.getInt(TIER);
		applyStats(false);
	}
}
