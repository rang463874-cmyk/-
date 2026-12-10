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

//Xianxia: 강시 (refined corpse), raised by corpse refiners and the blood sea patriarch: tough, plain, gives nothing.
public class Jiangshi extends UpperMob {
	{
		spriteClass = NpcSprites.UpJiangshi.class;
		properties.add(Property.UNDEAD);
		lootChance = 0;
	}
	public int master = -1;
	public Jiangshi() { super(); EXP = 0; }
	@Override public Faction faction() { return Faction.DEMONIC; }
	@Override public int tintColor() { return 0xC8E6C8; }
	@Override protected float hpFactor() { return 0.6f; }
	@Override protected float dmgFactor() { return 0.9f; }
	@Override protected float defFactor() { return 0.6f; }
	@Override protected float armorFactor() { return 1.5f; }
	@Override protected void applyStats(boolean setHP) { super.applyStats(setHP); EXP = 0; }
	@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("master", master); }
	@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); master = b.getInt("master"); }
}
