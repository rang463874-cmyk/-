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

//Xianxia: 탈혼 수사 (demonic soul devourer): its soul bolts tear qi out of the hero and feed on it.
public class SoulDevourer extends UpperMob {
	{
		spriteClass = NpcSprites.UpSoulDevourer.class;
		properties.add(Property.DEMONIC);
	}
	@Override public Faction faction() { return Faction.DEMONIC; }
	@Override public int tintColor() { return 0x9A4DFF; }
	@Override protected float hpFactor() { return 0.8f; }
	@Override protected float dmgFactor() { return 0.8f; }
	@Override protected boolean canAttack(Char enemy) { return super.canAttack(enemy) || hasClearShot(enemy); }
	@Override protected boolean doAttack(Char enemy) {
		if (Dungeon.level.adjacent(pos, enemy.pos) && Random.Int(2) == 0) {
			int old = pos;
			if (getFurther(enemy.pos)) { spend(1 / speed()); return moveSprite(old, pos); }
		}
		if (!hasClearShot(enemy)) return super.doAttack(enemy);
		return castBolt(enemy, MagicMissile.SHADOW);
	}
	@Override protected void onBoltHit(Char target) {
		super.onBoltHit(target);
		if (target == Dungeon.hero && target.isAlive()) {
			float took = Qi.get(Dungeon.hero).drain(4 + tier / 4f);
			if (took > 0) {
				HP = Math.min(HT, HP + Math.round(took * 3));
				target.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(this, "drained", Math.round(took)));
			}
		}
		if (target == Dungeon.hero && target.isAlive()) com.shatteredpixel.shatteredpixeldungeon.xianxia.Lifespan.burn(Dungeon.hero, 3f); //0.24: eats years
		if (target.isAlive() && Random.Int(3) == 0) Buff.prolong(target, Weakness.class, 3f);
	}
}
