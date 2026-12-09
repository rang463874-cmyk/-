/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.CorrosiveGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.StenchGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Degrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfMirrorImage;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.DaoBook;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Qi;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaChallenges;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaHooks;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.LowerBoss;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.LowerBosses;
import com.watabou.noosa.audio.Sample;

import java.util.HashSet;

/**
 * Xianxia 0.18: the five lower bosses' own rewards (owner's boss book; names as given, effects Claude's): one
 * treasure, one pill and one alchemy material each. The material with a spirit pill brews the boss's pill.
 */
public class BossLoot {

	public static final Class<?>[] TREASURES = {LotusMirror.class, BaguaCompass.class, OrbitCore.class, SoulScaleRing.class, CalamityWheel.class};
	public static final Class<?>[] PILLS = {ClarityPill.class, QimenSensePill.class, IronVeinPill.class, ReturnSoulPill.class, AvatarPill.class};
	public static final Class<?>[] MATERIALS = {RotLotus.class, CloudHerb.class, StoneHeart.class, SoulFlower.class, CalamityFruit.class};
	/** for the catalog: the boss materials and the thunder nest's shard */
	public static final Class<?>[] CATALOG_MATERIALS = {RotLotus.class, CloudHerb.class, StoneHeart.class, SoulFlower.class, CalamityFruit.class, ThunderShard.class};

	/** LowerBoss.dropRewards */
	public static void dropFor(LowerBoss boss) {
		int i = Math.max(0, Math.min(4, Dungeon.depth / 5 - 1));
		try {
			XianxiaHooks.dropAt((Item) TREASURES[i].newInstance(), boss.pos);
			if (XianxiaChallenges.pillsAllowed()) XianxiaHooks.dropAt((Item) PILLS[i].newInstance(), boss.pos);
			XianxiaHooks.dropAt(((Item) MATERIALS[i].newInstance()).quantity(2), boss.pos);
		} catch (Exception ignored) {
		}
	}

	// ======== hooks ========

	/** Qi.pay: what a qi cost really costs */
	public static int qiCost(Char ch, int amount) {
		if (!(ch instanceof Hero) || amount <= 0) return amount;
		Hero h = (Hero) ch;
		float a = amount;
		if (LowerBosses.Turbid.on(h)) a *= 1.5f;
		if (Treasure.wearing(h, LotusMirror.class) != null && onHazard(h)) a *= 0.7f;
		return Math.max(1, Math.round(a));
	}

	/** Qi.act: extra qi per turn */
	public static float qiTick(Char ch) {
		if (!(ch instanceof Hero)) return 0;
		Hero h = (Hero) ch;
		LotusMirror m = Treasure.wearing(h, LotusMirror.class);
		return m != null && onHazard(h) ? 1f * m.power(h) : 0;
	}

	/** standing in turbid qi or poison: a poisoned body, toxic or stinking gas, or the turbid pool's taint */
	public static boolean onHazard(Hero h) {
		if (h.buff(Poison.class) != null || h.buff(Ooze.class) != null || h.buff(Corrosion.class) != null || LowerBosses.Turbid.on(h)) return true;
		if (Dungeon.level == null) return false;
		for (Blob b : Dungeon.level.blobs.values()) {
			if ((b instanceof ToxicGas || b instanceof CorrosiveGas || b instanceof StenchGas) && b.volume > 0 && b.cur[h.pos] > 0) return true;
		}
		return false;
	}

	/** XianxiaHooks.heroDamage: a fixed extra on every blow */
	public static int flatDamage(Hero h) {
		SoulScaleRing r = Treasure.wearing(h, SoulScaleRing.class);
		return r == null ? 0 : Math.round((2 + h.lvl / 8f) * r.power(h));
	}

	/** XianxiaHooks.onEnemyDeath: the lingering qi of the slain */
	public static void onKill(Hero h, Mob m) {
		SoulScaleRing r = Treasure.wearing(h, SoulScaleRing.class);
		if (r == null || Qi.get(h) == null) return;
		Qi.get(h).gain((3 + h.lvl / 15f) * r.power(h));
		r.refine(h);
	}

	/** a heavenly lightning strike dodged (the tribulation, or a boss's tribulation skill) */
	public static void onTribulationDodge(Hero h) {
		if (h == null || !h.isAlive()) return;
		CalamityWheel w = Treasure.wearing(h, CalamityWheel.class);
		if (w != null) w.trigger(h);
	}

	// ======== treasures ========

	/** 탁기 정화 연화경 (5): works by itself on turbid qi and poison */
	public static class LotusMirror extends Treasure {
		{ spec(1, 90, Target.PASSIVE, 0, 0); }
		@Override protected void immunities(HashSet<Class> immune, HashSet<Class> resist) {
			immune.add(LowerBosses.Turbid.class);
			resist.add(Poison.class);
			resist.add(Ooze.class);
		}
	}

	/** 팔괘 둔갑 나침반 (10): a short leap through space, an afterimage left behind */
	public static class BaguaCompass extends Treasure {
		{ spec(2, 91, Target.CELL, 2, 50); }
		@Override protected boolean fits(Hero h, int cell) {
			return Dungeon.level.passable[cell] && Actor.findChar(cell) == null && Dungeon.level.heroFOV[cell]
					&& Dungeon.level.distance(h.pos, cell) <= 4 + level() / 4;
		}
		@Override protected void effect(Hero h, Integer c) {
			int from = h.pos;
			ScrollOfTeleportation.appear(h, c);
			Dungeon.level.occupyCell(h);
			ScrollOfMirrorImage.spawnImages(h, from, 1);
			Dungeon.observe();
			GameSceneHelper.updateFog();
		}
	}

	/** 천공 궤도 코어 (15): a piercing qi beam in a straight line, and blows that pierce armor */
	public static class OrbitCore extends Treasure {
		{ spec(3, 92, Target.CELL, 2, 60); }
		@Override protected boolean fits(Hero h, int cell) { return cell != h.pos; }
		@Override protected void effect(Hero h, Integer c) {
			Ballistica b = new Ballistica(h.pos, c, Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID);
			for (int i = 1; i <= b.dist && i < b.path.size(); i++) {
				int cell = b.path.get(i);
				Char ch = Actor.findChar(cell);
				if (foe(h, ch)) ch.damage(dmg(h, 1.1f), this);
				Talisman.burst(cell, SparkParticle.FACTORY, 3);
			}
			Buff.prolong(h, Elixir.SwordHeart.class, 6f * power(h));
			Sample.INSTANCE.play(Assets.Sounds.RAY);
		}
	}

	/** 만혼 천칭 환 (20): works by itself: qi from the slain, a fixed extra on every blow */
	public static class SoulScaleRing extends Treasure {
		{ spec(4, 93, Target.PASSIVE, 0, 0); }
		private int kills = 0;
		void refine(Hero h) {
			if (++kills >= 4) {
				kills = 0;
				gainExp(h);
			}
		}
	}

	/** 겁화 회피 윤 (25): a dodged heavenly strike resets the spells and makes the body untouchable for a moment */
	public static class CalamityWheel extends Treasure {
		{ spec(5, 94, Target.PASSIVE, 1, 30); }
		void trigger(Hero h) {
			if (charge <= 0) return;
			charge--;
			updateQuickslot();
			DaoBook b = h.buff(DaoBook.class);
			if (b != null) b.shorten(999);
			Buff.prolong(h, Invulnerability.class, 1f + level() / 5f);
			if (h.sprite != null) {
				h.sprite.showStatus(CharSprite.POSITIVE, Messages.get(CalamityWheel.class, "turned"));
				h.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 8);
			}
			gainExp(h);
		}
	}

	// ======== pills ========

	/** 청탁 환령단: the turbid taint gone, HP and qi back */
	public static class ClarityPill extends Elixir {
		@Override protected int icon() { return 43; }
		@Override protected void take(Hero h) {
			Buff.detach(h, LowerBosses.Turbid.class);
			Buff.detach(h, Poison.class);
			Buff.detach(h, Ooze.class);
			Buff.detach(h, Corrosion.class);
			healBy(h, Math.round(h.HT * 0.25f * potency(h)));
			Qi q = Qi.get(h);
			if (q != null) q.gain(q.max() * 0.4f * potency(h));
			if (h.sprite != null) h.sprite.emitter().burst(Speck.factory(Speck.HEALING), 4);
		}
	}

	/** 기문 신식단: spell cooldowns cut, the divine sense opened (true forms and the hidden seen) */
	public static class QimenSensePill extends Elixir {
		@Override protected int icon() { return 44; }
		@Override protected void take(Hero h) {
			DaoBook b = h.buff(DaoBook.class);
			if (b != null) b.shorten(Math.round(6 * potency(h)));
			Buff.prolong(h, MindVision.class, 25f * potency(h));
			Dungeon.observe();
			if (h.sprite != null) h.sprite.emitter().burst(Speck.factory(Speck.BLUE_LIGHT), 6);
		}
	}

	/** 고철 진맥단: iron skin, resistance to lightning, a qi shield */
	public static class IronVeinPill extends Elixir {
		@Override protected int icon() { return 45; }
		@Override protected void take(Hero h) {
			Buff.prolong(h, Elixir.IronSkin.class, Elixir.IronSkin.DURATION * potency(h));
			Buff.prolong(h, IronVein.class, IronVein.DURATION * potency(h));
			Buff.affect(h, Barrier.class).setShield(Math.round(h.HT * 0.25f * potency(h)));
			if (h.sprite != null) h.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 6);
		}
	}

	public static class IronVein extends Elixir.PillBuff {
		public static final float DURATION = 30f;
		{
			resistances.add(Electricity.class);
			resistances.add(com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning.class);
			resistances.add(com.shatteredpixel.shatteredpixeldungeon.xianxia.Tribulation.class);
		}
		@Override protected float full() { return DURATION; }
		@Override public int icon() { return BuffIndicator.ARMOR; }
		@Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(0.5f, 0.7f, 1f); }
	}

	/** 귀원 연혼단: the heart demon and curses lifted, HP and qi swollen for a while */
	public static class ReturnSoulPill extends Elixir {
		@Override protected int icon() { return 46; }
		@Override protected void take(Hero h) {
			Buff.detach(h, com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.LowerMobs.HeartDemonDaze.class);
			Buff.detach(h, com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.LowerMobs.CurseDoll.class);
			Buff.detach(h, Hex.class);
			Buff.detach(h, Weakness.class);
			Buff.detach(h, Vulnerable.class);
			Buff.detach(h, Degrade.class);
			Buff.detach(h, Amok.class);
			Buff.detach(h, Terror.class);
			Buff.prolong(h, Elixir.BoundlessSea.class, 40f * potency(h));
			Buff.affect(h, Barrier.class).setShield(Math.round(h.HT * 0.35f * potency(h)));
			Qi q = Qi.get(h);
			if (q != null) q.gain(q.max());
			if (h.sprite != null) h.sprite.emitter().burst(Speck.factory(Speck.CALM), 6);
		}
	}

	/** 화신 도겁단: heavy tribulation damage turned aside, the next breakthrough cushioned */
	public static class AvatarPill extends Elixir {
		@Override protected int icon() { return 47; }
		@Override protected void take(Hero h) {
			Elixir.TribulationWard w = Buff.affect(h, Elixir.TribulationWard.class);
			w.charges = Math.min(Elixir.TribulationWard.MAX, w.charges + 3);
			Elixir.BreakAid.grant(h, 0.5f);
			Qi q = Qi.get(h);
			if (q != null) q.refill();
			GLog.p(Messages.get(AvatarPill.class, "taken", w.charges));
			if (h.sprite != null) h.sprite.emitter().burst(SparkParticle.FACTORY, 10);
		}
	}

	// ======== materials ========

	/** 부패 지맥 연꽃 */
	public static class RotLotus extends MonsterLoot.Material { @Override protected int icon() { return 11; } }
	/** 둔갑 자운초 */
	public static class CloudHerb extends MonsterLoot.Material { @Override protected int icon() { return 12; } }
	/** 천년 동력 영석심 */
	public static class StoneHeart extends MonsterLoot.Material { @Override protected int icon() { return 13; } }
	/** 혈제 응혼화 */
	public static class SoulFlower extends MonsterLoot.Material { @Override protected int icon() { return 14; } }
	/** 삼재 겁화 선과 */
	public static class CalamityFruit extends MonsterLoot.Material { @Override protected int icon() { return 15; } }

	/** 뇌정 파편: struck down by the thunder nest's lightning (GimmickRooms) */
	public static class ThunderShard extends MonsterLoot.Material { @Override protected int icon() { return 21; } }

	/** material + spirit pill -> the boss's pill (a refined material makes two) */
	public static Recipe[] recipes() {
		return new Recipe[]{
				new MonsterLoot.MaterialRecipe(RotLotus.class, SpiritPill.class, 3, ClarityPill.class),
				new MonsterLoot.MaterialRecipe(CloudHerb.class, SpiritPill.class, 4, QimenSensePill.class),
				new MonsterLoot.MaterialRecipe(StoneHeart.class, SpiritPill.class, 5, IronVeinPill.class),
				new MonsterLoot.MaterialRecipe(SoulFlower.class, SpiritPill.class, 6, ReturnSoulPill.class),
				new MonsterLoot.MaterialRecipe(CalamityFruit.class, SpiritPill.class, 8, AvatarPill.class),
				new MonsterLoot.MaterialRecipe(ThunderShard.class, com.shatteredpixel.shatteredpixeldungeon.plants.Stormvine.Seed.class, 4, Elixir.ThunderPill.class),
		};
	}

	/** keeps the fog in step after the compass's leap */
	private static class GameSceneHelper {
		static void updateFog() {
			if (com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon.scene() instanceof com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene) {
				com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene.updateFog();
			}
		}
	}
}
