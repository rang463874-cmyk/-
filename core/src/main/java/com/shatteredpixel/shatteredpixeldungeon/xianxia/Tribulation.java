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
public class Tribulation extends Buff {

	public static final int RADIUS = 3;

	{
		type = buffType.NEUTRAL;
		announced = true;
	}

	private int wave;
	private int waves;
	private int[] marked;
	private int markedDepth;
	private int realm;
	private boolean ascension;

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

	private void mark(Hero hero){
		ArrayList<Integer> cells = new ArrayList<>();
		for (int c = 0; c < Dungeon.level.length(); c++){
			if (c != hero.pos
					&& Dungeon.level.distance(c, hero.pos) <= RADIUS
					&& !Dungeon.level.solid[c]
					&& Dungeon.level.insideMap(c)){
				cells.add(c);
			}
		}
		Random.shuffle(cells);
		int n = Math.min(markCount(), Math.round(cells.size() * 0.45f));
		marked = new int[n + 1];
		marked[0] = hero.pos;
		for (int i = 0; i < n; i++) marked[i+1] = cells.get(i);
		markedDepth = Dungeon.depth;
		showMarks();
	}

	private void showMarks(){
		if (marked == null) return;
		for (int c : marked){
			TargetedCell tc = GameScene.targetedCell(c, 1);
			if (tc != null) tc.hardlight(1f, 1f, 0.3f);
		}
	}

	//false when the tribulation failed
	private boolean strike(Hero hero){
		int dmg = Math.max(1, Math.round(hero.HT * strikePercent() * Rebirth.tribulationMult()
				* Origin.tribulationMult(hero) * Destiny.tribulationMult(hero) * XianxiaChallenges.tribulationMult()
				* com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.BreakAid.factor(hero)));
		ArrayList<Lightning.Arc> arcs = new ArrayList<>();
		for (int c : marked){
			PointF to = DungeonTilemap.tileCenterToWorld(c);
			arcs.add(new Lightning.Arc(new PointF(to.x + Random.Float(-6, 6), to.y - 80), to));
		}
		if (hero.sprite != null && hero.sprite.parent != null){
			hero.sprite.parent.addToFront(new Lightning(arcs, null));
		}
		Sample.INSTANCE.play(Assets.Sounds.LIGHTNING);
		PixelScene.shake(1, 0.2f);

		boolean dodged = true;
		for (int c : marked){
			Char ch = Actor.findChar(c);
			if (ch == null) continue;
			if (ch == hero){
				dodged = false;
				if (com.shatteredpixel.shatteredpixeldungeon.xianxia.items.Elixir.TribulationWard.absorb(hero)) continue;
				if (dmg >= hero.HP + hero.shielding()){
					fail(hero);
					return false;
				}
				hero.damage(dmg, this);
			} else if (ch.isAlive()){
				ch.damage(dmg, this);
			}
		}
		marked = null;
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
	}
}
