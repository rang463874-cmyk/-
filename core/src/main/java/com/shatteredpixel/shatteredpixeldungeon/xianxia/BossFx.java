package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

/** The owner's attack effect pictures for the lower bosses (tiers 1..5 = floors 5/10/15/20/25): drawn on every struck
 *  cell the hero can see, growing a little and fading out; the vortexes and the orb spin, the lance points from the
 *  boss toward the cell. Skipped without a GameScene (headless tests). */
public class BossFx {

	private static final String[] ASSETS = {
			"effects/xianxia_boss_fx_1.png",
			"effects/xianxia_boss_fx_2.png",
			"effects/xianxia_boss_fx_3.png",
			"effects/xianxia_boss_fx_4.png",
			"effects/xianxia_boss_fx_5.png"
	};
	/** drawn size in tiles (16 px) for each picture's larger side */
	private static final float[] SIZE = {1.3f, 1.25f, 1.4f, 1.6f, 1.45f};
	/** degrees per second; 0 = no spin */
	private static final float[] SPIN = {-360f, 180f, 0f, -300f, 260f};
	private static final float LIFE = 0.55f;

	public static void play(int tier, int from, int[] cells) {
		if (cells == null || tier < 1 || tier > ASSETS.length) return;
		if (!(ShatteredPixelDungeon.scene() instanceof GameScene) || Dungeon.level == null) return;
		for (int c : cells) {
			if (c < 0 || c >= Dungeon.level.length() || !Dungeon.level.heroFOV[c]) continue;
			GameScene.effect(new Shot(tier - 1, from, c));
		}
	}

	/** 0.24.4 (owner): the tier's picture stretched into straight lasers instead of one picture per cell. Struck cells
	 *  in a straight row or column (two or more side by side) become one beam along that run, starting at the end
	 *  nearer the boss (only with joinRuns); any other cell gets a beam from the boss to it. Drawn when the hero sees a
	 *  cell of the beam. */
	public static void beams(int tier, int from, int[] cells, boolean joinRuns) {
		if (cells == null || tier != 3) return; //only the iron puppet's lance has a laser strip so far
		if (!(ShatteredPixelDungeon.scene() instanceof GameScene) || Dungeon.level == null) return;
		int w = Dungeon.level.width();
		HashSet<Integer> set = new HashSet<>();
		for (int c : cells) if (c >= 0 && c < Dungeon.level.length()) set.add(c);
		HashSet<Integer> inRun = new HashSet<>();
		ArrayList<int[]> runs = new ArrayList<>();
		for (int c : joinRuns ? set : new HashSet<Integer>()) {
			//a run starts where the cell before it is not struck
			if (!set.contains(c - 1) || (c - 1) / w != c / w) {
				int e = c;
				while (set.contains(e + 1) && (e + 1) / w == c / w) e++;
				if (e > c) runs.add(new int[]{c, e, 1});
			}
			if (!set.contains(c - w)) {
				int e = c;
				while (set.contains(e + w)) e += w;
				if (e > c) runs.add(new int[]{c, e, w});
			}
		}
		for (int[] r : runs) {
			boolean seen = false;
			for (int c = r[0]; c <= r[1]; c += r[2]) {
				inRun.add(c);
				seen |= Dungeon.level.heroFOV[c];
			}
			if (!seen) continue;
			int a = r[0], b = r[1];
			if (from >= 0 && Dungeon.level.trueDistance(from, b) < Dungeon.level.trueDistance(from, a)) { a = r[1]; b = r[0]; }
			PointF pa = DungeonTilemap.tileCenterToWorld(a), pb = DungeonTilemap.tileCenterToWorld(b);
			float dx = pb.x - pa.x, dy = pb.y - pa.y, len = (float) Math.hypot(dx, dy);
			//half a tile past both ends, so the beam covers the end cells
			pa.offset(-dx / len * 8f, -dy / len * 8f);
			pb.offset(dx / len * 8f, dy / len * 8f);
			Beam.shoot(tier - 1, pa, pb);
		}
		if (from < 0) return;
		PointF f = DungeonTilemap.tileCenterToWorld(from);
		for (int c : set) {
			if (inRun.contains(c) || c == from) continue;
			if (!Dungeon.level.heroFOV[c] && !Dungeon.level.heroFOV[from]) continue;
			PointF t = DungeonTilemap.tileCenterToWorld(c);
			float dx = t.x - f.x, dy = t.y - f.y, len = (float) Math.hypot(dx, dy);
			t.offset(dx / len * 8f, dy / len * 8f);
			Beam.shoot(tier - 1, f, t);
		}
	}

	/** one piece of a laser: the strip's start cap, its stretched middle or its tip, all turned the same way */
	private static class Beam extends Image {
		private static final float BEAM_LIFE = 0.5f;
		private final float sx;
		private float left = BEAM_LIFE;

		/** where the lance strip is cut: the burst before CAP_END, one clean shaft column (SHAFT) stretched, the tip after */
		private static final int CAP_END = 11, SHAFT = 16;

		/** the strip is cut in three: the start burst and the tip keep their length, the shaft column stretches */
		static void shoot(int kind, PointF a, PointF b) {
			String asset = "effects/xianxia_boss_fx_" + (kind + 1) + "_beam.png";
			float len = (float) Math.hypot(b.x - a.x, b.y - a.y);
			if (len < 1f) return;
			float ang = (float) Math.toDegrees(Math.atan2(b.y - a.y, b.x - a.x));
			float cos = (b.x - a.x) / len, sin = (b.y - a.y) / len;
			SmartTexture tx = TextureCache.get(asset);
			int tw = tx.width, th = tx.height;
			int cap = CAP_END, tip = tw - SHAFT - 1;
			float scale = Math.min(1f, len / (cap + tip + 1f)); //very short beams shrink as a whole
			float capLen = cap * scale, tipLen = tip * scale;
			float midLen = Math.max(0f, len - capLen - tipLen);
			float[][] parts = {{0, cap, scale, 0}, {SHAFT, 1, midLen, capLen}, {SHAFT + 1, tip, scale, capLen + midLen}};
			for (float[] p : parts) {
				if (p[2] <= 0) continue;
				Beam piece = new Beam(asset, p[2]);
				piece.frame((int) p[0], 0, (int) p[1], th);
				piece.origin.set(0, th / 2f);
				piece.x = a.x + cos * p[3] - piece.origin.x;
				piece.y = a.y + sin * p[3] - piece.origin.y;
				piece.angle = ang;
				piece.scale.set(p[2], 0.4f);
				GameScene.effect(piece);
			}
		}

		Beam(String asset, float sx) {
			super(asset);
			this.sx = sx;
		}

		@Override
		public void update() {
			super.update();
			left -= Game.elapsed;
			if (left <= 0) { killAndErase(); return; }
			float p = 1f - left / BEAM_LIFE;
			//flashes out to full width, then thins and fades
			scale.set(sx, p < 0.2f ? 0.4f + 3.5f * p : 1.1f - 0.5f * (p - 0.2f));
			alpha(p < 0.3f ? 1f : 1f - (p - 0.3f) / 0.7f);
		}
	}

	private static class Shot extends Image {
		private final int kind;
		private final float base;
		private float left = LIFE;

		Shot(int kind, int from, int cell) {
			super(ASSETS[kind]);
			this.kind = kind;
			base = SIZE[kind] * 16f / Math.max(width, height);
			origin.set(width / 2f, height / 2f);
			PointF c = DungeonTilemap.tileCenterToWorld(cell);
			x = c.x - width / 2f;
			y = c.y - height / 2f;
			scale.set(base * 0.8f);
			if (SPIN[kind] != 0) angle = Random.Float(360f);
			else if (from >= 0 && from != cell) {
				//the picture points up-right (-45 degrees on screen)
				PointF f = DungeonTilemap.tileCenterToWorld(from);
				angle = (float) Math.toDegrees(Math.atan2(c.y - f.y, c.x - f.x)) + 45f;
			}
		}

		@Override
		public void update() {
			super.update();
			left -= Game.elapsed;
			if (left <= 0) { killAndErase(); return; }
			float p = 1f - left / LIFE;
			scale.set(base * (0.8f + 0.35f * p));
			alpha(p < 0.25f ? 1f : 1f - (p - 0.25f) / 0.75f);
			angle += SPIN[kind] * Game.elapsed;
		}
	}
}
