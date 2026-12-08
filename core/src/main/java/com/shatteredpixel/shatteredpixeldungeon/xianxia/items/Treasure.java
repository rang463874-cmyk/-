/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Electricity;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Fire;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Frost;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MindVision;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.EarthParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SnowParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Formation;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Qi;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaHooks;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.SpiritSummon;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;

/**
 * 0.13: treasures (법보·선보) from the owner's treasure book, worn in the artifact slots. Nine grades by realm
 * (법기 .. 선천지보), six battle treasures and four craft aids (연단/제부/연기/포진) per grade. Battle treasures hold
 * charges that refill over time and are used with USE; aids work while worn. Every use (or craft, for aids) refines
 * the treasure: levels 0..10, +6% power each. Effects are Claude's.
 */
public abstract class Treasure extends Artifact {

	public static final String AC_USE = "USE";

	public enum Target { SELF, ENEMY, CELL, PASSIVE }

	/** craft aids */
	public static final int ALCHEMY = 1, TALISMAN = 2, FORGE = 3, FORMATION = 4;

	/** the realm level each grade needs: 연기, 축기, 결단, 원영, 화신, 상계 비승 후, 진선, 태을(진선 후기), 대라 */
	private static final int[] REALM_LEVEL = {0, 1, 11, 21, 31, 41, 51, 91, 121, 151};
	/** strength against the floors the grade turns up on (damage already scales with depth) */
	private static final float[] TIER_MULT = {0, 1f, 1.1f, 1.2f, 1.3f, 1.4f, 1.5f, 1.6f, 1.8f, 2f};

	protected int tier = 1, icon = 0, recharge = 60, aid = 0;
	protected Target target = Target.SELF;

	{
		levelCap = 10;
		defaultAction = AC_USE;
		unique = false;
		levelKnown = true;
		cursedKnown = true;
	}

	/** set by every treasure's initializer */
	protected void spec(int tier, int icon, Target target, int charges, int recharge) {
		this.tier = tier;
		this.icon = icon;
		this.target = target;
		this.recharge = recharge;
		chargeCap = target == Target.PASSIVE && charges == 0 ? 0 : charges;
		charge = chargeCap;
	}

	protected void aid(int tier, int icon, int kind) {
		spec(tier, icon, Target.PASSIVE, 0, 0);
		aid = kind;
	}

	public int tier() { return tier; }

	@Override
	public int image() {
		return ItemSpriteSheet.TREASURES + icon;
	}

	public static int realmLevel(int tier) {
		return REALM_LEVEL[Math.max(1, Math.min(9, tier))];
	}

	public boolean usableBy(Hero h) {
		return h.lvl >= realmLevel(tier);
	}

	@Override
	public boolean isIdentified() { return true; }

	@Override
	public boolean doEquip(Hero hero) {
		if (!usableBy(hero)) {
			GLog.w(Messages.get(Treasure.class, "too_weak", com.shatteredpixel.shatteredpixeldungeon.xianxia.Realm.fullName(realmLevel(tier))));
			return false;
		}
		return super.doEquip(hero);
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		if (isEquipped(hero) && target != Target.PASSIVE && chargeCap > 0) actions.add(AC_USE);
		return actions;
	}

	@Override
	public String actionName(String action, Hero hero) {
		if (action.equals(AC_USE)) return Messages.get(Treasure.class, "ac_use");
		return super.actionName(action, hero);
	}

	@Override
	public String defaultAction() {
		return target == Target.PASSIVE || chargeCap == 0 ? AC_EQUIP : AC_USE;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (!action.equals(AC_USE)) return;
		if (!isEquipped(hero)) {
			GLog.w(Messages.get(Treasure.class, "not_worn"));
			return;
		}
		if (!usableBy(hero)) {
			GLog.w(Messages.get(Treasure.class, "too_weak", com.shatteredpixel.shatteredpixeldungeon.xianxia.Realm.fullName(realmLevel(tier))));
			return;
		}
		if (charge <= 0) {
			GLog.w(Messages.get(Treasure.class, "no_charge"));
			return;
		}
		if (target == Target.SELF) {
			use(hero, null);
			return;
		}
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect(Integer cell) {
				if (cell == null) return;
				if (cell < 0 || cell >= Dungeon.level.length() || (target == Target.ENEMY && !Dungeon.level.heroFOV[cell])) {
					GLog.w(Messages.get(Treasure.class, "bad_cell"));
					return;
				}
				if (target == Target.ENEMY) {
					Char ch = Actor.findChar(cell);
					if (ch == null || ch == hero || ch.alignment == Char.Alignment.ALLY) {
						GLog.w(Messages.get(Treasure.class, "no_enemy"));
						return;
					}
				}
				if (!fits(hero, cell)) {
					GLog.w(Messages.get(Treasure.class, "bad_cell"));
					return;
				}
				use(hero, cell);
			}

			@Override
			public String prompt() {
				return Messages.get(Treasure.class, "prompt");
			}
		});
	}

	protected boolean fits(Hero h, int cell) {
		return target != Target.CELL || !Dungeon.level.solid[cell];
	}

	protected void use(Hero hero, Integer cell) {
		charge--;
		GLog.i(Messages.get(Treasure.class, "used", name()));
		hero.sprite.operate(cell == null ? hero.pos : cell);
		effect(hero, cell);
		gainExp(hero);
		onCraft(hero, FORGE);
		updateQuickslot();
		hero.spendAndNext(1f);
	}

	protected void effect(Hero h, Integer cell) { }

	public int cap() { return levelCap; }

	/** a treasure material (MonsterLoot.ForgeMaterial): one whole refinement step */
	void temperStep(Hero h) {
		if (level() >= levelCap) return;
		exp = Math.max(exp, 2 + level());
		gainExp(h);
	}

	/** refinement: 3 + level uses (crafts for an aid) per level */
	protected void gainExp(Hero h) {
		if (level() >= levelCap) return;
		exp++;
		if (exp >= 3 + level()) {
			exp = 0;
			upgrade();
			GLog.p(Messages.get(Treasure.class, "refined", name(), level()));
		}
	}

	/** tier x refinement x the forging aid */
	public float power(Hero h) {
		return TIER_MULT[tier] * (1f + 0.06f * level()) * (1f + 0.08f * aidPower(h, FORGE));
	}

	@Override
	public String desc() {
		Hero h = Dungeon.hero;
		StringBuilder s = new StringBuilder(Messages.get(this, "desc"));
		s.append("\n\n").append(Messages.get(this, "effect"));
		s.append("\n\n").append(Messages.get(Treasure.class, "grade_" + tier));
		s.append(" ").append(Messages.get(Treasure.class, "needs", com.shatteredpixel.shatteredpixeldungeon.xianxia.Realm.fullName(realmLevel(tier))));
		if (chargeCap > 0) s.append("\n").append(Messages.get(Treasure.class, "charges", chargeCap, recharge));
		s.append("\n").append(Messages.get(Treasure.class, "refine", level(), levelCap));
		if (aid > 0 && h != null) s.append("\n").append(Messages.get(Treasure.class, "aid_" + aid, Math.round(aidValue() * 10) / 10f));
		return s.toString();
	}

	@Override
	public String status() {
		if (chargeCap <= 0) return null;
		return Messages.format("%d/%d", charge, chargeCap);
	}

	@Override
	public int value() {
		return 60 * tier * tier + 20 * level();
	}

	@Override
	public Item random() {
		return this;
	}

	// ---- worn treasures and aids ----

	public static ArrayList<Treasure> worn(Hero h) {
		ArrayList<Treasure> list = new ArrayList<>();
		if (h == null || h.belongings == null) return list;
		if (h.belongings.artifact() instanceof Treasure) list.add((Treasure) h.belongings.artifact());
		if (h.belongings.misc() instanceof Treasure) list.add((Treasure) h.belongings.misc());
		return list;
	}

	public static <T extends Treasure> T wearing(Hero h, Class<T> c) {
		for (Treasure t : worn(h)) if (c.isInstance(t) && t.usableBy(h)) return c.cast(t);
		return null;
	}

	/** an aid's strength: its grade, +5% per refinement level */
	float aidValue() {
		return tier * (1f + 0.05f * level());
	}

	/** the strongest worn aid of a kind, 0 if none */
	public static float aidPower(Hero h, int kind) {
		float best = 0;
		for (Treasure t : worn(h)) if (t.aid == kind && t.usableBy(h)) best = Math.max(best, t.aidValue());
		return best;
	}

	/** a craft of that kind refines the worn aid */
	public static void onCraft(Hero h, int kind) {
		for (Treasure t : worn(h)) if (t.aid == kind && t.usableBy(h)) t.gainExp(h);
	}

	public static float alchemyMult(Hero h) { return 1f + 0.08f * aidPower(h, ALCHEMY); }
	public static float extraPillChance(Hero h) { return 0.04f * aidPower(h, ALCHEMY); }
	public static float talismanMult(Hero h) { return 1f + 0.08f * aidPower(h, TALISMAN); }
	public static float keepTalismanChance(Hero h) { return Math.min(0.6f, 0.04f * aidPower(h, TALISMAN)); }
	public static float weaponMult(Hero h) { return 1f + 0.03f * aidPower(h, FORGE); }
	public static float formationStrength(Hero h) { return 0.4f * aidPower(h, FORMATION); }
	public static int formationTurns(Hero h) { return Math.round(2 * aidPower(h, FORMATION)); }
	public static int formationRadius(Hero h) { return aidPower(h, FORMATION) >= 5 ? 1 : 0; }

	// ---- passives of the battle treasures (XianxiaHooks) ----

	public static float accuracyMult(Hero h) {
		return wearing(h, QinggangSword.class) != null ? 1.1f : 1f;
	}

	public static float evasionMult(Hero h) {
		return wearing(h, WindBoots.class) != null ? 1.1f : 1f;
	}

	public static int armor(Hero h) {
		int dr = 0;
		if (wearing(h, DiamondShield.class) != null) dr += Random.IntRange(0, 2);
		if (wearing(h, EarthBook.class) != null) dr += Random.IntRange(2, 8);
		return dr;
	}

	public static int gold(Hero h, int amount) {
		return wearing(h, QiankunBag.class) != null ? Math.round(amount * 1.25f) : amount;
	}

	public static float artsMult(Hero h) { return wearing(h, JadeDisc.class) != null ? 1.5f : 1f; }
	public static float meditationMult(Hero h) { return wearing(h, JadeDisc.class) != null ? 1.5f : 1f; }
	public static float spellMult(Hero h) { return wearing(h, JadeDisc.class) != null ? 1.3f : 1f; }

	/** XianxiaHooks.heroDamageTaken: returns the damage the hero still takes */
	public static int onHeroHurt(Hero h, int dmg, Object src) {
		if (dmg <= 0) return dmg;
		float d = dmg;
		if (src instanceof Char && src != h && wearing(h, CycleDisk.class) != null && !Dungeon.level.adjacent(h.pos, ((Char) src).pos)) d *= 0.7f;
		if (h.buff(EarthBody.class) != null) d *= 0.5f;
		if (wearing(h, BlackLotus.class) != null) d *= 0.75f;
		TortoiseTablet tt = wearing(h, TortoiseTablet.class);
		if (tt != null && tt.charge > 0 && h.HP - d < h.HT * 0.3f) {
			tt.charge--;
			tt.updateQuickslot();
			Buff.affect(h, Barrier.class).setShield(Math.round(h.HT * 0.3f * tt.power(h)));
			if (h.sprite != null) fx(h).burst(Speck.factory(Speck.LIGHT), 8);
			GLog.p(Messages.get(TortoiseTablet.class, "ward"));
			tt.gainExp(h);
		}
		return Math.round(d);
	}

	// ---- the passive buff: recharge and immunities ----

	@Override
	protected ArtifactBuff passiveBuff() {
		return new Keeper();
	}

	protected void immunities(HashSet<Class> immune, HashSet<Class> resist) { }

	public class Keeper extends ArtifactBuff {
		{
			Treasure.this.immunities(immunities, resistances);
		}

		@Override
		public boolean act() {
			if (chargeCap > 0 && charge < chargeCap && recharge > 0 && target instanceof Hero && usableBy((Hero) target)) {
				partialCharge += (1f + 0.05f * level()) / recharge;
				while (partialCharge >= 1f && charge < chargeCap) {
					partialCharge -= 1f;
					charge++;
					updateQuickslot();
				}
			} else if (charge >= chargeCap) {
				partialCharge = 0;
			}
			spend(TICK);
			return true;
		}
	}

	// ---- helpers ----

	protected static boolean big(Char ch) {
		return Char.hasProp(ch, Char.Property.BOSS) || Char.hasProp(ch, Char.Property.MINIBOSS);
	}

	protected int dmg(Hero h, float mult) {
		int d = Dungeon.scalingDepth();
		float p = mult * power(h);
		int lo = Math.round((4 + d * 1.5f) * p);
		int hi = Math.round((8 + d * 3f) * p);
		return Math.max(1, Random.NormalIntRange(Math.max(1, lo), Math.max(1, hi)));
	}

	/** a share of the target's max HP, smaller for bosses */
	protected static int share(Char ch, float frac, float bigFrac) {
		return Math.max(1, Math.round(ch.HT * (big(ch) ? bigFrac : frac)));
	}

	protected static boolean foe(Hero h, Char ch) {
		return ch != null && ch != h && ch.alignment != Char.Alignment.ALLY && ch.isAlive();
	}

	protected static ArrayList<Char> foesAround(Hero h, int cell, int radius) {
		ArrayList<Char> list = new ArrayList<>();
		for (Char ch : Actor.chars().toArray(new Char[0])) {
			if (foe(h, ch) && Dungeon.level.distance(cell, ch.pos) <= radius) list.add(ch);
		}
		return list;
	}

	protected static ArrayList<Char> foesInSight(Hero h) {
		ArrayList<Char> list = new ArrayList<>();
		for (Char ch : Actor.chars().toArray(new Char[0])) {
			if (foe(h, ch) && Dungeon.level.heroFOV[ch.pos]) list.add(ch);
		}
		return list;
	}

	protected static ArrayList<Char> foesOnLine(Hero h, int cell) {
		ArrayList<Char> list = new ArrayList<>();
		Ballistica b = new Ballistica(h.pos, cell, Ballistica.STOP_SOLID | Ballistica.IGNORE_SOFT_SOLID);
		for (int c : b.subPath(1, b.dist)) {
			Char ch = Actor.findChar(c);
			if (foe(h, ch)) list.add(ch);
			Talisman.burst(c, SparkParticle.FACTORY, 2);
		}
		return list;
	}

	protected static void stun(Char ch, float turns, float bigTurns) {
		if (!ch.isAlive()) return;
		float t = big(ch) ? bigTurns : turns;
		if (t > 0) Buff.prolong(ch, Paralysis.class, t);
	}

	/** sealed away for good (counts as a kill) */
	protected static void capture(Char ch, Object src) {
		Talisman.burst(ch.pos, ShadowParticle.UP, 12);
		ch.die(src);
	}

	protected static void stripGood(Char ch) {
		for (Buff b : ch.buffs().toArray(new Buff[0])) {
			if (b.type == Buff.buffType.POSITIVE || b instanceof Barrier) b.detach();
		}
	}

	protected static void heal(Hero h, int amount) {
		amount = Math.min(h.HT - h.HP, amount);
		if (amount <= 0) return;
		h.HP += amount;
		if (h.sprite != null) fx(h).burst(Speck.factory(Speck.HEALING), 4);
	}

	protected static void lay(Class<? extends Formation.Field> field, int center, int radius, int turns, float strength) {
		int w = Dungeon.level.width();
		int cx = center % w, cy = center / w;
		Formation.Field f = null;
		for (int y = cy - radius; y <= cy + radius; y++) {
			for (int x = cx - radius; x <= cx + radius; x++) {
				if (x <= 0 || y <= 0 || x >= w - 1 || y >= Dungeon.level.height() - 1) continue;
				int c = x + y * w;
				if (Dungeon.level.solid[c] || Dungeon.level.distance(center, c) > radius) continue;
				f = Blob.seed(c, turns, field);
			}
		}
		if (f != null) {
			f.strength = Math.max(f.strength, strength);
			GameScene.add(f);
		}
	}

	protected static void drop(Item it, int cell) {
		com.shatteredpixel.shatteredpixeldungeon.items.Heap heap = Dungeon.level.drop(it, cell);
		if (heap.sprite != null) heap.sprite.drop();
	}

	protected static void timeStop(Hero h, int turns) {
		Swiftthistle.TimeBubble tb = Buff.affect(h, Swiftthistle.TimeBubble.class);
		tb.reset(turns);
		if (onScene()) GameScene.flash(0x6080B0FF);
		Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
	}

	/** the hero's emitter, or a throwaway one while no scene is up (tests) */
	protected static com.watabou.noosa.particles.Emitter fx(Hero h) {
		return h.sprite != null ? h.sprite.emitter() : new com.watabou.noosa.particles.Emitter();
	}

	protected static boolean onScene() {
		return com.shatteredpixel.shatteredpixeldungeon.ShatteredPixelDungeon.scene() instanceof GameScene;
	}

	protected static void shake() {
		if (onScene()) PixelScene.shake(3, 0.5f);
		Sample.INSTANCE.play(Assets.Sounds.ROCKS);
	}

	protected static void blinkTo(Hero h, int cell) {
		if (h.sprite == null) { h.pos = cell; return; }
		ScrollOfTeleportation.appear(h, cell);
		Dungeon.level.occupyCell(h);
		Dungeon.observe();
		GameScene.updateFog();
	}

	// ---- buffs ----

	/** 지서: the earth carries half of every blow */
	public static class EarthBody extends FlavourBuff {
		{ type = buffType.POSITIVE; announced = true; }
		@Override public int icon() { return BuffIndicator.ARMOR; }
		@Override public void tintIcon(Image icon) { icon.hardlight(0.8f, 0.6f, 0.3f); }
	}

	/** 육혼번: the curse lands when the count runs out */
	public static class SixSoulCurse extends Buff {
		{ type = buffType.NEGATIVE; announced = true; }
		public int left = 5;
		@Override public boolean act() {
			if (--left <= 0) {
				Talisman.burst(target.pos, ShadowParticle.CURSE, 14);
				target.damage(share(target, 0.4f, 0.12f), this);
				detach();
			}
			spend(TICK);
			return true;
		}
		@Override public int icon() { return BuffIndicator.CORRUPT; }
		@Override public void tintIcon(Image icon) { icon.hardlight(0.4f, 0.1f, 0.4f); }
		@Override public String iconTextDisplay() { return Integer.toString(left); }
		@Override public String desc() { return Messages.get(this, "desc", left); }
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("left", left); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); left = b.getInt("left"); }
	}

	/** 낙보금전: a foe can be robbed only once */
	public static class Robbed extends Buff { }

	// ---- loot ----

	private static final Class<?>[][] BY_TIER = {
			{},
			{QinggangSword.class, DiamondShield.class, FireGourd.class, WindBoots.class, SoulBell.class, QiankunBag.class,
					CopperCauldron.class, WolfBrush.class, FireFan.class, SpiritCompass.class},
			{ThousandWeightSword.class, GoldThreadFan.class, TortoiseTablet.class, BoneBanner.class, VioletNeedles.class, SeaPearl.class,
					JadeFurnace.class, JadeInkstone.class, DarkIronHammer.class, FiveElementDisk.class},
			{SevenStarSword.class, PurpleBowl.class, CycleDisk.class, ThunderBamboo.class, PhantomNet.class, BaguaMirror.class,
					GoldenCrowCauldron.class, CloudBrush.class, DragonFurnace.class, HeavenBaguaDisk.class},
			{SkyOverturningSeal.class, DivineFireCover.class, MyriadSoulBanner.class, LotusFlag.class, YinYangSwords.class, VoidBoat.class,
					PurpleBaguaFurnace.class, VoidBrush.class, BeastFireCauldron.class, StarFlags.class},
			{FourSwords.class, KunlunMirror.class, CosmosBag.class, ThunderWhip.class, RiverMapScroll.class, SoulCleaverSword.class,
					CreationCauldron.class, DaoBrush.class, FiveElementFurnace.class, SpaceDisk.class},
			{GoldenDipper.class, FallingCoins.class, SevenBirdFan.class, SeaPearls.class, PanguBannerCopy.class, SixSoulBanner.class,
					SoulReturnFurnace.class, JudgeBrush.class, WorldFurnace.class, RiverVeinMap.class},
			{NineFireWheels.class, StarSilk.class, RedGourd.class, GodWhip.class, NineDragonCover.class, VoidShip.class,
					TaishangFurnace.class, HeavenBookBrush.class, DivineAnvil.class, StarDisk.class},
			{HetuLuoshu.class, EarthBook.class, RedBall.class, RiverMapTrue.class, SevenTreasureTree.class, FiveColorLight.class,
					QiankunCauldron.class, CangjieBrush.class, PrimalFurnace.class, HeavenGoBoard.class},
			{TaijiDiagram.class, PanguBanner.class, ChaosBell.class, ZhuxianArray.class, JadeDisc.class, BlackLotus.class,
					WujiCauldron.class, EdictSlip.class, GenesisHammer.class, ChaosDisk.class},
	};

	/** 0.16: all 90 in book order, for the catalog */
	public static Class<?>[] all() {
		java.util.ArrayList<Class<?>> out = new java.util.ArrayList<>();
		for (Class<?>[] t : BY_TIER) java.util.Collections.addAll(out, t);
		return out.toArray(new Class<?>[0]);
	}

	public static Class<?>[] ofTier(int tier) {
		return BY_TIER[tier];
	}

	/** the best grade a floor gives: 1 on 1-5 .. 5 on 21-26, 6 on 27-31, 7 on 32-38, 8 on 39-44, 9 on 45-46 */
	public static int maxTier(int depth) {
		if (depth >= 45) return 9;
		if (depth >= 39) return 8;
		if (depth >= 32) return 7;
		if (depth >= 27) return 6;
		return Math.max(1, Math.min(5, (depth - 1) / 5 + 1));
	}

	public static Treasure random(int depth, int bonus) {
		int top = Math.min(9, maxTier(depth) + bonus);
		int t = Random.Int(3) == 0 ? Math.max(1, top - 1) : top;
		try {
			return (Treasure) Random.element(BY_TIER[t]).newInstance();
		} catch (Exception e) {
			return new QinggangSword();
		}
	}

	// =================== 1. 연기기: 법기 ===================

	public static class QinggangSword extends Treasure {
		{ spec(1, 0, Target.ENEMY, 2, 40); }
		@Override protected void effect(Hero h, Integer c) {
			Char ch = Actor.findChar(c);
			ch.damage(dmg(h, 1.2f), this);
			Talisman.burst(c, Speck.factory(Speck.LIGHT), 6);
			Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH);
		}
	}

	public static class DiamondShield extends Treasure {
		{ spec(1, 1, Target.SELF, 2, 60); }
		@Override protected void effect(Hero h, Integer c) {
			Buff.affect(h, Barrier.class).setShield(Math.round(h.HT * 0.2f * power(h)));
			fx(h).burst(Speck.factory(Speck.LIGHT), 6);
		}
	}

	public static class FireGourd extends Treasure {
		{ spec(1, 2, Target.CELL, 2, 60); }
		@Override protected void effect(Hero h, Integer c) {
			for (Char ch : foesAround(h, c, 1)) {
				ch.damage(dmg(h, 0.6f), this);
				if (ch.isAlive() && !ch.isImmune(Burning.class)) Buff.affect(ch, Burning.class).reignite(ch, 6f);
				if (ch.isAlive()) Buff.prolong(ch, Blindness.class, 3f);
			}
			for (int n : PathFinder.NEIGHBOURS9) Talisman.burst(c + n, FlameParticle.FACTORY, 4);
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
		}
	}

	public static class WindBoots extends Treasure {
		{ spec(1, 3, Target.SELF, 2, 60); }
		@Override protected void effect(Hero h, Integer c) {
			Buff.prolong(h, Haste.class, 8f * power(h));
		}
	}

	public static class SoulBell extends Treasure {
		{ spec(1, 4, Target.SELF, 2, 60); }
		@Override protected void effect(Hero h, Integer c) {
			for (Char ch : foesAround(h, h.pos, 3)) {
				if (big(ch)) Buff.prolong(ch, Vertigo.class, 2f);
				else Buff.prolong(ch, Paralysis.class, 2f);
			}
			Sample.INSTANCE.play(Assets.Sounds.CHARMS);
		}
	}

	public static class QiankunBag extends Treasure {
		{ spec(1, 5, Target.PASSIVE, 0, 0); }
	}

	public static class CopperCauldron extends Treasure { { aid(1, 6, ALCHEMY); } }
	public static class WolfBrush extends Treasure { { aid(1, 7, TALISMAN); } }
	public static class FireFan extends Treasure { { aid(1, 8, FORGE); } }
	public static class SpiritCompass extends Treasure { { aid(1, 9, FORMATION); } }

	// =================== 2. 축기기: 극품 법기 ===================

	public static class ThousandWeightSword extends Treasure {
		{ spec(2, 10, Target.ENEMY, 2, 50); }
		@Override protected void effect(Hero h, Integer c) {
			Char ch = Actor.findChar(c);
			Buff.detach(ch, Barrier.class);
			ch.damage(dmg(h, 1.6f), this);
			if (ch.isAlive()) Buff.prolong(ch, Cripple.class, 5f);
			shake();
		}
	}

	public static class GoldThreadFan extends Treasure {
		{ spec(2, 11, Target.CELL, 2, 60); }
		@Override protected void effect(Hero h, Integer c) {
			for (Char ch : foesAround(h, c, 1)) {
				ch.damage(dmg(h, 0.5f), this);
				if (ch.isAlive()) Buff.prolong(ch, Roots.class, big(ch) ? 2f : 6f);
			}
			for (int n : PathFinder.NEIGHBOURS9) Talisman.burst(c + n, Speck.factory(Speck.LIGHT), 2);
		}
	}

	/** works by itself: a shell of light when a blow would leave the hero under 30% */
	public static class TortoiseTablet extends Treasure {
		{ spec(2, 12, Target.PASSIVE, 1, 150); }
	}

	public static class BoneBanner extends Treasure {
		{ spec(2, 13, Target.SELF, 1, 100); }
		@Override protected void effect(Hero h, Integer c) {
			summon(h, 2, power(h));
		}
	}

	static void summon(Hero h, int n, float power) {
		ArrayList<Integer> spots = new ArrayList<>();
		for (int nb : PathFinder.NEIGHBOURS8) {
			int c = h.pos + nb;
			if (Dungeon.level.passable[c] && Actor.findChar(c) == null) spots.add(c);
		}
		Collections.shuffle(spots);
		for (int i = 0; i < Math.min(n, spots.size()); i++) {
			SpiritSummon w = new SpiritSummon.Wraith().setup(h, power);
			w.pos = spots.get(i);
			GameScene.add(w);
			Talisman.burst(w.pos, ShadowParticle.CURSE, 6);
		}
		Sample.INSTANCE.play(Assets.Sounds.GHOST);
	}

	public static class VioletNeedles extends Treasure {
		{ spec(2, 14, Target.SELF, 2, 60); }
		@Override protected void effect(Hero h, Integer c) {
			ArrayList<Char> foes = foesInSight(h);
			Collections.sort(foes, (a, b) -> Integer.compare(Dungeon.level.distance(h.pos, a.pos), Dungeon.level.distance(h.pos, b.pos)));
			for (int i = 0; i < Math.min(3, foes.size()); i++) {
				Char ch = foes.get(i);
				ch.damage(dmg(h, 0.7f), this);
				stun(ch, 2f, 1f);
				Talisman.burst(ch.pos, SparkParticle.FACTORY, 6);
			}
			Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
		}
	}

	public static class SeaPearl extends Treasure {
		{ spec(2, 15, Target.PASSIVE, 0, 0); }
		@Override protected void immunities(HashSet<Class> immune, HashSet<Class> resist) {
			immune.add(Burning.class);
			immune.add(Ooze.class);
			resist.add(Chill.class);
			resist.add(Frost.class);
		}
	}

	public static class JadeFurnace extends Treasure { { aid(2, 16, ALCHEMY); } }
	public static class JadeInkstone extends Treasure { { aid(2, 17, TALISMAN); } }
	public static class DarkIronHammer extends Treasure { { aid(2, 18, FORGE); } }
	public static class FiveElementDisk extends Treasure { { aid(2, 19, FORMATION); } }

	// =================== 3. 결단기: 영기 ===================

	public static class SevenStarSword extends Treasure {
		{ spec(3, 20, Target.CELL, 2, 50); }
		@Override protected boolean fits(Hero h, int cell) { return cell != h.pos; }
		@Override protected void effect(Hero h, Integer c) {
			for (Char ch : foesOnLine(h, c)) ch.damage(dmg(h, 1.5f), this);
			Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH);
		}
	}

	public static class PurpleBowl extends Treasure {
		{ spec(3, 21, Target.ENEMY, 1, 80); }
		@Override protected void effect(Hero h, Integer c) {
			Char ch = Actor.findChar(c);
			if (!big(ch) && ch.HP <= ch.HT * Math.min(0.8f, 0.4f * power(h) / 1.2f)) {
				GLog.p(Messages.get(Treasure.class, "captured", ch.name()));
				capture(ch, this);
			} else {
				ch.damage(dmg(h, 1f), this);
				stun(ch, 2f, 1f);
			}
		}
	}

	public static class CycleDisk extends Treasure {
		{ spec(3, 22, Target.PASSIVE, 0, 0); }
		@Override protected void immunities(HashSet<Class> immune, HashSet<Class> resist) {
			resist.add(Burning.class);
			resist.add(Chill.class);
			resist.add(Frost.class);
			resist.add(Electricity.class);
		}
	}

	public static class ThunderBamboo extends Treasure {
		{ spec(3, 23, Target.ENEMY, 2, 60); }
		@Override protected void effect(Hero h, Integer c) {
			Char ch = Actor.findChar(c);
			Talisman.strike(ch);
			int d = dmg(h, 2f);
			if (Char.hasProp(ch, Char.Property.UNDEAD) || Char.hasProp(ch, Char.Property.DEMONIC)) d = Math.round(d * 1.5f);
			ch.damage(d, this);
			stun(ch, 1f, 0f);
		}
	}

	public static class PhantomNet extends Treasure {
		{ spec(3, 24, Target.CELL, 1, 80); }
		@Override protected void effect(Hero h, Integer c) {
			for (Char ch : foesAround(h, c, 2)) {
				Buff.prolong(ch, Roots.class, big(ch) ? 3f : 8f);
				Buff.prolong(ch, Chill.class, 6f);
				Buff.prolong(ch, Talisman.Sealed.class, 5f);
				Talisman.burst(ch.pos, SnowParticle.FACTORY, 6);
			}
		}
	}

	public static class BaguaMirror extends Treasure {
		{ spec(3, 25, Target.SELF, 1, 100); }
		@Override protected void effect(Hero h, Integer c) {
			Buff.prolong(h, MindVision.class, 20f);
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) Buff.detach(m, Invisibility.class);
			revealSecrets(h, 8);
			Talisman.Mirror m = Buff.affect(h, Talisman.Mirror.class);
			m.charges = Math.max(m.charges, 1);
			m.left = Math.max(m.left, 30);
			Dungeon.observe();
		}
	}

	static void revealSecrets(Hero h, int radius) {
		boolean found = false;
		for (int i = 0; i < Dungeon.level.length(); i++) {
			if (Dungeon.level.distance(h.pos, i) > radius) continue;
			int terr = Dungeon.level.map[i];
			if ((Terrain.flags[terr] & Terrain.SECRET) != 0) {
				Dungeon.level.discover(i);
				GameScene.discoverTile(i, terr);
				found = true;
			}
		}
		if (found) Sample.INSTANCE.play(Assets.Sounds.SECRET);
		GameScene.updateFog();
	}

	public static class GoldenCrowCauldron extends Treasure { { aid(3, 26, ALCHEMY); } }
	public static class CloudBrush extends Treasure { { aid(3, 27, TALISMAN); } }
	public static class DragonFurnace extends Treasure { { aid(3, 28, FORGE); } }
	public static class HeavenBaguaDisk extends Treasure { { aid(3, 29, FORMATION); } }

	// =================== 4. 원영기: 법보 ===================

	public static class SkyOverturningSeal extends Treasure {
		{ spec(4, 30, Target.CELL, 1, 90); }
		@Override protected void effect(Hero h, Integer c) {
			for (Char ch : foesAround(h, c, 2)) {
				ch.damage(dmg(h, 3f), this);
				stun(ch, 2f, 0f);
				Talisman.burst(ch.pos, EarthParticle.FACTORY, 8);
			}
			shake();
		}
	}

	public static class DivineFireCover extends Treasure {
		{ spec(4, 31, Target.ENEMY, 1, 80); }
		@Override protected void effect(Hero h, Integer c) {
			Char ch = Actor.findChar(c);
			Buff.prolong(ch, Roots.class, 5f);
			Buff.prolong(ch, Talisman.Sealed.class, 5f);
			ch.damage(dmg(h, 2.5f), this);
			if (ch.isAlive() && !ch.isImmune(Burning.class)) Buff.affect(ch, Burning.class).reignite(ch, 8f);
			Talisman.burst(c, FlameParticle.FACTORY, 14);
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
		}
	}

	public static class MyriadSoulBanner extends Treasure {
		{ spec(4, 32, Target.SELF, 1, 120); }
		@Override protected void effect(Hero h, Integer c) {
			summon(h, 4, power(h));
			for (Char ch : foesInSight(h)) {
				if (!big(ch)) Buff.affect(ch, Terror.class, 5f).object = h.id();
			}
			if (onScene()) GameScene.flash(0x40200020);
		}
	}

	public static class LotusFlag extends Treasure {
		{ spec(4, 33, Target.SELF, 1, 150); }
		@Override protected void effect(Hero h, Integer c) {
			Buff.prolong(h, Invulnerability.class, 3f);
			Buff.affect(h, Barrier.class).setShield(Math.round(h.HT * 0.3f * power(h)));
			fx(h).burst(Speck.factory(Speck.LIGHT), 10);
		}
	}

	public static class YinYangSwords extends Treasure {
		{ spec(4, 34, Target.ENEMY, 2, 60); }
		@Override protected void effect(Hero h, Integer c) {
			Char ch = Actor.findChar(c);
			Buff.detach(ch, Barrier.class);
			ch.damage(dmg(h, 1.3f), this);
			if (ch.isAlive()) ch.damage(dmg(h, 1.3f), this);
			if (ch.isAlive()) Buff.prolong(ch, Vulnerable.class, 10f);
			Sample.INSTANCE.play(Assets.Sounds.HIT_SLASH);
		}
	}

	public static class VoidBoat extends Treasure {
		{ spec(4, 35, Target.CELL, 2, 60); }
		@Override protected boolean fits(Hero h, int cell) {
			return Dungeon.level.heroFOV[cell] && Dungeon.level.passable[cell] && Actor.findChar(cell) == null;
		}
		@Override protected void effect(Hero h, Integer c) {
			blinkTo(h, c);
			Buff.prolong(h, Haste.class, 5f);
		}
	}

	public static class PurpleBaguaFurnace extends Treasure { { aid(4, 36, ALCHEMY); } }
	public static class VoidBrush extends Treasure { { aid(4, 37, TALISMAN); } }
	public static class BeastFireCauldron extends Treasure { { aid(4, 38, FORGE); } }
	public static class StarFlags extends Treasure { { aid(4, 39, FORMATION); } }

	// =================== 5. 화신기 ~ 연허기: 통천영보 ===================

	public static class FourSwords extends Treasure {
		{ spec(5, 40, Target.SELF, 1, 150); }
		@Override protected void effect(Hero h, Integer c) {
			lay(Formation.ZhuxianSword.class, h.pos, 3, 10, 4f * power(h));
			if (onScene()) GameScene.flash(0x60FF2020);
		}
	}

	public static class KunlunMirror extends Treasure {
		{ spec(5, 41, Target.SELF, 1, 200); }
		@Override protected void effect(Hero h, Integer c) {
			timeStop(h, 3);
		}
	}

	public static class CosmosBag extends Treasure {
		{ spec(5, 42, Target.CELL, 1, 120); }
		@Override protected void effect(Hero h, Integer c) {
			int caught = 0;
			for (Char ch : foesAround(h, c, 2)) {
				if (!big(ch) && ch.HP <= ch.HT * 0.5f) {
					capture(ch, this);
					caught++;
				} else {
					ch.damage(dmg(h, 2f), this);
				}
			}
			if (caught > 0) {
				Qi q = Qi.get(h);
				q.gain(q.max() * 0.1f * caught);
				GLog.p(Messages.get(CosmosBag.class, "absorbed", caught));
			}
		}
	}

	public static class ThunderWhip extends Treasure {
		{ spec(5, 43, Target.ENEMY, 2, 80); }
		@Override protected void effect(Hero h, Integer c) {
			Char ch = Actor.findChar(c);
			Talisman.strike(ch);
			int d = dmg(h, 3f) + share(ch, 0.15f, 0.05f);
			if (Char.hasProp(ch, Char.Property.UNDEAD) || Char.hasProp(ch, Char.Property.DEMONIC)) d *= 2;
			ch.damage(d, this);
			stun(ch, 1f, 0f);
		}
	}

	public static class RiverMapScroll extends Treasure {
		{ spec(5, 44, Target.ENEMY, 1, 200); }
		@Override protected void effect(Hero h, Integer c) {
			Char ch = Actor.findChar(c);
			if (!big(ch)) {
				GLog.p(Messages.get(Treasure.class, "captured", ch.name()));
				capture(ch, this);
			} else {
				stun(ch, 3f, 3f);
				Buff.prolong(ch, Vulnerable.class, 10f);
			}
		}
	}

	public static class SoulCleaverSword extends Treasure {
		{ spec(5, 45, Target.ENEMY, 2, 70); }
		@Override protected void effect(Hero h, Integer c) {
			Char ch = Actor.findChar(c);
			ch.damage(dmg(h, 2.5f) + share(ch, 0.1f, 0.03f), this);
			if (ch.isAlive()) {
				Buff.prolong(ch, Weakness.class, 10f);
				Buff.prolong(ch, Talisman.Sealed.class, 5f);
			}
			Talisman.burst(c, ShadowParticle.UP, 8);
		}
	}

	public static class CreationCauldron extends Treasure { { aid(5, 46, ALCHEMY); } }
	public static class DaoBrush extends Treasure { { aid(5, 47, TALISMAN); } }
	public static class FiveElementFurnace extends Treasure { { aid(5, 48, FORGE); } }
	public static class SpaceDisk extends Treasure { { aid(5, 49, FORMATION); } }

	// =================== 6. 합체기 ~ 대승기: 후천영보 (상계) ===================

	public static class GoldenDipper extends Treasure {
		{ spec(6, 50, Target.CELL, 1, 120); }
		@Override protected void effect(Hero h, Integer c) {
			for (Char ch : foesAround(h, c, 3)) {
				Buff.prolong(ch, Talisman.Sealed.class, big(ch) ? 5f : 10f);
				Buff.prolong(ch, Weakness.class, 10f);
				Buff.prolong(ch, Vulnerable.class, 10f);
				Buff.prolong(ch, Hex.class, 10f);
				Talisman.burst(ch.pos, Speck.factory(Speck.LIGHT), 6);
			}
			if (onScene()) GameScene.flash(0x40FFD040);
		}
	}

	public static class FallingCoins extends Treasure {
		{ spec(6, 51, Target.ENEMY, 1, 100); }
		@Override protected void effect(Hero h, Integer c) {
			Char ch = Actor.findChar(c);
			Buff.prolong(ch, Weakness.class, 20f);
			if (ch instanceof Mob && !big(ch) && ch.buff(Robbed.class) == null) {
				Buff.affect(ch, Robbed.class);
				Item loot = ((Mob) ch).createLoot();
				if (loot != null) drop(loot, ch.pos);
			}
			drop(new Gold(10 * Dungeon.depth), ch.pos);
			Sample.INSTANCE.play(Assets.Sounds.GOLD);
		}
	}

	public static class SevenBirdFan extends Treasure {
		{ spec(6, 52, Target.CELL, 1, 90); }
		@Override protected void effect(Hero h, Integer c) {
			for (Char ch : foesAround(h, c, 2)) {
				ch.damage(dmg(h, 3f), this);
				if (!ch.isAlive()) continue;
				if (!big(ch) && ch.HP <= ch.HT * 0.15f) {
					capture(ch, this);
					continue;
				}
				if (!ch.isImmune(Burning.class)) Buff.affect(ch, Burning.class).reignite(ch, 8f);
				Talisman.burst(ch.pos, FlameParticle.FACTORY, 8);
			}
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
		}
	}

	public static class SeaPearls extends Treasure {
		{ spec(6, 53, Target.CELL, 1, 100); }
		@Override protected void effect(Hero h, Integer c) {
			for (Char ch : foesAround(h, c, 3)) {
				ch.damage(dmg(h, 3.5f), this);
				if (ch.isAlive()) {
					Buff.prolong(ch, Cripple.class, 10f);
					Buff.prolong(ch, Slow.class, 5f);
				}
				Talisman.burst(ch.pos, EarthParticle.FACTORY, 6);
			}
			shake();
		}
	}

	public static class PanguBannerCopy extends Treasure {
		{ spec(6, 54, Target.CELL, 1, 100); }
		@Override protected boolean fits(Hero h, int cell) { return cell != h.pos; }
		@Override protected void effect(Hero h, Integer c) {
			for (Char ch : foesOnLine(h, c)) {
				Buff.detach(ch, Barrier.class);
				ch.damage(dmg(h, 4f), this);
				if (ch.isAlive()) Buff.prolong(ch, Vulnerable.class, 10f);
			}
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
		}
	}

	public static class SixSoulBanner extends Treasure {
		{ spec(6, 55, Target.ENEMY, 1, 150); }
		@Override protected void effect(Hero h, Integer c) {
			Char ch = Actor.findChar(c);
			SixSoulCurse s = Buff.affect(ch, SixSoulCurse.class);
			s.left = 5;
			Talisman.burst(c, ShadowParticle.CURSE, 10);
		}
	}

	public static class SoulReturnFurnace extends Treasure { { aid(6, 56, ALCHEMY); } }
	public static class JudgeBrush extends Treasure { { aid(6, 57, TALISMAN); } }
	public static class WorldFurnace extends Treasure { { aid(6, 58, FORGE); } }
	public static class RiverVeinMap extends Treasure { { aid(6, 59, FORMATION); } }

	// =================== 7. 진선 ~ 금선: 후천선보 ===================

	public static class NineFireWheels extends Treasure {
		{ spec(7, 60, Target.ENEMY, 2, 80); }
		@Override protected void effect(Hero h, Integer c) {
			for (Char ch : foesAround(h, c, 1)) {
				ch.damage(dmg(h, 3f), this);
				if (ch.isAlive() && !ch.isImmune(Burning.class)) Buff.affect(ch, Burning.class).reignite(ch, 20f);
				Talisman.burst(ch.pos, FlameParticle.FACTORY, 8);
			}
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
		}
	}

	public static class StarSilk extends Treasure {
		{ spec(7, 61, Target.ENEMY, 1, 100); }
		@Override protected void effect(Hero h, Integer c) {
			Char ch = Actor.findChar(c);
			Buff.prolong(ch, Roots.class, big(ch) ? 6f : 15f);
			Buff.prolong(ch, Talisman.Sealed.class, 15f);
			stun(ch, 2f, 0f);
			Talisman.burst(c, Speck.factory(Speck.STAR), 8);
		}
	}

	public static class RedGourd extends Treasure {
		{ spec(7, 62, Target.ENEMY, 1, 150); }
		@Override protected void effect(Hero h, Integer c) {
			Char ch = Actor.findChar(c);
			if (!big(ch) && ch.HP <= ch.HT * 0.7f) {
				GLog.p(Messages.get(Treasure.class, "captured", ch.name()));
				capture(ch, this);
			} else {
				ch.damage(dmg(h, 3f) + share(ch, 0.1f, 0.1f), this);
				stun(ch, 2f, 2f);
			}
		}
	}

	public static class GodWhip extends Treasure {
		{ spec(7, 63, Target.ENEMY, 2, 80); }
		@Override protected void effect(Hero h, Integer c) {
			Char ch = Actor.findChar(c);
			stripGood(ch);
			ch.damage(dmg(h, 4f) + share(ch, 0.1f, 0.04f), this);
			if (ch.isAlive()) Buff.prolong(ch, Vulnerable.class, 10f);
			Talisman.strike(ch);
		}
	}

	public static class NineDragonCover extends Treasure {
		{ spec(7, 64, Target.CELL, 1, 100); }
		@Override protected void effect(Hero h, Integer c) {
			for (Char ch : foesAround(h, c, 3)) {
				ch.damage(dmg(h, 3.5f), this);
				if (ch.isAlive() && !ch.isImmune(Burning.class)) Buff.affect(ch, Burning.class).reignite(ch, 10f);
				Talisman.burst(ch.pos, FlameParticle.FACTORY, 10);
			}
			Sample.INSTANCE.play(Assets.Sounds.BURNING);
		}
	}

	public static class VoidShip extends Treasure {
		{ spec(7, 65, Target.SELF, 1, 300); }
		@Override protected void effect(Hero h, Integer c) {
			int to = Dungeon.level.exit();
			if (to < 0 || Actor.findChar(to) != null || !Dungeon.level.passable[to]) to = Dungeon.level.entrance();
			if (to >= 0 && Actor.findChar(to) == null) blinkTo(h, to);
			Buff.affect(h, Invisibility.class, 5f);
		}
	}

	public static class TaishangFurnace extends Treasure { { aid(7, 66, ALCHEMY); } }
	public static class HeavenBookBrush extends Treasure { { aid(7, 67, TALISMAN); } }
	public static class DivineAnvil extends Treasure { { aid(7, 68, FORGE); } }
	public static class StarDisk extends Treasure { { aid(7, 69, FORMATION); } }

	// =================== 8. 태을선: 선천선보 ===================

	public static class HetuLuoshu extends Treasure {
		{ spec(8, 70, Target.SELF, 1, 250); }
		@Override protected void effect(Hero h, Integer c) {
			for (int i = 0; i < Dungeon.level.length(); i++) {
				if (Dungeon.level.discoverable[i]) Dungeon.level.mapped[i] = true;
			}
			revealSecrets(h, 999);
			Buff.prolong(h, MindVision.class, 30f);
			Talisman.Luck l = Buff.affect(h, Talisman.Luck.class, Talisman.Luck.DURATION);
			l.dodge = true;
			l.strike = true;
			Dungeon.observe();
		}
	}

	public static class EarthBook extends Treasure {
		{ spec(8, 71, Target.SELF, 1, 150); }
		@Override protected void effect(Hero h, Integer c) {
			Buff.prolong(h, EarthBody.class, 20f);
			fx(h).burst(EarthParticle.FACTORY, 10);
		}
	}

	public static class RedBall extends Treasure {
		{ spec(8, 72, Target.ENEMY, 1, 120); }
		@Override protected void effect(Hero h, Integer c) {
			Char t = Actor.findChar(c);
			if (big(t)) Buff.affect(t, Charm.class, 6f).object = h.id();
			else Buff.prolong(t, Amok.class, 15f);
			for (Char ch : foesInSight(h)) {
				if (ch != t && !big(ch)) Buff.prolong(ch, Amok.class, 8f);
			}
			Talisman.burst(c, Speck.factory(Speck.HEART), 8);
		}
	}

	public static class RiverMapTrue extends Treasure {
		{ spec(8, 73, Target.CELL, 1, 250); }
		@Override protected void effect(Hero h, Integer c) {
			for (Char ch : foesAround(h, c, 3)) {
				if (!big(ch)) {
					capture(ch, this);
				} else {
					ch.damage(share(ch, 0.15f, 0.15f), this);
					stun(ch, 4f, 4f);
				}
			}
			if (onScene()) GameScene.flash(0x4040C080);
		}
	}

	public static class SevenTreasureTree extends Treasure {
		{ spec(8, 74, Target.ENEMY, 2, 90); }
		@Override protected void effect(Hero h, Integer c) {
			Char ch = Actor.findChar(c);
			stripGood(ch);
			Buff.prolong(ch, Talisman.Sealed.class, 20f);
			ch.damage(dmg(h, 5f), this);
			Talisman.burst(c, Speck.factory(Speck.STAR), 10);
		}
	}

	public static class FiveColorLight extends Treasure {
		{ spec(8, 75, Target.CELL, 1, 200); }
		@Override protected void effect(Hero h, Integer c) {
			for (Char ch : foesAround(h, c, 2)) {
				if (!big(ch)) capture(ch, this);
				else ch.damage(share(ch, 0.2f, 0.2f), this);
			}
			Qi.get(h).refill();
			if (onScene()) GameScene.flash(0x40FFFFFF);
		}
	}

	public static class QiankunCauldron extends Treasure { { aid(8, 76, ALCHEMY); } }
	public static class CangjieBrush extends Treasure { { aid(8, 77, TALISMAN); } }
	public static class PrimalFurnace extends Treasure { { aid(8, 78, FORGE); } }
	public static class HeavenGoBoard extends Treasure { { aid(8, 79, FORMATION); } }

	// =================== 9. 대라선: 선천지보 ===================

	public static class TaijiDiagram extends Treasure {
		{ spec(9, 80, Target.SELF, 1, 250); }
		@Override protected void effect(Hero h, Integer c) {
			for (Buff b : h.buffs().toArray(new Buff[0])) {
				if (b.type == Buff.buffType.NEGATIVE && !(b instanceof com.shatteredpixel.shatteredpixeldungeon.xianxia.Tribulation)) b.detach();
			}
			heal(h, h.HT / 2);
			Buff.prolong(h, Invulnerability.class, 5f);
			for (Char ch : foesInSight(h)) stun(ch, 3f, 1.5f);
			if (onScene()) GameScene.flash(0x60FFFFFF);
		}
	}

	public static class PanguBanner extends Treasure {
		{ spec(9, 81, Target.CELL, 1, 150); }
		@Override protected boolean fits(Hero h, int cell) { return cell != h.pos; }
		@Override protected void effect(Hero h, Integer c) {
			for (Char ch : foesOnLine(h, c)) {
				Buff.detach(ch, Barrier.class);
				ch.damage(dmg(h, 6f) + share(ch, 0.25f, 0.1f), this);
			}
			if (onScene()) PixelScene.shake(5, 0.8f);
			Sample.INSTANCE.play(Assets.Sounds.BLAST);
		}
	}

	public static class ChaosBell extends Treasure {
		{ spec(9, 82, Target.SELF, 1, 300); }
		@Override protected void effect(Hero h, Integer c) {
			for (Char ch : foesInSight(h)) ch.damage(share(ch, 0.2f, 0.08f), this);
			timeStop(h, 5);
			Sample.INSTANCE.play(Assets.Sounds.CHARMS);
		}
	}

	public static class ZhuxianArray extends Treasure {
		{ spec(9, 83, Target.SELF, 1, 250); }
		@Override protected void effect(Hero h, Integer c) {
			lay(Formation.ZhuxianSword.class, h.pos, 4, 20, 8f * power(h));
			if (onScene()) GameScene.flash(0x80FF1010);
		}
	}

	/** works while worn: every art, meditation and spell */
	public static class JadeDisc extends Treasure {
		{ spec(9, 84, Target.PASSIVE, 0, 0); }
	}

	public static class BlackLotus extends Treasure {
		{ spec(9, 85, Target.SELF, 1, 200); }
		@Override protected void effect(Hero h, Integer c) {
			Buff.prolong(h, Invulnerability.class, 6f);
			for (Char ch : foesAround(h, h.pos, 1)) {
				ch.damage(share(ch, 0.1f, 0.04f), this);
				if (ch.isAlive() && !ch.isImmune(Burning.class)) Buff.affect(ch, Burning.class).reignite(ch, 10f);
			}
			fx(h).burst(ShadowParticle.UP, 12);
		}
	}

	public static class WujiCauldron extends Treasure { { aid(9, 86, ALCHEMY); } }
	public static class EdictSlip extends Treasure { { aid(9, 87, TALISMAN); } }
	public static class GenesisHammer extends Treasure { { aid(9, 88, FORGE); } }
	public static class ChaosDisk extends Treasure { { aid(9, 89, FORMATION); } }
}
