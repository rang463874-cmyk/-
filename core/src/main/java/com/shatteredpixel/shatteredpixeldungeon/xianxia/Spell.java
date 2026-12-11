/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.EarthParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.SpiritRoot.Element;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.SpiritRoot.Relation;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Xianxia: 법술 (spells, owner, Dec 7 2026), paid with qi and picked into a few slots in WndDao. Every spell has an
 * element and a grade (realm), a form (bolt, blast, line, nova, rain, self, blink) and an effect. Its efficiency is
 * the hero's spirit root for that element x how the main method's element gets along with it (same, kin, generating,
 * overcoming) x the spell art x the technique power (immortal qi, fire root, origin). Casting trains the spell art
 * and, for a spell of the main method's element, the method.
 */
public enum Spell {

	//                  element          grade form         cost cd  power effect         size
	GOLDEN_BOLT     (Element.METAL,   0, Form.BOLT,   3,   0,  1.0f, Effect.BLEED,    0),
	GENGJIN_QI      (Element.METAL,   0, Form.LINE,   5,   3,  1.1f, Effect.NONE,     6),
	FLYING_SWORD    (Element.METAL,   1, Form.BOLT,   6,   2,  1.8f, Effect.BLEED,    0),
	VAJRA_BODY      (Element.METAL,   1, Form.SELF,   8,   12, 1.0f, Effect.BARRIER,  0),
	SWORD_RAIN      (Element.METAL,   2, Form.RAIN,   12,  8,  1.4f, Effect.BLEED,    2),
	HEAVEN_SLASH    (Element.METAL,   3, Form.LINE,   20,  12, 3.5f, Effect.NONE,     9),

	VINE_BIND       (Element.WOOD,    0, Form.BOLT,   4,   4,  0.6f, Effect.ROOT,     0),
	REJUVENATE      (Element.WOOD,    0, Form.SELF,   6,   10, 1.0f, Effect.HEAL,     0),
	MIASMA          (Element.WOOD,    1, Form.BLAST,  7,   5,  0.8f, Effect.POISON,   1),
	GREEN_GUARD     (Element.WOOD,    1, Form.SELF,   8,   15, 1.0f, Effect.REGEN,    0),
	FOREST_BLOOM    (Element.WOOD,    2, Form.NOVA,   12,  10, 1.3f, Effect.ROOT,     2),
	ENDLESS_LIFE    (Element.WOOD,    3, Form.SELF,   18,  25, 2.0f, Effect.CLEANSE,  0),

	WATER_ARROW     (Element.WATER,   0, Form.BOLT,   3,   0,  1.0f, Effect.NONE,     0),
	WATER_CURTAIN   (Element.WATER,   0, Form.SELF,   5,   10, 0.7f, Effect.BARRIER,  0),
	TIDAL_STRIKE    (Element.WATER,   1, Form.LINE,   7,   4,  1.3f, Effect.KNOCK,    5),
	PURIFY          (Element.WATER,   1, Form.SELF,   6,   12, 0.6f, Effect.CLEANSE,  0),
	BOUNDLESS_SEA   (Element.WATER,   2, Form.NOVA,   14,  10, 1.4f, Effect.KNOCK,    3),
	SINKING_WATER   (Element.WATER,   3, Form.BLAST,  18,  10, 2.6f, Effect.SLOW,     2),

	FIREBALL        (Element.FIRE,    0, Form.BLAST,  5,   2,  1.0f, Effect.BURN,     1),
	FIRE_SNAKE      (Element.FIRE,    0, Form.LINE,   5,   3,  0.9f, Effect.BURN,     5),
	BLAZING_PALM    (Element.FIRE,    1, Form.NOVA,   7,   5,  1.4f, Effect.BURN,     1),
	FIRE_DRAGON     (Element.FIRE,    2, Form.LINE,   13,  8,  2.4f, Effect.BURN,     8),
	FIRE_RAIN       (Element.FIRE,    2, Form.RAIN,   14,  9,  1.5f, Effect.BURN,     2),
	SAMADHI_FIRE    (Element.FIRE,    3, Form.BOLT,   20,  10, 4.0f, Effect.BURN,     0),

	FALLING_ROCK    (Element.EARTH,   0, Form.BOLT,   4,   2,  1.1f, Effect.CRIPPLE,  0),
	EARTH_ARMOR     (Element.EARTH,   0, Form.SELF,   6,   12, 1.0f, Effect.BARRIER,  0),
	QUAKE           (Element.EARTH,   1, Form.NOVA,   9,   8,  1.0f, Effect.STUN,     2),
	QUICKSAND       (Element.EARTH,   1, Form.BLAST,  8,   7,  0.7f, Effect.ROOT,     1),
	MOUNTAIN_PRESS  (Element.EARTH,   2, Form.BOLT,   14,  10, 2.6f, Effect.STUN,     0),
	HEAVEN_FALL     (Element.EARTH,   3, Form.RAIN,   22,  14, 2.4f, Effect.STUN,     3),

	PALM_THUNDER    (Element.THUNDER, 1, Form.BOLT,   7,   3,  1.6f, Effect.CHAIN,    0),
	THUNDER_WRATH   (Element.THUNDER, 2, Form.RAIN,   15,  9,  1.8f, Effect.STUN,     2),
	DIVINE_THUNDER  (Element.THUNDER, 3, Form.BLAST,  22,  12, 3.6f, Effect.STUN,     1),

	ICE_NEEDLE      (Element.ICE,     1, Form.BOLT,   5,   1,  1.3f, Effect.CHILL,    0),
	ICE_SEAL        (Element.ICE,     2, Form.BLAST,  12,  9,  1.4f, Effect.FROST,    1),
	GLACIER         (Element.ICE,     3, Form.NOVA,   20,  14, 2.2f, Effect.FROST,    3),

	WIND_BLADE      (Element.WIND,    1, Form.LINE,   6,   2,  1.4f, Effect.NONE,     6),
	WIND_ESCAPE     (Element.WIND,    1, Form.BLINK,  6,   8,  0f,   Effect.NONE,     5),
	WHIRLWIND       (Element.WIND,    2, Form.NOVA,   12,  9,  1.3f, Effect.VERTIGO,  2),
	GALE            (Element.WIND,    3, Form.RAIN,   20,  12, 2.6f, Effect.KNOCK,    3),

	QI_BOLT         (null,            0, Form.BOLT,   2,   0,  0.8f, Effect.NONE,     0),
	SPIRIT_SENSE    (null,            0, Form.SELF,   4,   20, 1.0f, Effect.MIND,     0),
	CALM_MIND       (null,            0, Form.SELF,   4,   15, 0f,   Effect.CLEANSE,  0),
	GUARD_AURA      (null,            1, Form.SELF,   8,   12, 1.3f, Effect.BARRIER,  0),
	DIVINE_STRIDE   (null,            1, Form.SELF,   6,   15, 1.0f, Effect.HASTE,    0),
	HIDING          (null,            1, Form.SELF,   8,   20, 1.0f, Effect.INVIS,    0),
	SHIFT           (null,            2, Form.BLINK,  8,   10, 0f,   Effect.NONE,     6),

	//0.9, 영술 (spirit arts, owner): the element schools' signature arts
	FIRE_BODY       (Element.FIRE,    1, Form.BLINK,  8,   10, 1.0f, Effect.FIRE_STEP, 4),
	ICE_PILLAR      (Element.WATER,   1, Form.BLAST,  8,   6,  1.3f, Effect.FROST,    1),
	SPIRIT_SPRING   (Element.WATER,   2, Form.SELF,   6,   30, 1.0f, Effect.QI_SPRING, 0),
	STONE_GOLEM     (Element.EARTH,   1, Form.SUMMON, 10,  30, 1.0f, Effect.GOLEM,    1),
	METEOR          (Element.EARTH,   2, Form.RAIN,   14,  10, 2.2f, Effect.STUN,     1),
	GIANT_GOLEM     (Element.EARTH,   3, Form.SUMMON, 20,  40, 2.0f, Effect.GOLEM,    1),
	FLOWER_SPIRITS  (Element.WOOD,    1, Form.SUMMON, 10,  30, 0.7f, Effect.FLOWER,   3),
	INSECT_SWARM    (Element.WOOD,    2, Form.SUMMON, 12,  30, 0.8f, Effect.INSECT,   4),
	THUNDER_LIGHT   (Element.THUNDER, 2, Form.BOLT,   11,  5,  1.9f, Effect.CHAIN,    4),
	HEAVEN_THUNDER  (Element.THUNDER, 3, Form.RAIN,   20,  12, 2.2f, Effect.SHOCK,    2),
	CYCLONE         (Element.WIND,    1, Form.RAIN,   8,   7,  0.8f, Effect.PULL,     2),
	WIND_GOD        (Element.WIND,    2, Form.SELF,   12,  20, 0.6f, Effect.TORNADO,  0),

	//0.22 (owner): 영식 술법, planting spells by realm (power = seedlings, size = radius; Herbalism grows them).
	//They need no spell slot and grades 4-5 are found only in the upper realm.
	SOW_SPIRIT      (Element.WOOD,    0, Form.PLANT,  4,   30, 1f,   Effect.PLANT,    0),
	SPIRIT_RAIN     (Element.WATER,   1, Form.PLANT,  8,   40, 3f,   Effect.GROWTH,   1),
	FERTILE_EARTH   (Element.EARTH,   2, Form.PLANT,  12,  50, 4f,   Effect.PLANT,    2),
	MYRIAD_GROWTH   (Element.WOOD,    3, Form.PLANT,  16,  60, 5f,   Effect.BLOOM,    2),
	HUNDRED_HERBS   (Element.WOOD,    4, Form.PLANT,  22,  70, 7f,   Effect.GROWTH,   2),
	IMMORTAL_GARDEN (Element.WOOD,    5, Form.PLANT,  28,  80, 9f,   Effect.BLOOM,    3);

	public enum Form { BOLT, BLAST, LINE, NOVA, RAIN, SELF, BLINK, SUMMON, PLANT;
		public boolean targeted() { return this != NOVA && this != SELF && this != SUMMON; }
	}

	public enum Effect { NONE, BURN, BLEED, ROOT, POISON, CHILL, FROST, STUN, CRIPPLE, KNOCK, VERTIGO, SLOW, CHAIN,
		BARRIER, HEAL, REGEN, CLEANSE, HASTE, INVIS, MIND,
		//0.9 spirit arts
		FIRE_STEP, SHOCK, PULL, TORNADO, QI_SPRING, GOLEM, FLOWER, INSECT,
		//0.22 planting
		PLANT, GROWTH, BLOOM }

	/** 0.22: planting spells are always at hand, without a slot */
	public boolean freeSlot() {
		return form == Form.PLANT;
	}

	/** the qi it costs now (spell art perks, herbalism perks) */
	public int qiCost(Hero h) {
		int c = ArtPerks.spellCost(h, cost);
		return form == Form.PLANT ? Herbalism.spellCost(h, c) : c;
	}

	public static final int RAIN_RANGE = 8;

	public final Element element;
	public final int grade;
	public final Form form;
	public final int cost;
	public final int cooldown;
	public final float power;
	public final Effect effect;
	public final int size;

	Spell(Element element, int grade, Form form, int cost, int cooldown, float power, Effect effect, int size) {
		this.element = element;
		this.grade = grade;
		this.form = form;
		this.cost = cost;
		this.cooldown = cooldown;
		this.power = power;
		this.effect = effect;
		this.size = size;
	}

	public String title() {
		return Messages.get(Spell.class, name());
	}

	public String flavor() {
		return Messages.get(Spell.class, name() + "_desc");
	}

	public String elementName() {
		return element == null ? Messages.get(Spell.class, "el_none") : element.title();
	}

	// ---- who may use it ----

	public boolean realmOk(Hero h) {
		return h.lvl >= Gongfa.gradeRealm(grade).first;
	}

	/** variant spells need the variant root itself */
	public boolean rootOk(Hero h) {
		return element == null || !element.variant() || SpiritRoot.bond(h, element) == Relation.SAME;
	}

	public boolean learnable(Hero h) {
		return realmOk(h) && rootOk(h);
	}

	public String lockReason(Hero h) {
		if (!rootOk(h)) return Messages.get(Spell.class, "lock_root", element.title());
		if (!realmOk(h)) return Messages.get(Gongfa.class, "lock_realm", Gongfa.gradeRealm(grade).title());
		return null;
	}

	// ---- efficiency ----

	/** the hero's roots: own element 0.9 + 0.2 x purity, kin 1.0, none 0.6; neutral spells 1 */
	public float rootFactor(Hero h) {
		if (element == null) return 1f;
		Relation b = SpiritRoot.bond(h, element);
		if (b == Relation.SAME) return 0.9f + 0.2f * SpiritRoot.of(h, element);
		if (b == Relation.KIN) return 1f;
		return 0.6f;
	}

	/** the main method's element against the spell's */
	public float methodFactor(Hero h) {
		DaoBook book = DaoBook.get(h);
		Gongfa m = book.main();
		if (m == null || element == null) return 1f;
		Relation r = SpiritRoot.relation(m.element, element);
		if (r == Relation.GENERATING && m.trait == Gongfa.Trait.CYCLE) r = Relation.SAME;
		if (m.trait == Gongfa.Trait.CYCLE && m.element == null) return 1.1f; //the five phases method blends with all
		switch (r) {
			case SAME: return 1.1f + 0.03f * book.layer(m);
			case KIN: case GENERATING: return 1.1f;
			case OVERCOMING: return 0.75f;
			default: return 1f;
		}
	}

	public float efficiency(Hero h) {
		float art = 1f + 0.04f * ArtsBook.get(h).power(Art.SPELL);
		return rootFactor(h) * methodFactor(h) * art * Technique.power(h) * DaoBook.spellMult(h)
				* com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Treasure.spellMult(h) * ArtPerks.spellMult(h) * Destiny.spellMult(h, element); //0.23.1: innate fates (영근)
	}

	public static int baseDamage(Hero h) {
		return Math.round(3 + 3 * Realm.of(h.lvl).ordinal() + h.lvl * 0.5f);
	}

	/** the average damage, for the descriptions */
	public int damage(Hero h) {
		return Math.max(1, Math.round(baseDamage(h) * power * efficiency(h) * artDamage(h)));
	}

	/** 0.22 (owner): the spell art raises spell damage on top of the efficiency: +8% per rank and exp (power) */
	public static float artDamage(Hero h) {
		if (h == null || !h.heroClass.isXianxia()) return 1f;
		return 1f + 0.08f * ArtsBook.get(h).power(Art.SPELL);
	}

	private int rollDamage(Hero h, float mult) {
		return Math.max(1, Math.round(damage(h) * mult * Random.NormalFloat(0.7f, 1.3f)));
	}

	private float dur(Hero h, float base) {
		if (h == null) return base;
		return Math.max(1f, base * Math.min(2.5f, efficiency(h)));
	}

	private int barrier(Hero h) {
		return Math.round((h.HT * 0.12f + 3 * Realm.of(h.lvl).ordinal()) * power * efficiency(h));
	}

	private int heal(Hero h, float share) {
		return Math.round(h.HT * share * power * efficiency(h));
	}

	public String desc(Hero h) {
		StringBuilder sb = new StringBuilder(flavor());
		sb.append("\n\n").append(Messages.get(Spell.class, "info", elementName(), Gongfa.gradeName(grade),
				Messages.get(Spell.class, "form_" + form.name().toLowerCase(), size), cost, cooldown));
		sb.append("\n").append(Messages.get(Spell.class, "eff_line", Math.round(efficiency(h) * 100),
				Math.round(rootFactor(h) * 100), Math.round(methodFactor(h) * 100)));
		switch (effect) {
			case BARRIER: sb.append("\n").append(Messages.get(Spell.class, "e_barrier", barrier(h))); break;
			case HEAL: sb.append("\n").append(Messages.get(Spell.class, "e_heal", heal(h, 0.25f))); break;
			case REGEN: sb.append("\n").append(Messages.get(Spell.class, "e_regen", heal(h, 0.4f))); break;
			case CLEANSE: sb.append("\n").append(Messages.get(Spell.class, "e_cleanse", heal(h, 0.2f))); break;
			case HASTE: sb.append("\n").append(Messages.get(Spell.class, "e_haste", Math.round(dur(h, 5)))); break;
			case INVIS: sb.append("\n").append(Messages.get(Spell.class, "e_invis", Math.round(dur(h, 8)))); break;
			case MIND: sb.append("\n").append(Messages.get(Spell.class, "e_mind", Math.round(dur(h, 10)))); break;
			case FIRE_STEP:
				sb.append("\n").append(Messages.get(Spell.class, "e_blink", size));
				sb.append("\n").append(Messages.get(Spell.class, "e_fire_step", Math.round(fireBodyBonus(h) * 100), Math.round(dur(h, 6))));
				break;
			case PLANT: case GROWTH: case BLOOM:
				sb.append("\n").append(Messages.get(Spell.class, "e_plant", Math.round(power), size, Herbalism.growTurns(h, this)));
				if (effect != Effect.PLANT) sb.append("\n").append(Messages.get(Spell.class, "e_" + effect.name().toLowerCase()));
				sb.append("\n").append(Messages.get(Spell.class, "e_herb_grade", Herbalism.qualityName(Herbalism.quality(h, this))));
				break;
			case QI_SPRING: sb.append("\n").append(Messages.get(Spell.class, "e_qi_spring", Math.round(springQi(h) * 10) / 10f, Math.round(dur(h, 10)))); break;
			case TORNADO: sb.append("\n").append(Messages.get(Spell.class, "e_tornado", tornadoTurns(h), damage(h))); break;
			case GOLEM: case FLOWER: case INSECT: {
				com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.SpiritSummon m = newSummon().setup(h, power * efficiency(h));
				sb.append("\n").append(Messages.get(Spell.class, "e_summon", size, m.HT, m.dmgMin, m.dmgMax, m.life));
				if (effect == Effect.INSECT) sb.append("\n").append(Messages.get(Spell.class, "e_poison"));
				break;
			}
			default:
				if (form == Form.BLINK) {
					sb.append("\n").append(Messages.get(Spell.class, "e_blink", size));
				} else {
					sb.append("\n").append(Messages.get(Spell.class, "e_damage", damage(h)));
					if (effect != Effect.NONE) sb.append("\n").append(Messages.get(Spell.class, "e_" + effect.name().toLowerCase()));
				}
		}
		return sb.toString();
	}

	// ---- casting ----

	public boolean ready(Hero h) {
		return DaoBook.get(h).cooldown(this) <= 0 && Qi.get(h).current() >= qiCost(h);
	}

	/** from the manual window (render thread) */
	public void use(final Hero hero) {
		DaoBook book = DaoBook.get(hero);
		if (book.cooldown(this) > 0) {
			GLog.w(Messages.get(Spell.class, "cooling", title(), book.cooldown(this)));
			return;
		}
		if (Qi.get(hero).current() < qiCost(hero)) {
			GLog.w(Messages.get(Technique.class, "no_qi", Qi.get(hero).kind().title()));
			return;
		}
		if (form == Form.BLINK && com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.FactionMobs.BindSeal.on(hero)) { //0.21: binding talisman
			GLog.w(Messages.get(com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.FactionMobs.BindSeal.class, "blocked"));
			return;
		}
		if (!form.targeted()) {
			cast(hero, -1);
			return;
		}
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect(Integer cell) {
				if (cell == null) return;
				cast(hero, cell);
			}

			@Override
			public String prompt() {
				return Messages.get(Spell.class, "prompt", title());
			}
		});
		if (form != Form.PLANT) CastAim.start(this); //0.22: planting aims at the ground, not at a foe
	}

	private void paid(Hero hero) {
		Qi.get(hero).pay(qiCost(hero));
		DaoBook.get(hero).onCast(this);
		ArtPerks.onSpell(hero, this); //0.19
		ArtsBook.get(hero).onSpellCast(this); //0.19: the spell art's comprehension
		XianxiaHooks.train(Art.SPELL);
		Invisibility.dispel();
	}

	private int boltType() {
		if (element == null) return MagicMissile.MAGIC_MISSILE;
		switch (element) {
			case METAL: return MagicMissile.LIGHT_MISSILE;
			case WOOD: return MagicMissile.FOLIAGE;
			case WATER: return MagicMissile.SHAMAN_BLUE;
			case FIRE: return MagicMissile.FIRE;
			case EARTH: return MagicMissile.EARTH;
			case THUNDER: return MagicMissile.SHAMAN_PURPLE;
			case ICE: return MagicMissile.FROST;
			default: return MagicMissile.FORCE;
		}
	}

	private Emitter.Factory burst() {
		if (element == null) return Speck.factory(Speck.LIGHT);
		switch (element) {
			case METAL: return Speck.factory(Speck.YELLOW_LIGHT);
			case WOOD: return LeafParticle.GENERAL;
			case WATER: return Speck.factory(Speck.STEAM);
			case FIRE: return FlameParticle.FACTORY;
			case EARTH: return EarthParticle.FACTORY;
			case THUNDER: return SparkParticle.FACTORY;
			case ICE: return SnowParticle.FACTORY;
			default: return Speck.factory(Speck.JET);
		}
	}

	private void cast(final Hero hero, final int cell) {
		switch (form) {
			case PLANT:
				if (cell < 0 || !Dungeon.level.heroFOV[cell] || Dungeon.level.distance(hero.pos, cell) > RAIN_RANGE) {
					GLog.w(Messages.get(Technique.class, "bad_cell"));
					return;
				}
				if (!Herbalism.canPlant(hero, this, cell)) {
					GLog.w(Messages.get(Spell.class, "no_soil"));
					return;
				}
				paid(hero);
				Herbalism.cast(hero, this, cell);
				hero.sprite.zap(cell);
				Sample.INSTANCE.play(Assets.Sounds.PLANT);
				hero.spendAndNext(1f);
				return;

			case SELF:
				paid(hero);
				selfEffect(hero);
				hero.sprite.operate(hero.pos);
				hero.sprite.emitter().burst(burst(), 8);
				Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
				hero.spendAndNext(1f);
				return;

			case BLINK:
				if (cell < 0 || !Dungeon.level.heroFOV[cell] || !Dungeon.level.passable[cell]
						|| Actor.findChar(cell) != null || Dungeon.level.distance(hero.pos, cell) > size) {
					GLog.w(Messages.get(Technique.class, "bad_cell"));
					return;
				}
				paid(hero);
				CellEmitter.get(hero.pos).burst(burst(), 6);
				if (effect == Effect.FIRE_STEP) {
					//a trail of flame behind, and the fire body
					Ballistica trail = new Ballistica(hero.pos, cell, Ballistica.STOP_TARGET);
					for (int c : trail.subPath(0, trail.dist)) {
						if (c != cell && !Dungeon.level.solid[c]) {
							GameScene.add(com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob.seed(c, 4, com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire.class));
						}
					}
					FireBody fb = Buff.affect(hero, FireBody.class, dur(hero, 6));
					fb.bonus = fireBodyBonus(hero);
				}
				ScrollOfTeleportation.appear(hero, cell);
				Dungeon.observe();
				GameScene.updateFog();
				hero.spendAndNext(1f);
				return;

			case SUMMON: {
				ArrayList<Integer> spots = new ArrayList<>();
				for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) {
					int c = hero.pos + n;
					if (Dungeon.level.passable[c] && Actor.findChar(c) == null) spots.add(c);
				}
				if (spots.isEmpty()) {
					GLog.w(Messages.get(Spell.class, "no_room"));
					return;
				}
				paid(hero);
				java.util.Collections.shuffle(spots);
				for (int i = 0; i < Math.min(size, spots.size()); i++) {
					com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.SpiritSummon m = newSummon().setup(hero, power * efficiency(hero));
					m.pos = spots.get(i);
					GameScene.add(m);
					CellEmitter.get(m.pos).burst(burst(), 6);
				}
				hero.sprite.operate(hero.pos);
				Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
				hero.spendAndNext(1f);
				return;
			}

			case NOVA: {
				paid(hero);
				ArrayList<Integer> cells = area(hero.pos, size);
				hitArea(hero, cells, hero.pos);
				hero.sprite.operate(hero.pos);
				PixelScene.shake(1, 0.3f);
				Sample.INSTANCE.play(Assets.Sounds.BLAST);
				hero.spendAndNext(1f);
				return;
			}

			case RAIN: {
				if (cell < 0 || !Dungeon.level.heroFOV[cell] || Dungeon.level.distance(hero.pos, cell) > RAIN_RANGE) {
					GLog.w(Messages.get(Technique.class, "bad_cell"));
					return;
				}
				paid(hero);
				hitArea(hero, area(cell, size), cell);
				hero.sprite.zap(cell);
				PixelScene.shake(1, 0.3f);
				Sample.INSTANCE.play(element == Element.THUNDER ? Assets.Sounds.LIGHTNING : Assets.Sounds.BLAST);
				hero.spendAndNext(1f);
				return;
			}

			case LINE: {
				final Ballistica path = new Ballistica(hero.pos, cell, Ballistica.STOP_SOLID);
				if (path.dist == 0) return;
				final int last = Math.min(path.dist, size);
				paid(hero);
				hero.busy();
				hero.sprite.zap(cell);
				HeroFx.bolt(element, hero, path.path.get(last), true, () -> { //0.21.4: the owner's effect pictures
					for (int i = 1; i <= last; i++) {
						int c = path.path.get(i);
						CellEmitter.get(c).burst(burst(), 3);
						HeroFx.impact(element, c, false);
						Char ch = Actor.findChar(c);
						if (ch != null && ch != hero && ch.alignment != Char.Alignment.ALLY) strike(hero, ch, 1f, hero.pos);
					}
					hero.spendAndNext(1f);
				});
				Sample.INSTANCE.play(Assets.Sounds.ZAP);
				return;
			}

			case BOLT: case BLAST: default: {
				final Ballistica bolt = new Ballistica(hero.pos, cell, Ballistica.PROJECTILE);
				if (bolt.collisionPos == hero.pos) return;
				paid(hero);
				hero.busy();
				hero.sprite.zap(bolt.collisionPos);
				HeroFx.bolt(element, hero, bolt.collisionPos, form == Form.BLAST, () -> { //0.21.4: the owner's effect pictures
					if (form == Form.BLAST) {
						hitArea(hero, area(bolt.collisionPos, size), bolt.collisionPos);
						Sample.INSTANCE.play(Assets.Sounds.BLAST);
					} else {
						Char ch = Actor.findChar(bolt.collisionPos);
						CellEmitter.get(bolt.collisionPos).burst(burst(), 4);
						HeroFx.impact(element, bolt.collisionPos, false);
						if (ch != null && ch != hero) {
							strike(hero, ch, 1f, hero.pos);
							if (effect == Effect.CHAIN) chain(hero, ch);
						}
						Sample.INSTANCE.play(Assets.Sounds.HIT_MAGIC);
					}
					hero.spendAndNext(1f);
				});
				Sample.INSTANCE.play(Assets.Sounds.ZAP);
			}
		}
	}

	private static ArrayList<Integer> area(int center, int r) {
		ArrayList<Integer> cells = new ArrayList<>();
		int w = Dungeon.level.width();
		int cx = center % w, cy = center / w;
		for (int y = cy - r; y <= cy + r; y++) {
			for (int x = cx - r; x <= cx + r; x++) {
				if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height()) continue;
				int c = x + y * w;
				if (Dungeon.level.solid[c] || Dungeon.level.distance(center, c) > r) continue;
				cells.add(c);
			}
		}
		return cells;
	}

	private void hitArea(Hero hero, ArrayList<Integer> cells, int origin) {
		for (int c : cells) {
			if (Dungeon.level.heroFOV[c]) CellEmitter.get(c).burst(burst(), 3);
			HeroFx.impact(element, c, c == origin);
			Char ch = Actor.findChar(c);
			if (ch != null && ch != hero && ch.alignment != Char.Alignment.ALLY) strike(hero, ch, 1f, origin);
		}
	}

	private void strike(Hero hero, Char ch, float mult, int origin) {
		ch.damage(rollDamage(hero, mult), this);
		if (!ch.isAlive()) return;
		switch (effect) {
			case BURN: Buff.affect(ch, Burning.class).reignite(ch); break;
			case BLEED: Buff.affect(ch, Bleeding.class).set(Math.max(1, damage(hero) / 3f)); break;
			case ROOT: Buff.prolong(ch, Roots.class, dur(hero, 3)); break;
			case POISON: Buff.affect(ch, Poison.class).set(dur(hero, 5)); break;
			case CHILL: Buff.prolong(ch, Chill.class, dur(hero, 4)); break;
			case FROST: Buff.prolong(ch, Frost.class, dur(hero, 2)); break;
			case STUN: Buff.prolong(ch, Paralysis.class, dur(hero, 1)); break;
			case CRIPPLE: Buff.prolong(ch, Cripple.class, dur(hero, 4)); break;
			case VERTIGO: Buff.prolong(ch, Vertigo.class, dur(hero, 3)); break;
			case SLOW: Buff.prolong(ch, Slow.class, dur(hero, 3)); break;
			case KNOCK: knock(ch, origin); break;
			case SHOCK:
				Buff.prolong(ch, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable.class, dur(hero, 3));
				Buff.prolong(ch, Paralysis.class, 1f);
				break;
			case PULL: pull(ch, origin); break;
			default: break;
		}
	}

	/** the whirlwind drags foes a step toward its eye and leaves them dizzy */
	private void pull(Char ch, int origin) {
		if (ch.pos == origin || ch.properties().contains(Char.Property.IMMOVABLE)) return;
		int w = Dungeon.level.width();
		int dx = Integer.signum(origin % w - ch.pos % w), dy = Integer.signum(origin / w - ch.pos / w);
		int to = ch.pos + dx + dy * w;
		if (Dungeon.level.passable[to] && Actor.findChar(to) == null) {
			ch.pos = to;
			if (ch.sprite != null) ch.sprite.place(to);
			Dungeon.level.occupyCell(ch);
		}
		Buff.prolong(ch, Vertigo.class, dur(null, 2));
	}

	private com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.SpiritSummon newSummon() {
		switch (effect) {
			case FLOWER: return new com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.SpiritSummon.FlowerSpirit();
			case INSECT: return new com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.SpiritSummon.Insect();
			default: return new com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.SpiritSummon.Golem();
		}
	}

	private float fireBodyBonus(Hero h) {
		return Math.min(0.6f, 0.2f * efficiency(h));
	}

	private float springQi(Hero h) {
		return 0.6f * efficiency(h);
	}

	private int tornadoTurns(Hero h) {
		return Math.min(4, Math.round(dur(h, 2)));
	}

	private void knock(Char ch, int origin) {
		if (ch.pos == origin) return;
		int w = Dungeon.level.width();
		int dx = Integer.signum(ch.pos % w - origin % w), dy = Integer.signum(ch.pos / w - origin / w);
		int target = ch.pos + dx + dy * w;
		if (target < 0 || target >= Dungeon.level.length()) return;
		Ballistica traj = new Ballistica(ch.pos, target, Ballistica.MAGIC_BOLT);
		WandOfBlastWave.throwChar(ch, traj, Math.max(1, size), false, true, this);
	}

	private void chain(Hero hero, Char first) {
		ArrayList<Char> hit = new ArrayList<>();
		for (Char ch : Actor.chars()) {
			if (ch == first || ch == hero || ch.alignment != Char.Alignment.ENEMY) continue;
			if (Dungeon.level.distance(ch.pos, first.pos) <= 2 && Dungeon.level.heroFOV[ch.pos]) hit.add(ch);
			if (hit.size() >= (size > 0 ? size : 2)) break;
		}
		ArrayList<Lightning.Arc> arcs = new ArrayList<>();
		if (first.sprite != null) {
			for (Char ch : hit) {
				if (ch.sprite != null) arcs.add(new Lightning.Arc(first.sprite.center(), ch.sprite.center()));
			}
			if (!arcs.isEmpty()) first.sprite.parent.addToFront(new Lightning(arcs, null));
		}
		Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
		if (first.isAlive()) Buff.prolong(first, Paralysis.class, 1f);
		for (Char ch : hit) {
			ch.damage(rollDamage(hero, 0.6f), this);
			if (ch.isAlive()) Buff.prolong(ch, Paralysis.class, 1f);
		}
	}

	private void selfEffect(Hero hero) {
		switch (effect) {
			case BARRIER:
				Buff.affect(hero, Barrier.class).setShield(barrier(hero));
				break;
			case HEAL: {
				int h = Math.min(hero.HT - hero.HP, heal(hero, 0.25f));
				if (h > 0) {
					hero.HP += h;
					hero.sprite.showStatus(com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.POSITIVE, "+%dHP", h);
				}
				hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 4);
				break;
			}
			case REGEN:
				Buff.affect(hero, Healing.class).setHeal(heal(hero, 0.4f), 0f, Math.max(1, heal(hero, 0.04f)));
				break;
			case CLEANSE: {
				for (Buff b : hero.buffs().toArray(new Buff[0])) {
					if (b.type == Buff.buffType.NEGATIVE && !(b instanceof Injury)) b.detach();
				}
				int h = Math.min(hero.HT - hero.HP, heal(hero, 0.2f));
				if (h > 0) {
					hero.HP += h;
					hero.sprite.showStatus(com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.POSITIVE, "+%dHP", h);
				}
				break;
			}
			case HASTE: Buff.prolong(hero, Haste.class, dur(hero, 5)); break;
			case INVIS: Buff.affect(hero, Invisibility.class, dur(hero, 8)); break;
			case MIND:
				Buff.affect(hero, MindVision.class, dur(hero, 10));
				Dungeon.observe();
				break;
			case QI_SPRING: {
				QiSpring q = Buff.affect(hero, QiSpring.class);
				q.left = Math.round(dur(hero, 10));
				q.perTurn = springQi(hero);
				break;
			}
			case TORNADO: {
				int t = tornadoTurns(hero);
				Buff.prolong(hero, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability.class, t);
				Tornado tw = Buff.affect(hero, Tornado.class);
				tw.left = t;
				tw.damage = Math.max(1, Math.round(damage(hero) * 0.6f));
				break;
			}
			default: break;
		}
	}

	// ---- 0.9 spirit art buffs ----

	/** 화신법: the fire body strengthens every attack */
	public static class FireBody extends com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff {
		{
			type = buffType.POSITIVE;
			announced = true;
		}
		public float bonus = 0.2f;
		public static float mult(Char ch) {
			FireBody f = ch.buff(FireBody.class);
			return f == null ? 1f : 1f + f.bonus;
		}
		@Override public int icon() { return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.FIRE; }
		@Override public String desc() { return Messages.get(this, "desc", Math.round(bonus * 100), dispTurns()); }
		@Override public void storeInBundle(com.watabou.utils.Bundle b) { super.storeInBundle(b); b.put("bonus", bonus); }
		@Override public void restoreFromBundle(com.watabou.utils.Bundle b) { super.restoreFromBundle(b); bonus = b.getFloat("bonus"); }
	}

	/** 폭영호: a spring of qi wells up each turn */
	public static class QiSpring extends Buff {
		{
			type = buffType.POSITIVE;
		}
		public int left;
		public float perTurn;
		@Override public boolean act() {
			if (target instanceof Hero) Qi.get((Hero) target).gain(perTurn);
			if (--left <= 0) detach();
			spend(TICK);
			return true;
		}
		@Override public int icon() { return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.RECHARGING; }
		@Override public String iconTextDisplay() { return Integer.toString(left); }
		@Override public String desc() { return Messages.get(this, "desc", Math.round(perTurn * 10) / 10f, left); }
		@Override public void storeInBundle(com.watabou.utils.Bundle b) { super.storeInBundle(b); b.put("left", left); b.put("per", perTurn); }
		@Override public void restoreFromBundle(com.watabou.utils.Bundle b) { super.restoreFromBundle(b); left = b.getInt("left"); perTurn = b.getFloat("per"); }
	}

	/** 풍신법: the hero spins as a whirlwind, untouchable, grinding every foe next to it */
	public static class Tornado extends Buff {
		{
			type = buffType.POSITIVE;
		}
		public int left;
		public int damage;
		@Override public boolean act() {
			for (int n : com.watabou.utils.PathFinder.NEIGHBOURS8) {
				Char ch = Actor.findChar(target.pos + n);
				if (ch != null && ch.alignment == Char.Alignment.ENEMY && ch.isAlive()) {
					ch.damage(Math.max(1, Math.round(damage * Random.NormalFloat(0.7f, 1.3f))), this);
					if (ch.sprite != null) CellEmitter.get(ch.pos).burst(Speck.factory(Speck.JET), 3);
				}
			}
			if (target.sprite != null) target.sprite.emitter().burst(Speck.factory(Speck.JET), 4);
			if (--left <= 0) detach();
			spend(TICK);
			return true;
		}
		@Override public int icon() { return com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator.HASTE; }
		@Override public String iconTextDisplay() { return Integer.toString(left); }
		@Override public String desc() { return Messages.get(this, "desc", damage, left); }
		@Override public void storeInBundle(com.watabou.utils.Bundle b) { super.storeInBundle(b); b.put("left", left); b.put("dmg", damage); }
		@Override public void restoreFromBundle(com.watabou.utils.Bundle b) { super.restoreFromBundle(b); left = b.getInt("left"); damage = b.getInt("dmg"); }
	}
}
