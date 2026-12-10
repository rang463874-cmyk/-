/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Blob;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Haste;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.SpiritSummon;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * Xianxia 0.19 (owner, Dec 9 2026): every art gives a special effect at each rank it reaches (rank 1 = foundation
 * .. rank 8 = daluo), on top of the old per-power numbers. The effects live here, read from the art hooks in
 * XianxiaHooks, Spell, DaoBook, Talisman, FormationDisk, Elixir and Mob. Lines: xianxia.artperks.<art>_<rank>.
 */
public class ArtPerks {

	public static final int RANKS = Art.MAX_RANK; //8

	public static boolean has(Hero h, Art a, int rank) {
		if (h == null || !h.heroClass.isXianxia()) return false;
		ArtsBook b = h.buff(ArtsBook.class);
		return b != null && b.rank(a) >= rank;
	}

	public static String line(Art a, int rank) {
		return Messages.get(ArtPerks.class, a.name().toLowerCase() + "_" + rank);
	}

	/** the art window's list: unlocked lines plain, locked ones marked */
	public static String list(Hero h, Art a) {
		StringBuilder sb = new StringBuilder(Messages.get(ArtPerks.class, "header"));
		for (int r = 1; r <= RANKS; r++) {
			sb.append("\n_").append(Art.rankName(r)).append("_: ");
			sb.append(has(h, a, r) ? "" : Messages.get(ArtPerks.class, "locked")).append(line(a, r));
		}
		return sb.toString();
	}

	private static boolean big(Char ch) {
		return ch.properties().contains(Char.Property.BOSS) || ch.properties().contains(Char.Property.MINIBOSS);
	}

	private static void status(Char ch, int color, String key) {
		if (ch.sprite != null) ch.sprite.showStatus(color, Messages.get(ArtPerks.class, key));
	}

	private static Char behind(Hero h, Char enemy) {
		int w = Dungeon.level.width();
		int dx = Integer.signum(enemy.pos % w - h.pos % w), dy = Integer.signum(enemy.pos / w - h.pos / w);
		int c = enemy.pos + dx + dy * w;
		if (c < 0 || c >= Dungeon.level.length()) return null;
		Char ch = Actor.findChar(c);
		return ch != null && ch != h && ch.alignment == Char.Alignment.ENEMY ? ch : null;
	}

	private static void splash(Hero h, int center, int r, int dmg, Char skip) {
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m == skip || m.alignment != Char.Alignment.ENEMY || !m.isAlive()) continue;
			if (Dungeon.level.distance(center, m.pos) > r) continue;
			m.damage(Math.max(1, dmg), h);
			if (m.sprite != null) m.sprite.flash();
		}
	}

	private static void heal(Hero h, int amount) {
		amount = Math.min(h.HT - h.HP, amount);
		if (amount <= 0) return;
		h.HP += amount;
		if (h.sprite != null) {
			h.sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
			h.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(amount), com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText.HEALING);
		}
	}

	private static void shield(Hero h, int amount) {
		if (amount > 0) Buff.affect(h, Barrier.class).setShield(amount);
	}

	private static void qi(Hero h, float amount) {
		if (h.heroClass.isXianxia()) Qi.get(h).gain(amount);
	}

	// ---- per-run counters (not saved: combos) ----
	private static int lastTarget = -1, combo = 0, swordHits = 0;
	static int lastHitId = -1;
	static Art lastHitArt = null;

	// ================= weapons: a hit landed (Hero.attackProc) =================

	public static int onHit(Hero h, Char enemy, int dmg, Art a) {
		if (h == null || enemy == null || !h.heroClass.isXianxia()) return dmg;
		lastHitId = enemy.id();
		lastHitArt = a;
		boolean small = !big(enemy);
		float d = dmg;
		switch (a) {
			case SWORD:
				if (has(h, a, 1) && enemy.HP >= enemy.HT) d *= 1.4f;
				if (has(h, a, 3)) {
					combo = enemy.id() == lastTarget ? Math.min(5, combo + 1) : 0;
					d *= 1f + 0.08f * combo;
				}
				lastTarget = enemy.id();
				SwordRiposte r = h.buff(SwordRiposte.class);
				if (r != null) { d *= 1.6f; r.detach(); }
				if (has(h, a, 2) && Random.Float() < 0.2f) {
					Char b = behind(h, enemy);
					if (b != null) { b.damage(Math.round(d * 0.5f), h); status(b, CharSprite.WARNING, "sword_qi"); }
				}
				if (has(h, a, 5)) shield(h, Math.round(d * 0.15f));
				if (has(h, a, 6) && small && enemy.HP - d < enemy.HT * 0.25f) { d = Math.max(d, enemy.HP); status(enemy, CharSprite.NEGATIVE, "execute"); }
				if (has(h, a, 7) && ++swordHits % 6 == 0) { splash(h, enemy.pos, 2, Math.round(d * 0.6f), enemy); status(h, CharSprite.POSITIVE, "sword_rain"); }
				break;
			case WEAPONRY:
				if (has(h, a, 1) && small && Random.Float() < 0.15f) Buff.prolong(enemy, Paralysis.class, 1f);
				if (has(h, a, 2)) for (int n : PathFinder.NEIGHBOURS8) {
					Char c = Actor.findChar(h.pos + n);
					if (c != null && c != enemy && c.alignment == Char.Alignment.ENEMY) c.damage(Math.round(d * 0.3f), h);
				}
				if (has(h, a, 3) && Random.Float() < 0.25f) Buff.prolong(enemy, Vulnerable.class, 3f);
				if (h.buff(Momentum.class) != null) d *= 1.3f;
				if (has(h, a, 6)) Buff.prolong(enemy, Cripple.class, 3f);
				if (has(h, a, 7) && !small) d *= 1.25f;
				if (has(h, a, 8)) d += enemy.drRoll();
				break;
			case FIST:
				if (has(h, a, 3)) d += Random.IntRange(1, Math.max(1, h.lvl / 2));
				if (has(h, a, 2) && small && Random.Float() < 0.25f) Buff.prolong(enemy, Vertigo.class, 2f);
				if (has(h, a, 4)) Buff.prolong(enemy, Weakness.class, 4f);
				if (has(h, a, 5)) qi(h, 1);
				if (has(h, a, 8) && Random.Float() < 0.1f) { d *= 3f; status(h, CharSprite.POSITIVE, "void_fist"); }
				if (has(h, a, 1) && Random.Float() < 0.25f && enemy.isAlive()) enemy.damage(Math.round(d * 0.4f), h);
				if (has(h, a, 7) && Random.Float() < 0.2f) splash(h, enemy.pos, 1, Math.round(d * 0.4f), enemy);
				break;
			case HIDDEN_WEAPON:
				if (has(h, a, 1)) Buff.affect(enemy, Poison.class).set((has(h, a, 4) ? 2 : 1) * (2 + h.lvl / 5f));
				if (has(h, a, 2) && Random.Float() < 0.2f) d *= 1.5f;
				if (has(h, a, 3) && enemy instanceof Mob && ((Mob) enemy).state != ((Mob) enemy).HUNTING) { d *= 2f; status(enemy, CharSprite.NEGATIVE, "ambush"); }
				if (has(h, a, 6)) { Char b = behind(h, enemy); if (b != null) b.damage(Math.round(d * 0.6f), h); }
				if (has(h, a, 7)) Buff.affect(enemy, Bleeding.class).set(d * 0.3f);
				if (has(h, a, 8) && Random.Float() < 0.1f) { splash(h, enemy.pos, 2, Math.round(d * 0.5f), enemy); status(h, CharSprite.POSITIVE, "needle_rain"); }
				break;
			default:
				break;
		}
		//the blood art works with every weapon
		if (has(h, Art.BLOOD, 2) && h.HP * 2 < h.HT) d *= 1.15f;
		if (has(h, Art.BLOOD, 3) && Random.Float() < 0.25f) Buff.affect(enemy, Bleeding.class).set(d * 0.25f);
		if (has(h, Art.BLOOD, 8)) d *= 1.1f;
		return Math.round(d);
	}

	/** Hero.attackSkill: the sword at one with the body never misses */
	public static boolean sureHit(Hero h) {
		return has(h, Art.SWORD, 8) && XianxiaHooks.weaponArt(h) == Art.SWORD;
	}

	/** the blood art's lifesteal factor (on top of the old 2% per power) */
	public static float lifestealMult(Hero h) {
		float m = 1f;
		if (has(h, Art.BLOOD, 5) && h.HP * 10 < h.HT * 3) m *= 2f;
		if (has(h, Art.BLOOD, 8)) m *= 2f;
		return m;
	}

	public static void onLifesteal(Hero h) {
		if (has(h, Art.BLOOD, 4)) qi(h, 1);
	}

	// ================= defence =================

	public static float evasionMult(Hero h) {
		float m = 1f;
		if (has(h, Art.MOVEMENT, 3)) {
			int n = 0;
			for (int o : PathFinder.NEIGHBOURS8) {
				Char c = Actor.findChar(h.pos + o);
				if (c != null && c.alignment == Char.Alignment.ENEMY) n++;
			}
			if (n >= 2) m *= 1.15f;
		}
		if (has(h, Art.MOVEMENT, 8)) m *= 1.3f;
		return m;
	}

	/** Char.attack miss branch: the hero dodged */
	public static void onDodge(Hero h, Char attacker) {
		if (has(h, Art.MOVEMENT, 1)) Buff.prolong(h, Haste.class, 1f);
		if (has(h, Art.MOVEMENT, 2)) qi(h, 1);
		if (has(h, Art.SWORD, 4) && XianxiaHooks.weaponArt(h) == Art.SWORD) Buff.prolong(h, SwordRiposte.class, 5f);
		if (has(h, Art.MOVEMENT, 4) && attacker != null && attacker.isAlive() && Random.Float() < 0.25f
				&& Dungeon.level.adjacent(h.pos, attacker.pos)) {
			attacker.damage(Math.max(1, h.damageRoll() / 2), h);
			status(attacker, CharSprite.WARNING, "counter");
		}
	}

	/** XianxiaHooks.heroDamageTaken(h, dmg, src) */
	public static int taken(Hero h, int dmg, Object src) {
		if (dmg <= 0 || !h.heroClass.isXianxia()) return dmg;
		Mob attacker = src instanceof Mob ? (Mob) src : null;
		if (has(h, Art.MOVEMENT, 5) && attacker != null && attacker.alignment == Char.Alignment.ENEMY
				&& attacker.buff(Feinted.class) == null) {
			Buff.affect(attacker, Feinted.class);
			status(h, CharSprite.POSITIVE, "feint");
			return 0;
		}
		if (has(h, Art.MOVEMENT, 6) && attacker != null && Random.Float() < 0.1f) { status(h, CharSprite.POSITIVE, "ghost_step"); return 0; }
		float d = dmg;
		if (has(h, Art.GUARD, 1)) d -= 1 + h.lvl / 10;
		if (has(h, Art.GUARD, 2) && Random.Float() < 0.2f) d /= 2f;
		if (has(h, Art.GUARD, 3) && h.HP * 10 < h.HT * 3) d *= 0.75f;
		if (has(h, Art.GUARD, 8)) d *= 0.8f;
		if (has(h, Art.FIST, 6) && XianxiaHooks.weaponArt(h) == Art.FIST) d *= 0.9f;
		if (has(h, Art.FORMATION, 6) && inOwnFormation(h)) d *= 0.8f;
		if (attacker != null && Dungeon.level.adjacent(h.pos, attacker.pos)) {
			if (has(h, Art.GUARD, 7)) attacker.damage(Math.max(1, Math.round(d * 0.15f)), h);
			if (has(h, Art.WEAPONRY, 5) && Random.Float() < 0.25f && attacker.isAlive()) {
				attacker.damage(Math.max(1, h.damageRoll() / 2), h);
				status(attacker, CharSprite.WARNING, "counter");
			}
		}
		int out = Math.max(0, Math.round(d));
		//once per floor: a blow that would kill
		if (out >= h.HP) {
			ArtsBook b = ArtsBook.get(h);
			int key = Dungeon.depth * 100 + Dungeon.branch;
			if (has(h, Art.GUARD, 6) && b.guardSave != key) {
				b.guardSave = key;
				status(h, CharSprite.POSITIVE, "unbreakable");
				return Math.max(0, h.HP - 1);
			}
			if (has(h, Art.BLOOD, 7) && b.bloodSave != key) {
				b.bloodSave = key;
				status(h, CharSprite.POSITIVE, "blood_god");
				int keep = Math.max(0, h.HP - 1);
				h.HP -= keep;
				heal(h, Math.round(h.HT * 0.2f));
				return 0;
			}
		}
		return out;
	}

	/** Hero.defenseProc */
	public static void onStruck(Hero h, Char enemy, int dmg) {
		if (has(h, Art.GUARD, 4) && dmg > 0) qi(h, 1);
		if (has(h, Art.GUARD, 2) && enemy != null && dmg > 0 && Random.Float() < 0.2f && Dungeon.level.adjacent(h.pos, enemy.pos)) {
			enemy.damage(Math.max(1, Math.round(dmg * 0.3f)), h);
		}
	}

	// ================= kills =================

	public static void onKill(Hero h, Mob mob) {
		Art a = mob.id() == lastHitId ? lastHitArt : null;
		if (a == Art.SWORD && has(h, a, 4)) qi(h, 3);
		if (a == Art.WEAPONRY && has(h, a, 4)) Buff.prolong(h, Momentum.class, 3f);
		if (a == Art.HIDDEN_WEAPON && has(h, a, 5)) Buff.prolong(h, Invisibility.class, 2f);
		if (has(h, Art.MOVEMENT, 7)) Buff.prolong(h, Haste.class, 2f);
		if (has(h, Art.BLOOD, 1)) heal(h, Math.round(h.HT * 0.05f));
		if (has(h, Art.BLOOD, 6) && Dungeon.level != null) {
			splash(h, mob.pos, 1, Math.round(mob.HT * 0.2f), mob);
		}
		if (has(h, Art.BEAST, 5) && mob.id() == lastAllyHit) qi(h, 3);
	}

	// ================= allies =================

	private static int lastAllyHit = -1;

	public static float allyMult(Hero h, Char attacker, Char enemy) {
		lastAllyHit = enemy.id();
		float m = 1f;
		if (has(h, Art.BEAST, 1)) m *= 1.1f;
		if (has(h, Art.BEAST, 8)) m *= 1.3f;
		if (has(h, Art.BEAST, 4) && Random.Float() < 0.2f) Buff.prolong(enemy, Cripple.class, 2f);
		return m;
	}

	public static void afterAllyHit(Hero h, float dmg) {
		if (has(h, Art.BEAST, 7)) heal(h, Math.round(dmg * 0.1f));
	}

	/** Mob.damage: an ally of the hero is hurt */
	public static int allyTaken(Mob m, int dmg) {
		Hero h = Dungeon.hero;
		if (h == null || m.alignment != Char.Alignment.ALLY || dmg <= 0) return dmg;
		float d = dmg;
		if (has(h, Art.BEAST, 2)) d *= 0.85f;
		if (has(h, Art.BEAST, 8)) d *= 0.7f;
		return Math.round(d);
	}

	// ================= every turn =================

	private static int turn = 0;

	public static void tick(Hero h) {
		turn++;
		if (has(h, Art.GUARD, 5) && h.buff(Barrier.class) == null && h.buff(BellCooldown.class) == null) {
			shield(h, Math.round(h.HT * 0.1f));
			Buff.affect(h, BellCooldown.class, 50f);
		}
		if (has(h, Art.FORMATION, 4) && turn % 2 == 0 && inOwnFormation(h)) qi(h, 1);
		if (has(h, Art.ALCHEMY, 3) && Random.Float() < 0.2f) {
			Buff.detach(h, Poison.class);
		}
		if ((has(h, Art.BEAST, 3) || has(h, Art.BEAST, 6)) && Dungeon.level != null) {
			for (Mob m : Dungeon.level.mobs) {
				if (m.alignment != Char.Alignment.ALLY || !m.isAlive()) continue;
				if (has(h, Art.BEAST, 3) && turn % 2 == 0 && m.HP < m.HT) m.HP++;
				if (has(h, Art.BEAST, 6) && turn % 2 == 0 && m instanceof SpiritSummon) ((SpiritSummon) m).life++;
			}
		}
	}

	public static boolean inOwnFormation(Hero h) {
		if (Dungeon.level == null) return false;
		for (Blob b : Dungeon.level.blobs.values()) {
			if (b instanceof Formation.Field && b.volume > 0 && b.cur != null && h.pos < b.cur.length && b.cur[h.pos] > 0) return true;
		}
		return false;
	}

	// ================= spells =================

	public static int spellCost(Hero h, int cost) {
		float c = cost;
		if (h.buff(FreeSpell.class) != null) return 0;
		if (has(h, Art.SPELL, 1)) c *= 0.9f;
		if (has(h, Art.SPELL, 8)) c *= 0.7f;
		return Math.max(0, Math.round(c));
	}

	public static int spellCooldown(Hero h, int cd) {
		if (has(h, Art.SPELL, 3) && Random.Float() < 0.15f) return 0;
		if (has(h, Art.SPELL, 6)) cd--;
		return Math.max(0, cd);
	}

	public static float spellMult(Hero h) {
		float m = 1f;
		if (has(h, Art.SPELL, 2)) m *= 1.1f;
		if (has(h, Art.SPELL, 7)) m *= 1.15f;
		if (has(h, Art.SPELL, 8)) m *= 1.2f;
		return m;
	}

	/** a spell was paid for and cast */
	public static void onSpell(Hero h, Spell s) {
		Buff.detach(h, FreeSpell.class);
		if (has(h, Art.SPELL, 4)) shield(h, Math.round(h.HT * 0.05f));
		if (has(h, Art.SPELL, 5)) qi(h, 2);
	}

	// ================= talismans =================

	public static float keepTalisman(Hero h) {
		float k = 0;
		if (has(h, Art.TALISMAN, 1)) k += 0.1f;
		if (has(h, Art.TALISMAN, 5)) k += 0.1f;
		if (has(h, Art.TALISMAN, 8)) k += 0.05f;
		return k;
	}

	public static float talismanMult(Hero h) {
		float m = 1f;
		if (has(h, Art.TALISMAN, 2)) m *= 1.1f;
		if (has(h, Art.TALISMAN, 6)) m *= 1.2f;
		if (has(h, Art.TALISMAN, 8)) m *= 1.3f;
		return m;
	}

	public static void onTalisman(Hero h) {
		if (has(h, Art.TALISMAN, 4)) shield(h, Math.round(h.HT * 0.05f));
		if (has(h, Art.TALISMAN, 7)) Buff.prolong(h, FreeSpell.class, 20f);
	}

	public static void onScroll(Hero h) {
		if (has(h, Art.TALISMAN, 3)) qi(h, 3);
	}

	// ================= formations =================

	public static float searchMult(Hero h) {
		return has(h, Art.FORMATION, 1) ? 2f : 1f;
	}

	public static float formationStrength(Hero h) {
		float m = 1f;
		if (has(h, Art.FORMATION, 3)) m *= 1.15f;
		if (has(h, Art.FORMATION, 8)) m *= 1.3f;
		return m;
	}

	public static float formationTurns(Hero h) {
		float m = 1f;
		if (has(h, Art.FORMATION, 2)) m *= 1.2f;
		if (has(h, Art.FORMATION, 8)) m *= 1.5f;
		return m;
	}

	public static int formationRadius(Hero h) {
		return has(h, Art.FORMATION, 5) ? 1 : 0;
	}

	public static float keepDisk(Hero h) {
		return has(h, Art.FORMATION, 7) ? 0.25f : 0f;
	}

	// ================= alchemy =================

	public static float pillMult(Hero h) {
		float m = 1f;
		if (has(h, Art.ALCHEMY, 1)) m *= 1.1f;
		if (has(h, Art.ALCHEMY, 7)) m *= 1.2f;
		if (has(h, Art.ALCHEMY, 8)) m *= 1.3f;
		return m;
	}

	public static float extraPill(Hero h) {
		float k = 0;
		if (has(h, Art.ALCHEMY, 4)) k += 0.15f;
		if (has(h, Art.ALCHEMY, 8)) k += 0.25f;
		return k;
	}

	public static void onPotion(Hero h) {
		if (has(h, Art.ALCHEMY, 2)) qi(h, 3);
	}

	public static void onPill(Hero h) {
		if (has(h, Art.ALCHEMY, 2)) qi(h, 3);
		if (has(h, Art.ALCHEMY, 6)) heal(h, Math.round(h.HT * 0.05f));
	}

	public static void onHerb(Hero h) {
		if (has(h, Art.ALCHEMY, 5)) heal(h, Math.round(h.HT * 0.1f));
		Herbalism.onHerbEaten(h); //0.22
	}

	// ================= buffs =================

	/** 회검: the next sword blow after a dodge */
	public static class SwordRiposte extends FlavourBuff {
		{ type = buffType.POSITIVE; }
		@Override public int icon() { return BuffIndicator.WEAPON; }
		@Override public float iconFadePercent() { return Math.max(0, (5f - visualcooldown()) / 5f); }
	}

	/** 기세: after a kill with a weapon */
	public static class Momentum extends FlavourBuff {
		{ type = buffType.POSITIVE; }
		@Override public int icon() { return BuffIndicator.FURY; }
		@Override public float iconFadePercent() { return Math.max(0, (3f - visualcooldown()) / 3f); }
	}

	/** 만부귀종: the next spell costs no qi */
	public static class FreeSpell extends FlavourBuff {
		{ type = buffType.POSITIVE; }
		@Override public int icon() { return BuffIndicator.RECHARGING; }
		@Override public float iconFadePercent() { return Math.max(0, (20f - visualcooldown()) / 20f); }
	}

	/** 금종조: waits between two bells */
	public static class BellCooldown extends FlavourBuff {
		{ type = buffType.NEUTRAL; }
	}

	/** 허실: this enemy's first blow already missed */
	public static class Feinted extends Buff {
		{ revivePersists = true; }
	}
}
