/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.BossArenaLevel;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.DaoBook;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Qi;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Spell;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.SpiritRoot;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Talisman;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Xianxia 0.18: the owner's five lower-realm bosses, replacing the vanilla ones (names and lines as given, numbers
 * Claude's): 부패 용맥의 탕괴 (5, Goo), 기문 둔갑 도사 (10, Tengu), 천공 고철 영괴 (15, DM-300), 만혼 혈제 (20, the dwarf
 * king), 겁화 천존 (25, Yog-Dzewa). Their arena is BossArenaLevel.
 */
public class LowerBosses {

	public static Mob forDepth(int depth) {
		switch (depth) {
			case 5: return new RotMire();
			case 10: return new QimenDaoist();
			case 15: return new IronPuppet();
			case 20: return new BloodSacrifice();
			case 25: return new CalamitySovereign();
			default: return null;
		}
	}

	public static final Class<?>[] ALL = {RotMire.class, QimenDaoist.class, IronPuppet.class, BloodSacrifice.class,
			CalamitySovereign.class};

	private static Hero hero() {
		return Dungeon.hero;
	}

	private static void qi(float amount) {
		Hero h = hero();
		if (h == null || Qi.get(h) == null) return;
		Qi.get(h).gain(amount);
	}

	private static void status(Char ch, int color, String text) {
		if (ch != null && ch.sprite != null) ch.sprite.showStatus(color, text);
	}

	private static void burst(int cell, com.watabou.noosa.particles.Emitter.Factory f, int n) {
		if (Dungeon.level != null && cell >= 0 && cell < Dungeon.level.length()) CellEmitter.get(cell).burst(f, n);
	}

	private static ArrayList<Integer> square(int center, int r) {
		ArrayList<Integer> out = new ArrayList<>();
		int w = Dungeon.level.width();
		int cx = center % w, cy = center / w;
		for (int dy = -r; dy <= r; dy++) {
			for (int dx = -r; dx <= r; dx++) {
				int x = cx + dx, y = cy + dy;
				if (x < 0 || y < 0 || x >= w || y >= Dungeon.level.height()) continue;
				int c = x + y * w;
				if (!Dungeon.level.solid[c] && !out.contains(c)) out.add(c);
			}
		}
		return out;
	}

	private static void minion(LowerMob m) {
		Buff.affect(m, UpperBoss.BossMinion.class);
		m.noRewards();
	}

	// =====================================================================
	// 5: 부패 용맥의 탕괴 (腐脈 塘怪)
	// =====================================================================

	/** 탁기 오염: qi costs x1.5 (Qi.pay, through BossLoot.qiCost) */
	public static class Turbid extends FlavourBuff {
		public static final float DURATION = 3f;
		{
			type = buffType.NEGATIVE;
			announced = true;
		}
		@Override public int icon() { return BuffIndicator.POISON; }
		@Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(0.5f, 0.45f, 0.2f); }
		@Override public float iconFadePercent() { return Math.max(0, (DURATION - visualcooldown()) / DURATION); }
		public static boolean on(Char ch) { return ch != null && ch.buff(Turbid.class) != null; }
	}

	public static class RotMire extends LowerBoss {
		{ spriteClass = NpcSprites.RotMire.class; }
		private static final int CONDENSE = 0, SPIT = 1;
		private boolean broken = false;
		private boolean hinted = false;
		@Override public Faction faction() { return Faction.YAO; }
		@Override public int tintColor() { return 0x5A6A20; }
		@Override public float tintScale() { return 1.7f; }
		@Override protected int skillCount() { return 2; }
		@Override protected String skillKey(int s) { return s == CONDENSE ? "condense" : "spit"; }
		@Override protected int cooldown(int s) { return s == CONDENSE ? 4 : 3; }

		@Override protected int[] prepare(int s, Char target) {
			if (s == SPIT) return Dungeon.level.distance(pos, target.pos) >= 2 ? line(target.pos, 6) : null;
			if (Dungeon.level.distance(pos, target.pos) > 4) return null;
			ArrayList<Integer> cells = square(pos, 1);
			if (enraged()) {
				//a second burst from a pool by the hero (never centred on the hero)
				ArrayList<Integer> pools = new ArrayList<>();
				for (int c : square(target.pos, 2)) {
					if (c != target.pos && Dungeon.level.water[c]) pools.add(c);
				}
				if (!pools.isEmpty()) {
					for (int c : square(Random.element(pools), 1)) if (!cells.contains(c)) cells.add(c);
				}
			}
			cells.remove((Integer) pos);
			broken = false;
			if (!hinted) {
				hinted = true;
				GLog.w(Messages.get(RotMire.class, "hint"));
			}
			return toArray(cells);
		}

		@Override protected void release(int s, int[] cells) {
			if (s == SPIT) {
				com.shatteredpixel.shatteredpixeldungeon.xianxia.BossFx.play(1, pos, cells);
				for (int c : cells) {
					Char ch = strike(c, 0.8f);
					if (ch != null && ch.isAlive()) Buff.affect(ch, Ooze.class).set(Ooze.DURATION);
					burst(c, Speck.factory(Speck.STENCH), 2);
				}
				return;
			}
			Hero h = hero();
			if (broken || (h != null && h.isAlive() && Dungeon.level.map[h.pos] == Terrain.EMPTY_SP)) {
				broken = false;
				status(this, CharSprite.NEUTRAL, Messages.get(RotMire.class, "broken"));
				qi(6 + Dungeon.depth / 2f);
				GLog.p(Messages.get(RotMire.class, "purified"));
				if (sprite != null) sprite.emitter().burst(Speck.factory(Speck.STEAM), 6);
				return;
			}
			com.shatteredpixel.shatteredpixeldungeon.xianxia.BossFx.play(1, pos, cells);
			for (int c : cells) {
				Char ch = strike(c, 1.25f);
				if (ch == hero() && ch.isAlive()) Buff.prolong(ch, Turbid.class, Turbid.DURATION);
				burst(c, Speck.factory(Speck.TOXIC), 3);
			}
			Sample.INSTANCE.play(Assets.Sounds.BLAST, 0.7f);
		}

		@Override
		public void damage(int dmg, Object src) {
			//water or wood qi breaks the condensing turbid qi
			if (skill == CONDENSE && !broken && isAlive()) {
				boolean pure = false;
				if (src instanceof Spell) {
					SpiritRoot.Element e = ((Spell) src).element;
					pure = e == SpiritRoot.Element.WATER || e == SpiritRoot.Element.WOOD || e == SpiritRoot.Element.ICE;
				} else if (src == hero()) {
					SpiritRoot r = SpiritRoot.get(hero());
					pure = r != null && (r.has(SpiritRoot.Element.WATER) || r.has(SpiritRoot.Element.WOOD));
				}
				if (pure) broken = true;
			}
			super.damage(dmg, src);
		}

		@Override
		protected boolean act() {
			//like the old goo: it mends itself in the pool
			if (isAlive() && HP < HT && Dungeon.level.water[pos] && state == HUNTING) {
				HP = Math.min(HT, HP + 1);
				if (sprite != null && Random.Int(3) == 0) sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
			}
			return super.act();
		}

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("broken", broken); b.put("hinted", hinted); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); broken = b.getBoolean("broken"); hinted = b.getBoolean("hinted"); }
	}

	// =====================================================================
	// 10: 기문 둔갑 도사 (奇門 遁甲 道士)
	// =====================================================================

	public static class QimenDaoist extends LowerBoss {
		{ spriteClass = NpcSprites.Qimen.class; }
		private static final int GATE = 0, TALISMAN = 1;
		/** the gate it stands at: 0 휴 1 생 2 상 3 두 4 경(景) 5 사 6 경(驚) 7 개 */
		private int gate = 4;
		private int jumps = 0;
		@Override public Faction faction() { return Faction.ORTHODOX; }
		@Override public int tintColor() { return 0x6048B0; }
		@Override public float tintScale() { return 1.3f; }
		@Override protected int skillCount() { return 2; }
		@Override protected String skillKey(int s) { return s == GATE ? "gate_" + gate : "talisman"; }
		@Override protected int cooldown(int s) { return s == GATE ? 4 : 3; }

		private boolean waveGate() { return gate == 6 || gate == 7; }

		@Override protected int[] prepare(int s, Char target) {
			if (s == TALISMAN) return Dungeon.level.distance(pos, target.pos) >= 2 ? line(target.pos, 8) : null;
			if (waveGate()) return null;
			switch (gate) {
				case 0: case 1: return checker(target.pos, 2);
				case 2: case 5: return crossLines(target.pos, 7);
				default: return xCross(target.pos, 3);
			}
		}

		@Override protected int[][] prepareWaves(int s, Char target) {
			if (s != GATE || !waveGate()) return null;
			if (Dungeon.level.distance(pos, target.pos) < 2) return new int[0][];
			return bandWaves(target.pos, 10, 2);
		}

		@Override protected void release(int s, int[] cells) {
			com.shatteredpixel.shatteredpixeldungeon.xianxia.BossFx.play(2, pos, cells);
			if (s == TALISMAN) {
				for (int c : cells) {
					strike(c, 1f);
					burst(c, Speck.factory(Speck.LIGHT), 2);
				}
				return;
			}
			switch (gate) {
				case 0: case 1: //rest, life: it mends
					for (int c : cells) { strike(c, 0.9f); burst(c, Speck.factory(Speck.HEALING), 1); }
					HP = Math.min(HT, HP + HT / 25);
					break;
				case 2: case 5: //harm, death
					for (int c : cells) { strike(c, 1.3f); burst(c, ShadowParticle.UP, 3); }
					break;
				case 3: case 4: //closure, view
					for (int c : cells) {
						Char ch = strike(c, 1f);
						if (ch != null && ch.isAlive()) Buff.prolong(ch, Blindness.class, 2f);
						burst(c, Speck.factory(Speck.LIGHT), 3);
					}
					break;
				default: //fright, opening: thunder rolling
					for (int c : cells) {
						Char ch = strike(c, 1f);
						if (ch != null && ch.isAlive() && Random.Int(3) == 0) Buff.prolong(ch, Paralysis.class, 1f);
						burst(c, SparkParticle.FACTORY, 3);
					}
					break;
			}
		}

		@Override
		public void damage(int dmg, Object src) {
			super.damage(dmg, src);
			if (!isAlive() || jumps >= 3) return;
			if (HP <= HT * (3 - jumps) / 4) {
				jumps++;
				jump();
				if (HP <= HT / 2) illusions();
			}
		}

		/** 문갑 이동: it vanishes into another gate, whose kind changes its arts */
		private void jump() {
			if (!BossArenaLevel.active()) return;
			int[] gates = BossArenaLevel.gateCells();
			ArrayList<Integer> options = new ArrayList<>();
			for (int i = 0; i < gates.length; i++) {
				if (i != gate && Actor.findChar(gates[i]) == null && Dungeon.level.passable[gates[i]]) options.add(i);
			}
			if (options.isEmpty()) return;
			int g = Random.element(options);
			if (hero() != null) {
				//rather a far gate
				int a = Random.element(options);
				if (Dungeon.level.distance(gates[a], hero().pos) > Dungeon.level.distance(gates[g], hero().pos)) g = a;
			}
			gate = g;
			skill = NONE;
			marked = new int[0];
			waveSkill = NONE;
			waveMarked = null;
			waveQueue.clear();
			ScrollOfTeleportation.appear(this, gates[g]);
			yell(Messages.get(QimenDaoist.class, "jump", Messages.get(QimenDaoist.class, "skill_gate_" + g)));
			skillCooldown = 1;
		}

		/** 허상과 실체: two clones of qi; only the real one gives off a faint pulse */
		private void illusions() {
			int have = 0;
			for (Mob m : Dungeon.level.mobs) if (m instanceof IllusionClone && m.isAlive()) have++;
			if (have >= 2) return;
			if (have == 0 && jumps <= 2) yell(Messages.get(QimenDaoist.class, "illusion"));
			Hero h = hero();
			int near = h != null ? h.pos : pos;
			ArrayList<Integer> spots = new ArrayList<>();
			for (int c = 0; c < Dungeon.level.length(); c++) {
				int d = Dungeon.level.distance(c, near);
				if (d >= 2 && d <= 4 && Dungeon.level.passable[c] && Actor.findChar(c) == null) spots.add(c);
			}
			for (int i = have; i < 2 && !spots.isEmpty(); i++) {
				IllusionClone clone = new IllusionClone();
				minion(clone);
				summon(clone, spots.remove(Random.Int(spots.size())));
			}
		}

		@Override
		protected boolean act() {
			if (isAlive() && sprite != null) {
				for (Mob m : Dungeon.level.mobs) {
					if (m instanceof IllusionClone && m.isAlive()) {
						sprite.emitter().burst(Speck.factory(Speck.LIGHT), 1); //the faint pulse of the real body
						break;
					}
				}
			}
			return super.act();
		}

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("gate", gate); b.put("jumps", jumps); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); gate = b.getInt("gate"); jumps = b.getInt("jumps"); }
	}

	/** 허상 분신: looks and fights like the daoist, but the first blow scatters it into qi shards */
	public static class IllusionClone extends LowerMob {
		{
			spriteClass = NpcSprites.Qimen.class;
			state = HUNTING;
		}
		@Override protected void applyStats(boolean setHP) {
			super.applyStats(setHP);
			HT = HP = 1;
			EXP = 0;
		}
		@Override public String name() { return Messages.get(QimenDaoist.class, "name"); }
		@Override public String description() { return Messages.get(QimenDaoist.class, "desc"); }
		@Override public int tintColor() { return 0x6048B0; }
		@Override public float tintScale() { return 1.3f; }
		@Override public int damageRoll() { return Math.max(1, super.damageRoll() / 2); }
		@Override public void damage(int dmg, Object src) {
			if (!isAlive()) return;
			if (sprite != null) sprite.emitter().burst(Speck.factory(Speck.BLUE_LIGHT), 8);
			status(this, CharSprite.NEUTRAL, Messages.get(IllusionClone.class, "dispelled"));
			qi(8);
			die(src);
		}
	}

	// =====================================================================
	// 15: 천공 고철 영괴 (天工 古鐵 靈傀)
	// =====================================================================

	public static class IronPuppet extends LowerBoss {
		{
			spriteClass = NpcSprites.IronPuppet.class;
			properties.add(Property.INORGANIC);
		}
		private static final int LINK = 0, BEAM = 1, SLAM = 2, SHRAPNEL = 3;
		private int link = -1;
		private int linkTurns = 0;
		private boolean phase2 = false;
		@Override public Faction faction() { return Faction.ORTHODOX; }
		@Override public int tintColor() { return 0xB08040; }
		@Override public float tintScale() { return 1.4f; }
		@Override protected float hpFactor() { return 1.1f; }
		@Override protected int skillCount() { return 4; }
		@Override protected String skillKey(int s) { return s == LINK ? "link" : s == BEAM ? "beam" : s == SLAM ? "slam" : "shrapnel"; }
		@Override protected int cooldown(int s) {
			if (s == LINK) return 2;
			if (s == BEAM) return phase2 ? 5 : 3;
			return 4;
		}

		private PowerTower tower(int kind) {
			for (Mob m : Dungeon.level.mobs) {
				if (m instanceof PowerTower && m.isAlive() && ((PowerTower) m).kind == kind) return (PowerTower) m;
			}
			return null;
		}

		private boolean towersStand() {
			for (Mob m : Dungeon.level.mobs) if (m instanceof PowerTower && m.isAlive()) return true;
			return false;
		}

		@Override protected int[] prepare(int s, Char target) {
			switch (s) {
				case LINK: return !phase2 && link < 0 && towersStand() ? new int[0] : null;
				case BEAM:
					if (!phase2 && link < 0) return null;
					return crossLines(target.pos, 30);
				case SLAM: return Dungeon.level.adjacent(pos, target.pos) ? donut(1, 1) : null;
				default: return phase2 ? scatter(target.pos, 3, 5) : null;
			}
		}

		@Override protected void release(int s, int[] cells) {
			//0.24.4 (owner): straight lasers from the stretched lance instead of a picture per cell
			if (s != LINK) com.shatteredpixel.shatteredpixeldungeon.xianxia.BossFx.beams(3, pos, cells, s == BEAM);
			switch (s) {
				case LINK:
					ArrayList<PowerTower> towers = new ArrayList<>();
					for (Mob m : Dungeon.level.mobs) if (m instanceof PowerTower && m.isAlive()) towers.add((PowerTower) m);
					if (towers.isEmpty()) return;
					PowerTower t = Random.element(towers);
					link = t.kind;
					linkTurns = 10;
					yell(Messages.get(IronPuppet.class, "linked", t.name()));
					if (t.sprite != null) t.sprite.emitter().burst(SparkParticle.FACTORY, 10);
					if (sprite != null) sprite.emitter().burst(SparkParticle.FACTORY, 10);
					break;
				case BEAM:
					for (int c : cells) {
						strike(c, 1.3f);
						burst(c, SparkParticle.FACTORY, 2);
					}
					Sample.INSTANCE.play(Assets.Sounds.RAY);
					break;
				case SLAM:
					for (int c : cells) {
						Char ch = strike(c, 1.2f);
						if (ch != null && ch.isAlive()) Buff.prolong(ch, Cripple.class, 3f);
						burst(c, Speck.factory(Speck.ROCK), 2);
					}
					break;
				default:
					for (int c : cells) {
						strike(c, 1f);
						burst(c, Speck.factory(Speck.ROCK), 3);
					}
					break;
			}
		}

		@Override
		protected boolean act() {
			if (isAlive() && link >= 0) {
				PowerTower t = tower(link);
				if (t == null || Talisman.Sealed.on(t)) {
					overload();
				} else if (--linkTurns <= 0) {
					link = -1;
				}
			}
			return super.act();
		}

		/** 과부하: the linked tower was stopped */
		private void overload() {
			link = -1;
			skill = NONE;
			marked = new int[0];
			Buff.prolong(this, Paralysis.class, 2f);
			yell(Messages.get(IronPuppet.class, "overload"));
			if (sprite != null) sprite.emitter().burst(SparkParticle.FACTORY, 16);
		}

		void onTowerDown(PowerTower t) {
			if (t.kind == link) overload();
			if (!phase2 && !towersStand()) {
				phase2 = true;
				yell(Messages.get(IronPuppet.class, "phase2"));
			}
		}

		@Override
		public void damage(int dmg, Object src) {
			if (!isAlive()) return;
			if (link >= 0) {
				status(this, CharSprite.NEUTRAL, Messages.get(IronPuppet.class, "immune"));
				return;
			}
			if (!phase2 && towersStand()) {
				int floor = HT / 2;
				if (HP <= floor) {
					status(this, CharSprite.NEUTRAL, Messages.get(IronPuppet.class, "barrier"));
					return;
				}
				dmg = Math.min(dmg, HP - floor);
			}
			super.damage(dmg, src);
		}

		@Override
		public void die(Object cause) {
			super.die(cause);
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) if (m instanceof PowerTower && m.isAlive()) m.die(null);
		}

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("link", link); b.put("link_turns", linkTurns); b.put("phase2", phase2); }
		@Override public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			link = b.getInt("link");
			linkTurns = b.getInt("link_turns");
			phase2 = b.getBoolean("phase2");
		}
	}

	/** 동력탑: metal, fire or thunder; stands still, can only be broken from beside it (or sealed with a talisman) */
	public static class PowerTower extends LowerMob {
		{
			spriteClass = NpcSprites.PowerTower.class;
			properties.add(Property.IMMOVABLE);
			properties.add(Property.INORGANIC);
			properties.add(Property.STATIC);
			state = PASSIVE;
			alignment = Alignment.ENEMY;
		}
		public int kind = 0;
		@Override protected void applyStats(boolean setHP) {
			super.applyStats(setHP);
			if (setHP) HT = HP = 20 + 2 * level;
			defenseSkill = 0;
			EXP = 0;
			lootChance = 0;
		}
		@Override public String name() { return Messages.get(PowerTower.class, "name_" + kind); }
		@Override public int tintColor() { return kind == 0 ? 0xE0D060 : kind == 1 ? 0xFF5020 : 0x60A0FF; }
		@Override public float tintStrength() { return 0.7f; }
		@Override public float tintScale() { return 1.1f; }
		@Override protected boolean act() {
			if (sprite != null && Random.Int(4) == 0) sprite.emitter().burst(SparkParticle.FACTORY, 1);
			spend(TICK);
			return true;
		}
		@Override public int drRoll() { return 0; }
		@Override public void damage(int dmg, Object src) {
			Hero h = hero();
			if (h == null || !Dungeon.level.adjacent(h.pos, pos)) {
				status(this, CharSprite.NEUTRAL, Messages.get(PowerTower.class, "too_far"));
				return;
			}
			super.damage(dmg, src);
		}
		@Override public void die(Object cause) {
			super.die(cause);
			for (Mob m : Dungeon.level.mobs) if (m instanceof IronPuppet && m.isAlive()) ((IronPuppet) m).onTowerDown(this);
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("kind", kind); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); kind = b.getInt("kind"); }
	}

	// =====================================================================
	// 20: 만혼 혈제 (萬魂 血祭)
	// =====================================================================

	public static class BloodSacrifice extends LowerBoss {
		{ spriteClass = NpcSprites.BloodSacrifice.class; }
		private static final int SUMMON = 0, LANCE = 1, BURST = 2;
		/** the soul balance: + toward the blood lord (souls absorbed), - toward the hero (pilgrims cut down) */
		private int balance = 0;
		private int absorbed = 0;
		@Override public Faction faction() { return Faction.DEMONIC; }
		@Override public int tintColor() { return 0xC02030; }
		@Override public float tintScale() { return 1.5f; }
		@Override protected int skillCount() { return 3; }
		@Override protected String skillKey(int s) { return s == SUMMON ? "summon" : s == LANCE ? "lance" : "burst"; }
		@Override protected int cooldown(int s) { return s == SUMMON ? 6 : s == LANCE ? 3 : 4; }

		@Override public int damageRoll() { return Math.round(super.damageRoll() * (1f + 0.08f * absorbed)); }

		private int altar() {
			return BossArenaLevel.active() ? BossArenaLevel.center() : pos;
		}

		@Override protected int[] prepare(int s, Char target) {
			if (balance >= 3) {
				if (s != BURST) return null;
				ArrayList<Integer> cells = new ArrayList<>();
				int a = altar();
				for (int c = 0; c < Dungeon.level.length(); c++) {
					int d = Dungeon.level.distance(a, c);
					if (d >= 1 && d <= 5) addIfOpen(cells, c);
				}
				cells.remove((Integer) pos);
				return toArray(cells);
			}
			if (s == BURST) return null;
			if (s == SUMMON) {
				int n = 0;
				for (Mob m : Dungeon.level.mobs) if (m instanceof SoulPilgrim && m.isAlive()) n++;
				return n < 6 ? new int[0] : null;
			}
			return Dungeon.level.distance(pos, target.pos) >= 2 ? line(target.pos, 8) : null;
		}

		@Override protected void release(int s, int[] cells) {
			if (s == SUMMON) {
				ArrayList<Integer> spots = new ArrayList<>();
				int a = altar();
				ArrayList<Integer> pool = BossArenaLevel.active() ? BossArenaLevel.edgeCells() : new ArrayList<>(freeNeighbours());
				for (int c : pool) {
					if (Dungeon.level.passable[c] && Actor.findChar(c) == null && Dungeon.level.distance(c, a) >= 5) spots.add(c);
				}
				for (int i = 0; i < 2 && !spots.isEmpty(); i++) {
					SoulPilgrim p = new SoulPilgrim();
					p.kind = Random.Int(2);
					minion(p);
					summon(p, spots.remove(Random.Int(spots.size())));
					p.state = p.pilgrimage;
				}
				return;
			}
			com.shatteredpixel.shatteredpixeldungeon.xianxia.BossFx.play(4, pos, cells);
			if (s == LANCE) {
				for (int c : cells) {
					Char ch = strike(c, 1.1f);
					if (ch != null && ch.isAlive()) Buff.affect(ch, Bleeding.class).set(3 + tier / 4f);
					burst(c, BloodParticle.BURST, 3);
				}
				return;
			}
			//the scale tipped to the blood lord: a blood burst round the altar
			for (int c : cells) {
				strike(c, 1.6f);
				burst(c, BloodParticle.BURST, 4);
			}
			balance = 0;
			HP = Math.min(HT, HP + HT / 20);
			Sample.INSTANCE.play(Assets.Sounds.BLAST, 0.8f);
		}

		/** a pilgrim reached the altar: its soul feeds the blood lord */
		void absorb(SoulPilgrim p) {
			absorbed++;
			int more = Math.max(2, HT / 20);
			HT += more;
			HP += more;
			setBalance(balance + 1);
			if (sprite != null) sprite.emitter().burst(BloodParticle.BURST, 8);
			GLog.w(Messages.get(BloodSacrifice.class, "absorbed"));
		}

		/** a pilgrim cut down before the altar */
		void onPilgrimSlain() {
			setBalance(balance - 1);
			if (balance <= -3) {
				//the surplus qi it meant to take flows back into it: fixed damage, past the softening of blows
				int dmg = Math.round(HT * 0.12f);
				balance = 0;
				status(this, CharSprite.NEGATIVE, Integer.toString(dmg));
				yell(Messages.get(BloodSacrifice.class, "backlash"));
				if (sprite != null) sprite.emitter().burst(BloodParticle.BURST, 12);
				HP -= dmg;
				if (HP <= 0) die(this);
			}
		}

		private void setBalance(int b) {
			balance = b;
			status(this, b > 0 ? CharSprite.WARNING : CharSprite.POSITIVE, Messages.get(BloodSacrifice.class, "balance", (b > 0 ? "+" : "") + b));
			if (b >= 3) {
				skillCooldown = 0;
				GLog.n(Messages.get(BloodSacrifice.class, "tipped"));
			}
		}

		@Override
		public String description() {
			return super.description() + "\n\n" + Messages.get(BloodSacrifice.class, "scale", (balance > 0 ? "+" : "") + balance, absorbed);
		}

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("balance", balance); b.put("absorbed", absorbed); b.put("ht", HT); }
		@Override public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			balance = b.getInt("balance");
			absorbed = b.getInt("absorbed");
			if (b.contains("ht")) HT = b.getInt("ht");
		}
	}

	/** 광신 수련생 / 원혼 병사: walks to the blood altar to be absorbed */
	public static class SoulPilgrim extends LowerMob {
		{
			spriteClass = NpcSprites.SoulPilgrim.class;
		}
		public int kind = 0;
		private boolean offered = false;
		public final Pilgrimage pilgrimage = new Pilgrimage();
		@Override protected void applyStats(boolean setHP) {
			super.applyStats(setHP);
			if (setHP) HT = HP = Math.round((6 + 5 * level) * 0.45f);
			EXP = 0;
		}
		@Override public String name() { return Messages.get(SoulPilgrim.class, "name_" + kind); }
		@Override public String description() { return Messages.get(SoulPilgrim.class, "desc"); }
		@Override public int tintColor() { return kind == 0 ? 0xA03040 : 0x8090C0; }
		@Override public float tintScale() { return kind == 0 ? 1f : 0.9f; }
		@Override public int damageRoll() { return Math.max(1, super.damageRoll() / 2); }
		@Override public float speed() { return kind == 1 ? super.speed() * 1.25f : super.speed(); }

		private int altar() {
			return BossArenaLevel.active() ? BossArenaLevel.center() : pos;
		}

		private BloodSacrifice lord() {
			for (Mob m : Dungeon.level.mobs) if (m instanceof BloodSacrifice && m.isAlive()) return (BloodSacrifice) m;
			return null;
		}

		public class Pilgrimage implements AiState {
			@Override
			public boolean act(boolean enemyInFOV, boolean justAlerted) {
				int a = altar();
				enemySeen = enemyInFOV;
				if (pos == a || Dungeon.level.adjacent(pos, a)) {
					BloodSacrifice l = lord();
					offered = true;
					if (l != null) l.absorb(SoulPilgrim.this);
					if (sprite != null) sprite.emitter().burst(ShadowParticle.UP, 6);
					die(null);
					return true;
				}
				int old = pos;
				target = a;
				if (getCloser(a)) {
					spend(1 / speed());
					return moveSprite(old, pos);
				}
				if (enemy != null && enemy.isAlive() && canAttack(enemy)) return doAttack(enemy);
				spend(TICK);
				return true;
			}
		}

		@Override public void die(Object cause) {
			boolean slain = !offered;
			super.die(cause);
			if (slain) {
				BloodSacrifice l = lord();
				if (l != null) l.onPilgrimSlain();
			}
		}

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("kind", kind); }
		@Override public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			kind = b.getInt("kind");
			state = pilgrimage;
		}
	}

	// =====================================================================
	// 25: 겁화 천존 (劫火 天尊) / 화신
	// =====================================================================

	/** 천겁 회피 영기: each stack turns one boss strike aside */
	public static class CalamityDodge extends com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff {
		public static final int MAX = 3;
		{
			type = buffType.POSITIVE;
		}
		public int stacks = 0;
		@Override public int icon() { return BuffIndicator.LIGHT; }
		@Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(1f, 0.6f, 0.2f); }
		@Override public String iconTextDisplay() { return Integer.toString(stacks); }
		@Override public String desc() { return Messages.get(this, "desc", stacks); }
		public static void add(Char ch) {
			CalamityDodge d = Buff.affect(ch, CalamityDodge.class);
			d.stacks = Math.min(MAX, d.stacks + 1);
			BuffIndicator.refreshHero();
		}
		/** UpperBoss.strike: true = the strike missed the hero */
		public static boolean consume(Char ch) {
			CalamityDodge d = ch.buff(CalamityDodge.class);
			if (d == null || d.stacks <= 0) return false;
			d.stacks--;
			if (d.stacks <= 0) d.detach();
			BuffIndicator.refreshHero();
			status(ch, CharSprite.POSITIVE, Messages.get(CalamityDodge.class, "evaded"));
			if (ch.sprite != null) ch.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 6);
			return true;
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("stacks", stacks); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); stacks = b.getInt("stacks"); }
	}

	public static class CalamitySovereign extends LowerBoss {
		{ spriteClass = NpcSprites.Calamity.class; }
		private static final int TRIBULATION = 0, FIRE = 1, WIND = 2, BLAZE = 3;
		private int remnantTimer = 0;
		private boolean summonedOnce = false;
		private boolean finalPhase = false;
		@Override public Faction faction() { return Faction.ORTHODOX; }
		@Override public int tintColor() { return 0xFF8030; }
		@Override public float tintScale() { return 1.6f; }
		@Override protected float hpFactor() { return 1.1f; }
		@Override protected int skillCount() { return 4; }
		@Override protected String skillKey(int s) { return s == TRIBULATION ? "tribulation" : s == FIRE ? "fire" : s == WIND ? "wind" : "blaze"; }
		@Override protected int cooldown(int s) { return s == BLAZE ? 6 : s == TRIBULATION ? 4 : 3; }
		@Override protected boolean lightningSkill(int s) { return s == TRIBULATION || s == BLAZE; }

		private int remnants() {
			int n = 0;
			for (Mob m : Dungeon.level.mobs) if (m instanceof CalamityRemnant && m.isAlive()) n++;
			return n;
		}

		@Override protected int[] prepare(int s, Char target) {
			switch (s) {
				case TRIBULATION: {
					//the outer ring (and the hero, if out there), every other tile: a straight step sideways is safe
					ArrayList<Integer> cells = new ArrayList<>();
					int w = Dungeon.level.width();
					int parity = Random.Int(2);
					for (int c = 0; c < Dungeon.level.length(); c++) {
						if (BossArenaLevel.active() && !BossArenaLevel.inHall(c)) continue;
						int dx = Math.abs(c % w - BossArenaLevel.CX), dy = Math.abs(c / w - BossArenaLevel.CY);
						if (Math.max(dx, dy) < 6) continue;
						if (((c % w + c / w) & 1) == parity || c == target.pos) addIfOpen(cells, c);
					}
					cells.remove((Integer) pos);
					return toArray(cells);
				}
				case WIND: return Dungeon.level.distance(pos, target.pos) <= 2 ? donut(1, 2) : null;
				case BLAZE: {
					if (!finalPhase) return null;
					//every tile it can see: only cover (the pillars) or tribulation-dodging qi helps
					ArrayList<Integer> cells = new ArrayList<>();
					for (int c = 0; c < Dungeon.level.length(); c++) {
						if (c == pos || Dungeon.level.solid[c]) continue;
						if (BossArenaLevel.active() && !BossArenaLevel.inHall(c)) continue;
						Ballistica b = new Ballistica(pos, c, Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID);
						if (b.collisionPos == c) cells.add(c);
					}
					return toArray(cells);
				}
				default: return null;
			}
		}

		@Override protected int[][] prepareWaves(int s, Char target) {
			if (s != FIRE) return null;
			if (Dungeon.level.distance(pos, target.pos) < 2) return new int[0][];
			return bandWaves(target.pos, 10, 2);
		}

		@Override protected void release(int s, int[] cells) {
			com.shatteredpixel.shatteredpixeldungeon.xianxia.BossFx.play(5, pos, cells); //0.21.5: the owner's picture
			switch (s) {
				case TRIBULATION:
					for (int c : cells) {
						Char ch = strike(c, 1.2f);
						if (ch != null && ch.isAlive() && Random.Int(4) == 0) Buff.prolong(ch, Paralysis.class, 1f);
						burst(c, SparkParticle.FACTORY, 2);
					}
					Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
					break;
				case FIRE:
					for (int c : cells) {
						Char ch = strike(c, 1f);
						if (ch != null && ch.isAlive() && !ch.isImmune(Burning.class)) Buff.affect(ch, Burning.class).reignite(ch, 4f);
						burst(c, FlameParticle.FACTORY, 3);
					}
					break;
				case WIND:
					for (int c : cells) {
						Char ch = strike(c, 0.9f);
						if (ch != null && ch.isAlive() && !Char.hasProp(ch, Property.IMMOVABLE)) {
							int w = Dungeon.level.width();
							int dx = Integer.signum(c % w - pos % w), dy = Integer.signum(c / w - pos / w);
							int x = Math.max(0, Math.min(w - 1, c % w + 2 * dx)), y = Math.max(0, Math.min(Dungeon.level.height() - 1, c / w + 2 * dy));
							Ballistica traj = new Ballistica(c, x + y * w, Ballistica.MAGIC_BOLT);
							if (traj.dist > 0) WandOfBlastWave.throwChar(ch, traj, 2, false, true, this);
						}
						burst(c, Speck.factory(Speck.DUST), 2);
					}
					break;
				default:
					for (int c : cells) {
						strike(c, 2f);
						burst(c, FlameParticle.FACTORY, 2);
					}
					Sample.INSTANCE.play(Assets.Sounds.BLAST);
					break;
			}
		}

		private void raiseRemnants() {
			summonedOnce = true;
			remnantTimer = 0;
			int[] spots = BossArenaLevel.active() ? BossArenaLevel.remnantCells() : new int[0];
			ArrayList<Integer> free = new ArrayList<>();
			for (int c : spots) if (Dungeon.level.passable[c] && Actor.findChar(c) == null) free.add(c);
			if (free.size() < 3) free.addAll(freeNeighbours());
			for (int k = 0; k < 3 && !free.isEmpty(); k++) {
				CalamityRemnant r = new CalamityRemnant();
				r.kind = k;
				minion(r);
				summon(r, free.remove(0));
			}
			yell(Messages.get(CalamitySovereign.class, "remnants"));
		}

		@Override
		protected boolean act() {
			if (isAlive() && state == HUNTING && !finalPhase && remnants() == 0) {
				if (!summonedOnce || ++remnantTimer >= 6) raiseRemnants();
			}
			return super.act();
		}

		@Override
		public void damage(int dmg, Object src) {
			if (!isAlive()) return;
			int n = remnants();
			if (n > 0) dmg = Math.round(dmg * (1f - 0.25f * Math.min(3, n)));
			super.damage(dmg, src);
			if (isAlive() && !finalPhase && HP < HT / 4) {
				finalPhase = true;
				skillCooldown = 1;
				yell(Messages.get(CalamitySovereign.class, "final"));
			}
		}

		void onRemnantDown(CalamityRemnant r) {
			Hero h = hero();
			if (h == null || !h.isAlive()) return;
			qi(18);
			DaoBook b = h.buff(DaoBook.class);
			if (b != null) b.shorten(2);
			CalamityDodge.add(h);
			status(h, CharSprite.POSITIVE, Messages.get(CalamitySovereign.class, "dodge_qi"));
			GLog.p(Messages.get(CalamitySovereign.class, "dodge_qi_log", Messages.get(CalamityRemnant.class, "name_" + r.kind)));
		}

		@Override public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("remnant_timer", remnantTimer);
			b.put("summoned", summonedOnce);
			b.put("final", finalPhase);
		}
		@Override public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			remnantTimer = b.getInt("remnant_timer");
			summonedOnce = b.getBoolean("summoned");
			finalPhase = b.getBoolean("final");
		}
	}

	/** 풍재·화재·뇌재 잔상: while they stand the sovereign takes a quarter less each */
	public static class CalamityRemnant extends LowerMob {
		{
			spriteClass = NpcSprites.CalamityRemnant.class;
			properties.add(Property.UNDEAD);
			flying = true;
		}
		public int kind = 0;
		@Override protected void applyStats(boolean setHP) {
			super.applyStats(setHP);
			if (setHP) HT = HP = 30 + 3 * level;
			EXP = 0;
		}
		@Override public String name() { return Messages.get(CalamityRemnant.class, "name_" + kind); }
		@Override public String description() { return Messages.get(CalamityRemnant.class, "desc"); }
		@Override public int tintColor() { return kind == 0 ? 0x80E0A0 : kind == 1 ? 0xFF6020 : 0x80A0FF; }
		@Override public float tintScale() { return 1.3f; }
		@Override public float speed() { return kind == 0 ? super.speed() * 2f : super.speed(); }
		@Override protected boolean canAttack(Char enemy) {
			if (kind == 2) return super.canAttack(enemy) || (Dungeon.level.distance(pos, enemy.pos) <= 5 && hasClearShot(enemy));
			return super.canAttack(enemy);
		}
		@Override protected boolean doAttack(Char enemy) {
			if (kind == 2 && !Dungeon.level.adjacent(pos, enemy.pos)) return castBolt(enemy, MagicMissile.LIGHT_MISSILE);
			return super.doAttack(enemy);
		}
		@Override public int attackProc(Char enemy, int damage) {
			damage = super.attackProc(enemy, damage);
			if (kind == 1 && Random.Int(3) == 0 && !enemy.isImmune(Burning.class)) Buff.affect(enemy, Burning.class).reignite(enemy, 3f);
			if (kind == 0 && Random.Int(3) == 0) Buff.prolong(enemy, Cripple.class, 2f);
			return damage;
		}
		@Override public void die(Object cause) {
			super.die(cause);
			for (Mob m : Dungeon.level.mobs) {
				if (m instanceof CalamitySovereign && m.isAlive()) ((CalamitySovereign) m).onRemnantDown(this);
			}
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("kind", kind); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); kind = b.getInt("kind"); }
	}
}
