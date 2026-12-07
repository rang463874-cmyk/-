/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;

/**
 * Xianxia: 도전 모드 (cultivation challenges), unlocked by rebirth (Rebirth.Content.CHALLENGES). They are ordinary
 * challenge bits (Challenges.HEAVEN_WRATH..UPPER_MIGHT, 512 and up) picked in the vanilla challenge window, which
 * only shows them once unlocked. The rules are read here.
 */
public class XianxiaChallenges {

	public static boolean on(int mask) {
		return Dungeon.isChallenged(mask);
	}

	/** tribulation lightning x1.5 */
	public static float tribulationMult() { return on(Challenges.HEAVEN_WRATH) ? 1.5f : 1f; }

	/** max qi halved */
	public static float qiMult() { return on(Challenges.DRY_MERIDIANS) ? 0.5f : 1f; }

	/** no spirit pills anywhere */
	public static boolean pillsAllowed() { return !on(Challenges.NO_PILLS); }

	/** meditation at half speed */
	public static float meditationMult() { return on(Challenges.MORTAL_DUST) ? 0.5f : 1f; }

	/** upper-realm enemies +30% HP and damage */
	public static float upperMight() { return on(Challenges.UPPER_MIGHT) ? 1.3f : 1f; }

	/** for the manual: the active cultivation challenges, or null */
	public static String summary() {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < Challenges.MASKS.length; i++) {
			if (Challenges.MASKS[i] < Challenges.HEAVEN_WRATH || !on(Challenges.MASKS[i])) continue;
			sb.append("\n- ").append(Messages.get(Challenges.class, Challenges.NAME_IDS[i]));
		}
		return sb.length() == 0 ? null : Messages.get(XianxiaChallenges.class, "summary") + sb;
	}
}
