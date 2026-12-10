/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.ToxicGas;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Gongfa;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Qi;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Spell;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.SpiritRoot;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.FormationDisk;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.MethodManual;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.MonsterLoot;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Talisman;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Treasure;
import com.watabou.noosa.Game;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Xianxia 0.14: the encounters of the owner's design book, each once per run on a floor of the lower realm
 * (rolled when first needed): the four symbols formation guardian (2.1 boss, 4.3, floors 11-14), the heart demon's
 * mirror (4.2, floors 6-9) and the gu jar of ten thousand poisons (4.4, floors 16-19). They appear in an open spot
 * out of the hero's sight on the first visit (`tick`, from XianxiaHooks.tick).
 */
public class LowerEvents {

	// ===================== state and placement =====================

	public static class State extends Buff {
		{ revivePersists = true; }
		public int guardian = -1, mirror = -1, gu = -1;
		public boolean guardianDone, mirrorDone, guDone;
		@Override public boolean act() { spend(TICK * 1000); return true; } //only a record
		@Override public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("guardian", guardian); b.put("mirror", mirror); b.put("gu", gu);
			b.put("guardian_done", guardianDone); b.put("mirror_done", mirrorDone); b.put("gu_done", guDone);
		}
		@Override public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			guardian = b.getInt("guardian"); mirror = b.getInt("mirror"); gu = b.getInt("gu");
			guardianDone = b.getBoolean("guardian_done"); mirrorDone = b.getBoolean("mirror_done"); guDone = b.getBoolean("gu_done");
		}
	}

	public static State state(Hero h) {
		State s = h.buff(State.class);
		if (s == null) {
			s = Buff.affect(h, State.class);
			s.guardian = Random.IntRange(11, 14);
			s.mirror = Random.IntRange(6, 9);
			s.gu = Random.IntRange(16, 19);
		}
		return s;
	}

	/** XianxiaHooks.tick: place this floor's encounter the first time the hero is there */
	public static void tick(Hero h) {
		if (Dungeon.branch != 0 || !(Dungeon.level instanceof RegularLevel) || Dungeon.bossLevel()) return;
		State s = state(h);
		int d = Dungeon.depth;
		if (d == s.guardian && !s.guardianDone) {
			int[] g = guardianSpot(h);
			if (g == null) return;
			s.guardianDone = true;
			placeGuardian(g[0], g[1]);
		} else if (d == s.mirror && !s.mirrorDone) {
			int c = spot(h, 2);
			if (c < 0) return;
			s.mirrorDone = true;
			placeMirror(c, h);
		} else if (d == s.gu && !s.guDone) {
			int c = spot(h, 2);
			if (c < 0) c = spot(h, 1); //cave-like layouts may have no 5x5 clearing
			if (c < 0) return;
			s.guDone = true;
			GuJar j = new GuJar();
			j.pos = c;
			GameScene.add(j);
			GLog.w(Messages.get(LowerEvents.class, "gu_hint"));
		}
	}

	/** an open square of radius r out of the hero's sight: every tile plain floor, no stairs, nobody, nothing */
	static int spot(Hero h, int r) {
		for (int c : candidates(h)) if (open(c, r)) return c;
		return -1;
	}

	/** every cell in random order, those near the hero or in sight left out */
	static ArrayList<Integer> candidates(Hero h) {
		Level l = Dungeon.level;
		ArrayList<Integer> out = new ArrayList<>();
		for (int c = 0; c < l.length(); c++) if (l.distance(c, h.pos) >= 7 && !l.heroFOV[c] && free(c)) out.add(c);
		Random.shuffle(out);
		return out;
	}

	static boolean free(int t) {
		Level l = Dungeon.level;
		if (t < 0 || t >= l.length()) return false;
		int m = l.map[t];
		return l.passable[t] && !l.avoid[t] && !l.pit[t] && (m == Terrain.EMPTY || m == Terrain.EMPTY_DECO || m == Terrain.GRASS
				|| m == Terrain.HIGH_GRASS || m == Terrain.FURROWED_GRASS || m == Terrain.EMBERS || m == Terrain.WATER)
				&& Actor.findChar(t) == null && l.heaps.get(t) == null && l.getTransition(t) == null && l.traps.get(t) == null;
	}

	static boolean open(int c, int r) {
		Level l = Dungeon.level;
		int w = l.width(), x = c % w, y = c / w;
		if (x - r < 1 || y - r < 1 || x + r >= w - 1 || y + r >= l.height() - 1) return false;
		for (int dx = -r; dx <= r; dx++) for (int dy = -r; dy <= r; dy++) if (!free(c + dx + dy * w)) return false;
		return true;
	}

	/** the guardian's ground: an open 3x3 middle and the four statue tiles 3 (else 2) tiles away, each reachable */
	static int[] guardianSpot(Hero h) {
		int w = Dungeon.level.width();
		ArrayList<Integer> cand = candidates(h);
		for (int dist = 3; dist >= 2; dist--) {
			for (int c : cand) {
				if (!open(c, 1)) continue;
				boolean ok = true;
				for (Symbol s : Symbol.values()) {
					int t = c + dist * s.dx + dist * s.dy * w;
					int between = c + (dist - 1) * s.dx + (dist - 1) * s.dy * w;
					if (!free(t) || !free(between)) { ok = false; break; }
				}
				if (ok) return new int[]{c, dist};
			}
		}
		return null;
	}

	static void say(Char ch, int color, String key, Object... args) {
		if (ch.sprite != null && ch.sprite.visible) ch.sprite.showStatus(color, Messages.get(ch, key, args));
	}

	static void drop(Item it, int cell) {
		if (it != null) com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaHooks.dropAt(it, cell);
	}

	/** an inert prop of an encounter (statue, brazier, jar): never moves, only acts for its own purpose */
	public static abstract class Prop extends LowerMob {
		{
			properties.add(Char.Property.IMMOVABLE);
			properties.add(Char.Property.INORGANIC);
			state = PASSIVE;
		}
		public Prop() { super(); noRewards(); HT = HP = 10 + 3 * level; defenseSkill = 0; }
		@Override protected boolean getCloser(int target) { return false; }
		@Override protected boolean getFurther(int target) { return false; }
		@Override public int drRoll() { return 0; }
		@Override public void beckon(int cell) { }
		@Override public void aggro(Char ch) { }
		@Override public float tintScale() { return 0.7f; }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); noRewards(); defenseSkill = 0; }
	}

	// ===================== the four symbols formation guardian (2.1, 4.3) =====================

	public enum Symbol {
		DRAGON(SpiritRoot.Element.WOOD, 0x40C060, 1, 0),   //east
		TIGER(SpiritRoot.Element.METAL, 0xE8E8F0, -1, 0),  //west
		BIRD(SpiritRoot.Element.FIRE, 0xFF5020, 0, 1),     //south
		TORTOISE(SpiritRoot.Element.WATER, 0x3060C0, 0, -1); //north
		public final SpiritRoot.Element element;
		public final int color, dx, dy;
		Symbol(SpiritRoot.Element e, int color, int dx, int dy) { element = e; this.color = color; this.dx = dx; this.dy = dy; }
	}

	static void placeGuardian(int c, int dist) {
		Level l = Dungeon.level;
		FourSymbolsGuardian g = new FourSymbolsGuardian();
		g.pos = c;
		GameScene.add(g);
		for (Symbol s : Symbol.values()) {
			SymbolStatue st = new SymbolStatue();
			st.symbol = s;
			st.guardian = g.id();
			st.pos = c + dist * s.dx + dist * s.dy * l.width();
			GameScene.add(st);
		}
		GLog.w(Messages.get(LowerEvents.class, "guardian_hint"));
	}

	/** 사상 진법 수호자: links to one of the four statues every five turns and fights with its power */
	public static class FourSymbolsGuardian extends LowerMob {
		{
			spriteClass = NpcSprites.FourSymbolsGuardian.class;
			properties.add(Char.Property.MINIBOSS);
			immunities.add(ToxicGas.class);
			state = PASSIVE;
			lootChance = 0;
		}
		private int link = -1;      //the linked statue's id
		private int linkTurns = 0;
		private int[] pendingFire;
		private boolean engaged = false;
		@Override public int tintColor() { return 0xE0B040; }
		@Override public float tintScale() { return 1.25f; }
		@Override protected float hpFactor() { return 7f; }
		@Override protected float dmgFactor() { return 1.25f; }
		@Override protected float accFactor() { return 1.1f; }
		@Override protected float armorFactor() { return 1.4f; }
		public FourSymbolsGuardian() { super(); EXP = EXP * 5; }

		SymbolStatue linked() {
			Actor a = Actor.findById(link);
			return a instanceof SymbolStatue && ((SymbolStatue) a).isAlive() ? (SymbolStatue) a : null;
		}

		Symbol linkedSymbol() {
			SymbolStatue s = linked();
			return s == null ? null : s.symbol;
		}

		void unlink() {
			SymbolStatue s = linked();
			if (s != null && s.sprite != null) s.sprite.clearAura();
			if (sprite != null) sprite.clearAura();
			link = -1;
			linkTurns = 0;
		}

		void engage() {
			if (engaged) return;
			engaged = true;
			state = HUNTING;
			if (Dungeon.hero != null) aggro(Dungeon.hero);
			if (sprite != null && !BossHealthBar.isAssigned()) BossHealthBar.assignBoss(this);
			GLog.n(Messages.get(this, "notice"));
			linkTurns = 1;
		}

		@Override
		protected boolean act() {
			Hero h = Dungeon.hero;
			if (!engaged) {
				if (h != null && Dungeon.level.heroFOV[pos] && Dungeon.level.distance(pos, h.pos) <= 5) engage();
				else { spend(TICK); return true; }
			}
			if (pendingFire != null) {
				int[] cells = pendingFire;
				pendingFire = null;
				if (paralysed <= 0) {
					for (int c : cells) {
						Char ch = Actor.findChar(c);
						if (ch == null || ch == this || ch.alignment == alignment) continue;
						LowerMobs.hurt(this, ch, Math.round(damageRoll() * 1.1f) - ch.drRoll() / 2);
						if (ch.isAlive() && !Dungeon.level.water[ch.pos]) Buff.affect(ch, Burning.class).reignite(ch, 4f);
					}
					spend(TICK);
					return true;
				}
			}
			if (paralysed <= 0 && --linkTurns <= 0) relink();
			Symbol s = linkedSymbol();
			if (s == Symbol.DRAGON && HP < HT) HP = Math.min(HT, HP + Math.max(1, HT / 25));
			return super.act();
		}

		private void relink() {
			unlink();
			ArrayList<SymbolStatue> free = new ArrayList<>();
			for (Mob m : Dungeon.level.mobs) {
				if (m instanceof SymbolStatue && m.isAlive() && ((SymbolStatue) m).guardian == id() && !((SymbolStatue) m).sealed) free.add((SymbolStatue) m);
			}
			linkTurns = 5;
			if (free.isEmpty()) return;
			SymbolStatue st = Random.element(free);
			link = st.id();
			if (st.sprite != null) st.sprite.aura(st.symbol.color, 5);
			if (sprite != null) sprite.aura(st.symbol.color, 3);
			say(this, CharSprite.WARNING, "link_" + st.symbol.name().toLowerCase());
			Hero h = Dungeon.hero;
			boolean sees = h != null && h.isAlive() && fieldOfView != null && fieldOfView[h.pos];
			switch (st.symbol) {
				case DRAGON:
					if (sees) {
						Buff.affect(h, Poison.class).set(3 + level / 3f);
						GameScene.add(Blob.seed(h.pos, 60 + 4 * level, ToxicGas.class));
					}
					break;
				case TIGER:
					break; //damage and bleeding on hit while linked
				case BIRD:
					ArrayList<Integer> cells = new ArrayList<>();
					for (int c = 0; c < Dungeon.level.length(); c++) {
						int d = Dungeon.level.distance(pos, c);
						if (d >= 1 && d <= 2 && !Dungeon.level.solid[c]) cells.add(c);
					}
					pendingFire = new int[cells.size()];
					for (int i = 0; i < pendingFire.length; i++) { pendingFire[i] = cells.get(i); LowerMob.mark(pendingFire[i]); }
					break;
				case TORTOISE:
					Buff.affect(this, Barrier.class).setShield(HT / 7);
					if (sees) Buff.prolong(h, Slow.class, 3f);
					break;
			}
		}

		/** a linked statue was sealed: two turns of daze for the guardian, 20 qi for the hero */
		void onSealed(SymbolStatue st) {
			unlink();
			linkTurns = 3;
			Buff.prolong(this, Paralysis.class, 2f);
			Hero h = Dungeon.hero;
			if (h != null && Qi.get(h) != null) Qi.get(h).gain(20);
			GLog.p(Messages.get(this, "sealed", Messages.get(SymbolStatue.class, "s_" + st.symbol.name().toLowerCase())));
			say(this, CharSprite.NEUTRAL, "dazed");
		}

		@Override
		public int damageRoll() {
			int d = super.damageRoll();
			return linkedSymbol() == Symbol.TIGER ? Math.round(d * 1.5f) : d;
		}

		@Override
		public int attackProc(Char enemy, int damage) {
			damage = super.attackProc(enemy, damage);
			if (linkedSymbol() == Symbol.TIGER && damage > 0) Buff.affect(enemy, Bleeding.class).set(Math.max(2, damage / 3f));
			return damage;
		}

		@Override
		public void damage(int dmg, Object src) {
			super.damage(dmg, src);
			if (!engaged && isAlive()) engage();
		}

		@Override
		public void die(Object cause) {
			unlink();
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (m instanceof SymbolStatue && ((SymbolStatue) m).guardian == id()) m.die(null);
			}
			super.die(cause);
			GLog.p(Messages.get(this, "defeated"));
		}

		@Override
		public void rewards(int diff) {
			//4.3: higher formations and elemental gifts
			for (int i = 0; i < 2; i++) {
				Item disk = FormationDisk.randomDisk();
				for (int t = 0; t < 30 && disk instanceof FormationDisk && ((FormationDisk) disk).tier() < 1; t++) disk = FormationDisk.randomDisk();
				drop(disk, pos);
			}
			drop(new Elixir.RootPill(), pos);
			ArrayList<Gongfa> pool = new ArrayList<>();
			for (Gongfa g : Gongfa.values()) if (g.element != null && g.grade >= 1 && g.grade <= 2) pool.add(g);
			if (!pool.isEmpty()) drop(new MethodManual(Random.element(pool)), pos);
		}

		@Override public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("link", link); b.put("link_turns", linkTurns); b.put("engaged", engaged);
			if (pendingFire != null) b.put("fire", pendingFire);
		}
		@Override public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			link = b.getInt("link"); linkTurns = b.getInt("link_turns"); engaged = b.getBoolean("engaged");
			pendingFire = b.contains("fire") ? b.getIntArray("fire") : null;
			if (engaged) BossHealthBar.assignBoss(this);
		}
	}

	/** a symbol statue: can't be broken; sealed when linked and struck by the element it fears or by a talisman */
	public static class SymbolStatue extends Prop {
		{ spriteClass = NpcSprites.SymbolStatue.class; }
		public Symbol symbol = Symbol.DRAGON;
		public int guardian = -1;
		public boolean sealed = false;
		@Override public int tintColor() { return sealed ? 0x505050 : symbol.color; }
		@Override public float tintStrength() { return 0.6f; }
		@Override public float tintScale() { return 0.9f; }
		@Override public String name() { return Messages.get(SymbolStatue.class, "s_" + symbol.name().toLowerCase()); }
		@Override public String description() {
			return Messages.get(SymbolStatue.class, "desc", Messages.get(SymbolStatue.class, "e_" + symbol.name().toLowerCase()))
					+ (sealed ? "\n\n" + Messages.get(SymbolStatue.class, "is_sealed") : "");
		}

		@Override
		protected boolean act() {
			Actor g = Actor.findById(guardian);
			if (!(g instanceof Char) || !((Char) g).isAlive()) { die(null); return true; }
			spend(TICK);
			return true;
		}

		/** does this blow carry the element that overcomes the statue's? (talismans always seal) */
		boolean seals(Object src) {
			if (src instanceof Talisman) return true;
			if (src instanceof Spell) return ((Spell) src).element != null && ((Spell) src).element.base().overcomes() == symbol.element;
			Hero h = Dungeon.hero;
			if (src == h || src instanceof MissileWeapon) {
				for (SpiritRoot.Element e : SpiritRoot.Element.values()) {
					if (SpiritRoot.of(h, e) > 0 && e.base().overcomes() == symbol.element) return true;
				}
			}
			return false;
		}

		@Override
		public void damage(int dmg, Object src) {
			Actor g = Actor.findById(guardian);
			if (!sealed && g instanceof FourSymbolsGuardian && ((FourSymbolsGuardian) g).link == id() && seals(src)) {
				sealed = true;
				if (sprite != null) { sprite.clearAura(); sprite.resetColor(); }
				((FourSymbolsGuardian) g).onSealed(this);
				return;
			}
			if (sprite != null && sprite.visible) sprite.showStatus(CharSprite.NEUTRAL, Messages.get(this, sealed ? "inert" : "immune"));
		}

		@Override public boolean isInvulnerable(Class effect) { return true; }

		@Override public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("symbol", symbol.name()); b.put("guardian", guardian); b.put("sealed", sealed);
		}
		@Override public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			try { symbol = Symbol.valueOf(b.getString("symbol")); } catch (Exception e) { symbol = Symbol.DRAGON; }
			guardian = b.getInt("guardian"); sealed = b.getBoolean("sealed");
		}
	}

	// ===================== the heart demon's mirror (4.2) =====================

	static void placeMirror(int c, Hero h) {
		Level l = Dungeon.level;
		int w = l.width();
		MirrorDemon m = new MirrorDemon();
		m.copy(h);
		m.pos = c;
		GameScene.add(m);
		for (int cell : new int[]{c - 2 * w, c + 2 * w - 2, c + 2 * w + 2}) {
			Brazier b = new Brazier();
			b.owner = m.id();
			b.pos = cell;
			GameScene.add(b);
		}
		GLog.w(Messages.get(LowerEvents.class, "mirror_hint"));
	}

	/** the hero's reflection; can't be hurt until the three clear-mind braziers burn */
	public static class MirrorDemon extends LowerMob {
		{
			spriteClass = MirrorSprite.class;
			properties.add(Char.Property.MINIBOSS);
			properties.add(Char.Property.DEMONIC);
			state = PASSIVE;
			lootChance = 0;
		}
		int acc = 10, def = 5, dmin = 1, dmax = 4;
		public int cls = 6;
		private boolean woke = false;
		@Override public int tintColor() { return 0x301040; }
		@Override public float tintStrength() { return 0.55f; }

		void copy(Hero h) {
			cls = h.heroClass.ordinal();
			HT = HP = Math.max(20, Math.round(h.HT * 0.8f));
			acc = Math.round(h.attackSkill(this) * 0.9f);
			def = Math.round(h.defenseSkill(this) * 0.8f);
			int lo = Integer.MAX_VALUE, hi = 0;
			for (int i = 0; i < 20; i++) { int r = h.damageRoll(); lo = Math.min(lo, r); hi = Math.max(hi, r); }
			dmin = Math.max(1, Math.round(lo * 0.8f));
			dmax = Math.max(dmin + 1, Math.round(hi * 0.8f));
			defenseSkill = def;
			EXP = 5 + level;
		}

		@Override public int attackSkill(Char target) { return acc; }
		@Override public int damageRoll() { return Random.NormalIntRange(dmin, dmax); }
		@Override protected void applyStats(boolean setHP) { super.applyStats(setHP); defenseSkill = def; }

		public int lit() {
			int n = 0;
			for (Mob m : Dungeon.level.mobs) if (m instanceof Brazier && ((Brazier) m).owner == id() && ((Brazier) m).lit) n++;
			return n;
		}

		public boolean shielded() { return lit() < 3; }

		@Override
		protected boolean act() {
			Hero h = Dungeon.hero;
			if (!woke) {
				if (h != null && Dungeon.level.heroFOV[pos] && Dungeon.level.distance(pos, h.pos) <= 3) {
					woke = true;
					state = HUNTING;
					aggro(h);
					GLog.n(Messages.get(this, "notice"));
				} else { spend(TICK); return true; }
			}
			if (shielded() && HP < HT) HP = Math.min(HT, HP + Math.max(1, HT / 50));
			return super.act();
		}

		@Override
		public void damage(int dmg, Object src) {
			if (!woke) { woke = true; state = HUNTING; if (Dungeon.hero != null) aggro(Dungeon.hero); }
			if (shielded()) {
				if (sprite != null && sprite.visible) sprite.showStatus(CharSprite.NEUTRAL, Messages.get(this, "unbroken"));
				return;
			}
			super.damage(dmg, src);
		}

		@Override
		public void rewards(int diff) {
			//4.2: a high mind method, and the choice of what the victory leaves in the heart
			ArrayList<Gongfa> pool = new ArrayList<>();
			for (Gongfa g : Gongfa.values()) if (g.trait == Gongfa.Trait.MIND && g.grade <= 3) pool.add(g);
			if (!pool.isEmpty()) drop(new MethodManual(Random.element(pool)), pos);
			HeartVictory.offer();
		}

		@Override public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("acc", acc); b.put("def", def); b.put("dmin", dmin); b.put("dmax", dmax); b.put("cls", cls); b.put("woke", woke);
		}
		@Override public void restoreFromBundle(Bundle b) {
			acc = b.getInt("acc"); def = b.getInt("def"); dmin = b.getInt("dmin"); dmax = b.getInt("dmax"); cls = b.getInt("cls"); woke = b.getBoolean("woke");
			super.restoreFromBundle(b);
		}
	}

	/** the reflection drawn with the hero's own sheet */
	public static class MirrorSprite extends MobSprite {
		public MirrorSprite() {
			super();
			build(com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.ORTHODOX);
		}
		private void build(com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass c) {
			texture(c.spritesheet());
			TextureFilm film = HeroSprite.film(texture, 0);
			HeroSprite.applyArtScale(this, texture);
			idle = new Animation(1, true);
			idle.frames(film, 0, 0, 0, 1, 0, 0, 1, 1);
			run = new Animation(20, true);
			run.frames(film, 2, 3, 4, 5, 6, 7);
			die = new Animation(20, false);
			die.frames(film, 8, 9, 10, 11, 12, 11);
			attack = new Animation(15, false);
			attack.frames(film, 13, 14, 15, 0);
			zap = attack.clone();
			idle();
		}
		@Override public void link(Char ch) {
			super.link(ch);
			if (ch instanceof MirrorDemon) {
				com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass[] all = com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.values();
				int k = ((MirrorDemon) ch).cls;
				build(k >= 0 && k < all.length ? all[k] : com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass.ORTHODOX);
				UpperSprites.apply(this, ch, true);
				if (ch instanceof UpperSprites.Tinted) scale.set(scale.x * HeroSprite.drawScale(texture));  //the tint scale on top of the hi-res sheet's
			}
		}
		@Override public void resetColor() { super.resetColor(); if (ch != null) UpperSprites.apply(this, ch, false); }
	}

	/** 청명향 화로: lit by any blow of the hero's */
	public static class Brazier extends Prop {
		{ spriteClass = NpcSprites.Brazier.class; }
		public int owner = -1;
		public boolean lit = false;
		@Override public int tintColor() { return lit ? 0xFFB040 : 0x404048; }
		@Override public float tintScale() { return 0.6f; }

		@Override
		protected boolean act() {
			Actor o = Actor.findById(owner);
			if (!(o instanceof Char) || !((Char) o).isAlive()) { die(null); return true; }
			spend(TICK);
			return true;
		}

		@Override
		public void damage(int dmg, Object src) {
			if (!lit && com.shatteredpixel.shatteredpixeldungeon.xianxia.RealmSuppression.fromHero(src)) {
				lit = true;
				if (sprite != null) { sprite.resetColor(); sprite.aura(0xFFB040, 3); }
				Actor o = Actor.findById(owner);
				int n = o instanceof MirrorDemon ? ((MirrorDemon) o).lit() : 0;
				GLog.p(Messages.get(this, n >= 3 ? "all_lit" : "lit", n));
			}
		}
		@Override public boolean isInvulnerable(Class effect) { return true; }
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("owner", owner); b.put("lit", lit); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); owner = b.getInt("owner"); lit = b.getBoolean("lit"); }
	}

	/** the victory over the heart demon, kept for good: steadier qi or a heart that great blows can't shake */
	public static class HeartVictory extends Buff {
		{ revivePersists = true; type = buffType.POSITIVE; }
		public int kind = 0; //0 = qi returns faster, 1 = heavy blows (a fifth of max health or more) -25%

		public static void grant(int kind) {
			Hero h = Dungeon.hero;
			if (h == null) return;
			HeartVictory v = Buff.affect(h, HeartVictory.class);
			v.kind = kind;
			GLog.p(Messages.get(HeartVictory.class, "granted_" + kind));
		}

		static void offer() {
			if (!(ShatteredPixelDungeon.scene() instanceof GameScene)) { grant(0); return; }
			Game.runOnRenderThread(() -> GameScene.show(new WndOptions(
					Messages.get(HeartVictory.class, "choose_title"), Messages.get(HeartVictory.class, "choose"),
					Messages.get(HeartVictory.class, "opt_0"), Messages.get(HeartVictory.class, "opt_1")) {
				@Override protected void onSelect(int index) { grant(index); }
				@Override public void onBackPressed() { }
			}));
		}

		/** Qi.act: extra qi per turn */
		public static float qiBonus(Char ch) {
			HeartVictory v = ch.buff(HeartVictory.class);
			return v != null && v.kind == 0 ? 0.15f : 0f;
		}

		/** XianxiaHooks.heroDamageTaken */
		public static int taken(Hero h, int dmg) {
			HeartVictory v = h.buff(HeartVictory.class);
			return v != null && v.kind == 1 && dmg >= h.HT / 5 ? Math.round(dmg * 0.75f) : dmg;
		}

		@Override public int icon() { return BuffIndicator.MIND_VISION; }
		@Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(0xA0E0FF); }
		@Override public String name() { return Messages.get(this, "name"); }
		@Override public String desc() { return Messages.get(this, "desc_" + kind); }
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("kind", kind); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); kind = b.getInt("kind"); }
	}

	// ===================== the gu jar of ten thousand poisons (4.4) =====================

	/** 만독 고독의 항아리: breaks when the hero comes near and lets the gu out to devour each other */
	public static class GuJar extends Prop {
		{ spriteClass = NpcSprites.GuJar.class; }
		@Override public int tintColor() { return 0x5a7a30; }
		@Override public float tintScale() { return 0.7f; }

		@Override
		protected boolean act() {
			Hero h = Dungeon.hero;
			if (h != null && Dungeon.level.heroFOV[pos] && Dungeon.level.distance(pos, h.pos) <= 3) { open(); return true; }
			spend(TICK);
			return true;
		}

		@Override public void damage(int dmg, Object src) { open(); }

		void open() {
			if (!isAlive()) return;
			ArrayList<Integer> cells = new ArrayList<>();
			for (int c = 0; c < Dungeon.level.length(); c++) {
				int d = Dungeon.level.distance(pos, c);
				if (d >= 1 && d <= 2 && Dungeon.level.passable[c] && !Dungeon.level.solid[c] && Actor.findChar(c) == null) cells.add(c);
			}
			Random.shuffle(cells);
			int brood = id();
			int n = Math.min(6, cells.size());
			for (int i = 0; i < n; i++) {
				GuInsect g = new GuInsect();
				g.brood = brood;
				g.variant = i;
				g.pos = cells.get(i);
				g.state = g.HUNTING;
				GameScene.add(g, 1f);
			}
			GLog.w(Messages.get(this, "opened"));
			com.watabou.noosa.audio.Sample.INSTANCE.play(com.shatteredpixel.shatteredpixeldungeon.Assets.Sounds.SHATTER);
			die(null);
		}
	}

	/** a gu from the jar: hunts its own kind first; the last one standing after enough devouring becomes the gu king */
	public static class GuInsect extends LowerMob {
		{
			spriteClass = NpcSprites.GuInsect.class;
			flying = true;
			lootChance = 0;
		}
		public int brood = -1, variant = 0, eaten = 0;
		public boolean king = false;
		private static final int[] COLORS = {0x80C040, 0xC04080, 0x40A0C0, 0xC0A040, 0x8040C0, 0x40C090};
		@Override public int tintColor() { return king ? 0xFFD040 : COLORS[Math.abs(variant) % COLORS.length]; }
		@Override public float tintStrength() { return king ? 0.6f : 0.5f; }
		@Override public float tintScale() { return king ? 1.0f : 0.55f + 0.05f * Math.min(4, eaten); }
		@Override protected float hpFactor() { return 0.6f; }
		@Override protected float dmgFactor() { return 0.8f; }
		@Override public String name() { return king ? Messages.get(this, "king") : super.name(); }
		@Override public String description() { return king ? Messages.get(this, "king_desc") : super.description(); }

		int kin() {
			int n = 0;
			for (Mob m : Dungeon.level.mobs) if (m instanceof GuInsect && m != this && m.isAlive() && ((GuInsect) m).brood == brood) n++;
			return n;
		}

		@Override
		protected Char chooseEnemy() {
			if (!king) {
				Char best = null;
				int bd = Integer.MAX_VALUE;
				for (Mob m : Dungeon.level.mobs) {
					if (!(m instanceof GuInsect) || m == this || !m.isAlive() || ((GuInsect) m).brood != brood) continue;
					int d = Dungeon.level.distance(pos, m.pos);
					if (d < bd) { bd = d; best = m; }
				}
				if (best != null) return best;
			}
			return super.chooseEnemy();
		}

		@Override
		public int attackProc(Char enemy, int damage) {
			damage = super.attackProc(enemy, damage);
			if (damage > 0 && Random.Int(3) == 0) Buff.affect(enemy, Poison.class).set(2 + level / 4f);
			return damage;
		}

		void devour(GuInsect prey) {
			eaten += 1 + prey.eaten;
			int grow = Math.max(2, prey.HT / 3);
			HT += grow;
			HP = Math.min(HT, HP + grow + HT / 4);
			if (sprite instanceof NpcSprites.GuInsect) ((NpcSprites.GuInsect) sprite).refresh();
			say(this, CharSprite.NEGATIVE, "devour");
			if (!king && kin() == 0 && eaten >= 3) crown();
		}

		void crown() {
			king = true;
			HT = HT * 2;
			HP = HT;
			EXP = EXP * 4;
			properties.add(Char.Property.MINIBOSS);
			if (sprite instanceof NpcSprites.GuInsect) ((NpcSprites.GuInsect) sprite).refresh();
			GLog.n(Messages.get(this, "crowned"));
			if (Dungeon.hero != null) aggro(Dungeon.hero);
		}

		@Override public int damageRoll() { return Math.round(super.damageRoll() * (1f + 0.1f * eaten) * (king ? 1.4f : 1f)); }

		@Override
		public void die(Object cause) {
			boolean byKin = cause instanceof GuInsect && ((GuInsect) cause).brood == brood && cause != this;
			if (byKin) EXP = 0; //devoured: no experience for anyone
			super.die(cause);
			if (byKin && ((GuInsect) cause).isAlive()) ((GuInsect) cause).devour(this);
			else if (!king && kin() == 0 && cause != null && Dungeon.level != null) {
				//the brood broken up before a king rose: the plain reward
				drop(new Gold(40 + 12 * level), pos);
				drop(new Elixir.AntidotePill(), pos);
			}
		}

		@Override
		public void rewards(int diff) {
			if (king) {
				drop(new MonsterLoot.GuKingCore(), pos);
				drop(Treasure.random(Dungeon.depth, 1), pos);
			}
		}

		@Override public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("brood", brood); b.put("variant", variant); b.put("eaten", eaten); b.put("king", king);
		}
		@Override public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			brood = b.getInt("brood"); variant = b.getInt("variant"); eaten = b.getInt("eaten"); king = b.getBoolean("king");
			if (king) properties.add(Char.Property.MINIBOSS);
		}
	}
}
