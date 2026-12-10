/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.SpiritRoot.Element;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * Xianxia: the hero's methods and spells (invisible buff): the main method, every method's layer and progress
 * (kept when switching), the spells in the slots and their cooldowns. Also answers the passive effects of the main
 * method for the hooks (XianxiaHooks, Qi, Spell).
 */
public class DaoBook extends Buff {

	{
		revivePersists = true;
	}

	private int main = -1;
	private int[] layer = new int[Gongfa.values().length];
	private float[] exp = new float[Gongfa.values().length];
	private boolean[] slotted = new boolean[Spell.values().length];
	private int[] cool = new int[Spell.values().length];
	private float regen = 0;
	//0.7: methods and spells are learned from manuals (MethodManual, SpellSlip); the starting ones are known
	private boolean[] knownM = new boolean[Gongfa.values().length];
	private boolean[] knownS = new boolean[Spell.values().length];
	//0.12: the spell quickslots above the toolbar (QuickCasts), "T:NAME" / "S:NAME"
	public final java.util.ArrayList<String> quick = new java.util.ArrayList<>();

	public static DaoBook get(Hero h) {
		DaoBook b = h.buff(DaoBook.class);
		return b != null ? b : Buff.affect(h, DaoBook.class);
	}

	private static DaoBook of(Char ch) {
		return ch instanceof Hero ? ch.buff(DaoBook.class) : null;
	}

	/** initHero: a first method (the class's own, else the breathing method) and two spells */
	public static void onInitHero(Hero h) {
		DaoBook b = get(h);
		Gongfa first = Gongfa.BREATHING;
		for (Gongfa g : Gongfa.values()) {
			if (g.grade == 0 && g.cls != null && g.cls == h.heroClass) { first = g; break; }
		}
		b.main = first.ordinal();
		b.knownM[first.ordinal()] = true;
		b.slotted[Spell.QI_BOLT.ordinal()] = true;
		b.knownS[Spell.QI_BOLT.ordinal()] = true;
		b.knownS[Spell.SOW_SPIRIT.ordinal()] = true; //0.22: everyone knows how to sow a spirit herb
		SpiritRoot r = SpiritRoot.get(h);
		if (r != null) {
			for (Spell s : Spell.values()) {
				if (s.grade == 0 && s.element != null && r.has(s.element) && s.form != Spell.Form.SELF) {
					b.slotted[s.ordinal()] = true;
					b.knownS[s.ordinal()] = true;
					break;
				}
			}
		}
	}

	// ---- what the hero has learned ----

	public boolean knows(Gongfa g) {
		return knownM[g.ordinal()];
	}

	public boolean knows(Spell s) {
		return knownS[s.ordinal()];
	}

	/** returns false if it was already known */
	public boolean learn(Gongfa g) {
		if (knownM[g.ordinal()]) return false;
		knownM[g.ordinal()] = true;
		if (layer[g.ordinal()] < 1) layer[g.ordinal()] = 1;
		return true;
	}

	public boolean learn(Spell s) {
		if (knownS[s.ordinal()]) return false;
		knownS[s.ordinal()] = true;
		return true;
	}

	// ---- methods ----

	public Gongfa main() {
		return main < 0 ? null : Gongfa.values()[main];
	}

	public int layer(Gongfa g) {
		return Math.max(1, layer[g.ordinal()]);
	}

	public float exp(Gongfa g) {
		return exp[g.ordinal()];
	}

	public void setMain(Hero h, Gongfa g) {
		main = g.ordinal();
		if (layer[main] < 1) layer[main] = 1;
		h.updateHT(false);
		GLog.p(Messages.get(DaoBook.class, "switched", g.title()));
	}

	/** the main method's strength (0 without one) */
	public float efficiency() {
		Gongfa g = main();
		return g == null ? 0f : g.efficiency((Hero) target, layer(g));
	}

	public void addExp(float amount) {
		Gongfa g = main();
		if (g == null) return;
		Hero h = (Hero) target;
		int i = g.ordinal();
		if (layer[i] < 1) layer[i] = 1;
		int cap = Gongfa.layerCap(h);
		if (layer[i] >= cap) {
			exp[i] = Math.min(exp[i] + amount, g.layerNeed(layer[i]));
			return;
		}
		exp[i] += amount;
		while (layer[i] < cap && exp[i] >= g.layerNeed(layer[i])) {
			exp[i] -= g.layerNeed(layer[i]);
			layer[i]++;
			GLog.p(Messages.get(DaoBook.class, layer[i] >= Gongfa.MAX_LAYER ? "mastered" : "layer_up", g.title(), layer[i]));
			if (h.sprite != null) h.sprite.showStatus(CharSprite.POSITIVE, Messages.get(DaoBook.class, "layer_status", layer[i]));
			h.updateHT(false);
		}
	}

	/** every meditating rest turn: more with a purer root */
	public void onMeditate() {
		Gongfa g = main();
		if (g == null) return;
		addExp(2f * Math.max(0.5f, g.rootMult((Hero) target)) * Rebirth.artsMult());
	}

	// ---- spells ----

	public static int slots(Hero h) {
		return Math.min(8, 2 + Realm.of(h.lvl).ordinal());
	}

	public boolean slotted(Spell s) {
		if (s.freeSlot()) return knownS[s.ordinal()]; //0.22: planting spells need no slot
		return slotted[s.ordinal()];
	}

	public int slottedCount() {
		int n = 0;
		for (Spell s : Spell.values()) if (slotted[s.ordinal()] && !s.freeSlot()) n++;
		return n;
	}

	public java.util.ArrayList<Spell> slottedSpells() {
		java.util.ArrayList<Spell> list = new java.util.ArrayList<>();
		Hero h = (Hero) target;
		for (Spell s : Spell.values()) if (slotted(s) && knownS[s.ordinal()] && s.learnable(h)) list.add(s);
		return list;
	}

	/** returns false when the slots are full */
	public boolean toggle(Spell s) {
		if (s.freeSlot()) return true; //0.22: always at hand
		int i = s.ordinal();
		if (slotted[i]) {
			slotted[i] = false;
			return true;
		}
		if (slottedCount() >= slots((Hero) target)) return false;
		slotted[i] = true;
		return true;
	}

	/** 0.14: the clear soul pill */
	public void shorten(int turns) {
		for (int i = 0; i < cool.length; i++) cool[i] = Math.max(0, cool[i] - turns);
	}

	public int cooldown(Spell s) {
		return cool[s.ordinal()];
	}

	public void onCast(Spell s) {
		cool[s.ordinal()] = target instanceof com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero ? ArtPerks.spellCooldown((com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero) target, s.cooldown) : s.cooldown;
		if (s.freeSlot() && target instanceof Hero) cool[s.ordinal()] = Herbalism.cooldown((Hero) target, cool[s.ordinal()]); //0.22
		Gongfa g = main();
		if (g != null && g.element != null && s.element != null && g.element.base() == s.element.base()) addExp(1f);
	}

	@Override
	public boolean act() {
		for (int i = 0; i < cool.length; i++) if (cool[i] > 0) cool[i]--;
		Gongfa g = main();
		if (g != null && g.trait == Gongfa.Trait.REGEN && target.HP < target.HT) {
			regen += 0.1f * efficiency();
			if (regen >= 1) {
				int h = (int) regen;
				regen -= h;
				target.HP = Math.min(target.HT, target.HP + h);
			}
		}
		spend(TICK);
		return true;
	}

	// ---- passive effects of the main method (eff = its efficiency) ----

	private static float eff(Char ch) {
		DaoBook b = of(ch);
		return b == null ? 0f : b.efficiency();
	}

	private static boolean is(Char ch, Element e) {
		DaoBook b = of(ch);
		Gongfa g = b == null ? null : b.main();
		return g != null && g.element != null && g.element.base() == e;
	}

	private static boolean exact(Char ch, Element e) {
		DaoBook b = of(ch);
		Gongfa g = b == null ? null : b.main();
		return g != null && g.element == e;
	}

	private static boolean trait(Char ch, Gongfa.Trait t) {
		DaoBook b = of(ch);
		Gongfa g = b == null ? null : b.main();
		return g != null && g.trait == t;
	}

	public static float meditationMult(Char ch) {
		float e = eff(ch);
		return 1f + 0.15f * e + (trait(ch, Gongfa.Trait.MEDITATION) ? 0.15f * e : 0f);
	}

	public static float qiMult(Char ch) {
		float e = eff(ch);
		return 1f + 0.08f * e + (trait(ch, Gongfa.Trait.QI) ? 0.12f * e : 0f) + (is(ch, Element.WATER) ? 0.06f * e : 0f);
	}

	public static float damageMult(Char ch) {
		float e = eff(ch);
		return 1f + (exact(ch, Element.METAL) ? 0.04f * e : 0f) + (trait(ch, Gongfa.Trait.DAMAGE) ? 0.04f * e : 0f);
	}

	public static float hpMult(Char ch) {
		float e = eff(ch);
		return 1f + (exact(ch, Element.WOOD) ? 0.04f * e : 0f) + (trait(ch, Gongfa.Trait.HP) ? 0.05f * e : 0f);
	}

	public static int armor(Char ch) {
		float e = eff(ch);
		float max = (exact(ch, Element.EARTH) ? 1.5f * e : 0f) + (trait(ch, Gongfa.Trait.ARMOR) ? 1.5f * e : 0f);
		int m = Math.round(max);
		return m <= 0 ? 0 : Random.IntRange(0, m);
	}

	public static float accuracyMult(Char ch) {
		return 1f + (exact(ch, Element.THUNDER) ? 0.05f * eff(ch) : 0f) + (trait(ch, Gongfa.Trait.SENSE) ? 0.06f * eff(ch) : 0f);
	}

	public static float evasionMult(Char ch) {
		float e = eff(ch);
		return 1f + (exact(ch, Element.WIND) ? 0.05f * e : 0f) + (trait(ch, Gongfa.Trait.EVASION) ? 0.05f * e : 0f);
	}

	public static float damageTakenMult(Char ch) {
		float m = exact(ch, Element.ICE) ? Math.max(0.7f, 1f - 0.03f * eff(ch)) : 1f;
		if (trait(ch, Gongfa.Trait.WARD)) m *= wardMult(eff(ch));
		return m;
	}

	private static float wardMult(float e) {
		return Math.max(0.6f, 1f - 0.03f * e);
	}

	private static float chance(float per, float e, float cap) {
		return Math.min(cap, per * e);
	}

	/** 0.8, heart method 대법: critical hits (x1.75) */
	public static float critMult(Char ch) {
		if (!trait(ch, Gongfa.Trait.CRIT)) return 1f;
		return Random.Float() < chance(0.05f, eff(ch), 0.4f) ? 1.75f : 1f;
	}

	/** 0.8, heart method 신공 / samadhi fire: arts grow faster */
	public static float artsMult(Char ch) {
		return trait(ch, Gongfa.Trait.ARTS) ? 1f + 0.1f * eff(ch) : 1f;
	}

	/** 0.8: the weapon schools and forbidden paths act when the hero's attack lands (XianxiaHooks.onHeroHit) */
	public static void onHit(Hero h, Char enemy, int damage) {
		DaoBook b = of(h);
		Gongfa g = b == null ? null : b.main();
		if (g == null || damage <= 0 || enemy == null) return;
		float e = b.efficiency();
		boolean big = enemy.properties().contains(Char.Property.BOSS) || enemy.properties().contains(Char.Property.MINIBOSS);
		switch (g.trait) {
			case BLADE: //blood-cleaving blade: lifesteal
				int heal = Math.min(h.HT - h.HP, Math.round(damage * 0.03f * e));
				if (heal > 0) {
					h.HP += heal;
					if (h.sprite != null) h.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText.HEALING);
				}
				break;
			case SPEAR: //armor break
				if (Random.Float() < chance(0.08f, e, 0.4f)) Buff.prolong(enemy, Vulnerable.class, 3f);
				break;
			case SWORD: //bleeding cuts, the sword's rhythm cools spells
				if (enemy.isAlive() && Random.Float() < chance(0.08f, e, 0.4f)) Buff.affect(enemy, Bleeding.class).set(Math.max(1, damage * 0.3f));
				if (Random.Float() < chance(0.06f, e, 0.3f)) {
					for (int i = 0; i < b.cool.length; i++) if (b.cool[i] > 0) b.cool[i]--;
				}
				break;
			case FIST: //blows turn into a shield
				Barrier bar = Buff.affect(h, Barrier.class);
				int cap = h.HT / 4;
				int add = Math.min(Math.round(damage * 0.04f * e) + 1, cap - bar.shielding());
				if (add > 0) bar.incShield(add); else if (bar.shielding() <= 0) bar.detach();
				break;
			case PALM: //internal injury: part of the hit goes past the armor
				if (enemy.isAlive()) {
					int extra = Math.round(damage * 0.06f * e);
					if (extra > 0) enemy.damage(extra, h);
					if (enemy.isAlive() && Random.Float() < chance(0.05f, e, 0.3f)) Buff.prolong(enemy, Weakness.class, 3f);
				}
				break;
			case FINGER: //sealed acupoints
				if (enemy.isAlive() && Random.Float() < chance(0.05f, e, 0.3f)) {
					if (big) Buff.prolong(enemy, Cripple.class, 2f); else Buff.prolong(enemy, Paralysis.class, 1f);
					Buff.prolong(enemy, Hex.class, 3f);
				}
				break;
			case MIND: //the gaze shakes the soul
				if (enemy.isAlive() && Random.Float() < chance(0.06f, e, 0.3f)) Buff.prolong(enemy, Vertigo.class, 2f);
				break;
			case CURSE: //curses and poisons gnaw at the foe
				if (enemy.isAlive() && Random.Float() < chance(0.07f, e, 0.35f)) {
					Buff.prolong(enemy, Weakness.class, 4f);
					Buff.prolong(enemy, Hex.class, 4f);
				}
				break;
			case BIND: //chains, ice or the mountain's weight hold the foe
				if (enemy.isAlive() && !big && Random.Float() < chance(0.06f, e, 0.3f)) Buff.prolong(enemy, Roots.class, 2f);
				else if (enemy.isAlive() && big && Random.Float() < chance(0.04f, e, 0.2f)) Buff.prolong(enemy, Cripple.class, 2f);
				break;
			default:
				break;
		}
	}

	public static float spellMult(Char ch) {
		float e = eff(ch);
		return 1f + (exact(ch, Element.FIRE) ? 0.06f * e : 0f) + (trait(ch, Gongfa.Trait.SPELL) ? 0.06f * e : 0f);
	}

	/** an enemy died: blood methods feed on it */
	public static void onKill(Hero h) {
		if (!trait(h, Gongfa.Trait.KILL)) return;
		float e = eff(h);
		int heal = Math.min(h.HT - h.HP, Math.round(h.HT * 0.03f * e));
		if (heal > 0) h.HP += heal;
		Qi.get(h).gain(e);
	}

	private static int pct(float per, float e, float cap) {
		return Math.round(100 * chance(per, e, cap));
	}

	/** effect lines for the method's window */
	public static String effectText(Hero h, Gongfa g, int layer) {
		float e = g.efficiency(h, layer);
		StringBuilder sb = new StringBuilder();
		sb.append(Messages.get(DaoBook.class, "eff_base", Math.round(15 * e + (g.trait == Gongfa.Trait.MEDITATION ? 15 * e : 0)),
				Math.round(8 * e + (g.trait == Gongfa.Trait.QI ? 12 * e : 0) + (g.element != null && g.element.base() == Element.WATER ? 6 * e : 0))));
		if (g.element != null) {
			switch (g.element) {
				case METAL: sb.append("\n").append(Messages.get(DaoBook.class, "eff_damage", Math.round(4 * e))); break;
				case WOOD: sb.append("\n").append(Messages.get(DaoBook.class, "eff_hp", Math.round(4 * e))); break;
				case FIRE: sb.append("\n").append(Messages.get(DaoBook.class, "eff_spell", Math.round(6 * e))); break;
				case EARTH: sb.append("\n").append(Messages.get(DaoBook.class, "eff_armor", Math.round(1.5f * e))); break;
				case THUNDER: sb.append("\n").append(Messages.get(DaoBook.class, "eff_accuracy", Math.round(5 * e))); break;
				case ICE: sb.append("\n").append(Messages.get(DaoBook.class, "eff_cold", Math.round(Math.min(30, 3 * e)))); break;
				case WIND: sb.append("\n").append(Messages.get(DaoBook.class, "eff_evasion", Math.round(5 * e))); break;
				default: break;
			}
		}
		switch (g.trait) {
			case DAMAGE: sb.append("\n").append(Messages.get(DaoBook.class, "eff_damage", Math.round(4 * e))); break;
			case HP: sb.append("\n").append(Messages.get(DaoBook.class, "eff_hp", Math.round(5 * e))); break;
			case ARMOR: sb.append("\n").append(Messages.get(DaoBook.class, "eff_armor", Math.round(1.5f * e))); break;
			case SPELL: sb.append("\n").append(Messages.get(DaoBook.class, "eff_spell", Math.round(6 * e))); break;
			case EVASION: sb.append("\n").append(Messages.get(DaoBook.class, "eff_evasion", Math.round(5 * e))); break;
			case REGEN: sb.append("\n").append(Messages.get(DaoBook.class, "eff_regen", Math.round(e * 10) / 10f)); break;
			case KILL: sb.append("\n").append(Messages.get(DaoBook.class, "eff_kill", Math.round(3 * e), Math.round(e))); break;
			case CYCLE: sb.append("\n").append(Messages.get(DaoBook.class, "eff_cycle")); break;
			case BLADE: sb.append("\n").append(Messages.get(DaoBook.class, "eff_blade", Math.round(3 * e))); break;
			case SPEAR: sb.append("\n").append(Messages.get(DaoBook.class, "eff_spear", pct(0.08f, e, 0.4f))); break;
			case SWORD: sb.append("\n").append(Messages.get(DaoBook.class, "eff_sword", pct(0.08f, e, 0.4f), pct(0.06f, e, 0.3f))); break;
			case FIST: sb.append("\n").append(Messages.get(DaoBook.class, "eff_fist", Math.round(4 * e))); break;
			case PALM: sb.append("\n").append(Messages.get(DaoBook.class, "eff_palm", Math.round(6 * e), pct(0.05f, e, 0.3f))); break;
			case FINGER: sb.append("\n").append(Messages.get(DaoBook.class, "eff_finger", pct(0.05f, e, 0.3f))); break;
			case CRIT: sb.append("\n").append(Messages.get(DaoBook.class, "eff_crit", pct(0.05f, e, 0.4f))); break;
			case ARTS: sb.append("\n").append(Messages.get(DaoBook.class, "eff_arts", Math.round(10 * e))); break;
			case SENSE: sb.append("\n").append(Messages.get(DaoBook.class, "eff_accuracy", Math.round(6 * e))); break;
			case WARD: sb.append("\n").append(Messages.get(DaoBook.class, "eff_cold", Math.round(100 - 100 * wardMult(e)))); break;
			case MIND: sb.append("\n").append(Messages.get(DaoBook.class, "eff_mind", pct(0.06f, e, 0.3f))); break;
			case CURSE: sb.append("\n").append(Messages.get(DaoBook.class, "eff_curse", pct(0.07f, e, 0.35f))); break;
			case BIND: sb.append("\n").append(Messages.get(DaoBook.class, "eff_bind", pct(0.06f, e, 0.3f))); break;
			default: break;
		}
		return sb.toString();
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("main", main);
		//by name, so new methods and spells can be added later
		String[] mn = new String[Gongfa.values().length];
		int[] ml = new int[mn.length];
		float[] me = new float[mn.length];
		for (Gongfa g : Gongfa.values()) {
			mn[g.ordinal()] = g.name();
			ml[g.ordinal()] = layer[g.ordinal()];
			me[g.ordinal()] = exp[g.ordinal()];
		}
		bundle.put("main_name", main < 0 ? "" : Gongfa.values()[main].name());
		bundle.put("m_names", mn);
		bundle.put("m_layers", ml);
		bundle.put("m_exp", me);
		java.util.ArrayList<String> sl = new java.util.ArrayList<>();
		for (Spell s : Spell.values()) if (slotted[s.ordinal()]) sl.add(s.name());
		bundle.put("slotted", sl.toArray(new String[0]));
		String[] sn = new String[Spell.values().length];
		for (Spell s : Spell.values()) sn[s.ordinal()] = s.name();
		bundle.put("s_names", sn);
		bundle.put("s_cool", cool);
		bundle.put("regen", regen);
		java.util.ArrayList<String> km = new java.util.ArrayList<>();
		for (Gongfa g : Gongfa.values()) if (knownM[g.ordinal()]) km.add(g.name());
		bundle.put("known_methods", km.toArray(new String[0]));
		java.util.ArrayList<String> ks = new java.util.ArrayList<>();
		for (Spell sp : Spell.values()) if (knownS[sp.ordinal()]) ks.add(sp.name());
		bundle.put("known_spells", ks.toArray(new String[0]));
		bundle.put("quick_casts", quick.toArray(new String[0]));
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		main = -1;
		String mainName = bundle.getString("main_name");
		String[] mn = bundle.getStringArray("m_names");
		int[] ml = bundle.getIntArray("m_layers");
		float[] me = bundle.getFloatArray("m_exp");
		if (mn != null && ml != null && me != null) {
			for (int i = 0; i < mn.length; i++) {
				try {
					Gongfa g = Gongfa.valueOf(mn[i]);
					layer[g.ordinal()] = ml[i];
					exp[g.ordinal()] = me[i];
				} catch (Exception ignored) {
				}
			}
		}
		try {
			if (mainName != null && !mainName.isEmpty()) main = Gongfa.valueOf(mainName).ordinal();
		} catch (Exception ignored) {
		}
		String[] sl = bundle.getStringArray("slotted");
		if (sl != null) for (String n : sl) {
			try { slotted[Spell.valueOf(n).ordinal()] = true; } catch (Exception ignored) { }
		}
		String[] sn = bundle.getStringArray("s_names");
		int[] sc = bundle.getIntArray("s_cool");
		if (sn != null && sc != null) for (int i = 0; i < sn.length && i < sc.length; i++) {
			try { cool[Spell.valueOf(sn[i]).ordinal()] = sc[i]; } catch (Exception ignored) { }
		}
		regen = bundle.getFloat("regen");
		quick.clear();
		if (bundle.contains("quick_casts")) java.util.Collections.addAll(quick, bundle.getStringArray("quick_casts"));
		if (bundle.contains("known_methods")) {
			for (String n : bundle.getStringArray("known_methods")) {
				try { knownM[Gongfa.valueOf(n).ordinal()] = true; } catch (Exception ignored) { }
			}
			for (String n : bundle.getStringArray("known_spells")) {
				try { knownS[Spell.valueOf(n).ordinal()] = true; } catch (Exception ignored) { }
			}
		} else {
			//0.6 saves: everything was open; keep what the hero was using
			if (main >= 0) knownM[main] = true;
			for (int i = 0; i < slotted.length; i++) if (slotted[i]) knownS[i] = true;
		}
		knownS[Spell.SOW_SPIRIT.ordinal()] = true; //0.22: older saves learn the first planting spell too
	}
}
