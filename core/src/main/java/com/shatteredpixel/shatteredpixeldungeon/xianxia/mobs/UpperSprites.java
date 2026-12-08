/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BatSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GhoulSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GuardSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RipperSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ScorpioSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SeniorSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.StatueSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SuccubusSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ThiefSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.WarlockSprite;

/**
 * Xianxia: placeholder looks for the upper realm's monsters until they get their own art: vanilla sprites
 * tinted (and sometimes scaled) by the mob. None of these calls zap(): WarlockSprite casts its char there.
 */
public class UpperSprites {

	public interface Tinted {
		int tintColor();
		default float tintStrength() { return 0.5f; }
		float tintScale();
	}

	static void apply(com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite s, Char ch, boolean scale) {
		if (!(ch instanceof Tinted)) return;
		Tinted t = (Tinted) ch;
		s.tint(t.tintColor(), t.tintStrength());
		if (scale) s.scale.set(t.tintScale());
	}

	public static class Statue extends StatueSprite {
		@Override public void link(Char ch) { super.link(ch); apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); apply(this, ch, false); }
	}

	public static class Thief extends ThiefSprite {
		@Override public void link(Char ch) { super.link(ch); apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); apply(this, ch, false); }
	}

	public static class Guard extends GuardSprite {
		@Override public void link(Char ch) { super.link(ch); apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); apply(this, ch, false); }
	}

	public static class Senior extends SeniorSprite {
		@Override public void link(Char ch) { super.link(ch); apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); apply(this, ch, false); }
	}

	public static class Warlock extends WarlockSprite {
		@Override public void link(Char ch) { super.link(ch); apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); apply(this, ch, false); }
	}

	public static class Ghoul extends GhoulSprite {
		@Override public void link(Char ch) { super.link(ch); apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); apply(this, ch, false); }
	}

	public static class Ripper extends RipperSprite {
		@Override public void link(Char ch) { super.link(ch); apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); apply(this, ch, false); }
	}

	public static class Succubus extends SuccubusSprite {
		@Override public void link(Char ch) { super.link(ch); apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); apply(this, ch, false); }
	}

	public static class Bat extends BatSprite {
		@Override public void link(Char ch) { super.link(ch); apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); apply(this, ch, false); }
	}

	public static class Scorpio extends ScorpioSprite {
		@Override public void link(Char ch) { super.link(ch); apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); apply(this, ch, false); }
	}
	public static class Rat extends com.shatteredpixel.shatteredpixeldungeon.sprites.RatSprite {
		@Override public void link(Char ch) { super.link(ch); apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); apply(this, ch, false); }
	}

	public static class Lasher extends com.shatteredpixel.shatteredpixeldungeon.sprites.RotLasherSprite {
		@Override public void link(Char ch) { super.link(ch); apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); apply(this, ch, false); }
	}

	public static class Brute extends com.shatteredpixel.shatteredpixeldungeon.sprites.BruteSprite {
		@Override public void link(Char ch) { super.link(ch); apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); apply(this, ch, false); }
	}

	public static class Shaman extends com.shatteredpixel.shatteredpixeldungeon.sprites.ShamanSprite.Purple {
		@Override public void link(Char ch) { super.link(ch); apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); apply(this, ch, false); }
	}

	public static class Skeleton extends com.shatteredpixel.shatteredpixeldungeon.sprites.SkeletonSprite {
		@Override public void link(Char ch) { super.link(ch); apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); apply(this, ch, false); }
	}

	public static class Wraith extends com.shatteredpixel.shatteredpixeldungeon.sprites.WraithSprite {
		@Override public void link(Char ch) { super.link(ch); apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); apply(this, ch, false); }
	}

	public static class Golem extends com.shatteredpixel.shatteredpixeldungeon.sprites.GolemSprite {
		@Override public void link(Char ch) { super.link(ch); apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); apply(this, ch, false); }
	}

	public static class Slime extends com.shatteredpixel.shatteredpixeldungeon.sprites.SlimeSprite {
		@Override public void link(Char ch) { super.link(ch); apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); apply(this, ch, false); }
	}

	public static class Necro extends com.shatteredpixel.shatteredpixeldungeon.sprites.NecromancerSprite {
		@Override public void link(Char ch) { super.link(ch); apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); apply(this, ch, false); }
	}

	public static class Piranha extends com.shatteredpixel.shatteredpixeldungeon.sprites.PiranhaSprite {
		@Override public void link(Char ch) { super.link(ch); apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); apply(this, ch, false); }
	}

	public static class Gnoll extends com.shatteredpixel.shatteredpixeldungeon.sprites.GnollSprite {
		@Override public void link(Char ch) { super.link(ch); apply(this, ch, true); }
		@Override public void resetColor() { super.resetColor(); apply(this, ch, false); }
	}
}
