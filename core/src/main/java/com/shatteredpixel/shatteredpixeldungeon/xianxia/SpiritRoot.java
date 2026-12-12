/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * Xianxia: 영근 (spirit roots). Since 0.6 every cultivator has one (cultivation methods and spells depend on it);
 * rebirth (Rebirth.Content.SPIRIT_ROOT) now unlocks the variant roots (변이 영근: thunder, ice, wind), each born
 * from a basic element. Rolled once at the start of a run: one to five elements (three until 0.23.2). Fewer roots are purer: a single heavenly root counts double and speeds
 * meditation the most, three roots count once. Each element gives one passive, scaled by that purity.
 */
public class SpiritRoot extends Buff {

	public enum Element { METAL, WOOD, WATER, FIRE, EARTH, THUNDER, ICE, WIND;
		public String title() { return Messages.get(SpiritRoot.class, "el_" + name().toLowerCase()); }

		public boolean variant() { return ordinal() >= THUNDER.ordinal(); }

		/** the basic element a variant grows from (thunder from metal, ice from water, wind from wood) */
		public Element base() {
			switch (this) {
				case THUNDER: return METAL;
				case ICE: return WATER;
				case WIND: return WOOD;
				default: return this;
			}
		}

		/** the generating cycle: wood -> fire -> earth -> metal -> water -> wood */
		public Element generates() {
			switch (base()) {
				case WOOD: return FIRE;
				case FIRE: return EARTH;
				case EARTH: return METAL;
				case METAL: return WATER;
				default: return WOOD;
			}
		}

		/** the overcoming cycle: wood -> earth -> water -> fire -> metal -> wood */
		public Element overcomes() {
			switch (base()) {
				case WOOD: return EARTH;
				case EARTH: return WATER;
				case WATER: return FIRE;
				case FIRE: return METAL;
				default: return WOOD;
			}
		}

		public int color() {
			switch (this) {
				case METAL: return 0xE8D890;
				case WOOD: return 0x70D060;
				case WATER: return 0x60A0FF;
				case FIRE: return 0xFF7040;
				case EARTH: return 0xC09050;
				case THUNDER: return 0xC080FF;
				case ICE: return 0xA0F0FF;
				default: return 0xB0FFC0;
			}
		}
	}

	public enum Relation { SAME, KIN, GENERATING, NEUTRAL, OVERCOMING }

	/** how two elements get along (null = no element: neutral) */
	public static Relation relation(Element a, Element b) {
		if (a == null || b == null) return Relation.NEUTRAL;
		if (a == b) return Relation.SAME;
		if (a.base() == b.base()) return Relation.KIN;
		if (a.generates() == b.base() || b.generates() == a.base()) return Relation.GENERATING;
		if (a.overcomes() == b.base() || b.overcomes() == a.base()) return Relation.OVERCOMING;
		return Relation.NEUTRAL;
	}

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	private boolean[] has = new boolean[Element.values().length];

	public static void roll(Hero h) {
		SpiritRoot r = Buff.affect(h, SpiritRoot.class);
		int roll = Random.Int(100);
		//0.23.2 (owner): one to five roots; four is the ordinary root (Claude's odds: 8/17/30/28/17%)
		int n = roll < 8 ? 1 : roll < 25 ? 2 : roll < 55 ? 3 : roll < 83 ? 4 : 5;
		java.util.ArrayList<Element> pool = new java.util.ArrayList<>();
		for (Element e : Element.values()) if (!e.variant()) pool.add(e);
		java.util.Arrays.fill(r.has, false);
		java.util.ArrayList<Element> got = new java.util.ArrayList<>();
		for (int i = 0; i < n; i++) got.add(pool.remove(Random.Int(pool.size())));
		//reborn heroes: one root in four turns into its variant (when it has one)
		if (Rebirth.unlocked(Rebirth.Content.SPIRIT_ROOT) && Random.Int(4) == 0) {
			Element pick = got.get(Random.Int(got.size()));
			for (Element v : new Element[]{Element.THUNDER, Element.ICE, Element.WIND}) {
				if (v.base() == pick) { got.remove(pick); got.add(v); break; }
			}
		}
		for (Element e : got) r.has[e.ordinal()] = true;
	}

	/** 0.23.6 (owner): a root fate sets the root: `single` alone, or `n` basic elements picked at random */
	public static void force(Hero h, int n, Element single) {
		SpiritRoot r = Buff.affect(h, SpiritRoot.class);
		java.util.Arrays.fill(r.has, false);
		if (single != null) {
			r.has[single.ordinal()] = true;
			return;
		}
		java.util.ArrayList<Element> pool = new java.util.ArrayList<>();
		for (Element e : Element.values()) if (!e.variant()) pool.add(e);
		n = Math.max(1, Math.min(pool.size(), n));
		for (int i = 0; i < n; i++) r.has[pool.remove(Random.Int(pool.size())).ordinal()] = true;
	}

	/** whether the root already is what force(n, single) would make */
	public boolean matches(int n, Element single) {
		if (single != null) return count() == 1 && has(single);
		if (count() != n) return false;
		for (Element e : Element.values()) if (has(e) && e.variant()) return false;
		return true;
	}

	public static SpiritRoot get(Char ch) {
		return ch == null ? null : ch.buff(SpiritRoot.class);
	}

	/** the strongest bond the hero's roots have with an element: SAME, KIN (a variant and its base), or null */
	public static Relation bond(Char ch, Element e) {
		SpiritRoot r = get(ch);
		if (r == null || e == null) return null;
		if (r.has(e)) return Relation.SAME;
		for (Element o : Element.values()) if (r.has(o) && o.base() == e.base()) return Relation.KIN;
		return null;
	}

	/** 0.24.3: 환골탈태 (scroll of metamorphosis) turns one root into another element */
	public void swap(Element from, Element to) {
		if (!has[from.ordinal()] || has[to.ordinal()]) return;
		has[from.ordinal()] = false;
		has[to.ordinal()] = true;
	}

	public int count() {
		int n = 0;
		for (boolean b : has) if (b) n++;
		return n;
	}

	public boolean has(Element e) {
		return has[e.ordinal()];
	}

	/** 0.9: purity washed in by root-washing pills (세령단), at most +1 */
	private float refined = 0f;

	public static final float MAX_REFINE = 1f;

	public void refine(float amount) {
		refined = Math.min(MAX_REFINE, refined + amount);
	}

	/** purity: a single root 2, two roots 1.4, three 1, four 0.8, five 0.6, plus what pills washed in */
	public float purity() {
		float p;
		switch (count()) {
			case 1: p = 2f; break;
			case 2: p = 1.4f; break;
			case 3: p = 1f; break;
			case 4: p = 0.8f; break;
			default: p = 0.6f; break;
		}
		return p + refined;
	}

	/** how strongly the hero holds this element (0 = not at all) */
	public static float of(Char ch, Element e) {
		SpiritRoot r = ch == null ? null : ch.buff(SpiritRoot.class);
		return r != null && r.has(e) ? r.purity() : 0f;
	}

	public static float cultivationMult(Char ch) {
		SpiritRoot r = ch == null ? null : ch.buff(SpiritRoot.class);
		if (r == null) return 1f;
		//0.23.2 (owner): meditation by the number of roots: 1 x3, 2 x2, 3 x1.5, 4 x1, 5 x0.5
		switch (r.count()) {
			case 1: return 3f;
			case 2: return 2f;
			case 3: return 1.5f;
			case 4: return 1f;
			default: return 0.5f;
		}
	}

	//a variant root also carries its base element's passive
	private static float ofBase(Char ch, Element e) {
		float p = of(ch, e);
		for (Element v : new Element[]{Element.THUNDER, Element.ICE, Element.WIND}) {
			if (v.base() == e) p = Math.max(p, of(ch, v));
		}
		return p;
	}

	public static float damageMult(Char ch) { return 1f + 0.06f * ofBase(ch, Element.METAL); }
	public static float hpMult(Char ch) { return 1f + 0.05f * ofBase(ch, Element.WOOD); }
	public static float qiMult(Char ch) { return 1f + 0.10f * ofBase(ch, Element.WATER); }
	public static float techniqueMult(Char ch) { return 1f + 0.08f * of(ch, Element.FIRE); }
	public static int armor(Char ch) {
		int max = Math.round(2 * of(ch, Element.EARTH));
		return max <= 0 ? 0 : Random.IntRange(0, max);
	}

	/** "천영근 (화)" */
	public String shortName() {
		StringBuilder els = new StringBuilder();
		for (Element e : Element.values()) {
			if (!has(e)) continue;
			if (els.length() > 0) els.append("·");
			els.append(e.title());
		}
		return rootName() + " (" + els + ")";
	}

	public String rootName() {
		return Messages.get(this, "grade_" + count());
	}

	/** for the manual's description */
	public String summary() {
		StringBuilder els = new StringBuilder();
		for (Element e : Element.values()) {
			if (!has(e)) continue;
			if (els.length() > 0) els.append(", ");
			els.append(e.title());
		}
		StringBuilder sb = new StringBuilder(Messages.get(this, "summary", rootName(), els.toString()));
		int pct = Math.round((cultivationMult(target) - 1f) * 100);
		if (pct > 0) sb.append("\n").append(Messages.get(this, "line_cultivation", pct));
		else if (pct < 0) sb.append("\n").append(Messages.get(this, "line_cultivation_down", -pct));
		float p = purity();
		for (Element e : Element.values()) {
			if (!has(e)) continue;
			switch (e) {
				case METAL: sb.append("\n").append(Messages.get(this, "line_metal", Math.round(6 * p))); break;
				case WOOD: sb.append("\n").append(Messages.get(this, "line_wood", Math.round(5 * p))); break;
				case WATER: sb.append("\n").append(Messages.get(this, "line_water", Math.round(10 * p))); break;
				case FIRE: sb.append("\n").append(Messages.get(this, "line_fire", Math.round(8 * p))); break;
				case EARTH: sb.append("\n").append(Messages.get(this, "line_earth", Math.round(2 * p))); break;
				default: sb.append("\n").append(Messages.get(this, "line_variant", e.title(), e.base().title())); break;
			}
		}
		return sb.toString();
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("roots", has);
		bundle.put("refined", refined);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		refined = bundle.getFloat("refined");
		boolean[] b = bundle.getBooleanArray("roots");
		if (b != null) {
			has = new boolean[Element.values().length];
			System.arraycopy(b, 0, has, 0, Math.min(b.length, has.length)); //0.5 saves had five
		}
	}
}
