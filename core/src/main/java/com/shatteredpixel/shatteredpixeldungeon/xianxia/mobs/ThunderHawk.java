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

//Xianxia: 뇌응 (thunder hawk, a yao beast): flies fast and calls down lightning from range.
public class ThunderHawk extends UpperMob {
	{
		spriteClass = NpcSprites.UpThunderHawk.class;
		baseSpeed = 2f;
		flying = true;
	}
	private int boltCd = 1;
	@Override public Faction faction() { return Faction.YAO; }
	@Override public int tintColor() { return 0xFFE84D; }
	@Override public float tintScale() { return 1.3f; }
	@Override protected float hpFactor() { return 0.6f; }
	@Override protected float defFactor() { return 1.4f; }
	@Override protected boolean act() { if (boltCd > 0) boltCd--; return super.act(); }
	@Override protected boolean canAttack(Char enemy) {
		return super.canAttack(enemy) || (boltCd <= 0 && Dungeon.level.distance(pos, enemy.pos) <= 5 && hasClearShot(enemy));
	}
	@Override protected boolean doAttack(Char enemy) {
		if (Dungeon.level.adjacent(pos, enemy.pos)) return super.doAttack(enemy);
		boltCd = 5;
		return castBolt(enemy, MagicMissile.SHAMAN_BLUE);
	}
	@Override protected void onBoltHit(Char target) {
		super.onBoltHit(target);
		if (target.isAlive() && Random.Int(5) == 0) Buff.prolong(target, Paralysis.class, 1f);
	}
	@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("bolt_cd", boltCd); }
	@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); boltCd = b.getInt("bolt_cd"); }
}
