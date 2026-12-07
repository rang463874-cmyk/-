/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.SpiritRoot.Element;

/**
 * Xianxia: 공법 (cultivation methods, owner, Dec 7 2026). The hero cultivates one main method at a time (주수 공법,
 * chosen in WndDao). A method has an element (it can only be learned with a matching spirit root; neutral and class
 * methods need none), a grade (황/현/지/천, each grade opens with a realm) and nine layers (층) that rise while
 * meditating, capped by the realm. Its efficiency = grade x layer x root purity, and drives meditation speed, max qi,
 * the element's passive and the method's own trait. Names follow common genre patterns (heavenly stems, five
 * phases, Taoist terms), never a specific novel or game.
 */
public enum Gongfa {

	//                     element          grade class               trait
	//metal
	GENGJIN         (Element.METAL,   0, null,               Trait.DAMAGE),
	SHARP_SWORD     (Element.METAL,   1, null,               Trait.DAMAGE),
	TAIBAI          (Element.METAL,   2, null,               Trait.ARMOR),
	MYRIAD_SWORDS   (Element.METAL,   3, null,               Trait.DAMAGE),
	//wood
	YIMU            (Element.WOOD,    0, null,               Trait.REGEN),
	EVERGREEN       (Element.WOOD,    1, null,               Trait.HP),
	JIANMU          (Element.WOOD,    2, null,               Trait.MEDITATION),
	SPRING_TREE     (Element.WOOD,    3, null,               Trait.HP),
	//water
	GUISHUI         (Element.WATER,   0, null,               Trait.QI),
	XUANMING        (Element.WATER,   1, null,               Trait.QI),
	WEAK_WATER      (Element.WATER,   2, null,               Trait.REGEN),
	TIANYI          (Element.WATER,   3, null,               Trait.QI),
	//fire
	BINGHUO         (Element.FIRE,    0, null,               Trait.SPELL),
	LIHUO           (Element.FIRE,    1, null,               Trait.SPELL),
	VERMILION       (Element.FIRE,    2, null,               Trait.DAMAGE),
	SAMADHI         (Element.FIRE,    3, null,               Trait.SPELL),
	//earth
	WUTU            (Element.EARTH,   0, null,               Trait.ARMOR),
	MOUNTAIN        (Element.EARTH,   1, null,               Trait.ARMOR),
	XUANHUANG       (Element.EARTH,   2, null,               Trait.HP),
	XIRANG          (Element.EARTH,   3, null,               Trait.ARMOR),
	//variants
	PALM_THUNDER    (Element.THUNDER, 1, null,               Trait.DAMAGE),
	DIVINE_THUNDER  (Element.THUNDER, 3, null,               Trait.SPELL),
	DARK_ICE        (Element.ICE,     1, null,               Trait.EVASION),
	TAIYIN_ICE      (Element.ICE,     3, null,               Trait.QI),
	CLEAR_WIND      (Element.WIND,    1, null,               Trait.EVASION),
	XUN_WIND        (Element.WIND,    3, null,               Trait.EVASION),
	//neutral: any root
	BREATHING       (null,            0, null,               Trait.MEDITATION),
	PRIMORDIAL      (null,            1, null,               Trait.QI),
	FIVE_PHASES     (null,            2, null,               Trait.CYCLE),
	//class methods: no root needed (the wanderer can learn them all)
	PURE_HEART      (null,            0, HeroClass.ORTHODOX, Trait.MEDITATION),
	RIGHTEOUS       (null,            2, HeroClass.ORTHODOX, Trait.SPELL),
	BLOOD_SEA       (null,            1, HeroClass.DEMONIC,  Trait.KILL),
	NINE_NETHER     (null,            2, HeroClass.DEMONIC,  Trait.KILL),
	BEAST_BLOOD     (null,            1, HeroClass.YAO,      Trait.HP),
	ANCIENT_YAO     (null,            2, HeroClass.YAO,      Trait.DAMAGE);

	/** a method's own bent, on top of its element */
	public enum Trait { DAMAGE, ARMOR, HP, REGEN, QI, SPELL, MEDITATION, EVASION, KILL, CYCLE }

	public static final int MAX_LAYER = 9;

	public final Element element;
	public final int grade;
	public final HeroClass cls;
	public final Trait trait;

	Gongfa(Element element, int grade, HeroClass cls, Trait trait) {
		this.element = element;
		this.grade = grade;
		this.cls = cls;
		this.trait = trait;
	}

	public String title() {
		return Messages.get(Gongfa.class, name());
	}

	public String flavor() {
		return Messages.get(Gongfa.class, name() + "_desc");
	}

	public static String gradeName(int grade) {
		return Messages.get(Gongfa.class, "grade_" + grade);
	}

	/** the realm a grade opens with: yellow any, mystic foundation, earth core, heaven nascent soul */
	public static Realm gradeRealm(int grade) {
		switch (grade) {
			case 0: return Realm.QI_REFINING;
			case 1: return Realm.FOUNDATION;
			case 2: return Realm.CORE_FORMATION;
			default: return Realm.NASCENT_SOUL;
		}
	}

	/** highest layer the hero's realm allows: 3 in qi refining, +2 per realm, 9 from nascent soul */
	public static int layerCap(Hero h) {
		return Math.min(MAX_LAYER, 3 + 2 * Realm.of(h.lvl).ordinal());
	}

	/** method exp to go from this layer to the next */
	public int layerNeed(int layer) {
		return Math.round(40 * layer * (1f + 0.5f * grade));
	}

	// ---- who may learn it ----

	public boolean rootOk(Hero h) {
		if (element == null) return true;
		SpiritRoot r = SpiritRoot.get(h);
		return r != null && r.has(element);
	}

	public boolean classOk(Hero h) {
		return cls == null || cls == h.heroClass || h.heroClass == HeroClass.WANDERER;
	}

	public boolean realmOk(Hero h) {
		return h.lvl >= gradeRealm(grade).first;
	}

	public boolean learnable(Hero h) {
		return rootOk(h) && classOk(h) && realmOk(h);
	}

	/** why it can't be learned, or null */
	public String lockReason(Hero h) {
		if (!classOk(h)) return Messages.get(Gongfa.class, "lock_class", cls.title());
		if (!rootOk(h)) return Messages.get(Gongfa.class, "lock_root", element.title());
		if (!realmOk(h)) return Messages.get(Gongfa.class, "lock_realm", gradeRealm(grade).title());
		return null;
	}

	// ---- how well it works ----

	public static float gradeMult(int grade) {
		switch (grade) {
			case 0: return 1f;
			case 1: return 1.3f;
			case 2: return 1.7f;
			default: return 2.2f;
		}
	}

	public static float layerMult(int layer) {
		return layer >= MAX_LAYER ? 1.6f : 0.5f + 0.1f * layer;
	}

	/** root purity for the method's element (0.7 + 0.3 x purity: a heavenly root 1.3, three roots 1.0); the five
	 *  phases method grows with the number of roots instead; 0 without the root */
	public float rootMult(Hero h) {
		SpiritRoot r = SpiritRoot.get(h);
		if (trait == Trait.CYCLE) return r == null ? 1f : 0.6f + 0.3f * r.count();
		if (element == null) return 1f;
		float p = SpiritRoot.of(h, element);
		return p <= 0 ? 0f : 0.7f + 0.3f * p;
	}

	public float efficiency(Hero h, int layer) {
		return gradeMult(grade) * layerMult(layer) * rootMult(h);
	}
}
