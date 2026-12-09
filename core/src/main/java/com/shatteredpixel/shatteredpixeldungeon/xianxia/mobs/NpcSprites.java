/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.TextureFilm;

/**
 * Xianxia 0.21.2: the owner's pictures of the faction shopkeepers (sprites/xianxia_*.png by
 * tools/xianxiaart/make_npc_sprites.py: one row of 6 frames, idle, idle breathing, attack wind-up, attack, die x2),
 * drawn scaled down to a height in game pixels (the art is finer than vanilla sprites).
 */
public class NpcSprites {

	public static final int FRAMES = 6;

	public static abstract class ArtSprite extends MobSprite {

		protected abstract String asset();

		/** drawn height in game pixels (vanilla heroes are 15) */
		protected abstract float drawHeight();

		public ArtSprite() {
			super();
			texture(asset());
			SmartTexture tx = TextureCache.get(asset());
			int fw = tx.width / FRAMES, fh = tx.height;
			TextureFilm frames = new TextureFilm(texture, fw, fh);

			idle = new Animation(2, true);
			idle.frames(frames, 0, 0, 0, 1, 1);
			run = new Animation(8, true);
			run.frames(frames, 0, 1);
			attack = new Animation(12, false);
			attack.frames(frames, 2, 3, 3, 0);
			zap = attack.clone();
			die = new Animation(8, false);
			die.frames(frames, 4, 5);
			play(idle);

			float s = drawHeight() / fh;
			scale.set(s);
			shadowWidth = 1.2f * 12f / (fw * s);
		}
	}

	/** 만보루 집사 */
	public static class OrthodoxMerchant extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_orthodox_merchant.png"; }
		@Override protected float drawHeight() { return 16f; }
	}

	/** 암시장 귀면상인 */
	public static class DemonicMerchant extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_demonic_merchant.png"; }
		@Override protected float drawHeight() { return 17f; }
	}

	/** 만요 상회 대장 */
	public static class YaoMerchant extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_yao_merchant.png"; }
		@Override protected float drawHeight() { return 16f; }
	}

	/** 만요 상회 대장, beast form: tinted by the element of its claws */
	public static class YaoBeast extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_yao_beast.png"; }
		@Override protected float drawHeight() { return 22f; }

		@Override
		public void link(Char ch) {
			super.link(ch);
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			if (ch instanceof FactionMobs.YaoChief) {
				int c = ((FactionMobs.YaoChief) ch).elementColor();
				if (c != 0) tint(c, 0.3f);
			}
		}
	}
}
