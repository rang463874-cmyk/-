/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BloodParticle;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShadowParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MobSprite;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * Xianxia: 심마 (the heart demon), the upper realm's final boss on floor 46 (owner, Dec 7 2026): a doppelganger
 * in the shape of the two paths the hero did not choose (an orthodox hero meets its demonic and yao selves).
 * Phase one wears one of them, at half health it turns into the other, and below a fifth both merge and it
 * uses every skill. Each path brings the hero classes' own kind of arts as telegraphed skills. Beating it
 * opens the way to rebirth (Rebirth.offer, from floor 46's exit).
 */
public class HeartDemon extends UpperBoss {

	{
		spriteClass = DoppelSprite.class;
		properties.add(Property.DEMONIC);
	}

	//skill ids, three per path
	private static final int SWORD_QI = 0, HEAVEN_SWORD = 1, GUARD = 2,     //orthodox
			BLOOD_BURST = 3, SHADOW_STEP = 4, BLOOD_SEA = 5,                 //demonic
			ROAR = 6, BEAST = 7, RUSH = 8;                                   //yao

	protected HeroClass[] forms = null;
	private int phase = 0; //0 = first form, 1 = second, 2 = merged
	private int beastTurns = 0;

	@Override public Faction faction() { return Faction.DEMONIC; }

	protected void ensureForms() {
		if (forms != null) return;
		HeroClass own = Dungeon.hero != null ? Dungeon.hero.heroClass : HeroClass.ORTHODOX;
		ArrayList<HeroClass> others = new ArrayList<>();
		for (HeroClass c : new HeroClass[]{HeroClass.ORTHODOX, HeroClass.DEMONIC, HeroClass.YAO}) {
			if (c != own) others.add(c);
		}
		if (others.size() > 2) others.remove(Random.Int(others.size())); //a vanilla class: any two
		Random.shuffle(others);
		forms = new HeroClass[]{others.get(0), others.get(1)};
	}

	public HeroClass form() {
		ensureForms();
		return forms[Math.min(phase, 1)];
	}

	public boolean merged() {
		return phase >= 2;
	}

	@Override public int tintColor() {
		if (merged()) return 0x502060;
		switch (form()) {
			case ORTHODOX: return 0x6080C0;
			case YAO: return 0xC08030;
			default: return 0x901020;
		}
	}
	@Override public float tintStrength() { return 0.55f; }
	@Override public float tintScale() { return 1.4f; }

	@Override protected float hpFactor() { return 1.0f; }
	@Override protected float accFactor() { return 1.15f; }

	@Override public int damageRoll() {
		int d = super.damageRoll();
		return beastTurns > 0 ? Math.round(d * 1.4f) : d;
	}

	@Override protected boolean act() {
		if (beastTurns > 0) beastTurns--;
		return super.act();
	}

	private boolean usable(int skill) {
		HeroClass path = skill <= GUARD ? HeroClass.ORTHODOX : skill <= BLOOD_SEA ? HeroClass.DEMONIC : HeroClass.YAO;
		ensureForms();
		if (merged()) return path == forms[0] || path == forms[1];
		return path == form();
	}

	@Override protected int skillCount() { return 9; }

	@Override protected String skillKey(int s) {
		switch (s) {
			case SWORD_QI: return "sword_qi";
			case HEAVEN_SWORD: return "heaven_sword";
			case GUARD: return "guard";
			case BLOOD_BURST: return "blood_burst";
			case SHADOW_STEP: return "shadow_step";
			case BLOOD_SEA: return "blood_sea";
			case ROAR: return "roar";
			case BEAST: return "beast";
			default: return "rush";
		}
	}

	@Override protected int cooldown(int s) {
		int cd = (s == GUARD || s == BEAST) ? 8 : 4;
		return merged() ? cd - 1 : cd;
	}

	@Override protected int[] prepare(int s, Char target) {
		if (!usable(s)) return null;
		switch (s) {
			case SWORD_QI: {
				int[] l = line(target.pos, 9);
				return l.length > 0 ? l : null;
			}
			case HEAVEN_SWORD: return crossLines(target.pos, 5);
			case GUARD: return buff(Barrier.class) == null ? new int[0] : null;
			case BLOOD_BURST: return Dungeon.level.distance(pos, target.pos) <= 2 ? donut(1, 2) : null;
			case SHADOW_STEP: {
				//steps out of the shadows beside the hero at once, then the X around the hero lands next turn
				ArrayList<Integer> spots = new ArrayList<>();
				for (int d : PathFinder.NEIGHBOURS8) {
					int c = target.pos + d;
					if (Dungeon.level.passable[c] && Actor.findChar(c) == null) spots.add(c);
				}
				if (spots.isEmpty() || Dungeon.level.distance(pos, target.pos) <= 1) return null;
				if (sprite != null) CellEmitter.get(pos).burst(ShadowParticle.UP, 8);
				ScrollOfTeleportation.appear(this, Random.element(spots));
				return xCross(target.pos, 2);
			}
			case BLOOD_SEA: return checker(target.pos, 3);
			case ROAR: return Dungeon.level.distance(pos, target.pos) <= 4 ? new int[0] : null;
			case BEAST: return beastTurns <= 0 ? new int[0] : null;
			default: {
				if (Dungeon.level.distance(pos, target.pos) < 2) return null;
				int[] l = line(target.pos, 6);
				return l.length > 0 ? l : null;
			}
		}
	}

	@Override protected int[][] prepareWaves(int s, Char target) {
		if (s != ROAR) return null;
		if (!usable(s) || Dungeon.level.distance(pos, target.pos) > 4) return new int[0][];
		return ringWaves(1, 4);
	}

	@Override protected void release(int s, int[] cells) {
		switch (s) {
			case GUARD:
				Buff.affect(this, Barrier.class).setShield(HT / 12);
				if (sprite != null) sprite.emitter().burst(Speck.factory(Speck.LIGHT), 8);
				return;
			case BEAST:
				beastTurns = 15;
				if (sprite != null) sprite.emitter().burst(Speck.factory(Speck.STAR), 8);
				return;
			case BLOOD_BURST: {
				int dealt = 0;
				for (int c : cells) {
					Char ch = Actor.findChar(c);
					int before = ch != null ? ch.HP : 0;
					Char hit = strike(c, 1.3f);
					if (hit != null) {
						dealt += Math.max(0, before - hit.HP);
						if (hit.isAlive()) Buff.affect(hit, Bleeding.class).set(skillMin() / 3f);
					}
					CellEmitter.get(c).burst(BloodParticle.BURST, 3);
				}
				HP = Math.min(HT, HP + Math.round(dealt * 0.3f));
				return;
			}
			case RUSH: {
				int last = pos;
				for (int c : cells) {
					Char hit = strike(c, 1.1f);
					if (hit == null && Actor.findChar(c) == null && Dungeon.level.passable[c]) last = c;
					else if (hit != null) {
						if (hit.isAlive()) Buff.prolong(hit, Cripple.class, 3f);
						break;
					}
				}
				if (last != pos) {
					if (sprite != null) sprite.move(pos, last);
					move(last);
					Dungeon.level.occupyCell(this);
				}
				return;
			}
			default:
				for (int c : cells) {
					Char ch = strike(c, s == ROAR ? 0.8f : 1f);
					if (ch != null && ch.isAlive()) {
						if (s == BLOOD_SEA) Buff.affect(ch, Bleeding.class).set(skillMin() / 3f);
						if (s == ROAR) Buff.prolong(ch, Cripple.class, 2f);
					}
					CellEmitter.get(c).burst(s <= GUARD ? Speck.factory(Speck.LIGHT) : s <= BLOOD_SEA ? BloodParticle.BURST : Speck.factory(Speck.DUST), 2);
				}
		}
	}

	@Override protected String enragedLine() {
		return null; //changePhase speaks
	}

	@Override protected void onEnraged() {
		changePhase(1, "turn");
	}

	@Override public void damage(int dmg, Object src) {
		super.damage(dmg, src);
		if (isAlive() && phase == 1 && HP * 5 < HT) changePhase(2, "merge");
	}

	private void changePhase(int to, String line) {
		if (phase >= to) return;
		phase = to;
		skill = NONE;
		marked = new int[0];
		yell(Messages.get(this, line, pathName(form())));
		if (sprite instanceof DoppelSprite) ((DoppelSprite) sprite).setForm(this);
		if (sprite != null) sprite.emitter().burst(ShadowParticle.UP, 16);
		GameScene.flash(0x401030);
	}

	private String pathName(HeroClass c) {
		return Messages.get(HeartDemon.class, "path_" + c.name().toLowerCase());
	}

	@Override public String name() {
		return Messages.get(this, merged() ? "name_merged" : "name_form", pathName(form()));
	}

	@Override public String description() {
		ensureForms();
		return Messages.get(this, "desc", pathName(forms[0]), pathName(forms[1]));
	}

	@Override public void notice() {
		ensureForms();
		super.notice();
	}

	@Override public void storeInBundle(Bundle b) {
		super.storeInBundle(b);
		ensureForms();
		b.put("form0", forms[0].name());
		b.put("form1", forms[1].name());
		b.put("phase", phase);
		b.put("beast", beastTurns);
	}

	@Override public void restoreFromBundle(Bundle b) {
		super.restoreFromBundle(b);
		if (b.contains("form0")) forms = new HeroClass[]{
				HeroClass.valueOf(b.getString("form0")), HeroClass.valueOf(b.getString("form1"))};
		phase = b.getInt("phase");
		beastTurns = b.getInt("beast");
	}

	/** the doppelganger wears the hero sheet of its current path, darkened */
	public static class DoppelSprite extends MobSprite {

		public DoppelSprite() {
			super();
			build(HeroClass.DEMONIC);
		}

		private void build(HeroClass cls) {
			texture(cls.spritesheet());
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

		public void setForm(HeartDemon d) {
			float own = scale.x / HeroSprite.drawScale(texture);  //the boss's own size, kept across the new sheet
			build(d.form());
			scale.set(own * HeroSprite.drawScale(texture));
			resetColor();
		}

		@Override
		public void link(Char ch) {
			super.link(ch);
			if (ch instanceof HeartDemon) {
				build(((HeartDemon) ch).form());
				UpperSprites.apply(this, ch, true);
				if (ch instanceof UpperSprites.Tinted) scale.set(scale.x * HeroSprite.drawScale(texture));  //the tint scale on top of the hi-res sheet's
			}
		}

		@Override
		public void resetColor() {
			super.resetColor();
			if (ch != null) UpperSprites.apply(this, ch, false);
		}
	}
}
