/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.FactionShops;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaHooks;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.SpiritPill;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.UpperMob.Faction;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Xianxia 0.21 (owner's patterns, numbers Claude's): the faction shopkeepers' fighting forms when a rival cultivator
 * raids their shop, their summons, and the pursuers (추격대) a won raid sets on the hero.
 */
public class FactionMobs {

	/** visuals only with a game scene (headless tests have none) */
	static boolean fx() {
		return com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon.scene() instanceof GameScene;
	}


	// ================= stats for any floor =================

	/** lower floors: like a strong monster of that depth; upper floors: like an upper-realm cultivator */
	static int lvlOr(int lvl) { return lvl > 0 ? lvl : Math.max(1, Dungeon.depth); }

	static boolean lower(int lvl) { return !XianxiaHooks.isUpper(lvlOr(lvl)); }

	// ================= the raid bosses =================

	public static abstract class RaidBoss extends UpperBoss {
		{
			properties.add(Property.MINIBOSS);
		}

		protected int lvl;
		protected int left, top, right, bottom;
		protected int turns = 0;
		protected boolean done = false;
		protected int[] doors = new int[0], doorTerrain = new int[0];

		public RaidBoss() {
			super();
			lvl = Math.max(1, Dungeon.depth);
			tier = Math.max(1, UpperMob.tierFor(lvl));
			applyStats(true);
		}

		public abstract Faction faction();

		/** the share of HP at which it gives up the shop (the raid is won) */
		protected abstract float retreatAt();

		protected float hpMult() { return 1f; }

		public void setRoom(int l, int t, int r, int b) {
			left = l; top = t; right = r; bottom = b;
		}

		@Override
		protected void applyStats(boolean setHP) {
			int d = lvlOr(lvl);
			if (lower(lvl)) {
				if (setHP) {
					HT = Math.round((30 + 16 * d + 0.4f * d * d) * 0.9f * hpMult());
					HP = HT;
				}
				defenseSkill = Math.round((2 + 1.1f * d) * 1.2f);
			} else {
				super.applyStats(setHP);
				if (setHP) {
					HT = Math.round(HT * 0.7f * hpMult());
					HP = HT;
				}
			}
			EXP = 0;
		}

		@Override public int baseMin() { int d = lvlOr(lvl); return lower(lvl) ? Math.max(1, Math.round((1 + 0.7f * d) * 1.3f)) : super.baseMin(); }
		@Override public int baseMax() { int d = lvlOr(lvl); return lower(lvl) ? Math.max(3, Math.round((4 + 1.3f * d) * 1.3f)) : super.baseMax(); }
		@Override public int attackSkill(Char target) { int d = lvlOr(lvl); return lower(lvl) ? Math.round((8 + 1.6f * d) * 1.2f) : super.attackSkill(target); }
		@Override public int drRoll() { int d = lvlOr(lvl); return lower(lvl) ? Random.NormalIntRange(0, Math.round(1 + 0.5f * d)) : super.drRoll(); }

		protected Point roomCenter() {
			return new Point((left + right) / 2, (top + bottom) / 2);
		}

		protected boolean inRoom(int cell) {
			Point p = Dungeon.level.cellToPoint(cell);
			return p.x > left && p.x < right && p.y > top && p.y < bottom;
		}

		protected ArrayList<Integer> interior() {
			ArrayList<Integer> out = new ArrayList<>();
			for (int y = top + 1; y < bottom; y++) for (int x = left + 1; x < right; x++) out.add(Dungeon.level.pointToCell(new Point(x, y)));
			return out;
		}

		protected int[] corners() {
			return new int[]{Dungeon.level.pointToCell(new Point(left + 1, top + 1)), Dungeon.level.pointToCell(new Point(right - 1, top + 1)),
					Dungeon.level.pointToCell(new Point(left + 1, bottom - 1)), Dungeon.level.pointToCell(new Point(right - 1, bottom - 1))};
		}

		/** the shop's doors become a barrier (restored by unseal) */
		protected void sealDoors() {
			ArrayList<Integer> ds = new ArrayList<>(), ts = new ArrayList<>();
			for (int y = top; y <= bottom; y++) {
				for (int x = left; x <= right; x++) {
					if (x != left && x != right && y != top && y != bottom) continue;
					int c = Dungeon.level.pointToCell(new Point(x, y));
					int t = Dungeon.level.map[c];
					if (t == Terrain.DOOR || t == Terrain.OPEN_DOOR) {
						if (Actor.findChar(c) != null) continue;
						ds.add(c);
						ts.add(t);
						Dungeon.level.set(c, Terrain.LOCKED_DOOR);
						GameScene.updateMap(c);
					}
				}
			}
			doors = toArray(ds);
			doorTerrain = toArray(ts);
		}

		protected void unsealDoors() {
			for (int i = 0; i < doors.length; i++) {
				Dungeon.level.set(doors[i], Terrain.DOOR);
				GameScene.updateMap(doors[i]);
			}
			doors = new int[0];
			doorTerrain = new int[0];
		}

		public void begin(Hero h) {
			state = HUNTING;
			aggro(h);
			target = h.pos;
			notice();
			onBegin(h);
		}

		protected void onBegin(Hero h) { }

		@Override
		protected boolean act() {
			if (done) {
				spend(TICK);
				return true;
			}
			if (state == PASSIVE) {
				state = HUNTING;
				if (Dungeon.hero != null) aggro(Dungeon.hero);
			}
			turns++;
			if (onTurn()) return true;
			return super.act();
		}

		/** true if the turn was used */
		protected boolean onTurn() { return false; }

		@Override
		public void damage(int dmg, Object src) {
			if (done) return;
			super.damage(dmg, src);
			if (!done && isAlive() && HP <= HT * retreatAt()) end(true);
		}

		@Override
		public void die(Object cause) {
			if (!done) end(true);
		}

		@Override
		protected void dropRewards() { }

		/** the raid is over: won = its HP fell to the retreat line */
		protected void end(boolean won) {
			if (done) return;
			done = true;
			Hero h = Dungeon.hero;
			unsealDoors();
			yell(Messages.get(this, won ? "retreat" : "expel"));
			//the goods go with it (one spoil is left behind on a won raid)
			ArrayList<Heap> goods = FactionShops.goods(left, top, right, bottom);
			Item spoil = null;
			if (won && !goods.isEmpty()) spoil = Random.element(goods).peek();
			for (Heap heap : goods) heap.destroy();
			if (won && h != null) {
				if (spoil != null) XianxiaHooks.dropAt(spoil, pos);
				XianxiaHooks.dropAt(new SpiritPill().quantity(1 + lvlOr(lvl) / 10), pos);
				FactionShops.raidWon(h, faction());
				GLog.p(Messages.get(RaidBoss.class, "won", name()));
			} else {
				GLog.w(Messages.get(RaidBoss.class, "lost", name()));
			}
			onEnd(won);
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (m instanceof BaguaPillar || m instanceof BloodDoll) vanish(m);
			}
			vanish(this);
			if (h != null) Buff.detach(h, BloodDebt.class);
			afterEnd(h, won);
		}

		protected void onEnd(boolean won) { }

		protected void afterEnd(Hero h, boolean won) { }

		static void vanish(Mob m) {
			m.alignment = Alignment.NEUTRAL;
			m.EXP = 0;
			if (fx() && m.sprite != null && m.sprite.visible) CellEmitter.get(m.pos).burst(Speck.factory(Speck.WOOL), 8);
			m.destroy();
			if (m.sprite != null) m.sprite.killAndErase();
		}

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("lvl", lvl);
			b.put("room", new int[]{left, top, right, bottom});
			b.put("turns", turns);
			b.put("done", done);
			b.put("doors", doors);
			b.put("door_t", doorTerrain);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			lvl = Math.max(1, b.getInt("lvl"));
			int[] r = b.getIntArray("room");
			if (r != null && r.length == 4) { left = r[0]; top = r[1]; right = r[2]; bottom = r[3]; }
			turns = b.getInt("turns");
			done = b.getBoolean("done");
			doors = b.contains("doors") ? b.getIntArray("doors") : new int[0];
			doorTerrain = b.contains("door_t") ? b.getIntArray("door_t") : new int[0];
		}
	}

	private static int[] toArray(ArrayList<Integer> l) {
		int[] a = new int[l.size()];
		for (int i = 0; i < a.length; i++) a[i] = l.get(i);
		return a;
	}

	// ---------- 만보루 집사 ----------

	/**
	 * 만보루 집사 (萬寶樓 執事), the orthodox shop's steward. On the raid it seals the doors and raises four bagua pillars
	 * (60% damage resistance while any stands); below 60% HP it takes a 회춘단 from its shelves (twice) and throws a binding
	 * talisman; every other turn flying swords fall on the outer ring of the shop. At 30% HP (won) or after 15 turns
	 * (lost) it takes its goods into its pocket space and sends the hero to the next floor's entrance.
	 */
	public static class Steward extends RaidBoss {
		{ spriteClass = UpperSprites.Senior.class; }

		public static final int TURN_LIMIT = 15;
		private int heals = 0;

		@Override public Faction faction() { return Faction.ORTHODOX; }
		@Override public int tintColor() { return 0xFFF0C0; }
		@Override public float tintStrength() { return 0.35f; }
		@Override protected float retreatAt() { return 0.3f; }

		@Override
		protected void onBegin(Hero h) {
			sealDoors();
			for (int c : corners()) {
				if (Actor.findChar(c) != null || !Dungeon.level.passable[c]) continue;
				BaguaPillar p = new BaguaPillar();
				p.pos = c;
				GameScene.add(p);
			}
		}

		int pillars() {
			if (Dungeon.level == null) return 0;
			int n = 0;
			for (Mob m : Dungeon.level.mobs) if (m instanceof BaguaPillar && m.isAlive()) n++;
			return n;
		}

		@Override
		public void damage(int dmg, Object src) {
			if (pillars() > 0) dmg = Math.round(dmg * 0.4f);
			super.damage(dmg, src);
		}

		@Override
		protected boolean onTurn() {
			if (turns >= TURN_LIMIT) {
				end(false);
				return true;
			}
			if (heals < 2 && HP <= HT * 0.6f && paralysed <= 0) {
				heals++;
				HP = Math.min(HT, HP + HT / 4);
				if (fx() && sprite != null) {
					sprite.emitter().burst(Speck.factory(Speck.HEALING), 6);
					sprite.showStatus(com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.POSITIVE, Messages.get(this, "pill"));
				}
				Hero h = Dungeon.hero;
				if (h != null && fieldOfView != null && h.pos < fieldOfView.length && fieldOfView[h.pos]) {
					Buff.prolong(h, BindSeal.class, BindSeal.DURATION);
					GLog.w(Messages.get(this, "bind"));
				}
				spend(TICK);
				return true;
			}
			return false;
		}

		@Override protected int skillCount() { return 1; }

		@Override
		protected int[] prepare(int s, Char target) {
			Point c = roomCenter();
			ArrayList<Integer> out = new ArrayList<>();
			for (int cell : interior()) {
				Point p = Dungeon.level.cellToPoint(cell);
				if (Math.max(Math.abs(p.x - c.x), Math.abs(p.y - c.y)) >= 2) out.add(cell);
			}
			return toArray(out);
		}

		@Override
		protected void release(int s, int[] cells) {
			for (int c : cells) {
				strike(c, 0.8f);
				if (fx() && Dungeon.level.heroFOV[c]) CellEmitter.get(c).burst(Speck.factory(Speck.LIGHT), 2);
			}
		}

		@Override protected int cooldown(int s) { return 1; }
		@Override protected String skillKey(int s) { return "swords"; }

		@Override
		protected void afterEnd(final Hero h, boolean won) {
			if (h == null || !h.isAlive()) return;
			int d = Dungeon.depth;
			boolean canDescend = Dungeon.branch == 0 && d != XianxiaHooks.ASCENSION_DEPTH && d < XianxiaHooks.UPPER_FIRST + 19;
			if (!canDescend) {
				ScrollOfTeleportation.teleportChar(h);
				return;
			}
			GLog.w(Messages.get(Steward.class, "banished"));
			Game.runOnRenderThread(() -> {
				com.shatteredpixel.shatteredpixeldungeon.levels.Level.beforeTransition();
				InterlevelScene.curTransition = new LevelTransition(Dungeon.level, h.pos,
						LevelTransition.Type.REGULAR_EXIT, d + 1, 0, LevelTransition.Type.REGULAR_ENTRANCE);
				InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
				Game.switchScene(InterlevelScene.class);
			});
		}

		@Override
		public String description() {
			return super.description() + "\n\n" + Messages.get(Steward.class, "status", pillars(), Math.max(0, TURN_LIMIT - turns), 2 - heals);
		}

		@Override
		public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("heals", heals); }
		@Override
		public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); heals = b.getInt("heals"); }
	}

	/** 팔괘 수호진 기둥: the steward's formation pillar */
	public static class BaguaPillar extends Mob implements UpperSprites.Tinted {
		{
			spriteClass = UpperSprites.Statue.class;
			properties.add(Property.IMMOVABLE);
			properties.add(Property.INORGANIC);
			properties.add(Property.STATIC);
			state = PASSIVE;
			alignment = Alignment.ENEMY;
		}

		public BaguaPillar() {
			super();
			int d = Math.max(1, Dungeon.depth);
			HT = HP = XianxiaHooks.isUpper(d) ? 60 + 8 * UpperMob.tierFor(d) : 8 + 3 * d;
			defenseSkill = 0;
			EXP = 0;
		}

		@Override public int tintColor() { return 0xFFE080; }
		@Override public float tintStrength() { return 0.6f; }
		@Override public float tintScale() { return 0.8f; }
		@Override protected boolean act() { spend(TICK); return true; }
		@Override public int drRoll() { return 0; }
		@Override public void beckon(int cell) { }
		@Override public boolean reset() { return true; }
	}

	/** 속박 부적: rooted, and movement spells and techniques won't answer (checked by Spell/Technique blink forms) */
	public static class BindSeal extends Roots {
		public static final float DURATION = 2f;
		{ type = buffType.NEGATIVE; announced = true; }
		@Override public int icon() { return BuffIndicator.ROOTS; }
		@Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(1f, 0.85f, 0.3f); }
		public static boolean on(Char ch) { return ch != null && ch.buff(BindSeal.class) != null; }
	}

	// ---------- 암시장 귀면상인 ----------

	/**
	 * 암시장 귀면상인 (暗市場 鬼面商人), the demonic black market's master. On the raid it binds the hero with a blood debt
	 * (each use of qi or attack costs gold and blood, which become its shield); it blows up its unsold pills and talismans
	 * (3x3 of poison or fire, the goods are lost); when hit it vanishes in black smoke to a corner and leaves an exploding
	 * blood doll. At 40% HP it flees with what is left and leaves the hero 3 turns of heart demon confusion.
	 */
	public static class GhostMerchant extends RaidBoss {
		{ spriteClass = UpperSprites.Thief.class; }

		private int blinkCd = 0;

		@Override public Faction faction() { return Faction.DEMONIC; }
		@Override public int tintColor() { return 0x802030; }
		@Override public float tintStrength() { return 0.45f; }
		@Override protected float retreatAt() { return 0.4f; }
		@Override protected float hpMult() { return 0.85f; }

		@Override
		protected void onBegin(Hero h) {
			BloodDebt d = Buff.affect(h, BloodDebt.class);
			d.creditor = id();
			GLog.n(Messages.get(this, "debt"));
		}

		@Override
		protected boolean onTurn() {
			if (blinkCd > 0) blinkCd--;
			return false;
		}

		@Override
		public void damage(int dmg, Object src) {
			super.damage(dmg, src);
			if (!done && isAlive() && blinkCd <= 0 && dmg > 0) {
				blinkCd = 3;
				int from = pos;
				ArrayList<Integer> spots = new ArrayList<>();
				for (int c : corners()) if (c != pos && Actor.findChar(c) == null && Dungeon.level.passable[c]) spots.add(c);
				if (spots.isEmpty()) return;
				int to = Random.element(spots);
				if (fx() && Dungeon.level.heroFOV[from]) CellEmitter.get(from).burst(Speck.factory(Speck.SMOKE), 10);
				if (fx()) ScrollOfTeleportation.appear(this, to); else pos = to;
				BloodDoll doll = new BloodDoll();
				doll.pos = from;
				doll.power = Math.max(2, Math.round((baseMin() + baseMax()) / 2f));
				GameScene.add(doll);
			}
		}

		@Override protected int skillCount() { return 1; }

		private Heap pickGoods() {
			ArrayList<Heap> goods = FactionShops.goods(left, top, right, bottom);
			return goods.isEmpty() ? null : Random.element(goods);
		}

		@Override
		protected int[] prepare(int s, Char target) {
			Heap h = pickGoods();
			if (h == null) return null;
			ArrayList<Integer> out = new ArrayList<>();
			out.add(h.pos);
			for (int d : PathFinder.NEIGHBOURS8) {
				int c = h.pos + d;
				if (c >= 0 && c < Dungeon.level.length() && !Dungeon.level.solid[c]) out.add(c);
			}
			return toArray(out);
		}

		@Override
		protected void release(int s, int[] cells) {
			if (cells.length == 0) return;
			Heap heap = Dungeon.level.heaps.get(cells[0]);
			if (heap != null && heap.type == Heap.Type.FOR_SALE) heap.destroy();
			boolean fire = Random.Int(2) == 0;
			for (int c : cells) {
				strike(c, 0.6f);
				if (fire) {
					if (Dungeon.level.flamable[c] || !Dungeon.level.water[c]) GameScene.add(Blob.seed(c, 4, Fire.class));
				} else {
					GameScene.add(Blob.seed(c, 30, ToxicGas.class));
				}
			}
			if (fx() && Dungeon.level.heroFOV[cells[0]]) CellEmitter.center(cells[0]).burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle.FACTORY, 20);
		}

		@Override protected int cooldown(int s) { return 3; }
		@Override protected String skillKey(int s) { return "blast"; }

		@Override
		protected void onEnd(boolean won) {
			Hero h = Dungeon.hero;
			if (won && h != null && h.isAlive()) {
				Buff.prolong(h, Vertigo.class, 3f);
				GLog.w(Messages.get(this, "heart_demon"));
			}
			if (fx() && sprite != null && sprite.visible) CellEmitter.get(pos).burst(Speck.factory(Speck.SMOKE), 16);
		}

		@Override
		public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("blink_cd", blinkCd); }
		@Override
		public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); blinkCd = b.getInt("blink_cd"); }
	}

	/** 혈영 인형: bursts after two turns, hurting everything around it */
	public static class BloodDoll extends Mob implements UpperSprites.Tinted {
		{
			spriteClass = UpperSprites.Wraith.class;
			properties.add(Property.IMMOVABLE);
			properties.add(Property.INORGANIC);
			state = PASSIVE;
			alignment = Alignment.ENEMY;
			HT = HP = 1;
			defenseSkill = 0;
			EXP = 0;
		}

		public int power = 4;
		private int fuse = 2;

		@Override public int tintColor() { return 0xC01020; }
		@Override public float tintStrength() { return 0.7f; }
		@Override public float tintScale() { return 0.8f; }
		@Override public void beckon(int cell) { }

		@Override
		protected boolean act() {
			if (fuse == 2) for (int d : PathFinder.NEIGHBOURS9) GameScene.targetedCell(pos + d, 1f);
			if (--fuse <= 0) {
				for (int d : PathFinder.NEIGHBOURS8) {
					Char ch = Actor.findChar(pos + d);
					if (ch != null && ch.alignment != Alignment.ENEMY) {
						ch.damage(Math.max(0, Random.NormalIntRange(power / 2, power * 3 / 2) - ch.drRoll()), this);
						if (ch == Dungeon.hero && !ch.isAlive()) Dungeon.fail(this);
					}
				}
				if (fx() && Dungeon.level.heroFOV[pos]) CellEmitter.center(pos).burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle.FACTORY, 15);
				RaidBoss.vanish(this);
				return true;
			}
			spend(TICK);
			return true;
		}

		@Override
		public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("power", power); b.put("fuse", fuse); }
		@Override
		public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); power = b.getInt("power"); fuse = b.getInt("fuse"); }
	}

	/** 혈채: every use of qi and every attack costs gold and blood, which become the creditor's shield */
	public static class BloodDebt extends Buff {
		{ type = buffType.NEGATIVE; announced = true; }
		public int creditor = -1;

		@Override public int icon() { return BuffIndicator.BLEEDING; }

		@Override
		public boolean act() {
			Actor a = Actor.findById(creditor);
			if (!(a instanceof GhostMerchant) || !((GhostMerchant) a).isAlive()) detach();
			spend(TICK);
			return true;
		}

		/** Qi.pay and the hero's attacks */
		public static void collect(Hero h) {
			BloodDebt d = h.buff(BloodDebt.class);
			if (d == null) return;
			Actor a = Actor.findById(d.creditor);
			if (!(a instanceof GhostMerchant) || !((GhostMerchant) a).isAlive()) { d.detach(); return; }
			int gold = Math.min(Dungeon.gold, 3 + Dungeon.depth);
			Dungeon.gold -= gold;
			int blood = Math.min(h.HP - 1, Math.max(1, h.HT / 50));
			if (blood > 0) h.damage(blood, d);
			int shield = gold / 2 + blood * 2;
			if (shield > 0) Buff.affect((GhostMerchant) a, Barrier.class).incShield(shield);
		}

		@Override
		public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("creditor", creditor); }
		@Override
		public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); creditor = b.getInt("creditor"); }
	}

	// ================= pursuers =================

	/** marks the pursuers a won raid sets on the hero */
	public interface Pursuer { }

	public static Mob pursuer(Faction f) {
		return f == Faction.ORTHODOX ? new OrthodoxPursuer() : new DemonicPursuer();
	}

	/** 만보루 호법: an orthodox enforcer with a flying sword */
	public static class OrthodoxPursuer extends SwordCultivator implements Pursuer {
		protected int lvl;
		public OrthodoxPursuer() { super(); lvl = Math.max(1, Dungeon.depth); applyStats(true); }
		@Override protected void applyStats(boolean setHP) { if (!scaled(this, lvl, setHP)) super.applyStats(setHP); }
		@Override public int baseMin() { return lower(lvl) ? lowMin(lvl, 1.1f) : super.baseMin(); }
		@Override public int baseMax() { return lower(lvl) ? lowMax(lvl, 1.1f) : super.baseMax(); }
		@Override public int attackSkill(Char t) { return lower(lvl) ? lowAcc(lvl, 1.2f) : super.attackSkill(t); }
		@Override public int drRoll() { return lower(lvl) ? lowDr(lvl) : super.drRoll(); }
		@Override public int tintColor() { return 0xFFE8A0; }
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("lvl", lvl); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); lvl = Math.max(1, b.getInt("lvl")); }
	}

	/** 암시장 추살자: a demonic assassin of the black market */
	public static class DemonicPursuer extends BloodCultivator implements Pursuer {
		protected int lvl;
		public DemonicPursuer() { super(); lvl = Math.max(1, Dungeon.depth); applyStats(true); }
		@Override protected void applyStats(boolean setHP) { if (!scaled(this, lvl, setHP)) super.applyStats(setHP); }
		@Override public int baseMin() { return lower(lvl) ? lowMin(lvl, 1.15f) : super.baseMin(); }
		@Override public int baseMax() { return lower(lvl) ? lowMax(lvl, 1.15f) : super.baseMax(); }
		@Override public int attackSkill(Char t) { return lower(lvl) ? lowAcc(lvl, 1.1f) : super.attackSkill(t); }
		@Override public int drRoll() { return lower(lvl) ? lowDr(lvl) : super.drRoll(); }
		@Override public int tintColor() { return 0x601020; }
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("lvl", lvl); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); lvl = Math.max(1, b.getInt("lvl")); }
	}

	/** lower floors: a pursuer is a strong monster of the floor; true if it set the stats */
	static boolean scaled(Mob m, int lvl, boolean setHP) {
		if (!lower(lvl)) return false;
		int d = lvlOr(lvl);
		if (setHP) {
			m.HT = Math.round((6 + 5 * d) * 1.5f);
			m.HP = m.HT;
		}
		m.defenseSkill = Math.round((2 + 1.1f * d) * 1.1f);
		m.EXP = Math.max(1, Math.round(1 + 0.8f * d));
		m.maxLvl = 2 * d + 8;
		return true;
	}

	static int lowMin(int lvl, float f) { return Math.max(1, Math.round((1 + 0.7f * lvlOr(lvl)) * f)); }
	static int lowMax(int lvl, float f) { return Math.max(2, Math.round((4 + 1.3f * lvlOr(lvl)) * f)); }
	static int lowAcc(int lvl, float f) { return Math.round((8 + 1.6f * lvlOr(lvl)) * f); }
	static int lowDr(int lvl) { return Random.NormalIntRange(0, Math.round(1 + 0.45f * lvlOr(lvl))); }
}
