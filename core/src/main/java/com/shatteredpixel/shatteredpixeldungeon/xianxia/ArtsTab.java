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
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

//Xianxia: the arts tab of the hero window (in place of the removed talents tab): one row per art with its rank and
//experience bar; tapping a row shows the art and offers its trial.
public class ArtsTab extends Component {

	private static final int ROW_H = 17;

	private ScrollPane pane;
	private Component content;
	private RenderedTextBlock header;
	private ArrayList<Row> rows;

	@Override
	protected void createChildren() {
		header = PixelScene.renderTextBlock(6);
		add(header);

		rows = new ArrayList<>();
		content = new Component();
		pane = new ScrollPane(content){
			@Override
			public void onClick(float x, float y) {
				for (Row r : rows){
					if (y >= r.top() && y < r.bottom()){
						r.onClick();
						return;
					}
				}
			}
		};
		add(pane);

		for (Art a : Art.values()){
			Row r = new Row(a);
			content.add(r);
			rows.add(r);
		}
		refresh();
	}

	public void refresh(){
		Hero hero = Dungeon.hero;
		if (hero == null) return;
		ArtsBook book = ArtsBook.get(hero);
		Art trial = book.trial();
		if (trial != null){
			header.text(trial.title() + ": " + trialStatus(book));
		} else {
			header.text(Messages.get(ArtsTab.class, "header", Art.rankName(book.rankCap())));
		}
		for (Row r : rows) r.refresh(book);
		//the first refresh runs from createChildren, before the tab is in a window: a ScrollPane can only be laid out
		//once it has a camera (WndHero's setRect lays it out after adding it)
		if (camera() != null) layout();
	}

	@Override
	protected void layout() {
		header.maxWidth((int)width);
		header.setPos(x, y + 1);
		PixelScene.align(header);
		float top = header.bottom() + 3;
		pane.setRect(x, top, width, y + height - top);

		float pos = 0;
		for (Row r : rows){
			r.setRect(0, pos, width, ROW_H);
			pos += ROW_H;
		}
		content.setSize(width, pos);
		pane.setSize(width, pane.height());
	}

	private class Row extends Component {

		private final Art art;
		private RenderedTextBlock name, info;
		private ColorBlock barBg, bar;

		Row(Art art){
			super();
			this.art = art;
			name.text(art.title());
		}

		@Override
		protected void createChildren() {
			name = PixelScene.renderTextBlock(7);
			add(name);
			info = PixelScene.renderTextBlock(6);
			add(info);
			barBg = new ColorBlock(1, 2, 0xFF333333);
			add(barBg);
			bar = new ColorBlock(1, 2, 0xFFFFFFFF);
			add(bar);
		}

		void refresh(ArtsBook book){
			Hero hero = Dungeon.hero;
			boolean fav = art.favoredBy(hero.heroClass);
			name.text(art.title() + (fav ? " *" : ""));
			name.hardlight(fav ? Window.TITLE_COLOR : 0xFFFFFF);
			int e = (int)book.exp(art);
			if (book.trial() == art){
				info.text(Messages.get(ArtsTab.class, "row_trial", Art.rankName(book.rank(art))));
				info.hardlight(0xFF8844);
				bar.hardlight(0xFF8844);
			} else if (book.readyFor(art)){
				info.text(Messages.get(ArtsTab.class, "row_ready", Art.rankName(book.rank(art))));
				info.hardlight(Window.SHPX_COLOR);
				bar.hardlight(0xFFFF44);
			} else {
				info.text(Messages.get(ArtsTab.class, "row", Art.rankName(book.rank(art)), e));
				info.resetColor();
				bar.hardlight(0x66CCFF);
			}
			barFill = book.exp(art) / Art.MAX_EXP;
		}

		private float barFill;

		@Override
		protected void layout() {
			name.setPos(x + 1, y + 2);
			PixelScene.align(name);
			info.setPos(x + width - info.width() - 1, y + 3);
			PixelScene.align(info);
			barBg.x = x + 1; barBg.y = y + ROW_H - 4;
			barBg.size(width - 2, 2);
			bar.x = barBg.x; bar.y = barBg.y;
			bar.size(Math.max(0, (width - 2) * barFill), 2);
		}

		void onClick(){
			Hero hero = Dungeon.hero;
			final ArtsBook book = ArtsBook.get(hero);
			StringBuilder msg = new StringBuilder();
			msg.append(art.desc()).append("\n\n");
			msg.append(Messages.get(ArtsTab.class, "how", art.howTo())).append("\n\n");
			msg.append(Messages.get(ArtsTab.class, "rank", Art.rankName(book.rank(art)), (int)book.exp(art))).append("\n");
			msg.append(effectText(art, book.power(art)));
			if (art.favoredBy(hero.heroClass)){
				msg.append("\n").append(Messages.get(ArtsTab.class, "favored"));
			}
			msg.append("\n\n");

			final boolean ready = book.canStartTrial(art);
			if (book.trial() == art){
				msg.append(Messages.get(ArtsTab.class, "in_trial", trialStatus(book)));
			} else if (book.readyFor(art)){
				msg.append(Messages.get(ArtsTab.class, "trial_info", Art.rankName(book.rank(art)+1))).append("\n");
				msg.append(trialRule(hero, book, art));
				if (!ready) msg.append("\n").append(Messages.get(ArtsTab.class, "blocked_" + art.trialKind().name().toLowerCase()));
			} else if (book.trial() != null && book.exp(art) >= Art.MAX_EXP){
				msg.append(Messages.get(ArtsTab.class, "other_trial"));
			} else if (book.exp(art) >= Art.MAX_EXP){
				msg.append(Messages.get(ArtsTab.class, book.rank(art) >= Art.MAX_RANK ? "max_rank" : "capped"));
			} else {
				msg.append(Messages.get(ArtsTab.class, "not_ready"));
			}

			String[] options = ready ? new String[]{Messages.get(ArtsTab.class, "perks"), Messages.get(ArtsTab.class, "start_trial")}
					: new String[]{Messages.get(ArtsTab.class, "perks")};
			GameScene.show(new WndOptions(art.title(), msg.toString(), options){
				@Override
				protected void onSelect(int index) {
					if (index == 0){
						GameScene.show(new WndOptions(Messages.get(ArtsTab.class, "perks_title", art.title()), ArtPerks.list(hero, art)));
					} else if (index == 1 && ready){
						book.startTrial(art);
						ArtsTab.this.refresh();
					}
				}
			});
		}
	}

	/** 0.19: what the running trial still asks */
	public static String trialStatus(ArtsBook book){
		Art a = book.trial();
		if (a == null) return "";
		int r = book.rank(a);
		switch (a.trialKind()){
			case INNER:      return Messages.get(ArtsTab.class, "status_inner");
			case COMPREHEND: return Messages.get(ArtsTab.class, "status_spell", Gongfa.gradeName(Art.spellGrade(r)));
			case CHAIN:
				String s = Messages.get(ArtsTab.class, "status_chain", Math.max(0, book.trialLeft()), book.trialTurns());
				if (!book.trialGradeMet()) s += " " + Messages.get(ArtsTab.class, "status_chain_grade", Messages.get(ArtsBook.class, "tgrade_" + Art.chainGrade(r)));
				return s;
			case EYE:        return Messages.get(ArtsTab.class, "status_eye", Math.max(0, book.eyeDistance()), book.trialTurns());
			case HARVEST:    return Messages.get(ArtsTab.class, "status_harvest", Math.max(0, book.trialLeft()), book.trialTurns());
			case PILL: default:
				return Messages.get(ArtsTab.class, "status_pill", book.pillNames(), book.trialTurns());
		}
	}

	/** 0.19: the trial before it starts */
	public static String trialRule(Hero h, ArtsBook book, Art a){
		int r = book.rank(a);
		switch (a.trialKind()){
			case INNER:
				return Messages.get(ArtsTab.class, "info_inner", a.title())
						+ " " + Messages.get(com.shatteredpixel.shatteredpixeldungeon.xianxia.mobs.ArtSpirit.class, "rule_" + a.name().toLowerCase());
			case COMPREHEND:
				return Messages.get(ArtsTab.class, "info_spell", Gongfa.gradeName(Art.spellGrade(r)), Art.spellCount(r), book.knownOfGrade(Art.spellGrade(r)));
			case CHAIN:
				return Messages.get(ArtsTab.class, "info_chain", Art.chainCount(r), Messages.get(ArtsBook.class, "tgrade_" + Art.chainGrade(r)), Art.chainTurns(r));
			case EYE:
				return Messages.get(ArtsTab.class, "info_eye", Art.eyeTurns(r));
			case HARVEST:
				return Messages.get(ArtsTab.class, "info_harvest", Art.harvestCount(r), Art.harvestTurns(r));
			case PILL: default:
				return Messages.get(ArtsTab.class, "info_pill", Art.pillTurns(r));
		}
	}

	public static String effectText(Art a, float p){
		int pct4 = Math.round(4 * p), pct6 = Math.round(6 * p);
		switch (a){
			case SWORD: case WEAPONRY: case FIST: case HIDDEN_WEAPON:
				return Messages.get(ArtsTab.class, "eff_weapon", pct6, pct4);
			case GUARD:         return Messages.get(ArtsTab.class, "eff_guard", Math.round(p));
			case MOVEMENT:      return Messages.get(ArtsTab.class, "eff_move", pct4);
			case SPELL:         return Messages.get(ArtsTab.class, "eff_spell", pct6, pct4, Math.round(8 * p));
			case HERBALISM:     return Messages.get(ArtsTab.class, "eff_herbalism", pct6, Math.round(3 * p));
			case TALISMAN:      return Messages.get(ArtsTab.class, "eff_talisman", Math.round(3 * p));
			case FORMATION:     return Messages.get(ArtsTab.class, "eff_formation", Math.round(3 * p));
			case ALCHEMY:       return Messages.get(ArtsTab.class, "eff_alchemy", Math.round(3 * p));
			case BEAST:         return Messages.get(ArtsTab.class, "eff_beast", pct6);
			case BLOOD: default:return Messages.get(ArtsTab.class, "eff_blood", Math.round(2 * p));
		}
	}
}
