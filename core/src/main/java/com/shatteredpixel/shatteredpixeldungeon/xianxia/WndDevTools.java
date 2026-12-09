package com.shatteredpixel.shatteredpixeldungeon.xianxia;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Artifact;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.InterlevelScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.CheckBox;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemSlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTextInput;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.MethodManual;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.SpellSlip;
import com.shatteredpixel.shatteredpixeldungeon.xianxia.items.StoragePouch;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.DeviceCompat;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

//Xianxia: developer tools for test builds (owner, Dec 8 2026): item spawner and one floor up/down.
//Debug builds only (every APK the workflow builds is one); opened from a button in the in-game menu (WndGame).
//Debug-only window, so its texts are plain Korean instead of message keys.
public class WndDevTools extends Window {

	static final int WIDTH = 120;
	static final int BTN_H = 18;
	static final int GAP = 2;

	public static boolean available(){
		return DeviceCompat.isDebug() && Dungeon.hero != null && Dungeon.hero.isAlive();
	}

	/** One spawnable entry: makes a fresh item each time. */
	public interface Maker { Item make(); }

	public static class Category {
		public final String title;
		public final ArrayList<Maker> makers = new ArrayList<>();
		Category(String title){ this.title = title; }
	}

	private static ArrayList<Category> categories;

	/** Built on first use from the catalog (which already lists the mod's items) plus every method, spell and pouch. */
	public static ArrayList<Category> categories(){
		if (categories != null) return categories;
		ArrayList<Category> list = new ArrayList<>();
		ArrayList<Catalog> cats = new ArrayList<>(Catalog.equipmentCatalogs);
		cats.addAll(Catalog.consumableCatalogs);
		for (Catalog c : cats){
			Category cat = new Category(c.title());
			for (final Class<?> cls : c.items()){
				if (!Item.class.isAssignableFrom(cls)) continue;
				cat.makers.add(new Maker() {
					@Override
					public Item make() {
						return (Item) Reflection.newInstance(cls);
					}
				});
			}
			if (!cat.makers.isEmpty()) list.add(cat);
		}
		Category methods = new Category("공법 비급");
		for (final Gongfa g : Gongfa.values()){
			methods.makers.add(new Maker() {
				@Override
				public Item make() {
					return new MethodManual(g);
				}
			});
		}
		list.add(methods);
		Category spells = new Category("술법 옥간");
		for (final Spell s : Spell.values()){
			spells.makers.add(new Maker() {
				@Override
				public Item make() {
					return new SpellSlip(s);
				}
			});
		}
		list.add(spells);
		Category pouches = new Category("저물대");
		for (int t = 1; t <= StoragePouch.MAX_TIER; t++){
			final int tier = t;
			pouches.makers.add(new Maker() {
				@Override
				public Item make() {
					return new StoragePouch().tier(tier);
				}
			});
		}
		list.add(pouches);
		categories = list;
		return list;
	}

	/** Called from WndGame. Returns null outside debug builds or without a live hero. */
	public static RedButton menuButton(final Window owner){
		if (!available()) return null;
		RedButton b = new RedButton("개발자 도구") {
			@Override
			protected void onClick() {
				owner.hide();
				GameScene.show(new WndDevTools());
			}
		};
		b.textColor(0x66FFCC);
		return b;
	}

	private int pos;

	public WndDevTools(){
		super();
		pos = title(this, "개발자 도구");

		addBtn(new RedButton("아이템 꺼내기") {
			@Override
			protected void onClick() {
				hide();
				GameScene.show(new WndCategories());
			}
		});
		final int up = Math.max(1, Dungeon.depth - 1);
		addBtn(new RedButton("한 층 위로 (" + up + "층)") {
			@Override
			protected void onClick() {
				if (Dungeon.depth <= 1 && Dungeon.branch == 0){
					GLog.w("이미 1층입니다.");
					return;
				}
				hide();
				travel(Dungeon.branch != 0 ? Dungeon.depth : up);
			}
		});
		final int down = Math.min(XianxiaHooks.UPPER_LAST, Dungeon.depth + 1);
		addBtn(new RedButton("한 층 아래로 (" + down + "층)") {
			@Override
			protected void onClick() {
				if (Dungeon.depth >= XianxiaHooks.UPPER_LAST){
					GLog.w("이미 가장 깊은 층입니다.");
					return;
				}
				hide();
				travel(down);
			}
		});
		final int boss = Math.min(25, (Dungeon.depth / 5 + 1) * 5);
		if (Dungeon.depth < 25 || Dungeon.branch != 0) addBtn(new RedButton("다음 보스 층으로 (" + boss + "층)") {
			@Override
			protected void onClick() {
				hide();
				travel(boss);
			}
		});
		addBtn(new RedButton("다음 층에 기믹 방 만들기") {
			@Override
			protected void onClick() {
				hide();
				GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions("기믹 방", "새로 만들어지는 다음 일반 층에 이 방이 생깁니다 (이미 가 본 층은 바뀌지 않습니다).",
						"역행 영맥의 방", "한 뼘 시야의 미궁 방", "인과 교환의 제단 방", "중첩 잔상의 회랑 방", "천겁 잔재의 벼락 둥지 방") {
					@Override
					protected void onSelect(int index) {
						GimmickRooms.forceKind = index;
						GLog.p("다음에 만들어지는 층에 기믹 방이 생깁니다.");
					}
				});
			}
		});
		addBtn(new RedButton("세력 상점 (다음 층) / 공헌도") {
			@Override
			protected void onClick() {
				hide();
				GameScene.show(new com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions("세력 상점", "새로 만들어지는 다음 일반 층에 이 세력의 상점이 생깁니다.",
						"정도 (만보루)", "마도 (암시장)", "요족 (요족 상회)", "세 세력 공헌도 +100") {
					@Override
					protected void onSelect(int index) {
						if (index == 3) {
							FactionShops.State st = FactionShops.state(Dungeon.hero);
							for (int i = 0; i < 3; i++) st.contrib[i] += 100;
							GLog.p("정도·마도·요족 공헌도가 100씩 올랐습니다.");
							return;
						}
						FactionShops.forceFaction = index;
						GLog.p("다음에 만들어지는 층에 세력 상점이 생깁니다.");
					}
				});
			}
		});
		addBtn(new RedButton("체력·기 완전 회복") {
			@Override
			protected void onClick() {
				Hero h = Dungeon.hero;
				h.HP = h.HT;
				Qi q = h.buff(Qi.class);
				if (q != null) q.gain(q.max());
				if (h.sprite != null) h.sprite.emitter().burst(Speck.factory(Speck.HEALING), 4);
				GLog.p("체력과 기를 회복했습니다.");
			}
		});
		addBtn(new RedButton("소지품 전체 감정") {
			@Override
			protected void onClick() {
				for (Item it : Dungeon.hero.belongings) it.identify();
				Item.updateQuickslot();
				GLog.p("모든 소지품을 감정했습니다.");
			}
		});
		resize(WIDTH, pos - GAP);
	}

	/** To the main dungeon's floor `depth`, arriving at its entrance (the level is made if it doesn't exist yet). */
	static void travel(int depth){
		InterlevelScene.mode = InterlevelScene.Mode.RETURN;
		InterlevelScene.returnDepth = depth;
		InterlevelScene.returnBranch = 0;
		InterlevelScene.returnPos = -1;
		Game.switchScene(InterlevelScene.class);
	}

	private void addBtn(RedButton b){
		add(b);
		b.setRect(0, pos, WIDTH, BTN_H);
		pos += BTN_H + GAP;
	}

	static int title(Window w, String text){
		RenderedTextBlock title = PixelScene.renderTextBlock(text, 9);
		title.hardlight(Window.TITLE_COLOR);
		title.maxWidth(WIDTH);
		title.setPos((WIDTH - title.width()) / 2f, 0);
		w.add(title);
		return (int) title.bottom() + 4;
	}

	// ------------------------------------------------------------------ categories

	public static class WndCategories extends Window {
		public WndCategories(){
			super();
			float y = title(this, "아이템 분류");
			ArrayList<Category> cats = categories();
			float half = (WIDTH - GAP) / 2f;
			for (int i = 0; i < cats.size(); i++){
				final int idx = i;
				RedButton b = new RedButton(cats.get(i).title + " (" + cats.get(i).makers.size() + ")", 6) {
					@Override
					protected void onClick() {
						hide();
						GameScene.show(new WndItems(idx, 0));
					}
				};
				add(b);
				b.setRect(i % 2 == 0 ? 0 : half + GAP, y, half, 16);
				if (i % 2 == 1 || i == cats.size() - 1) y += 16 + GAP;
			}
			resize(WIDTH, (int) y - GAP);
		}
	}

	// ------------------------------------------------------------------ item grid

	public static class WndItems extends Window {
		static final int COLS = 5;
		static final int ROWS = 5;
		static final int SLOT = 22;
		static final int PER_PAGE = COLS * ROWS;

		public WndItems(final int cat, final int page){
			super();
			final Category c = categories().get(cat);
			final int pages = Math.max(1, (c.makers.size() + PER_PAGE - 1) / PER_PAGE);

			float top = title(this, c.title + "  " + (page + 1) + "/" + pages);
			float gap = (WIDTH - COLS * SLOT) / (float) (COLS - 1);

			int start = page * PER_PAGE;
			int end = Math.min(c.makers.size(), start + PER_PAGE);
			for (int i = start; i < end; i++){
				final Maker m = c.makers.get(i);
				Item preview = make(m);
				if (preview == null) continue;
				int n = i - start;
				ItemSlot slot = new ItemSlot(preview) {
					@Override
					protected void onClick() {
						GameScene.show(new WndSpawn(m));
					}
				};
				add(slot);
				slot.setRect((n % COLS) * (SLOT + gap), top + (n / COLS) * (SLOT + gap), SLOT, SLOT);
			}
			float y = top + ROWS * (SLOT + gap);

			float bw = (WIDTH - 2 * GAP) / 3f;
			RedButton prev = new RedButton("<", 8) {
				@Override
				protected void onClick() {
					hide();
					GameScene.show(new WndItems(cat, page - 1));
				}
			};
			prev.enable(page > 0);
			add(prev);
			prev.setRect(0, y, bw, 16);

			RedButton back = new RedButton("분류", 8) {
				@Override
				protected void onClick() {
					hide();
					GameScene.show(new WndCategories());
				}
			};
			add(back);
			back.setRect(bw + GAP, y, bw, 16);

			RedButton next = new RedButton(">", 8) {
				@Override
				protected void onClick() {
					hide();
					GameScene.show(new WndItems(cat, page + 1));
				}
			};
			next.enable(page < pages - 1);
			add(next);
			next.setRect(2 * (bw + GAP), y, bw, 16);

			resize(WIDTH, (int) (y + 16));
		}
	}

	// ------------------------------------------------------------------ spawn dialog

	public static class WndSpawn extends Window {
		private final Maker maker;
		private final Item sample;
		private int level = 0;
		private int qty = 1;
		private boolean identify = true;

		private RenderedTextBlock levelText;
		private RenderedTextBlock qtyText;

		public WndSpawn(Maker maker){
			super();
			this.maker = maker;
			this.sample = make(maker);
			build();
		}

		private void build(){
			ItemSlot icon = new ItemSlot(sample);
			add(icon);
			icon.setRect(0, 0, 18, 18);

			RenderedTextBlock name = PixelScene.renderTextBlock(safeName(sample), 9);
			name.hardlight(Window.TITLE_COLOR);
			name.maxWidth(WIDTH - 22);
			name.setPos(22, 4);
			add(name);
			float y = Math.max(18, name.bottom()) + 4;

			boolean upgradable = sample != null && (sample.isUpgradable() || sample instanceof Artifact);
			if (upgradable){
				levelText = PixelScene.renderTextBlock("", 8);
				add(levelText);
				y = stepper(y, levelText, new int[]{-5, -1, 1, 5}, true);
			}
			qtyText = PixelScene.renderTextBlock("", 8);
			add(qtyText);
			y = stepper(y, qtyText, new int[]{-10, -1, 1, 10}, false);
			refreshTexts();

			CheckBox idBox = new CheckBox("감정된 상태로 꺼내기") {
				@Override
				protected void onClick() {
					super.onClick();
					identify = checked();
				}
			};
			idBox.checked(identify);
			add(idBox);
			idBox.setRect(0, y, WIDTH, 16);
			y += 16 + GAP;

			RedButton spawn = new RedButton("꺼내기") {
				@Override
				protected void onClick() {
					spawn(maker, level, qty, identify);
				}
			};
			spawn.textColor(0xFFFF44);
			add(spawn);
			spawn.setRect(0, y, WIDTH, 18);
			y += 18;

			resize(WIDTH, (int) y);
		}

		private float stepper(float y, RenderedTextBlock label, int[] deltas, final boolean isLevel){
			label.setPos(0, y + 4);
			float bx = 46;
			float inputW = 22;
			float bw = (WIDTH - bx - inputW - deltas.length) / deltas.length;
			RedButton type = new RedButton("입력", 7) {
				@Override
				protected void onClick() {
					GameScene.show(new WndTextInput(
							isLevel ? "강화 단계 입력" : "수량 입력",
							isLevel ? "-3 ~ 99 사이의 숫자" : "1 ~ 9999 사이의 숫자",
							Integer.toString(isLevel ? level : qty), 5, false, "확인", "취소") {
						@Override
						public void onSelect(boolean positive, String text) {
							if (!positive) return;
							try {
								int v = Integer.parseInt(text.trim().replace("+", ""));
								if (isLevel) level = clamp(v, -3, 99);
								else qty = clamp(v, 1, 9999);
								refreshTexts();
							} catch (NumberFormatException e) {
								GLog.w("숫자를 입력해 주세요.");
							}
						}
					});
				}
			};
			add(type);
			type.setRect(WIDTH - inputW, y, inputW, 16);
			for (int i = 0; i < deltas.length; i++){
				final int d = deltas[i];
				RedButton b = new RedButton((d > 0 ? "+" : "") + d, 7) {
					@Override
					protected void onClick() {
						if (isLevel) level = clamp(level + d, -3, 99);
						else qty = clamp(qty + d, 1, 9999);
						refreshTexts();
					}
				};
				add(b);
				b.setRect(bx + i * (bw + 1), y, bw, 16);
			}
			return y + 16 + GAP;
		}

		private void refreshTexts(){
			if (levelText != null) levelText.text("강화 " + (level >= 0 ? "+" : "") + level);
			if (qtyText != null) qtyText.text("수량 " + qty);
		}
	}

	// ------------------------------------------------------------------ helpers

	static int clamp(int v, int lo, int hi){
		return Math.max(lo, Math.min(hi, v));
	}

	static Item make(Maker m){
		try {
			return m.make();
		} catch (Throwable t) {
			return null;
		}
	}

	static String safeName(Item it){
		if (it == null) return "?";
		try {
			return it.name();
		} catch (Throwable t) {
			return it.getClass().getSimpleName();
		}
	}

	static void spawn(Maker m, int level, int qty, boolean identify){
		Hero hero = Dungeon.hero;
		if (hero == null || !hero.isAlive()) return;
		Item item = make(m);
		if (item == null){
			GLog.w("꺼내기 실패");
			return;
		}
		if (qty > 1 && !item.stackable && !(item instanceof Gold) && !(item instanceof EnergyCrystal)){
			for (int i = 0; i < Math.min(qty, 20); i++) spawn(m, level, 1, identify);
			return;
		}
		try {
			if (item instanceof Gold){
				Dungeon.gold += qty;
				GLog.p("영석 +" + qty);
				Sample.INSTANCE.play("sounds/gold.mp3");
				return;
			}
			if (item instanceof EnergyCrystal){
				Dungeon.energy += qty;
				GLog.p("에너지 +" + qty);
				Sample.INSTANCE.play("sounds/item.mp3");
				return;
			}
			if (level != 0){
				if (item instanceof Artifact){
					//artifacts and treasures go up to +10 at most (their level caps are protected)
					int n = Math.min(Math.max(level, 0), 10);
					for (int i = 0; i < n; i++) item.upgrade();
				} else if (item.isUpgradable()){
					item.level(level);
				}
			}
			if (item.stackable) item.quantity(qty);
			if (identify) item.identify();

			//a better storage pouch is worn at once, like picking one up
			if (item instanceof StoragePouch && ((StoragePouch) item).tier > hero.belongings.backpack.pouch){
				hero.belongings.backpack.pouch = ((StoragePouch) item).tier;
				Catalog.setSeen(StoragePouch.class);
				GLog.p("착용: " + safeName(item) + " (가방 " + hero.belongings.backpack.capacity() + "칸)");
			} else if (item.collect(hero.belongings.backpack)){
				GLog.p("꺼냄: " + safeName(item));
			} else {
				Dungeon.level.drop(item, hero.pos).sprite.drop();
				GLog.i("가방이 가득 차서 발밑에 떨어뜨렸습니다: " + safeName(item));
			}
			Sample.INSTANCE.play("sounds/item.mp3");
			Item.updateQuickslot();
		} catch (Throwable t) {
			GLog.w("꺼내는 중 오류: " + t);
		}
	}
}
