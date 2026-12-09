package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;

import java.util.ArrayList;

/** the spell quickslots above the toolbar: up to MAX techniques/spells, kept in DaoBook.quick by "T:NAME" / "S:NAME" */
public class QuickCasts {

	public static final int MAX = 4;

	public static String key(Technique t) { return "T:" + t.name(); }
	public static String key(Spell s) { return "S:" + s.name(); }

	/** a technique or a slotted spell */
	public static class Entry {
		public final Technique t;
		public final Spell s;
		Entry(Technique t, Spell s) { this.t = t; this.s = s; }
		public String key() { return t != null ? QuickCasts.key(t) : QuickCasts.key(s); }
		public String title() { return t != null ? t.title() : s.title(); }
		public String desc(Hero h) { return t != null ? t.desc(h) : s.desc(h); }
		public boolean usable(Hero h) { return t != null ? t.usable(h) : s.ready(h); }
		public int cooldown(Hero h) { return s != null ? DaoBook.get(h).cooldown(s) : 0; }
		public void use(Hero h) { if (t != null) t.use(h); else s.use(h); }
		public Object source() { return t != null ? t : s; }
	}

	private static Entry resolve(Hero h, String k) {
		if (k == null || k.length() < 3) return null;
		String name = k.substring(2);
		try {
			if (k.startsWith("T:")) {
				Technique t = Technique.valueOf(name);
				return Technique.known(h).contains(t) ? new Entry(t, null) : null;
			}
			if (k.startsWith("S:")) {
				Spell s = Spell.valueOf(name);
				return DaoBook.get(h).slottedSpells().contains(s) ? new Entry(null, s) : null;
			}
		} catch (IllegalArgumentException ignored) {
		}
		return null;
	}

	/** the entries the bar shows, in order; techniques no longer known and spells no longer slotted are skipped */
	public static ArrayList<Entry> entries(Hero h) {
		ArrayList<Entry> list = new ArrayList<>();
		for (String k : DaoBook.get(h).quick) {
			Entry e = resolve(h, k);
			if (e != null && list.size() < MAX) list.add(e);
		}
		return list;
	}

	public static boolean has(Hero h, String k) {
		return DaoBook.get(h).quick.contains(k);
	}

	/** 1 = added, -1 = removed, 0 = the bar is full */
	public static int toggle(Hero h, String k) {
		ArrayList<String> q = DaoBook.get(h).quick;
		if (q.remove(k)) return -1;
		//entries that can't be shown any more don't hold a slot
		for (String old : new ArrayList<>(q)) if (resolve(h, old) == null) q.remove(old);
		if (q.size() >= MAX) return 0;
		q.add(k);
		return 1;
	}
}
