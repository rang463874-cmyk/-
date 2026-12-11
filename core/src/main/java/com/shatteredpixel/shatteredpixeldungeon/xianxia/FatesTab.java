/*
 * Xianxia Dungeon, a mod of Shattered Pixel Dungeon (GPLv3).
 */

package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

/**
 * Xianxia (0.23.4, owner): the hero window's tab of the starting traits: the spirit root, the origin and every innate
 * fate (name in its grade's colour, the page's line and the game effects), in a scrolling list.
 */
public class FatesTab extends Component {

	private RenderedTextBlock header;
	private ScrollPane pane;
	private Component content;
	private final ArrayList<RenderedTextBlock> blocks = new ArrayList<>();
	private final ArrayList<Float> gaps = new ArrayList<>();

	@Override
	protected void createChildren() {
		header = PixelScene.renderTextBlock(Messages.get(FatesTab.class, "title"), 9);
		header.hardlight(Window.TITLE_COLOR);
		add(header);
		content = new Component();
		pane = new ScrollPane(content);
		add(pane);
	}

	private void block(String text, int size, int color, float gapBefore) {
		RenderedTextBlock t = PixelScene.renderTextBlock(size);
		t.text(text);
		if (color >= 0) t.hardlight(color);
		content.add(t);
		blocks.add(t);
		gaps.add(gapBefore);
	}

	/** builds the list; call once the tab has its size */
	public void refresh() {
		for (RenderedTextBlock b : blocks) b.destroy();
		content.clear();
		blocks.clear();
		gaps.clear();
		Hero h = Dungeon.hero;
		if (h == null) return;

		SpiritRoot root = SpiritRoot.get(h);
		if (root != null) block(root.summary(), 6, -1, 0);
		Origin origin = h.buff(Origin.class);
		if (origin != null && origin.chosen) block(origin.summary(), 6, -1, 6);

		block(Messages.get(FatesTab.class, "fates"), 8, Window.TITLE_COLOR, 8);
		Destiny d = h.buff(Destiny.class);
		if (d == null || !d.chosen || d.fates.isEmpty()) {
			block(Messages.get(FatesTab.class, d != null && !d.chosen ? "unchosen" : "none"), 6, 0xAAAAAA, 2);
		} else {
			for (Destiny.Fate f : d.fates) {
				block(f.title(), 7, WndDestiny.GRADE_COLOR[f.grade], 4);
				block(f.desc(), 6, 0xCCCCCC, 1);
			}
		}
		if (camera() != null) layout();
	}

	@Override
	protected void layout() {
		header.setPos(x + (width - header.width()) / 2f, y + 2);
		PixelScene.align(header);
		float top = header.bottom() + 4;
		float pos = 0;
		for (int i = 0; i < blocks.size(); i++) {
			RenderedTextBlock b = blocks.get(i);
			b.maxWidth((int) width - 4);
			pos += gaps.get(i);
			b.setPos(2, pos);
			PixelScene.align(b);
			pos = b.bottom();
		}
		content.setSize(width, pos + 2);
		pane.setRect(x, top, width, y + height - top);
	}
}
