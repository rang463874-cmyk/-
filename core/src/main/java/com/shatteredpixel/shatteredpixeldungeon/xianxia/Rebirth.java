/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.GamesInProgress;
import com.shatteredpixel.shatteredpixeldungeon.SPDSettings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Amulet;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.RankingsScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.SpiritPill;
import com.watabou.noosa.Game;

/**
 * Xianxia: reincarnation (환생), the owner's plan for after the daluo realm (Dec 7 2026): the hero is already at the
 * summit, so beating the upper realm's final boss (the heart-demon doppelganger on floor 46) lets them reincarnate:
 * the run ends as a victory and they keep one perk level for every later run. Kept in the game settings (not
 * the save), so it lasts across runs. Each perk has 3 levels, one level per rebirth. More content to unlock with
 * rebirths is for the owner to decide.
 */
public class Rebirth {

	public enum Perk {
		PAST_LIFE,      //meditation +20% per level
		SPIRIT_ROOT,    //max qi +15% per level
		REBORN_BODY,    //max HP +8% per level
		TREASURE,       //start with 2 more spirit pills per level
		TALENT,         //arts exp +20% per level
		HEAVEN_FAVOR;   //tribulation lightning -15% per level

		public static final int MAX = 3;

		public String title() {
			return Messages.get(Rebirth.class, "perk_" + name().toLowerCase());
		}

		public String desc() {
			return Messages.get(Rebirth.class, "perk_" + name().toLowerCase() + "_desc");
		}

		public int level() {
			return SPDSettings.getInt(KEY_PERK + name(), 0, 0, MAX);
		}
	}

	/** what rebirths unlock, and after how many (debug builds unlock everything, for testing) */
	public enum Content {
		WANDERER(1),     //the wanderer class (산수)
		SPIRIT_ROOT(1),  //variant spirit roots (thunder, ice, wind); every run has a root since 0.6
		ORIGIN(2),       //choosing an origin at the start of a run
		SAMSARA(3),      //the samsara realm, a side floor in every region
		CHALLENGES(4);   //the cultivation challenges

		public final int rebirths;

		Content(int rebirths) {
			this.rebirths = rebirths;
		}

		public boolean unlocked() {
			return com.watabou.utils.DeviceCompat.isDebug() || count() >= rebirths;
		}

		public String title() {
			return Messages.get(Rebirth.class, "content_" + name().toLowerCase());
		}
	}

	public static boolean unlocked(Content c) {
		return c.unlocked();
	}

	private static final String KEY_COUNT = "xianxia_rebirths";
	private static final String KEY_PERK = "xianxia_perk_";

	public static int count() {
		return SPDSettings.getInt(KEY_COUNT, 0, 0, 9999);
	}

	public static int level(Perk p) {
		return p.level();
	}

	// ---- perk effects ----

	public static float meditationMult() { return 1f + 0.2f * level(Perk.PAST_LIFE); }
	public static float qiMult() { return 1f + 0.15f * level(Perk.SPIRIT_ROOT); }
	public static float hpMult() { return 1f + 0.08f * level(Perk.REBORN_BODY); }
	public static float artsMult() { return 1f + 0.2f * level(Perk.TALENT); }
	public static float tribulationMult() { return 1f - 0.15f * level(Perk.HEAVEN_FAVOR); }

	public static void onInitHero(Hero h) {
		int pills = 2 * level(Perk.TREASURE);
		if (pills > 0 && XianxiaChallenges.pillsAllowed()) new SpiritPill().quantity(pills).collect();
		SpiritRoot.roll(h); //0.6: every run (methods need it); the rebirth unlock adds variant roots
	}

	// ---- the rebirth itself ----

	/** the hero stands on floor 46's way up with the final boss dead */
	public static void offer() {
		Game.runOnRenderThread(() -> GameScene.show(new WndOptions(Icons.get(Icons.TALENT),
				Messages.get(Rebirth.class, "title"),
				Messages.get(Rebirth.class, "prompt", count()) + "\n" + unlockList(),
				Messages.get(Rebirth.class, "yes"), Messages.get(Rebirth.class, "no")) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) choosePerk();
			}
		}));
	}

	static void choosePerk() {
		final Perk[] perks = Perk.values();
		String[] options = new String[perks.length];
		boolean allMax = true;
		for (int i = 0; i < perks.length; i++) {
			options[i] = Messages.get(Rebirth.class, "perk_option", perks[i].title(), perks[i].level(), Perk.MAX);
			if (perks[i].level() < Perk.MAX) allMax = false;
		}
		final boolean noneLeft = allMax;
		GameScene.show(new WndOptions(Icons.get(Icons.TALENT),
				Messages.get(Rebirth.class, "choose_title"),
				Messages.get(Rebirth.class, noneLeft ? "choose_none" : "choose"),
				options) {
			@Override
			protected boolean enabled(int index) {
				return noneLeft || perks[index].level() < Perk.MAX;
			}

			@Override
			protected boolean hasInfo(int index) {
				return true;
			}

			@Override
			protected void onInfo(int index) {
				GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage(Icons.get(Icons.TALENT),
						perks[index].title(), perks[index].desc()));
			}

			@Override
			protected void onSelect(int index) {
				reincarnate(noneLeft ? null : perks[index]);
			}
		});
	}

	private static void reincarnate(Perk perk) {
		if (perk != null) SPDSettings.put(KEY_PERK + perk.name(), Math.min(Perk.MAX, perk.level() + 1));
		SPDSettings.put(KEY_COUNT, count() + 1);
		for (Content c : Content.values()) {
			if (c.rebirths == count()) com.shatteredpixel.shatteredpixeldungeon.utils.GLog.p(Messages.get(Rebirth.class, "unlocked", c.title()));
		}
		Dungeon.win(Amulet.class);
		Dungeon.deleteGame(GamesInProgress.curSlot, true);
		Badges.saveGlobal();
		Game.switchScene(RankingsScene.class);
	}

	/** 0.24: the lifespan ran out below nascent soul: the run ends in the wheel of rebirth, without a perk */
	static void ageOut() {
		Dungeon.fail(Lifespan.class);
		Dungeon.deleteGame(GamesInProgress.curSlot, true);
		Badges.saveGlobal();
		Game.switchScene(RankingsScene.class);
	}

	/** for the hero window: rebirths and perks so far, or null before the first */
	/** the unlock list for the rebirth prompt */
	public static String unlockList() {
		StringBuilder sb = new StringBuilder();
		for (Content c : Content.values()) {
			sb.append("\n").append(Messages.get(Rebirth.class, count() >= c.rebirths ? "content_done" : "content_todo",
					c.title(), c.rebirths));
		}
		return sb.toString();
	}

	public static String summary() {
		if (count() == 0) return null;
		StringBuilder sb = new StringBuilder(Messages.get(Rebirth.class, "summary", count()));
		for (Perk p : Perk.values()) {
			if (p.level() > 0) sb.append("\n").append(Messages.get(Rebirth.class, "summary_perk", p.title(), p.level()));
		}
		return sb.toString();
	}
}
