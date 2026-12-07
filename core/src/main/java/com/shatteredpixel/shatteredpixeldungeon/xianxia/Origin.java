/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHealing;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.SpiritPill;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * Xianxia: 출신 (origins), unlocked by rebirth (Rebirth.Content.ORIGIN). Added unchosen by initHero; on the run's
 * first turn XianxiaHooks.tick opens the choice. Each origin is a small trade: a strength and a weakness.
 */
public class Origin extends Buff {

	public enum Kind {
		COMMONER,   //no change
		CLAN,       //clan scion: pills, gold and medicine at the start; meditation -10%
		HERMIT,     //hermit's disciple: meditation +30%, arts +15%; max HP -10%
		SECT,       //demonic sect: damage +10%, kill exp +50%; meditation -15%
		HALFBLOOD,  //half yao blood: max HP +15%, armor +0..2; techniques -10%
		GREAT;      //reborn great power: max qi +25%, techniques +15%; tribulation +30%

		public String title() { return Messages.get(Origin.class, "o_" + name().toLowerCase()); }
		public String desc() { return Messages.get(Origin.class, "o_" + name().toLowerCase() + "_desc"); }
	}

	{
		type = buffType.NEUTRAL;
		revivePersists = true;
	}

	public Kind kind = Kind.COMMONER;
	public boolean chosen = false;

	//the buff the open window is for; a reloaded save has a new buff and asks again
	private static Origin askingFor = null;

	public static Kind of(Char ch) {
		Origin o = ch == null ? null : ch.buff(Origin.class);
		return o == null ? Kind.COMMONER : o.kind;
	}

	public static float hpMult(Char ch) {
		switch (of(ch)) {
			case HERMIT: return 0.9f;
			case HALFBLOOD: return 1.15f;
			default: return 1f;
		}
	}

	public static float damageMult(Char ch) { return of(ch) == Kind.SECT ? 1.1f : 1f; }

	public static float meditationMult(Char ch) {
		switch (of(ch)) {
			case CLAN: return 0.9f;
			case HERMIT: return 1.3f;
			case SECT: return 0.85f;
			default: return 1f;
		}
	}

	public static float killExpMult(Char ch) { return of(ch) == Kind.SECT ? 1.5f : 1f; }
	public static float artsMult(Char ch) { return of(ch) == Kind.HERMIT ? 1.15f : 1f; }
	public static float qiMult(Char ch) { return of(ch) == Kind.GREAT ? 1.25f : 1f; }

	public static float techniqueMult(Char ch) {
		switch (of(ch)) {
			case HALFBLOOD: return 0.9f;
			case GREAT: return 1.15f;
			default: return 1f;
		}
	}

	public static int armor(Char ch) { return of(ch) == Kind.HALFBLOOD ? Random.IntRange(0, 2) : 0; }
	public static float tribulationMult(Char ch) { return of(ch) == Kind.GREAT ? 1.3f : 1f; }

	/** initHero: the choice is still to come */
	public static void onInitHero(Hero h) {
		if (Rebirth.unlocked(Rebirth.Content.ORIGIN)) Buff.affect(h, Origin.class);
	}

	/** every hero turn (XianxiaHooks.tick) */
	public static void tick(Hero h) {
		Origin o = h.buff(Origin.class);
		if (o == null || o.chosen || askingFor == o) return;
		askingFor = o;
		Game.runOnRenderThread(() -> {
			final Kind[] kinds = Kind.values();
			String[] options = new String[kinds.length];
			for (int i = 0; i < kinds.length; i++) options[i] = kinds[i].title();
			GameScene.show(new WndOptions(Icons.get(Icons.TALENT),
					Messages.get(Origin.class, "choose_title"),
					Messages.get(Origin.class, "choose"), options) {
				@Override
				protected boolean hasInfo(int index) {
					return true;
				}

				@Override
				protected void onInfo(int index) {
					GameScene.show(new WndTitledMessage(Icons.get(Icons.TALENT), kinds[index].title(), kinds[index].desc()));
				}

				@Override
				protected void onSelect(int index) {
					askingFor = null;
					o.choose(kinds[index]);
				}

				@Override
				public void onBackPressed() {
					//a choice has to be made
				}
			});
		});
	}

	private void choose(Kind k) {
		kind = k;
		chosen = true;
		Hero h = (Hero) target;
		if (k == Kind.CLAN) {
			if (XianxiaChallenges.pillsAllowed()) new SpiritPill().quantity(3).collect();
			PotionOfHealing heal = new PotionOfHealing();
			heal.identify();
			heal.quantity(2).collect();
			Dungeon.gold += 300;
		}
		h.updateHT(false);
		Qi.get(h);
		GLog.p(Messages.get(Origin.class, "chosen", k.title()));
	}

	/** for the manual's description */
	public String summary() {
		return Messages.get(this, "summary", kind.title()) + "\n" + kind.desc();
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("kind", kind.name());
		bundle.put("chosen", chosen);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		try {
			kind = Kind.valueOf(bundle.getString("kind"));
		} catch (Exception e) {
			kind = Kind.COMMONER;
		}
		chosen = bundle.getBoolean("chosen");
	}
}
