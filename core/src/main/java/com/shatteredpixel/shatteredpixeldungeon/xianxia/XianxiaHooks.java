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
		if (h != null && h.isAlive()) book(h).train(a, mult);
	}

	public static void train(Art a){
		train(a, 1f);
	}

	private static float power(Hero h, Art a){
		return book(h).power(a);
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
		return 1f + 0.04f * power(h, weaponArt(h));
	}

	//Hero.damageRoll
	public static int heroDamage(Hero h, int dmg){
		float d = dmg * (1f + 0.06f * power(h, weaponArt(h)));
		if (h.buff(Injury.class) != null) d *= Injury.DAMAGE_FACTOR;
		return Math.round(d);
	}

	//Hero.attackProc: a hit landed
	public static void onHeroHit(Hero h, Char enemy, int damage){
		Art a = weaponArt(h);
		book(h).train(a, 1f);

		float blood = power(h, Art.BLOOD);
		if (blood > 0 && damage > 0 && a != Art.HIDDEN_WEAPON && h.HP < h.HT){
			int heal = Math.min(h.HT - h.HP, Math.round(damage * 0.02f * blood));
			if (heal > 0){
				h.HP += heal;
				if (h.sprite != null){
					h.sprite.emitter().burst(Speck.factory(Speck.HEALING), 1);
					h.sprite.showStatusWithIcon(CharSprite.POSITIVE, Integer.toString(heal), com.shatteredpixel.shatteredpixeldungeon.effects.FloatingText.HEALING);
				}
			}
		}
		if (h.HP < h.HT/2 && damage > 0){
			book(h).train(Art.BLOOD, 1f);
		}
	}

	//========== arts: defense ==========

	//Hero.defenseSkill
	public static float evasionMult(Hero h){
		return 1f + 0.04f * power(h, Art.MOVEMENT);
	}

	//Hero.drRoll
	public static int drBonus(Hero h){
		float p = power(h, Art.GUARD);
		return p <= 0 ? 0 : Random.IntRange(0, Math.round(p));
	}

	//Hero.defenseProc: struck by an enemy
	public static void onHeroStruck(Hero h, Char enemy, int damage){
		if (damage > 0 && h.belongings.armor() != null){
			book(h).train(Art.GUARD, 1f);
		}
	}

	//Char.attack miss branch
	public static void onMiss(Char attacker, Char defender){
		if (defender == hero() && attacker != null && attacker.alignment == Char.Alignment.ENEMY){
			train(Art.MOVEMENT);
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
		return dmg * (1f + 0.06f * power(h, Art.BEAST));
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
		int shield = Math.round(3 * p);
		if (shield > 0){
			Buff.affect(h, Barrier.class).setShield(shield);
		}
	}

	//Potion.drink
	public static void onPotionDrunk(Hero h){
		float p = power(h, Art.ALCHEMY);
		book(h).train(Art.ALCHEMY, 1f);
		int heal = Math.min(h.HT - h.HP, Math.round(h.HT * 0.03f * p));
		if (heal > 0){
			h.HP += heal;
			if (h.sprite != null) h.sprite.emitter().burst(Speck.factory(Speck.HEALING), 2);
		}
	}

	//AlchemyScene.craftItem
	public static void onCraft(){
		train(Art.ALCHEMY, 1.25f);
	}

	//Level.discover (a hidden trap found), Runestone.onThrow, InventoryStone.activate
	public static void onFormation(){
		train(Art.FORMATION);
	}
}
