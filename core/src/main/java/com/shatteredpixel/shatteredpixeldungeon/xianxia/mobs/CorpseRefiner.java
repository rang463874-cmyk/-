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

//Xianxia: 연시 수사 (demonic corpse refiner): raises refined corpses (강시) and hangs back behind them.
public class CorpseRefiner extends UpperMob {
	{ spriteClass = NpcSprites.UpCorpseRefiner.class; }
	private int raiseCd = 2;
	@Override public Faction faction() { return Faction.DEMONIC; }
	@Override public int tintColor() { return 0x5FBF6A; }
	@Override protected float hpFactor() { return 0.85f; }
	@Override protected float dmgFactor() { return 0.7f; }
	private int corpses() {
		int n = 0;
		for (Mob m : Dungeon.level.mobs) if (m instanceof Jiangshi && m.isAlive() && ((Jiangshi) m).master == id()) n++;
		return n;
	}
	@Override protected boolean act() {
		if (raiseCd > 0) raiseCd--;
		if (raiseCd <= 0 && state == HUNTING && paralysed <= 0 && enemy != null && fieldOfView != null && fieldOfView[enemy.pos] && corpses() < 2) {
			java.util.ArrayList<Integer> cells = new java.util.ArrayList<>();
			for (int d : PathFinder.NEIGHBOURS8) if (Dungeon.level.passable[pos + d] && Actor.findChar(pos + d) == null) cells.add(pos + d);
			if (!cells.isEmpty()) {
				raiseCd = 12;
				Jiangshi j = new Jiangshi();
				j.master = id();
				j.pos = Random.element(cells);
				j.state = j.HUNTING;
				GameScene.add(j, 1f);
				j.aggro(enemy);
				if (sprite != null) sprite.showStatus(CharSprite.WARNING, Messages.get(this, "raise"));
				spend(TICK);
				return true;
			}
		}
		return super.act();
	}
	@Override protected boolean canAttack(Char enemy) { return super.canAttack(enemy) || hasClearShot(enemy); }
	@Override protected boolean doAttack(Char enemy) {
		if (Dungeon.level.adjacent(pos, enemy.pos) && Random.Int(2) == 0) {
			int old = pos;
			if (getFurther(enemy.pos)) { spend(1 / speed()); return moveSprite(old, pos); }
		}
		if (!hasClearShot(enemy)) return super.doAttack(enemy);
		return castBolt(enemy, MagicMissile.CORROSION);
	}
	@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("raise_cd", raiseCd); }
	@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); raiseCd = b.getInt("raise_cd"); }
}
