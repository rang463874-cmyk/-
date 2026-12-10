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

//Xianxia: 혈마 수사 (demonic blood cultivator): drinks the blood it spills, fiercer when wounded.
public class BloodCultivator extends UpperMob {
	{ spriteClass = NpcSprites.UpBloodCultivator.class; }
	@Override public Faction faction() { return Faction.DEMONIC; }
	@Override public int tintColor() { return 0xB0101A; }
	@Override protected float hpFactor() { return 1.1f; }
	@Override protected float dmgFactor() { return 1.1f; }
	@Override public int damageRoll() {
		int d = super.damageRoll();
		return HP * 2 < HT ? Math.round(d * 1.3f) : d;
	}
	@Override public int attackProc(Char enemy, int damage) {
		damage = super.attackProc(enemy, damage);
		int heal = Math.min(HT - HP, Math.round(damage * 0.3f));
		if (heal > 0) {
			HP += heal;
			if (sprite != null) sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText.HEALING);
		}
		if (Random.Int(3) == 0) Buff.affect(enemy, Bleeding.class).set(damage * 0.4f);
		return damage;
	}
}
