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
				for (Recipe r : all) if (of(r, Elixir.class) && !(r instanceof MonsterLoot.MaterialRecipe)) out.add(new QuickRecipe((Recipe.SimpleRecipe) r));
				out.add(null);
				out.add(null);
				for (Recipe r : all) if (of(r, Elixir.class) && r instanceof MonsterLoot.MaterialRecipe) out.add(new QuickRecipe((Recipe.SimpleRecipe) r));
				return out;
			}
			case 1:
				for (int g = 0; g <= 2; g++) {
					if (g > 0) { out.add(null); out.add(null); }
					for (Recipe r : all) if (of(r, Talisman.class) && grade(r) == g) out.add(new QuickRecipe((Recipe.SimpleRecipe) r));
				}
				return out;
			case 2:
				for (int g = 0; g <= 2; g++) {
					if (g > 0) { out.add(null); out.add(null); }
					for (Recipe r : all) if (of(r, FormationDisk.class) && grade(r) == g) out.add(new QuickRecipe((Recipe.SimpleRecipe) r));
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

	private static int grade(Recipe r) {
		try {
			Item i = (Item) ((Elixir.PillRecipe) r).out().newInstance();
			if (i instanceof Talisman) return ((Talisman) i).grade();
			if (i instanceof FormationDisk) return ((FormationDisk) i).tier();
		} catch (Exception ignored) { }
		return 0;
	}
}
