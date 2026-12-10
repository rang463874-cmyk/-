/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.SpiritPill;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.EnumSet;

/**
 * Xianxia: 선천운명 (innate fates), picked at the start of a run like Project Zomboid's traits (owner, Dec 10 2026).
 * Good fates cost points, bad fates give points; the sum may not go below zero. Fates of the same `pair` exclude
 * each other. Added unchosen by initHero; the run's first turn opens WndDestiny (XianxiaHooks.tick).
 */
public class Destiny extends Buff {

	/** points every hero starts with before any bad fate */
	public static final int START_POINTS = 3;

	public enum Fate {
		//good fates: cost > 0
		STRENGTH       ( 4, 1),  //천생신력: damage +12%
		IRON_BODY      ( 4, 2),  //금강불괴체: max HP +15%
		HARD_BONES     ( 3, 3),  //강골: armor +0..2
		LIGHT_BODY     ( 3, 4),  //경신체: evasion +15%
		SPIRIT_EYE     ( 3, 5),  //영안: accuracy +15%
		VAST_SEA       ( 3, 6),  //광활한 단전: max qi +25%
		QI_FLOW        ( 2, 0),  //순환 기맥: qi regen
		DAO_BODY       ( 5, 7),  //선천도체: meditation +25%
		COMPREHENSION  ( 4, 8),  //오성 비범: arts +30%
		MARTIAL_BONE   ( 2, 0),  //무골: combat arts +50%
		PILL_HEART     ( 2, 0),  //연단 기재: alchemy / herbalism x2
		TALISMAN_HAND  ( 2, 0),  //제부 기재: talisman x2
		FORMATION_EYE  ( 2, 0),  //포진 기재: formation x2
		KILLING_STAR   ( 3, 9),  //살성: kill exp +50%
		THUNDER_SOUL   ( 3, 10), //뇌령체: tribulation -30%
		FORTUNE        ( 2, 11), //복연: gold +30%
		IRON_STOMACH   ( 2, 12), //벽곡: hunger -40%
		LIFE_SPRING    ( 3, 13), //생기 충만: HP regen +50%
		PATRON         ( 2, 14), //귀인의 후원: pills and gold at the start
		HEAVEN_FATE    ( 6, 0),  //천명: once a floor a killing blow leaves a quarter of HP

		//bad fates: cost < 0
		WEAK_ARM       (-4, 1),  //유약한 팔: damage -12%
		FRAIL          (-4, 2),  //허약 체질: max HP -15%
		BRITTLE        (-3, 3),  //무른 뼈: damage taken +12%
		CLUMSY         (-3, 4),  //둔한 몸: evasion -15%
		POOR_SIGHT     (-3, 5),  //흐린 눈: accuracy -15%
		NARROW         (-3, 6),  //협소한 단전: max qi -25%
		IMPURE         (-5, 7),  //탁한 영체: meditation -25%
		DULL           (-4, 8),  //우둔: arts -30%
		MERCY          (-2, 9),  //불살의 업: kill exp -50%
		CURSED_FATE    (-3, 10), //천투: tribulation +30%
		JINX           (-2, 11), //박복: gold -30%
		GLUTTON        (-2, 12), //대식가: hunger +50%
		SICKLY         (-3, 13), //병약: HP regen -50%
		LONE_STAR      (-2, 14), //고성: shop prices +30%
		HEART_DEMON    (-4, 0);  //심마 잠복: every breakthrough leaves an injury

		public final int cost;
		/** fates with the same non-zero pair exclude each other */
		public final int pair;

		Fate(int cost, int pair) {
			this.cost = cost;
			this.pair = pair;
		}

		public boolean good() { return cost > 0; }
		public String title() { return Messages.get(Destiny.class, "d_" + name().toLowerCase()); }
		public String desc() { return Messages.get(Destiny.class, "d_" + name().toLowerCase() + "_desc"); }

		public boolean excludes(Fate o) {
			return o != this && pair != 0 && pair == o.pair;
		}
	}

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	public final EnumSet<Fate> fates = EnumSet.noneOf(Fate.class);
	public boolean chosen = false;
	/** HEAVEN_FATE: the last depth it saved the hero on */
	public int savedDepth = -1;

	//the buff the open window is for; a reloaded save has a new buff and asks again
	private static Destiny askingFor = null;

	public static boolean has(Char ch, Fate f) {
		Destiny d = ch == null ? null : ch.buff(Destiny.class);
		return d != null && d.fates.contains(f);
	}

	private static float pick(Char ch, Fate good, float up, Fate bad, float down) {
		float m = 1f;
		if (has(ch, good)) m *= up;
		if (has(ch, bad)) m *= down;
		return m;
	}

	public static int points(EnumSet<Fate> set) {
		int p = START_POINTS;
		for (Fate f : set) p -= f.cost;
		return p;
	}

	//========== effects ==========

	public static float damageMult(Char ch)     { return pick(ch, Fate.STRENGTH, 1.12f, Fate.WEAK_ARM, 0.88f); }
	public static float hpMult(Char ch)         { return pick(ch, Fate.IRON_BODY, 1.15f, Fate.FRAIL, 0.85f); }
	public static float takenMult(Char ch)      { return has(ch, Fate.BRITTLE) ? 1.12f : 1f; }
	public static int armor(Char ch)            { return has(ch, Fate.HARD_BONES) ? Random.IntRange(0, 2) : 0; }
	public static float evasionMult(Char ch)    { return pick(ch, Fate.LIGHT_BODY, 1.15f, Fate.CLUMSY, 0.85f); }
	public static float accuracyMult(Char ch)   { return pick(ch, Fate.SPIRIT_EYE, 1.15f, Fate.POOR_SIGHT, 0.85f); }
	public static float qiMult(Char ch)         { return pick(ch, Fate.VAST_SEA, 1.25f, Fate.NARROW, 0.75f); }
	public static float meditationMult(Char ch) { return pick(ch, Fate.DAO_BODY, 1.25f, Fate.IMPURE, 0.75f); }
	public static float killExpMult(Char ch)    { return pick(ch, Fate.KILLING_STAR, 1.5f, Fate.MERCY, 0.5f); }
	public static float tribulationMult(Char ch){ return pick(ch, Fate.THUNDER_SOUL, 0.7f, Fate.CURSED_FATE, 1.3f); }
	public static float goldMult(Char ch)       { return pick(ch, Fate.FORTUNE, 1.3f, Fate.JINX, 0.7f); }
	public static float shopMult(Char ch)       { return has(ch, Fate.LONE_STAR) ? 1.3f : 1f; }
	/** Hunger.act: larger = slower hunger */
	public static float hungerDelay(Char ch)    { return pick(ch, Fate.IRON_STOMACH, 1f / 0.6f, Fate.GLUTTON, 1f / 1.5f); }
	/** Regeneration.act: larger = slower regen */
	public static float regenDelay(Char ch)     { return pick(ch, Fate.LIFE_SPRING, 1f / 1.5f, Fate.SICKLY, 2f); }

	/** Qi.act: the passive qi rate */
	public static float qiRate(Char ch, float rate) {
		return has(ch, Fate.QI_FLOW) ? rate * 1.5f + 0.05f : rate;
	}

	/** XianxiaHooks.train */
	public static float artsMult(Char ch, Art a) {
		float m = pick(ch, Fate.COMPREHENSION, 1.3f, Fate.DULL, 0.7f);
		switch (a) {
			case SWORD: case WEAPONRY: case FIST: case HIDDEN_WEAPON: case GUARD: case MOVEMENT: case BLOOD: case BEAST:
				if (has(ch, Fate.MARTIAL_BONE)) m *= 1.5f;
				break;
			case ALCHEMY: case HERBALISM:
				if (has(ch, Fate.PILL_HEART)) m *= 2f;
				break;
			case TALISMAN:
				if (has(ch, Fate.TALISMAN_HAND)) m *= 2f;
				break;
			case FORMATION:
				if (has(ch, Fate.FORMATION_EYE)) m *= 2f;
				break;
			default:
				break;
		}
		return m;
	}

	/** XianxiaHooks.breakthrough */
	public static void onBreakthrough(Hero h) {
		if (has(h, Fate.HEART_DEMON)) {
			Buff.prolong(h, Injury.class, 30f);
			GLog.w(Messages.get(Destiny.class, "heart_demon"));
		}
	}

	/** XianxiaHooks.tryRevive: 천명 */
	public static boolean save(Hero h) {
		Destiny d = h.buff(Destiny.class);
		if (d == null || !d.fates.contains(Fate.HEAVEN_FATE) || d.savedDepth == Dungeon.depth) return false;
		d.savedDepth = Dungeon.depth;
		h.HP = Math.max(1, h.HT / 4);
		PotionOfHealing.cure(h);
		Buff.prolong(h, Invulnerability.class, Invulnerability.DURATION);
		if (com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon.scene() instanceof GameScene) GameScene.flash(0x80FFE080);
		Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
		GLog.p(Messages.get(Destiny.class, "heaven_fate"));
		if (h.sprite != null) h.sprite.emitter().burst(Speck.factory(Speck.HEALING), 10);
		return true;
	}

	//========== the choice ==========

	/** initHero: the choice is still to come */
	public static void onInitHero(Hero h) {
		Buff.affect(h, Destiny.class);
	}

	/** false while the fates are still to be chosen (Origin waits for them) */
	public static boolean settled(Hero h) {
		Destiny d = h.buff(Destiny.class);
		return d == null || d.chosen;
	}

	/** every hero turn (XianxiaHooks.tick) */
	public static void tick(Hero h) {
		Destiny d = h.buff(Destiny.class);
		if (d == null || d.chosen || askingFor == d) return;
		askingFor = d;
		Game.runOnRenderThread(() -> GameScene.show(new WndDestiny(d)));
	}

	void choose(EnumSet<Fate> picked) {
		askingFor = null;
		fates.clear();
		fates.addAll(picked);
		chosen = true;
		Hero h = (Hero) target;
		if (fates.contains(Fate.PATRON)) {
			if (XianxiaChallenges.pillsAllowed()) {
				new SpiritPill().quantity(2).collect();
				Elixir.randomPill().collect();
			}
			Dungeon.gold += 200;
		}
		h.updateHT(false);
		h.HP = h.HT;
		Qi.get(h).refill();
		if (fates.isEmpty()) {
			GLog.i(Messages.get(Destiny.class, "chosen_none"));
		} else {
			GLog.p(Messages.get(Destiny.class, "chosen", names()));
		}
	}

	public String names() {
		ArrayList<String> n = new ArrayList<>();
		for (Fate f : fates) n.add(f.title());
		return String.join(", ", n);
	}

	/** for the manual's description */
	public String summary() {
		if (fates.isEmpty()) return Messages.get(this, "summary_none");
		StringBuilder sb = new StringBuilder(Messages.get(this, "summary_title"));
		for (Fate f : fates) sb.append("\n- ").append(f.title()).append(": ").append(f.desc());
		return sb.toString();
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		String[] names = new String[fates.size()];
		int i = 0;
		for (Fate f : fates) names[i++] = f.name();
		bundle.put("fates", names);
		bundle.put("chosen", chosen);
		bundle.put("saved_depth", savedDepth);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		fates.clear();
		if (bundle.contains("fates")) {
			for (String s : bundle.getStringArray("fates")) {
				try {
					fates.add(Fate.valueOf(s));
				} catch (Exception e) {
					//a fate that no longer exists
				}
			}
		}
		chosen = bundle.getBoolean("chosen");
		savedDepth = bundle.contains("saved_depth") ? bundle.getInt("saved_depth") : -1;
	}
}
