/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.LowerMob;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.UpperMob;

/**
 * Xianxia 0.14: realm suppression (경지 위압, owner's design book). Every monster has a realm: the lower realm's
 * own monsters carry theirs, the others take it from the floor (1-5 qi refining .. 21-26 soul formation, the upper
 * realm 27-31 / 32-38 / 39-46), bosses one higher. The further the hero's realm is above it, the less it hurts and
 * the harder and more profitably (qi) the hero hits it; below it, the other way round.
 */
public class RealmSuppression {

	public static int realmOfDepth(int d) {
		if (d <= 26) return Math.max(0, Math.min(4, (d - 1) / 5));
		if (d <= 31) return 5;
		if (d <= 38) return 6;
		return 7;
	}

	public static int mobRealm(Char m) {
		int r;
		if (m instanceof LowerMob) r = ((LowerMob) m).realm();
		else if (m instanceof UpperMob) r = realmOfDepth(26 + ((UpperMob) m).tier());
		else r = realmOfDepth(Dungeon.depth);
		if (Char.hasProp(m, Char.Property.BOSS) || Char.hasProp(m, Char.Property.MINIBOSS)) r++;
		return Math.min(8, r);
	}

	public static int heroRealm(Hero h) {
		return Realm.of(h.lvl).ordinal();
	}

	/** hero's realm minus the monster's: positive = the hero is above it */
	public static int diff(Hero h, Char m) {
		if (h == null || m == null) return 0;
		return heroRealm(h) - GimmickRooms.karmaDebt(h) - mobRealm(m); //0.18: a realm pledged at the karma altar
	}

	/** damage a monster deals to the hero */
	public static float takenMult(int diff) {
		if (diff > 0) return Math.max(0.5f, 1f - 0.12f * diff);
		if (diff < 0) return Math.min(1.5f, 1f - 0.1f * diff);
		return 1f;
	}

	/** damage the hero deals to a monster */
	public static float dealtMult(int diff) {
		if (diff > 0) return Math.min(1.4f, 1f + 0.1f * diff);
		if (diff < 0) return Math.max(0.6f, 1f + 0.08f * diff);
		return 1f;
	}

	/** qi taken in from hits and kills */
	public static float qiMult(int diff) {
		return diff > 0 ? Math.min(2f, 1f + 0.25f * diff) : 1f;
	}

	/** the lower realm monsters' material drops: up to x1.5 */
	public static float dropMult(int diff) {
		return diff > 0 ? Math.min(1.5f, 1f + 0.17f * diff) : 1f;
	}

	/** the hero's own doing: weapons, thrown items, treasures, talismans, spells, techniques, formations */
	public static boolean fromHero(Object src) {
		return src == Dungeon.hero || src instanceof Item || src instanceof Spell || src instanceof Technique
				|| src instanceof Formation.Field;
	}

	/** Hero.damage (via XianxiaHooks.heroDamageTaken) */
	public static int heroTaken(Hero h, int dmg, Object src) {
		if (!(src instanceof Char) || src == h || ((Char) src).alignment != Char.Alignment.ENEMY) return dmg;
		return Math.round(dmg * takenMult(diff(h, (Char) src)));
	}

	/** Mob.damage */
	public static int mobTaken(Char m, int dmg, Object src) {
		Hero h = Dungeon.hero;
		if (h == null || !h.heroClass.isXianxia() || !fromHero(src) || dmg <= 0) return dmg;
		return Math.max(1, Math.round(dmg * dealtMult(diff(h, m))));
	}
}
