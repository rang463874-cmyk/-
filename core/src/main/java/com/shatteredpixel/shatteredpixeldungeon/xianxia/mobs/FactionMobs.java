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
			sealDoors(Terrain.LOCKED_DOOR);
		}

		protected void sealDoors(int barrier) {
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
						Dungeon.level.set(c, barrier);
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
			beforeGoods(won);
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
				if (m instanceof BaguaPillar || m instanceof BloodDoll || m instanceof ShopBeast) vanish(m);
			}
			vanish(this);
			if (h != null) Buff.detach(h, BloodDebt.class);
			afterEnd(h, won);
		}

		protected void onEnd(boolean won) { }

		/** before the goods are taken (the yao chief leaves its unbroken cores) */
		protected void beforeGoods(boolean won) { }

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
		{ spriteClass = NpcSprites.OrthodoxMerchant.class; }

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
			spriteClass = NpcSprites.BaguaPillar.class;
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
		{ spriteClass = NpcSprites.DemonicMerchant.class; }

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


	// ---------- 만요 상회 대장 ----------

	/** a raid boss standing in this cell's shop, or null (no buying while the shop fights) */
	public static RaidBoss raidAt(int cell) {
		if (Dungeon.level == null) return null;
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof RaidBoss && m.isAlive() && !((RaidBoss) m).done && ((RaidBoss) m).inRoom(cell)) return (RaidBoss) m;
		}
		return null;
	}

	/**
	 * 만요 상회 대장 (萬妖商會 大掌櫃), the yao guild's tiger merchant. Threatened, it breaks open its yao core and turns into a
	 * great white tiger / three-eyed fox beast (large, faster, heavier blows) behind a barrier of vines over the doors.
	 * Every third turn it roars (pushes the hero next to it 2 tiles, stuns for a turn, lets two beasts out of the shop's cages);
	 * each refined yao core it swallows from the shelves turns its claws fire (bleeding + burning) -> wood (roots) -> thunder
	 * (chain shock), and the claws sweep a 3-tile fan; when the hero is 3 or more tiles away it crouches a turn and charges
	 * in a straight line, smashing the shelves on its way. At 35% it pockets the rest of the stock and escapes through the
	 * roof; the cores that survived on the floor are the spoils.
	 */
	public static class YaoChief extends RaidBoss {
		{
			spriteClass = NpcSprites.YaoBeast.class;
			properties.add(Property.LARGE);
			baseSpeed = 1.5f;
		}

		public static final int CORES = 4;
		public static final int ROAR_EVERY = 3, SWALLOW_EVERY = 4;

		/** 0 none, 1 fire, 2 wood, 3 thunder */
		private int element = 0;
		private int roarCd = ROAR_EVERY, swallowCd = SWALLOW_EVERY;
		private boolean inhaling = false;

		@Override public Faction faction() { return Faction.YAO; }
		@Override public int tintColor() { return element == 1 ? 0xFFB080 : element == 2 ? 0xB0FF90 : element == 3 ? 0xB0D0FF : 0xF4F0E0; }
		/** the owner's beast picture is tinted by the claws' element (NpcSprites.YaoBeast); 0 = as drawn */
		public int elementColor() { return element == 1 ? 0xFF6020 : element == 2 ? 0x40E040 : element == 3 ? 0x60A0FF : 0; }
		@Override public float tintStrength() { return 0.45f; }
		@Override public float tintScale() { return 1.5f; }
		@Override protected float retreatAt() { return 0.35f; }
		@Override protected float hpMult() { return 1.1f; }

		@Override
		public int damageRoll() {
			return Math.round(super.damageRoll() * 1.4f); //beast form
		}

		@Override
		protected void onBegin(Hero h) {
			sealDoors(Terrain.BARRICADE);
			ArrayList<Integer> spots = new ArrayList<>();
			for (int c : interior()) {
				if (c != pos && c != h.pos && Actor.findChar(c) == null && Dungeon.level.passable[c] && Dungeon.level.heaps.get(c) == null) spots.add(c);
			}
			Random.shuffle(spots);
			for (int i = 0; i < CORES && !spots.isEmpty(); i++) {
				Heap heap = Dungeon.level.drop(new com.shatteredpixel.shatteredpixeldungeon.xianxia.items.YaoCore(), spots.remove(0));
				heap.type = Heap.Type.FOR_SALE;
				if (heap.sprite != null) heap.sprite.view(heap);
			}
			swallow();
			if (fx() && sprite != null) {
				sprite.emitter().burst(Speck.factory(Speck.STAR), 10);
				sprite.resetColor();
			}
			GLog.n(Messages.get(this, "transform"));
		}

		private ArrayList<Heap> cores() {
			ArrayList<Heap> out = new ArrayList<>();
			for (Heap heap : FactionShops.goods(left, top, right, bottom)) {
				if (heap.peek() instanceof com.shatteredpixel.shatteredpixeldungeon.xianxia.items.YaoCore) out.add(heap);
			}
			return out;
		}

		/** swallows the nearest refined core on the shelves: the next element */
		private void swallow() {
			Heap best = null;
			for (Heap heap : cores()) {
				if (best == null || Dungeon.level.distance(pos, heap.pos) < Dungeon.level.distance(pos, best.pos)) best = heap;
			}
			if (best == null) return;
			if (fx() && Dungeon.level.heroFOV[best.pos]) CellEmitter.get(best.pos).burst(Speck.factory(Speck.STAR), 6);
			best.destroy();
			element = element % 3 + 1;
			if (sprite != null) {
				sprite.resetColor();
				if (fx()) sprite.showStatus(com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.WARNING, Messages.get(this, "el_" + element));
			}
			GLog.w(Messages.get(this, "swallow", Messages.get(this, "el_" + element)));
		}

		private ArrayList<Integer> roarCells() {
			ArrayList<Integer> out = new ArrayList<>();
			for (int d : PathFinder.NEIGHBOURS8) {
				int c = pos + d;
				if (c >= 0 && c < Dungeon.level.length() && !Dungeon.level.solid[c]) out.add(c);
			}
			return out;
		}

		@Override
		protected boolean onTurn() {
			if (paralysed > 0) return false;
			if (--swallowCd <= 0) {
				swallowCd = SWALLOW_EVERY;
				swallow();
			}
			if (inhaling) {
				inhaling = false;
				roar();
				spend(TICK);
				return true;
			}
			if (--roarCd <= 1) {
				roarCd = ROAR_EVERY;
				inhaling = true;
				for (int c : roarCells()) GameScene.targetedCell(c, 1f);
				if (fx() && sprite != null) sprite.showStatus(com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite.WARNING, Messages.get(this, "skill_roar"));
				if (Dungeon.hero != null) Dungeon.hero.interrupt();
			}
			return false;
		}

		private void roar() {
			if (fx() && sprite != null) {
				sprite.centerEmitter().start(Speck.factory(Speck.SCREAM), 0.3f, 3);
				com.watabou.noosa.audio.Sample.INSTANCE.play(com.shatteredpixel.shatteredpixeldungeon.Assets.Sounds.CHALLENGE);
			}
			for (int c : roarCells()) {
				Char ch = Actor.findChar(c);
				if (ch == null || ch.alignment == alignment) continue;
				int to = c + (c - pos);
				com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica traj = new com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica(c, to + (c - pos), com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.MAGIC_BOLT);
				if (traj.dist > 0) com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave.throwChar(ch, traj, 2, false, true, this);
				if (ch.isAlive()) Buff.prolong(ch, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis.class, 1f);
			}
			//the cages open
			int alive = 0;
			for (Mob m : Dungeon.level.mobs) if (m instanceof ShopBeast && m.isAlive()) alive++;
			ArrayList<Integer> spots = new ArrayList<>();
			for (int c : corners()) if (Actor.findChar(c) == null && Dungeon.level.passable[c]) spots.add(c);
			Random.shuffle(spots);
			for (int i = 0; i < 2 && alive < 4 && !spots.isEmpty(); i++, alive++) {
				ShopBeast b = i == 0 ? new SpiritFox() : new IronCub();
				summon(b, spots.remove(0));
			}
			GLog.w(Messages.get(this, "roared"));
		}

		@Override
		protected boolean getCloser(int target) {
			return !inhaling && super.getCloser(target);
		}

		@Override protected int skillCount() { return 2; }

		@Override
		protected int[] prepare(int s, Char target) {
			if (inhaling || target == null) return null;
			int d = Dungeon.level.distance(pos, target.pos);
			if (s == 0) {
				if (d > 2) return null;
				return fan(target.pos, 3);
			}
			if (d < 3) return null;
			int[] path = line(target.pos, 9);
			return contains(path, target.pos) ? path : null;
		}

		/** the tiles within r whose direction is within 45 degrees of the target's */
		private int[] fan(int target, int r) {
			int w = Dungeon.level.width();
			int px = pos % w, py = pos / w;
			float tx = target % w - px, ty = target / w - py;
			float tl = (float) Math.sqrt(tx * tx + ty * ty);
			ArrayList<Integer> out = new ArrayList<>();
			if (tl == 0) return null;
			for (int c = 0; c < Dungeon.level.length(); c++) {
				int dx = c % w - px, dy = c / w - py;
				if (c == pos || Math.max(Math.abs(dx), Math.abs(dy)) > r || Dungeon.level.solid[c]) continue;
				float l = (float) Math.sqrt(dx * dx + dy * dy);
				if ((dx * tx + dy * ty) / (l * tl) < 0.7f) continue;
				com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica b = new com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica(pos, c, com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.STOP_TARGET | com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica.STOP_SOLID);
				if (b.collisionPos != c) continue;
				out.add(c);
			}
			return toArray(out);
		}

		@Override
		protected void release(int s, int[] cells) {
			if (s == 0) {
				ArrayList<Char> hit = new ArrayList<>();
				for (int c : cells) {
					Char ch = strike(c, 0.9f);
					if (ch != null && ch.isAlive()) hit.add(ch);
					if (fx() && Dungeon.level.heroFOV[c]) CellEmitter.get(c).burst(Speck.factory(element == 2 ? Speck.STAR : element == 3 ? Speck.LIGHT : Speck.WOOL), 3);
				}
				for (Char ch : hit) {
					if (element == 1) {
						Buff.affect(ch, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding.class).set(Math.max(2, skillMin() / 2));
						Buff.affect(ch, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning.class).reignite(ch, 4f);
					} else if (element == 2) {
						Buff.prolong(ch, Roots.class, 2f);
					} else if (element == 3) {
						chain(ch);
					}
				}
				return;
			}
			//the charge: run down the line, smashing shelves, stopping at the first one in the way
			int from = pos, to = pos;
			for (int c : cells) {
				Char ch = Actor.findChar(c);
				if (ch != null && ch != this) {
					strike(c, 1.5f);
					break;
				}
				Heap heap = Dungeon.level.heaps.get(c);
				if (heap != null && heap.type == Heap.Type.FOR_SALE) {
					if (fx() && Dungeon.level.heroFOV[c]) CellEmitter.get(c).burst(Speck.factory(Speck.WOOL), 8);
					heap.destroy();
					GLog.w(Messages.get(this, "smashed"));
				}
				if (!Dungeon.level.passable[c]) break;
				to = c;
			}
			if (to != from) {
				pos = to;
				if (fx() && sprite != null) sprite.move(from, to);
				Dungeon.level.occupyCell(this);
			}
		}

		/** thunder claws: the shock jumps to up to two more foes within 2 */
		private void chain(Char first) {
			ArrayList<Char> done = new ArrayList<>();
			done.add(first);
			Char cur = first;
			for (int j = 0; j < 2; j++) {
				Char next = null;
				for (Char ch : Actor.chars()) {
					if (ch == this || ch.alignment == alignment || done.contains(ch) || !ch.isAlive()) continue;
					if (Dungeon.level.distance(cur.pos, ch.pos) <= 2) { next = ch; break; }
				}
				if (next == null) break;
				done.add(next);
				cur = next;
			}
			for (Char ch : done) {
				int dmg = Math.max(1, Math.round(Random.NormalIntRange(skillMin(), skillMax()) * 0.35f));
				ch.damage(dmg, new com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfLightning());
				if (fx() && ch.sprite != null) ch.sprite.centerEmitter().burst(com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle.FACTORY, 6);
				if (ch == Dungeon.hero && !ch.isAlive()) Dungeon.fail(this);
			}
		}

		@Override protected int cooldown(int s) { return s == 0 ? 2 : 4; }
		@Override protected String skillKey(int s) { return s == 0 ? "claw" : "charge"; }

		@Override
		protected void beforeGoods(boolean won) {
			//the cores still on the floor are left behind
			for (Heap heap : cores()) {
				int c = heap.pos;
				heap.destroy();
				if (won) XianxiaHooks.dropAt(new com.shatteredpixel.shatteredpixeldungeon.xianxia.items.YaoCore(), c);
			}
		}

		@Override
		protected void onEnd(boolean won) {
			if (won) GLog.w(Messages.get(this, "escape"));
			if (fx() && sprite != null && sprite.visible) CellEmitter.get(pos).burst(Speck.factory(Speck.ROCK), 12);
		}

		@Override
		public String description() {
			return super.description() + "\n\n" + Messages.get(YaoChief.class, "status", Messages.get(this, "el_" + element), cores().size(), roarCd);
		}

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("element", element);
			b.put("roar_cd", roarCd);
			b.put("swallow_cd", swallowCd);
			b.put("inhaling", inhaling);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			element = b.getInt("element");
			roarCd = b.contains("roar_cd") ? b.getInt("roar_cd") : ROAR_EVERY;
			swallowCd = b.contains("swallow_cd") ? b.getInt("swallow_cd") : SWALLOW_EVERY;
			inhaling = b.getBoolean("inhaling");
		}
	}

	/** the beasts the guild keeps in cages (released by the chief's roar) */
	public static abstract class ShopBeast extends Mob implements UpperSprites.Tinted {
		protected int lvl;
		{
			state = HUNTING;
			alignment = Alignment.ENEMY;
		}
		protected abstract float hp();
		protected abstract float dmg();
		public ShopBeast() {
			super();
			lvl = Math.max(1, Dungeon.depth);
			setStats();
		}
		private void setStats() {
			int d = lvlOr(lvl);
			int t = Math.max(1, UpperMob.tierFor(d));
			HT = HP = Math.max(4, Math.round((lower(lvl) ? 6 + 5 * d : 40 + 6 * t) * 0.6f * hp()));
			defenseSkill = lower(lvl) ? Math.round(2 + 1.1f * d) : 30 + t;
			EXP = 0;
			maxLvl = -2;
		}
		@Override public int damageRoll() {
			int t = Math.max(1, UpperMob.tierFor(lvlOr(lvl)));
			int lo = lower(lvl) ? lowMin(lvl, 0.7f) : Math.round((14 + t) * 0.45f);
			int hi = lower(lvl) ? lowMax(lvl, 0.7f) : Math.round((28 + 2 * t) * 0.45f);
			return Math.round(Random.NormalIntRange(lo, hi) * dmg());
		}
		@Override public int attackSkill(Char t) { return lower(lvl) ? lowAcc(lvl, 1f) : 45 + 2 * Math.max(1, UpperMob.tierFor(lvlOr(lvl))); }
		@Override public float tintStrength() { return 0.5f; }
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("lvl", lvl); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); lvl = Math.max(1, b.getInt("lvl")); setStats(); HP = Math.min(HP, HT); }
	}

	/** 야생 영호: a quick spirit fox */
	public static class SpiritFox extends ShopBeast {
		{ spriteClass = UpperSprites.Rat.class; baseSpeed = 2f; }
		@Override protected float hp() { return 0.7f; }
		@Override protected float dmg() { return 1f; }
		@Override public int tintColor() { return 0xFFA040; }
		@Override public float tintScale() { return 1.1f; }
		@Override public int drRoll() { return 0; }
	}

	/** 철갑 아기곰: a small iron-hided bear */
	public static class IronCub extends ShopBeast {
		{ spriteClass = UpperSprites.Brute.class; }
		@Override protected float hp() { return 1.6f; }
		@Override protected float dmg() { return 0.8f; }
		@Override public int tintColor() { return 0x808890; }
		@Override public float tintScale() { return 0.75f; }
		@Override public int drRoll() { return Random.NormalIntRange(0, Math.max(2, lvlOr(lvl) / 2)); }
	}

	/** 혈영 인형: bursts after two turns, hurting everything around it */
	public static class BloodDoll extends Mob implements UpperSprites.Tinted {
		{
			spriteClass = NpcSprites.BloodDoll.class;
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
		return f == Faction.ORTHODOX ? new OrthodoxPursuer() : f == Faction.DEMONIC ? new DemonicPursuer() : new YaoPursuer();
	}

	/** 만요 상회 사냥꾼: a guild's hunting wolf */
	public static class YaoPursuer extends BloodWolf implements Pursuer {
		{ spriteClass = UpperSprites.Ripper.class; }  //만요 상회 사냥꾼 has no picture yet; its parent's art is its own
		protected int lvl;
		public YaoPursuer() { super(); lvl = Math.max(1, Dungeon.depth); applyStats(true); }
		@Override protected void applyStats(boolean setHP) { if (!scaled(this, lvl, setHP)) super.applyStats(setHP); }
		@Override public int baseMin() { return lower(lvl) ? lowMin(lvl, 1.0f) : super.baseMin(); }
		@Override public int baseMax() { return lower(lvl) ? lowMax(lvl, 1.0f) : super.baseMax(); }
		@Override public int attackSkill(Char t) { return lower(lvl) ? lowAcc(lvl, 1.2f) : super.attackSkill(t); }
		@Override public int drRoll() { return lower(lvl) ? lowDr(lvl) : super.drRoll(); }
		@Override public int tintColor() { return 0xE0A040; }
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("lvl", lvl); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); lvl = Math.max(1, b.getInt("lvl")); }
	}

	/** 만보루 호법: an orthodox enforcer with a flying sword */
	public static class OrthodoxPursuer extends SwordCultivator implements Pursuer {
		{ spriteClass = NpcSprites.OrthodoxPursuer.class; }  //만보루 호법: its own picture, not the sword cultivator's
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
		{ spriteClass = NpcSprites.DemonicPursuer.class; }  //암시장 추살자: its own picture, not the blood cultivator's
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
