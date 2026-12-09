package com.shatteredpixel.shatteredpixeldungeon.xianxia.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.journal.Document;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickRecipe;

import java.util.ArrayList;
import java.util.Arrays;

/** 0.20: the alchemy guide's four xianxia pages (단약, 부적, 진법, 법보) and the recipe books that unlock them */
public class RecipeGuide {

	/** page names in the alchemy guide, after the nine vanilla pages */
	public static final String[] PAGES = {"Xianxia_Pills", "Xianxia_Talismans", "Xianxia_Formations", "Xianxia_Treasures"};
	public static final int FIRST_IDX = 9;
	/** the floor each recipe book turns up on while its page is missing */
	public static final int[] BOOK_DEPTH = {2, 4, 7, 11};

	public static int[] icons() {
		return new int[]{ItemSpriteSheet.XIANXIA_PILLS, ItemSpriteSheet.TALISMANS, ItemSpriteSheet.FORMATION_DISKS,
				ItemSpriteSheet.TREASURES};
	}

	/** RegularLevel creation: a recipe book on its floor while the page isn't found */
	public static void onCreateItems(com.shatteredpixel.shatteredpixeldungeon.levels.Level level) {
		if (Dungeon.branch != 0) return;
		for (int i = 0; i < PAGES.length; i++) {
			if (Dungeon.depth == BOOK_DEPTH[i] && !Document.ALCHEMY_GUIDE.isPageFound(PAGES[i])) {
				RecipeBook b = new RecipeBook();
				b.page(PAGES[i]);
				level.addItemToSpawn(b);
			}
		}
	}

	// ===== 0.21: secret recipes (비전 제조법), learned from recipe scrolls =====

	/** the hero's learned secret recipes (output class names) for this run */
	public static class Lore extends com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff {
		{ revivePersists = true; }
		public final java.util.HashSet<String> known = new java.util.HashSet<>();
		@Override public void storeInBundle(com.watabou.utils.Bundle b) {
			super.storeInBundle(b);
			b.put("known", known.toArray(new String[0]));
		}
		@Override public void restoreFromBundle(com.watabou.utils.Bundle b) {
			super.restoreFromBundle(b);
			known.clear();
			if (b.contains("known")) java.util.Collections.addAll(known, b.getStringArray("known"));
		}
	}

	public static Lore lore(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero h) {
		Lore l = h.buff(Lore.class);
		return l != null ? l : com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(h, Lore.class);
	}

	static boolean isSecret(Elixir.PillRecipe r) {
		if (r instanceof MonsterLoot.MaterialRecipe) return false;
		Class<? extends Item> out = r.out();
		if (Talisman.class.isAssignableFrom(out) || FormationDisk.class.isAssignableFrom(out)) return grade(r) >= 1;
		return Elixir.class.isAssignableFrom(out) && r.energy() >= 6;
	}

	/** true when the hero may brew this output: learned, or asked for by the running alchemy trial */
	public static boolean knows(Class<?> out) {
		com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero h = Dungeon.hero;
		if (h == null || out == null) return true;
		Lore l = h.buff(Lore.class);
		if (l != null && l.known.contains(out.getName())) return true;
		for (String p : com.shatteredpixel.shatteredpixeldungeon.xianxia.ArtsBook.get(h).trialPills()) if (p.equals(out.getName())) return true;
		return false;
	}

	public static boolean learn(com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero h, Class<?> out) {
		return lore(h).known.add(out.getName());
	}

	/** every secret recipe */
	public static ArrayList<Elixir.PillRecipe> secrets() {
		ArrayList<Elixir.PillRecipe> out = new ArrayList<>();
		for (Recipe r : Elixir.recipes()) if (r instanceof Elixir.PillRecipe && ((Elixir.PillRecipe) r).secret()) out.add((Elixir.PillRecipe) r);
		return out;
	}

	/** the secret recipe making this output, or null */
	public static Elixir.PillRecipe secretFor(Class<?> out) {
		for (Elixir.PillRecipe r : secrets()) if (r.out() == out) return r;
		return null;
	}

	/** kind of a recipe's output: 0 pill, 1 talisman, 2 disk */
	public static int kindOf(Class<?> out) {
		if (Talisman.class.isAssignableFrom(out)) return 1;
		if (FormationDisk.class.isAssignableFrom(out)) return 2;
		return 0;
	}

	/** a secret recipe the hero doesn't know (kind -1 = any), or null */
	public static Elixir.PillRecipe randomUnknown(int kind) {
		ArrayList<Elixir.PillRecipe> pool = new ArrayList<>();
		for (Elixir.PillRecipe r : secrets()) {
			if (kind >= 0 && kindOf(r.out()) != kind) continue;
			if (!knows(r.out())) pool.add(r);
		}
		return pool.isEmpty() ? null : pool.get(com.watabou.utils.Random.Int(pool.size()));
	}

	private static QuickRecipe entry(Recipe r) {
		QuickRecipe q = new QuickRecipe((Recipe.SimpleRecipe) r);
		if (r instanceof Elixir.PillRecipe && ((Elixir.PillRecipe) r).secret() && !knows(((Elixir.PillRecipe) r).out())) q.xianxiaLocked();
		return q;
	}

	private static boolean of(Recipe r, Class<?> kind) {
		return r instanceof Elixir.PillRecipe && kind.isAssignableFrom(((Elixir.PillRecipe) r).out());
	}

	/** the recipes of a page (null = a section break) */
	public static ArrayList<QuickRecipe> page(int idx) {
		ArrayList<QuickRecipe> out = new ArrayList<>();
		Recipe[] all = Elixir.recipes();
		switch (idx) {
			case 0: default: {
				//plain pills, then the material pills
				for (Recipe r : all) if (of(r, Elixir.class) && !(r instanceof MonsterLoot.MaterialRecipe)) out.add(entry(r));
				out.add(null);
				out.add(null);
				for (Recipe r : all) if (of(r, Elixir.class) && r instanceof MonsterLoot.MaterialRecipe) out.add(entry(r));
				return out;
			}
			case 1:
				for (int g = 0; g <= 2; g++) {
					if (g > 0) { out.add(null); out.add(null); }
					for (Recipe r : all) if (of(r, Talisman.class) && grade(r) == g) out.add(entry(r));
				}
				return out;
			case 2:
				for (int g = 0; g <= 2; g++) {
					if (g > 0) { out.add(null); out.add(null); }
					for (Recipe r : all) if (of(r, FormationDisk.class) && grade(r) == g) out.add(entry(r));
				}
				return out;
			case 3: {
				TreasureForge f = new TreasureForge();
				Item[][] samples = {
						{new MonsterLoot.SwordShard(), new SpiritPill()},
						{new MonsterLoot.FoxPearl(), new SpiritHerb.Ginseng()},
						{new MonsterLoot.FoxPearl(), new Talisman.FireT()},
						{new MonsterLoot.FoxPearl(), new FormationDisk.Killing()},
						{new MonsterLoot.IronPlate(), new MonsterLoot.SwordShard()},
						{new MonsterLoot.PhantomCrystal(), new SpiritPill()},
						{new MonsterLoot.SwordShard(), new BossLoot.CalamityFruit()},
				};
				for (Item[] s : samples) {
					ArrayList<Item> in = new ArrayList<>(Arrays.asList(s));
					out.add(new QuickRecipe(f, in, f.sampleOutput(in)));
				}
				return out;
			}
		}
	}

	static int grade(Recipe r) {
		try {
			Item i = (Item) ((Elixir.PillRecipe) r).out().newInstance();
			if (i instanceof Talisman) return ((Talisman) i).grade();
			if (i instanceof FormationDisk) return ((FormationDisk) i).tier();
		} catch (Exception ignored) { }
		return 0;
	}
}
