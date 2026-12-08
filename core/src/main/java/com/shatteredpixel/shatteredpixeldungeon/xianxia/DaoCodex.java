/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2025 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollingGridPane;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndJournalItem;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;

import java.util.LinkedHashSet;

//Xianxia 0.16 (owner): the catalog's dao page (도법): every cultivation method, spell, technique and art, kept across
//runs like the item catalog. An entry is "seen" once a hero has learned it (methods/spells), had it (techniques) or
//trained it (arts). Stored in the journal file next to the catalog (Journal.saveGlobal/loadGlobal).
public class DaoCodex {

	private static final LinkedHashSet<String> seen = new LinkedHashSet<>();
	public static boolean dirty = false;

	public static boolean isSeen(String key) {
		return seen.contains(key);
	}

	public static void see(String key) {
		if (seen.add(key)) dirty = true;
	}

	public static String key(Gongfa g)    { return "M:" + g.name(); }
	public static String key(Spell s)     { return "S:" + s.name(); }
	public static String key(Technique t) { return "T:" + t.name(); }
	public static String key(Art a)       { return "A:" + a.name(); }

	/** XianxiaHooks.tick: notes whatever the hero knows now */
	public static void sync(Hero h) {
		if (h == null) return;
		DaoBook book = h.buff(DaoBook.class);
		if (book != null) {
			for (Gongfa g : Gongfa.values()) if (book.knows(g)) see(key(g));
			for (Spell s : Spell.values()) if (book.knows(s)) see(key(s));
		}
		for (Technique t : Technique.known(h)) see(key(t));
		ArtsBook arts = h.buff(ArtsBook.class);
		if (arts != null) {
			for (Art a : Art.values()) if (arts.rank(a) > 0 || arts.exp(a) > 0) see(key(a));
		}
	}

	// ---- the page ----

	public static int total() {
		return Gongfa.values().length + Spell.values().length + Technique.values().length + Art.values().length;
	}

	public static int totalSeen() {
		return seen.size();
	}

	private static int count(String prefix) {
		int n = 0;
		for (String k : seen) if (k.startsWith(prefix)) n++;
		return n;
	}

	/** WndJournal.CatalogTab: fills the grid with the four sections */
	public static void fill(ScrollingGridPane grid, int titleColorUnused) {
		int total = total(), got = 0;
		for (Gongfa g : Gongfa.values()) if (isSeen(key(g))) got++;
		for (Spell s : Spell.values()) if (isSeen(key(s))) got++;
		for (Technique t : Technique.values()) if (isSeen(key(t))) got++;
		for (Art a : Art.values()) if (isSeen(key(a))) got++;
		grid.addHeader("_" + Messages.get(DaoCodex.class, "title") + "_ (" + got + "/" + total + ")", 9, true);

		grid.addHeader("_" + Messages.get(DaoCodex.class, "methods") + "_ (" + seenOf(Gongfa.values()) + "/" + Gongfa.values().length + "):");
		for (Gongfa g : Gongfa.values()) {
			add(grid, isSeen(key(g)), g.grade < 4 ? ItemSpriteSheet.METHOD_MANUAL + g.grade : ItemSpriteSheet.UPPER_MANUAL + g.grade - 4,
					g.title(), methodText(g), "hint_method");
		}
		grid.addHeader("_" + Messages.get(DaoCodex.class, "spells") + "_ (" + seenOf(Spell.values()) + "/" + Spell.values().length + "):");
		for (Spell s : Spell.values()) {
			add(grid, isSeen(key(s)), ItemSpriteSheet.SPELL_SLIP + Math.min(3, s.grade), s.title(), spellText(s), "hint_spell");
		}
		grid.addHeader("_" + Messages.get(DaoCodex.class, "techniques") + "_ (" + seenOf(Technique.values()) + "/" + Technique.values().length + "):");
		for (Technique t : Technique.values()) {
			add(grid, isSeen(key(t)), techniqueIcon(t), t.title(), techniqueText(t), "hint_technique");
		}
		grid.addHeader("_" + Messages.get(DaoCodex.class, "arts") + "_ (" + seenOf(Art.values()) + "/" + Art.values().length + "):");
		for (Art a : Art.values()) {
			add(grid, isSeen(key(a)), artIcon(a), a.title(), a.desc() + "\n\n" + a.howTo(), "hint_art");
		}
	}

	private static int seenOf(Enum<?>[] list) {
		int n = 0;
		for (Enum<?> e : list) {
			String k = e instanceof Gongfa ? key((Gongfa) e) : e instanceof Spell ? key((Spell) e)
					: e instanceof Technique ? key((Technique) e) : key((Art) e);
			if (isSeen(k)) n++;
		}
		return n;
	}

	private static void add(ScrollingGridPane grid, boolean known, int icon, String title, String text, String hint) {
		final ItemSprite sprite = new ItemSprite(icon, null);
		final String t = known ? Messages.titleCase(title) : "???";
		final String d = known ? text : Messages.get(DaoCodex.class, "not_seen") + "\n\n" + Messages.get(DaoCodex.class, hint);
		if (!known) sprite.lightness(0);
		ScrollingGridPane.GridItem item = new ScrollingGridPane.GridItem(sprite) {
			@Override
			public boolean onClick(float x, float y) {
				if (!inside(x, y)) return false;
				Image copy = new ItemSprite();
				copy.copy(icon);
				if (ShatteredPixelDungeon.scene() instanceof GameScene) {
					GameScene.show(new WndJournalItem(copy, t, d));
				} else {
					ShatteredPixelDungeon.scene().addToFront(new WndJournalItem(copy, t, d));
				}
				return true;
			}
		};
		if (!known) item.hardLightBG(2f, 1f, 2f);
		grid.addItem(item);
	}

	public static String methodText(Gongfa g) {
		StringBuilder msg = new StringBuilder(g.flavor());
		msg.append("\n\n").append(Messages.get(WndDao.class, "m_info",
				g.element == null ? Messages.get(Spell.class, "el_none") : g.element.title(),
				Gongfa.gradeName(g.grade), Messages.get(Gongfa.class, "trait_" + g.trait.name().toLowerCase())));
		if (g.cls != null) msg.append("\n").append(Messages.get(WndDao.class, "m_class", g.cls.title()));
		msg.append("\n").append(Messages.get(DaoCodex.class, "realm", Gongfa.gradeRealm(g.grade).title()));
		return msg.toString();
	}

	public static String spellText(Spell s) {
		return s.flavor() + "\n\n" + Messages.get(Spell.class, "info", s.elementName(), Gongfa.gradeName(s.grade),
				Messages.get(Spell.class, "form_" + s.form.name().toLowerCase(), s.size), s.cost, s.cooldown);
	}

	public static String techniqueText(Technique t) {
		Hero h = Dungeon.hero;
		String d;
		if (h != null && h.buff(Qi.class) != null) {
			d = t.desc(h);
		} else {
			//no hero to measure the numbers against (the title screen's journal)
			d = Messages.get(Technique.class, t.name() + "_desc").replaceAll("%\\d*\\$?[sd]", "?").replace("%%", "%");
		}
		String owner = t.cls == null ? Messages.get(DaoCodex.class, "immortal") : t.cls.title();
		return d + "\n\n" + Messages.get(DaoCodex.class, "technique_info", owner, t.cost);
	}

	private static int techniqueIcon(Technique t) {
		if (t.cls == null) return ItemSpriteSheet.MANUAL_IMMORTAL;
		switch (t.cls) {
			case DEMONIC: return ItemSpriteSheet.MANUAL_DEMONIC;
			case YAO:     return ItemSpriteSheet.MANUAL_YAO;
			default:      return ItemSpriteSheet.MANUAL_ORTHODOX;
		}
	}

	private static int artIcon(Art a) {
		switch (a) {
			case SWORD:         return ItemSpriteSheet.SWORD;
			case WEAPONRY:      return ItemSpriteSheet.SPEAR;
			case FIST:          return ItemSpriteSheet.GLOVES;
			case HIDDEN_WEAPON: return ItemSpriteSheet.THROWING_KNIFE;
			case GUARD:         return ItemSpriteSheet.ROUND_SHIELD;
			case MOVEMENT:      return ItemSpriteSheet.ARTIFACT_BOOTS;
			case SPELL:         return ItemSpriteSheet.WAND_MAGIC_MISSILE;
			case TALISMAN:      return ItemSpriteSheet.TALISMANS;
			case FORMATION:     return ItemSpriteSheet.FORMATION_DISKS;
			case ALCHEMY:       return ItemSpriteSheet.SPIRIT_PILL;
			case BEAST:         return ItemSpriteSheet.MEAT;
			default:            return ItemSpriteSheet.ARTIFACT_CHALICE1;
		}
	}

	// ---- storage, in the journal file ----

	private static final String SEEN = "xianxia_dao_codex";

	public static void store(Bundle bundle) {
		bundle.put(SEEN, seen.toArray(new String[0]));
		dirty = false;
	}

	public static void restore(Bundle bundle) {
		if (bundle.contains(SEEN)) {
			for (String k : bundle.getStringArray(SEEN)) seen.add(k);
		}
	}
}
