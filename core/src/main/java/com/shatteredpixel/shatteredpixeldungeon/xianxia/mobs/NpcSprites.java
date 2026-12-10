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
			build(asset());
		}

		/** cuts the frames of a sheet (called again by sprites that pick their sheet from the char in link) */
		protected void build(String asset) {
			texture(asset);
			SmartTexture tx = TextureCache.get(asset);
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

	//0.21.6: the owner's pictures of the five lower bosses

	/** 부패 용맥의 탕괴 */
	public static class RotMire extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_boss_rotmire.png"; }
		@Override protected float drawHeight() { return 20f; }
	}

	/** 기문 둔갑 도사 (and his illusion clones) */
	public static class Qimen extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_boss_qimen.png"; }
		@Override protected float drawHeight() { return 18f; }
	}

	/** 천공 고철 영괴 */
	public static class IronPuppet extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_boss_puppet.png"; }
		@Override protected float drawHeight() { return 22f; }
	}

	/** 만혼 혈제 */
	public static class BloodSacrifice extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_boss_blood.png"; }
		@Override protected float drawHeight() { return 20f; }
	}

	/** 겁화 천존 */
	public static class Calamity extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_boss_calamity.png"; }
		@Override protected float drawHeight() { return 22f; }
	}

	//0.21.7: the owner's pictures of the lower-realm monsters

	/** 산적 수련생 */
	public static class Bandit extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_mob_bandit.png"; }
		@Override protected float drawHeight() { return 14f; }
	}

	/** 목령 덩굴괴 */
	public static class Vine extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_mob_vine.png"; }
		@Override protected float drawHeight() { return 16f; }
	}

	/** 식기 요호 */
	public static class QiFox extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_mob_qifox.png"; }
		@Override protected float drawHeight() { return 11f; }
	}

	/** 철갑 웅괴 */
	public static class IronBear extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_mob_ironbear.png"; }
		@Override protected float drawHeight() { return 18f; }
	}

	/** 환영 술사 */
	public static class IllusionCaster extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_mob_illusion.png"; }
		@Override protected float drawHeight() { return 15f; }
	}

	/** 환영 분신: the caster, half see-through */
	public static class IllusionCopy extends IllusionCaster {
		@Override
		public void link(Char ch) {
			super.link(ch);
			alpha(0.55f);
		}

		@Override
		public void resetColor() {
			super.resetColor();
			alpha(0.55f);
		}
	}

	/** 검수 패잔병 */
	public static class SwordStraggler extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_mob_straggler.png"; }
		@Override protected float drawHeight() { return 15f; }
	}

	//0.21.8: lower-realm monsters 7..11

	/** 혈영마 */
	public static class BloodShade extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_mob_bloodshade.png"; }
		@Override protected float drawHeight() { return 15f; }
	}

	/** 혈영 유혼: the shade, smaller and fading */
	public static class BloodGhost extends BloodShade {
		@Override protected float drawHeight() { return 11f; }

		@Override
		public void link(Char ch) {
			super.link(ch);
			alpha(0.7f);
		}

		@Override
		public void resetColor() {
			super.resetColor();
			alpha(0.7f);
		}
	}

	/** 지맥 석괴 */
	public static class LeyGolem extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_mob_leygolem.png"; }
		@Override protected float drawHeight() { return 19f; }
	}

	/** 진기 (지맥 석괴의 깃발) */
	public static class LeyFlag extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_mob_leyflag.png"; }
		@Override protected float drawHeight() { return 15f; }
	}

	/** 단독 변이체 */
	public static class PillMutant extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_mob_pillmutant.png"; }
		@Override protected float drawHeight() { return 16f; }
	}

	/** 백골도인 */
	public static class Hexer extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_mob_hexer.png"; }
		@Override protected float drawHeight() { return 17f; }
	}

	/** 뇌전교 */
	public static class ThunderJiao extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_mob_thunderjiao.png"; }
		@Override protected float drawHeight() { return 18f; }
	}

	/** 천마의 화신 */
	public static class DemonAvatar extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_mob_avatar.png"; }
		@Override protected float drawHeight() { return 17f; }
	}

	/** 태고 고신의 잔재 */
	public static class AncientRemnant extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_mob_remnant.png"; }
		@Override protected float drawHeight() { return 18f; }
	}

	/** 사상 진법 수호자 (with its four orbs, so drawn larger) */
	public static class FourSymbolsGuardian extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_mob_guardian.png"; }
		@Override protected float drawHeight() { return 22f; }
	}

	/** 사상 석상: the sheet follows the statue's symbol, a sealed statue is darkened */
	public static class SymbolStatue extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_statue_dragon.png"; }
		@Override protected float drawHeight() { return 16f; }

		@Override
		public void link(Char ch) {
			if (ch instanceof LowerEvents.SymbolStatue && ((LowerEvents.SymbolStatue) ch).symbol != null) {
				build(statueAsset(((LowerEvents.SymbolStatue) ch).symbol));
			}
			super.link(ch);
			resetColor();
		}

		static String statueAsset(LowerEvents.Symbol s) {
			switch (s) {
				case TIGER: return "sprites/xianxia_statue_tiger.png";
				case BIRD: return "sprites/xianxia_statue_bird.png";
				case TORTOISE: return "sprites/xianxia_statue_tortoise.png";
				default: return "sprites/xianxia_statue_dragon.png";
			}
		}

		@Override
		public void resetColor() {
			super.resetColor();
			if (ch instanceof LowerEvents.SymbolStatue && ((LowerEvents.SymbolStatue) ch).sealed) tint(0x202020, 0.6f);
		}
	}

	/** 청명향 화로: dark until lit */
	public static class Brazier extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_brazier.png"; }
		@Override protected float drawHeight() { return 12f; }

		@Override
		public void link(Char ch) {
			super.link(ch);
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			if (ch instanceof LowerEvents.Brazier && !((LowerEvents.Brazier) ch).lit) tint(0x101018, 0.55f);
		}
	}

	/** 만독 고독의 항아리 */
	public static class GuJar extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_gu_jar.png"; }
		@Override protected float drawHeight() { return 12f; }
	}

	/** 고충 (grows a little with what it devoured, tinted lightly by its brood) / 만년 고왕 */
	public static class GuInsect extends ArtSprite {
		@Override protected String asset() { return king() ? "sprites/xianxia_gu_king.png" : "sprites/xianxia_gu_insect.png"; }
		@Override protected float drawHeight() {
			if (king()) return 14f;
			int eaten = ch instanceof LowerEvents.GuInsect ? ((LowerEvents.GuInsect) ch).eaten : 0;
			return 8f + 0.75f * Math.min(4, eaten);
		}
		private boolean king() { return ch instanceof LowerEvents.GuInsect && ((LowerEvents.GuInsect) ch).king; }

		@Override
		public void link(Char ch) {
			this.ch = ch;
			build(asset());
			super.link(ch);
			resetColor();
		}

		/** after devouring or the crowning: the sheet and size follow the insect */
		public void refresh() {
			build(asset());
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			if (ch instanceof LowerEvents.GuInsect && !king()) tint(((LowerEvents.GuInsect) ch).tintColor(), 0.25f);
		}
	}

	/** 동력탑: the metal tower as drawn, fire and thunder tinted */
	public static class PowerTower extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_power_tower.png"; }
		@Override protected float drawHeight() { return 20f; }

		@Override
		public void link(Char ch) {
			super.link(ch);
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			if (ch instanceof LowerBosses.PowerTower) {
				int k = ((LowerBosses.PowerTower) ch).kind;
				if (k == 1) tint(0xFF5020, 0.35f);
				else if (k == 2) tint(0x60A0FF, 0.35f);
			}
		}
	}

	/** 광신 수련생 (two looks) / 원혼 병사 (translucent) */
	public static class SoulPilgrim extends ArtSprite {
		@Override protected String asset() {
			if (ch instanceof LowerBosses.SoulPilgrim) {
				if (((LowerBosses.SoulPilgrim) ch).kind == 1) return "sprites/xianxia_ghost_soldier.png";
				if (ch.id() % 2 == 1) return "sprites/xianxia_pilgrim_b.png";
			}
			return "sprites/xianxia_pilgrim_a.png";
		}
		@Override protected float drawHeight() { return ghost() ? 13f : 14f; }
		private boolean ghost() { return ch instanceof LowerBosses.SoulPilgrim && ((LowerBosses.SoulPilgrim) ch).kind == 1; }

		@Override
		public void link(Char ch) {
			this.ch = ch;
			build(asset());
			super.link(ch);
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			if (ghost()) alpha(0.75f);
		}
	}

	/** 풍재 / 화재 / 뇌재 잔상 */
	public static class CalamityRemnant extends ArtSprite {
		@Override protected String asset() {
			int k = ch instanceof LowerBosses.CalamityRemnant ? ((LowerBosses.CalamityRemnant) ch).kind : 0;
			return k == 1 ? "sprites/xianxia_remnant_fire.png" : k == 2 ? "sprites/xianxia_remnant_thunder.png" : "sprites/xianxia_remnant_wind.png";
		}
		@Override protected float drawHeight() { return 15f; }

		@Override
		public void link(Char ch) {
			this.ch = ch;
			build(asset());
			super.link(ch);
		}
	}

	/** 검수 */
	public static class SwordCultivator extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_sword_cultivator.png"; }
		@Override protected float drawHeight() { return 15f; }
	}

	// Xianxia 0.22.5: upper realm monsters and bosses (chunky pixel art at vanilla dot size)

	/** 부록사 */
	public static class UpTalismanCultivator extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_up_talisman.png"; }
		@Override protected float drawHeight() { return 15f; }
	}

	/** 진법사 */
	public static class UpFormationMaster extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_up_formation.png"; }
		@Override protected float drawHeight() { return 16f; }
	}

	/** 혈마 수사 */
	public static class UpBloodCultivator extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_up_bloodcult.png"; }
		@Override protected float drawHeight() { return 16f; }
	}

	/** 연시 수사 */
	public static class UpCorpseRefiner extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_up_corpse.png"; }
		@Override protected float drawHeight() { return 15f; }
	}

	/** 강시 */
	public static class UpJiangshi extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_up_jiangshi.png"; }
		@Override protected float drawHeight() { return 15f; }
	}

	/** 탈혼 수사 */
	public static class UpSoulDevourer extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_up_souldevourer.png"; }
		@Override protected float drawHeight() { return 15f; }
	}

	/** 혈랑 */
	public static class UpBloodWolf extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_up_bloodwolf.png"; }
		@Override protected float drawHeight() { return 9f; }
	}

	/** 구미호 */
	public static class UpNineTailFox extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_up_ninetail.png"; }
		@Override protected float drawHeight() { return 16f; }
	}

	/** 교룡왕 */
	public static class UpFloodDragonKing extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_boss_flooddragon.png"; }
		@Override protected float drawHeight() { return 22f; }
	}

	/** 혈해마존 */
	public static class UpBloodSeaPatriarch extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_boss_bloodsea.png"; }
		@Override protected float drawHeight() { return 20f; }
	}

	/** 검선 */
	public static class UpSwordImmortal extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_boss_swordimmortal.png"; }
		@Override protected float drawHeight() { return 19f; }
	}

	/** 뇌응 */
	public static class UpThunderHawk extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_up_thunderhawk.png"; }
		@Override protected float drawHeight() { return 11f; }
	}

	/** 팔괘 진법 기둥 */
	public static class BaguaPillar extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_bagua_pillar.png"; }
		@Override protected float drawHeight() { return 18f; }
	}

	/** 혈영 인형 */
	public static class BloodDoll extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_blood_doll.png"; }
		@Override protected float drawHeight() { return 10f; }
	}

	/** 만보루 호법 */
	public static class OrthodoxPursuer extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_orthodox_pursuer.png"; }
		@Override protected float drawHeight() { return 15f; }
	}

	/** 암시장 추살자 */
	public static class DemonicPursuer extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_demonic_pursuer.png"; }
		@Override protected float drawHeight() { return 15f; }
	}

	/** 만요 상회 사냥꾼 */
	public static class YaoHunter extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_yao_hunter.png"; }
		@Override protected float drawHeight() { return 11f; }
	}

	/** 야생 영호 */
	public static class SpiritFox extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_spirit_fox.png"; }
		@Override protected float drawHeight() { return 9f; }
	}

	/** 철갑 아기곰 */
	public static class IronCub extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_iron_cub.png"; }
		@Override protected float drawHeight() { return 12f; }
	}

	/** 석괴 */
	public static class SummonGolem extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_summon_golem.png"; }
		@Override protected float drawHeight() { return 14f; }
	}

	/** 화정 */
	public static class SummonFlower extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_summon_flower.png"; }
		@Override protected float drawHeight() { return 10f; }
	}

	/** 독충 */
	public static class SummonInsect extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_summon_insect.png"; }
		@Override protected float drawHeight() { return 9f; }
	}

	/** 원귀 */
	public static class SummonWraith extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_summon_wraith.png"; }
		@Override protected float drawHeight() { return 14f; }

		@Override
		public void link(Char ch) {
			super.link(ch);
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			alpha(0.8f);
		}
	}

	/** 심상 영수 */
	public static class InnerBeast extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_inner_beast.png"; }
		@Override protected float drawHeight() { return 8f; }

		@Override
		public void link(Char ch) {
			super.link(ch);
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			alpha(0.85f);
		}
	}

	/** 균열 코어 */
	public static class RiftCore extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_rift_core.png"; }
		@Override protected float drawHeight() { return 12f; }
	}

	/** 과거 잔상 */
	public static class Echo extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_echo.png"; }
		@Override protected float drawHeight() { return 15f; }

		@Override
		public void link(Char ch) {
			super.link(ch);
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			alpha(0.6f);
		}
	}

	/** 피뢰 영석: dimmed until the hero turns it on */
	public static class LightningRod extends ArtSprite {
		@Override protected String asset() { return "sprites/xianxia_lightning_rod.png"; }
		@Override protected float drawHeight() { return 15f; }

		@Override
		public void link(Char ch) {
			super.link(ch);
			resetColor();
		}

		@Override
		public void resetColor() {
			super.resetColor();
			if (ch instanceof com.shatteredpixel.shatteredpixeldungeon.xianxia.GimmickRooms.LightningRod
					&& !((com.shatteredpixel.shatteredpixeldungeon.xianxia.GimmickRooms.LightningRod) ch).isActive()) {
				tint(0x202830, 0.45f);
			}
		}
	}
}
