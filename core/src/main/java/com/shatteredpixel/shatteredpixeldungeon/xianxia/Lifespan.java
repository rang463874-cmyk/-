/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Treasure;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

/**
 * Xianxia 0.24 (owner, Dec 11 2026): 수명 (lifespan). The hero is 16 at the start and ages one year every
 * TURNS_PER_YEAR turns; every realm has a limit (a breakthrough raises it), the last fifth of it is frailty
 * (less max HP and damage), and at the limit the hero sits in death (좌화) and reincarnates: a full rebirth with a
 * perk from nascent soul on, below that the run just ends in the wheel of rebirth. Burnt by the demonic burning of
 * life (CultivationManual), failed tribulations and life-eating monsters; extended by pills, herbs, fates (수명),
 * the wood root, longevity methods and the judge's brush. True immortals and above live for ever.
 */
public class Lifespan extends Buff {

	public static final float TURNS_PER_YEAR = 100f;
	public static final int START_AGE = 16;
	/** frailty starts at this share of the limit */
	public static final float FRAIL_FROM = 0.8f;

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	/** turns lived */
	private float turns = 0;
	/** years burnt or drained away (they count as age) */
	private float burnt = 0;
	/** years added to the limit (연수단, herbs) */
	public float bonusYears = 0;
	/** share added to the limit (수원단, 용과) */
	public float bonusShare = 0;
	/** the warnings given: 0 none, 1 frail, 2 at 90%, 3 at 95% */
	private int warned = 0;
	private int frailStep = 0;
	private boolean ended = false;

	public static Lifespan get(Char ch) {
		return ch == null ? null : ch.buff(Lifespan.class);
	}

	/** every xianxia hero has one (initHero; old saves from XianxiaHooks.tick) */
	public static Lifespan ensure(Hero h) {
		Lifespan l = get(h);
		return l != null ? l : Buff.affect(h, Lifespan.class);
	}

	// ---- numbers ----

	/** a realm's natural limit in years; 0 = for ever */
	public static int baseLimit(Realm r) {
		switch (r) {
			case QI_REFINING:    return 120;
			case FOUNDATION:     return 250;
			case CORE_FORMATION: return 450;
			case NASCENT_SOUL:   return 800;
			case SOUL_FORMATION: return 1500;
			case TRIBULATION:    return 3000;
			case GREAT_VEHICLE:  return 6000;
			default:             return 0;
		}
	}

	public boolean eternal() {
		return baseLimit(Realm.of(((Hero) target).lvl)) == 0;
	}

	public float age() {
		return START_AGE + turns / TURNS_PER_YEAR + burnt;
	}

	/** the share of the limit the things below add */
	public float limitMult() {
		Hero h = (Hero) target;
		float m = 1f + bonusShare + Destiny.lifeShare(h);
		SpiritRoot r = SpiritRoot.get(h);
		if (r != null && r.has(SpiritRoot.Element.WOOD)) m += 0.2f;
		DaoBook b = h.buff(DaoBook.class);
		Gongfa g = b == null ? null : b.main();
		if (g == Gongfa.EVERGREEN || g == Gongfa.EARTH_VEIN) m += 0.2f;
		else if (g == Gongfa.AZURE_EMPEROR) m += 0.4f;
		if (Treasure.wearing(h, Treasure.JudgeBrush.class) != null) m += 0.2f;
		return Math.max(0.3f, m);
	}

	/** the limit in years (Float.MAX_VALUE for immortals) */
	public float limit() {
		int base = baseLimit(Realm.of(((Hero) target).lvl));
		if (base == 0) return Float.MAX_VALUE;
		return Math.max(START_AGE + 5, base * limitMult() + bonusYears);
	}

	public float left() {
		return limit() - age();
	}

	/** 0 while young, 1 at the limit */
	public float frailty() {
		if (eternal()) return 0;
		float s = age() / limit();
		return Math.max(0, Math.min(1, (s - FRAIL_FROM) / (1 - FRAIL_FROM)));
	}

	public static float hpMult(Hero h) {
		Lifespan l = get(h);
		return l == null ? 1f : 1f - 0.25f * l.frailty();
	}

	public static float damageMult(Hero h) {
		Lifespan l = get(h);
		float m = l == null ? 1f : 1f - 0.2f * l.frailty();
		if (h.buff(BurningLife.class) != null) m *= BurningLife.DAMAGE;
		return m;
	}

	// ---- time ----

	@Override
	public boolean act() {
		turns += 1;
		check();
		spend(TICK);
		return true;
	}

	/** years burnt or drained (counted as age); returns the years taken */
	public static float burn(Hero h, float years) {
		Lifespan l = get(h);
		if (l == null || l.eternal() || years <= 0) return 0;
		l.burnt += years;
		if (h.sprite != null) h.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(Lifespan.class, "years_lost", Math.round(years)));
		l.check();
		return years;
	}

	/** a share of the current limit, at least `min` years */
	public static float share(Hero h, float share, float min) {
		Lifespan l = get(h);
		if (l == null || l.eternal()) return 0;
		return Math.max(min, l.limit() * share);
	}

	public static void addYears(Hero h, float years) {
		Lifespan l = ensure(h);
		l.bonusYears += years;
		GLog.p(Messages.get(Lifespan.class, "years_gained", Math.round(years)));
		l.check();
	}

	public static void addShare(Hero h, float share) {
		Lifespan l = ensure(h);
		l.bonusShare += share;
		GLog.p(Messages.get(Lifespan.class, "share_gained", Math.round(share * 100)));
		l.check();
	}

	private void check() {
		Hero h = (Hero) target;
		if (ended || !h.isAlive()) return;
		int step = Math.round(frailty() * 10);
		if (step != frailStep) {
			frailStep = step;
			h.updateHT(false);
		}
		if (eternal()) {
			warned = 0;
			return;
		}
		float s = age() / limit();
		int w = s >= 0.95f ? 3 : s >= 0.9f ? 2 : s >= FRAIL_FROM ? 1 : 0;
		if (w > warned) {
			GLog.w(Messages.get(Lifespan.class, "warn_" + w, Math.max(0, Math.round(left()))));
		}
		warned = w;
		if (age() >= limit()) end(h);
	}

	/** the limit is reached: 좌화, then the wheel of rebirth */
	private void end(Hero h) {
		ended = true;
		final boolean full = Realm.of(h.lvl).ordinal() >= Realm.NASCENT_SOUL.ordinal();
		Game.runOnRenderThread(() -> GameScene.show(new WndOptions(Icons.get(Icons.TALENT),
				Messages.get(Lifespan.class, "end_title"),
				Messages.get(Lifespan.class, full ? "end_full" : "end_plain", Math.round(age())),
				Messages.get(Lifespan.class, "end_go")) {
			@Override
			protected void onSelect(int index) {
				if (full) Rebirth.choosePerk();
				else Rebirth.ageOut();
			}

			@Override
			public void onBackPressed() {
				//no way back from the end of a life
			}
		}));
	}

	// ---- 연수 (burning life): CultivationManual's action ----

	/** years one burning costs: 5% of the limit (10 at least), half for the demonic path */
	public static float burnCost(Hero h) {
		float c = share(h, 0.05f, 10f);
		if (h.heroClass == HeroClass.DEMONIC) c /= 2;
		return c;
	}

	public static boolean canBurn(Hero h) {
		Lifespan l = get(h);
		return l != null && !l.eternal() && l.left() > burnCost(h) + 1;
	}

	public static void burnLife(Hero h) {
		if (!canBurn(h)) {
			GLog.w(Messages.get(Lifespan.class, "burn_no"));
			return;
		}
		burn(h, burnCost(h));
		Buff.affect(h, BurningLife.class, BurningLife.DURATION);
		Qi q = Qi.get(h);
		if (q != null) q.refill();
		h.HP = Math.min(h.HT, h.HP + h.HT / 4);
		GLog.n(Messages.get(Lifespan.class, "burned"));
		h.spendAndNext(1f);
	}

	/** 연수: burning years for strength */
	public static class BurningLife extends FlavourBuff {
		public static final float DURATION = 30f;
		public static final float DAMAGE = 1.5f;
		{
			type = buffType.POSITIVE;
			announced = true;
		}
		@Override public int icon() { return BuffIndicator.FIRE; }
		@Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(0xFF3040); }
		@Override public float iconFadePercent() { return Math.max(0, (DURATION - visualcooldown()) / DURATION); }
	}

	// ---- text ----

	/** the hero window's line: "34 / 120" */
	public String line() {
		if (eternal()) return Messages.get(this, "line_eternal", Math.round(age()));
		return Messages.get(this, "line", (int) age(), (int) limit());
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("turns", turns);
		bundle.put("burnt", burnt);
		bundle.put("bonus_years", bonusYears);
		bundle.put("bonus_share", bonusShare);
		bundle.put("warned", warned);
		bundle.put("frail_step", frailStep);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		turns = bundle.getFloat("turns");
		burnt = bundle.getFloat("burnt");
		bonusYears = bundle.getFloat("bonus_years");
		bonusShare = bundle.getFloat("bonus_share");
		warned = bundle.getInt("warned");
		frailStep = bundle.getInt("frail_step");
	}
}
