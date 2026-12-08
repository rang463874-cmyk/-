/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.RealmSuppression;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * Xianxia 0.14: the lower realm's own monsters (owner's design book), mixed into the vanilla rotations of floors
 * 1..26 (LowerMobs.addTo). Stats follow the floor they were made on (`level`), like vanilla monsters of that depth,
 * scaled by each kind's factors; the realm is the floor's (1-5 qi refining .. 21-26 soul formation). Some drop
 * the book's materials (LowerMobs.Grower.drops), more and purer when the hero's realm is above theirs.
 */
public abstract class LowerMob extends com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob implements UpperSprites.Tinted {

	protected int level = 1;

	{
		loot = Generator.Category.GOLD;
		lootChance = 0.2f;
	}

	public LowerMob() {
		super();
		level = Math.max(1, Math.min(26, Dungeon.depth));
		applyStats(true);
	}

	public int realm() {
		return RealmSuppression.realmOfDepth(level);
	}

	protected float hpFactor() { return 1f; }
	protected float dmgFactor() { return 1f; }
	protected float accFactor() { return 1f; }
	protected float defFactor() { return 1f; }
	protected float armorFactor() { return 1f; }

	protected void applyStats(boolean setHP) {
		if (setHP) {
			HT = Math.max(4, Math.round((6 + 5 * level) * hpFactor()));
			HP = HT;
		}
		defenseSkill = Math.round((2 + 1.1f * level) * defFactor());
		EXP = Math.max(1, Math.round(1 + 0.55f * level));
		maxLvl = 2 * level + 6;
	}

	public int baseMin() { return Math.max(1, Math.round((1 + 0.7f * level) * dmgFactor())); }
	public int baseMax() { return Math.max(2, Math.round((4 + 1.3f * level) * dmgFactor())); }

	@Override
	public int damageRoll() {
		return Random.NormalIntRange(baseMin(), baseMax());
	}

	@Override
	public int attackSkill(Char target) {
		return Math.round((8 + 1.6f * level) * accFactor());
	}

	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, Math.round((1 + 0.45f * level) * armorFactor()));
	}

	@Override
	public void damage(int dmg, Object src) {
		super.damage(dmg, src);
	}

	// ---- helpers ----

	protected boolean hasClearShot(Char target) {
		return target != null && new Ballistica(pos, target.pos, Ballistica.MAGIC_BOLT).collisionPos == target.pos;
	}

	/** a bolt at the target; false while it flies (next() is called when it lands) */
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

	protected void onBoltHit(Char target) {
		target.damage(Math.max(0, damageRoll() - target.drRoll()), this);
	}

	protected static void mark(int cell) {
		GameScene.targetedCell(cell, 1f);
	}

	public void dropItem(Item it) {
		if (it == null || Dungeon.level == null || Dungeon.level.solid[pos]) return;
		com.shatteredpixel.shatteredpixeldungeon.items.Heap h = Dungeon.level.drop(it, pos);
		if (h.sprite != null) h.sprite.drop();
	}

	/** a summon: no exp, no loot */
	public void noRewards() {
		EXP = 0;
		lootChance = 0;
	}

	/** XianxiaHooks.onEnemyDeath: the book's drops */
	public void rewards(int realmDiff) { }

	@Override
	public float tintScale() { return 1f; }

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("level", level);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		level = Math.max(1, bundle.getInt("level"));
		applyStats(false);
	}
}
