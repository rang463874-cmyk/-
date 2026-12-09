package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.Button;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.CultivationManual;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Game;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

/** up to four technique/spell buttons right above the quickslot toolbar (GameScene keeps it in place) */
public class QuickCastBar extends Component {

	public static final int SIZE = 20, GAP = 2;

	private static QuickCastBar instance;

	private final ArrayList<Slot> slots = new ArrayList<>();
	private String shown = null;
	private float timer = 0;

	public QuickCastBar() {
		super();
		instance = this;
	}

	@Override
	public synchronized void destroy() {
		super.destroy();
		if (instance == this) instance = null;
	}

	public static void refreshNow() {
		if (instance != null) instance.refresh();
	}

	public float barWidth() {
		return slots.isEmpty() ? 0 : slots.size() * (SIZE + GAP) - GAP;
	}

	/** room taken above the toolbar */
	public float barHeight() {
		return slots.isEmpty() ? 0 : SIZE + GAP;
	}

	public void refresh() {
		Hero h = Dungeon.hero;
		if (h == null) return;
		ArrayList<QuickCasts.Entry> list = QuickCasts.entries(h);
		StringBuilder key = new StringBuilder();
		for (QuickCasts.Entry e : list) key.append(e.key()).append(',');
		if (!key.toString().equals(shown)) {
			shown = key.toString();
			for (Slot s : slots) {
				s.remove();
				s.destroy();
			}
			slots.clear();
			for (QuickCasts.Entry e : list) {
				Slot s = new Slot(e);
				add(s);
				slots.add(s);
			}
			width = barWidth();
			height = slots.isEmpty() ? 0 : SIZE;
			layout();
			GameScene.layoutTags();
		}
		for (Slot s : slots) s.sync(h);
	}

	@Override
	public void update() {
		super.update();
		timer -= Game.elapsed;
		if (timer <= 0) {
			timer = 0.25f;
			refresh();
		}
		CastAim.update();
	}

	@Override
	protected void layout() {
		float px = x;
		for (Slot s : slots) {
			s.setRect(px, y, SIZE, SIZE);
			px += SIZE + GAP;
		}
	}

	/** short label: two syllables of a Korean name, the initials of an English one */
	static String shortName(String title) {
		String t = title.trim();
		if (t.isEmpty()) return "?";
		char c = t.charAt(0);
		if (c >= 0xAC00 && c <= 0xD7A3) {
			String n = t.replace(" ", "");
			return n.substring(0, Math.min(2, n.length()));
		}
		String[] words = t.split("[\\s-]+");
		if (words.length == 1) return Character.toUpperCase(c) + (t.length() > 1 ? t.substring(1, 2) : "");
		return ("" + words[0].charAt(0) + words[1].charAt(0)).toUpperCase();
	}

	private static class Slot extends Button {

		private final QuickCasts.Entry entry;
		private NinePatch bg;
		private RenderedTextBlock label;
		private BitmapText cd;

		Slot(QuickCasts.Entry e) {
			super();
			entry = e;
			label.text(shortName(e.title()));
		}

		@Override
		protected void createChildren() {
			super.createChildren();
			bg = Chrome.get(Chrome.Type.TOAST_TR);
			add(bg);
			label = PixelScene.renderTextBlock(7);
			add(label);
			cd = new BitmapText(PixelScene.pixelFont);
			cd.hardlight(0xFF8844);
			add(cd);
		}

		@Override
		protected void layout() {
			super.layout();
			bg.x = x;
			bg.y = y;
			bg.size(width, height);
			label.setPos(x + (width - label.width()) / 2f, y + (height - label.height()) / 2f);
			PixelScene.align(label);
			cd.x = x + width - cd.width() - 1;
			cd.y = y + height - cd.baseLine() - 1;
		}

		void sync(Hero h) {
			boolean ok = entry.usable(h);
			label.alpha(ok ? 1f : 0.35f);
			int c = entry.cooldown(h);
			String t = c > 0 ? Integer.toString(c) : "";
			if (!t.equals(cd.text())) {
				cd.text(t);
				cd.measure();
				layout();
			}
		}

		@Override
		protected void onPointerDown() {
			bg.brightness(1.4f);
		}

		@Override
		protected void onPointerUp() {
			bg.resetColor();
		}

		@Override
		protected void onClick() {
			Hero h = Dungeon.hero;
			if (h == null || !h.isAlive() || !h.ready) return;
			//second tap while aiming: fire at the crosshair's target, like a thrown weapon's quickslot
			if (CastAim.fire(entry.source())) return;
			if (GameScene.cancel()) return;
			entry.use(h);
			if (CastAim.aiming(entry.source())) CastAim.markButton(this);
		}

		@Override
		protected void onRightClick() {
			onLongClick();
		}

		@Override
		protected boolean onLongClick() {
			Hero h = Dungeon.hero;
			if (h == null) return false;
			Item manual = h.belongings.getItem(CultivationManual.class);
			GameScene.show(new WndTitledMessage(manual != null ? new ItemSprite(manual) : new ItemSprite(), entry.title(), entry.desc(h)));
			return true;
		}
	}
}
