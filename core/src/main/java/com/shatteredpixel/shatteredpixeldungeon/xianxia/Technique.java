/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Barrier;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Lightning;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

//Xianxia: the class techniques (기술), paid with the class resource (Qi), used from the cultivation manual.
//Each class has two; after the ascension (immortal qi) every technique is x1.5 stronger and Heavenly Thunder opens.
public enum Technique {

	//               class               cost  targeted
	SWORD_QI        (HeroClass.ORTHODOX, 5,    true),
	GUARDING_QI     (HeroClass.ORTHODOX, 8,    false),
	BLOOD_BURST     (HeroClass.DEMONIC,  6,    false),
	SHADOW_STEP     (HeroClass.DEMONIC,  5,    true),
	BEAST_FORM      (HeroClass.YAO,      10,   false),
	BEAST_ROAR      (HeroClass.YAO,      6,    false),
	HEAVENLY_THUNDER(null,               15,   true); //immortal qi only, every class

	public static final int SHADOW_RANGE = 4;
	public static final int ROAR_RANGE = 3;

	public final HeroClass cls;
	public final int cost;
	public final boolean targeted;

	Technique(HeroClass cls, int cost, boolean targeted){
		this.cls = cls;
		this.cost = cost;
		this.targeted = targeted;
	}

	public static ArrayList<Technique> known(Hero hero){
		ArrayList<Technique> list = new ArrayList<>();
		for (Technique t : values()){
			if (t.cls == hero.heroClass) list.add(t);
			//the wanderer picked up one art from each way
			else if (hero.heroClass == HeroClass.WANDERER && (t == SWORD_QI || t == SHADOW_STEP || t == BEAST_ROAR)) list.add(t);
		}
		if (Qi.immortal(hero)) list.add(HEAVENLY_THUNDER);
		return list;
	}

	public String title(){
		return Messages.get(Technique.class, name());
	}

	public String desc(Hero hero){
		float p = power(hero);
		switch (this){
			case GUARDING_QI:   return Messages.get(Technique.class, name() + "_desc", shield(hero));
			case BLOOD_BURST:   return Messages.get(Technique.class, name() + "_desc", Math.round(150 * p));
			case SWORD_QI:      return Messages.get(Technique.class, name() + "_desc", Math.round(100 * p));
			case BEAST_FORM:    return Messages.get(Technique.class, name() + "_desc", Math.round(40 * p), Math.round(3 * p), (int)BeastForm.DURATION);
			case BEAST_ROAR:    return Messages.get(Technique.class, name() + "_desc", ROAR_RANGE, Math.round(6 * p));
			case SHADOW_STEP:   return Messages.get(Technique.class, name() + "_desc", SHADOW_RANGE);
			default:            return Messages.get(Technique.class, name() + "_desc", Math.round(200 * p));
		}
	}

	public static float power(Hero hero){
		return (Qi.immortal(hero) ? 1.5f : 1f) * SpiritRoot.techniqueMult(hero) * Origin.techniqueMult(hero);
	}

	private static int shield(Hero hero){
		return Math.round((hero.HT * 0.15f + 2 * Realm.of(hero.lvl).ordinal()) * power(hero));
	}

	private static int weaponRoll(Hero hero, float mult){
		return Math.max(1, Math.round(hero.damageRoll() * mult));
	}

	public boolean usable(Hero hero){
		return Qi.get(hero).current() >= cost;
	}

	//from the manual window (render thread)
	public void use(final Hero hero){
		if (!usable(hero)){
			GLog.w(Messages.get(Technique.class, "no_qi", Qi.get(hero).kind().title()));
			return;
		}
		if (this == SHADOW_STEP && com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.FactionMobs.BindSeal.on(hero)) { //0.21: binding talisman
			GLog.w(Messages.get(com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.FactionMobs.BindSeal.class, "blocked"));
			return;
		}
		if (!targeted){
			cast(hero, -1);
			return;
		}
		GameScene.selectCell(new CellSelector.Listener() {
			@Override
			public void onSelect(Integer cell) {
				if (cell == null) return;
				cast(hero, cell);
			}

			@Override
			public String prompt() {
				return Messages.get(Technique.class, "prompt");
			}
		});
		CastAim.start(this);
	}

	private void cast(final Hero hero, final int cell){
		final float p = power(hero);
		switch (this){

			case SWORD_QI: {
				final Ballistica bolt = new Ballistica(hero.pos, cell, Ballistica.PROJECTILE);
				if (bolt.collisionPos == hero.pos) return;
				Qi.get(hero).pay(cost);
				hero.busy();
				hero.sprite.zap(bolt.collisionPos);
				Invisibility.dispel();
				MagicMissile.boltFromChar(hero.sprite.parent, MagicMissile.MAGIC_MISSILE, hero.sprite, bolt.collisionPos, new Callback() {
					@Override
					public void call() {
						Char ch = Actor.findChar(bolt.collisionPos);
						if (ch != null && ch != hero){
							ch.damage(weaponRoll(hero, p), Technique.this);
							Sample.INSTANCE.play(Assets.Sounds.HIT_MAGIC);
						}
						hero.spendAndNext(1f);
					}
				});
				Sample.INSTANCE.play(Assets.Sounds.ZAP);
				return;
			}

			case GUARDING_QI:
				Qi.get(hero).pay(cost);
				Buff.affect(hero, Barrier.class).setShield(shield(hero));
				hero.sprite.operate(hero.pos);
				hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 6);
				Sample.INSTANCE.play(Assets.Sounds.CHARGEUP);
				hero.spendAndNext(1f);
				return;

			case BLOOD_BURST: {
				ArrayList<Char> targets = new ArrayList<>();
				for (int o : PathFinder.NEIGHBOURS8){
					Char ch = Actor.findChar(hero.pos + o);
					if (ch != null && ch.alignment == Char.Alignment.ENEMY) targets.add(ch);
				}
				if (targets.isEmpty()){
					GLog.w(Messages.get(Technique.class, "no_target"));
					return;
				}
				Qi.get(hero).pay(cost);
				int hpCost = hero.HP / 10; //never lethal
				if (hpCost > 0) hero.damage(hpCost, Technique.this);
				int dealt = 0;
				for (Char ch : targets){
					int dmg = weaponRoll(hero, 1.5f * p);
					ch.damage(dmg, Technique.this);
					ch.sprite.bloodBurstA(hero.sprite.center(), dmg);
					dealt += dmg;
				}
				int heal = Math.min(hero.HT - hero.HP, Math.round(dealt * 0.3f));
				if (heal > 0) {
					hero.HP += heal;
					hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 2);
				}
				hero.sprite.attack(targets.get(0).pos);
				Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
				Invisibility.dispel();
				hero.spendAndNext(1f);
				return;
			}

			case SHADOW_STEP:
				if (cell < 0 || !Dungeon.level.heroFOV[cell] || !Dungeon.level.passable[cell]
						|| Actor.findChar(cell) != null
						|| Dungeon.level.distance(hero.pos, cell) > SHADOW_RANGE){
					GLog.w(Messages.get(Technique.class, "bad_cell"));
					return;
				}
				Qi.get(hero).pay(cost);
				ScrollOfTeleportation.appear(hero, cell);
				Dungeon.observe();
				GameScene.updateFog();
				Buff.affect(hero, Invisibility.class, 3f);
				hero.spendAndNext(1f);
				return;

			case BEAST_FORM:
				Qi.get(hero).pay(cost);
				Buff.affect(hero, BeastForm.class, BeastForm.DURATION).power = p;
				hero.sprite.operate(hero.pos);
				Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
				hero.spendAndNext(1f);
				return;

			case BEAST_ROAR: {
				Qi.get(hero).pay(cost);
				for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])){
					if (m.alignment == Char.Alignment.ENEMY && Dungeon.level.heroFOV[m.pos]
							&& Dungeon.level.distance(hero.pos, m.pos) <= ROAR_RANGE){
						Buff.affect(m, Terror.class, 6f * p).object = hero.id();
					}
				}
				hero.sprite.centerEmitter().start(Speck.factory(Speck.SCREAM), 0.3f, 3);
				Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
				PixelScene.shake(1, 0.3f);
				hero.spendAndNext(1f);
				return;
			}

			case HEAVENLY_THUNDER: default: {
				Char main = Actor.findChar(cell);
				if (main == null || main == hero || !Dungeon.level.heroFOV[cell]){
					GLog.w(Messages.get(Technique.class, "no_target"));
					return;
				}
				Qi.get(hero).pay(cost);
				ArrayList<Char> hit = new ArrayList<>();
				hit.add(main);
				for (int o : PathFinder.NEIGHBOURS8){
					Char ch = Actor.findChar(cell + o);
					if (ch != null && ch != hero && ch.alignment == Char.Alignment.ENEMY) hit.add(ch);
				}
				ArrayList<Lightning.Arc> arcs = new ArrayList<>();
				for (Char ch : hit){
					arcs.add(new Lightning.Arc(new com.watabou.utils.PointF(ch.sprite.center().x, ch.sprite.center().y - 80), ch.sprite.center()));
				}
				hero.sprite.parent.addToFront(new Lightning(arcs, null));
				Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
				PixelScene.shake(2, 0.3f);
				for (Char ch : hit){
					ch.damage(weaponRoll(hero, 2f * p), Technique.this);
					if (ch.isAlive()) Buff.prolong(ch, Paralysis.class, 1f);
				}
				hero.sprite.zap(cell);
				Invisibility.dispel();
				hero.spendAndNext(1f);
				return;
			}
		}
	}
}
