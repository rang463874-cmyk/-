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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ChampionEnemy;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.BlobEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Formation;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Qi;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.RealmSuppression;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Spell;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.SpiritRoot;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Technique;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.MonsterLoot;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Xianxia 0.14: the lower realm's monsters of the owner's design book (2.1 gimmick monsters, 2.2 growth monsters).
 * Names and lines are the owner's, the numbers Claude's. Mixed into the vanilla rotations by `addTo`.
 */
public class LowerMobs {

	// ===================== spawning =====================

	/** MobSpawner.getMobRotation (floors 1..26): the book's monsters join the floor's vanilla rotation */
	public static void addTo(int depth, ArrayList<Class<? extends Mob>> mobs) {
		Hero h = Dungeon.hero;
		if (h == null || !h.heroClass.isXianxia() || depth < 1 || depth > 26) return;
		if (depth <= 2) {
			mobs.add(Bandit.class);
		} else if (depth <= 5) {
			mobs.add(Bandit.class); mobs.add(Vine.class);
		} else if (depth <= 10) {
			mobs.add(SwordStraggler.class); mobs.add(QiFox.class); mobs.add(IronBear.class);
			if (depth <= 7) mobs.add(Vine.class);
		} else if (depth <= 15) {
			mobs.add(PillMutant.class); mobs.add(Hexer.class); mobs.add(IllusionCaster.class);
			if (depth <= 12) mobs.add(Random.Int(2) == 0 ? QiFox.class : IronBear.class);
		} else if (depth <= 20) {
			mobs.add(BloodShade.class); mobs.add(LeyGolem.class); mobs.add(ThunderJiao.class);
			if (depth <= 18) mobs.add(IllusionCaster.class);
		} else {
			mobs.add(DemonAvatar.class); mobs.add(AncientRemnant.class);
			if (depth <= 23) mobs.add(ThunderJiao.class);
		}
	}

	/** a possessed host died (Possessed.detach): its blood shade comes out as a ghost */
	static void freeGhost(Char host, int lvl) {
		Hero h = Dungeon.hero;
		if (Dungeon.level == null || h == null || !h.isAlive() || Dungeon.level.solid[host.pos]) return;
		ArrayList<Integer> free = new ArrayList<>();
		for (int d : PathFinder.NEIGHBOURS8) {
			int c = host.pos + d;
			if (Dungeon.level.passable[c] && Actor.findChar(c) == null) free.add(c);
		}
		if (free.isEmpty()) return;
		BloodGhost g = new BloodGhost(lvl);
		g.pos = Random.element(free);
		g.state = g.HUNTING;
		GameScene.add(g, 1f);
		g.aggro(h);
		if (g.sprite != null) g.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(BloodShade.class, "ghost"));
	}

	/** XianxiaHooks.onEnemyDeath: a lower monster leaves the book's drops */
	public static void onDeath(Mob mob, Hero h) {
		if (mob instanceof LowerMob && mob.EXP > 0) ((LowerMob) mob).rewards(RealmSuppression.diff(h, mob));
	}

	static void say(Char ch, int color, String key, Object... args) {
		if (ch.sprite != null && ch.sprite.visible) ch.sprite.showStatus(color, Messages.get(ch, key, args));
	}

	static boolean foeOf(Char me, Char ch) {
		return ch != null && ch != me && ch.isAlive() && ch.alignment != me.alignment;
	}

	static void hurt(Char me, Char ch, int dmg) {
		ch.damage(Math.max(0, dmg), me);
		if (ch == Dungeon.hero && !ch.isAlive()) {
			Dungeon.fail(me);
			GLog.n(Messages.get(UpperMob.class, "bolt_kill", me.name()));
		}
	}

	// ===================== telegraphed line strike =====================

	/** charges one turn along a marked line, then strikes everything left on it */
	public static abstract class Charger extends LowerMob {

		protected int[] pending;
		protected int cd = 2;

		protected abstract int reach();
		protected int minDist() { return 1; }
		protected int strikeCd() { return 5; }
		protected float strikeMult() { return 1.3f; }
		protected void onStrike(Char ch) { }
		protected void strikeFx(int from, int to) { }

		protected int[] lineTo(Char enemy) {
			Ballistica b = new Ballistica(pos, enemy.pos, Ballistica.STOP_SOLID);
			ArrayList<Integer> cells = new ArrayList<>();
			for (int i = 1; i < b.path.size() && i <= b.dist && cells.size() < reach(); i++) {
				int c = b.path.get(i);
				if (Dungeon.level.solid[c]) break;
				cells.add(c);
			}
			if (!cells.contains(enemy.pos)) return null;
			int[] out = new int[cells.size()];
			for (int i = 0; i < out.length; i++) out[i] = cells.get(i);
			return out;
		}

		protected boolean ready(Char enemy) {
			if (cd > 0 || enemy == null || paralysed > 0) return false;
			int d = Dungeon.level.distance(pos, enemy.pos);
			return d >= minDist() && d <= reach() && lineTo(enemy) != null;
		}

		@Override
		protected boolean act() {
			if (pending != null) {
				if (paralysed > 0) {
					pending = null;
				} else {
					release();
					spend(attackDelay());
					return true;
				}
			}
			if (cd > 0) cd--;
			return super.act();
		}

		private void release() {
			int[] cells = pending;
			pending = null;
			strikeFx(pos, cells[cells.length - 1]);
			for (int c : cells) {
				Char ch = Actor.findChar(c);
				if (!foeOf(this, ch)) continue;
				hurt(this, ch, Math.round(damageRoll() * strikeMult()) - ch.drRoll());
				if (ch.isAlive()) onStrike(ch);
			}
		}

		@Override
		protected boolean canAttack(Char enemy) {
			return super.canAttack(enemy) || ready(enemy);
		}

		@Override
		protected boolean doAttack(Char enemy) {
			if (ready(enemy) && (!Dungeon.level.adjacent(pos, enemy.pos) || Random.Int(2) == 0)) {
				pending = lineTo(enemy);
				cd = strikeCd();
				for (int c : pending) mark(c);
				if (sprite != null) sprite.turnTo(pos, enemy.pos);
				say(this, CharSprite.WARNING, "charge");
				spend(attackDelay());
				return true;
			}
			return super.doAttack(enemy);
		}

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put("cd", cd);
			if (pending != null) bundle.put("pending", pending);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			cd = bundle.getInt("cd");
			pending = bundle.contains("pending") ? bundle.getIntArray("pending") : null;
		}
	}

	// ===================== 2.2 growth monsters =====================

	/** 산적 수련생: a one-turn charge, then a thrust three tiles forward */
	public static class Bandit extends Charger {
		{ spriteClass = NpcSprites.Bandit.class; }
		@Override public int tintColor() { return 0x8a5a2b; }
		@Override protected int reach() { return 3; }
		@Override protected float hpFactor() { return 0.95f; }
		@Override public void rewards(int diff) {
			MonsterLoot.drop(this, diff, MonsterLoot.BloodGrass.class, MonsterLoot.QiBloodPill.class, MonsterLoot.SwordShard.class);
		}
	}

	/** 목령 덩굴괴: rooted, binds anything within two tiles, weak to fire and metal */
	public static class Vine extends LowerMob {
		{
			spriteClass = NpcSprites.Vine.class;
			properties.add(Char.Property.IMMOVABLE);
		}
		private int bindCd = 1;
		@Override public int tintColor() { return 0x3f8f3a; }
		@Override protected float hpFactor() { return 1.3f; }
		@Override protected float defFactor() { return 0.4f; }
		@Override protected boolean getCloser(int target) { return false; }
		@Override protected boolean getFurther(int target) { return false; }

		@Override
		protected boolean act() {
			if (bindCd > 0) bindCd--;
			if (bindCd <= 0 && paralysed <= 0 && enemy != null && enemy.isAlive() && fieldOfView != null && fieldOfView[enemy.pos]
					&& Dungeon.level.distance(pos, enemy.pos) <= 2 && enemy.buff(Roots.class) == null) {
				bindCd = 4;
				Buff.prolong(enemy, Roots.class, 2f);
				hurt(this, enemy, Random.NormalIntRange(1, baseMin()));
				say(this, CharSprite.WARNING, "bind");
				spend(TICK);
				return true;
			}
			return super.act();
		}

		@Override
		public void damage(int dmg, Object src) {
			if (src instanceof Burning || src instanceof Fire || src instanceof Spell && (((Spell) src).element == SpiritRoot.Element.FIRE
					|| ((Spell) src).element == SpiritRoot.Element.METAL)) {
				dmg = Math.round(dmg * 1.6f);
			} else if (src == Dungeon.hero && !(Dungeon.hero.belongings.attackingWeapon() instanceof MissileWeapon)) {
				dmg = Math.round(dmg * 1.25f); //blades: metal
			}
			super.damage(dmg, src);
		}

		@Override public void rewards(int diff) {
			MonsterLoot.drop(this, diff, MonsterLoot.HeartSap.class, MonsterLoot.GreenwoodAntidote.class, MonsterLoot.SpiritRattan.class);
		}

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("bind", bindCd); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); bindCd = b.getInt("bind"); }
	}

	/** 식기 요호: steals qi to heal and runs; a hero far above it takes the qi instead */
	public static class QiFox extends LowerMob {
		{
			spriteClass = NpcSprites.QiFox.class;
			baseSpeed = 1.25f;
		}
		private int flee = 0;
		@Override public int tintColor() { return 0xe08a2a; }
		@Override public float tintScale() { return 1.25f; }
		@Override protected float hpFactor() { return 0.8f; }
		@Override protected float defFactor() { return 1.3f; }

		@Override
		protected boolean act() {
			if (flee > 0 && --flee == 0 && state == FLEEING) state = HUNTING;
			return super.act();
		}

		@Override
		public int attackProc(Char enemy, int damage) {
			damage = super.attackProc(enemy, damage);
			if (enemy instanceof Hero && ((Hero) enemy).heroClass.isXianxia()) {
				Hero h = (Hero) enemy;
				Qi q = Qi.get(h);
				int amount = 2 + realm() * 2;
				if (RealmSuppression.diff(h, this) >= 2) {
					if (q != null) q.gain(amount);
					say(this, CharSprite.NEUTRAL, "reverse");
				} else if (q != null) {
					float took = q.drain(amount);
					if (took > 0) {
						HP = Math.min(HT, HP + Math.round(took * 3));
						say(this, CharSprite.POSITIVE, "steal");
						flee = 3;
						state = FLEEING;
					}
				}
			}
			return damage;
		}

		@Override public void rewards(int diff) {
			MonsterLoot.drop(this, diff, MonsterLoot.FoxTailPowder.class, MonsterLoot.SpiritQiPill.class, MonsterLoot.FoxPearl.class);
		}

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("flee", flee); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); flee = b.getInt("flee"); }
	}

	/** 철갑 웅괴: heavy armour (halved by a hero two realms up); roars once at half health */
	public static class IronBear extends LowerMob {
		{ spriteClass = NpcSprites.IronBear.class; }
		private boolean roared = false;
		@Override public int tintColor() { return 0x4a4f58; }
		@Override public float tintScale() { return 1.1f; }
		@Override protected float hpFactor() { return 1.4f; }
		@Override protected float armorFactor() { return 2.6f; }
		@Override protected float defFactor() { return 0.7f; }
		@Override public float attackDelay() { return super.attackDelay() * 1.2f; }

		@Override
		public int drRoll() {
			int dr = super.drRoll();
			Hero h = Dungeon.hero;
			if (h != null && h.heroClass.isXianxia() && RealmSuppression.diff(h, this) >= 2) dr /= 2;
			return dr;
		}

		@Override
		public void damage(int dmg, Object src) {
			super.damage(dmg, src);
			if (!roared && isAlive() && HP <= HT / 2) {
				roared = true;
				say(this, CharSprite.WARNING, "roar");
				com.watabou.noosa.audio.Sample.INSTANCE.play(com.shatteredpixel.shatteredpixeldungeon.Assets.Sounds.CHALLENGE);
				for (int d : PathFinder.NEIGHBOURS8) {
					Char ch = Actor.findChar(pos + d);
					if (!foeOf(this, ch) || ch.properties().contains(Char.Property.IMMOVABLE)) continue;
					Ballistica traj = new Ballistica(ch.pos, ch.pos + d, Ballistica.MAGIC_BOLT);
					WandOfBlastWave.throwChar(ch, traj, 2, true, true, this);
				}
			}
		}

		@Override public void rewards(int diff) {
			MonsterLoot.drop(this, diff, MonsterLoot.IronMarrow.class, MonsterLoot.TemperPill.class, MonsterLoot.IronPlate.class);
		}

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("roared", roared); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); roared = b.getBoolean("roared"); }
	}

	/** 환영 술사: ranged bolts and one or two clones; clones melt under area attacks or a hero two realms up */
	public static class IllusionCaster extends LowerMob {
		{ spriteClass = NpcSprites.IllusionCaster.class; }
		private int cloneCd = 2;
		@Override public int tintColor() { return 0xb07ad8; }
		@Override protected float hpFactor() { return 0.8f; }
		@Override protected float dmgFactor() { return 0.85f; }

		int clones() {
			int n = 0;
			for (Mob m : Dungeon.level.mobs) if (m instanceof Clone && m.isAlive() && ((Clone) m).master == id()) n++;
			return n;
		}

		void dispel() {
			for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
				if (m instanceof Clone && ((Clone) m).master == id() && m.isAlive()) m.die(null);
			}
		}

		@Override
		protected boolean act() {
			if (cloneCd > 0) cloneCd--;
			if (cloneCd <= 0 && state == HUNTING && paralysed <= 0 && enemy != null && fieldOfView != null && fieldOfView[enemy.pos] && clones() == 0) {
				ArrayList<Integer> cells = new ArrayList<>();
				for (int d : PathFinder.NEIGHBOURS8) if (Dungeon.level.passable[pos + d] && Actor.findChar(pos + d) == null) cells.add(pos + d);
				if (!cells.isEmpty()) {
					cloneCd = 12;
					int n = Math.min(cells.size(), Random.IntRange(1, 2));
					Random.shuffle(cells);
					for (int i = 0; i < n; i++) {
						Clone c = new Clone();
						c.master = id();
						c.level = level;
						c.applyStats(true);
						c.HT = c.HP = Math.max(1, HT / 4);
						c.pos = cells.get(i);
						c.state = c.HUNTING;
						GameScene.add(c, 1f);
						c.aggro(enemy);
					}
					say(this, CharSprite.WARNING, "clone");
					spend(TICK);
					return true;
				}
			}
			return super.act();
		}

		@Override protected boolean canAttack(Char enemy) { return super.canAttack(enemy) || hasClearShot(enemy); }
		@Override protected boolean doAttack(Char enemy) {
			if (Dungeon.level.adjacent(pos, enemy.pos) && Random.Int(2) == 0) {
				int old = pos;
				if (getFurther(enemy.pos)) { spend(1 / speed()); return moveSprite(old, pos); }
			}
			if (!hasClearShot(enemy)) return super.doAttack(enemy);
			return castBolt(enemy, MagicMissile.SHADOW);
		}

		@Override
		public void damage(int dmg, Object src) {
			super.damage(dmg, src);
			Hero h = Dungeon.hero;
			if (h != null && RealmSuppression.fromHero(src) && RealmSuppression.diff(h, this) >= 2 && clones() > 0) {
				dispel();
				say(this, CharSprite.NEUTRAL, "dispel");
			}
		}

		@Override
		public void die(Object cause) {
			dispel();
			super.die(cause);
		}

		@Override public void rewards(int diff) {
			MonsterLoot.drop(this, diff, MonsterLoot.DreamHerb.class, MonsterLoot.ClearSoulPill.class, MonsterLoot.PhantomCrystal.class);
		}

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("clone_cd", cloneCd); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); cloneCd = b.getInt("clone_cd"); }
	}

	/** the illusion caster's clone: frail, x3 damage from anything but plain blows */
	public static class Clone extends LowerMob {
		{ spriteClass = NpcSprites.IllusionCopy.class; }
		public int master = -1;
		public Clone() { super(); noRewards(); }
		@Override public int tintColor() { return 0xd8b0ff; }
		@Override public float tintStrength() { return 0.7f; }
		@Override protected float dmgFactor() { return 0.5f; }

		@Override
		protected boolean act() {
			Actor m = Actor.findById(master);
			if (!(m instanceof Char) || !((Char) m).isAlive()) { die(null); return true; }
			return super.act();
		}

		@Override
		public void damage(int dmg, Object src) {
			Hero h = Dungeon.hero;
			if (h != null && RealmSuppression.fromHero(src) && RealmSuppression.diff(h, this) >= 2) dmg = HP + shielding();
			else if (src != Dungeon.hero) dmg *= 3;
			super.damage(dmg, src);
		}

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("master", master); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); master = b.getInt("master"); noRewards(); }
	}

	// ===================== 2.1 gimmick monsters =====================

	/** 검수 패잔병: from three to five tiles, a one-turn charge and a flying sword that leaves bleeding; nimble up close */
	public static class SwordStraggler extends Charger {
		{ spriteClass = NpcSprites.SwordStraggler.class; }
		@Override public int tintColor() { return 0x9fc4e8; }
		@Override protected int reach() { return 5; }
		@Override protected int minDist() { return 3; }
		@Override protected int strikeCd() { return 4; }
		@Override protected float strikeMult() { return 1.2f; }
		@Override protected void onStrike(Char ch) { Buff.affect(ch, Bleeding.class).set(Math.max(2, baseMin())); }
		@Override protected void strikeFx(int from, int to) {
			if (sprite != null && sprite.parent != null && sprite.visible) MagicMissile.boltFromChar(sprite.parent, MagicMissile.MAGIC_MISSILE, sprite, to, () -> { });
		}
		@Override
		public int defenseSkill(Char enemy) {
			int d = super.defenseSkill(enemy);
			return enemy != null && Dungeon.level.adjacent(pos, enemy.pos) ? Math.round(d * 1.5f) : d;
		}
	}

	/** 혈영마: possesses a nearby monster (+50% health, +30% damage); the host's death frees a qi-draining ghost */
	public static class BloodShade extends LowerMob {
		{
			spriteClass = NpcSprites.BloodShade.class;
			properties.add(Char.Property.UNDEAD);
			flying = true;
		}
		private boolean tried = false;
		@Override public int tintColor() { return 0xc0202a; }
		@Override protected float hpFactor() { return 0.7f; }
		@Override protected float defFactor() { return 1.3f; }

		@Override
		protected boolean act() {
			if (!tried && fieldOfView != null && paralysed <= 0 && (state == HUNTING || state == WANDERING)) {
				Mob host = null;
				int best = Integer.MAX_VALUE;
				for (Mob m : Dungeon.level.mobs) {
					if (m == this || !m.isAlive() || m.alignment != Char.Alignment.ENEMY || m instanceof BloodShade || m instanceof BloodGhost
							|| m instanceof Clone || m instanceof LeyFlag || m.buff(Possessed.class) != null
							|| Char.hasProp(m, Char.Property.BOSS) || Char.hasProp(m, Char.Property.MINIBOSS)
							|| Char.hasProp(m, Char.Property.IMMOVABLE)) continue;
					int d = Dungeon.level.distance(pos, m.pos);
					if (d <= 5 && fieldOfView[m.pos] && d < best) { best = d; host = m; }
				}
				if (host != null) {
					tried = true;
					Possessed p = Buff.affect(host, Possessed.class);
					p.level = level;
					p.boost(host);
					if (host.sprite != null && host.sprite.visible) host.sprite.showStatus(CharSprite.NEGATIVE, Messages.get(this, "possess"));
					if (sprite != null) sprite.killAndErase();
					destroy();
					return true;
				}
			}
			return super.act();
		}

		@Override
		public int attackProc(Char enemy, int damage) {
			damage = super.attackProc(enemy, damage);
			if (enemy instanceof Hero && Qi.get((Hero) enemy) != null) Qi.get((Hero) enemy).drain(1 + realm());
			return damage;
		}

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("tried", tried); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); tried = b.getBoolean("tried"); }
	}

	/** the blood shade inside a host */
	public static class Possessed extends ChampionEnemy {
		{ color = 0xC0202A; rays = 4; }
		public int level = 1;
		private boolean boosted = false;
		void boost(Char host) {
			if (boosted) return;
			boosted = true;
			int add = host.HT / 2;
			host.HT += add;
			host.HP += add;
		}
		@Override public float meleeDamageFactor() { return 1.3f; }
		@Override public void detach() {
			Char host = target;
			super.detach();
			//buffs are detached when a dead char leaves the actors (Char.destroy sets HP 0 first)
			if (host != null && host.HP <= 0 && host.alignment == Char.Alignment.ENEMY) freeGhost(host, level);
		}
		@Override public void fx(boolean on) {
			if (target.sprite == null) return;
			super.fx(on);
		}
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("level", level); b.put("boosted", boosted); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); level = Math.max(1, b.getInt("level")); boosted = b.getBoolean("boosted"); }
	}

	/** what comes out of a possessed host: drains qi and brings two turns of heart demon on a hit, then fades */
	public static class BloodGhost extends LowerMob {
		{
			spriteClass = NpcSprites.BloodGhost.class;
			properties.add(Char.Property.UNDEAD);
			flying = true;
			baseSpeed = 1.5f;
		}
		private int life = 15;
		public BloodGhost() { super(); noRewards(); }
		BloodGhost(int lvl) { this(); level = lvl; applyStats(true); HT = HP = Math.max(4, HT / 3); noRewards(); }
		@Override public int tintColor() { return 0xff4050; }
		@Override public float tintStrength() { return 0.7f; }
		@Override protected float dmgFactor() { return 0.6f; }

		@Override
		protected boolean act() {
			if (--life <= 0) { die(null); return true; }
			return super.act();
		}

		@Override
		public int attackProc(Char enemy, int damage) {
			damage = super.attackProc(enemy, damage);
			if (enemy instanceof Hero) {
				Qi q = Qi.get((Hero) enemy);
				if (q != null) q.drain(4 + 3 * realm());
				HeartDemonDaze.apply(enemy, 2f);
				life = Math.min(life, 1);
			}
			return damage;
		}

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("life", life); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); life = b.getInt("life"); noRewards(); }
	}

	/** 지맥 석괴: takes 70% less damage while the qi flags it plants in its room stand */
	public static class LeyGolem extends LowerMob {
		{ spriteClass = NpcSprites.LeyGolem.class; }
		private boolean planted = false;
		@Override public int tintColor() { return 0x8a6a3a; }
		@Override protected float hpFactor() { return 1.5f; }
		@Override protected float defFactor() { return 0.5f; }
		@Override protected float armorFactor() { return 1.5f; }
		@Override public float attackDelay() { return super.attackDelay() * 1.3f; }

		public boolean anchored() {
			for (Mob m : Dungeon.level.mobs) if (m instanceof LeyFlag && m.isAlive() && ((LeyFlag) m).golem == id()) return true;
			return false;
		}

		@Override
		protected boolean act() {
			if (!planted) {
				planted = true;
				ArrayList<Integer> cells = new ArrayList<>();
				for (int c = 0; c < Dungeon.level.length(); c++) {
					int d = Dungeon.level.distance(pos, c);
					if (d >= 2 && d <= 4 && Dungeon.level.passable[c] && !Dungeon.level.avoid[c] && Actor.findChar(c) == null
							&& Dungeon.level.map[c] != com.shatteredpixel.shatteredpixeldungeon.levels.Terrain.DOOR) cells.add(c);
				}
				Random.shuffle(cells);
				for (int i = 0; i < Math.min(2, cells.size()); i++) {
					LeyFlag f = new LeyFlag();
					f.golem = id();
					f.pos = cells.get(i);
					GameScene.add(f);
				}
			}
			return super.act();
		}

		@Override
		public void damage(int dmg, Object src) {
			if (dmg > 0 && anchored()) {
				dmg = Math.max(1, Math.round(dmg * 0.3f));
				if (sprite != null && sprite.visible && Random.Int(3) == 0) sprite.showStatus(CharSprite.NEUTRAL, Messages.get(this, "anchored"));
			}
			super.damage(dmg, src);
		}

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("planted", planted); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); planted = b.getBoolean("planted"); }
	}

	/** 진기 깃발: the ley golem's anchor; does nothing but stand */
	public static class LeyFlag extends LowerMob {
		{
			spriteClass = NpcSprites.LeyFlag.class;
			properties.add(Char.Property.IMMOVABLE);
			properties.add(Char.Property.INORGANIC);
			state = PASSIVE;
		}
		public int golem = -1;
		public LeyFlag() { super(); noRewards(); HT = HP = 4 + 2 * level; defenseSkill = 0; }
		@Override public int tintColor() { return 0xe0c060; }
		@Override public float tintScale() { return 0.6f; }
		@Override protected boolean getCloser(int target) { return false; }
		@Override protected boolean getFurther(int target) { return false; }
		@Override public int drRoll() { return 0; }
		@Override protected boolean act() {
			Actor g = Actor.findById(golem);
			if (!(g instanceof Char) || !((Char) g).isAlive()) { die(null); return true; }
			spend(TICK);
			return true;
		}
		@Override public void beckon(int cell) { }
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("golem", golem); }
		@Override public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b); golem = b.getInt("golem"); noRewards(); defenseSkill = 0;
		}
	}

	/** 단독 변이체: grows faster and harder with every wound; at a fifth of its health it flashes two turns and bursts */
	public static class PillMutant extends LowerMob {
		{ spriteClass = NpcSprites.PillMutant.class; }
		private int stacks = 0;
		private int fuse = -1;
		@Override public int tintColor() { return 0x7ad040; }
		@Override protected float hpFactor() { return 1.1f; }
		@Override public float speed() { return super.speed() * (1f + 0.08f * stacks); }
		@Override public int damageRoll() { return Math.round(super.damageRoll() * (1f + 0.1f * stacks)); }

		private void markArea() {
			mark(pos);
			for (int d : PathFinder.NEIGHBOURS8) mark(pos + d);
		}

		@Override
		protected boolean act() {
			if (fuse >= 0) {
				if (fuse == 0) { burst(); return true; }
				fuse--;
				markArea();
				if (sprite != null) sprite.flash();
				spend(TICK);
				return true;
			}
			return super.act();
		}

		private void burst() {
			int dmg = Math.round(damageRoll() * 1.6f);
			for (int d : PathFinder.NEIGHBOURS8) {
				Char ch = Actor.findChar(pos + d);
				if (ch != null && ch.isAlive()) hurt(this, ch, dmg - ch.drRoll());
			}
			GameScene.add(Blob.seed(pos, 120 + 10 * level, ToxicGas.class));
			if (sprite != null && sprite.visible) com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter.center(pos).burst(
					com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle.FACTORY, 20);
			die(this);
		}

		@Override
		public void damage(int dmg, Object src) {
			super.damage(dmg, src);
			if (!isAlive()) return;
			if (dmg > 0 && stacks < 6) stacks++;
			if (fuse < 0 && HP <= HT / 5) {
				fuse = 2;
				markArea();
				say(this, CharSprite.WARNING, "fuse");
			}
		}

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("stacks", stacks); b.put("fuse", fuse); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); stacks = b.getInt("stacks"); fuse = b.contains("fuse") ? b.getInt("fuse") : -1; }
	}

	/** 백골도인: binds a curse doll to the hero (30% of the damage it takes comes back); broken by a clear-soul pill or leaving its sight */
	public static class Hexer extends LowerMob {
		{
			spriteClass = NpcSprites.Hexer.class;
			properties.add(Char.Property.UNDEAD);
		}
		private int dollCd = 1;
		@Override public int tintColor() { return 0xe8e0c8; }
		@Override protected float hpFactor() { return 0.85f; }

		@Override protected boolean canAttack(Char enemy) { return super.canAttack(enemy) || hasClearShot(enemy); }
		@Override protected boolean doAttack(Char enemy) {
			if (dollCd > 0) dollCd--;
			if (dollCd <= 0 && enemy instanceof Hero && hasClearShot(enemy) && enemy.buff(CurseDoll.class) == null) {
				dollCd = 8;
				CurseDoll d = Buff.affect(enemy, CurseDoll.class);
				d.caster = id();
				say(this, CharSprite.WARNING, "doll");
				GLog.w(Messages.get(this, "doll_bound"));
				spend(attackDelay());
				return true;
			}
			if (Dungeon.level.adjacent(pos, enemy.pos) && Random.Int(2) == 0) {
				int old = pos;
				if (getFurther(enemy.pos)) { spend(1 / speed()); return moveSprite(old, pos); }
			}
			if (!hasClearShot(enemy)) return super.doAttack(enemy);
			return castBolt(enemy, MagicMissile.SHADOW);
		}

		@Override
		public void damage(int dmg, Object src) {
			int before = HP + shielding();
			super.damage(dmg, src);
			int dealt = before - Math.max(0, HP) - shielding();
			Hero h = Dungeon.hero;
			if (dealt > 0 && h != null && h.isAlive()) {
				CurseDoll d = h.buff(CurseDoll.class);
				if (d != null && d.caster == id()) {
					h.damage(Math.max(1, Math.round(dealt * 0.3f)), d);
					if (!h.isAlive()) {
						Dungeon.fail(this);
						GLog.n(Messages.get(this, "doll_kill"));
					}
				}
			}
		}

		//0.24: its shadow bolts eat a year of life
		@Override protected void onBoltHit(Char target) {
			super.onBoltHit(target);
			if (target == Dungeon.hero && target.isAlive()) com.shatteredpixel.shatteredpixeldungeon.xianxia.Lifespan.burn(Dungeon.hero, 1f);
		}

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("doll_cd", dollCd); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); dollCd = b.getInt("doll_cd"); }
	}

	/** 저주 인형 */
	public static class CurseDoll extends Buff {
		{ type = buffType.NEGATIVE; announced = true; }
		public int caster = -1;
		@Override
		public boolean act() {
			Actor c = Actor.findById(caster);
			if (!(c instanceof Char) || !((Char) c).isAlive() || Dungeon.level == null || !Dungeon.level.heroFOV[((Char) c).pos]) {
				GLog.p(Messages.get(this, "broken"));
				detach();
				return true;
			}
			spend(TICK);
			return true;
		}
		@Override public int icon() { return BuffIndicator.HEX; }
		@Override public void tintIcon(Image icon) { icon.hardlight(0xC8B080); }
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("caster", caster); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); caster = b.getInt("caster"); }
	}

	/** 심마: a brief heart demon (confusion) */
	public static class HeartDemonDaze extends FlavourBuff {
		{ type = buffType.NEGATIVE; announced = true; }
		public static void apply(Char ch, float turns) {
			Buff.prolong(ch, HeartDemonDaze.class, turns);
			Buff.prolong(ch, Vertigo.class, turns);
		}
		@Override public int icon() { return BuffIndicator.VERTIGO; }
		@Override public void tintIcon(Image icon) { icon.hardlight(0xFF3050); }
		@Override public float iconFadePercent() { return Math.max(0, (2f - visualcooldown()) / 2f); }
		@Override public void detach() {
			super.detach();
			Buff.detach(target, Vertigo.class);
		}
	}

	/** 뇌전교: twice as fast on water; every other turn marks the hero's tile and its cross for lightning (paralysis on water) */
	public static class ThunderJiao extends LowerMob {
		{ spriteClass = NpcSprites.ThunderJiao.class; }
		private int[] pending;
		private int boltCd = 2;
		@Override public int tintColor() { return 0x4aa0ff; }
		@Override public float tintScale() { return 1.3f; }
		@Override protected float hpFactor() { return 1.1f; }
		@Override public float speed() {
			return Dungeon.level != null && Dungeon.level.water[pos] ? super.speed() * 2f : super.speed();
		}

		@Override
		protected boolean act() {
			if (pending != null) {
				int[] cells = pending;
				pending = null;
				if (paralysed <= 0) {
					for (int c : cells) {
						if (Dungeon.level.heroFOV[c] && sprite != null && sprite.parent != null) com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter.center(c).burst(
								com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle.FACTORY, 6);
						Char ch = Actor.findChar(c);
						if (!foeOf(this, ch)) continue;
						hurt(this, ch, Math.round(damageRoll() * 1.2f) - ch.drRoll() / 2);
						if (ch.isAlive() && Dungeon.level.water[ch.pos]) Buff.prolong(ch, Paralysis.class, 1f);
					}
					if (Dungeon.level.heroFOV[pos]) com.watabou.noosa.audio.Sample.INSTANCE.play(com.shatteredpixel.shatteredpixeldungeon.Assets.Sounds.LIGHTNING);
					spend(TICK);
					return true;
				}
			}
			if (boltCd > 0) boltCd--;
			if (boltCd <= 0 && state == HUNTING && paralysed <= 0 && enemy != null && enemy.isAlive() && fieldOfView != null
					&& fieldOfView[enemy.pos] && Dungeon.level.distance(pos, enemy.pos) <= 6) {
				boltCd = 2;
				ArrayList<Integer> cells = new ArrayList<>();
				cells.add(enemy.pos);
				for (int d : PathFinder.NEIGHBOURS4) if (!Dungeon.level.solid[enemy.pos + d]) cells.add(enemy.pos + d);
				pending = new int[cells.size()];
				for (int i = 0; i < pending.length; i++) { pending[i] = cells.get(i); mark(pending[i]); }
				say(this, CharSprite.WARNING, "thunder");
				spend(TICK);
				return true;
			}
			return super.act();
		}

		@Override
		public void storeInBundle(Bundle b) {
			super.storeInBundle(b);
			b.put("bolt_cd", boltCd);
			if (pending != null) b.put("pending", pending);
		}
		@Override
		public void restoreFromBundle(Bundle b) {
			super.restoreFromBundle(b);
			boltCd = b.getInt("bolt_cd");
			pending = b.contains("pending") ? b.getIntArray("pending") : null;
		}
	}

	/** 천마의 화신: on its next turn resists 90% of whatever kind of attack (melee, ranged, arts) the hero just used */
	public static class DemonAvatar extends LowerMob {
		{
			spriteClass = NpcSprites.DemonAvatar.class;
			properties.add(Char.Property.DEMONIC);
		}
		public static final int NONE = 0, MELEE = 1, RANGED = 2, ARTS = 3;
		private int seen = NONE, adapted = NONE;
		@Override public int tintColor() { return 0x401020; }
		@Override public float tintStrength() { return 0.6f; }
		@Override protected float hpFactor() { return 1.2f; }
		@Override protected float dmgFactor() { return 1.15f; }

		static int kindOf(Object src) {
			Hero h = Dungeon.hero;
			if (h == null) return NONE;
			if (src == h) return h.belongings.attackingWeapon() instanceof MissileWeapon ? RANGED : MELEE;
			if (src instanceof MissileWeapon) return RANGED;
			if (src instanceof Item || src instanceof Spell || src instanceof Technique || src instanceof Formation.Field) return ARTS;
			return NONE;
		}

		@Override
		protected boolean act() {
			if (seen != adapted) {
				adapted = seen;
				if (adapted != NONE) say(this, CharSprite.NEUTRAL, "adapt_" + adapted);
			}
			seen = NONE;
			return super.act();
		}

		@Override
		public void damage(int dmg, Object src) {
			int k = kindOf(src);
			if (k != NONE) {
				if (k == adapted) {
					dmg = Math.round(dmg * 0.1f);
					if (sprite != null && sprite.visible) sprite.showStatus(CharSprite.NEUTRAL, Messages.get(this, "resist"));
				}
				seen = k;
			}
			super.damage(dmg, src);
		}

		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("seen", seen); b.put("adapted", adapted); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); seen = b.getInt("seen"); adapted = b.getInt("adapted"); }
	}

	/** 태고 고신의 잔재: the tiles it leaves become a void that stops health and qi from returning */
	public static class AncientRemnant extends LowerMob {
		{
			spriteClass = NpcSprites.AncientRemnant.class;
			properties.add(Char.Property.INORGANIC);
		}
		@Override public int tintColor() { return 0x50306a; }
		@Override public float tintStrength() { return 0.65f; }
		@Override public float tintScale() { return 1.1f; }
		@Override protected float hpFactor() { return 1.6f; }
		@Override protected float defFactor() { return 0.8f; }
		@Override public float speed() { return super.speed() * 0.8f; }

		@Override
		public void move(int step, boolean travelling) {
			int old = pos;
			super.move(step, travelling);
			if (old != pos && Dungeon.level != null && !Dungeon.level.solid[old]) GameScene.add(Blob.seed(old, 25, VoidZone.class));
		}
	}

	/** the remnant's void */
	public static class VoidZone extends Blob {
		@Override
		protected void evolve() {
			int w = Dungeon.level.width();
			for (int i = area.left; i < area.right; i++) {
				for (int j = area.top; j < area.bottom; j++) {
					int cell = i + j * w;
					if (cur[cell] > 0) {
						off[cell] = cur[cell] - 1;
						volume += off[cell];
						Char ch = Actor.findChar(cell);
						if (ch instanceof Hero) {
							Buff.prolong(ch, VoidTouched.class, 1f);
							Buff.affect(ch, VoidSickness.class);
						}
					} else {
						off[cell] = 0;
					}
				}
			}
		}
		@Override public void use(BlobEmitter emitter) {
			super.use(emitter);
			emitter.pour(ShadowParticle.UP, 0.25f);
		}
		@Override public String tileDesc() { return Messages.get(this, "desc"); }
	}

	/** standing in the void: no health or qi comes back (Regeneration.regenOn, Qi.act) */
	public static class VoidTouched extends FlavourBuff {
		{ type = buffType.NEGATIVE; }
		public static boolean on(Char ch) { return ch != null && ch.buff(VoidTouched.class) != null; }
		@Override public int icon() { return BuffIndicator.CORRUPT; }
		@Override public void tintIcon(Image icon) { icon.hardlight(0x6030A0); }
	}

	/** lingering in the void: past three turns the body thins (-5% max health a turn, up to -30%), slowly undone outside */
	public static class VoidSickness extends Buff {
		{ type = buffType.NEGATIVE; }
		private int inside = 0, stacks = 0, outside = 0;

		public static float mult(Hero h) {
			VoidSickness s = h.buff(VoidSickness.class);
			return s == null ? 1f : 1f - 0.05f * s.stacks;
		}

		@Override
		public boolean act() {
			int old = stacks;
			if (VoidTouched.on(target)) {
				outside = 0;
				if (++inside > 3 && stacks < 6) stacks++;
			} else {
				inside = 0;
				if (++outside >= 8) { outside = 0; stacks--; }
				if (stacks <= 0) { stacks = 0; refresh(); detach(); return true; }
			}
			if (old != stacks) refresh();
			spend(TICK);
			return true;
		}

		private void refresh() {
			if (target instanceof Hero) ((Hero) target).updateHT(false);
		}

		@Override public int icon() { return stacks > 0 ? BuffIndicator.WEAKNESS : BuffIndicator.NONE; }
		@Override public void tintIcon(Image icon) { icon.hardlight(0x6030A0); }
		@Override public String desc() { return Messages.get(this, "desc", 5 * stacks); }
		@Override public void storeInBundle(Bundle b) { super.storeInBundle(b); b.put("inside", inside); b.put("stacks", stacks); b.put("outside", outside); }
		@Override public void restoreFromBundle(Bundle b) { super.restoreFromBundle(b); inside = b.getInt("inside"); stacks = b.getInt("stacks"); outside = b.getInt("outside"); }
	}
}
