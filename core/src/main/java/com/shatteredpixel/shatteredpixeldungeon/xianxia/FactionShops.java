/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.Room;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special.SpecialRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.CultivationManual;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.DaoLoot;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.MethodManual;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.MonsterLoot;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.RecipeScroll;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.SpellSlip;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.SpiritHerb;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.FactionMobs;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.NpcSprites;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.UpperMob.Faction;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.UpperSprites;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Xianxia 0.21 (owner): faction shops (세력 상점). The orthodox (정도), demonic (마도) and yao (요족) factions each keep a shop
 * that sells only method manuals, spell slips and secret recipes, paid with that faction's contribution (공헌도).
 * Contribution comes from selling equipment, pills and the like to a shop, and from its errands (의뢰).
 * An orthodox hero can raid the demonic shop and a demonic hero the orthodox one (FactionMobs.RaidBoss);
 * a won raid gives a reward and sets that faction's pursuers (추격대) on the hero for a few floors.
 */
public class FactionShops {

	public static final float CHANCE = 0.3f;
	public static final int PURSUIT_FLOORS = 3;

	/** dev tools: the next regular floor gets a shop of this faction (-1 = off) */
	public static int forceFaction = -1;

	public static Faction of(Hero h) {
		if (h == null) return null;
		switch (h.heroClass) {
			case ORTHODOX: return Faction.ORTHODOX;
			case DEMONIC: return Faction.DEMONIC;
			case YAO: return Faction.YAO;
			default: return null;
		}
	}

	public static Faction rival(Faction f) {
		if (f == Faction.ORTHODOX) return Faction.DEMONIC;
		if (f == Faction.DEMONIC) return Faction.ORTHODOX;
		return null;
	}

	/** the orthodox and demonic shops refuse each other's cultivators; they can only raid */
	public static boolean hostile(Hero h, Faction shop) {
		Faction own = of(h);
		return own != null && rival(own) == shop;
	}

	public static String title(Faction f) {
		return Messages.get(FactionShops.class, "faction_" + f.name().toLowerCase());
	}

	private static HeroClass classOf(Faction f) {
		switch (f) {
			case ORTHODOX: return HeroClass.ORTHODOX;
			case DEMONIC: return HeroClass.DEMONIC;
			default: return HeroClass.YAO;
		}
	}

	private static final List<SpiritRoot.Element> ORTHODOX_EL = Arrays.asList(SpiritRoot.Element.METAL, SpiritRoot.Element.WATER, SpiritRoot.Element.THUNDER);
	private static final List<SpiritRoot.Element> DEMONIC_EL = Arrays.asList(SpiritRoot.Element.FIRE, SpiritRoot.Element.ICE, SpiritRoot.Element.EARTH);
	private static final List<SpiritRoot.Element> YAO_EL = Arrays.asList(SpiritRoot.Element.WOOD, SpiritRoot.Element.WIND, SpiritRoot.Element.EARTH, SpiritRoot.Element.FIRE);

	private static List<SpiritRoot.Element> elements(Faction f) {
		switch (f) {
			case ORTHODOX: return ORTHODOX_EL;
			case DEMONIC: return DEMONIC_EL;
			default: return YAO_EL;
		}
	}

	// ================= state =================

	public static final int Q_NONE = 0, Q_HUNT = 1, Q_SLAY = 2, Q_DELIVER = 3;

	/** contribution, errands and pursuit, kept on the hero for the run */
	public static class State extends Buff {
		{ revivePersists = true; }
		public int[] contrib = new int[3];
		public int[] qType = new int[3], qNeed = new int[3], qProg = new int[3], qReward = new int[3];
		public String[] qItem = {"", "", ""};
		public int pursuer = -1, pursuitLeft = 0, raidsWon = 0;
		public ArrayList<Integer> pursuedDepths = new ArrayList<>();

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("contrib", contrib);
			b.put("q_type", qType);
			b.put("q_need", qNeed);
			b.put("q_prog", qProg);
			b.put("q_reward", qReward);
			b.put("q_item", qItem);
			b.put("pursuer", pursuer);
			b.put("pursuit_left", pursuitLeft);
			b.put("raids_won", raidsWon);
			int[] d = new int[pursuedDepths.size()];
			for (int i = 0; i < d.length; i++) d[i] = pursuedDepths.get(i);
			b.put("pursued", d);
		}

		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			contrib = fit(b.getIntArray("contrib"));
			qType = fit(b.getIntArray("q_type"));
			qNeed = fit(b.getIntArray("q_need"));
			qProg = fit(b.getIntArray("q_prog"));
			qReward = fit(b.getIntArray("q_reward"));
			String[] items = b.getStringArray("q_item");
			qItem = new String[]{"", "", ""};
			if (items != null) for (int i = 0; i < Math.min(3, items.length); i++) qItem[i] = items[i];
			pursuer = b.contains("pursuer") ? b.getInt("pursuer") : -1;
			pursuitLeft = b.getInt("pursuit_left");
			raidsWon = b.getInt("raids_won");
			pursuedDepths.clear();
			int[] d = b.getIntArray("pursued");
			if (d != null) for (int x : d) pursuedDepths.add(x);
		}

		private static int[] fit(int[] a) {
			int[] out = new int[3];
			if (a != null) System.arraycopy(a, 0, out, 0, Math.min(3, a.length));
			return out;
		}
	}

	public static State state(Hero h) {
		State s = h.buff(State.class);
		return s != null ? s : Buff.affect(h, State.class);
	}

	public static int contribution(Hero h, Faction f) {
		return state(h).contrib[f.ordinal()];
	}

	public static void gain(Hero h, Faction f, int n) {
		if (h == null || f == null || n <= 0) return;
		state(h).contrib[f.ordinal()] += n;
		GLog.p(Messages.get(FactionShops.class, "gained", n, title(f)));
	}

	public static String contribLine(Hero h) {
		State s = state(h);
		return Messages.get(FactionShops.class, "contrib_line", s.contrib[0], s.contrib[1], s.contrib[2]);
	}

	// ================= the room =================

	/** RegularLevel.initRooms */
	public static void addTo(ArrayList<Room> rooms) {
		if (Dungeon.branch != 0 || Dungeon.depth < 2) return;
		Hero h = Dungeon.hero;
		if (h == null || !h.heroClass.isXianxia()) return;
		Faction f;
		if (forceFaction >= 0) {
			f = Faction.values()[Math.min(2, forceFaction)];
			forceFaction = -1;
		} else {
			if (Random.Float() >= CHANCE) return;
			Faction own = of(h);
			if (own == null) f = Random.element(Faction.values());
			else {
				float r = Random.Float();
				f = r < 0.4f ? own : r < 0.7f ? Faction.YAO : (rival(own) != null ? rival(own) : Random.element(Faction.values()));
			}
		}
		ShopRoom room = new ShopRoom();
		room.faction = f;
		rooms.add(room);
	}

	public static class ShopRoom extends SpecialRoom {
		public Faction faction = Faction.ORTHODOX;

		@Override public int minWidth() { return 7; }
		@Override public int minHeight() { return 7; }
		@Override public int maxWidth() { return 9; }
		@Override public int maxHeight() { return 9; }

		@Override
		public void paint(Level level) {
			Painter.fill(level, this, Terrain.WALL);
			Painter.fill(level, this, 1, Terrain.EMPTY_SP);
			for (Room.Door door : connected.values()) door.set(Room.Door.Type.REGULAR);

			Point c = center();
			int mc = level.pointToCell(c);
			Merchant m = new Merchant();
			m.setFaction(faction);
			m.pos = mc;
			m.left = left; m.top = top; m.right = right; m.bottom = bottom;
			level.mobs.add(m);

			ArrayList<Integer> ring = new ArrayList<>(), rest = new ArrayList<>();
			for (int y = top + 1; y < bottom; y++) {
				for (int x = left + 1; x < right; x++) {
					int cell = level.pointToCell(new Point(x, y));
					if (cell == mc || nextToDoor(level, cell)) continue;
					boolean edge = x == left + 1 || x == right - 1 || y == top + 1 || y == bottom - 1;
					(edge ? ring : rest).add(cell);
				}
			}
			Random.shuffle(ring);
			Random.shuffle(rest);
			ring.addAll(rest);
			for (Item it : stock(faction, Dungeon.depth)) {
				if (ring.isEmpty()) break;
				Heap heap = level.drop(it, ring.remove(0));
				heap.type = Heap.Type.FOR_SALE;
			}
		}

		private boolean nextToDoor(Level level, int cell) {
			for (Room.Door d : connected.values()) {
				int dc = level.pointToCell(d);
				if (dc == cell || level.adjacent(dc, cell)) return true;
			}
			return false;
		}
	}

	// ================= stock and prices =================

	public static ArrayList<Item> stock(Faction f, int depth) {
		ArrayList<Item> out = new ArrayList<>();
		Hero h = Dungeon.hero;
		int top = DaoLoot.maxGrade(depth);
		//methods: the faction's own and its elements', up to one grade above what the floor gives
		ArrayList<Gongfa> methods = new ArrayList<>();
		for (Gongfa g : Gongfa.values()) {
			if (g.grade > Math.min(Gongfa.MAX_GRADE, top + 1) || g.grade < top - 2) continue;
			boolean mine = g.cls == classOf(f) || (g.cls == null && (g.element == null || elements(f).contains(g.element)));
			if (mine) methods.add(g);
		}
		pickInto(out, methods, 3, h, true);
		ArrayList<Spell> spells = new ArrayList<>();
		int stop = Math.min(3, top + 1);
		for (Spell s : Spell.values()) {
			if (s.grade > stop || s.grade < Math.min(3, top) - 2) continue;
			if (s.element == null || elements(f).contains(s.element)) spells.add(s);
		}
		pickInto(out, spells, 3, h, false);
		//secret recipes, each faction favouring its craft
		int favoured = f == Faction.ORTHODOX ? 1 : f == Faction.DEMONIC ? 0 : 2;
		ArrayList<String> seen = new ArrayList<>();
		for (int i = 0; i < 3; i++) {
			RecipeScroll r = RecipeScroll.random(Random.Int(2) == 0 ? favoured : -1);
			if (r == null) r = RecipeScroll.random(-1);
			if (r == null || seen.contains(r.output().getName())) continue;
			seen.add(r.output().getName());
			out.add(r);
		}
		return out;
	}

	@SuppressWarnings("unchecked")
	private static <T> void pickInto(ArrayList<Item> out, ArrayList<T> pool, int n, Hero h, boolean methods) {
		ArrayList<T> unknown = new ArrayList<>();
		for (T t : pool) {
			boolean known = h != null && (methods ? DaoBook.get(h).knows((Gongfa) t) : DaoBook.get(h).knows((Spell) t));
			if (!known) unknown.add(t);
		}
		for (int i = 0; i < n; i++) {
			ArrayList<T> from = !unknown.isEmpty() ? unknown : pool;
			if (from.isEmpty()) return;
			T t = from.remove(Random.Int(from.size()));
			pool.remove(t);
			unknown.remove(t);
			out.add(methods ? new MethodManual((Gongfa) t) : new SpellSlip((Spell) t));
		}
	}

	/** what an item costs in a faction shop, in that faction's contribution */
	public static int price(Item it, Faction shop) {
		int base;
		if (it instanceof MethodManual) base = 30 + 30 * ((MethodManual) it).method.grade;
		else if (it instanceof SpellSlip) base = 20 + 25 * ((SpellSlip) it).spell.grade;
		else if (it instanceof RecipeScroll) base = it.value() / 2;
		else base = Math.max(10, it.value() / 4);
		Hero h = Dungeon.hero;
		if (h != null && of(h) != shop) base = Math.round(base * 1.25f);
		return Math.max(1, base);
	}

	/** what a shop gives for an item the hero hands over */
	public static int sellValue(Item it) {
		return Math.max(1, it.value() / 10);
	}

	public static boolean canSell(Item it) {
		Hero h = Dungeon.hero;
		if (it instanceof CultivationManual || it instanceof RecipeScroll) return false;
		if (h != null && it.isEquipped(h)) return false;
		return Shopkeeper.canSell(it);
	}

	// ================= hooks =================

	/** the merchant whose shop holds this cell, or null */
	public static Merchant merchantAt(int cell) {
		if (Dungeon.level == null) return null;
		Point p = Dungeon.level.cellToPoint(cell);
		for (Mob m : Dungeon.level.mobs) {
			if (m instanceof Merchant) {
				Merchant s = (Merchant) m;
				if (p.x > s.left && p.x < s.right && p.y > s.top && p.y < s.bottom) return s;
			}
		}
		return null;
	}

	/** Heap.title: a faction shop's goods show their contribution price */
	public static String heapTitle(Heap heap) {
		if (heap.type != Heap.Type.FOR_SALE || heap.size() != 1) return null;
		Merchant m = merchantAt(heap.pos);
		if (m == null) return null;
		return Messages.get(FactionShops.class, "for_sale", heap.peek().title(), price(heap.peek(), m.faction), title(m.faction));
	}

	/** Hero.actBuy: true if a faction shop handled the purchase */
	public static boolean buy(final Hero h, final Heap heap) {
		final Merchant m = merchantAt(heap.pos);
		if (m == null) {
			//0.21.1: no buying (with gold either) while the shopkeeper fights for its shop
			if (heap.type == Heap.Type.FOR_SALE && FactionMobs.raidAt(heap.pos) != null) {
				GLog.w(Messages.get(FactionShops.class, "fighting"));
				return true;
			}
			return false;
		}
		final Item item = heap.peek();
		final int cost = price(item, m.faction);
		Game.runOnRenderThread(() -> {
			if (hostile(h, m.faction)) {
				GameScene.show(new WndOptions(m.sprite(), m.name(), Messages.get(Merchant.class, "refuse"), Messages.get(FactionShops.class, "ok")));
				return;
			}
			int have = contribution(h, m.faction);
			String msg = item.info() + "\n\n" + Messages.get(FactionShops.class, "price", cost, title(m.faction), have);
			GameScene.show(new WndOptions(new ItemSprite(item), Messages.titleCase(item.title()), msg,
					Messages.get(FactionShops.class, "buy", cost), Messages.get(FactionShops.class, "cancel")) {
				@Override protected boolean enabled(int index) { return index != 0 || contribution(h, m.faction) >= cost; }
				@Override protected void onSelect(int index) {
					if (index != 0 || contribution(h, m.faction) < cost || Dungeon.level.heaps.get(heap.pos) != heap) return;
					state(h).contrib[m.faction.ordinal()] -= cost;
					Item got = heap.pickUp();
					if (got == null) return;
					if (!got.doPickUp(h)) Dungeon.level.drop(got, heap.pos).sprite.drop();
					GLog.i(Messages.get(FactionShops.class, "bought", got.name(), cost, title(m.faction)));
				}
			});
		});
		return true;
	}

	/** XianxiaHooks.onEnemyDeath: errands and pursuers */
	public static void onEnemyDeath(Mob mob) {
		Hero h = Dungeon.hero;
		if (h == null) return;
		State s = h.buff(State.class);
		if (s == null) return;
		if (mob instanceof FactionMobs.Pursuer) gain(h, of(h) != null ? of(h) : Faction.YAO, 3);
		for (int f = 0; f < 3; f++) {
			if (s.qType[f] == Q_HUNT || (s.qType[f] == Q_SLAY && (mob.properties().contains(Char.Property.BOSS) || mob.properties().contains(Char.Property.MINIBOSS)))) {
				s.qProg[f]++;
				if (s.qProg[f] >= s.qNeed[f]) complete(h, Faction.values()[f]);
			}
		}
	}

	private static void complete(Hero h, Faction f) {
		State s = state(h);
		int reward = s.qReward[f.ordinal()];
		s.qType[f.ordinal()] = Q_NONE;
		s.qProg[f.ordinal()] = 0;
		GLog.p(Messages.get(FactionShops.class, "quest_done", title(f)));
		gain(h, f, reward);
	}

	/** XianxiaHooks.tick: the pursuers of a raided faction catch up on a new floor */
	public static void tick(Hero h) {
		State s = h.buff(State.class);
		if (s == null || s.pursuitLeft <= 0 || s.pursuer < 0) return;
		if (Dungeon.branch != 0 || !(Dungeon.level instanceof RegularLevel) || s.pursuedDepths.contains(Dungeon.depth)) return;
		s.pursuedDepths.add(Dungeon.depth);
		s.pursuitLeft--;
		Faction f = Faction.values()[s.pursuer];
		int n = Math.min(4, 2 + Dungeon.depth / 10);
		ArrayList<Integer> cells = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++) {
			int d = Dungeon.level.distance(c, h.pos);
			if (d >= 5 && d <= 9 && Dungeon.level.passable[c] && !Dungeon.level.solid[c] && Actor.findChar(c) == null
					&& !Dungeon.level.heroFOV[c]) cells.add(c);
		}
		if (cells.isEmpty()) return;
		for (int i = 0; i < n && !cells.isEmpty(); i++) {
			Mob p = FactionMobs.pursuer(f);
			p.pos = cells.remove(Random.Int(cells.size()));
			p.state = p.HUNTING;
			GameScene.add(p);
			if (p.sprite != null) p.beckon(h.pos); else p.aggro(h);
		}
		GLog.n(Messages.get(FactionShops.class, "pursuit", title(f)));
	}

	/** a raid ended: the reward and the pursuit (FactionMobs.RaidBoss) */
	public static void raidWon(Hero h, Faction raided) {
		State s = state(h);
		s.raidsWon++;
		s.pursuer = raided.ordinal();
		s.pursuitLeft = PURSUIT_FLOORS;
		s.pursuedDepths.clear();
		s.pursuedDepths.add(Dungeon.depth);
		Faction to = of(h);
		if (to == null || to == raided) {
			//a wanderer: the faction it trusts least among the other two
			to = null;
			for (Faction f : Faction.values()) {
				if (f == raided) continue;
				if (to == null || s.contrib[f.ordinal()] < s.contrib[to.ordinal()]) to = f;
			}
		}
		gain(h, to, 40 + 4 * Dungeon.depth);
	}

	// ================= errands =================

	private static final Class<?>[] DELIVERABLES = {MonsterLoot.BloodGrass.class, MonsterLoot.HeartSap.class, MonsterLoot.FoxTailPowder.class,
			MonsterLoot.IronMarrow.class, MonsterLoot.DreamHerb.class, SpiritHerb.Ginseng.class, SpiritHerb.Lingzhi.class,
			SpiritHerb.SnowLotus.class, SpiritHerb.BloodGrass.class, SpiritHerb.NineLeaf.class};

	static void assign(Hero h, Faction f) {
		State s = state(h);
		int i = f.ordinal();
		int d = Math.max(1, Dungeon.depth);
		s.qType[i] = 1 + Random.Int(3);
		s.qProg[i] = 0;
		s.qReward[i] = 20 + 3 * d;
		switch (s.qType[i]) {
			case Q_HUNT: s.qNeed[i] = 8 + d / 3; break;
			case Q_SLAY: s.qNeed[i] = 1; s.qReward[i] = Math.round(s.qReward[i] * 1.6f); break;
			default:
				s.qNeed[i] = 1;
				s.qItem[i] = Random.element(DELIVERABLES).getName();
				s.qReward[i] = Math.round(s.qReward[i] * 0.8f);
		}
	}

	static String questText(Hero h, Faction f) {
		State s = state(h);
		int i = f.ordinal();
		switch (s.qType[i]) {
			case Q_HUNT: return Messages.get(FactionShops.class, "quest_hunt", s.qNeed[i], s.qProg[i], s.qReward[i]);
			case Q_SLAY: return Messages.get(FactionShops.class, "quest_slay", s.qReward[i]);
			case Q_DELIVER: return Messages.get(FactionShops.class, "quest_deliver", itemName(s.qItem[i]), s.qReward[i]);
			default: return Messages.get(FactionShops.class, "quest_none");
		}
	}

	private static String itemName(String cls) {
		try {
			return ((Item) Class.forName(cls).newInstance()).name();
		} catch (Exception e) {
			return "?";
		}
	}

	private static Item deliverable(Hero h, Faction f) {
		State s = state(h);
		if (s.qType[f.ordinal()] != Q_DELIVER) return null;
		for (Item it : h.belongings) {
			if (it.getClass().getName().equals(s.qItem[f.ordinal()])) return it;
		}
		return null;
	}

	// ================= the merchant =================

	/** the shopkeeper of a faction shop: the orthodox 만보루 집사, the demonic 암시장 귀면상인, the yao 요족 상회 장로 */
	public static class Merchant extends GimmickRooms.Fixture {
		public Faction faction = Faction.ORTHODOX;
		public int left, top, right, bottom;

		{ spriteClass = NpcSprites.OrthodoxMerchant.class; }

		public void setFaction(Faction f) {
			faction = f;
			spriteClass = f == Faction.ORTHODOX ? NpcSprites.OrthodoxMerchant.class : f == Faction.DEMONIC ? NpcSprites.DemonicMerchant.class : NpcSprites.YaoMerchant.class;
		}

		@Override
		public int tintColor() {
			return faction == Faction.ORTHODOX ? 0xFFF0C0 : faction == Faction.DEMONIC ? 0x802030 : 0x80C060;
		}

		@Override public float tintStrength() { return 0.35f; }

		@Override
		public String name() {
			return Messages.get(Merchant.class, "name_" + faction.name().toLowerCase());
		}

		@Override
		public String description() {
			return Messages.get(Merchant.class, "desc_" + faction.name().toLowerCase());
		}

		@Override
		public boolean interact(Char c) {
			if (c != Dungeon.hero) return true;
			final Hero h = (Hero) c;
			Game.runOnRenderThread(() -> {
				if (hostile(h, faction)) hostileMenu(h);
				else menu(h);
			});
			return true;
		}

		private void menu(final Hero h) {
			State s = state(h);
			final int i = faction.ordinal();
			final Item del = deliverable(h, faction);
			String questOpt = s.qType[i] == Q_NONE ? Messages.get(Merchant.class, "opt_quest_new")
					: del != null ? Messages.get(Merchant.class, "opt_quest_deliver") : Messages.get(Merchant.class, "opt_quest_check");
			String msg = Messages.get(Merchant.class, "greet_" + faction.name().toLowerCase()) + "\n\n" + contribLine(h)
					+ "\n\n" + questText(h, faction);
			final boolean robbable = faction == Faction.YAO && h.heroClass != com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.YAO;
			String[] opts = robbable
					? new String[]{Messages.get(Merchant.class, "opt_sell"), questOpt, Messages.get(Merchant.class, "opt_rob"), Messages.get(Merchant.class, "opt_leave")}
					: new String[]{Messages.get(Merchant.class, "opt_sell"), questOpt, Messages.get(Merchant.class, "opt_leave")};
			GameScene.show(new WndOptions(sprite(), name(), msg, opts) {
				@Override protected void onSelect(int index) {
					if (robbable && index == 2) {
						robConfirm(h);
						return;
					}
					if (index == 0) sellPrompt(h);
					else if (index == 1) {
						if (state(h).qType[i] == Q_NONE) {
							assign(h, faction);
							GameScene.show(new WndOptions(sprite(), name(), questText(h, faction), Messages.get(FactionShops.class, "ok")));
						} else if (del != null) {
							Item one = del.detach(h.belongings.backpack);
							if (one != null) complete(h, faction);
						} else {
							GameScene.show(new WndOptions(sprite(), name(), questText(h, faction), Messages.get(FactionShops.class, "ok")));
						}
					}
				}
			});
		}

		private void sellPrompt(final Hero h) {
			GameScene.selectItem(new WndBag.ItemSelector() {
				@Override public String textPrompt() { return Messages.get(Merchant.class, "sell_prompt", title(faction)); }
				@Override public boolean itemSelectable(Item item) { return canSell(item); }
				@Override public void onSelect(Item item) {
					if (item == null || !canSell(item)) return;
					sellConfirm(h, item);
				}
			});
		}

		private void sellConfirm(final Hero h, final Item item) {
			final int one = Math.max(1, item.value() / Math.max(1, item.quantity()) / 10);
			final int all = sellValue(item);
			String[] opts = item.quantity() > 1
					? new String[]{Messages.get(Merchant.class, "sell_one", one), Messages.get(Merchant.class, "sell_all", all), Messages.get(FactionShops.class, "cancel")}
					: new String[]{Messages.get(Merchant.class, "sell_all", all), Messages.get(FactionShops.class, "cancel")};
			GameScene.show(new WndOptions(new ItemSprite(item), Messages.titleCase(item.title()),
					Messages.get(Merchant.class, "sell_info", title(faction)), opts) {
				@Override protected void onSelect(int index) {
					boolean stack = item.quantity() > 1;
					if (index == opts.length - 1) return;
					if (stack && index == 0) {
						Item piece = item.detach(h.belongings.backpack);
						if (piece != null) gain(h, faction, one);
					} else {
						item.detachAll(h.belongings.backpack);
						gain(h, faction, all);
					}
				}
			});
		}

		/** 0.21.1: threatening the yao guild's goods wakes its chief's beast form */
		private void robConfirm(final Hero h) {
			GameScene.show(new WndOptions(sprite(), name(), Messages.get(Merchant.class, "rob_warn"),
					Messages.get(Merchant.class, "opt_rob"), Messages.get(Merchant.class, "opt_leave")) {
				@Override protected void onSelect(int index) {
					if (index == 0) raid(h);
				}
			});
		}

		private void hostileMenu(final Hero h) {
			GameScene.show(new WndOptions(sprite(), name(), Messages.get(Merchant.class, "refuse") + "\n\n" + Messages.get(Merchant.class, "raid_warn"),
					Messages.get(Merchant.class, "opt_raid"), Messages.get(Merchant.class, "opt_leave")) {
				@Override protected void onSelect(int index) {
					if (index == 0) raid(h);
				}
			});
		}

		/** the raid: the merchant turns into its fighting form */
		public void raid(Hero h) {
			FactionMobs.RaidBoss b = faction == Faction.ORTHODOX ? new FactionMobs.Steward() : faction == Faction.DEMONIC ? new FactionMobs.GhostMerchant() : new FactionMobs.YaoChief();
			b.setRoom(left, top, right, bottom);
			b.pos = pos;
			b.HP = b.HT;
			alignment = Alignment.NEUTRAL;
			destroy();
			if (sprite != null) sprite.killAndErase();
			GameScene.add(b);
			b.begin(h);
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("faction", faction.name());
			bundle.put("room", new int[]{left, top, right, bottom});
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			try {
				setFaction(Faction.valueOf(bundle.getString("faction")));
			} catch (Exception e) {
				setFaction(Faction.ORTHODOX);
			}
			int[] r = bundle.getIntArray("room");
			if (r != null && r.length == 4) { left = r[0]; top = r[1]; right = r[2]; bottom = r[3]; }
		}
	}

	/** every FOR_SALE heap inside the room (the raid takes them back) */
	public static ArrayList<Heap> goods(int left, int top, int right, int bottom) {
		ArrayList<Heap> out = new ArrayList<>();
		if (Dungeon.level == null) return out;
		for (Heap heap : Dungeon.level.heaps.valueList()) {
			Point p = Dungeon.level.cellToPoint(heap.pos);
			if (heap.type == Heap.Type.FOR_SALE && p.x > left && p.x < right && p.y > top && p.y < bottom) out.add(heap);
		}
		return out;
	}

}
