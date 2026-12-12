/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BossHealthBar;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Art;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.InnerWorld;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.XianxiaHooks;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Xianxia 0.19 (owner): the phantom of an art (기예의 심상) in the inner world, the trial for a combat art's next rank.
 * It wears the hero's own shape and copies the hero's strength; each art sets the rule of the duel:
 * - sword / weaponry / fist / hidden weapons: only blows of that art bite (others do a fifth),
 * - guard: it can't be hurt; hold out until its fury is spent (HP = turns left),
 * - movement: it can't be hurt and never strikes in melee; dodge its marked strikes (HP = dodges left),
 * - beast: only the hero's allies (the inner beast) bite,
 * - blood: a fair fight in the blood sea, which drains the hero (InnerWorld.tick).
 */
public class ArtSpirit extends UpperBoss {

	{
		spriteClass = SpiritSprite.class;
		properties.add(Property.MINIBOSS);
	}

	public int art = 0, cls = 6;
	private int acc = 10, def = 5, dmin = 1, dmax = 4;
	private int goal = 0;          //guard: turns to hold out; movement: dodges asked
	private int count = 0;         //guard: turns held; movement: dodges made
	private boolean markedHero = false;
	private int warned = 0;

	public Art art() { return Art.values()[Math.max(0, Math.min(Art.values().length - 1, art))]; }

	public void setup(Hero h, Art a, int rank) {
		art = a.ordinal();
		cls = h.heroClass.ordinal();
		acc = Math.round(h.attackSkill(this) * 0.9f);
		def = Math.round(h.defenseSkill(this) * (0.6f + 0.03f * rank));
		dmax = Math.max(3, Math.round(h.HT * (0.08f + 0.01f * rank)));
		dmin = Math.max(1, dmax / 2);
		int avg = 0;
		for (int i = 0; i < 10; i++) avg += h.damageRoll();
		avg = Math.max(2, avg / 10);
		switch (a) {
			case GUARD:
				goal = 15 + 2 * rank;
				HT = HP = goal;
				break;
			case MOVEMENT:
				goal = 4 + rank / 2;
				HT = HP = goal;
				break;
			default:
				//0.24.7 (owner: phantoms of high-level heroes had over 10000 HP): only the hero's own blows count, about
				//8 + rank average hits of the right art; the old floor of half the hero's max HP grew with the level
				HT = HP = Math.max(10, avg * (8 + rank));
		}
		defenseSkill = def;
		tier = Math.max(1, rank);
	}

	@Override public UpperMob.Faction faction() { return UpperMob.Faction.ORTHODOX; }
	@Override public int tintColor() {
		switch (art()) {
			case SWORD: return 0x8ad8ff;
			case WEAPONRY: return 0xc0c0c0;
			case FIST: return 0xffb040;
			case HIDDEN_WEAPON: return 0x404050;
			case GUARD: return 0xd8b040;
			case MOVEMENT: return 0x80ffc0;
			case BEAST: return 0x70a040;
			case BLOOD: default: return 0xc02020;
		}
	}
	@Override public float tintStrength() { return 0.6f; }
	@Override public float tintScale() { return 1f; }

	@Override protected void applyStats(boolean setHP) { defenseSkill = def; EXP = 0; }
	@Override public int attackSkill(Char target) { return acc; }
	@Override public int damageRoll() { return Random.NormalIntRange(dmin, dmax); }
	//0.24.7: its HP is counted in the hero's hits, so only blows of several times an average hit are softened
	@Override protected int softThreshold() { return Math.max(12, HT / 3); }
	@Override public int baseMin() { return dmin; }
	@Override public int baseMax() { return dmax; }
	@Override public int drRoll() { return Random.NormalIntRange(0, 2 + tier); }

	@Override
	public String name() {
		return Messages.get(ArtSpirit.class, "name", art().title());
	}

	@Override
	public String description() {
		String s = Messages.get(ArtSpirit.class, "desc") + "\n\n" + Messages.get(ArtSpirit.class, "rule_" + art().name().toLowerCase());
		if (art() == Art.GUARD) s += "\n\n" + Messages.get(ArtSpirit.class, "left_guard", goal - count);
		if (art() == Art.MOVEMENT) s += "\n\n" + Messages.get(ArtSpirit.class, "left_move", goal - count);
		return s;
	}

	private boolean untouchable() {
		return art() == Art.GUARD || art() == Art.MOVEMENT;
	}

	@Override
	public boolean isInvulnerable(Class effect) {
		return untouchable() || super.isInvulnerable(effect);
	}

	@Override
	protected boolean canAttack(Char enemy) {
		return art() != Art.MOVEMENT && super.canAttack(enemy);
	}

	@Override
	public void damage(int dmg, Object src) {
		if (untouchable()) return;
		Hero h = Dungeon.hero;
		boolean fits;
		switch (art()) {
			case BEAST:
				fits = src instanceof Char && ((Char) src).alignment == Alignment.ALLY;
				break;
			case BLOOD:
				fits = true;
				break;
			default:
				fits = src == h && h != null && XianxiaHooks.weaponArt(h) == art();
		}
		if (!fits) {
			dmg = dmg / 5;
			if (sprite != null && warned-- <= 0) {
				warned = 4;
				sprite.showStatus(CharSprite.NEUTRAL, Messages.get(ArtSpirit.class, "not_art"));
			}
		}
		super.damage(dmg, src);
	}

	@Override
	public int attackProc(Char enemy, int damage) {
		if (art() == Art.BLOOD && damage > 0) HP = Math.min(HT, HP + damage / 2);
		return super.attackProc(enemy, damage);
	}

	@Override
	protected boolean act() {
		if (state == HUNTING && art() == Art.GUARD) {
			count++;
			HP = Math.max(1, goal - count);
			if (count >= goal) {
				win();
				return true;
			}
		}
		//the hidden weapon phantom keeps its distance
		Hero h = Dungeon.hero;
		if (state == HUNTING && art() == Art.HIDDEN_WEAPON && h != null && Dungeon.level.adjacent(pos, h.pos)
				&& skill == NONE && Random.Int(2) == 0) {
			ArrayList<Integer> far = new ArrayList<>();
			for (int c = 0; c < Dungeon.level.length(); c++) {
				if (Dungeon.level.passable[c] && Actor.findChar(c) == null && Dungeon.level.distance(c, h.pos) >= 4
						&& Dungeon.level.distance(c, h.pos) <= 6) far.add(c);
			}
			if (!far.isEmpty()) {
				ScrollOfTeleportation.appear(this, Random.element(far));
				spend(TICK);
				return true;
			}
		}
		return super.act();
	}

	private void win() {
		die(null);
	}

	@Override
	public void die(Object cause) {
		super.die(cause);
		BossHealthBar.bleed(false);
		InnerWorld.exit(Dungeon.hero, true);
	}

	@Override
	protected void dropRewards() {
		//the reward is the rank itself
	}

	// ---- skills ----

	@Override protected int skillCount() { return 3; }

	@Override
	protected int cooldown(int s) {
		switch (art()) {
			case MOVEMENT: return 1;
			case GUARD: return 2;
			default: return 3;
		}
	}

	@Override
	protected String skillKey(int s) {
		return art().name().toLowerCase() + "_" + s;
	}

	@Override
	protected int[] prepare(int s, Char target) {
		int t = target.pos;
		int[] cells;
		switch (art()) {
			case SWORD:
				cells = s == 0 ? line(t, 6) : s == 1 ? xCross(t, 2) : scatter(t, 3, 6);
				break;
			case WEAPONRY:
				cells = s == 0 ? (Dungeon.level.adjacent(pos, t) ? donut(1, 1) : null) : s == 1 ? line(t, 5) : checker(t, 2);
				break;
			case FIST:
				cells = s == 0 ? line(t, 3) : s == 1 ? checker(t, 2) : donut(1, 2);
				break;
			case HIDDEN_WEAPON:
				cells = s == 0 ? scatter(t, 3, 8) : s == 1 ? crossLines(t, 4) : line(t, 8);
				break;
			case GUARD:
				cells = s == 0 ? xCross(t, 2) : s == 1 ? donut(1, 2) : crossLines(t, 4);
				break;
			case MOVEMENT:
				cells = s == 0 ? scatter(t, 2, 6) : s == 1 ? crossLines(t, 5) : checker(t, 3);
				break;
			case BEAST:
				cells = s == 0 ? line(t, 4) : s == 1 ? donut(1, 2) : scatter(t, 2, 5);
				break;
			case BLOOD: default:
				cells = s == 0 ? line(t, 6) : s == 1 ? scatter(t, 3, 6) : donut(1, 2);
				break;
		}
		if (cells != null && cells.length == 0 && art() != Art.WEAPONRY) cells = null;
		markedHero = cells != null && target == Dungeon.hero && contains(cells, t);
		return cells;
	}

	@Override
	protected void release(int s, int[] cells) {
		Hero h = Dungeon.hero;
		boolean dodged = markedHero && h != null && h.isAlive() && !contains(cells, h.pos);
		markedHero = false;
		float mult = art() == Art.GUARD ? 1.3f : art() == Art.MOVEMENT ? 1.1f : 1f;
		for (int c : cells) {
			Char hit = strike(c, mult);
			if (hit != null && art() == Art.BLOOD && s == 0) HP = Math.min(HT, HP + dmax / 2);
		}
		if (art() == Art.MOVEMENT && dodged) {
			count++;
			HP = Math.max(1, goal - count);
			if (h.sprite != null) h.sprite.showStatus(CharSprite.POSITIVE, Messages.get(ArtSpirit.class, "dodged", goal - count));
			if (count >= goal) win();
		}
	}

	// ---- saving ----

	@Override
	public void storeInBundle(Bundle b) {
		super.storeInBundle(b);
		b.put("art", art); b.put("cls", cls); b.put("acc", acc); b.put("def", def);
		b.put("dmin", dmin); b.put("dmax", dmax); b.put("goal", goal); b.put("count", count);
	}

	@Override
	public void restoreFromBundle(Bundle b) {
		super.restoreFromBundle(b);
		art = b.getInt("art"); cls = b.getInt("cls"); acc = b.getInt("acc"); def = b.getInt("def");
		dmin = b.getInt("dmin"); dmax = b.getInt("dmax"); goal = b.getInt("goal"); count = b.getInt("count");
		defenseSkill = def;
	}

	/** the hero's own sheet, tinted by the art */
	public static class SpiritSprite extends MobSprite {
		public SpiritSprite() {
			super();
			build(HeroClass.ORTHODOX);
		}

		private void build(HeroClass c) {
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

		@Override
		public void link(Char ch) {
			super.link(ch);
			if (ch instanceof ArtSpirit) {
				HeroClass[] all = HeroClass.values();
				int k = ((ArtSpirit) ch).cls;
				build(k >= 0 && k < all.length ? all[k] : HeroClass.ORTHODOX);
				UpperSprites.apply(this, ch, true);
				scale.set(scale.x * HeroSprite.drawScale(texture));
			}
		}

		@Override
		public void resetColor() {
			super.resetColor();
			if (ch != null) UpperSprites.apply(this, ch, false);
		}
	}
}
