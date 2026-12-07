/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.levels.traps.Trap;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;

/** Xianxia: the gate of rebirth, the way into the samsara realm (see Samsara). Never wears out by stepping on it. */
public class SamsaraGate extends Trap {

	{
		color = VIOLET;
		shape = STARS;
		disarmedByActivation = false;
		canBeHidden = false;
	}

	@Override
	public void activate() {
		final Hero hero = Dungeon.hero;
		if (hero == null || hero.pos != pos) return;
		if (Samsara.cleared(Dungeon.depth)) {
			GLog.i(Messages.get(this, "spent"));
			return;
		}
		//traps go off on the actor thread: windows go to the render thread
		Game.runOnRenderThread(() -> GameScene.show(new WndOptions(Icons.get(Icons.TALENT),
				Messages.titleCase(name()), Messages.get(SamsaraGate.class, "offer"),
				Messages.get(SamsaraGate.class, "enter"), Messages.get(SamsaraGate.class, "leave")) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) Samsara.travel();
			}
		}));
	}
}
