/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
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
		return slotted[s.ordinal()];
	}

	public int slottedCount() {
		int n = 0;
		for (boolean b : slotted) if (b) n++;
		return n;
	}

	public java.util.ArrayList<Spell> slottedSpells() {
		java.util.ArrayList<Spell> list = new java.util.ArrayList<>();
		Hero h = (Hero) target;
		for (Spell s : Spell.values()) if (slotted[s.ordinal()] && knownS[s.ordinal()] && s.learnable(h)) list.add(s);
		return list;
	}

	/** returns false when the slots are full */
	public boolean toggle(Spell s) {
		int i = s.ordinal();
		if (slotted[i]) {
			slotted[i] = false;
			return true;
		}
		if (slottedCount() >= slots((Hero) target)) return false;
		slotted[i] = true;
		return true;
	}

	public int cooldown(Spell s) {
		return cool[s.ordinal()];
	}

	public void onCast(Spell s) {
		cool[s.ordinal()] = s.cooldown;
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
		return 1f + (exact(ch, Element.THUNDER) ? 0.05f * eff(ch) : 0f);
	}

	public static float evasionMult(Char ch) {
		float e = eff(ch);
		return 1f + (exact(ch, Element.WIND) ? 0.05f * e : 0f) + (trait(ch, Gongfa.Trait.EVASION) ? 0.05f * e : 0f);
	}

	public static float damageTakenMult(Char ch) {
		return exact(ch, Element.ICE) ? Math.max(0.7f, 1f - 0.03f * eff(ch)) : 1f;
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
	}
}
