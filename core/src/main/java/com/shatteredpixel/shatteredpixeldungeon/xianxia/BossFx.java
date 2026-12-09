package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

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
