/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;

/**
 * The innate fate picker (Destiny), like Project Zomboid's trait screen: good fates on top cost points, bad fates
 * below give points; tap a row to take or drop it, a fate that excludes a taken one replaces it. It can't be closed
 * without confirming, and confirming needs the points at zero or above.
 */
public class WndDestiny extends Window {

	private static final int WIDTH_P = 132, WIDTH_L = 220, BTN_H = 18, GAP = 2;
	private static final int GOOD = 0x66DD66, BAD = 0xFF6655;
	/** 회색, 녹색, 청색, 선(황색), 성(자색), 신(적색), 흉운 */
	static final int[] GRADE_COLOR = {0xBBBBBB, 0x66DD66, 0x55AAFF, 0xFFDD44, 0xCC77FF, 0xFF5544, 0x888888};

	private final Destiny destiny;
	private final EnumSet<Destiny.Fate> picked = EnumSet.noneOf(Destiny.Fate.class);
	private final ArrayList<Row> rows = new ArrayList<>();

	private final RenderedTextBlock pointsText;
	private final Header[] headers = new Header[Destiny.GRADES];
	/** which grades are unfolded; the penalties start open */
	private static final boolean[] open = new boolean[Destiny.GRADES];
	static { open[Destiny.PENALTY] = true; }
	private Component content;
	private ScrollPane pane;
	private float paneTop, paneH;
	private int paneW;
	private final RedButton btnConfirm;

	/** 0.23.5: on the hero select screen; confirming stores the picks in Destiny.pending and starts the run */
	private final Runnable onStart;

	public WndDestiny(Runnable onStart) {
		this(null, onStart);
	}

	public WndDestiny(Destiny destiny) {
		this(destiny, null);
	}

	private WndDestiny(Destiny destiny, Runnable onStart) {
		super();
		this.destiny = destiny;
		this.onStart = onStart;
		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		RenderedTextBlock title = PixelScene.renderTextBlock(Messages.get(this, "title"), 9);
		title.hardlight(TITLE_COLOR);
		title.setPos((width - title.width()) / 2f, 0);
		PixelScene.align(title);
		add(title);
		float pos = title.bottom() + 2 * GAP;

		RenderedTextBlock intro = PixelScene.renderTextBlock(6);
		intro.text(Messages.get(this, "intro", Destiny.START_POINTS), width);
		intro.hardlight(0xBBBBBB);
		intro.setPos(0, pos);
		add(intro);
		pos = intro.bottom() + 2 * GAP;

		pointsText = PixelScene.renderTextBlock(8);
		add(pointsText);
		pointsText.setPos(0, pos);
		float top = pos + 10 + GAP;

		content = new Component();
		for (int g = 0; g < Destiny.GRADES; g++) {
			Header hd = new Header(g, width);
			content.add(hd);
			headers[g] = hd;
		}
		for (Destiny.Fate f : Destiny.Fate.values()) {
			Row r = new Row(f, width);
			content.add(r);
			rows.add(r);
		}

		pane = new ScrollPane(content) {
			@Override
			public void onClick(float x, float y) {
				for (Header hd : headers) {
					if (y >= hd.top() && y < hd.bottom()) {
						open[hd.grade] = !open[hd.grade];
						relayout();
						return;
					}
				}
				for (Row r : rows) {
					if (r.visible && y >= r.top() && y < r.bottom()) {
						toggle(r.fate);
						return;
					}
				}
			}
		};
		add(pane);

		float maxPane = PixelScene.uiCamera.height * 0.85f - top - BTN_H - 2 * GAP;
		paneH = Math.max(60, maxPane);
		paneW = width;

		float btnY = top + paneH + 2 * GAP;
		float bw = (width - 2 * GAP) / 3f;
		RedButton btnRandom = new RedButton(Messages.get(this, "random")) {
			@Override
			protected void onClick() {
				randomize();
			}
		};
		btnRandom.setRect(0, btnY, bw, BTN_H);
		add(btnRandom);
		RedButton btnClear = new RedButton(Messages.get(this, "clear")) {
			@Override
			protected void onClick() {
				picked.clear();
				refresh();
			}
		};
		btnClear.setRect(bw + GAP, btnY, bw, BTN_H);
		add(btnClear);
		btnConfirm = new RedButton(Messages.get(this, "confirm")) {
			@Override
			protected void onClick() {
				if (Destiny.points(picked) < 0) return;
				hide();
				if (WndDestiny.this.destiny != null) {
					WndDestiny.this.destiny.choose(picked);
				} else {
					Destiny.pending = EnumSet.noneOf(Destiny.Fate.class);
					Destiny.pending.addAll(picked);
					if (onStart != null) onStart.run();
				}
			}
		};
		btnConfirm.setRect(2 * (bw + GAP), btnY, bw, BTN_H);
		add(btnConfirm);

		resize(width, (int) (btnY + BTN_H));
		paneTop = top;
		relayout();
		refresh();
	}

	/** places the grade headers and the rows of the open grades */
	private void relayout() {
		float y = 0;
		for (int g = 0; g < Destiny.GRADES; g++) {
			Header hd = headers[g];
			if (g > 0) y += GAP;
			hd.setPos(0, y);
			y = hd.bottom() + 1;
			for (Row r : rows) {
				if (r.fate.grade != g) continue;
				r.visible = r.active = open[g];
				if (!open[g]) continue;
				r.setPos(0, y);
				y = r.bottom() + 1;
			}
		}
		content.setSize(paneW, y);
		pane.setRect(0, paneTop, paneW, paneH);
		pane.scrollTo(0, pane.content().camera.scroll.y); //clamps after a grade folds up
		for (Header hd : headers) hd.refresh();
	}

	private void toggle(Destiny.Fate f) {
		if (picked.contains(f)) {
			picked.remove(f);
		} else {
			picked.removeIf(f::excludes);
			picked.add(f);
		}
		refresh();
	}

	private void randomize() {
		picked.clear();
		ArrayList<Destiny.Fate> all = new ArrayList<>();
		Collections.addAll(all, Destiny.Fate.values());
		Collections.shuffle(all, new java.util.Random(Random.Long()));
		int bad = Random.IntRange(0, 3);
		for (Destiny.Fate f : all) {
			if (bad <= 0) break;
			if (!f.good() && f.v(Destiny.Stat.NOSCORE) == 0 && picked.stream().noneMatch(f::excludes)) {
				picked.add(f);
				bad--;
			}
		}
		for (Destiny.Fate f : all) {
			if (f.good() && picked.stream().noneMatch(f::excludes) && Destiny.points(picked) - f.cost >= 0) {
				picked.add(f);
			}
		}
		refresh();
	}

	private void refresh() {
		int p = Destiny.points(picked);
		pointsText.text(Messages.get(this, "points", p));
		pointsText.hardlight(p >= 0 ? TITLE_COLOR : BAD);
		btnConfirm.enable(p >= 0);
		for (Row r : rows) r.refresh();
		for (Header hd : headers) if (hd != null) hd.refresh();
	}

	@Override
	public void onBackPressed() {
		//in the game a choice has to be made (confirming with nothing picked is fine); on the select screen back cancels
		if (destiny == null) hide();
	}

	private class Header extends Component {

		final int grade;
		private final int rowW;
		private ColorBlock bg;
		private RenderedTextBlock label;

		Header(int grade, int width) {
			super();
			this.grade = grade;
			this.rowW = width;
			label.hardlight(GRADE_COLOR[grade]);
			refresh();
		}

		@Override
		protected void createChildren() {
			bg = new ColorBlock(1, 1, 0xFF2A2A2A);
			add(bg);
			label = PixelScene.renderTextBlock(8);
			add(label);
		}

		@Override
		protected void layout() {
			if (label == null || rowW == 0) return;
			label.setPos(x + 2, y + 3);
			PixelScene.align(label);
			height = 15;
			width = rowW;
			bg.x = x;
			bg.y = y;
			bg.size(rowW, height);
		}

		void refresh() {
			int n = 0, taken = 0;
			for (Destiny.Fate f : Destiny.Fate.values()) {
				if (f.grade != grade) continue;
				n++;
				if (picked.contains(f)) taken++;
			}
			label.text((open[grade] ? "- " : "+ ") + Messages.get(WndDestiny.class, "grade", Messages.get(WndDestiny.class, "grade_" + grade), taken, n));
			layout();
		}
	}

	private class Row extends Component {

		final Destiny.Fate fate;
		private final int rowW;
		private ColorBlock bg;
		private RenderedTextBlock name, cost, desc;

		Row(Destiny.Fate fate, int width) {
			super();
			this.fate = fate;
			this.rowW = width;
			name.text(fate.title());
			cost.text(fate.good() ? "-" + fate.cost : "+" + (-fate.cost));
			cost.hardlight(fate.good() ? GOOD : BAD);
			desc.text(fate.desc(), width - 6);
			layout();
		}

		@Override
		protected void createChildren() {
			bg = new ColorBlock(1, 1, 0xFF4A4030);
			add(bg);
			name = PixelScene.renderTextBlock(7);
			add(name);
			cost = PixelScene.renderTextBlock(7);
			add(cost);
			desc = PixelScene.renderTextBlock(6);
			add(desc);
		}

		@Override
		protected void layout() {
			if (desc == null || rowW == 0) return;
			name.setPos(x + 3, y + 2);
			cost.setPos(x + rowW - cost.width() - 3, y + 2);
			desc.setPos(x + 3, name.bottom() + 1);
			PixelScene.align(name);
			PixelScene.align(cost);
			PixelScene.align(desc);
			height = desc.bottom() + 2 - y;
			width = rowW;
			bg.x = x;
			bg.y = y;
			bg.size(rowW, height);
		}

		void refresh() {
			boolean on = picked.contains(fate);
			boolean blocked = !on && picked.stream().anyMatch(fate::excludes);
			bg.visible = on;
			if (blocked) name.hardlight(0x707070);
			else name.hardlight(GRADE_COLOR[fate.grade]);
			desc.hardlight(blocked ? 0x606060 : 0xAAAAAA);
		}
	}
}
