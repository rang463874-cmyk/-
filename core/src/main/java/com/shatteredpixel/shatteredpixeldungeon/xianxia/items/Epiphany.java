package com.shatteredpixel.shatteredpixeldungeon.xianxia.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.Art;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.ArtsBook;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.DaoBook;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.SpiritRoot;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.SpiritRoot.Element;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/**
 * Xianxia (0.24.3, owner: the heroes have no talents, so the two talent items get other effects; the effects are Claude's):
 * - potion of divine inspiration = 돈오 (sudden insight): pick an art, its experience fills to the full (the rank trial
 *   opens if the realm allows it).
 * - scroll of metamorphosis = 환골탈태: pick one of the hero's spirit roots and a basic element it doesn't have; the root
 *   becomes that element (the root count and purity stay).
 * Both items are only used up once a choice is made; backing out keeps them.
 */
public class Epiphany {

	// ---- potion of divine inspiration ----

	public static void inspire(final Hero hero, final Item potion) {
		potion.identify();
		final ArtsBook book = ArtsBook.get(hero);
		final Art[] arts = Art.values();
		String[] opts = new String[arts.length];
		boolean any = false;
		for (int i = 0; i < arts.length; i++) {
			opts[i] = Messages.get(Epiphany.class, "art_opt", arts[i].title(), Math.round(book.exp(arts[i])));
			if (book.exp(arts[i]) < Art.MAX_EXP) any = true;
		}
		if (!any) {
			GLog.w(Messages.get(Epiphany.class, "art_none"));
			return;
		}
		GameScene.show(new WndOptions(new ItemSprite(potion), Messages.titleCase(potion.name()),
				Messages.get(Epiphany.class, "art_prompt"), opts) {
			@Override
			protected boolean enabled(int index) {
				return book.exp(arts[index]) < Art.MAX_EXP;
			}

			@Override
			protected void onSelect(int index) {
				if (index < 0 || index >= arts.length) return;
				Art a = arts[index];
				potion.detach(hero.belongings.backpack);
				book.addExp(a, Art.MAX_EXP);
				hero.busy();
				hero.sprite.operate(hero.pos);
				Sample.INSTANCE.play(Assets.Sounds.DRINK);
				Sample.INSTANCE.playDelayed(Assets.Sounds.LEVELUP, 0.3f, 0.7f, 1.2f);
				new Flare(6, 32).color(0xFFFF00, true).show(hero.sprite, 2f);
				GLog.p(Messages.get(Epiphany.class, "art_done", a.title()));
				if (book.readyFor(a)) GLog.h(Messages.get(Epiphany.class, "art_trial"));
				hero.spendAndNext(1f);
			}
		});
	}

	// ---- scroll of metamorphosis ----

	public static void transform(final Hero hero, final Scroll scroll) {
		scroll.identify();
		SpiritRoot root = SpiritRoot.get(hero);
		if (root == null) {
			SpiritRoot.roll(hero);
			root = SpiritRoot.get(hero);
		}
		final ArrayList<Element> own = new ArrayList<>();
		for (Element e : Element.values()) if (root.has(e)) own.add(e);
		final ArrayList<Element> free = new ArrayList<>();
		for (Element e : Element.values()) if (!e.variant() && !root.has(e)) free.add(e);
		if (own.isEmpty() || free.isEmpty()) {
			GLog.w(Messages.get(Epiphany.class, "root_none"));
			return;
		}
		String[] opts = new String[own.size()];
		for (int i = 0; i < own.size(); i++) opts[i] = own.get(i).title();
		GameScene.show(new WndOptions(new ItemSprite(scroll), Messages.titleCase(scroll.name()),
				Messages.get(Epiphany.class, "root_from"), opts) {
			@Override
			protected void onSelect(final int index) {
				if (index < 0 || index >= own.size()) return;
				Game.runOnRenderThread(() -> pickTarget(hero, scroll, own.get(index), free));
			}
		});
	}

	private static void pickTarget(final Hero hero, final Scroll scroll, final Element from, final ArrayList<Element> free) {
		String[] opts = new String[free.size()];
		for (int i = 0; i < free.size(); i++) opts[i] = free.get(i).title();
		GameScene.show(new WndOptions(new ItemSprite(scroll), Messages.titleCase(scroll.name()),
				Messages.get(Epiphany.class, "root_to", from.title()), opts) {
			@Override
			protected void onSelect(int index) {
				if (index < 0 || index >= free.size()) return;
				Element to = free.get(index);
				SpiritRoot r = SpiritRoot.get(hero);
				if (r == null || !r.has(from) || r.has(to)) return;
				scroll.detach(hero.belongings.backpack);
				r.swap(from, to);
				hero.updateHT(false);
				scroll.readAnimation();
				Sample.INSTANCE.play(Assets.Sounds.READ);
				new Flare(6, 32).color(to.color(), true).show(hero.sprite, 2f);
				GLog.p(Messages.get(Epiphany.class, "root_done", from.title(), to.title(), r.rootName()));
				DaoBook book = DaoBook.get(hero);
				if (book.main() != null && book.main().lockReason(hero) != null) {
					GLog.w(Messages.get(Epiphany.class, "root_main", book.main().title()));
				}
			}
		});
	}
}
