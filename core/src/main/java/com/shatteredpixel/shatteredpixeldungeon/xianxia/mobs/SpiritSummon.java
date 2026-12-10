/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BeeSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GhostSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GolemSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * Xianxia: 영술 summons (0.9, owner: earth calls sturdy golems, wood calls swarms of flower spirits and insects).
 * Allies with a lifespan; their stats come from the hero's level and the spell's power x efficiency. They follow the
 * hero when nothing is in sight and don't come along to another floor.
 */
public abstract class SpiritSummon extends Mob implements UpperSprites.Tinted {

	{
		alignment = Alignment.ALLY;
		intelligentAlly = false;
		state = WANDERING;
		EXP = 0;
		maxLvl = -1;
		properties.add(Property.INORGANIC);
	}

	public int life = 30;
	public int dmgMin = 1, dmgMax = 3, acc = 10, def = 5;

	protected abstract float hpMult();
	protected abstract float dmgMult();
	protected abstract float lifeMult();

	/** power = spell power x efficiency */
	public SpiritSummon setup(Hero h, float power) {
		HT = HP = Math.max(5, Math.round((8 + h.lvl * 2.5f) * power * hpMult()));
		int base = Math.round(3 + 3 * com.shatteredpixel.shatteredpixeldungeon.xianxia.Realm.of(h.lvl).ordinal() + h.lvl * 0.5f);
		dmgMax = Math.max(2, Math.round(base * power * dmgMult()));
		dmgMin = Math.max(1, dmgMax / 2);
		acc = 10 + h.lvl;
		def = 4 + h.lvl / 2;
		life = Math.round(30 * lifeMult() * Math.min(2f, Math.max(0.6f, power)));
		return this;
	}

	@Override
	protected boolean act() {
		if (--life <= 0) {
			die(null);
			return true;
		}
		if (state == WANDERING && Dungeon.hero != null && Dungeon.hero.isAlive()) target = Dungeon.hero.pos;
		return super.act();
	}

	@Override public int damageRoll() { return Random.NormalIntRange(dmgMin, dmgMax); }
	@Override public int attackSkill(Char target) { return acc; }
	@Override public int defenseSkill(Char enemy) { return def; }
	@Override public float tintScale() { return 1f; }

	@Override
	public void storeInBundle(Bundle b) {
		super.storeInBundle(b);
		b.put("life", life); b.put("dmin", dmgMin); b.put("dmax", dmgMax); b.put("acc", acc); b.put("def", def);
	}

	@Override
	public void restoreFromBundle(Bundle b) {
		super.restoreFromBundle(b);
		life = b.getInt("life"); dmgMin = b.getInt("dmin"); dmgMax = b.getInt("dmax"); acc = b.getInt("acc"); def = b.getInt("def");
	}

	/** 석괴: a stone golem, slow and tough */
	public static class Golem extends SpiritSummon {
		{ spriteClass = NpcSprites.SummonGolem.class; baseSpeed = 0.8f; }
		@Override protected float hpMult() { return 1.8f; }
		@Override protected float dmgMult() { return 0.45f; }
		@Override protected float lifeMult() { return 1.3f; }
		@Override public int drRoll() { return super.drRoll() + Random.NormalIntRange(0, 2 + def / 3); }
		@Override public int tintColor() { return 0x9A7B4F; }
		@Override public float tintScale() { return 0.8f; }
	}

	/** 화정: a flower spirit, frail but keen */
	public static class FlowerSpirit extends SpiritSummon {
		{ spriteClass = NpcSprites.SummonFlower.class; flying = true; }
		@Override protected float hpMult() { return 0.5f; }
		@Override protected float dmgMult() { return 0.55f; }
		@Override protected float lifeMult() { return 0.9f; }
		@Override public int tintColor() { return 0xFF8FD0; }
	}

	/** 독충: a poison insect, poisons what it bites */
	public static class Insect extends SpiritSummon {
		{ spriteClass = NpcSprites.SummonInsect.class; flying = true; baseSpeed = 1.5f; }
		@Override protected float hpMult() { return 0.35f; }
		@Override protected float dmgMult() { return 0.3f; }
		@Override protected float lifeMult() { return 0.7f; }
		@Override public int attackProc(Char enemy, int damage) {
			if (enemy.isAlive() && Random.Int(2) == 0) Buff.affect(enemy, Poison.class).set(2 + dmgMax / 2f);
			return super.attackProc(enemy, damage);
		}
		@Override public int tintColor() { return 0x60D040; }
		@Override public float tintScale() { return 0.8f; }
	}

	/** 원혼 (0.11, the hundred ghosts talisman): a vengeful ghost, short-lived */
	public static class Wraith extends SpiritSummon {
		{ spriteClass = NpcSprites.SummonWraith.class; flying = true; }
		@Override protected float hpMult() { return 0.6f; }
		@Override protected float dmgMult() { return 0.4f; }
		@Override protected float lifeMult() { return 0.7f; }
		@Override public int attackProc(Char enemy, int damage) {
			if (enemy.isAlive()) Buff.detach(enemy, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier.class);
			return super.attackProc(enemy, damage);
		}
		@Override public int tintColor() { return 0x5A5A8C; }
	}

	public static class GolemSpriteT extends GolemSprite {
		@Override public void link(Char ch) { super.link(ch); UpperSprites.apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); UpperSprites.apply(this, ch, false); }
	}

	public static class GhostSpriteT extends GhostSprite {
		@Override public void link(Char ch) { super.link(ch); UpperSprites.apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); UpperSprites.apply(this, ch, false); }
	}

	public static class BeeSpriteT extends BeeSprite {
		@Override public void link(Char ch) { super.link(ch); UpperSprites.apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); UpperSprites.apply(this, ch, false); }
	}
}
