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

//Xianxia: 진법사 (orthodox formation master): traps the hero in a binding formation and wards its allies.
public class FormationMaster extends UpperMob {
	{ spriteClass = NpcSprites.UpFormationMaster.class; }
	private int formCd = 3;
	@Override public Faction faction() { return Faction.ORTHODOX; }
	@Override public int tintColor() { return 0x7FA8FF; }
	@Override protected float hpFactor() { return 1.1f; }
	@Override protected float armorFactor() { return 1.3f; }
	@Override protected boolean act() {
		if (formCd > 0) formCd--;
		if (formCd <= 0 && state == HUNTING && enemy != null && enemy.isAlive() && paralysed <= 0
				&& fieldOfView != null && fieldOfView[enemy.pos] && Dungeon.level.distance(pos, enemy.pos) <= 6) {
			formCd = 8;
			Buff.prolong(enemy, Roots.class, 3f);
			if (enemy.sprite != null) enemy.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 6);
			int shield = 10 + 2 * tier;
			for (Mob m : Dungeon.level.mobs) {
				if (m.alignment == alignment && Dungeon.level.distance(pos, m.pos) <= 4) {
					Buff.affect(m, Barrier.class).setShield(shield);
				}
			}
			if (sprite != null) {
				sprite.turnTo(pos, enemy.pos);
				sprite.showStatus(CharSprite.WARNING, Messages.get(this, "formation"));
			}
			spend(TICK);
			return true;
		}
		return super.act();
	}
	@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("form_cd", formCd); }
	@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); formCd = b.getInt("form_cd"); }
}
