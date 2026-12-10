/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.DaoBook;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Gongfa;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Spell;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.SpiritRoot;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaHooks;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Xianxia: where method manuals and spell slips come from (0.7). The grade follows the depth (yellow in the sewers,
 * up to mystic in the prison, earth from the caves, heaven from the halls and the upper realm), usually a step or
 * two lower; half the time the pick favours the hero's own roots, and unknown ones are preferred.
 */
public class DaoLoot {

	/** methods: the immortal grades are found only in the upper realm (27-31 immortal, 32-38 divine, 39+ saint) */
	public static int maxGrade(int depth) {
		if (XianxiaHooks.isUpper(depth)) return depth <= 31 ? 4 : depth <= 38 ? 5 : 6;
		if (depth <= 5) return 0;
		if (depth <= 10) return 1;
		if (depth <= 20) return 2;
		return 3;
	}

	public static int rollGrade(int depth, int bonus) {
		int g = Math.min(Gongfa.MAX_GRADE, maxGrade(depth) + bonus);
		float down = XianxiaHooks.isUpper(depth) ? 0.35f : 0.5f;
		while (g > 0 && Random.Float() < down) g--;
		return g;
	}

	/** a manual or a slip (spells are found more often) */
	public static Item random(int depth, int bonus) {
		//spells stop at heaven grade; upper floors favour methods a little more
		boolean upper = XianxiaHooks.isUpper(depth);
		if (Random.Int(100) < (upper ? 50 : 35)) return method(rollGrade(depth, bonus));
		int g = rollGrade(depth, bonus);
		//0.22: past heaven grade only the planting spells exist (영식 술법 4-5)
		if (g > 3 && hasSpellOf(g) && Random.Int(3) == 0) return spell(g);
		return spell(Math.min(3, g));
	}

	private static boolean hasSpellOf(int grade) {
		for (Spell s : Spell.values()) if (s.grade == grade) return true;
		return false;
	}

	public static MethodManual method(int grade) {
		Hero h = Dungeon.hero;
		boolean ownRoots = h != null && Random.Int(2) == 0;
		ArrayList<Gongfa> pool = new ArrayList<>();
		ArrayList<Gongfa> unknown = new ArrayList<>();
		for (Gongfa g : Gongfa.values()) {
			if (g.grade != grade) continue;
			if (ownRoots && !(g.rootOk(h) && g.classOk(h))) continue;
			pool.add(g);
			if (h == null || !DaoBook.get(h).knows(g)) unknown.add(g);
		}
		if (pool.isEmpty()) {
			for (Gongfa g : Gongfa.values()) if (g.grade == grade) pool.add(g);
		}
		ArrayList<Gongfa> from = !unknown.isEmpty() && Random.Int(4) != 0 ? unknown : pool;
		return new MethodManual(from.get(Random.Int(from.size())));
	}

	public static SpellSlip spell(int grade) {
		Hero h = Dungeon.hero;
		SpiritRoot r = h == null ? null : SpiritRoot.get(h);
		boolean ownRoots = r != null && Random.Int(2) == 0;
		ArrayList<Spell> pool = new ArrayList<>();
		ArrayList<Spell> unknown = new ArrayList<>();
		for (Spell s : Spell.values()) {
			if (s.grade != grade) continue;
			if (ownRoots && s.element != null && SpiritRoot.bond(h, s.element) == null) continue;
			pool.add(s);
			if (h == null || !DaoBook.get(h).knows(s)) unknown.add(s);
		}
		if (pool.isEmpty()) {
			for (Spell s : Spell.values()) if (s.grade == grade) pool.add(s);
		}
		ArrayList<Spell> from = !unknown.isEmpty() && Random.Int(4) != 0 ? unknown : pool;
		return new SpellSlip(from.get(Random.Int(from.size())));
	}
}
