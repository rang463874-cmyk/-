/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia.items;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Charm;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Dread;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Earthroot;
import com.shatteredpixel.shatteredpixeldungeon.plants.Icecap;
import com.shatteredpixel.shatteredpixeldungeon.plants.Mageroyal;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sorrowmoss;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.DaoBook;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Qi;

import java.util.ArrayList;

/**
 * Xianxia 0.14: what the lower realm's growth monsters drop (owner's design book, section 3): an alchemy material,
 * a pill and a treasure material each. Materials go into the pot with a herb seed and make that monster's pill
 * (a refined material, which only falls when the hero's realm is two or more above the monster's, makes two);
 * treasure materials temper a treasure (Treasure refinement).
 */
public class MonsterLoot {

	// ======== alchemy materials (연단 재료) ========

	public static abstract class Material extends Item {
		{
			stackable = true;
		}

		protected abstract int icon();

		@Override public int image() { return ItemSpriteSheet.MONSTER_LOOT + icon(); }
		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
		@Override public int value() { return 15 * quantity * (1 + level()); }

		/** the purer kind: level 1 */
		public Material refine() { level(1); return this; }
		public boolean refined() { return level() > 0; }

		@Override
		public String name() {
			return refined() ? Messages.get(MonsterLoot.class, "refined", super.name()) : super.name();
		}

		@Override
		public String desc() {
			String s = Messages.get(this, "desc");
			if (refined()) s += "\n\n" + Messages.get(MonsterLoot.class, "refined_desc");
			return s;
		}

		@Override
		public ItemSprite.Glowing glowing() {
			return refined() ? new ItemSprite.Glowing(0xFFFFCC) : null;
		}
	}

	/** 거친 화혈초 (산적 수련생) */
	public static class BloodGrass extends Material { @Override protected int icon() { return 0; } }
	/** 만년 목심수액 (목령 덩굴괴) */
	public static class HeartSap extends Material { @Override protected int icon() { return 1; } }
	/** 영기 응축 호미 분말 (식기 요호) */
	public static class FoxTailPowder extends Material { @Override protected int icon() { return 2; } }
	/** 흑철 골수 (철갑 웅괴) */
	public static class IronMarrow extends Material { @Override protected int icon() { return 3; } }
	/** 몽환 영초 (환영 술사) */
	public static class DreamHerb extends Material { @Override protected int icon() { return 4; } }

	// ======== treasure materials (법보 소재) ========

	public static abstract class ForgeMaterial extends Item {
		public static final String AC_TEMPER = "TEMPER";

		{
			stackable = true;
			defaultAction = AC_TEMPER;
		}

		protected abstract int icon();
		/** refinement steps it gives a treasure */
		protected abstract int grade();

		@Override public int image() { return ItemSpriteSheet.MONSTER_LOOT + 5 + icon(); }
		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
		@Override public int value() { return 30 * grade() * quantity * (1 + level()); }

		public ForgeMaterial refine() { level(1); return this; }
		public boolean refined() { return level() > 0; }

		public int steps() { return (1 + grade()) * (refined() ? 2 : 1); }

		@Override
		public String name() {
			return refined() ? Messages.get(MonsterLoot.class, "refined", super.name()) : super.name();
		}

		@Override
		public String desc() {
			String s = Messages.get(this, "desc") + "\n\n" + Messages.get(ForgeMaterial.class, "use", steps());
			if (refined()) s += "\n\n" + Messages.get(MonsterLoot.class, "refined_desc");
			return s;
		}

		@Override
		public ItemSprite.Glowing glowing() {
			return refined() ? new ItemSprite.Glowing(0xFFFFCC) : null;
		}

		@Override
		public ArrayList<String> actions(Hero hero) {
			ArrayList<String> a = super.actions(hero);
			a.add(AC_TEMPER);
			return a;
		}

		@Override
		public String actionName(String action, Hero hero) {
			if (action.equals(AC_TEMPER)) return Messages.get(ForgeMaterial.class, "ac_temper");
			return super.actionName(action, hero);
		}

		@Override
		public void execute(Hero hero, String action) {
			super.execute(hero, action);
			if (!action.equals(AC_TEMPER)) return;
			final ForgeMaterial self = this;
			GameScene.selectItem(new WndBag.ItemSelector() {
				@Override public String textPrompt() { return Messages.get(ForgeMaterial.class, "prompt"); }
				@Override public boolean itemSelectable(Item item) {
					return item instanceof Treasure && item.level() < ((Treasure) item).cap();
				}
				@Override public void onSelect(Item item) {
					if (!(item instanceof Treasure)) return;
					self.temper(hero, (Treasure) item);
				}
			});
		}

		void temper(Hero hero, Treasure t) {
			int before = t.level();
			for (int i = 0; i < steps() && t.level() < t.cap(); i++) t.temperStep(hero);
			detach(hero.belongings.backpack);
			GLog.p(Messages.get(ForgeMaterial.class, "tempered", t.name(), t.level() - before));
			if (hero.sprite != null) {
				hero.sprite.operate(hero.pos);
				hero.sprite.emitter().burst(Speck.factory(Speck.STAR), 6);
			}
			hero.spendAndNext(1f);
			updateQuickslot();
		}
	}

	/** 조악한 철검편 (산적 수련생) */
	public static class SwordShard extends ForgeMaterial { @Override protected int icon() { return 0; } @Override protected int grade() { return 1; } }
	/** 강인한 목령 등나무 (목령 덩굴괴) */
	public static class SpiritRattan extends ForgeMaterial { @Override protected int icon() { return 1; } @Override protected int grade() { return 1; } }
	/** 요호 미혹의 구슬 (식기 요호) */
	public static class FoxPearl extends ForgeMaterial { @Override protected int icon() { return 2; } @Override protected int grade() { return 2; } }
	/** 두꺼운 철갑 판금 (철갑 웅괴) */
	public static class IronPlate extends ForgeMaterial { @Override protected int icon() { return 3; } @Override protected int grade() { return 2; } }
	/** 허상 수정 조각 (환영 술사) */
	public static class PhantomCrystal extends ForgeMaterial { @Override protected int icon() { return 4; } @Override protected int grade() { return 3; } }

	// ======== pills (영약) ========

	/** 하급 기혈단: a little HP, stops bleeding */
	public static class QiBloodPill extends Elixir {
		@Override protected int icon() { return 38; }
		@Override protected void take(Hero h) {
			healBy(h, Math.round(h.HT * 0.15f * potency(h)));
			Buff.detach(h, Bleeding.class);
		}
	}

	/** 청목 해독환: cures poison, a little qi */
	public static class GreenwoodAntidote extends Elixir {
		@Override protected int icon() { return 39; }
		@Override protected void take(Hero h) {
			Buff.detach(h, Poison.class);
			Buff.detach(h, Ooze.class);
			Buff.detach(h, com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corrosion.class);
			Qi q = Qi.get(h);
			q.gain(q.max() * 0.15f * potency(h));
			if (h.sprite != null) h.sprite.emitter().burst(Speck.factory(Speck.HEALING), 3);
		}
	}

	/** 축기 영기단: qi to full, the mind steadied */
	public static class SpiritQiPill extends Elixir {
		@Override protected int icon() { return 40; }
		@Override protected void take(Hero h) {
			Qi.get(h).refill();
			Buff.detach(h, Vertigo.class);
			Buff.detach(h, Amok.class);
			Buff.detach(h, com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.LowerMobs.HeartDemonDaze.class);
			if (h.sprite != null) h.sprite.emitter().burst(Speck.factory(Speck.BLUE_LIGHT), 6);
		}
	}

	/** 현무 단체단: a tempered body: less damage from blows, can't be knocked back */
	public static class TemperPill extends Elixir {
		@Override protected int icon() { return 41; }
		@Override protected void take(Hero h) {
			Buff.prolong(h, Tempered.class, Tempered.DURATION * potency(h));
			if (h.sprite != null) h.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 6);
		}
	}

	public static class Tempered extends Elixir.PillBuff {
		public static final float DURATION = 30f;
		@Override protected float full() { return DURATION; }
		@Override public int icon() { return BuffIndicator.ARMOR; }
		@Override public void tintIcon(com.watabou.noosa.Image icon) { icon.hardlight(0.3f, 0.5f, 0.4f); }
		/** XianxiaHooks.heroDamageTaken: blows from monsters x0.75 */
		public static int taken(Hero h, int dmg, Object src) {
			return h.buff(Tempered.class) != null && src instanceof Char ? Math.round(dmg * 0.75f) : dmg;
		}
	}

	/** 청심 영혼단: clears confusion and the heart demon, shortens spell cooldowns */
	public static class ClearSoulPill extends Elixir {
		@Override protected int icon() { return 42; }
		@Override protected void take(Hero h) {
			Buff.detach(h, Vertigo.class);
			Buff.detach(h, Amok.class);
			Buff.detach(h, Terror.class);
			Buff.detach(h, Dread.class);
			Buff.detach(h, Charm.class);
			Buff.detach(h, com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.LowerMobs.HeartDemonDaze.class);
			Buff.detach(h, com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.LowerMobs.CurseDoll.class);
			DaoBook b = h.buff(DaoBook.class);
			if (b != null) b.shorten(Math.round(5 * potency(h)));
			if (h.sprite != null) h.sprite.emitter().burst(Speck.factory(Speck.CALM), 6);
		}
	}

	// ======== recipes: material + herb seed -> its pill (a refined material makes two) ========

	/** 만년 고왕의 내단 (4.4): the gu king's inner core; refined into the body: poison can't take hold, more qi, full health */
	public static class GuKingCore extends Item {
		public static final String AC_REFINE = "REFINE";
		{
			stackable = true;
			defaultAction = AC_REFINE;
		}
		@Override public int image() { return ItemSpriteSheet.MONSTER_LOOT + 10; }
		@Override public boolean isUpgradable() { return false; }
		@Override public boolean isIdentified() { return true; }
		@Override public int value() { return 300 * quantity; }
		@Override public ItemSprite.Glowing glowing() { return new ItemSprite.Glowing(0xFFD040); }
		@Override
		public ArrayList<String> actions(Hero hero) {
			ArrayList<String> a = super.actions(hero);
			a.add(AC_REFINE);
			return a;
		}
		@Override
		public String actionName(String action, Hero hero) {
			if (action.equals(AC_REFINE)) return Messages.get(this, "ac_refine");
			return super.actionName(action, hero);
		}
		@Override
		public void execute(Hero hero, String action) {
			super.execute(hero, action);
			if (!action.equals(AC_REFINE)) return;
			detach(hero.belongings.backpack);
			Buff.affect(hero, Elixir.PoisonWard.class);
			Buff.detach(hero, Poison.class);
			Elixir.QiCap cap = Buff.affect(hero, Elixir.QiCap.class);
			cap.amount += 10;
			hero.HP = hero.HT;
			Qi q = Qi.get(hero);
			if (q != null) q.refill();
			if (hero.sprite != null) hero.sprite.emitter().burst(Speck.factory(Speck.HEALING), 8);
			GLog.p(Messages.get(this, "refined_in"));
			hero.spendAndNext(1f);
		}
	}

	public static class MaterialRecipe extends Elixir.PillRecipe {
		MaterialRecipe(Class<? extends Item> material, Class<? extends Item> seed, int cost, Class<? extends Item> out) {
			super(material, seed, cost, out);
		}

		@Override
		public Item brew(ArrayList<Item> ingredients) {
			boolean pure = false;
			for (Item i : ingredients) if (i instanceof Material && ((Material) i).refined()) pure = true;
			Item res = super.brew(ingredients);
			if (res != null && pure) res.quantity(res.quantity() + 1);
			return res;
		}
	}

	public static Recipe[] recipes() {
		return new Recipe[]{
				new MaterialRecipe(BloodGrass.class, Sungrass.Seed.class, 1, QiBloodPill.class),
				new MaterialRecipe(HeartSap.class, Sorrowmoss.Seed.class, 2, GreenwoodAntidote.class),
				new MaterialRecipe(FoxTailPowder.class, Mageroyal.Seed.class, 3, SpiritQiPill.class),
				new MaterialRecipe(IronMarrow.class, Earthroot.Seed.class, 3, TemperPill.class),
				new MaterialRecipe(DreamHerb.class, Icecap.Seed.class, 4, ClearSoulPill.class),
		};
	}

	/** one monster's drop: material 25%, pill 12%, treasure material 10% (x the realm bonus); refined ones at 2+ realms */
	public static void drop(com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.LowerMob m, int realmDiff,
							Class<? extends Material> mat, Class<? extends Elixir> pill, Class<? extends ForgeMaterial> forge) {
		float mult = com.shatteredpixel.shatteredpixeldungeon.xianxia.RealmSuppression.dropMult(realmDiff);
		boolean pure = realmDiff >= 2 && com.watabou.utils.Random.Float() < 0.3f;
		try {
			if (com.watabou.utils.Random.Float() < 0.25f * mult) {
				Material it = mat.newInstance();
				if (pure) it.refine();
				m.dropItem(it);
			}
			if (com.watabou.utils.Random.Float() < 0.12f * mult) m.dropItem(pill.newInstance());
			if (com.watabou.utils.Random.Float() < 0.10f * mult) {
				ForgeMaterial it = forge.newInstance();
				if (pure) it.refine();
				m.dropItem(it);
			}
		} catch (Exception ignored) {
		}
	}

	/** 0.18: any treasure material (the gimmick rooms' prizes) */
	public static ForgeMaterial randomForge() {
		Class<?>[] pool = {SwordShard.class, SpiritRattan.class, FoxPearl.class, IronPlate.class, PhantomCrystal.class};
		try {
			return (ForgeMaterial) com.watabou.utils.Random.element(pool).newInstance();
		} catch (Exception e) {
			return null;
		}
	}

	static boolean onDungeon() {
		return Dungeon.level != null;
	}
}
