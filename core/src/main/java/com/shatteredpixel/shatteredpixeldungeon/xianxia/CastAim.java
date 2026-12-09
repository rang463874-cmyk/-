package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.watabou.noosa.Image;
import com.watabou.noosa.ui.Component;

//Xianxia: aiming for targeted techniques and spells (owner, Dec 9 2026), like a thrown weapon's quickslot: while the
//cell selector is open, a crosshair sits on the auto-picked target (the last target if still fair game, else the
//nearest visible enemy) and tapping the same quick-cast button again fires at it. Tapping a tile still works too.
public class CastAim {

	private static Object source = null;   //the Technique or Spell being aimed
	private static Char target = null;
	private static Image mark = null;
	private static Image buttonMark = null;

	public static Char autoTarget() {
		Hero hero = Dungeon.hero;
		if (hero == null || Dungeon.level == null) return null;
		Char last = QuickSlotButton.lastTarget;
		if (valid(last)) return last;
		Char best = null;
		for (Char ch : Actor.chars()) {
			if (!valid(ch)) continue;
			if (best == null || Dungeon.level.distance(hero.pos, ch.pos) < Dungeon.level.distance(hero.pos, best.pos)) {
				best = ch;
			}
		}
		return best;
	}

	private static boolean valid(Char ch) {
		return ch != null && ch != Dungeon.hero && Actor.chars().contains(ch) && ch.isAlive()
				&& ch.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[ch.pos]
				&& !Char.hasProp(ch, Char.Property.OBJECT) && ch.sprite != null;
	}

	/** call right after opening the cell selector for `src` */
	public static void start(Object src) {
		stop();
		if (!GameScene.isSelectingCell()) return;
		Char t = autoTarget();
		if (t == null) return;
		source = src;
		target = t;
		QuickSlotButton.target(t);   //remembers it and shows its health bar
		//fresh images each time: a killed Gizmo never draws again once re-added
		mark = Icons.TARGET.get();
		if (t.sprite.parent != null) {
			t.sprite.parent.addToFront(mark);
			mark.point(t.sprite.center(mark));
		}
	}

	public static boolean aiming(Object src) {
		return source != null && source == src && target != null;
	}

	/** a crosshair on the button that fires the aimed cast */
	public static void markButton(Component b) {
		if (buttonMark != null) {
			buttonMark.remove();
			buttonMark.destroy();
		}
		buttonMark = Icons.TARGET.get();
		if (b.parent != null) {
			b.parent.addToFront(buttonMark);
			buttonMark.x = b.left() + (b.width() - buttonMark.width()) / 2f;
			buttonMark.y = b.top() + (b.height() - buttonMark.height()) / 2f;
		}
	}

	/** second tap: fire `src` at the auto-picked target. True if it did. */
	public static boolean fire(Object src) {
		if (!aiming(src) || !GameScene.isSelectingCell() || !valid(target)) return false;
		Char t = target;
		int cell = QuickSlotButton.autoAim(t);
		if (cell == -1) cell = t.pos;
		stop();
		GameScene.handleCell(cell);
		return true;
	}

	public static void stop() {
		source = null;
		target = null;
		if (mark != null) {
			mark.remove();
			mark.destroy();
			mark = null;
		}
		if (buttonMark != null) {
			buttonMark.remove();
			buttonMark.destroy();
			buttonMark = null;
		}
	}

	/** every frame (from QuickCastBar.update): drop the marks once the selector closes, follow the target */
	public static void update() {
		if (source == null) return;
		if (!GameScene.isSelectingCell() || !valid(target)) {
			stop();
			return;
		}
		if (mark != null && target.sprite != null) {
			if (mark.parent != target.sprite.parent && target.sprite.parent != null) {
				mark.remove();
				target.sprite.parent.addToFront(mark);
			}
			mark.point(target.sprite.center(mark));
		}
	}
}
