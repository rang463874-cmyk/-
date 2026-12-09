package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.SpiritRoot.Element;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

/** The owner's effect sheet (0.21.4) for the hero: spell bolts that fly from the hero, impacts on the cells they hit
 *  (by element: wood/wind, fire, earth, metal/thunder/neutral, water/ice), the sword qi slash, and slashes on melee
 *  hits (a ring slash on a killing blow). Pictures point right; impacts burst upward. Without a GameScene the bolt's
 *  callback runs at once and nothing is drawn (headless tests). */
public class HeroFx {

	private static final float SPEED = 220f; //world px per second, about MagicMissile's

	public static String kind(Element e) {
		if (e == null) return "metal";
		switch (e) {
			case WOOD: case WIND: return "wood";
			case FIRE: return "fire";
			case EARTH: return "earth";
			case WATER: case ICE: return "water";
			default: return "metal";
		}
	}

	private static String spell(Element e, int i) {
		return "effects/xianxia_spell_" + kind(e) + "_" + i + ".png";
	}

	private static boolean on() {
		return ShatteredPixelDungeon.scene() instanceof GameScene && Dungeon.level != null;
	}

	/** a spell bolt from the char to the cell, then the callback */
	public static void bolt(Element e, Char from, int cell, boolean longTrail, Callback cb) {
		fly(from, cell, spell(e, longTrail ? 1 : 0), longTrail ? 26f : 18f, cb);
	}

	/** the sword qi: the straight slash flies */
	public static void swordQi(Char from, int cell, Callback cb) {
		fly(from, cell, "effects/xianxia_slash_line.png", 30f, cb);
	}

	private static void fly(Char from, int cell, String asset, float length, Callback cb) {
		if (!on() || from.sprite == null || from.sprite.parent == null) { cb.call(); return; }
		PointF a = from.sprite.center();
		PointF b = DungeonTilemap.tileCenterToWorld(cell);
		from.sprite.parent.add(new Missile(asset, length, a, b, cb));
	}

	/** an impact on each visible cell; big for the centre of a blast */
	public static void impact(Element e, int cell, boolean big) {
		if (!on() || cell < 0 || cell >= Dungeon.level.length() || !Dungeon.level.heroFOV[cell]) return;
		GameScene.effect(new Burst(spell(e, big ? 3 : 2), big ? 30f : 18f, cell));
	}

	public static void impacts(Element e, Iterable<Integer> cells, int centre) {
		for (int c : cells) impact(e, c, c == centre);
	}

	/** a melee hit: a slash across the target in the blow's direction, a ring slash when it kills */
	public static void slash(Char hero, Char enemy, boolean kill) {
		if (!on() || enemy.sprite == null || !Dungeon.level.heroFOV[enemy.pos]) return;
		PointF a = DungeonTilemap.tileCenterToWorld(hero.pos);
		PointF b = DungeonTilemap.tileCenterToWorld(enemy.pos);
		float ang = (float) Math.toDegrees(Math.atan2(b.y - a.y, b.x - a.x));
		GameScene.effect(new Slash(kill, b, ang));
	}

	private static class Missile extends Image {
		private final PointF from, to;
		private final float time;
		private float t;
		private Callback cb;

		Missile(String asset, float length, PointF from, PointF to, Callback cb) {
			super(asset);
			this.from = from;
			this.to = to;
			this.cb = cb;
			float s = length / width;
			scale.set(s);
			origin.set(width * 0.75f, height / 2f); //the head leads
			angle = (float) Math.toDegrees(Math.atan2(to.y - from.y, to.x - from.x));
			time = Math.max(0.05f, (float) Math.hypot(to.x - from.x, to.y - from.y) / SPEED);
			place(0);
		}

		private void place(float p) {
			x = from.x + (to.x - from.x) * p - origin.x;
			y = from.y + (to.y - from.y) * p - origin.y;
		}

		@Override
		public void update() {
			super.update();
			t += Game.elapsed;
			if (t >= time) {
				killAndErase();
				Callback c = cb;
				cb = null;
				if (c != null) c.call();
				return;
			}
			place(t / time);
		}
	}

	private static class Burst extends Image {
		private static final float LIFE = 0.5f;
		private final float base;
		private float left = LIFE;

		Burst(String asset, float size, int cell) {
			super(asset);
			base = size / Math.max(width, height);
			origin.set(width / 2f, height); //bursts rise from the bottom
			PointF c = DungeonTilemap.tileCenterToWorld(cell);
			x = c.x - width / 2f + Random.Float(-1.5f, 1.5f);
			y = c.y + 6f - height;
			scale.set(base * 0.6f);
		}

		@Override
		public void update() {
			super.update();
			left -= Game.elapsed;
			if (left <= 0) { killAndErase(); return; }
			float p = 1f - left / LIFE;
			scale.set(base * (p < 0.3f ? 0.6f + 0.4f * p / 0.3f : 1f));
			alpha(p < 0.4f ? 1f : 1f - (p - 0.4f) / 0.6f);
		}
	}

	private static class Slash extends Image {
		private final float life;
		private final float base, dx, dy;
		private final PointF at;
		private final boolean ring;
		private float left;

		Slash(boolean ring, PointF at, float ang) {
			super(ring ? "effects/xianxia_slash_ring.png" : "effects/xianxia_slash_line.png");
			this.ring = ring;
			this.at = at;
			life = left = ring ? 0.4f : 0.28f;
			base = (ring ? 26f : 24f) / width;
			origin.set(width / 2f, height / 2f);
			angle = ring ? Random.Float(360f) : ang + Random.Float(-25f, 25f);
			double r = Math.toRadians(ang);
			dx = (float) Math.cos(r) * 6f;
			dy = (float) Math.sin(r) * 6f;
			scale.set(base);
			place(0);
		}

		private void place(float p) {
			float m = ring ? 0 : p - 0.5f;
			x = at.x + dx * m - origin.x;
			y = at.y + dy * m - origin.y;
		}

		@Override
		public void update() {
			super.update();
			left -= Game.elapsed;
			if (left <= 0) { killAndErase(); return; }
			float p = 1f - left / life;
			place(p);
			if (ring) {
				angle += 540f * Game.elapsed;
				scale.set(base * (0.8f + 0.3f * p));
			}
			alpha(p < 0.5f ? 1f : 1f - (p - 0.5f) / 0.5f);
		}
	}

}
