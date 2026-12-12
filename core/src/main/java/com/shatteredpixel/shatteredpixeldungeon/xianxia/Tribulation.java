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
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.TargetedCell;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.util.ArrayList;

//Xianxia: the heavenly tribulation (천겁) of a breakthrough. Every turn a set of tiles around the hero is marked and
//struck by lightning on the next turn; the hero's own tile is always marked, so the hero has to keep moving.
//Surviving every wave = the next realm. A strike that would kill the hero ends it as a failure instead:
//Injury + half of the experience bar lost (owner, Dec 7 2026). The breakthrough out of soul formation is the
//ascension to the upper realm (상계 비승): more waves, stronger strikes.
//0.24.5 (owner: plain dodging felt flat): every wave has a shape (Pattern, named over the hero's head) chosen from the
//ones the realm has opened, the last wave of a long tribulation is the converging strike with only a few safe tiles,
//some waves mark a golden tempering tile (stand on it: a third of the damage and a permanent Tempered stack), and from
//nascent soul on some waves leave lingering lightning that strikes the same tiles again on the next wave.
//0.24.6 (owner): two more kinds of wave (Kind). The fire tribulation (화겁, from foundation) strikes for less but leaves
//burning ground (embers) on the struck tiles for EMBER_TURNS turns; the heart demon tribulation (심마겁, from golden
//core) calls phantoms of the hero that hunt it and are struck by the lightning too.
public class Tribulation extends Buff {

	public static final int RADIUS = 3;

	{
		type = buffType.NEUTRAL;
		announced = true;
	}

	public enum Pattern {
		SCATTER(0), CROSS(0), RING(0), SALTIRE(1), STRIPES(2), CONVERGE(0);
		final int realm;
		Pattern(int realm){ this.realm = realm; }
		public String title(){ return Messages.get(Tribulation.class, "p_" + name().toLowerCase()); }
	}

	public enum Kind { THUNDER, FIRE, HEART }

	private static final float FIRE_CHANCE = 0.3f;
	private static final int FIRE_REALM = 1;
	private static final float FIRE_DAMAGE = 0.7f;
	private static final float EMBER_DAMAGE = 0.2f;
	private static final int EMBER_TURNS = 3;
	private static final float HEART_CHANCE = 0.3f;
	private static final int HEART_REALM = 2;

	private static final float TEMPER_CHANCE = 0.4f;
	private static final float TEMPER_DAMAGE = 0.35f;
	private static final float LINGER_CHANCE = 0.35f;
	private static final int LINGER_REALM = 3;

	private int wave;
	private int waves;
	private int[] marked;
	private int markedDepth;
	private int realm;
	private boolean ascension;
	private Kind kind = Kind.THUNDER; //this wave's kind
	private int hearts;          //heart demon waves so far
	private java.util.HashMap<Integer, Integer> embers = new java.util.HashMap<>(); //cell -> turns left
	private int gold = -1;       //this wave's tempering tile
	private int[] lingering;     //tiles struck again on the next wave
	private int[] lingerNext;    //tiles of this wave that will linger

	//the ascension can only be attempted at the bottom of the lower realm
	public static boolean wrongPlace(Hero hero){
		return Realm.isAscension(hero.lvl)
				&& (com.shatteredpixel.shatteredpixeldungeon.Dungeon.depth != XianxiaHooks.ASCENSION_DEPTH
					|| com.shatteredpixel.shatteredpixeldungeon.Dungeon.branch != 0);
	}

	public static boolean canStart(Hero hero){
		return Realm.isPeak(hero.lvl)
				&& !wrongPlace(hero)
				&& hero.exp >= hero.maxExp()
				&& hero.buff(Injury.class) == null
				&& hero.buff(Tribulation.class) == null;
	}

	public static void start(Hero hero){
		if (!canStart(hero)) return;
		Tribulation t = Buff.affect(hero, Tribulation.class);
		t.realm = Realm.of(hero.lvl).ordinal();
		t.ascension = Realm.isAscension(hero.lvl);
		t.waves = t.ascension ? 10 : 3 + t.realm;
		t.wave = 0;
		t.marked = null;
		t.gold = -1;
		t.lingering = t.lingerNext = null;
		t.kind = Kind.THUNDER;
		t.hearts = 0;
		t.embers.clear();
		GLog.n(Messages.get(Tribulation.class, t.ascension ? "start_ascension" : "start", t.waves));
		Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
		PixelScene.shake(2, 0.5f);
	}

	private float strikePercent(){
		return ascension ? 0.25f : 0.15f + 0.02f*realm;
	}

	private int markCount(){
		return ascension ? 14 : 4 + 2*realm;
	}

	@Override
	public boolean act() {
		Hero hero = (Hero) target;

		if (!burnEmbers(hero)) return true; //failed and detached
		if (marked != null && markedDepth == Dungeon.depth){
			if (!strike(hero)) return true; //failed and detached
			wave++;
			if (wave >= waves){
				succeed(hero);
				return true;
			}
		}
		mark(hero);
		spend(TICK);
		return true;
	}

	private Pattern pick(){
		if (waves >= 3 && wave == waves - 1) return Pattern.CONVERGE;
		ArrayList<Pattern> ok = new ArrayList<>();
		for (Pattern p : Pattern.values()) if (p != Pattern.CONVERGE && (p.realm <= realm || ascension)) ok.add(p);
		return Random.element(ok);
	}

	private boolean open(int c){
		return c >= 0 && c < Dungeon.level.length() && Dungeon.level.insideMap(c) && !Dungeon.level.solid[c];
	}

	private Kind pickKind(Pattern p){
		if (p == Pattern.CONVERGE || wave == 0) return Kind.THUNDER;
		int maxHearts = ascension ? 2 : 1;
		if ((realm >= HEART_REALM || ascension) && hearts < maxHearts && wave < waves - 1 && Random.Float() < HEART_CHANCE) return Kind.HEART;
		if ((realm >= FIRE_REALM || ascension) && Random.Float() < FIRE_CHANCE) return Kind.FIRE;
		return Kind.THUNDER;
	}

	private int strikeDamage(Hero hero){
		return Math.max(1, Math.round(hero.HT * strikePercent() * Rebirth.tribulationMult()
				* Origin.tribulationMult(hero) * Destiny.tribulationMult(hero) * XianxiaChallenges.tribulationMult()
				* com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.BreakAid.factor(hero)));
	}

	//false when the tribulation failed
	private boolean burnEmbers(Hero hero){
		if (embers.isEmpty()) return true;
		int dmg = Math.max(1, Math.round(strikeDamage(hero) * EMBER_DAMAGE));
		java.util.Iterator<java.util.Map.Entry<Integer, Integer>> it = embers.entrySet().iterator();
		while (it.hasNext()){
			java.util.Map.Entry<Integer, Integer> e = it.next();
			int c = e.getKey();
			Char ch = Actor.findChar(c);
			if (ch == hero){
				if (dmg >= hero.HP + hero.shielding()){
					fail(hero);
					return false;
				}
				hero.damage(dmg, this);
			} else if (ch != null && ch.isAlive()){
				ch.damage(dmg, this);
			}
			if (e.getValue() <= 1) it.remove();
			else {
				e.setValue(e.getValue() - 1);
				if (Dungeon.level.heroFOV[c] && hero.sprite != null && hero.sprite.parent != null){
					com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter.get(c).burst(
							com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle.FACTORY, 3);
				}
			}
		}
		return true;
	}

	private void callPhantoms(Hero hero){
		int n = 1 + (realm >= 4 ? 1 : 0) + (ascension ? 1 : 0);
		ArrayList<Integer> spots = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++){
			int d = Dungeon.level.distance(c, hero.pos);
			if (d >= 2 && d <= 3 && open(c) && Dungeon.level.passable[c] && Actor.findChar(c) == null) spots.add(c);
		}
		Random.shuffle(spots);
		for (int i = 0; i < n && i < spots.size(); i++){
			com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.TribulationPhantom ph =
					com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.TribulationPhantom.make(hero, realm);
			ph.pos = spots.get(i);
			if (ShatteredPixelDungeonScene()) GameScene.add(ph);
			else { Dungeon.level.mobs.add(ph); Actor.add(ph); }
			ph.aggro(hero);
			if (ShatteredPixelDungeonScene()) com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter.get(ph.pos).burst(
					com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle.UP, 8);
		}
		GLog.n(Messages.get(Tribulation.class, "heart"));
	}

	private static boolean ShatteredPixelDungeonScene(){
		return com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon.scene() instanceof GameScene;
	}

	/** XianxiaHooks.heroDamageTaken: a phantom's killing blow fails the tribulation instead */
	public static int guard(Hero h, int dmg, Object src){
		Tribulation t = h.buff(Tribulation.class);
		if (t == null || !(src instanceof com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.TribulationPhantom)) return dmg;
		if (dmg >= h.HP + h.shielding()){
			t.fail(h);
			return 0;
		}
		return dmg;
	}

	private void mark(Hero hero){
		Pattern p = pick();
		kind = pickKind(p);
		int w = Dungeon.level.width();
		int hx = hero.pos % w, hy = hero.pos / w;
		java.util.LinkedHashSet<Integer> set = new java.util.LinkedHashSet<>();
		set.add(hero.pos);
		ArrayList<Integer> near = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++){
			if (c != hero.pos && open(c) && Dungeon.level.distance(c, hero.pos) <= RADIUS) near.add(c);
		}
		Random.shuffle(near);
		switch (p){
			default: case SCATTER: {
				int n = Math.min(markCount(), Math.round(near.size() * 0.45f));
				for (int i = 0; i < n; i++) set.add(near.get(i));
				break;
			}
			case CROSS: //a straight step is struck, a diagonal one is safe
				for (int c : near) if (c % w == hx || c / w == hy) set.add(c);
				break;
			case SALTIRE: //the other way round
				for (int c : near) if (Math.abs(c % w - hx) == Math.abs(c / w - hy)) set.add(c);
				break;
			case RING: //the ring two tiles out and the centre: the tiles right next to the hero are safe
				for (int c : near) if (Dungeon.level.distance(c, hero.pos) == 2) set.add(c);
				break;
			case STRIPES: { //every other row (or column) through the hero
				boolean rows = Random.Int(2) == 0;
				for (int c : near) if (((rows ? c / w - hy : c % w - hx) & 1) == 0) set.add(c);
				break;
			}
			case CONVERGE: { //everything around the hero but a few safe tiles
				int safe = Math.max(2, 4 - realm / 2);
				int kept = 0;
				for (int c : near) {
					if (kept < safe && Dungeon.level.passable[c] && Actor.findChar(c) == null && !embers.containsKey(c)) { kept++; continue; }
					set.add(c);
				}
				break;
			}
		}
		if (lingering != null) for (int c : lingering) if (open(c)) set.add(c);
		lingering = null;
		ensureEscape(hero, set);

		//a golden tempering tile: being struck there hardens the body (half as often before the golden core)
		gold = -1;
		if (kind != Kind.FIRE && Random.Float() < (realm >= 2 || ascension ? TEMPER_CHANCE : TEMPER_CHANCE / 2)){
			ArrayList<Integer> cand = new ArrayList<>();
			for (int c : set) {
				if (c != hero.pos && Dungeon.level.passable[c] && Actor.findChar(c) == null
						&& Dungeon.level.distance(c, hero.pos) <= 2) cand.add(c);
			}
			if (!cand.isEmpty()) gold = Random.element(cand);
		}

		//lingering lightning: some of these tiles are struck again on the next wave
		lingerNext = null;
		if ((realm >= LINGER_REALM || ascension) && p != Pattern.CONVERGE && wave < waves - 2 && Random.Float() < LINGER_CHANCE){
			ArrayList<Integer> l = new ArrayList<>();
			for (int c : set) if (c != hero.pos && c != gold && Random.Int(2) == 0) l.add(c);
			lingerNext = new int[l.size()];
			for (int i = 0; i < l.size(); i++) lingerNext[i] = l.get(i);
		}

		marked = new int[set.size()];
		int i = 0;
		for (int c : set) marked[i++] = c;
		markedDepth = Dungeon.depth;
		showMarks();
		if (kind == Kind.HEART){
			hearts++;
			callPhantoms(hero);
		}
		String title = kind == Kind.THUNDER ? p.title() : Messages.get(Tribulation.class, "k_" + kind.name().toLowerCase(), p.title());
		if (hero.sprite != null) hero.sprite.showStatus(kind == Kind.HEART ? CharSprite.NEGATIVE : CharSprite.WARNING, title);
		if (kind == Kind.FIRE && !told(TOLD_FIRE)) GLog.w(Messages.get(Tribulation.class, "fire_hint"));
		if (p == Pattern.CONVERGE) GLog.w(Messages.get(Tribulation.class, "converge"));
		if (gold >= 0 && !told(TOLD_GOLD)) GLog.p(Messages.get(Tribulation.class, "gold_hint"));
		if (lingerNext != null && !told(TOLD_LINGER)) GLog.w(Messages.get(Tribulation.class, "linger_hint"));
	}

	//the hero always keeps an unmarked tile to step on
	private void ensureEscape(Hero hero, java.util.Set<Integer> set){
		ArrayList<Integer> free = new ArrayList<>();
		for (int o : com.watabou.utils.PathFinder.NEIGHBOURS8){
			int c = hero.pos + o;
			if (!open(c) || !Dungeon.level.passable[c] || Actor.findChar(c) != null) continue;
			if (!set.contains(c) && !embers.containsKey(c)) return;
			free.add(c);
		}
		if (!free.isEmpty()) set.remove(Random.element(free));
	}

	private int told;
	private static final int TOLD_GOLD = 1, TOLD_LINGER = 2, TOLD_FIRE = 4;
	private boolean told(int bit){
		boolean was = (told & bit) != 0;
		told |= bit;
		return was;
	}

	private void showMarks(){
		if (marked == null) return;
		for (int c : marked){
			TargetedCell tc = GameScene.targetedCell(c, 1);
			if (tc == null) continue;
			if (c == gold) tc.hardlight(1f, 0.55f, 0f);
			else if (kind == Kind.FIRE) tc.hardlight(1f, 0.2f, 0.1f);
			else if (lingers(c)) tc.hardlight(0.75f, 0.4f, 1f);
			else tc.hardlight(1f, 1f, 0.3f);
		}
	}

	private boolean lingers(int c){
		if (lingerNext == null) return false;
		for (int l : lingerNext) if (l == c) return true;
		return false;
	}

	//false when the tribulation failed
	private boolean strike(Hero hero){
		int dmg = strikeDamage(hero);
		if (kind == Kind.FIRE) dmg = Math.max(1, Math.round(dmg * FIRE_DAMAGE));
		if (hero.sprite != null && hero.sprite.parent != null){
			ArrayList<Lightning.Arc> arcs = new ArrayList<>();
			for (int c : marked){
				PointF to = DungeonTilemap.tileCenterToWorld(c);
				arcs.add(new Lightning.Arc(new PointF(to.x + Random.Float(-6, 6), to.y - 80), to));
			}
			hero.sprite.parent.addToFront(new Lightning(arcs, null));
			PixelScene.shake(1, 0.2f);
		}
		Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);

		boolean dodged = true;
		for (int c : marked){
			Char ch = Actor.findChar(c);
			if (ch == null) continue;
			if (ch == hero){
				dodged = false;
				if (com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.TribulationWard.absorb(hero)) continue;
				int hit = c == gold ? Math.max(1, Math.round(dmg * TEMPER_DAMAGE)) : dmg;
				if (hit >= hero.HP + hero.shielding()){
					fail(hero);
					return false;
				}
				hero.damage(hit, this);
				if (c == gold && hero.isAlive()) Tempered.temper(hero);
			} else if (ch.isAlive()){
				ch.damage(dmg, this);
			}
		}
		if (kind == Kind.FIRE){
			for (int c : marked) if (open(c)) embers.put(c, EMBER_TURNS);
			for (int c : marked) if (Dungeon.level.heroFOV[c] && hero.sprite != null && hero.sprite.parent != null){
				com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter.get(c).burst(
						com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle.FACTORY, 6);
			}
		}
		marked = null;
		gold = -1;
		lingering = lingerNext;
		lingerNext = null;
		//0.14 (owner's book 4.1): a dodged strike leaves tribulation qi to take in
		if (dodged && hero.isAlive() && Qi.get(hero) != null){
			int gain = 2 + realm;
			Qi.get(hero).gain(gain);
			if (hero.sprite != null) hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(Tribulation.class, "dodged", gain));
			com.shatteredpixel.shatteredpixeldungeon.xianxia.items.BossLoot.onTribulationDodge(hero); //0.18: the calamity wheel
		}
		return true;
	}

	private void succeed(Hero hero){
		detach();
		embers.clear();
		com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.TribulationPhantom.vanishAll();
		com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.BreakAid.spent(hero);
		Realm from = Realm.of(hero.lvl);
		XianxiaHooks.breakthrough(hero);
		Realm to = Realm.of(hero.lvl);
		if (to != from){
			GLog.p(Messages.get(Tribulation.class, ascension ? "ascended" : "success", to.title()));
			if (hero.sprite != null){
				hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(Tribulation.class, "breakthrough"));
			}
			Qi.get(hero).refill();
			//0.14 (owner's book 4.1): the body renewed and the spirit root awakened a little
			hero.HP = hero.HT;
			SpiritRoot root = SpiritRoot.get(hero);
			if (root != null) {
				root.refine(0.05f);
				GLog.p(Messages.get(Tribulation.class, "root_awakened"));
			}
		}
		if (ascension) XianxiaHooks.ascend(hero);
	}

	private void fail(Hero hero){
		detach();
		embers.clear();
		com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.TribulationPhantom.vanishAll();
		com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.BreakAid.spent(hero);
		marked = null;
		if (com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.MeridianAnchor.absorbs(hero)){
			GLog.w(Messages.get(Tribulation.class, "fail_anchored"));
		} else {
			hero.exp = hero.maxExp() / 2;
			Lifespan.burn(hero, Lifespan.share(hero, 0.05f, 5f)); //0.24: a failed tribulation costs years
			Buff.affect(hero, Injury.class, Injury.DURATION);
			GLog.n(Messages.get(Tribulation.class, "fail"));
		}
		if (hero.sprite != null){
			hero.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(Tribulation.class, "failed"));
		}
	}

	@Override
	public int icon() {
		return BuffIndicator.LIGHT;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(1f, 1f, 0.3f);
	}

	@Override
	public String iconTextDisplay() {
		return Integer.toString(waves - wave);
	}

	@Override
	public String name() {
		return Messages.get(this, ascension ? "name_ascension" : "name");
	}

	@Override
	public String desc() {
		return Messages.get(this, "desc", waves - wave, Math.round(strikePercent()*100));
	}

	/** 0.24.5: struck on a golden tempering tile during a tribulation: +2% max HP per stack for good, MAX stacks */
	public static class Tempered extends Buff {
		{ revivePersists = true; }
		public static final int MAX = 15;
		public int stacks;

		public static void temper(Hero h){
			Tempered t = Buff.affect(h, Tempered.class);
			if (t.stacks < MAX) t.stacks++;
			h.updateHT(false);
			if (h.sprite != null) h.sprite.showStatus(CharSprite.POSITIVE, Messages.get(Tribulation.class, "tempered", t.stacks * 2));
			GLog.p(Messages.get(Tribulation.class, "tempered_log", t.stacks * 2));
		}

		public static float hpMult(Hero h){
			Tempered t = h.buff(Tempered.class);
			return t == null ? 1f : 1f + 0.02f * t.stacks;
		}

		@Override public boolean act() { spend(TICK * 1000); return true; }

		@Override public void storeInBundle(Bundle b){ super.storeInBundle(b); b.put("stacks", stacks); }
		@Override public void restoreFromBundle(Bundle b){ super.restoreFromBundle(b); stacks = b.getInt("stacks"); }
	}

	private static final String WAVE = "wave";
	private static final String WAVES = "waves";
	private static final String MARKED = "marked";
	private static final String MARKED_DEPTH = "marked_depth";
	private static final String REALM = "realm";
	private static final String ASCENSION = "ascension";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(WAVE, wave);
		bundle.put(WAVES, waves);
		if (marked != null) bundle.put(MARKED, marked);
		bundle.put(MARKED_DEPTH, markedDepth);
		bundle.put(REALM, realm);
		bundle.put(ASCENSION, ascension);
		bundle.put("gold", gold);
		if (lingering != null) bundle.put("lingering", lingering);
		if (lingerNext != null) bundle.put("linger_next", lingerNext);
		bundle.put("told", told);
		bundle.put("kind", kind.name());
		bundle.put("hearts", hearts);
		int[] ec = new int[embers.size()], et = new int[embers.size()];
		int i = 0;
		for (java.util.Map.Entry<Integer, Integer> e : embers.entrySet()){ ec[i] = e.getKey(); et[i++] = e.getValue(); }
		bundle.put("ember_cells", ec);
		bundle.put("ember_turns", et);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		wave = bundle.getInt(WAVE);
		waves = bundle.getInt(WAVES);
		marked = bundle.contains(MARKED) ? bundle.getIntArray(MARKED) : null;
		markedDepth = bundle.getInt(MARKED_DEPTH);
		realm = bundle.getInt(REALM);
		ascension = bundle.getBoolean(ASCENSION);
		gold = bundle.contains("gold") ? bundle.getInt("gold") : -1;
		lingering = bundle.contains("lingering") ? bundle.getIntArray("lingering") : null;
		lingerNext = bundle.contains("linger_next") ? bundle.getIntArray("linger_next") : null;
		told = bundle.getInt("told");
		kind = bundle.contains("kind") ? Kind.valueOf(bundle.getString("kind")) : Kind.THUNDER;
		hearts = bundle.getInt("hearts");
		embers.clear();
		if (bundle.contains("ember_cells")){
			int[] ec = bundle.getIntArray("ember_cells"), et = bundle.getIntArray("ember_turns");
			for (int i = 0; i < ec.length; i++) embers.put(ec[i], et[i]);
		}
	}
}
