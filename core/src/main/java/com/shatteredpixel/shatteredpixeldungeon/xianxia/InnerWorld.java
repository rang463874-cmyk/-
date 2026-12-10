/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Spear;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WornShortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingStone;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.ArtSpirit;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.SpiritSummon;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

/**
 * Xianxia 0.19 (owner): 심상 세계, the inner world where a combat art's trial is fought. Starting the trial takes the
 * hero to a side floor (branch BRANCH, same depth, rebuilt for every trial) with the art's phantom (mobs/ArtSpirit).
 * Nobody dies here: a blow that would kill expels the hero instead (the trial fails, HP at least a fifth). Beating
 * the phantom (or, for guard and movement, meeting its rule) passes the trial. Either way the hero comes back to
 * the very tile the trial started from. The stairs give up the trial.
 */
public class InnerWorld {

	public static final int BRANCH = 9;

	/** the trial in progress: where to come back to */
	public static class Trial extends Buff {
		{
			revivePersists = true;
		}

		public int art, depth, branch, pos;
		public boolean leaving = false;

		@Override
		public boolean act() {
			diactivate();
			return true;
		}

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("art", art); b.put("depth", depth); b.put("branch", branch); b.put("pos", pos);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			art = b.getInt("art"); depth = b.getInt("depth"); branch = b.getInt("branch"); pos = b.getInt("pos");
		}
	}

	public static boolean active() {
		return Dungeon.branch == BRANCH && Dungeon.level instanceof Hall;
	}

	public static Art art() {
		Trial t = Dungeon.hero == null ? null : Dungeon.hero.buff(Trial.class);
		return t == null ? Art.SWORD : Art.values()[Math.max(0, Math.min(Art.values().length - 1, t.art))];
	}

	/** only from a quiet moment on a normal floor */
	public static boolean canEnter() {
		Hero h = Dungeon.hero;
		return h != null && Dungeon.level != null && Dungeon.branch != BRANCH && !Dungeon.level.locked
				&& h.visibleEnemies() == 0 && h.buff(Trial.class) == null;
	}

	public static void enter(Hero h, Art a) {
		Trial t = Buff.affect(h, Trial.class);
		t.art = a.ordinal();
		t.depth = Dungeon.depth;
		t.branch = Dungeon.branch;
		t.pos = h.pos;
		t.leaving = false;
		Dungeon.generatedLevels.remove(Integer.valueOf(Dungeon.depth + 1000 * BRANCH)); //a fresh hall every time
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = Dungeon.depth;
		InterlevelScene.returnBranch = BRANCH;
		InterlevelScene.returnPos = Hall.arrivalCell();
		Game.switchScene(InterlevelScene.class);
	}

	/** the duel is over: back to where the trial began */
	public static void exit(Hero h, boolean won) {
		if (h == null) return;
		Trial t = h.buff(Trial.class);
		if (t == null || t.leaving) return;
		t.leaving = true;
		ArtsBook.get(h).onInnerResult(won);
		if (!won) h.HP = Math.max(h.HP, Math.max(1, h.HT / 5));
		//the inner beast and anything else of this place stays behind
		if (Dungeon.level != null) {
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (m instanceof InnerBeast || m instanceof ArtSpirit) {
					Dungeon.level.mobs.remove(m);
					Actor.remove(m);
				}
			}
		}
		int depth = t.depth, branch = t.branch, pos = t.pos;
		t.detach();
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = depth;
		InterlevelScene.returnBranch = branch;
		InterlevelScene.returnPos = pos;
		Game.switchScene(InterlevelScene.class);
	}

	/** XianxiaHooks.heroDamageTaken: a blow that would kill expels instead */
	public static int guard(Hero h, int dmg) {
		if (dmg < h.HP || h.buff(Trial.class) == null || Dungeon.branch != BRANCH) return dmg;
		GLog.n(Messages.get(InnerWorld.class, "expelled"));
		exit(h, false); //sets HP to at least a fifth
		return 0;
	}

	/** the stairs: give the trial up */
	public static void askForfeit() {
		Game.runOnRenderThread(() -> GameScene.show(new WndOptions(Messages.get(InnerWorld.class, "forfeit_title"),
				Messages.get(InnerWorld.class, "forfeit"), Messages.get(InnerWorld.class, "forfeit_yes"),
				Messages.get(InnerWorld.class, "forfeit_no")) {
			@Override
			protected void onSelect(int index) {
				if (index == 0) exit(Dungeon.hero, false);
			}
		}));
	}

	private static final Object BLOOD_SEA = new Object();
	private static int seaTurn = 0;

	/** every hero turn: the blood sea drains */
	public static void tick(Hero h) {
		if (!active() || h.buff(Trial.class) == null || art() != Art.BLOOD) return;
		if (++seaTurn % 2 == 0) h.damage(Math.max(1, Math.round(h.HT * 0.03f)), BLOOD_SEA);
	}

	/** the beast trial's companion: lives as long as the duel */
	public static class InnerBeast extends SpiritSummon.Golem {
		{ spriteClass = com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.NpcSprites.InnerBeast.class; }
		@Override
		protected boolean act() {
			life = 999;
			return super.act();
		}

		@Override
		public String name() {
			return Messages.get(InnerWorld.class, "beast_name");
		}

		@Override
		public String description() {
			return Messages.get(InnerWorld.class, "beast_desc");
		}

		@Override
		public int tintColor() {
			return 0x70c060;
		}
	}

	/** the hall of the inner world: a round floor in a dark void, the phantom in the middle */
	public static class Hall extends Level {

		private static final int W = 17, H = 17;
		private static final int LEFT = 2, TOP = 2, RIGHT = 14, BOTTOM = 14;

		{
			color1 = 0x202040;
			color2 = 0x6080c0;
			viewDistance = 9;
		}

		public static int arrivalCell() {
			return (BOTTOM - 1) * W + W / 2;
		}

		private static int portalCell() {
			return (BOTTOM + 1) * W + W / 2;
		}

		private static int centerCell() {
			return ((TOP + BOTTOM) / 2 - 1) * W + W / 2;
		}

		@Override
		public String tilesTex() {
			return Assets.Environment.TILES_HALLS;
		}

		@Override
		public String waterTex() {
			return Assets.Environment.WATER_HALLS;
		}

		@Override
		protected boolean build() {
			setSize(W, H);
			for (int i = 0; i < length(); i++) map[i] = Terrain.WALL;
			int cx = W / 2, cy = (TOP + BOTTOM) / 2 - 1;
			boolean blood = art() == Art.BLOOD;
			for (int y = TOP; y <= BOTTOM; y++) {
				for (int x = LEFT; x <= RIGHT; x++) {
					int dx = x - cx, dy = y - cy;
					int r2 = dx * dx + dy * dy;
					if (r2 > 46) continue;
					map[y * W + x] = blood ? (Random.Int(3) == 0 ? Terrain.EMPTY : Terrain.WATER)
							: (Random.Int(6) == 0 ? Terrain.EMPTY_DECO : Terrain.EMPTY_SP);
				}
			}
			for (int y = cy; y <= BOTTOM + 1; y++) if (map[y * W + cx] == Terrain.WALL) map[y * W + cx] = Terrain.EMPTY;
			map[centerCell()] = Terrain.EMPTY_SP;
			map[portalCell()] = Terrain.ENTRANCE;
			transitions.add(new LevelTransition(this, portalCell(), LevelTransition.Type.BRANCH_ENTRANCE,
					Dungeon.depth, 0, LevelTransition.Type.REGULAR_EXIT));
			return true;
		}

		@Override
		public Mob createMob() {
			return null;
		}

		@Override
		protected void createMobs() {
			Hero h = Dungeon.hero;
			if (h == null) return;
			Art a = art();
			ArtSpirit spirit = new ArtSpirit();
			spirit.setup(h, a, ArtsBook.get(h).rank(a));
			spirit.pos = centerCell();
			mobs.add(spirit);
			if (a == Art.BEAST) {
				InnerBeast beast = new InnerBeast();
				beast.setup(h, 1.3f);
				beast.pos = arrivalCell() - 1;
				mobs.add(beast);
			}
		}

		@Override
		public Actor addRespawner() {
			return null;
		}

		@Override
		protected void createItems() {
			//the tools of the art, if the hero brought none
			switch (art()) {
				case SWORD: drop(new WornShortsword().identify(), arrivalCell() + 1); break;
				case WEAPONRY: drop(new Spear().identify(), arrivalCell() + 1); break;
				case HIDDEN_WEAPON: drop(new ThrowingStone().quantity(6).identify(), arrivalCell() + 1); break;
				default: break;
			}
		}

		@Override
		public int randomRespawnCell(Char ch) {
			return arrivalCell() - W;
		}
	}
}
