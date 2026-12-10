/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.LeafParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.SpiritHerb;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;

/**
 * Xianxia 0.22 (owner, Dec 10 2026): 영식, growing spirit herbs. The planting spells (Spell.Form.PLANT, by realm)
 * put spirit seedlings (Garden) on open ground; they ripen into spirit herbs (SpiritHerb) after a while. The herbalism
 * art (Art.HERBALISM) makes them grow faster and yield more, its trial is a harvest, its rank effects live here.
 */
public class Herbalism {

	public static final int BASE_TURNS = 80;
	public static final int WILD_EVERY = 250;

	private static boolean has(Hero h, int rank) {
		return ArtPerks.has(h, Art.HERBALISM, rank);
	}

	private static float power(Hero h) {
		return h == null || !h.heroClass.isXianxia() ? 0 : ArtsBook.get(h).power(Art.HERBALISM);
	}

	/** turns until a seedling of this spell ripens */
	public static int growTurns(Hero h, Spell s) {
		float t = BASE_TURNS / (1f + 0.06f * power(h));
		if (has(h, 1)) t *= 0.75f;
		if (s != null && s.effect == Spell.Effect.GROWTH) t *= 0.6f;
		if (s != null && s.effect == Spell.Effect.BLOOM) t *= 0.4f;
		return Math.max(3, Math.round(t));
	}

	/** the herbs' quality: the spell's grade, one better at the last rank */
	public static int quality(Hero h, Spell s) {
		int q = s == null ? 0 : s.grade;
		if (has(h, 8)) q++;
		return Math.min(Garden.MAX_Q, q);
	}

	public static String qualityName(int q) {
		return Gongfa.gradeName(Math.min(Gongfa.MAX_GRADE, q));
	}

	/** 4th rank: planting costs less */
	public static int spellCost(Hero h, int cost) {
		return has(h, 4) ? Math.max(1, Math.round(cost * 0.7f)) : cost;
	}

	public static int cooldown(Hero h, int cd) {
		return has(h, 4) ? cd / 2 : cd;
	}

	// ---- planting ----

	public static Garden garden() {
		Blob b = Dungeon.level.blobs.get(Garden.class);
		return b instanceof Garden ? (Garden) b : null;
	}

	private static boolean soil(int c) {
		if (c < 0 || c >= Dungeon.level.length()) return false;
		if (!Dungeon.level.passable[c] || Dungeon.level.solid[c] || Dungeon.level.pit[c]) return false;
		if (Dungeon.level.getTransition(c) != null || Dungeon.level.heaps.get(c) != null) return false;
		int t = Dungeon.level.map[c];
		if (t == Terrain.DOOR || t == Terrain.OPEN_DOOR || t == Terrain.WATER) return false;
		Garden g = garden();
		return g == null || g.cur == null || g.cur[c] == 0;
	}

	private static ArrayList<Integer> area(int center, int r) {
		ArrayList<Integer> cells = new ArrayList<>();
		int w = Dungeon.level.width();
		int cx = center % w, cy = center / w;
		for (int y = cy - r; y <= cy + r; y++) {
			for (int x = cx - r; x <= cx + r; x++) {
				if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height()) continue;
				int c = x + y * w;
				if (Dungeon.level.distance(center, c) <= r) cells.add(c);
			}
		}
		return cells;
	}

	public static boolean canPlant(Hero h, Spell s, int cell) {
		if (s.effect != Spell.Effect.PLANT && hasSeedlings(cell, s.size + 1)) return true;
		for (int c : area(cell, s.size)) if (soil(c)) return true;
		return false;
	}

	private static boolean hasSeedlings(int cell, int r) {
		Garden g = garden();
		if (g == null || g.volume <= 0) return false;
		for (int c : area(cell, r)) if (g.cur[c] > 0) return true;
		return false;
	}

	/** Spell.cast for Form.PLANT */
	public static void cast(Hero h, Spell s, int cell) {
		Garden g = garden();
		int touched = 0;
		if (g != null && g.volume > 0) {
			for (int c : area(cell, s.size + (s.effect == Spell.Effect.GROWTH ? 1 : 0))) {
				if (g.cur[c] <= 0) continue;
				if (s.effect == Spell.Effect.GROWTH) { g.hasten(c); touched++; }
				else if (s.effect == Spell.Effect.BLOOM) { g.ripenNow(c); touched++; }
			}
		}
		ArrayList<Integer> free = new ArrayList<>();
		for (int c : area(cell, s.size)) if (soil(c)) free.add(c);
		Collections.shuffle(free, new java.util.Random(Random.Long()));
		//grass first, the tile aimed at before all
		ArrayList<Integer> order = new ArrayList<>();
		if (free.remove((Integer) cell)) order.add(cell);
		for (int c : free) {
			int t = Dungeon.level.map[c];
			if (t == Terrain.GRASS || t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS) order.add(c);
		}
		for (int c : free) if (!order.contains(c)) order.add(c);
		int n = Math.min(order.size(), Math.round(s.power));
		int turns = growTurns(h, s), q = quality(h, s);
		for (int i = 0; i < n; i++) plant(order.get(i), turns, q);
		XianxiaHooks.train(Art.HERBALISM, 1f + 0.1f * (n + touched));
		GLog.p(Messages.get(Herbalism.class, "planted", n, turns));
	}

	public static void plant(int cell, int turns, int q) {
		Garden g = Blob.seed(cell, Math.max(1, turns) * Garden.STEP + q, Garden.class);
		//a new blob must join the actors, or it never grows (0.22.1 fix); adding one twice is ignored
		GameScene.add(g);
		if (Dungeon.level.map[cell] == Terrain.EMPTY || Dungeon.level.map[cell] == Terrain.EMBERS) {
			com.shatteredpixel.shatteredpixeldungeon.levels.Level.set(cell, Terrain.GRASS);
			if (ShatteredPixelDungeon.scene() instanceof GameScene) GameScene.updateMap(cell);
		}
		if (ShatteredPixelDungeon.scene() instanceof GameScene && Dungeon.level.heroFOV[cell]) {
			CellEmitter.get(cell).burst(LeafParticle.GENERAL, 6);
		}
	}

	// ---- the harvest ----

	/** a seedling ripened (actor thread) */
	static void onRipe(int cell, int q) {
		Hero h = Dungeon.hero;
		int n = 1;
		if (has(h, 8)) n++;
		float extra = 0.03f * power(h) + (has(h, 2) ? 0.25f : 0f);
		if (Random.Float() < extra) n++;
		for (int i = 0; i < n; i++) XianxiaHooks.dropAt(SpiritHerb.randomHerb(q), cell);
		if (has(h, 6) && Random.Float() < 0.3f) XianxiaHooks.dropAt(Generator.randomUsingDefaults(Generator.Category.SEED), cell);
		boolean scene = ShatteredPixelDungeon.scene() instanceof GameScene;
		if (scene && Dungeon.level.heroFOV[cell]) CellEmitter.get(cell).burst(Speck.factory(Speck.LIGHT), 4);
		if (h == null || !h.isAlive() || !h.heroClass.isXianxia()) return;
		if (has(h, 3)) {
			Qi.get(h).gain(3 + Realm.of(h.lvl).ordinal());
			if (scene && h.sprite != null) h.sprite.showStatus(CharSprite.POSITIVE, Messages.get(Herbalism.class, "qi"));
		}
		XianxiaHooks.train(Art.HERBALISM, 0.5f);
		ArtsBook.get(h).onHarvest();
		if (Dungeon.level.heroFOV[cell]) GLog.p(Messages.get(Herbalism.class, "ripe"));
	}

	/** 5th rank: herbs nourish the eater */
	public static void onHerbEaten(Hero h) {
		if (has(h, 5)) {
			int heal = Math.min(h.HT - h.HP, Math.round(h.HT * 0.15f));
			if (heal > 0) {
				h.HP += heal;
				if (h.sprite != null) h.sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
			}
		}
	}

	private static int wildTimer = 0;

	/** 7th rank: wild seedlings sprout near the hero on normal floors (XianxiaHooks.tick) */
	public static void tick(Hero h) {
		if (!has(h, 7) || Dungeon.level == null || !(Dungeon.level instanceof RegularLevel) || Dungeon.branch != 0) return;
		if (++wildTimer < WILD_EVERY) return;
		wildTimer = 0;
		ArrayList<Integer> spots = new ArrayList<>();
		for (int c : area(h.pos, 4)) {
			if (c == h.pos || !soil(c)) continue;
			int t = Dungeon.level.map[c];
			if (t == Terrain.GRASS || t == Terrain.HIGH_GRASS || t == Terrain.FURROWED_GRASS) spots.add(c);
		}
		if (spots.isEmpty()) return;
		plant(Random.element(spots), growTurns(h, null), quality(h, Spell.SOW_SPIRIT));
		GLog.p(Messages.get(Herbalism.class, "wild"));
	}

	/**
	 * 영초 새싹: one seedling per cell; the value is turns left x STEP + the herb quality. Each turn takes a STEP off;
	 * a seedling on its last turn ripens into a spirit herb on its tile.
	 */
	public static class Garden extends Blob {

		public static final int STEP = 8;
		public static final int MAX_Q = STEP - 1;

		{
			alwaysVisible = true;
		}

		@Override
		protected void evolve() {
			int w = Dungeon.level.width();
			for (int i = area.left; i < area.right; i++) {
				for (int j = area.top; j < area.bottom; j++) {
					int cell = i + j * w;
					int v = cur[cell];
					if (v >= 2 * STEP) {
						off[cell] = v - STEP;
						volume += off[cell];
					} else {
						off[cell] = 0;
						if (v > 0) onRipe(cell, v % STEP);
					}
				}
			}
		}

		/** the spirit rain: half the time left */
		void hasten(int cell) {
			int v = cur[cell];
			int turns = v / STEP, q = v % STEP;
			int nv = Math.max(1, turns / 2) * STEP + q;
			volume += nv - v;
			cur[cell] = nv;
		}

		/** blooming: ripens on the next turn */
		void ripenNow(int cell) {
			int v = cur[cell];
			int nv = STEP + v % STEP;
			volume += nv - v;
			cur[cell] = nv;
		}

		public int turnsLeft(int cell) {
			return cur == null || cur[cell] <= 0 ? 0 : cur[cell] / STEP;
		}

		@Override
		public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(LeafParticle.GENERAL, 0.9f);
		}

		@Override
		public String tileDesc() {
			return Messages.get(this, "desc");
		}

		/** WndInfoCell: with the turns left */
		public String tileDesc(int cell) {
			return Messages.get(this, "desc_turns", turnsLeft(cell));
		}
	}
}
