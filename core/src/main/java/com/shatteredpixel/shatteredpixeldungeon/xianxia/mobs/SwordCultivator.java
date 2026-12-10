/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.*;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Qi;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

//Xianxia: 검수 (orthodox sword cultivator): a fast, accurate fighter whose flying sword strikes from afar.
public class SwordCultivator extends UpperMob {
	{ spriteClass = NpcSprites.SwordCultivator.class; }
	private int swordCd = 0;
	@Override public Faction faction() { return Faction.ORTHODOX; }
	@Override public int tintColor() { return 0x9FD8FF; }
	@Override protected float dmgFactor() { return 1.1f; }
	@Override protected float accFactor() { return 1.15f; }
	@Override protected boolean act() { if (swordCd > 0) swordCd--; return super.act(); }
	@Override protected boolean canAttack(Char enemy) {
		return super.canAttack(enemy) || (swordCd <= 0 && Dungeon.level.distance(pos, enemy.pos) <= 5 && hasClearShot(enemy));
	}
	@Override protected boolean doAttack(Char enemy) {
		if (Dungeon.level.adjacent(pos, enemy.pos)) return super.doAttack(enemy);
		swordCd = 4;
		if (sprite != null) sprite.showStatus(CharSprite.WARNING, Messages.get(this, "flying_sword"));
		return castBolt(enemy, MagicMissile.MAGIC_MISSILE);
	}
	@Override protected void onBoltHit(Char target) {
		target.damage(Math.max(0, Math.round(damageRoll() * 0.8f) - target.drRoll()), this);
	}
	@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("sword_cd", swordCd); }
	@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); swordCd = b.getInt("sword_cd"); }
}
