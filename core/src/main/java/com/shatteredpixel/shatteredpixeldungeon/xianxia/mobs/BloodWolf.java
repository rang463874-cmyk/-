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

//Xianxia: 혈랑 (blood wolf, a yao beast): swift, hunts in packs (UpperRealmLevel adds packmates), its bites bleed.
public class BloodWolf extends UpperMob {
	{
		spriteClass = NpcSprites.UpBloodWolf.class;
		baseSpeed = 2f;
	}
	@Override public Faction faction() { return Faction.YAO; }
	@Override public int tintColor() { return 0xA03030; }
	@Override protected float hpFactor() { return 0.7f; }
	@Override protected float dmgFactor() { return 0.8f; }
	@Override protected float accFactor() { return 1.1f; }
	@Override protected float defFactor() { return 1.2f; }
	@Override public int attackProc(Char enemy, int damage) {
		damage = super.attackProc(enemy, damage);
		if (Random.Int(4) == 0) Buff.affect(enemy, Bleeding.class).set(damage * 0.5f);
		return damage;
	}
}
