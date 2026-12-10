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

//Xianxia: 부록사 (orthodox talisman cultivator): keeps its distance and throws fire talismans.
public class TalismanCultivator extends UpperMob {
	{ spriteClass = NpcSprites.UpTalismanCultivator.class; }
	@Override public Faction faction() { return Faction.ORTHODOX; }
	@Override public int tintColor() { return 0xFFE08A; }
	@Override protected float hpFactor() { return 0.75f; }
	@Override protected float dmgFactor() { return 0.9f; }
	@Override protected boolean canAttack(Char enemy) { return super.canAttack(enemy) || hasClearShot(enemy); }
	@Override protected boolean doAttack(Char enemy) {
		if (Dungeon.level.adjacent(pos, enemy.pos) && Random.Int(2) == 0) {
			int old = pos;
			if (getFurther(enemy.pos)) { spend(1 / speed()); return moveSprite(old, pos); }
		}
		if (!hasClearShot(enemy)) return super.doAttack(enemy);
		return castBolt(enemy, MagicMissile.FIRE);
	}
	@Override protected void onBoltHit(Char target) {
		super.onBoltHit(target);
		if (target.isAlive() && Random.Int(3) == 0 && !Dungeon.level.water[target.pos]) Buff.affect(target, Burning.class).reignite(target, 4f);
	}
}
