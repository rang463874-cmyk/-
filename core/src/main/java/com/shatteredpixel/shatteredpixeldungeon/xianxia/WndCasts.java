package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.CultivationManual;

import java.util.ArrayList;

/** the manual's technique list: tap = cast, long press = put on / take off the spell quickslots (QuickCastBar) */
public class WndCasts extends Window {

	private static final int WIDTH_P = 120, WIDTH_L = 144, BTN = 18, GAP = 2;
	private static final int QUICK = 0xFFFF44, QUICK_DIM = 0x99882A, DIM = 0x888888;

	private final RenderedTextBlock note;

	public WndCasts(final Hero hero, final Item manual) {
		super();
		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;
		Qi qi = Qi.get(hero);
		DaoBook book = DaoBook.get(hero);

		IconTitle title = new IconTitle(new ItemSprite(manual), manual.name());
		title.setRect(0, 0, width, 0);
		add(title);
		float pos = title.bottom() + 2 * GAP;

		RenderedTextBlock msg = PixelScene.renderTextBlock(6);
		msg.text(Messages.get(CultivationManual.class, "pick", qi.kind().title(), qi.current(), qi.max()), width);
		msg.setPos(0, pos);
		add(msg);
		pos = msg.bottom() + GAP;

		note = PixelScene.renderTextBlock(6);
		note.text(Messages.get(this, "hint", QuickCasts.MAX), width);
		note.hardlight(0xAAAAAA);
		note.setPos(0, pos);
		add(note);
		pos = note.bottom() + 2 * GAP;

		ArrayList<QuickCasts.Entry> rows = new ArrayList<>();
		ArrayList<String> labels = new ArrayList<>();
		for (Technique t : Technique.known(hero)) {
			rows.add(new QuickCasts.Entry(t, null));
			labels.add(Messages.get(CultivationManual.class, "option", t.title(), t.cost, qi.kind().title()));
		}
		for (Spell s : book.slottedSpells()) {
			rows.add(new QuickCasts.Entry(null, s));
			int cd = book.cooldown(s);
			labels.add(cd > 0 ? Messages.get(CultivationManual.class, "option_cd", s.title(), cd)
					: Messages.get(CultivationManual.class, "option_spell", s.title(), s.cost, qi.kind().title()));
		}

		for (int i = 0; i < rows.size(); i++) {
			final QuickCasts.Entry e = rows.get(i);
			final boolean usable = e.usable(hero);
			RedButton btn = new RedButton(labels.get(i)) {
				@Override
				protected void onClick() {
					hide();
					e.use(hero); //warns by itself when it can't be cast yet
				}

				@Override
				protected void onRightClick() {
					onLongClick();
				}

				@Override
				protected boolean onLongClick() {
					int r = QuickCasts.toggle(hero, e.key());
					if (r == 0) {
						note.text(Messages.get(WndCasts.class, "full", QuickCasts.MAX), (int) note.maxWidth());
						note.hardlight(0xFF6644);
					} else {
						note.text(Messages.get(WndCasts.class, r > 0 ? "added" : "removed", e.title()), (int) note.maxWidth());
						note.hardlight(0xAAAAAA);
						textColor(color(r > 0, usable));
					}
					QuickCastBar.refreshNow();
					return true;
				}
			};
			btn.multiline = true;
			btn.textColor(color(QuickCasts.has(hero, e.key()), usable));
			add(btn);
			btn.setRect(0, pos, width - BTN, BTN);
			IconButton info = new IconButton(Icons.get(Icons.INFO)) {
				@Override
				protected void onClick() {
					GameScene.show(new WndTitledMessage(new ItemSprite(manual), e.title(), e.desc(hero)));
				}
			};
			info.setRect(width - BTN, pos, BTN, BTN);
			add(info);
			pos += BTN + GAP;
		}
		resize(width, (int) (pos - GAP));
	}

	private static int color(boolean quick, boolean usable) {
		if (quick) return usable ? QUICK : QUICK_DIM;
		return usable ? 0xFFFFFF : DIM;
	}
}
