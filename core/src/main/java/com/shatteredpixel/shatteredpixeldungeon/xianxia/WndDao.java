/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTabbed;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

/**
 * Xianxia: the methods and spells window (공법·법술), opened from the cultivation manual. Tab 1 lists every
 * cultivation method (tap: details, make it the main method), tab 2 every spell (tap: details, put it in a slot or
 * take it out). Locked entries say why.
 */
public class WndDao extends WndTabbed {

	private static final int WIDTH = 130;
	private static final int HEIGHT = 170;

	public static int lastIdx = 0;

	private ListTab methods, spells;

	public WndDao() {
		super();
		resize(WIDTH, HEIGHT);

		methods = new ListTab(true);
		add(methods);
		methods.setRect(0, 0, WIDTH, HEIGHT);
		spells = new ListTab(false);
		add(spells);
		spells.setRect(0, 0, WIDTH, HEIGHT);

		add(new LabeledTab(Messages.get(WndDao.class, "tab_methods")) {
			@Override
			protected void select(boolean value) {
				super.select(value);
				if (selected) lastIdx = 0;
				methods.visible = methods.active = selected;
				if (selected) methods.refresh();
			}
		});
		add(new LabeledTab(Messages.get(WndDao.class, "tab_spells")) {
			@Override
			protected void select(boolean value) {
				super.select(value);
				if (selected) lastIdx = 1;
				spells.visible = spells.active = selected;
				if (selected) spells.refresh();
			}
		});
		layoutTabs();
		select(lastIdx);
	}

	private class ListTab extends Component {

		private static final int ROW_H = 15;

		private final boolean isMethods;
		private RenderedTextBlock header;
		private ScrollPane pane;
		private Component content;
		private ArrayList<Row> rows = new ArrayList<>();

		ListTab(boolean isMethods) {
			super();
			this.isMethods = isMethods;
			if (isMethods) {
				for (Gongfa g : Gongfa.values()) addRow(new Row(g, null));
			} else {
				for (Spell s : Spell.values()) addRow(new Row(null, s));
			}
		}

		private void addRow(Row r) {
			content.add(r);
			rows.add(r);
		}

		@Override
		protected void createChildren() {
			header = PixelScene.renderTextBlock(6);
			add(header);
			content = new Component();
			pane = new ScrollPane(content) {
				@Override
				public void onClick(float x, float y) {
					for (Row r : rows) {
						if (y >= r.top() && y < r.bottom()) {
							r.onClick();
							return;
						}
					}
				}
			};
			add(pane);
		}

		void refresh() {
			Hero h = Dungeon.hero;
			if (h == null) return;
			DaoBook book = DaoBook.get(h);
			SpiritRoot root = SpiritRoot.get(h);
			String rootText = root == null ? "-" : root.shortName();
			if (isMethods) {
				Gongfa m = book.main();
				header.text(Messages.get(WndDao.class, "header_methods", rootText,
						m == null ? "-" : m.title(), m == null ? 0 : book.layer(m), Gongfa.layerCap(h)));
			} else {
				header.text(Messages.get(WndDao.class, "header_spells", rootText, book.slottedCount(), DaoBook.slots(h)));
			}
			for (Row r : rows) r.refresh(h, book);
			//usable first, then known but locked, then the ones still to find
			rows.sort((x, y) -> Integer.compare(x.order(h, book), y.order(h, book)));
			layout();
		}

		@Override
		protected void layout() {
			header.maxWidth((int) width - 2);
			header.setPos(x + 1, y + 1);
			PixelScene.align(header);
			float top = header.bottom() + 3;
			pane.setRect(x, top, width, y + height - top);
			float pos = 0;
			for (Row r : rows) {
				r.setRect(0, pos, width, ROW_H);
				pos += ROW_H;
			}
			content.setSize(width, pos);
			pane.setSize(width, pane.height());
		}

		private class Row extends Component {

			private final Gongfa method;
			private final Spell spell;
			private RenderedTextBlock name, info;
			private ColorBlock line;

			Row(Gongfa method, Spell spell) {
				super();
				this.method = method;
				this.spell = spell;
			}

			@Override
			protected void createChildren() {
				name = PixelScene.renderTextBlock(7);
				add(name);
				info = PixelScene.renderTextBlock(6);
				add(info);
				line = new ColorBlock(1, 1, 0xFF222222);
				add(line);
			}

			int order(Hero h, DaoBook book) {
				boolean known = method != null ? book.knows(method) : book.knows(spell);
				if (!known) return 2;
				return (method != null ? method.learnable(h) : spell.learnable(h)) ? 0 : 1;
			}

			void refresh(Hero h, DaoBook book) {
				SpiritRoot.Element el = method != null ? method.element : spell.element;
				boolean known = method != null ? book.knows(method) : book.knows(spell);
				boolean open = known && (method != null ? method.learnable(h) : spell.learnable(h));
				name.text((method != null ? method.title() : spell.title()));
				if (!open) name.hardlight(0x707070);
				else if (el != null) name.hardlight(el.color());
				else name.hardlight(0xFFFFFF);
				String grade = Gongfa.gradeName(method != null ? method.grade : spell.grade);
				if (method != null) {
					if (book.main() == method) {
						info.text(Messages.get(WndDao.class, "row_main", book.layer(method)));
						info.hardlight(Window.TITLE_COLOR);
					} else if (open) {
						info.text(Messages.get(WndDao.class, "row_method", grade, book.layer(method)));
						info.resetColor();
					} else {
						info.text(Messages.get(WndDao.class, known ? "row_locked" : "row_unknown", grade));
						info.hardlight(0x707070);
					}
				} else {
					if (book.slotted(spell) && open) {
						info.text(Messages.get(WndDao.class, "row_slotted", grade, Math.round(spell.efficiency(h) * 100)));
						info.hardlight(Window.TITLE_COLOR);
					} else if (open) {
						info.text(Messages.get(WndDao.class, "row_spell", grade, Math.round(spell.efficiency(h) * 100)));
						info.resetColor();
					} else {
						info.text(Messages.get(WndDao.class, known ? "row_locked" : "row_unknown", grade));
						info.hardlight(0x707070);
					}
				}
			}

			@Override
			protected void layout() {
				name.setPos(x + 2, y + (height - name.height()) / 2);
				PixelScene.align(name);
				info.setPos(x + width - info.width() - 2, y + (height - info.height()) / 2 + 1);
				PixelScene.align(info);
				line.x = x;
				line.y = y + height - 1;
				line.size(width, 1);
			}

			void onClick() {
				final Hero h = Dungeon.hero;
				if (h == null) return;
				final DaoBook book = DaoBook.get(h);
				if (method != null) showMethod(h, book);
				else showSpell(h, book);
			}

			private void showMethod(final Hero h, final DaoBook book) {
				int layer = book.layer(method);
				StringBuilder msg = new StringBuilder(method.flavor());
				msg.append("\n\n").append(Messages.get(WndDao.class, "m_info",
						method.element == null ? Messages.get(Spell.class, "el_none") : method.element.title(),
						Gongfa.gradeName(method.grade), Messages.get(Gongfa.class, "trait_" + method.trait.name().toLowerCase())));
				if (method.cls != null) msg.append("\n").append(Messages.get(WndDao.class, "m_class", method.cls.title()));
				msg.append("\n").append(Messages.get(WndDao.class, "m_layer", layer, Gongfa.layerCap(h),
						(int) book.exp(method), method.layerNeed(layer)));
				msg.append("\n").append(Messages.get(WndDao.class, "m_eff", Math.round(method.efficiency(h, layer) * 100),
						Math.round(Gongfa.gradeMult(method.grade) * 100), Math.round(Gongfa.layerMult(layer) * 100),
						Math.round(method.rootMult(h) * 100)));
				msg.append("\n\n").append(DaoBook.effectText(h, method, layer));
				String lock = book.knows(method) ? method.lockReason(h) : Messages.get(WndDao.class, "need_manual");
				final boolean canPick = lock == null && book.main() != method;
				if (lock != null) msg.append("\n\n").append(lock);
				else if (book.main() == method) msg.append("\n\n").append(Messages.get(WndDao.class, "m_is_main"));
				String[] opts = canPick ? new String[]{Messages.get(WndDao.class, "make_main")} : new String[0];
				GameScene.show(new WndOptions(method.title(), msg.toString(), opts) {
					@Override
					protected void onSelect(int index) {
						if (!canPick) return;
						if (h.visibleEnemies() > 0) {
							GLog.w(Messages.get(WndDao.class, "enemies_near"));
							return;
						}
						book.setMain(h, method);
						ListTab.this.refresh();
					}
				});
			}

			private void showSpell(final Hero h, final DaoBook book) {
				StringBuilder msg = new StringBuilder(spell.desc(h));
				String lock = book.knows(spell) ? spell.lockReason(h) : Messages.get(WndDao.class, "need_slip");
				final boolean slotted = book.slotted(spell);
				if (lock != null) msg.append("\n\n").append(lock);
				if (spell.freeSlot()) msg.append("\n\n").append(Messages.get(WndDao.class, "free_slot")); //0.22
				String[] opts = (lock != null && !slotted) || spell.freeSlot() ? new String[0]
						: new String[]{Messages.get(WndDao.class, slotted ? "unslot" : "slot")};
				GameScene.show(new WndOptions(spell.title(), msg.toString(), opts) {
					@Override
					protected void onSelect(int index) {
						if (!book.toggle(spell)) {
							GLog.w(Messages.get(WndDao.class, "slots_full", DaoBook.slots(h)));
						}
						ListTab.this.refresh();
					}
				});
			}
		}
	}
}
