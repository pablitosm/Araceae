package es.hinata.araceae.client;

import com.mojang.blaze3d.platform.InputConstants;
import es.hinata.araceae.Araceae;
import es.hinata.araceae.menu.MeterMenu;
import es.hinata.araceae.plant.Care;
import es.hinata.araceae.plant.Condition;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Inventory;

/**
 * El medidor abre un libro sobre la planta: como esta ahora, lo que le gusta en la realidad y su historia, con dos fotos.
 * El dibujo lo hace tools/bookart.mjs, los textos tools/book.mjs y las fotos tools/photos.mjs.
 */
public final class MeterScreen extends AbstractContainerScreen<MeterMenu> {
	private static final Identifier ART = Araceae.id("textures/gui/plant_book.png");
	private static final int ART_SIZE = 512;
	private static final int BOOK_WIDTH = 300;
	private static final int HEIGHT = 200;
	private static final int TAB = 16;
	private static final int SPINE = BOOK_WIDTH / 2;
	/** Donde empieza lo escrito en cada pagina, y lo que ocupa. */
	private static final int LEFT = 16;
	private static final int RIGHT = 158;
	private static final int TOP = 14;
	private static final int BOTTOM = 188;
	private static final int PAGE = 126;
	private static final int LINE = 10;
	/** El papel de una pagina en el dibujo. */
	private static final int PAPER_X = 10;
	private static final int PAPER_Y = 6;
	private static final int PAPER_WIDTH = 140;
	private static final int PAPER_HEIGHT = 185;

	private static final int PHOTO_WIDTH = 118;
	private static final int PHOTO_HEIGHT = 88;
	private static final int FRAME_HEIGHT = 108;
	private static final int ARROW_Y = 180;
	private static final int TABS_Y = 22;
	private static final int TAB_STEP = 28;

	private static final int INK = 0xFF4A3424;
	private static final int FADED = 0xFF8A6D4E;
	private static final int GREEN = 0xFF3F6B2A;
	private static final int BAD = 0xFFA33226;
	private static final int WATER = 0xFF4A7FD6;
	private static final int VIGOR = 0xFF6BA544;
	private static final int LIGHT = 0xFFE0B63C;
	private static final int LOW = 0xFFC8513F;

	private static final int MAX_LIGHT = 15;
	private static final int WEAK = 50;
	private static final int TURN_MILLIS = 260;
	/** Las tres dobles paginas y el icono de su cinta. */
	public static final int SPREADS = 3;
	private static final int[] TAB_ICONS = {10, 11, 12};
	private static final String[] TAB_NAMES = {"today", "likes", "story"};

	private int spread;
	private int previous;
	private long turned;

	public MeterScreen(MeterMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, BOOK_WIDTH + TAB, HEIGHT);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		for (int i = 0; i < SPREADS; i++) {
			boolean open = i == this.spread;
			int x = this.leftPos + BOOK_WIDTH - 2;
			int y = this.topPos + TABS_Y + i * TAB_STEP;
			art(graphics, x, y, 320 + i * 20, open ? 154 : 128, 18, 24);
			icon(graphics, x + (open ? 3 : 1), y + 6, TAB_ICONS[i]);
		}
		art(graphics, this.leftPos, this.topPos, 0, 0, BOOK_WIDTH, HEIGHT);
	}

	/** Aqui el origen ya es la esquina del libro. */
	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics) {
		float turn = (Util.getMillis() - this.turned) / (float) TURN_MILLIS;
		boolean forward = this.spread > this.previous;
		if (turn >= 1.0F) {
			this.page(graphics, this.spread, true);
			this.page(graphics, this.spread, false);
			return;
		}
		// Una hoja en blanco se levanta de un lado y cae en el otro.
		this.page(graphics, forward ? this.previous : this.spread, true);
		this.page(graphics, forward ? this.spread : this.previous, false);
		float lift = (float) Math.cos(turn * Math.PI) * (forward ? 1.0F : -1.0F);
		graphics.pose().pushMatrix();
		graphics.pose().translate(SPINE, 0.0F);
		graphics.pose().scale(Math.abs(lift), 1.0F);
		int side = lift > 0.0F ? 0 : -PAPER_WIDTH;
		art(graphics, side, PAPER_Y, lift > 0.0F ? SPINE : PAPER_X, PAPER_Y, PAPER_WIDTH, PAPER_HEIGHT);
		graphics.fill(side, PAPER_Y, side + PAPER_WIDTH, PAPER_Y + PAPER_HEIGHT, (int) (70 * (1.0F - Math.abs(lift))) << 24 | 0x3A2410);
		graphics.pose().popMatrix();
	}

	private void page(GuiGraphicsExtractor graphics, int spread, boolean left) {
		switch (spread) {
			case 0 -> {
				if (left) {
					this.portrait(graphics);
				} else {
					this.today(graphics);
				}
			}
			case 1 -> {
				if (left) {
					this.likes(graphics);
				} else {
					this.home(graphics);
				}
			}
			default -> {
				if (left) {
					this.origins(graphics);
				} else {
					this.story(graphics);
				}
			}
		}
		if (left ? spread > 0 : spread < SPREADS - 1) {
			art(graphics, left ? LEFT - 2 : RIGHT + PAGE - 12, ARROW_Y, 320, left ? 212 : 200, 16, 9);
		} else {
			art(graphics, left ? LEFT - 2 : RIGHT + PAGE - 15, ARROW_Y - 7, left ? 360 : 380, 200, 17, 16);
		}
	}

	// --- Como esta

	private void portrait(GuiGraphicsExtractor graphics) {
		this.photo(graphics, "home", -1.4F);
		int y = TOP + FRAME_HEIGHT + 7;
		var name = this.menu.icon().getHoverName();
		y = this.centered(graphics, name.copy().withStyle(ChatFormatting.BOLD), y, INK);
		var latin = this.about("name");
		if (!name.getString().contains(latin.getString().replace("'", ""))) {
			y = this.centered(graphics, latin.withStyle(ChatFormatting.ITALIC), y, FADED);
		}
		var age = Component.translatable("message.araceae.age." + this.menu.age());
		this.centered(graphics, this.menu.tended() ? age : Component.translatable("gui.araceae.meter.wild", age), y + 1, GREEN);
	}

	private void today(GuiGraphicsExtractor graphics) {
		int y = this.heading(graphics, RIGHT, "today");
		var variety = this.menu.variety();
		boolean tended = this.menu.tended();
		this.bar(graphics, y, 0, "water", tended, this.menu.water(), Care.MAX_WATER, this.waterIsGood(), WATER, Care.DRY, Care.SOGGY);
		this.bar(graphics, y + 23, 1, "vigour", tended, this.menu.vigor(), Care.MAX_VIGOR, this.menu.vigor() >= WEAK, VIGOR);
		this.bar(graphics, y + 46, 2, "light", true, this.menu.light(), MAX_LIGHT, this.menu.light() >= variety.minLight(), LIGHT, variety.minLight());
		this.row(graphics, y + 70, 3, "air", this.menu.freezing() ? "freezing" : this.menu.humid() ? "humid" : "dry", !this.airIsGood());
		this.row(graphics, y + 83, 4, "sun", !this.menu.openSky() ? "shade" : variety.likesSun() ? "direct" : "burns", !this.sunIsGood());

		boolean good = this.menu.condition() == Condition.GOOD;
		y += 101;
		art(graphics, RIGHT, y, 0, good ? 232 : 278, 128, 42);
		var lines = this.font.split(this.menu.condition().text(), PAGE - 14);
		int text = y + (40 - lines.size() * LINE) / 2 + 1;
		for (var line : lines) {
			graphics.text(this.font, line, RIGHT + 7, text, good ? GREEN : BAD, false);
			text += LINE;
		}
	}

	private boolean waterIsGood() {
		return !this.menu.tended() || this.menu.water() >= Care.DRY && this.menu.water() <= Care.SOGGY;
	}

	private boolean airIsGood() {
		return !this.menu.freezing() && (this.menu.humid() || this.menu.variety().hardy());
	}

	private boolean sunIsGood() {
		return !this.menu.openSky() || this.menu.variety().likesSun();
	}

	private void row(GuiGraphicsExtractor graphics, int y, int icon, String label, String value, boolean bad) {
		icon(graphics, RIGHT, y - 2, icon);
		var name = Component.translatable("gui.araceae.meter." + label);
		graphics.text(this.font, name, RIGHT + 15, y, INK, false);
		var reading = Component.translatable("gui.araceae.meter." + label + "." + value);
		graphics.text(this.font, reading, RIGHT + PAGE - this.font.width(reading), y, bad ? BAD : FADED, false);
	}

	/** marks: los limites de lo bueno, como rayitas en la barra. */
	private void bar(GuiGraphicsExtractor graphics, int y, int icon, String label, boolean known, int value, int max, boolean good, int color, int... marks) {
		icon(graphics, RIGHT, y - 2, icon);
		graphics.text(this.font, Component.translatable("gui.araceae.meter." + label), RIGHT + 15, y, INK, false);
		String number = known ? value + " / " + max : "-";
		graphics.text(this.font, number, RIGHT + PAGE - this.font.width(number), y, good || !known ? FADED : BAD, false);
		y += 11;
		art(graphics, RIGHT, y, 0, 220, PAGE, 8);
		if (!known) {
			return;
		}
		int width = PAGE - 2;
		int filled = Math.clamp(value, 0, max) * width / max;
		int x = RIGHT + 1;
		graphics.fill(x, y + 1, x + filled, y + 7, good ? color : LOW);
		graphics.fill(x, y + 1, x + filled, y + 2, 0x60FFFFFF);
		graphics.fill(x, y + 6, x + filled, y + 7, 0x28000000);
		for (int mark : marks) {
			graphics.fill(x + mark * width / max, y - 1, x + mark * width / max + 1, y + 9, INK);
		}
	}

	// --- Lo que le gusta

	private void likes(GuiGraphicsExtractor graphics) {
		int y = this.heading(graphics, LEFT, "likes");
		y = this.need(graphics, LEFT, y, 2, "light");
		y = this.need(graphics, LEFT, y, 0, "water");
		y = this.need(graphics, LEFT, y, 3, "air");
		this.need(graphics, LEFT, y, 5, "warmth");
	}

	private void home(GuiGraphicsExtractor graphics) {
		int y = this.heading(graphics, RIGHT, "more");
		y = this.need(graphics, RIGHT, y, 6, "soil");
		this.need(graphics, RIGHT, y, 7, "pets");

		// La ficha de lo que pide en el juego, con lo que ya cumple.
		var variety = this.menu.variety();
		y = 109;
		art(graphics, RIGHT, y, 0, 326, 128, 68);
		graphics.text(this.font, Component.translatable("gui.araceae.book.needs").withStyle(ChatFormatting.BOLD), RIGHT + 5, y + 3, INK, false);
		this.check(graphics, y + 16, this.menu.light() >= variety.minLight(), Component.translatable("gui.araceae.book.needs.light", variety.minLight()));
		this.check(graphics, y + 28, this.waterIsGood(), Component.translatable("gui.araceae.book.needs.water", Care.DRY, Care.SOGGY));
		this.check(graphics, y + 40, this.airIsGood(), Component.translatable("gui.araceae.book.needs.air." + (variety.hardy() ? "any" : "humid")));
		this.check(graphics, y + 52, this.sunIsGood(), Component.translatable("gui.araceae.book.needs.sun." + (variety.likesSun() ? "any" : "shade")));
	}

	private void check(GuiGraphicsExtractor graphics, int y, boolean met, Component text) {
		icon(graphics, RIGHT + 4, y - 1, met ? 8 : 9);
		graphics.text(this.font, text, RIGHT + 18, y + 1, met ? INK : BAD, false);
	}

	private int need(GuiGraphicsExtractor graphics, int x, int y, int icon, String part) {
		icon(graphics, x, y - 1, icon);
		graphics.text(this.font, Component.translatable("gui.araceae.book." + part), x + 16, y, GREEN, false);
		return this.paragraph(graphics, this.about(part), x + 16, y + LINE, PAGE - 16, INK) + 5;
	}

	// --- Su historia

	private void origins(GuiGraphicsExtractor graphics) {
		this.photo(graphics, "wild", 1.2F);
		int y = TOP + FRAME_HEIGHT + 7;
		for (var line : this.card()) {
			y = this.paragraph(graphics, line, LEFT, y, PAGE, INK) + 1;
		}
	}

	private List<Component> card() {
		List<Component> card = new ArrayList<>();
		for (String part : new String[] {"family", "origin", "size"}) {
			card.add(Component.translatable("gui.araceae.book." + part).withColor(GREEN & 0xFFFFFF).append(this.about(part).withColor(INK & 0xFFFFFF)));
		}
		return card;
	}

	private void story(GuiGraphicsExtractor graphics) {
		int y = this.heading(graphics, RIGHT, "story");
		y = this.paragraph(graphics, this.about("about"), RIGHT, y, PAGE, INK) + 4;
		graphics.text(this.font, Component.translatable("gui.araceae.book.fact"), RIGHT, y, GREEN, false);
		this.paragraph(graphics, this.about("fact"), RIGHT, y + LINE, PAGE, INK);
		var source = Component.translatable("gui.araceae.book.source").withStyle(ChatFormatting.ITALIC);
		graphics.text(this.font, source, RIGHT, BOTTOM - 8, 0xFFB09A72, false);
	}

	// --- Piezas

	private MutableComponent about(String part) {
		return Component.translatable("book.araceae." + this.menu.variety().id() + "." + part);
	}

	private int heading(GuiGraphicsExtractor graphics, int x, String key) {
		var title = Component.translatable("gui.araceae.book." + key).withStyle(ChatFormatting.BOLD);
		graphics.text(this.font, title, x + (PAGE - this.font.width(title)) / 2, TOP, INK, false);
		art(graphics, x, TOP + 10, 0, 208, PAGE, 7);
		return TOP + 23;
	}

	private int centered(GuiGraphicsExtractor graphics, Component text, int y, int color) {
		for (var line : this.font.split(text, PAGE)) {
			graphics.text(this.font, line, LEFT + (PAGE - this.font.width(line)) / 2, y, color, false);
			y += LINE;
		}
		return y;
	}

	private int paragraph(GuiGraphicsExtractor graphics, Component text, int x, int y, int width, int color) {
		for (var line : this.font.split(text, width)) {
			graphics.text(this.font, line, x, y, color, false);
			y += LINE;
		}
		return y;
	}

	/** Una instantanea pegada con celo, un poco torcida. */
	private void photo(GuiGraphicsExtractor graphics, String kind, float degrees) {
		graphics.pose().pushMatrix();
		graphics.pose().rotateAbout((float) Math.toRadians(degrees), LEFT + PAGE / 2.0F, TOP + FRAME_HEIGHT / 2.0F);
		art(graphics, LEFT, TOP, 320, 0, 128, 110);
		var photo = Araceae.id("textures/gui/photo/" + this.menu.variety().id() + "_" + kind + ".png");
		graphics.blit(GuiPipeline.TEXTURED, photo, LEFT + 4, TOP + 4, 0.0F, 0.0F, PHOTO_WIDTH, PHOTO_HEIGHT, PHOTO_WIDTH, PHOTO_HEIGHT);
		var caption = Component.translatable("gui.araceae.book.photo." + kind).withStyle(ChatFormatting.ITALIC);
		graphics.text(this.font, caption, LEFT + (PAGE - this.font.width(caption)) / 2, TOP + 96, FADED, false);
		art(graphics, LEFT + (PAGE - 34) / 2, TOP - 5, 320, 114, 34, 10);
		graphics.pose().popMatrix();
	}

	private static void art(GuiGraphicsExtractor graphics, int x, int y, int u, int v, int width, int height) {
		graphics.blit(GuiPipeline.TEXTURED, ART, x, y, u, v, width, height, ART_SIZE, ART_SIZE);
	}

	private static void icon(GuiGraphicsExtractor graphics, int x, int y, int index) {
		art(graphics, x, y, 320 + index * 12, 184, 11, 11);
	}

	// --- Pasar pagina

	/** Abre una de las tres dobles paginas, de 0 a 2. */
	public void open(int spread) {
		if (spread == this.spread || spread < 0 || spread >= SPREADS) {
			return;
		}
		this.previous = this.spread;
		this.spread = spread;
		this.turned = Util.getMillis();
		this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F, 1.0F));
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double x = event.x() - this.leftPos;
		double y = event.y() - this.topPos;
		if (event.isLeftMouse()) {
			if (x >= BOOK_WIDTH - 2) {
				int tab = (int) Math.floor((y - TABS_Y) / TAB_STEP);
				if (x < BOOK_WIDTH + TAB && tab >= 0 && tab < SPREADS) {
					this.open(tab);
					return true;
				}
			} else if (y >= ARROW_Y - 4 && y < BOTTOM + 4) {
				if (x >= LEFT - 4 && x < LEFT + 18) {
					this.open(this.spread - 1);
					return true;
				}
				if (x >= RIGHT + PAGE - 16 && x < RIGHT + PAGE + 6) {
					this.open(this.spread + 1);
					return true;
				}
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
		this.open(this.spread - (int) Math.signum(vertical));
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == InputConstants.KEY_LEFT || event.key() == InputConstants.KEY_PAGEUP) {
			this.open(this.spread - 1);
			return true;
		}
		if (event.key() == InputConstants.KEY_RIGHT || event.key() == InputConstants.KEY_PAGEDOWN) {
			this.open(this.spread + 1);
			return true;
		}
		return super.keyPressed(event);
	}

	/** Lo que no cabria en sus paginas para esta planta, o vacio. Lo miran las pruebas, en cada idioma. */
	public static String overflow(Font font, String plant, Component name) {
		String key = "book.araceae." + plant + ".";
		var wrong = new StringBuilder();
		int names = font.split(name.copy().withStyle(ChatFormatting.BOLD), PAGE).size() + font.split(Component.translatable(key + "name").withStyle(ChatFormatting.ITALIC), PAGE).size();
		int card = 0;
		for (String part : new String[] {"family", "origin", "size"}) {
			card += font.split(Component.translatable("gui.araceae.book." + part).append(Component.translatable(key + part)), PAGE).size();
		}
		int story = font.split(Component.translatable(key + "about"), PAGE).size() + font.split(Component.translatable(key + "fact"), PAGE).size();
		if (names > 4 || card > 5 || story > 12) {
			wrong.append("%s: names %d of 4, card %d of 5, story %d of 12; ".formatted(plant, names, card, story));
		}
		for (String part : new String[] {"light", "water", "air", "warmth", "soil", "pets"}) {
			int lines = font.split(Component.translatable(key + part), PAGE - 16).size();
			if (lines > 2) {
				wrong.append("%s %s: %d of 2; ".formatted(plant, part, lines));
			}
		}
		return wrong.toString();
	}
}
