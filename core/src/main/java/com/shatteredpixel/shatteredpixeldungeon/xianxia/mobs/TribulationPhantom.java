/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Qi;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Tribulation;

/** 0.24.6 (owner): the heart demon tribulation's phantom (심마겁). A weaker copy of the hero drawn like the mirror demon,
 *  without its braziers; the tribulation's lightning strikes it too, so luring it onto marked tiles is the trick. Its
 *  blow can't kill the hero (Tribulation.guard turns that into a failed tribulation). Slain = qi; gone when the
 *  tribulation ends. Gives no exp or drops. */
public class TribulationPhantom extends LowerEvents.MirrorDemon {

	{
		properties.remove(Char.Property.MINIBOSS);
		state = HUNTING;
	}

	public static TribulationPhantom make(Hero h, int realm){
		TribulationPhantom p = new TribulationPhantom();
		p.copy(h);
		p.HT = p.HP = Math.max(8, Math.round(h.HT * 0.3f));
		p.dmin = Math.max(1, Math.round(p.dmin * (0.4f + 0.03f * realm)));
		p.dmax = Math.max(p.dmin + 1, Math.round(p.dmax * (0.4f + 0.03f * realm)));
		p.EXP = 0;
		p.maxLvl = -1;
		return p;
	}

	@Override public boolean shielded() { return false; }

	@Override public float tintStrength() { return 0.75f; }

	@Override
	public void die(Object cause) {
		super.die(cause);
		Hero h = Dungeon.hero;
		if (h != null && h.isAlive() && Qi.get(h) != null){
			int gain = Math.max(3, Qi.get(h).max() / 4);
			Qi.get(h).gain(gain);
			if (h.sprite != null) h.sprite.showStatus(CharSprite.POSITIVE, Messages.get(Tribulation.class, "heart_slain_status", gain));
			GLog.p(Messages.get(Tribulation.class, "heart_slain"));
		}
	}

	/** quietly gone at the end of the tribulation */
	public static void vanishAll(){
		if (Dungeon.level == null) return;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
			if (m instanceof TribulationPhantom){
				m.destroy();
				if (m.sprite != null) m.sprite.killAndErase();
			}
		}
	}
}
