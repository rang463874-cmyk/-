/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.BossLoot;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.MonsterLoot;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.SpiritHerb;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.SpiritPill;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Talisman;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Treasure;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.UpperSprites;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Xianxia 0.18: the owner's five gimmick rooms, on any regular floor (one at most, 35% of floors from floor 2,
 * lower and upper realm alike; names as given, rules and numbers Claude's):
 * 역행 영맥의 방 (qi flows backwards: using it fills it, waiting drains it; strike the rift core at 0 or full qi),
 * 한 뼘 시야의 미궁 방 (sight of one tile in the mist, qi use lights it up; a bonus for getting through without qi),
 * 인과 교환의 제단 방 (offer HP, qi, a pill or material, or a realm penalty for rewards, each once),
 * 중첩 잔상의 회랑 방 (echoes walk the hero's own path two steps behind and hurt whatever they bump into),
 * 천겁 잔재의 벼락 둥지 방 (lightning every third turn; a lightning rod draws it onto its surroundings).
 * Each room seeds a marker field (a Blob that never fades) over its floor; the field runs the room every turn.
 */
public class GimmickRooms {

	public static final float CHANCE = 0.35f;

	/** dev tools: the next regular floor gets a gimmick room of this kind (-1 = off) */
	public static int forceKind = -1;

	/** RegularLevel.initRooms */
	public static void addTo(ArrayList<Room> rooms) {
		if (Dungeon.branch != 0 || Dungeon.depth < 2) return;
		int kind;
		if (forceKind >= 0) {
			kind = forceKind;
			forceKind = -1;
		} else {
			if (Random.Float() >= CHANCE) return;
			kind = Random.Int(5);
		}
		switch (kind) {
			case 0: rooms.add(new ReverseVeinRoom()); break;
			case 1: rooms.add(new MistMazeRoom()); break;
			case 2: rooms.add(new KarmaAltarRoom()); break;
			case 3: rooms.add(new EchoCorridorRoom()); break;
			default: rooms.add(new ThunderNestRoom()); break;
		}
	}

	private static Hero hero() {
		return Dungeon.hero;
	}

	@SuppressWarnings("unchecked")
	private static <T extends Field> T field(Class<T> c) {
		if (Dungeon.level == null) return null;
		Blob b = Dungeon.level.blobs.get(c);
		return b != null && b.volume > 0 ? (T) b : null;
	}

	private static boolean inside(Class<? extends Field> c, Char ch) {
		Field f = field(c);
		return f != null && f.inside(ch);
	}

	// ======== hooks ========

	/** Qi.pay: in the reverse vein using qi fills it (true = handled) */
	public static boolean reversed(Char ch) {
		return ch instanceof Hero && inside(ReverseVein.class, ch);
	}

	/** Qi.pay / Talisman.use: qi was used (lights the mist) */
	public static void onQiUsed(Char ch) {
		if (!(ch instanceof Hero)) return;
		Mist m = field(Mist.class);
		if (m != null && m.inside(ch)) {
			if (!m.spent) GLog.i(Messages.get(Mist.class, "lit"));
			m.spent = true;
			m.lit = 3;
			Dungeon.observe();
		}
	}

	/** Level.updateFieldOfView: the hero's sight in the mist */
	public static float viewDistance(Char c, float dist) {
		if (!(c instanceof Hero)) return dist;
		Mist m = field(Mist.class);
		if (m == null || !m.inside(c)) return dist;
		return Math.min(dist, m.lit > 0 ? 3 : 1);
	}

	/** Char.stealth: unseen in the mist */
	public static float stealth(Char c) {
		return c instanceof Hero && inside(Mist.class, c) ? 4 : 0;
	}

	/** RealmSuppression.diff: a realm pledged to the altar */
	public static int karmaDebt(Hero h) {
		return h != null && h.buff(KarmaDebt.class) != null ? 1 : 0;
	}

	// ======== the marker field ========

	public static abstract class Field extends Blob {
		{
			alwaysVisible = true;
		}

		@Override
		protected void evolve() {
			int w = Dungeon.level.width();
			for (int i = area.left; i < area.right; i++) {
				for (int j = area.top; j < area.bottom; j++) {
					int cell = i + j * w;
					off[cell] = cur[cell];
					volume += off[cell];
				}
			}
			Hero h = hero();
			if (h != null && h.isAlive()) tick(h, cur[h.pos] > 0 || off[h.pos] > 0);
		}

		protected void tick(Hero h, boolean in) {
		}

		public boolean inside(Char ch) {
			return ch != null && cur != null && ch.pos >= 0 && ch.pos < cur.length && cur[ch.pos] > 0;
		}

		/** the room's work is done: the field fades */
		protected void end() {
			fullyClear();
		}

		protected ArrayList<Integer> cells() {
			ArrayList<Integer> out = new ArrayList<>();
			if (cur == null) return out;
			for (int c = 0; c < cur.length; c++) if (cur[c] > 0) out.add(c);
			return out;
		}

		@Override
		public String tileDesc() {
			return Messages.get(this, "desc");
		}
	}

	/** paints the room's floor and seeds its field */
	private static abstract class GimmickRoom extends SpecialRoom {
		protected void base(Level level, int floor) {
			Painter.fill(level, this, Terrain.WALL);
			Painter.fill(level, this, 1, floor);
			for (Door door : connected.values()) door.set(Door.Type.REGULAR);
		}

		protected ArrayList<Integer> interior(Level level) {
			ArrayList<Integer> out = new ArrayList<>();
			for (int y = top + 1; y < bottom; y++) {
				for (int x = left + 1; x < right; x++) out.add(level.pointToCell(new Point(x, y)));
			}
			return out;
		}

		protected void seed(Level level, Class<? extends Field> c) {
			for (int cell : interior(level)) Blob.seed(cell, 1, c, level);
		}

		protected boolean nextToDoor(Level level, int cell) {
			for (Door d : connected.values()) {
				int dc = level.pointToCell(d);
				if (level.adjacent(dc, cell) || dc == cell) return true;
			}
			return false;
		}

		/** the open interior cell farthest from the doors */
		protected int farthest(Level level) {
			int best = -1, bestD = -1;
			for (int c : interior(level)) {
				if (level.map[c] == Terrain.STATUE || level.solid[c] && level.map[c] != Terrain.EMPTY_SP) continue;
				int d = 99;
				for (Door door : connected.values()) d = Math.min(d, level.distance(c, level.pointToCell(door)));
				if (d > bestD) {
					bestD = d;
					best = c;
				}
			}
			return best;
		}

		protected int centerCell(Level level) {
			return level.pointToCell(center());
		}
	}

	/** room features are characters that never move, fight or get hurt */
	public static abstract class Fixture extends NPC implements UpperSprites.Tinted {
		{
			properties.add(Property.IMMOVABLE);
			properties.add(Property.STATIC);
			properties.add(Property.INORGANIC);
		}
		@Override public float tintScale() { return 1f; }
		@Override public void damage(int dmg, Object src) { }
		@Override public boolean isInvulnerable(Class effect) { return true; }
		@Override public boolean add(Buff buff) { return false; }
		@Override public void beckon(int cell) { }
		@Override protected boolean act() {
			spend(TICK);
			return true;
		}
		@Override public boolean reset() { return true; }
	}

	// =====================================================================
	// 1. 역행 영맥의 방 (逆行 靈脈)
	// =====================================================================

	public static class ReverseVeinRoom extends GimmickRoom {
		@Override public int minWidth() { return 7; }
		@Override public int minHeight() { return 7; }
		@Override public int maxWidth() { return 9; }
		@Override public int maxHeight() { return 9; }
		@Override
		public void paint(Level level) {
			base(level, Terrain.EMPTY_SP);
			for (int c : interior(level)) if (Random.Int(4) == 0) level.map[c] = Terrain.EMPTY_DECO;
			int core = centerCell(level);
			level.map[core] = Terrain.EMPTY_SP;
			RiftCore rc = new RiftCore();
			rc.pos = core;
			level.mobs.add(rc);
			seed(level, ReverseVein.class);
		}
	}

	public static class ReverseVein extends Field {
		private boolean told = false;
		@Override protected void tick(Hero h, boolean in) {
			if (in && !told) {
				told = true;
				GLog.w(Messages.get(ReverseVein.class, "enter"));
			}
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(Speck.factory(Speck.BLUE_LIGHT, true), 0.6f);
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("told", told); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); told = b.getBoolean("told"); }
	}

	/** 균열 코어: answers only an empty or a brimming sea of qi */
	public static class RiftCore extends Fixture {
		{ spriteClass = com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.NpcSprites.RiftCore.class; }
		@Override public int tintColor() { return 0xC04080; }
		@Override
		public boolean interact(Char c) {
			if (c != hero()) return true;
			Hero h = (Hero) c;
			Qi q = Qi.get(h);
			if (q == null) return true;
			if (q.current() <= 0) {
				//an empty sea: the core's crystallised qi falls out
				for (int i = 0; i < 2; i++) {
					MonsterLoot.Material m = randomMaterial();
					if (m != null) XianxiaHooks.dropAt(m.refine(), pos);
				}
				shatter(h, Messages.get(RiftCore.class, "empty"));
			} else if (q.current() >= q.max()) {
				Elixir.QiCap cap = Buff.affect(h, Elixir.QiCap.class);
				cap.amount += 6;
				q.refill();
				shatter(h, Messages.get(RiftCore.class, "full"));
			} else {
				if (sprite != null) sprite.showStatus(CharSprite.NEUTRAL, Messages.get(RiftCore.class, "silent"));
				GLog.i(Messages.get(RiftCore.class, "hint", q.current(), q.max()));
			}
			return true;
		}
		private void shatter(Hero h, String line) {
			GLog.p(line);
			if (sprite != null) sprite.emitter().burst(Speck.factory(Speck.BLUE_LIGHT), 12);
			Sample.INSTANCE.play(Assets.Sounds.SHATTER);
			ReverseVein f = field(ReverseVein.class);
			if (f != null) f.end();
			destroy();
			if (sprite != null) sprite.killAndErase();
		}
	}

	private static MonsterLoot.Material randomMaterial() {
		Class<?>[] pool = {MonsterLoot.BloodGrass.class, MonsterLoot.HeartSap.class, MonsterLoot.FoxTailPowder.class,
				MonsterLoot.IronMarrow.class, MonsterLoot.DreamHerb.class};
		try {
			return (MonsterLoot.Material) Random.element(pool).newInstance();
		} catch (Exception e) {
			return null;
		}
	}

	// =====================================================================
	// 2. 한 뼘 시야의 미궁 방 (一寸 視界)
	// =====================================================================

	public static class MistMazeRoom extends GimmickRoom {
		@Override public int minWidth() { return 9; }
		@Override public int minHeight() { return 9; }
		@Override public int maxWidth() { return 11; }
		@Override public int maxHeight() { return 11; }
		@Override
		public void paint(Level level) {
			base(level, Terrain.EMPTY);
			//broken steles in a close grid: always passable around them
			for (int y = top + 2; y < bottom - 1; y += 2) {
				for (int x = left + 2; x < right - 1; x += 2) {
					int c = level.pointToCell(new Point(x, y));
					if (!nextToDoor(level, c) && Random.Int(5) != 0) level.map[c] = Terrain.STATUE;
				}
			}
			int prize = farthest(level);
			Mist f = null;
			for (int c : interior(level)) f = Blob.seed(c, 1, Mist.class, level);
			if (prize >= 0) {
				level.map[prize] = Terrain.EMPTY_SP;
				Item a = Random.Int(2) == 0 ? new Elixir.InvisPill() : new Elixir.SensePill();
				level.drop(a, prize).type = Heap.Type.CHEST;
				level.drop(Talisman.randomTalisman(), prize);
				if (f != null) f.prize = prize;
			}
			//things lurking in the mist
			ArrayList<Integer> open = new ArrayList<>();
			for (int c : interior(level)) if (level.map[c] == Terrain.EMPTY && !nextToDoor(level, c) && c != prize) open.add(c);
			for (int i = 0; i < 2 && !open.isEmpty(); i++) {
				Mob m = level.createMob();
				if (m == null) break;
				m.pos = open.remove(Random.Int(open.size()));
				level.mobs.add(m);
			}
		}
	}

	public static class Mist extends Field {
		boolean spent = false;
		int lit = 0;
		int prize = -1;
		boolean rewarded = false;
		private boolean told = false;
		@Override protected void tick(Hero h, boolean in) {
			if (lit > 0) lit--;
			if (!in) return;
			if (!told) {
				told = true;
				GLog.w(Messages.get(Mist.class, "enter"));
			}
			if (h.pos == prize && !rewarded) {
				rewarded = true;
				if (!spent) {
					//through on wits alone: the mist gives up more
					XianxiaHooks.dropAt(Talisman.randomTalisman(), h.pos);
					XianxiaHooks.dropAt(new SpiritPill(), h.pos);
					GLog.p(Messages.get(Mist.class, "bonus"));
				}
			}
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(Speck.factory(Speck.SMOKE), 0.5f);
		}
		@Override public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("spent", spent);
			b.put("lit", lit);
			b.put("prize", prize);
			b.put("rewarded", rewarded);
			b.put("told", told);
		}
		@Override public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			spent = b.getBoolean("spent");
			lit = b.getInt("lit");
			prize = b.contains("prize") ? b.getInt("prize") : -1;
			rewarded = b.getBoolean("rewarded");
			told = b.getBoolean("told");
		}
	}

	// =====================================================================
	// 3. 인과 교환의 제단 방 (因果 交換)
	// =====================================================================

	public static class KarmaAltarRoom extends GimmickRoom {
		@Override public int minWidth() { return 7; }
		@Override public int minHeight() { return 7; }
		@Override public int maxWidth() { return 7; }
		@Override public int maxHeight() { return 7; }
		@Override
		public void paint(Level level) {
			base(level, Terrain.EMPTY_SP);
			int c = centerCell(level);
			level.map[c] = Terrain.PEDESTAL;
			KarmaAltar a = new KarmaAltar();
			a.pos = c;
			level.mobs.add(a);
			level.map[level.pointToCell(new Point(left + 1, top + 1))] = Terrain.STATUE;
			level.map[level.pointToCell(new Point(right - 1, top + 1))] = Terrain.STATUE;
			level.map[level.pointToCell(new Point(left + 1, bottom - 1))] = Terrain.STATUE;
			level.map[level.pointToCell(new Point(right - 1, bottom - 1))] = Terrain.STATUE;
		}
	}

	/** 경지 위압 패널티: the hero counts a realm lower against monsters for a while */
	public static class KarmaDebt extends FlavourBuff {
		public static final float DURATION = 300f;
		{
			type = buffType.NEGATIVE;
			announced = true;
		}
		@Override public int icon() { return BuffIndicator.DEGRADE; }
		@Override public float iconFadePercent() { return Math.max(0, (DURATION - visualcooldown()) / DURATION); }
	}

	/** 금빛 저울과 공양대: each offering once */
	public static class KarmaAltar extends Fixture {
		{ spriteClass = UpperSprites.Statue.class; }
		private final boolean[] used = new boolean[4];
		@Override public int tintColor() { return 0xFFD040; }

		@Override
		public boolean interact(Char c) {
			if (c != hero()) return true;
			final Hero h = (Hero) c;
			Game.runOnRenderThread(() -> {
				String[] opts = new String[4];
				for (int i = 0; i < 4; i++) {
					opts[i] = Messages.get(KarmaAltar.class, "offer_" + i) + (used[i] ? " " + Messages.get(KarmaAltar.class, "done") : "");
				}
				GameScene.show(new WndOptions(Messages.get(KarmaAltar.class, "name"), Messages.get(KarmaAltar.class, "prompt"), opts) {
					@Override
					protected void onSelect(int index) {
						offer(h, index);
					}
					@Override
					protected boolean enabled(int index) {
						return !used[index];
					}
				});
			});
			return true;
		}

		private void offer(Hero h, int i) {
			if (used[i]) return;
			switch (i) {
				case 0: { //a quarter of the body's blood: a rare pill
					int cost = h.HT / 4;
					if (h.HP <= cost + 1) {
						GLog.w(Messages.get(KarmaAltar.class, "too_weak"));
						return;
					}
					h.damage(cost, this);
					XianxiaHooks.dropAt(Elixir.precious(), h.pos);
					XianxiaHooks.dropAt(new SpiritPill(), h.pos);
					break;
				}
				case 1: { //the whole sea of qi: a treasure material, refined
					Qi q = Qi.get(h);
					if (q == null || q.current() < q.max() / 2) {
						GLog.w(Messages.get(KarmaAltar.class, "too_little_qi"));
						return;
					}
					q.drain(q.current());
					MonsterLoot.ForgeMaterial f = MonsterLoot.randomForge();
					if (f != null) XianxiaHooks.dropAt(f.refine(), h.pos);
					XianxiaHooks.dropAt(Treasure.random(Dungeon.depth, 0), h.pos);
					break;
				}
				case 2: { //a pill or a material: something worth more in return
					GameScene.selectItem(new WndBag.ItemSelector() {
						@Override public String textPrompt() { return Messages.get(KarmaAltar.class, "choose_item"); }
						@Override public boolean itemSelectable(Item item) {
							return item instanceof Elixir || item instanceof MonsterLoot.Material || item instanceof SpiritHerb
									|| item instanceof MonsterLoot.ForgeMaterial;
						}
						@Override public void onSelect(Item item) {
							if (item == null || used[2]) return;
							int value = item.value() / Math.max(1, item.quantity());
							item.detach(h.belongings.backpack);
							used[2] = true;
							if (value >= 100) XianxiaHooks.dropAt(Treasure.random(Dungeon.depth, 1), h.pos);
							else XianxiaHooks.dropAt(Elixir.precious(), h.pos);
							XianxiaHooks.dropAt(Elixir.randomPill(), h.pos);
							accepted(h);
						}
					});
					return;
				}
				default: { //a realm pledged: breakthrough aids
					Buff.affect(h, KarmaDebt.class, KarmaDebt.DURATION);
					Elixir.BreakAid.grant(h, 0.6f);
					XianxiaHooks.dropAt(new Elixir.BreakthroughPill(), h.pos);
					break;
				}
			}
			used[i] = true;
			accepted(h);
		}

		private void accepted(Hero h) {
			GLog.p(Messages.get(KarmaAltar.class, "accepted"));
			if (sprite != null) sprite.emitter().burst(Speck.factory(Speck.LIGHT), 8);
			Sample.INSTANCE.play(Assets.Sounds.CHARMS);
		}

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("used", used); }
		@Override public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			boolean[] u = b.getBooleanArray("used");
			if (u != null) System.arraycopy(u, 0, used, 0, Math.min(4, u.length));
		}
	}

	// =====================================================================
	// 4. 중첩 잔상의 회랑 방 (重疊 殘像)
	// =====================================================================

	public static class EchoCorridorRoom extends GimmickRoom {
		@Override public int minWidth() { return 11; }
		@Override public int maxWidth() { return 15; }
		@Override public int minHeight() { return 5; }
		@Override public int maxHeight() { return 7; }
		@Override
		public void paint(Level level) {
			base(level, Terrain.EMPTY_SP);
			if (height() >= 7) {
				for (int x = left + 2; x < right - 1; x += 3) {
					int a = level.pointToCell(new Point(x, top + 2)), b = level.pointToCell(new Point(x, bottom - 2));
					if (!nextToDoor(level, a)) level.map[a] = Terrain.STATUE;
					if (!nextToDoor(level, b)) level.map[b] = Terrain.STATUE;
				}
			} else {
				for (int x = left + 3; x < right - 2; x += 4) {
					int a = level.pointToCell(new Point(x, top + 2));
					if (!nextToDoor(level, a)) level.map[a] = Terrain.STATUE;
				}
			}
			int goal = farthest(level);
			Echoes f = null;
			for (int c : interior(level)) f = Blob.seed(c, 1, Echoes.class, level);
			if (goal >= 0) {
				level.map[goal] = Terrain.PEDESTAL;
				Item prize = Random.Int(5) < 2 ? Treasure.random(Dungeon.depth, 0) : Elixir.precious();
				level.drop(prize, goal).type = Heap.Type.CHEST;
				if (f != null) f.goal = goal;
			}
		}
	}

	public static class Echoes extends Field {
		private final ArrayList<Integer> trail = new ArrayList<>();
		private int turnsIn = 0;
		private boolean hit = false;
		private boolean rewarded = false;
		int goal = -1;
		private boolean told = false;

		@Override protected void tick(Hero h, boolean in) {
			if (!in) {
				if (!trail.isEmpty() || turnsIn > 0) {
					trail.clear();
					turnsIn = 0;
					for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
						if (m instanceof Echo) ((Echo) m).fade();
					}
				}
				return;
			}
			if (!told) {
				told = true;
				GLog.w(Messages.get(Echoes.class, "enter"));
			}
			if (trail.isEmpty() || trail.get(trail.size() - 1) != h.pos) trail.add(h.pos);
			turnsIn++;
			int alive = 0;
			for (Mob m : Dungeon.level.mobs) if (m instanceof Echo && m.isAlive()) alive++;
			//an afterimage rises where the hero stood two steps ago
			if (alive < 3 && trail.size() >= 3 && (turnsIn == 3 || turnsIn % 6 == 3)) {
				int at = trail.size() - 3;
				int cell = trail.get(at);
				if (Actor.findChar(cell) == null) {
					Echo e = new Echo();
					e.pos = cell;
					e.idx = at;
					GameScene.add(e);
					if (e.sprite != null) e.sprite.alpha(0.6f);
				}
			}
			if (h.pos == goal && !rewarded) {
				rewarded = true;
				if (!hit) {
					XianxiaHooks.dropAt(new SpiritPill(), h.pos);
					MonsterLoot.ForgeMaterial f = MonsterLoot.randomForge();
					if (f != null) XianxiaHooks.dropAt(f, h.pos);
					GLog.p(Messages.get(Echoes.class, "clean"));
				}
			}
		}

		int trailCell(int i) {
			return i >= 0 && i < trail.size() ? trail.get(i) : -1;
		}

		int trailSize() {
			return trail.size();
		}

		void struckHero() {
			hit = true;
		}

		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(Speck.factory(Speck.LIGHT, true), 1.2f);
		}

		@Override public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			int[] t = new int[trail.size()];
			for (int i = 0; i < t.length; i++) t[i] = trail.get(i);
			b.put("trail", t);
			b.put("turns_in", turnsIn);
			b.put("hit", hit);
			b.put("rewarded", rewarded);
			b.put("goal", goal);
			b.put("told", told);
		}
		@Override public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			trail.clear();
			int[] t = b.getIntArray("trail");
			if (t != null) for (int c : t) trail.add(c);
			turnsIn = b.getInt("turns_in");
			hit = b.getBoolean("hit");
			rewarded = b.getBoolean("rewarded");
			goal = b.contains("goal") ? b.getInt("goal") : -1;
			told = b.getBoolean("told");
		}
	}

	/** 과거 잔상: walks the hero's own trail, two steps behind; bumps hurt whoever stands in its way */
	public static class Echo extends NPC implements UpperSprites.Tinted {
		{
			spriteClass = com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.NpcSprites.Echo.class;
			properties.add(Property.INORGANIC);
			properties.add(Property.STATIC);
			flying = true;
		}
		int idx = 0;
		@Override public int tintColor() { return 0xC0E0FF; }
		@Override public float tintScale() { return 1f; }
		@Override public void damage(int dmg, Object src) { }
		@Override public boolean isInvulnerable(Class effect) { return true; }
		@Override public boolean add(Buff buff) { return false; }
		@Override public boolean interact(Char c) { return true; }
		@Override public void beckon(int cell) { }
		@Override public boolean reset() { return true; }

		void fade() {
			if (sprite != null) sprite.emitter().burst(Speck.factory(Speck.LIGHT), 4);
			destroy();
			if (sprite != null) sprite.killAndErase();
		}

		@Override
		protected boolean act() {
			Echoes f = field(Echoes.class);
			if (f == null) {
				fade();
				return true;
			}
			int next = f.trailCell(idx + 1);
			if (next < 0) {
				spend(TICK);
				return true;
			}
			Char ch = Actor.findChar(next);
			if (ch != null && !(ch instanceof Echo)) {
				int dmg = Math.max(1, Math.round((2 + Dungeon.scalingDepth() * 0.8f) * Random.Float(0.8f, 1.2f)));
				if (ch == hero()) f.struckHero();
				ch.damage(dmg, this);
				if (ch.sprite != null) ch.sprite.flash();
				if (sprite != null) sprite.attack(next);
				if (ch == hero() && !ch.isAlive()) Dungeon.fail(this);
				spend(TICK);
				return true;
			}
			if (ch == null) {
				int old = pos;
				pos = next;
				idx++;
				if (sprite != null) sprite.move(old, next);
			}
			spend(TICK);
			return true;
		}

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("idx", idx); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); idx = b.getInt("idx"); }
	}

	// =====================================================================
	// 5. 천겁 잔재의 벼락 둥지 방 (天劫 殘滓)
	// =====================================================================

	public static class ThunderNestRoom extends GimmickRoom {
		@Override public int minWidth() { return 9; }
		@Override public int minHeight() { return 9; }
		@Override public int maxWidth() { return 11; }
		@Override public int maxHeight() { return 11; }
		@Override
		public void paint(Level level) {
			base(level, Terrain.EMBERS);
			for (int c : interior(level)) if (Random.Int(7) == 0) level.map[c] = Terrain.EMPTY_SP;
			int[] rods = {level.pointToCell(new Point(left + 2, top + 2)), level.pointToCell(new Point(right - 2, bottom - 2))};
			for (int c : rods) {
				level.map[c] = Terrain.EMPTY_SP;
				LightningRod r = new LightningRod();
				r.pos = c;
				level.mobs.add(r);
			}
			seed(level, ThunderNest.class);
		}
	}

	public static class ThunderNest extends Field {
		private int timer = 0;
		private int[] marks = null;
		private boolean heroMarked = false;
		private int dodges = 0;
		private boolean wardGiven = false;
		private boolean told = false;

		private LightningRod activeRod() {
			for (Mob m : Dungeon.level.mobs) if (m instanceof LightningRod && ((LightningRod) m).active) return (LightningRod) m;
			return null;
		}

		@Override protected void tick(Hero h, boolean in) {
			if (marks != null) {
				strike(h);
				return;
			}
			if (!in) {
				timer = 0;
				return;
			}
			if (!told) {
				told = true;
				GLog.w(Messages.get(ThunderNest.class, "enter"));
			}
			if (++timer < 3) return;
			timer = 0;
			ArrayList<Integer> cells = new ArrayList<>();
			LightningRod rod = activeRod();
			if (rod != null) {
				//the rod draws the strikes onto the tiles round it
				for (int d : PathFinder.NEIGHBOURS8) {
					int c = rod.pos + d;
					if (cur[c] > 0 && !Dungeon.level.solid[c]) cells.add(c);
				}
			} else {
				ArrayList<Integer> pool = new ArrayList<>();
				for (int c : cells()) if (!Dungeon.level.solid[c] && c != h.pos) pool.add(c);
				for (int i = 0; i < 6 && !pool.isEmpty(); i++) cells.add(pool.remove(Random.Int(pool.size())));
				cells.add(h.pos);
			}
			marks = new int[cells.size()];
			for (int i = 0; i < marks.length; i++) {
				marks[i] = cells.get(i);
				GameScene.targetedCell(marks[i], 1f);
			}
			heroMarked = cells.contains(h.pos);
			Sample.INSTANCE.play(Assets.Sounds.CHARGEUP, 0.6f);
			h.interrupt();
		}

		private void strike(Hero h) {
			int[] cells = marks;
			marks = null;
			boolean onMark = false, charged = false;
			int dmg = Math.max(2, Math.round((4 + Dungeon.scalingDepth() * 1.2f) * Random.Float(0.85f, 1.15f)));
			for (int c : cells) {
				CellEmitter.get(c).burst(SparkParticle.FACTORY, 6);
				if (c == h.pos) onMark = true;
				if (Dungeon.level.adjacent(c, h.pos)) charged = true;
				Char ch = Actor.findChar(c);
				if (ch == null || !ch.isAlive() || ch instanceof Fixture) continue;
				if (ch == h) {
					if (Elixir.TribulationWard.absorb(h)) continue;
					h.damage(dmg, this);
					if (!h.isAlive()) Dungeon.fail(this);
				} else {
					ch.damage(dmg * 2, this);
					if (!ch.isAlive() && ch.alignment == Char.Alignment.ENEMY && Random.Int(2) == 0) {
						XianxiaHooks.dropAt(new BossLoot.ThunderShard(), c);
					}
				}
			}
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
			if (!h.isAlive()) return;
			if (heroMarked && !onMark) {
				dodges++;
				Qi q = Qi.get(h);
				if (q != null) q.gain(2 + RealmSuppression.heroRealm(h));
				if (h.sprite != null) h.sprite.showStatus(CharSprite.POSITIVE, Messages.get(ThunderNest.class, "dodged"));
				BossLoot.onTribulationDodge(h);
				if (dodges >= 3 && !wardGiven) {
					wardGiven = true;
					XianxiaHooks.dropAt(new Elixir.TribulationWardPill(), h.pos);
					GLog.p(Messages.get(ThunderNest.class, "ward"));
				}
			} else if (charged && !onMark) {
				//standing beside a strike: its spill charges the sea of qi
				Qi q = Qi.get(h);
				if (q != null) q.gain(3);
				if (h.sprite != null) h.sprite.showStatus(CharSprite.POSITIVE, Messages.get(ThunderNest.class, "charged"));
			}
			heroMarked = false;
		}

		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(SparkParticle.STATIC, 0.8f);
		}

		@Override public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("timer", timer);
			if (marks != null) b.put("marks", marks);
			b.put("hero_marked", heroMarked);
			b.put("dodges", dodges);
			b.put("ward_given", wardGiven);
			b.put("told", told);
		}
		@Override public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			timer = b.getInt("timer");
			marks = b.contains("marks") ? b.getIntArray("marks") : null;
			heroMarked = b.getBoolean("hero_marked");
			dodges = b.getInt("dodges");
			wardGiven = b.getBoolean("ward_given");
			told = b.getBoolean("told");
		}
	}

	/** 피뢰 영석: tap to wake it (only one wakes at a time); the strikes then fall round it */
	public static class LightningRod extends Fixture {
		{ spriteClass = com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.NpcSprites.LightningRod.class; }
		boolean active = false;
		public boolean isActive() { return active; }
		@Override public int tintColor() { return active ? 0x80C0FF : 0x405060; }
		@Override public float tintStrength() { return 0.7f; }
		@Override
		public boolean interact(Char c) {
			if (c != hero()) return true;
			for (Mob m : Dungeon.level.mobs) {
				if (m instanceof LightningRod && m != this && ((LightningRod) m).active) {
					((LightningRod) m).active = false;
					if (m.sprite != null) m.sprite.resetColor();
				}
			}
			active = !active;
			if (sprite != null) {
				sprite.resetColor();
				sprite.showStatus(CharSprite.NEUTRAL, Messages.get(LightningRod.class, active ? "on" : "off"));
				if (active) sprite.emitter().burst(SparkParticle.FACTORY, 8);
			}
			return true;
		}
		@Override public String description() {
			return Messages.get(this, "desc") + "\n\n" + Messages.get(LightningRod.class, active ? "state_on" : "state_off");
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("active", active); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); active = b.getBoolean("active"); }
	}
}
