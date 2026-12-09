package com.shatteredpixel.shatteredpixeldungeon.xianxia.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * 0.20: forging a treasure (법보 제련) in the alchemy pot: a forge material and a core.
 * The core picks the kind: a spirit pill (or a lower boss's material) = a battle treasure, a spirit herb = an alchemy aid,
 * a talisman = a talisman aid, a formation disk = a formation aid, a second forge material = a forge aid.
 * The grade comes from the forge material (its grade, +1 refined, +1 for two forge materials), a boss material's floor,
 * and the upper realm (+1 per grade the floor gives past 5); never more than one grade above what the floor gives.
 */
public class TreasureForge extends Recipe {

	public static final int BATTLE = 0;

	private static final Class<?>[] BOSS_MATERIALS = {BossLoot.RotLotus.class, BossLoot.CloudHerb.class, BossLoot.StoneHeart.class,
			BossLoot.SoulFlower.class, BossLoot.CalamityFruit.class};

	static int bossTier(Item i) {
		for (int t = 0; t < BOSS_MATERIALS.length; t++) if (i.getClass() == BOSS_MATERIALS[t]) return t + 1;
		return 0;
	}

	/** the kind the core makes, or -1 if it isn't a core */
	static int kindOf(Item core) {
		if (core instanceof SpiritPill || bossTier(core) > 0) return BATTLE;
		if (core instanceof SpiritHerb) return Treasure.ALCHEMY;
		if (core instanceof Talisman) return Treasure.TALISMAN;
		if (core instanceof FormationDisk) return Treasure.FORMATION;
		if (core instanceof MonsterLoot.ForgeMaterial) return Treasure.FORGE;
		return -1;
	}

	private static int forgeTier(MonsterLoot.ForgeMaterial f) {
		return f.grade() + (f.refined() ? 1 : 0);
	}

	/** [forge material, core] or null */
	private static Item[] split(ArrayList<Item> in) {
		if (in == null || in.size() != 2) return null;
		Item a = in.get(0), b = in.get(1);
		if (a.quantity() < 1 || b.quantity() < 1 || a.cursed || b.cursed) return null;
		if (!(a instanceof MonsterLoot.ForgeMaterial)) { Item t = a; a = b; b = t; }
		if (!(a instanceof MonsterLoot.ForgeMaterial)) return null;
		if (kindOf(b) < 0) return null;
		return new Item[]{a, b};
	}

	public static int tierOf(ArrayList<Item> in, int depth) {
		Item[] s = split(in);
		if (s == null) return 0;
		MonsterLoot.ForgeMaterial f = (MonsterLoot.ForgeMaterial) s[0];
		int t = forgeTier(f);
		if (s[1] instanceof MonsterLoot.ForgeMaterial) t = Math.max(t, forgeTier((MonsterLoot.ForgeMaterial) s[1])) + 1;
		t = Math.max(t, bossTier(s[1]));
		int floorTop = Treasure.maxTier(Math.max(1, depth));
		t += Math.max(0, floorTop - 5);
		return Math.max(1, Math.min(9, Math.min(t, floorTop + 1)));
	}

	public static int kindOf(ArrayList<Item> in) {
		Item[] s = split(in);
		return s == null ? -1 : kindOf(s[1]);
	}

	/** the treasures of that grade and kind */
	public static ArrayList<Class<?>> pool(int tier, int kind) {
		ArrayList<Class<?>> out = new ArrayList<>();
		for (Class<?> c : Treasure.ofTier(tier)) {
			try {
				Treasure t = (Treasure) c.newInstance();
				if (t.aid == kind) out.add(c);
			} catch (Exception ignored) { }
		}
		return out;
	}

	@Override
	public boolean testIngredients(ArrayList<Item> ingredients) {
		return split(ingredients) != null;
	}

	@Override
	public int cost(ArrayList<Item> ingredients) {
		return 3 + 2 * Math.max(1, tierOf(ingredients, Dungeon.depth));
	}

	@Override
	public Item brew(ArrayList<Item> ingredients) {
		if (!testIngredients(ingredients)) return null;
		int tier = tierOf(ingredients, Dungeon.depth);
		int kind = kindOf(ingredients);
		for (Item i : ingredients) i.quantity(i.quantity() - 1);
		ArrayList<Class<?>> pool = pool(tier, kind);
		Treasure out;
		try {
			out = (Treasure) Random.element(pool).newInstance();
		} catch (Exception e) {
			out = new Treasure.QinggangSword();
		}
		out.cursed = false;
		out.cursedKnown = true;
		Hero h = Dungeon.hero;
		if (h != null) {
			Treasure.onCraft(h, Treasure.FORGE);
		}
		return out;
	}

	@Override
	public Item sampleOutput(ArrayList<Item> ingredients) {
		return new Sample(tierOf(ingredients, Dungeon.depth), kindOf(ingredients));
	}

	/** what the pot and the guide show: "a 1st-grade battle treasure (random)" */
	public static class Sample extends Item {
		public int tier, kind;

		public Sample() { this(1, BATTLE); }

		public Sample(int tier, int kind) {
			this.tier = Math.max(1, tier);
			this.kind = Math.max(0, kind);
			ArrayList<Class<?>> pool = pool(this.tier, this.kind);
			image = com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet.TREASURES;
			try {
				if (!pool.isEmpty()) image = ((Treasure) pool.get(0).newInstance()).image();
			} catch (Exception ignored) { }
		}

		@Override public boolean isIdentified() { return true; }
		@Override public boolean isUpgradable() { return false; }

		@Override
		public String name() {
			return Messages.get(TreasureForge.class, "sample", Messages.get(TreasureForge.class, "grade_" + tier),
					Messages.get(TreasureForge.class, "kind_" + kind));
		}

		@Override
		public String desc() {
			StringBuilder names = new StringBuilder();
			for (Class<?> c : pool(tier, kind)) {
				try {
					if (names.length() > 0) names.append(", ");
					names.append(((Item) c.newInstance()).name());
				} catch (Exception ignored) { }
			}
			return Messages.get(TreasureForge.class, "sample_desc", names.toString());
		}

		@Override
		public String info() { return desc(); }

		@Override
		public ItemSprite.Glowing glowing() { return new ItemSprite.Glowing(0xFFDD88, 2f); }
	}
}
