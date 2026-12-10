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

//Xianxia: 구미호 (nine-tailed fox, a yao beast in human guise): charms from afar, feeds on the charmed, slips away once when hurt.
public class NineTailFox extends UpperMob {
	{ spriteClass = NpcSprites.UpNineTailFox.class; }
	private int charmCd = 2;
	private boolean blinked = false;
	@Override public Faction faction() { return Faction.YAO; }
	@Override public int tintColor() { return 0xFFB070; }
	@Override public float tintStrength() { return 0.4f; }
	@Override protected float hpFactor() { return 0.9f; }
	@Override protected float defFactor() { return 1.3f; }
	@Override protected boolean act() { if (charmCd > 0) charmCd--; return super.act(); }
	@Override protected boolean canAttack(Char enemy) {
		return super.canAttack(enemy) || (charmCd <= 0 && Dungeon.level.distance(pos, enemy.pos) <= 6 && hasClearShot(enemy));
	}
	@Override protected boolean doAttack(Char enemy) {
		if (Dungeon.level.adjacent(pos, enemy.pos) && !(charmCd <= 0 && enemy.buff(Charm.class) == null)) return super.doAttack(enemy);
		charmCd = 10;
		return castBolt(enemy, MagicMissile.SHAMAN_PURPLE);
	}
	@Override protected void onBoltHit(Char target) {
		Charm c = Buff.affect(target, Charm.class, 3f);
		c.object = id();
		if (target.sprite != null) target.sprite.centerEmitter().start(Speck.factory(Speck.HEART), 0.2f, 5);
	}
	@Override public int attackProc(Char enemy, int damage) {
		damage = super.attackProc(enemy, damage);
		if (enemy.buff(Charm.class) != null) {
			int heal = Math.min(HT - HP, damage / 2);
			HP += heal;
			if (heal > 0 && sprite != null) sprite.emitter().burst(Speck.factory(Speck.HEALING), 2);
		}
		return damage;
	}
	@Override public void damage(int dmg, Object src) {
		super.damage(dmg, src);
		if (isAlive() && !blinked && HP * 2 < HT) {
			blinked = true;
			java.util.ArrayList<Integer> cells = new java.util.ArrayList<>();
			for (int c = 0; c < Dungeon.level.length(); c++) {
				int d = Dungeon.level.distance(pos, c);
				if (d >= 3 && d <= 5 && Dungeon.level.passable[c] && !Dungeon.level.avoid[c] && Actor.findChar(c) == null) cells.add(c);
			}
			if (!cells.isEmpty()) ScrollOfTeleportation.appear(this, Random.element(cells));
		}
	}
	@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("charm_cd", charmCd); b.put("blinked", blinked); }
	@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); charmCd = b.getInt("charm_cd"); blinked = b.getBoolean("blinked"); }
}
