/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfForce;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.AssassinsBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dirk;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Gauntlet;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Gloves;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Greatsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Katana;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Longsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Rapier;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.RunicBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sai;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Scimitar;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Shortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Sword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.WornShortsword;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.CultivationManual;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.SpiritPill;
import com.watabou.noosa.Game;

//Xianxia: static pass-throughs called from vanilla code (search for "Xianxia:").
public class XianxiaHooks {

	private static Hero hero(){
		return Dungeon.hero;
	}

	private static ArtsBook book(Hero h){
		return h == null ? null : ArtsBook.get(h);
	}

	public static void train(Art a, float mult){
		Hero h = hero();
		if (h != null && h.isAlive()) book(h).train(a, mult * Rebirth.artsMult() * Origin.artsMult(h) * Destiny.artsMult(h, a));
	}

	public static void train(Art a){
		train(a, 1f);
	}

	private static float power(Hero h, Art a){
		return book(h).power(a);
	}

	//========== the upper realm ==========

	//floors of the upper realm (상계), reached by the ascension on floor 26
	public static final int UPPER_FIRST = 27;
	public static final int UPPER_LAST = 46;
	public static final int ASCENSION_DEPTH = 26;

	public static boolean isUpper(int depth){
		return depth >= UPPER_FIRST && depth <= UPPER_LAST;
	}

	//Dec 2026, owner: regular floors are larger by area, x2 below (1..25) and x3 in the upper realm; branches and boss
	//floors keep their size. Far-away enemies that aren't hunting stay frozen (see dormant).
	//0.24.5 (owner: the early floors felt slow): the enlargement halved, x1.5 below and x2 in the upper realm.
	public static float areaMult(){
		if (Dungeon.branch != 0 || Dungeon.bossLevel()) return 1;
		int d = Dungeon.depth;
		if (isUpper(d)) return 2f;
		if (d >= 1 && d <= 25) return 1.5f;
		return 1;
	}

	/** areaMult rounded for counts (mob limits, extra special rooms) */
	public static int scaleCount(int n){
		return Math.round(n * areaMult());
	}

	//standard rooms needed for that area: corridors and the builder's packing don't grow with the room count, so twice
	//the rooms gave only ~1.6x the walkable area; these factors were measured by generating floors headless
	//(0.24.5: 2.3 rooms = 1.51x the walkable area on 1..24, 2.8 = 1.96x on 27..46)
	public static float roomMult(){
		float a = areaMult();
		if (a >= 2f) return 2.8f;
		if (a > 1f) return 2.3f;
		return 1f;
	}

	//loose items scale by half the extra area (x1.25 below, x1.5 upper), so the economy doesn't grow as fast
	public static int scaleItems(int n){
		return Math.round(n * (1 + (areaMult() - 1) / 2f));
	}

	public static final int DORMANT_RANGE = 24;

	//Mob.act: on enlarged floors an enemy far from the hero that isn't hunting does nothing this turn
	public static boolean dormant(com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob m){
		Hero h = Dungeon.hero;
		if (h == null || Dungeon.level == null || m.alignment != Char.Alignment.ENEMY) return false;
		if (m.state == m.HUNTING || m.properties().contains(Char.Property.BOSS)
				|| m.properties().contains(Char.Property.MINIBOSS)) return false;
		if (areaMult() <= 1 || !(Dungeon.level instanceof com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel)) return false;
		return Dungeon.level.distance(m.pos, h.pos) > DORMANT_RANGE;
	}

	//0.16: shops in the upper realm, at the start of each five-floor band
	public static boolean upperShop(int depth){
		return isUpper(depth) && (depth - UPPER_FIRST) % 5 == 0 && depth < UPPER_LAST;
	}

	//ShopRoom.generateItems' stock table: the upper realm's shops stock like the imp's
	public static int shopDepth(int depth){
		return isUpper(depth) ? 20 : depth;
	}

	public static void addShopStock(java.util.ArrayList<com.shatteredpixel.shatteredpixeldungeon.items.Item> stock){
		com.shatteredpixel.shatteredpixeldungeon.items.Item p = com.shatteredpixel.shatteredpixeldungeon.xianxia.items.StoragePouch.forShop();
		if (p != null) stock.add(p);
		if (isUpper(Dungeon.depth)){
			stock.add(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.randomPill());
			stock.add(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.randomPill());
			stock.add(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Talisman.randomTalisman());
			stock.add(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.FormationDisk.randomDisk());
			stock.add(new com.shatteredpixel.shatteredpixeldungeon.xianxia.items.SpiritPill());
		}
	}

	//the depth that level generation tables (indexed by depth, 0..26) read: the upper realm uses the halls' rows
	public static int genDepth(int depth){
		if (depth <= 26) return depth;
		return 21 + (depth - UPPER_FIRST) % 4;
	}

	//Hero.handle: vanilla allows only entrances past floor 25; the upper realm has exits again, and there is no
	//way back down from its first floor (floor 26 has no exit to arrive at)
	public static boolean transitionAllowed(Hero h, int cell){
		LevelTransition t = Dungeon.level.getTransition(cell);
		if (t == null) return false;
		//0.19: the inner world's stairs give the art trial up
		if (Dungeon.branch == InnerWorld.BRANCH && h.buff(InnerWorld.Trial.class) != null){
			if (cell == h.pos) InnerWorld.askForfeit();
			return false;
		}
		if (Dungeon.depth == UPPER_FIRST && t.type == LevelTransition.Type.REGULAR_ENTRANCE){
			if (cell == h.pos) GLog.w(Messages.get(XianxiaHooks.class, "no_way_down"));
			return false;
		}
		//the upper realm's last floor: past the final boss lies only rebirth (환생)
		if (Dungeon.depth == UPPER_LAST && t.type == LevelTransition.Type.REGULAR_EXIT
				&& !com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.UpperMobs.bossAlive(Dungeon.level)){
			if (cell == h.pos) Rebirth.offer();
			else GLog.i(Messages.get(XianxiaHooks.class, "rebirth_hint"));
			return false;
		}
		//an upper realm boss, or (0.18) a lower boss in its arena, seals the way up while it lives
		if ((isUpper(Dungeon.depth) || BossArenaLevel.active()) && t.type == LevelTransition.Type.REGULAR_EXIT
				&& com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.UpperMobs.bossAlive(Dungeon.level)){
			if (cell == h.pos) GLog.w(Messages.get(XianxiaHooks.class, "boss_seal"));
			return false;
		}
		if (Dungeon.depth < 26 || isUpper(Dungeon.depth)) return true;
		return t.type == LevelTransition.Type.REGULAR_ENTRANCE;
	}

	//the ascension succeeded: the heavens take the hero to the upper realm
	public static void ascend(Hero h){
		if (Dungeon.depth != ASCENSION_DEPTH || Dungeon.branch != 0) return;
		Level.beforeTransition();
		InterlevelScene.curTransition = new LevelTransition(Dungeon.level, h.pos,
				LevelTransition.Type.REGULAR_EXIT, UPPER_FIRST, 0, LevelTransition.Type.REGULAR_ENTRANCE);
		InterlevelScene.mode = InterlevelScene.Mode.DESCEND;
		Game.switchScene(InterlevelScene.class);
	}

	//SkeletonKey's per-floor key counts, indexed by depth (vanilla: 26)
	public static final int KEY_FLOORS = 64;

	public static int[] padKeys(int[] arr){
		if (arr != null && arr.length >= KEY_FLOORS) return arr;
		int[] out = new int[KEY_FLOORS];
		java.util.Arrays.fill(out, -1);
		if (arr != null) System.arraycopy(arr, 0, out, 0, arr.length);
		return out;
	}

	//Dungeon.newLevel
	public static Level newLevel(int depth){
		return isUpper(depth) ? new UpperRealmLevel() : null;
	}

	//========== cultivation: meditation, kills, medicine ==========

	//owner: levels should come mostly from cultivation and medicine, less from killing
	public static final float KILL_EXP = 0.4f;

	//Mob.destroy: the experience of a kill
	public static int killExp(int baseExp, int maxLvl, int vanillaExp){
		Hero h = hero();
		if (h == null || !h.heroClass.isXianxia()) return vanillaExp;
		if (baseExp <= 0) return 0;
		float e = baseExp * KILL_EXP;
		//0.22 (owner): far weaker foes still give something: full up to 2x maxLvl, then 2maxLvl/lvl, at least 20%
		if (h.lvl > maxLvl * 2) e *= Math.max(0.2f, maxLvl * 2f / h.lvl);
		if (h.heroClass == HeroClass.DEMONIC) e *= 2f; //the demonic path cultivates through slaughter
		e *= Origin.killExpMult(h) * Destiny.killExpMult(h);
		return Math.max(1, Math.round(e));
	}

	//meditation: turns of rest it takes to gain one level (before class factors)
	public static float meditationTurns(Hero h){
		return 2f * (120f + 20f * Realm.of(h.lvl).ordinal()); //0.22 (owner): meditation gives half as much
	}

	public static float meditationFactor(Hero h){
		float f;
		switch (h.heroClass){
			case ORTHODOX: f = 1.25f; break;
			case DEMONIC:  f = 0.6f; break;
			default:       f = 1f; break;
		}
		return f * Rebirth.meditationMult() * SpiritRoot.cultivationMult(h) * Origin.meditationMult(h) * Destiny.meditationMult(h)
				* XianxiaChallenges.meditationMult() * DaoBook.meditationMult(h) * Formation.Gathering.meditationMult(h)
				* com.shatteredpixel.shatteredpixeldungeon.xianxia.items.SpiritPill.Gathered.mult(h)
				* com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Treasure.meditationMult(h);
	}

	//max HP: the rebirth perk
	public static int heroHT(Hero h, int ht){
		return Math.round(ht * Rebirth.hpMult() * SpiritRoot.hpMult(h) * Origin.hpMult(h) * Destiny.hpMult(h) * Lifespan.hpMult(h) * DaoBook.hpMult(h) * com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.LowerMobs.VoidSickness.mult(h) * Tribulation.Tempered.hpMult(h))
				+ com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.Marrow.bonus(h);
	}

	public static boolean canMeditate(Hero h){
		return h.heroClass.isXianxia()
				&& h.visibleEnemies() == 0
				&& !h.isStarving()
				&& !(Realm.isPeak(h.lvl) && h.exp >= h.maxExp())
				&& h.lvl < Hero.MAX_LEVEL;
	}

	//Hero.rest and every turn of a full rest
	public static void onRest(Hero h){
		if (!h.heroClass.isXianxia()) return;
		Qi qi = Qi.get(h);
		qi.onRest();
		if (h.visibleEnemies() == 0) DaoBook.get(h).onMeditate(); //the main method grows even at a bottleneck
		if (!canMeditate(h)) return;
		qi.cultivation += h.maxExp() * meditationFactor(h) / meditationTurns(h);
		qi.meditated++;
		if (qi.cultivation >= 1){
			int gain = (int) qi.cultivation;
			qi.cultivation -= gain;
			h.earnExp(gain, Qi.class);
		}
		if (qi.meditated % 20 == 0 && h.sprite != null){
			h.sprite.showStatus(CharSprite.NEUTRAL, Messages.get(XianxiaHooks.class, "meditating"));
		}
	}

	//Regeneration: a full rest goes on at full health while the hero can still cultivate
	public static boolean keepsResting(Hero h){
		return canMeditate(h);
	}

	//Mob.destroy, enemies only: resource and medicine drops
	/** a drop on the floor (no sprite when there is no scene: headless tests) */
	public static void dropAt(com.shatteredpixel.shatteredpixeldungeon.items.Item it, int cell){
		com.shatteredpixel.shatteredpixeldungeon.items.Heap heap = Dungeon.level.drop(it, cell);
		if (heap.sprite != null) heap.sprite.drop();
	}

	public static void onEnemyDeath(Mob mob){
		Hero h = hero();
		if (h == null || !h.heroClass.isXianxia()) return;
		FactionShops.onEnemyDeath(mob); //0.21: errands and pursuers
		Qi.get(h).onKill();
		int rd = RealmSuppression.diff(h, mob);
		if (rd > 0) Qi.get(h).gain((RealmSuppression.qiMult(rd) - 1f) * (2 + RealmSuppression.mobRealm(mob))); //realm suppression: more qi taken in
		com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.LowerMobs.onDeath(mob, h);
		DaoBook.onKill(h);
		ArtPerks.onKill(h, mob); //0.19
		com.shatteredpixel.shatteredpixeldungeon.xianxia.items.BossLoot.onKill(h, mob);
		float pill = isUpper(Dungeon.depth) ? 0.04f : 0.02f;
		if (XianxiaChallenges.pillsAllowed() && Random.Float() < pill && Dungeon.level != null && !Dungeon.level.solid[mob.pos]){
			dropAt(new SpiritPill(), mob.pos);
		}
		if (Dungeon.level == null || Dungeon.level.solid[mob.pos] || mob.EXP <= 0) return;
		boolean upper = isUpper(Dungeon.depth);
		//vanilla bosses (the upper realm's drop their own in UpperBoss.die): a precious pill and a better manual
		if (mob.properties().contains(Char.Property.BOSS) && !(mob instanceof com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.UpperBoss)){
			if (XianxiaChallenges.pillsAllowed()) dropAt(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.precious(), mob.pos);
			dropAt(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.DaoLoot.random(Dungeon.depth, 1), mob.pos);
			dropAt(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Treasure.random(Dungeon.depth, 1), mob.pos);
			return;
		}
		if (XianxiaChallenges.pillsAllowed() && Random.Float() < (upper ? 0.04f : 0.025f)){
			dropAt(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.randomPill(), mob.pos);
		}
		if (XianxiaChallenges.pillsAllowed() && Random.Float() < (upper ? 0.02f : 0.01f)){
			dropAt(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.SpiritHerb.randomHerb(), mob.pos);
		}
		if (Random.Float() < (upper ? 0.02f : 0.012f)){
			dropAt(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Talisman.randomTalisman(), mob.pos);
		}
		if (Random.Float() < 0.005f){
			dropAt(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Treasure.random(Dungeon.depth, 0), mob.pos);
		}
		if (Random.Float() < 0.008f){
			dropAt(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.FormationDisk.randomDisk(), mob.pos);
		}
		if (Random.Float() < (upper ? 0.02f : 0.012f)){
			dropAt(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.DaoLoot.random(Dungeon.depth, 0), mob.pos);
		}
	}

	//Food.execute
	public static void onFoodEaten(Hero h){
		if (h.heroClass.isXianxia()) Qi.get(h).onFood();
	}

	//RegularLevel.createItems: one pill on every regular floor, two in the upper realm
	public static void onCreateItems(RegularLevel level){
		if (hero() == null || !hero().heroClass.isXianxia()) return;
		com.shatteredpixel.shatteredpixeldungeon.xianxia.items.RecipeGuide.onCreateItems(level); //0.20: the recipe books
		//0.7: a manual or slip on half the floors (every upper floor)
		if (isUpper(Dungeon.depth) || Random.Int(2) == 0) level.addItemToSpawn(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.DaoLoot.random(Dungeon.depth, 0));
		//0.9: a formation disk on a quarter of the floors (every third upper floor)
		if (Random.Int(isUpper(Dungeon.depth) ? 3 : 4) == 0) level.addItemToSpawn(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.FormationDisk.randomDisk());
		//0.11: a talisman on half the floors (every upper floor)
		if (isUpper(Dungeon.depth) || Random.Int(2) == 0) level.addItemToSpawn(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Talisman.randomTalisman());
		//0.13: a treasure on 30% of the floors (40% upper)
		if (Random.Float() < (isUpper(Dungeon.depth) ? 0.4f : 0.3f)) level.addItemToSpawn(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Treasure.random(Dungeon.depth, 0));
		if (!XianxiaChallenges.pillsAllowed()) return;
		//spirit herbs (영약): half the floors, every upper floor
		if (isUpper(Dungeon.depth) || Random.Int(2) == 0) level.addItemToSpawn(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.SpiritHerb.randomHerb());
		level.addItemToSpawn(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.randomPill());
		level.addItemToSpawn(new SpiritPill());
		if (isUpper(Dungeon.depth)) level.addItemToSpawn(new SpiritPill());
	}

	//HeroClass.initHero
	public static void initHero(Hero h){
		ArtsBook.get(h);
		Qi.get(h).refill();
		CultivationManual manual = new CultivationManual();
		manual.collect();
		com.shatteredpixel.shatteredpixeldungeon.Dungeon.quickslot.setSlot(1, manual);
		Rebirth.onInitHero(h);
		Origin.onInitHero(h);
		Destiny.onInitHero(h); //0.23 (owner): innate fates, picked on the first turn
		Lifespan.ensure(h); //0.24 (owner): lifespan
		DaoBook.onInitHero(h);
		com.shatteredpixel.shatteredpixeldungeon.xianxia.items.SpiritSatchel.grant(h); //0.22 (owner): the start kit's spirit satchel
	}

	//Hero.act, every turn
	public static void tick(Hero h){
		if (!h.heroClass.isXianxia()) return;
		ArtPerks.tick(h); //0.19
		Herbalism.tick(h); //0.22
		com.shatteredpixel.shatteredpixeldungeon.xianxia.items.SpiritSatchel.grant(h); //0.22: older saves get the satchel once
		InnerWorld.tick(h);
		FactionShops.tick(h); //0.21: pursuers
		DaoCodex.sync(h); //0.16: the catalog's dao page
		//saves from before 0.6: a spirit root and a first method
		if (h.buff(DaoBook.class) == null){
			if (SpiritRoot.get(h) == null) SpiritRoot.roll(h);
			DaoBook.onInitHero(h);
		}
		Destiny.tick(h);
		Lifespan.ensure(h); //0.24: older saves start at 16
		if (Destiny.settled(h)) Origin.tick(h); //the origin window waits for the fates
		Samsara.tick(h);
		com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.LowerEvents.tick(h);
		com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Talisman.Trace.record(h);
	}

	//Hero.die: a revival pill (환혼단) in the pack
	public static boolean tryRevive(Hero h){
		if (!h.heroClass.isXianxia()) return false;
		return com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.LifeThread.save(h) || com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Talisman.ReturnLight.revive(h)
				|| com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.reviveAny(h);
	}

	//Hero.damage: immortal qi hardens the body
	public static int heroDamageTaken(Hero h, int dmg, Object src){
		if (!h.heroClass.isXianxia()) return dmg;
		dmg = com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Talisman.onHeroHurt(h, dmg, src);
		dmg = com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Treasure.onHeroHurt(h, dmg, src);
		if (com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Talisman.Borrowed.on(h)) dmg = Math.round(dmg * com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Talisman.Borrowed.TAKEN);
		dmg = com.shatteredpixel.shatteredpixeldungeon.xianxia.items.MonsterLoot.Tempered.taken(h, dmg, src);
		dmg = RealmSuppression.heroTaken(h, dmg, src);
		dmg = com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.LowerEvents.HeartVictory.taken(h, dmg);
		dmg = ArtPerks.taken(h, dmg, src); //0.19: the arts' rank effects
		dmg = heroDamageTaken(h, dmg);
		dmg = Tribulation.guard(h, dmg, src); //0.24.6: a heart demon phantom's killing blow fails the tribulation
		return InnerWorld.guard(h, dmg); //0.19: no death in the inner world, only expulsion
	}

	public static int heroDamageTaken(Hero h, int dmg){
		if (!h.heroClass.isXianxia()) return dmg;
		float d = dmg * DaoBook.damageTakenMult(h) * Destiny.takenMult(h);
		if (Qi.immortal(h)) d *= 0.9f;
		d *= Formation.EarthWard.mult(h);
		return Math.round(d);
	}

	//========== realms ==========

	//set while a breakthrough lets the hero past the bottleneck
	private static boolean breaking = false;

	//Hero.earnExp: true = the hero sits on a realm's peak and needs a breakthrough
	public static boolean blocksLevel(Hero h){
		if (breaking || !Realm.isPeak(h.lvl)) return false;
		ArtsBook b = book(h);
		if (b.toldPeak != h.lvl){
			b.toldPeak = h.lvl;
			GLog.newLine();
			GLog.p(Messages.get(XianxiaHooks.class, Realm.isAscension(h.lvl) ? "peak_ascension" : "peak", Realm.of(h.lvl).title()));
			if (h.sprite != null){
				h.sprite.showStatus(CharSprite.POSITIVE, Messages.get(XianxiaHooks.class, "peak_status"));
			}
		}
		return true;
	}

	//the tribulation succeeded: one level past the bottleneck
	public static void breakthrough(Hero h){
		breaking = true;
		try {
			h.exp = Math.max(h.exp, h.maxExp());
			h.earnExp(0, Tribulation.class);
		} finally {
			breaking = false;
		}
		Destiny.onBreakthrough(h);
	}

	//========== arts: weapons ==========

	public static Art weaponArt(Hero h){
		KindOfWeapon w = h.belongings.attackingWeapon();
		if (w instanceof MissileWeapon) return Art.HIDDEN_WEAPON;
		if (w == null || RingOfForce.fightingUnarmed(h)
				|| w instanceof Gloves || w instanceof Gauntlet || w instanceof Sai){
			return Art.FIST;
		}
		if (w instanceof WornShortsword || w instanceof Shortsword || w instanceof Sword
				|| w instanceof Longsword || w instanceof Greatsword || w instanceof Dagger
				|| w instanceof Dirk || w instanceof AssassinsBlade || w instanceof Rapier
				|| w instanceof Katana || w instanceof Scimitar || w instanceof RunicBlade){
			return Art.SWORD;
		}
		return Art.WEAPONRY;
	}

	//Hero.attackSkill
	public static float accuracyMult(Hero h){
		float m = (1f + 0.04f * power(h, weaponArt(h))) * DaoBook.accuracyMult(h) * Destiny.accuracyMult(h);
		if (com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.Blaze.on(h)) m *= com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.Blaze.ACCURACY;
		if (com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Talisman.Borrowed.on(h)) m *= com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Talisman.Borrowed.ACCURACY;
		if (com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.ThunderEssence.on(h)) m *= com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.ThunderEssence.ACCURACY;
		return m * com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Treasure.accuracyMult(h);
	}

	//Hero.damageRoll
	public static int heroDamage(Hero h, int dmg){
		float d = dmg * (1f + 0.06f * power(h, weaponArt(h)));
		if (h.buff(Injury.class) != null) d *= Injury.DAMAGE_FACTOR;
		BeastForm form = h.buff(BeastForm.class);
		if (form != null && !(h.belongings.attackingWeapon() instanceof MissileWeapon)) d *= form.damageMult();
		if (h.heroClass.isXianxia() && Qi.immortal(h)) d *= 1.1f;
		if (h.buff(com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.Fury.class) != null) d *= com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.Fury.DAMAGE;
		d *= SpiritRoot.damageMult(h) * Origin.damageMult(h) * Destiny.damageMult(h) * Destiny.critMult(h) * DaoBook.damageMult(h) * DaoBook.critMult(h) * Spell.FireBody.mult(h) * Lifespan.damageMult(h);
		if (com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.Blaze.on(h)) d *= com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.Blaze.DAMAGE;
		if (com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Talisman.Borrowed.on(h)) d *= com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Talisman.Borrowed.DAMAGE;
		if (com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Talisman.Luck.sureStrike(h)) d *= 2f;
		d *= com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Treasure.weaponMult(h);
		d += com.shatteredpixel.shatteredpixeldungeon.xianxia.items.BossLoot.flatDamage(h); //0.18: the soul scale ring
		return Math.round(d);
	}

	//Hero.attackProc: a hit landed
	public static int onHeroHit(Hero h, Char enemy, int damage){
		com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.FactionMobs.BloodDebt.collect(h); //0.21: the blood debt
		Art a = weaponArt(h);
		damage = ArtPerks.onHit(h, enemy, damage, a); //0.19: the arts' rank effects
		if (a != Art.HIDDEN_WEAPON) HeroFx.slash(h, enemy, damage >= enemy.HP + enemy.shielding()); //0.21.4: slash pictures
		book(h).train(a, 1f);
		if (h.heroClass.isXianxia()) Qi.get(h).onHit();
		DaoBook.onHit(h, enemy, damage);
		com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Talisman.Luck.struck(h);

		float blood = power(h, Art.BLOOD);
		if (blood > 0 && damage > 0 && a != Art.HIDDEN_WEAPON && h.HP < h.HT){
			int heal = Math.min(h.HT - h.HP, Math.round(damage * 0.02f * blood * ArtPerks.lifestealMult(h)));
			if (heal > 0){
				h.HP += heal;
				ArtPerks.onLifesteal(h);
				if (h.sprite != null){
					h.sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
					h.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText.HEALING);
				}
			}
		}
		if (h.HP < h.HT/2 && damage > 0){
			book(h).train(Art.BLOOD, 1f);
		}
		return damage;
	}

	//========== arts: defense ==========

	//Hero.defenseSkill
	public static float evasionMult(Hero h){
		float m = (1f + 0.04f * power(h, Art.MOVEMENT)) * DaoBook.evasionMult(h) * ArtPerks.evasionMult(h) * Destiny.evasionMult(h);
		if (com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.Blaze.on(h)) m *= com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.Blaze.EVASION;
		if (com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Talisman.Borrowed.on(h)) m *= com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Talisman.Borrowed.EVASION;
		if (com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.ThunderEssence.on(h)) m *= com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.ThunderEssence.EVASION;
		return m * com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Treasure.evasionMult(h);
	}

	//Hero.drRoll
	public static int drBonus(Hero h){
		float p = power(h, Art.GUARD);
		int dr = p <= 0 ? 0 : Random.IntRange(0, Math.round(p));
		BeastForm form = h.buff(BeastForm.class);
		if (form != null) dr += form.armor();
		dr += SpiritRoot.armor(h) + Origin.armor(h) + DaoBook.armor(h) + com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.IronSkin.armor(h);
		dr += com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Treasure.armor(h);
		return dr;
	}

	//Hero.defenseProc: struck by an enemy
	public static void onHeroStruck(Hero h, Char enemy, int damage){
		if (damage > 0 && h.belongings.armor() != null){
			book(h).train(Art.GUARD, 1f);
		}
		if (h.heroClass.isXianxia()) Qi.get(h).onStruck(damage);
		ArtPerks.onStruck(h, enemy, damage);
	}

	//Char.attack miss branch
	public static void onMiss(Char attacker, Char defender){
		if (defender == hero() && attacker != null && attacker.alignment == Char.Alignment.ENEMY){
			train(Art.MOVEMENT);
			ArtPerks.onDodge(hero(), attacker);
		}
	}

	//========== arts: allies ==========

	//Char.attack, after the damage multipliers: an ally of the hero hits an enemy
	public static float allyDamage(Char attacker, Char enemy, float dmg){
		Hero h = hero();
		if (h == null || !(attacker instanceof Mob) || attacker.alignment != Char.Alignment.ALLY
				|| enemy.alignment != Char.Alignment.ENEMY){
			return dmg;
		}
		book(h).train(Art.BEAST, 1f);
		float out = dmg * (1f + 0.06f * power(h, Art.BEAST)) * ArtPerks.allyMult(h, attacker, enemy);
		ArtPerks.afterAllyHit(h, out);
		return out;
	}

	//========== arts: items ==========

	//Wand.wandUsed
	public static void onWandUsed(){
		train(Art.SPELL);
	}

	//RingOfEnergy.wandChargeMultiplier
	public static float wandChargeMult(Char target){
		if (!(target instanceof Hero)) return 1f;
		return 1f + 0.06f * power((Hero) target, Art.SPELL);
	}

	//Scroll.readAnimation
	public static void onScrollRead(){
		Hero h = hero();
		if (h == null) return;
		float p = power(h, Art.TALISMAN);
		book(h).train(Art.TALISMAN, 1f);
		ArtPerks.onScroll(h);
		int shield = Math.round(3 * p);
		if (shield > 0){
			Buff.affect(h, Barrier.class).setShield(shield);
		}
	}

	//Potion.drink
	public static void onPotionDrunk(Hero h){
		float p = power(h, Art.ALCHEMY);
		book(h).train(Art.ALCHEMY, 1f);
		ArtPerks.onPotion(h);
		int heal = Math.min(h.HT - h.HP, Math.round(h.HT * 0.03f * p));
		if (heal > 0){
			h.HP += heal;
			if (h.sprite != null) h.sprite.emitter().burst(Speck.factory(Speck.HEALING), 2);
		}
	}

	//AlchemyScene.craftItem
	public static void onCraft(){
		train(Art.ALCHEMY, 1.25f);
		if (hero() != null) com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Treasure.onCraft(hero(), com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Treasure.ALCHEMY);
	}

	//Level.discover (a hidden trap found), Runestone.onThrow, InventoryStone.activate
	public static void onFormation(){
		train(Art.FORMATION);
	}
}
