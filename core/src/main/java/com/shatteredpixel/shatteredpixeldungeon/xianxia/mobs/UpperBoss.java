/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.SpiritPill;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Xianxia: the upper realm's bosses, one per faction (floors 31, 36, 41; see UpperMobs). Each guards the
 * floor's way up (PASSIVE until the hero comes within 7 and is seen, or hurts it); while it lives the exit is
 * sealed (XianxiaHooks.transitionAllowed). Skills are telegraphed like the owner's Seven Sins region elites:
 * marked tiles land on the boss's next turn, or a skill comes in waves, one marked wave per turn.
 * Heavy blows are softened past HT/12.
 */
public abstract class UpperBoss extends UpperMob {

	{
		properties.add(Property.BOSS);
		HUNTING = new Hunting();
		state = PASSIVE;
		lootChance = 0;
	}

	protected static final int NONE = -1;

	protected int skill = NONE;
	protected int[] marked = new int[0];
	protected float skillCooldown = 2;
	private boolean greeted = false;

	/** 0.18: the hero stood on a marked tile when the skill was announced (a dodge if they're off it on release) */
	protected boolean heroMarked = false;

	protected int waveSkill = NONE;
	protected int[] waveMarked = null;
	protected ArrayList<int[]> waveQueue = new ArrayList<>();

	@Override
	protected void applyStats(boolean setHP) {
		if (setHP) {
			HT = Math.round((600 + 100 * tier) * hpFactor() * com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaChallenges.upperMight());
			HP = HT;
		}
		defenseSkill = Math.round((32 + tier) * defFactor());
		EXP = 150 + 10 * tier;
	}

	public boolean enraged() {
		return HP * 2 < HT;
	}

	protected abstract int skillCount();

	/** marks for a skill against the target; null = can't use it now, empty = no marks (a self skill) */
	protected abstract int[] prepare(int skill, Char target);

	/** waves for a skill; null = not a wave skill (prepare() is asked), empty = a wave skill but not now */
	protected int[][] prepareWaves(int skill, Char target) {
		return null;
	}

	protected abstract void release(int skill, int[] cells);

	protected abstract int cooldown(int skill);

	protected abstract String skillKey(int skill);

	protected int skillMin() { return Math.round(baseMin() * 1.1f); }
	protected int skillMax() { return Math.round(baseMax() * 1.2f); }

	protected boolean wavesRunning() {
		return waveMarked != null;
	}

	private void advanceWaves() {
		if (waveMarked == null) return;
		int[] landing = waveMarked;
		waveMarked = waveQueue.isEmpty() ? null : waveQueue.remove(0);
		int s = waveSkill;
		if (waveMarked != null) {
			for (int c : waveMarked) GameScene.targetedCell(c, 1f);
		} else {
			waveSkill = NONE;
		}
		release(s, landing);
	}

	private boolean seesHero() {
		return Dungeon.hero != null && Dungeon.hero.isAlive() && fieldOfView != null
				&& Dungeon.hero.pos < fieldOfView.length && fieldOfView[Dungeon.hero.pos]
				&& Dungeon.level.distance(pos, Dungeon.hero.pos) <= 7
				&& Dungeon.hero.invisible <= 0;
	}

	@Override
	protected boolean act() {
		if (state == PASSIVE && (alerted || seesHero())) {
			alerted = false;
			aggro(Dungeon.hero);
			target = Dungeon.hero.pos;
			state = HUNTING;
			notice();
		}
		boolean sealed = com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Talisman.Sealed.on(this);
		if (skill != NONE && (paralysed > 0 || state != HUNTING || sealed)) {
			skill = NONE;
			marked = new int[0];
		}
		if (paralysed <= 0 && !sealed && skillCooldown > 0) skillCooldown -= enraged() ? 1.34f : 1f;
		if (sealed && skillCooldown < 1) skillCooldown = 1; //0.11: sealed meridians, no skills
		advanceWaves();
		if (!isAlive()) return true;
		return super.act();
	}

	protected class Hunting extends Mob.Hunting {
		@Override
		public boolean act(boolean enemyInFOV, boolean justAlerted) {
			if (skill != NONE) {
				int s = skill;
				int[] cells = marked;
				skill = NONE;
				marked = new int[0];
				skillCooldown = cooldown(s);
				boolean dodged = heroMarked && Dungeon.hero != null && Dungeon.hero.isAlive() && !contains(cells, Dungeon.hero.pos);
				heroMarked = false;
				release(s, cells);
				if (dodged && lightningSkill(s)) com.shatteredpixel.shatteredpixeldungeon.xianxia.items.BossLoot.onTribulationDodge(Dungeon.hero);
				spend(TICK);
				return true;
			}
			if (skillCooldown <= 0 && !wavesRunning() && enemyInFOV && enemy != null && !isCharmedBy(enemy)) {
				int start = Random.Int(skillCount());
				for (int i = 0; i < skillCount(); i++) {
					int s = (start + i) % skillCount();
					int[][] waves = prepareWaves(s, enemy);
					if (waves != null && waves.length > 0 && waves[0].length > 0) {
						waveSkill = s;
						waveMarked = waves[0];
						waveQueue.clear();
						for (int w = 1; w < waves.length; w++) if (waves[w].length > 0) waveQueue.add(waves[w]);
						skillCooldown = cooldown(s) + waves.length;
						for (int c : waveMarked) GameScene.targetedCell(c, 1f);
						announce(s);
						spend(TICK);
						return true;
					}
					if (waves != null) continue;
					int[] cells = prepare(s, enemy);
					if (cells == null) continue;
					skill = s;
					marked = cells;
					heroMarked = contains(cells, enemy.pos) && enemy == Dungeon.hero;
					for (int c : cells) GameScene.targetedCell(c, 1f);
					announce(s);
					spend(TICK);
					return true;
				}
			}
			return super.act(enemyInFOV, justAlerted);
		}
	}

	protected static boolean contains(int[] cells, int c) {
		for (int x : cells) if (x == c) return true;
		return false;
	}

	/** 0.18: a heavenly lightning skill: dodging it counts as dodging a tribulation strike (BossLoot's wheel) */
	protected boolean lightningSkill(int s) {
		return false;
	}

	private void announce(int s) {
		if (sprite != null) {
			if (enemy != null) sprite.turnTo(pos, enemy.pos);
			sprite.showStatus(CharSprite.WARNING, Messages.get(this, "skill_" + skillKey(s)));
		}
		Sample.INSTANCE.play(Assets.Sounds.CHALLENGE, 0.6f, 1.3f);
		Dungeon.hero.interrupt();
	}

	// ---- shapes ----

	protected void addIfOpen(ArrayList<Integer> cells, int c) {
		if (c >= 0 && c < Dungeon.level.length() && !Dungeon.level.solid[c] && !cells.contains(c)) cells.add(c);
	}

	private static boolean inside(int x, int y) {
		return x >= 0 && y >= 0 && x < Dungeon.level.width() && y < Dungeon.level.height();
	}

	protected static int[] toArray(ArrayList<Integer> list) {
		int[] out = new int[list.size()];
		for (int i = 0; i < out.length; i++) out[i] = list.get(i);
		return out;
	}

	/** an X: both diagonals through the centre, r cells each way */
	protected int[] xCross(int center, int r) {
		ArrayList<Integer> cells = new ArrayList<>();
		addIfOpen(cells, center);
		int w = Dungeon.level.width();
		int cx = center % w, cy = center / w;
		for (int i = 1; i <= r; i++) {
			for (int[] d : new int[][]{{1, 1}, {1, -1}, {-1, 1}, {-1, -1}}) {
				int x = cx + d[0] * i, y = cy + d[1] * i;
				if (inside(x, y)) addIfOpen(cells, x + y * w);
			}
		}
		cells.remove((Integer) pos);
		return toArray(cells);
	}

	/** the row and the column through the centre, r cells each way */
	protected int[] crossLines(int center, int r) {
		ArrayList<Integer> cells = new ArrayList<>();
		addIfOpen(cells, center);
		int w = Dungeon.level.width();
		int cx = center % w, cy = center / w;
		for (int i = 1; i <= r; i++) {
			for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
				int x = cx + d[0] * i, y = cy + d[1] * i;
				if (inside(x, y)) addIfOpen(cells, x + y * w);
			}
		}
		cells.remove((Integer) pos);
		return toArray(cells);
	}

	/** every other tile within r (a chessboard): a step straight sideways is safe */
	protected int[] checker(int center, int r) {
		ArrayList<Integer> cells = new ArrayList<>();
		int w = Dungeon.level.width();
		int cx = center % w, cy = center / w;
		for (int dy = -r; dy <= r; dy++) {
			for (int dx = -r; dx <= r; dx++) {
				if (((dx + dy) & 1) != 0) continue;
				int x = cx + dx, y = cy + dy;
				if (inside(x, y)) addIfOpen(cells, x + y * w);
			}
		}
		cells.remove((Integer) pos);
		return toArray(cells);
	}

	/** the centre plus n random open tiles within r */
	protected int[] scatter(int center, int r, int n) {
		ArrayList<Integer> cells = new ArrayList<>();
		addIfOpen(cells, center);
		ArrayList<Integer> pool = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++) {
			if (c != center && c != pos && Dungeon.level.distance(center, c) <= r) addIfOpen(pool, c);
		}
		while (n-- > 0 && !pool.isEmpty()) cells.add(pool.remove(Random.Int(pool.size())));
		cells.remove((Integer) pos);
		return toArray(cells);
	}

	/** a ring around this boss: tiles at distance rIn..rOut */
	protected int[] donut(int rIn, int rOut) {
		ArrayList<Integer> cells = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++) {
			int d = Dungeon.level.distance(pos, c);
			if (d >= rIn && d <= rOut) addIfOpen(cells, c);
		}
		return toArray(cells);
	}

	/** the straight line from this boss toward the target, up to len tiles, stopped by walls */
	protected int[] line(int target, int len) {
		ArrayList<Integer> cells = new ArrayList<>();
		Ballistica b = new Ballistica(pos, target, Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID);
		for (int i = 1; i < b.path.size() && i <= len; i++) {
			int c = b.path.get(i);
			if (Dungeon.level.solid[c]) break;
			addIfOpen(cells, c);
		}
		return toArray(cells);
	}

	/** grows by one tile (4-way) per wave from the centre, n waves, cumulative */
	protected int[][] diamondWaves(int center, int n) {
		int[][] out = new int[n][];
		ArrayList<Integer> area = new ArrayList<>();
		addIfOpen(area, center);
		for (int w = 0; w < n; w++) {
			if (w > 0) {
				ArrayList<Integer> grow = new ArrayList<>();
				for (int c : area) {
					for (int d : PathFinder.NEIGHBOURS4) {
						if (!area.contains(c + d)) addIfOpen(grow, c + d);
					}
				}
				area.addAll(grow);
			}
			ArrayList<Integer> wave = new ArrayList<>(area);
			wave.remove((Integer) pos);
			out[w] = toArray(wave);
		}
		return out;
	}

	/** rings rolling outward from this boss: wave k hits the tiles at distance from+k */
	protected int[][] ringWaves(int from, int to) {
		int[][] out = new int[to - from + 1][];
		for (int r = from; r <= to; r++) {
			ArrayList<Integer> wave = new ArrayList<>();
			for (int c = 0; c < Dungeon.level.length(); c++) {
				if (Dungeon.level.distance(pos, c) == r) addIfOpen(wave, c);
			}
			out[r - from] = toArray(wave);
		}
		return out;
	}

	/** a 3-wide band rolling toward the target, step tiles per wave, len tiles in all; walls stop it */
	protected int[][] bandWaves(int target, int len, int step) {
		int w = Dungeon.level.width();
		double ax = target % w - pos % w, ay = target / w - pos / w;
		double alen = Math.hypot(ax, ay);
		if (alen == 0) return new int[0][];
		ax /= alen;
		ay /= alen;
		ArrayList<int[]> waves = new ArrayList<>();
		for (int i = 1; i <= len; i += step) {
			ArrayList<Integer> wave = new ArrayList<>();
			for (int c = 0; c < Dungeon.level.length(); c++) {
				if (c == pos || Dungeon.level.distance(pos, c) > len + 1) continue;
				double bx = c % w - pos % w, by = c / w - pos / w;
				double along = bx * ax + by * ay, across = Math.abs(bx * ay - by * ax);
				if (along <= i - 0.5 || along > i + step - 0.5 || across > 1.0) continue;
				Ballistica b = new Ballistica(pos, c, Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID);
				int at = b.path.indexOf(c);
				if (at < 0 || at > b.dist) continue;
				addIfOpen(wave, c);
			}
			if (wave.isEmpty()) break;
			waves.add(toArray(wave));
		}
		return waves.toArray(new int[0][]);
	}

	/** hits whoever stands on a cell (not this boss's side) for a skill roll x mult minus armor */
	protected Char strike(int cell, float mult) {
		Char ch = Actor.findChar(cell);
		if (ch == null || ch == this || ch.alignment == alignment) return null;
		if (ch == Dungeon.hero && LowerBosses.CalamityDodge.consume(Dungeon.hero)) return null; //0.18: tribulation-dodging qi
		int dmg = Math.max(0, Math.round(Random.NormalIntRange(skillMin(), skillMax()) * mult) - ch.drRoll());
		ch.damage(dmg, this);
		if (ch.sprite != null) ch.sprite.flash();
		if (ch == Dungeon.hero && !ch.isAlive()) {
			Dungeon.fail(this);
			GLog.n(Messages.get(UpperBoss.class, "skill_kill", name()));
		}
		return ch;
	}

	/** free open cells next to this boss, for summons */
	protected ArrayList<Integer> freeNeighbours() {
		ArrayList<Integer> out = new ArrayList<>();
		for (int d : PathFinder.NEIGHBOURS8) {
			int c = pos + d;
			if (Dungeon.level.passable[c] && Actor.findChar(c) == null) out.add(c);
		}
		return out;
	}

	protected void summon(Mob m, int cell) {
		m.pos = cell;
		m.state = m.HUNTING;
		GameScene.add(m, 1f);
		if (Dungeon.hero != null) m.aggro(Dungeon.hero);
		if (m.sprite != null) m.sprite.alpha(0.2f);
		if (m.sprite != null) m.sprite.parent.add(new com.watabou.noosa.tweeners.AlphaTweener(m.sprite, 1f, 0.3f));
	}

	@Override
	public void notice() {
		super.notice();
		if (!BossHealthBar.isAssigned()) BossHealthBar.assignBoss(this);
		if (!greeted) {
			greeted = true;
			yell(Messages.get(this, "notice"));
		}
	}

	@Override
	public void damage(int dmg, Object src) {
		int threshold = softThreshold();
		if (dmg > threshold) dmg = threshold + (int) (Math.sqrt(8 * (dmg - threshold) + 1) - 1) / 2;
		boolean wasEnraged = enraged();
		super.damage(dmg, src);
		if (isAlive() && !wasEnraged && enraged()) {
			BossHealthBar.bleed(true);
			String line = enragedLine();
			if (line != null) yell(line);
			onEnraged();
		}
	}

	protected void onEnraged() {
	}

	/** heavy blows past this are softened */
	protected int softThreshold() {
		return Math.max(12, HT / 12);
	}

	protected String enragedLine() {
		return Messages.get(this, "enraged");
	}

	@Override
	public void die(Object cause) {
		super.die(cause);
		yell(Messages.get(this, "defeated"));
		dropRewards();
		//its minions scatter with it
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m instanceof Jiangshi || m.buff(BossMinion.class) != null) m.die(null);
		}
		LevelTransition exit = Dungeon.level.getTransition(LevelTransition.Type.REGULAR_EXIT);
		if (exit != null) GLog.p(Messages.get(UpperBoss.class, "unsealed"));
	}

	protected void dropRewards() {
		if (com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaChallenges.pillsAllowed()) Dungeon.level.drop(new SpiritPill().quantity(3), pos).sprite.drop();
		Dungeon.level.drop(new ScrollOfUpgrade(), pos).sprite.drop();
		Dungeon.level.drop(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.DaoLoot.random(Dungeon.depth, 1), pos).sprite.drop();
		Dungeon.level.drop(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Treasure.random(Dungeon.depth, 1), pos).sprite.drop();
		if (com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaChallenges.pillsAllowed()) Dungeon.level.drop(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.precious(), pos).sprite.drop();
		Dungeon.level.drop(Generator.random(Generator.Category.RING), pos).sprite.drop();
		com.shatteredpixel.shatteredpixeldungeon.items.Item recipe = com.shatteredpixel.shatteredpixeldungeon.xianxia.items.RecipeScroll.random(-1); //0.21: a secret recipe
		if (recipe != null) com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaHooks.dropAt(recipe, pos);
	}

	/** marks a boss's summon (vanishes with the boss, gives nothing) */
	public static class BossMinion extends com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff {
		{
			revivePersists = true;
		}
	}

	protected void markMinion(UpperMob m) {
		com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff.affect(m, BossMinion.class);
		m.noRewards();
	}

	protected int countMinions() {
		int n = 0;
		for (Mob m : Dungeon.level.mobs) {
			if (m.isAlive() && (m instanceof Jiangshi || m.buff(BossMinion.class) != null)) n++;
		}
		return n;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put("skill", skill);
		bundle.put("marked", marked);
		bundle.put("skill_cd", skillCooldown);
		bundle.put("greeted", greeted);
		bundle.put("hero_marked", heroMarked);
		bundle.put("wave_skill", waveSkill);
		if (waveMarked != null) bundle.put("wave_marked", waveMarked);
		bundle.put("wave_count", waveQueue.size());
		for (int i = 0; i < waveQueue.size(); i++) bundle.put("wave_" + i, waveQueue.get(i));
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		skill = bundle.getInt("skill");
		marked = bundle.getIntArray("marked");
		if (marked == null) marked = new int[0];
		skillCooldown = bundle.getFloat("skill_cd");
		greeted = bundle.getBoolean("greeted");
		heroMarked = bundle.getBoolean("hero_marked");
		waveSkill = bundle.contains("wave_skill") ? bundle.getInt("wave_skill") : NONE;
		waveMarked = bundle.contains("wave_marked") ? bundle.getIntArray("wave_marked") : null;
		waveQueue.clear();
		int wc = bundle.getInt("wave_count");
		for (int i = 0; i < wc; i++) waveQueue.add(bundle.getIntArray("wave_" + i));
		if (waveMarked == null) waveSkill = NONE;
		if (state == HUNTING) {
			BossHealthBar.assignBoss(this);
			if (enraged()) BossHealthBar.bleed(true);
		}
	}
}
