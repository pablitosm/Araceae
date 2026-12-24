package es.hinata.araceae.client;

import com.mojang.blaze3d.platform.InputConstants;
import es.hinata.araceae.Araceae;
import es.hinata.araceae.plant.Variety;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Util;
import org.jspecify.annotations.Nullable;

/**
 * El libro de cuero del medidor y de la guia: tapa, cintas, pasar pagina, enlaces, y las piezas con que se escribe cada pagina.
 * El dibujo lo hace tools/bookart.mjs, los textos tools/book.mjs y las fotos tools/photos.mjs. El origen es la esquina del libro.
 */
final class PlantBook {
	private static final Identifier ART = Araceae.id("textures/gui/plant_book.png");
	private static final int ART_SIZE = 512;
	private static final int BOOK_WIDTH = 300;
	private static final int TAB = 16;
	static final int WIDTH = BOOK_WIDTH + TAB;
	static final int HEIGHT = 200;
	private static final int SPINE = BOOK_WIDTH / 2;
	/** Donde empieza lo escrito en cada pagina, y lo que ocupa. */
	static final int LEFT = 16;
	static final int RIGHT = 158;
	static final int TOP = 14;
	static final int BODY = TOP + 23;
	static final int BOTTOM = 188;
	/** Hasta aqui se puede escribir sin pisar las flechas. */
	static final int ARROW_Y = 180;
	static final int PAGE = 126;
	static final int LINE = 10;
	/** El papel de una pagina en el dibujo. */
	private static final int PAPER_X = 10;
	private static final int PAPER_Y = 6;
	private static final int PAPER_WIDTH = 140;
	private static final int PAPER_HEIGHT = 185;

	private static final int PHOTO_WIDTH = 118;
	private static final int PHOTO_HEIGHT = 88;
	private static final int FRAME_HEIGHT = 108;
	static final int BELOW_PHOTO = TOP + FRAME_HEIGHT + 7;
	private static final int TABS_Y = 22;
	private static final int TAB_STEP = 28;
	private static final int TURN_MILLIS = 260;

	static final int INK = 0xFF4A3424;
	static final int FADED = 0xFF8A6D4E;
	static final int PALE = 0xFFB09A72;
	static final int GREEN = 0xFF3F6B2A;
	static final int HOVERED = 0xFFC4694A;
	static final int BAD = 0xFFA33226;

	/** Los iconos, por su sitio en el dibujo. */
	static final int WATER = 0;
	static final int HEART = 1;
	static final int SUN = 2;
	static final int CLOUD = 3;
	static final int WINDOW = 4;
	static final int WARMTH = 5;
	static final int SOIL = 6;
	static final int PAW = 7;
	static final int YES = 8;
	static final int NO = 9;
	static final int LENS = 10;
	static final int CAN = 11;
	static final int BOOK = 12;
	static final int BUG = 13;
	static final int LEAF = 14;
	static final int HAMMER = 15;

	/** Una cinta: su icono, su nombre y la doble pagina que abre. */
	record Tab(int icon, Component name, int spread) {
	}

	@FunctionalInterface
	interface Page {
		void draw(GuiGraphicsExtractor graphics);
	}

	/** La ficha de una planta. */
	private static final String[] CARD = {"family", "origin", "size"};

	/** Dos paginas enfrentadas. */
	record Spread(Page left, Page right) {
	}

	private record Link(int x, int y, int width, int height, int spread) {
		private boolean contains(double x, double y) {
			return x >= this.x && x < this.x + this.width && y >= this.y && y < this.y + this.height;
		}
	}

	private final Font font;
	private final List<Tab> tabs;
	private final List<Spread> spreads;
	private final List<Link> links = new ArrayList<>();
	private int spread;
	private int previous;
	private long turned;
	private double mouseX;
	private double mouseY;

	PlantBook(Font font, List<Tab> tabs, List<Spread> spreads, int spread) {
		this.font = font;
		this.tabs = tabs;
		this.spreads = spreads;
		this.spread = Math.clamp(spread, 0, spreads.size() - 1);
		this.previous = this.spread;
	}

	int spread() {
		return this.spread;
	}

	int size() {
		return this.spreads.size();
	}

	// --- El libro

	/** La tapa y las cintas, con el origen de la pantalla. */
	void cover(GuiGraphicsExtractor graphics, int left, int top) {
		for (int i = 0; i < this.tabs.size(); i++) {
			boolean open = i == this.openTab();
			int x = left + BOOK_WIDTH - 2;
			int y = top + TABS_Y + i * TAB_STEP;
			art(graphics, x, y, 320 + i * 20, open ? 154 : 128, 18, 24);
			icon(graphics, x + (open ? 3 : 1), y + 6, this.tabs.get(i).icon());
		}
		art(graphics, left, top, 0, 0, BOOK_WIDTH, HEIGHT);
	}

	/** La ultima cinta que ya se ha pasado. */
	private int openTab() {
		int open = 0;
		for (int i = 0; i < this.tabs.size(); i++) {
			if (this.tabs.get(i).spread() <= this.spread) {
				open = i;
			}
		}
		return open;
	}

	/** Las dos paginas abiertas. left y top son la esquina del libro en la pantalla, para saber donde esta el raton. */
	void pages(GuiGraphicsExtractor graphics, int left, int top) {
		var client = Minecraft.getInstance();
		this.mouseX = client.mouseHandler.getScaledXPos(client.getWindow()) - left;
		this.mouseY = client.mouseHandler.getScaledYPos(client.getWindow()) - top;
		this.links.clear();
		float turn = (Util.getMillis() - this.turned) / (float) TURN_MILLIS;
		boolean forward = this.spread > this.previous;
		if (turn >= 1.0F || this.spread == this.previous) {
			this.page(graphics, this.spread, true);
			this.page(graphics, this.spread, false);
			int tab = this.tabAt(this.mouseX, this.mouseY);
			if (tab >= 0) {
				this.tooltip(graphics, this.tabs.get(tab).name());
			}
			return;
		}
		// Una hoja en blanco se levanta de un lado y cae en el otro.
		this.page(graphics, forward ? this.previous : this.spread, true);
		this.page(graphics, forward ? this.spread : this.previous, false);
		this.links.clear();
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
		if (left ? spread > 0 : spread < this.spreads.size() - 1) {
			int x = left ? LEFT - 2 : RIGHT + PAGE - 12;
			boolean hovered = this.arrowAt(this.mouseX, this.mouseY) == (left ? -1 : 1);
			art(graphics, x, ARROW_Y, hovered ? 340 : 320, left ? 212 : 200, 16, 9);
		} else {
			art(graphics, left ? LEFT - 2 : RIGHT + PAGE - 15, ARROW_Y - 7, left ? 360 : 380, 200, 17, 16);
		}
		var pages = this.spreads.get(spread);
		(left ? pages.left() : pages.right()).draw(graphics);
	}

	// --- Piezas

	/** Titulo con su adorno. Devuelve donde sigue el texto. */
	int heading(GuiGraphicsExtractor graphics, int x, Component text) {
		var title = text.copy().withStyle(ChatFormatting.BOLD);
		graphics.text(this.font, title, x + (PAGE - this.font.width(title)) / 2, TOP, INK, false);
		art(graphics, x, TOP + 10, 0, 208, PAGE, 7);
		return BODY;
	}

	int centered(GuiGraphicsExtractor graphics, Component text, int y, int color) {
		for (var line : this.font.split(text, PAGE)) {
			graphics.text(this.font, line, LEFT + (PAGE - this.font.width(line)) / 2, y, color, false);
			y += LINE;
		}
		return y;
	}

	int paragraph(GuiGraphicsExtractor graphics, Component text, int x, int y, int width, int color) {
		for (var line : this.font.split(text, width)) {
			graphics.text(this.font, line, x, y, color, false);
			y += LINE;
		}
		return y;
	}

	/** Icono, titulo en verde y texto debajo. */
	int need(GuiGraphicsExtractor graphics, int x, int y, int icon, Component title, Component text) {
		icon(graphics, x, y - 1, icon);
		graphics.text(this.font, title, x + 16, y, GREEN, false);
		return this.paragraph(graphics, text, x + 16, y + LINE, PAGE - 16, INK) + 5;
	}

	/** Una nota pegada de 40 de alto, verde o rosa. */
	void note(GuiGraphicsExtractor graphics, int x, int y, Component text, boolean good) {
		art(graphics, x, y, 0, good ? 232 : 278, 128, 42);
		int lines = this.font.split(text, PAGE - 14).size();
		this.paragraph(graphics, text, x + 7, y + (40 - lines * LINE) / 2 + 1, PAGE - 14, good ? GREEN : BAD);
	}

	/** Una instantanea pegada con celo en la pagina izquierda, un poco torcida. */
	void photo(GuiGraphicsExtractor graphics, String name, Component caption, float degrees) {
		graphics.pose().pushMatrix();
		graphics.pose().rotateAbout((float) Math.toRadians(degrees), LEFT + PAGE / 2.0F, TOP + FRAME_HEIGHT / 2.0F);
		art(graphics, LEFT, TOP, 320, 0, 128, 110);
		print(graphics, name, LEFT + 4, TOP + 4, PHOTO_WIDTH, PHOTO_HEIGHT, 1.0F);
		var text = caption.copy().withStyle(ChatFormatting.ITALIC);
		graphics.text(this.font, text, LEFT + (PAGE - this.font.width(text)) / 2, TOP + 96, FADED, false);
		art(graphics, LEFT + (PAGE - 34) / 2, TOP - 5, 320, 114, 34, 10);
		graphics.pose().popMatrix();
	}

	/** Una foto sola. Con zoom se queda con el centro, donde esta la planta. */
	static void print(GuiGraphicsExtractor graphics, String name, int x, int y, int width, int height, float zoom) {
		int wide = Math.round(width * zoom);
		int tall = Math.round(height * zoom);
		graphics.blit(GuiPipeline.TEXTURED, Araceae.id("textures/gui/photo/" + name + ".png"), x, y, (wide - width) * 0.48F, (tall - height) * 0.35F, width, height, wide, tall);
	}

	static void art(GuiGraphicsExtractor graphics, int x, int y, int u, int v, int width, int height) {
		graphics.blit(GuiPipeline.TEXTURED, ART, x, y, u, v, width, height, ART_SIZE, ART_SIZE);
	}

	static void icon(GuiGraphicsExtractor graphics, int x, int y, int index) {
		art(graphics, x, y, 320 + index * 12, 184, 11, 11);
	}

	/** Texto que lleva a otra pagina. Se puede pulsar en todo su hueco. */
	void link(GuiGraphicsExtractor graphics, Component text, int x, int y, int width, int height, int textX, int spread) {
		var link = new Link(x, y, width, height, spread);
		this.links.add(link);
		boolean hovered = link.contains(this.mouseX, this.mouseY);
		var lines = this.font.split(hovered ? text.copy().withStyle(ChatFormatting.UNDERLINE) : text, x + width - textX);
		int lineY = y + (height + 1 - lines.size() * 9) / 2;
		for (var line : lines) {
			graphics.text(this.font, line, textX, lineY, hovered ? HOVERED : INK, false);
			lineY += 9;
		}
	}

	/** Un hueco que lleva a otra pagina, sin texto. */
	void area(int x, int y, int width, int height, int spread) {
		this.links.add(new Link(x, y, width, height, spread));
	}

	boolean hovered(int x, int y, int width, int height) {
		return new Link(x, y, width, height, 0).contains(this.mouseX, this.mouseY);
	}

	/** graphics esta corrido a la esquina del libro, y los letreros van con las medidas de la pantalla. */
	void tooltip(GuiGraphicsExtractor graphics, Component text) {
		var client = Minecraft.getInstance();
		graphics.setTooltipForNextFrame(this.font, text, (int) client.mouseHandler.getScaledXPos(client.getWindow()), (int) client.mouseHandler.getScaledYPos(client.getWindow()));
	}

	// --- Las paginas de una planta, que salen en los dos libros

	static MutableComponent about(Variety plant, String part) {
		return Component.translatable("book.araceae." + plant.id() + "." + part);
	}

	/** En que bioma del juego sale. */
	static MutableComponent home(Variety plant) {
		return Component.translatable("guide.araceae.home." + plant.id());
	}

	/** Foto en casa, nombre, nombre cientifico si es otro, y una linea verde. */
	void portrait(GuiGraphicsExtractor graphics, Variety plant, Component name, Component below) {
		this.photo(graphics, plant.id() + "_home", Component.translatable("gui.araceae.book.photo.home"), -1.4F);
		int y = this.centered(graphics, name.copy().withStyle(ChatFormatting.BOLD), BELOW_PHOTO, INK);
		var latin = about(plant, "name");
		if (!name.getString().contains(latin.getString().replace("'", ""))) {
			y = this.centered(graphics, latin.withStyle(ChatFormatting.ITALIC), y, FADED);
		}
		this.centered(graphics, below, y + 1, GREEN);
	}

	void origins(GuiGraphicsExtractor graphics, Variety plant) {
		this.photo(graphics, plant.id() + "_wild", Component.translatable("gui.araceae.book.photo.wild"), 1.2F);
		int y = BELOW_PHOTO;
		for (String part : CARD) {
			var line = Component.translatable("gui.araceae.book." + part).withColor(GREEN & 0xFFFFFF).append(about(plant, part).withColor(INK & 0xFFFFFF));
			y = this.paragraph(graphics, line, LEFT, y, PAGE, INK) + 1;
		}
	}

	void story(GuiGraphicsExtractor graphics, Variety plant) {
		int y = this.heading(graphics, RIGHT, Component.translatable("gui.araceae.book.story"));
		y = this.paragraph(graphics, about(plant, "about"), RIGHT, y, PAGE, INK) + 4;
		graphics.text(this.font, Component.translatable("gui.araceae.book.fact"), RIGHT, y, GREEN, false);
		this.paragraph(graphics, about(plant, "fact"), RIGHT, y + LINE, PAGE, INK);
		graphics.text(this.font, Component.translatable("gui.araceae.book.source").withStyle(ChatFormatting.ITALIC), RIGHT, BOTTOM - 8, PALE, false);
	}

	// --- Pasar pagina

	void open(int spread) {
		if (spread == this.spread || spread < 0 || spread >= this.spreads.size()) {
			return;
		}
		this.previous = this.spread;
		this.spread = spread;
		this.turned = Util.getMillis();
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F, 1.0F));
	}

	private int tabAt(double x, double y) {
		int tab = (int) Math.floor((y - TABS_Y) / TAB_STEP);
		return x >= BOOK_WIDTH - 2 && x < WIDTH && tab >= 0 && tab < this.tabs.size() ? tab : -1;
	}

	/** -1 en la flecha de atras, 1 en la de seguir, 0 fuera. */
	private int arrowAt(double x, double y) {
		if (y < ARROW_Y - 3 || y >= BOTTOM + 4) {
			return 0;
		}
		return x >= LEFT - 4 && x < LEFT + 18 ? -1 : x >= RIGHT + PAGE - 16 && x < RIGHT + PAGE + 6 ? 1 : 0;
	}

	/** Un clic, en coordenadas del libro. */
	boolean click(double x, double y) {
		int tab = this.tabAt(x, y);
		if (tab >= 0) {
			this.open(this.tabs.get(tab).spread());
			return true;
		}
		for (Link link : this.links) {
			if (link.contains(x, y)) {
				this.open(link.spread());
				return true;
			}
		}
		int arrow = this.arrowAt(x, y);
		this.open(this.spread + arrow);
		return arrow != 0;
	}

	void scroll(double amount) {
		this.open(this.spread - (int) Math.signum(amount));
	}

	boolean key(int key) {
		int target = switch (key) {
			case InputConstants.KEY_LEFT, InputConstants.KEY_PAGEUP -> this.spread - 1;
			case InputConstants.KEY_RIGHT, InputConstants.KEY_PAGEDOWN -> this.spread + 1;
			case InputConstants.KEY_HOME -> 0;
			default -> Integer.MIN_VALUE;
		};
		if (target == Integer.MIN_VALUE) {
			return false;
		}
		this.open(target);
		return true;
	}

	// --- Para las pruebas

	/** Las lineas que ocupa un texto. */
	static int lines(Font font, Component text, int width) {
		return font.split(text, width).size();
	}

	/** Lo que no cabria de las paginas de una planta que salen en los dos libros, o vacio. */
	static String overflow(Font font, Variety plant, Component name) {
		int names = lines(font, name.copy().withStyle(ChatFormatting.BOLD), PAGE) + lines(font, about(plant, "name").withStyle(ChatFormatting.ITALIC), PAGE);
		int card = 0;
		for (String part : CARD) {
			card += lines(font, Component.translatable("gui.araceae.book." + part).append(about(plant, part)), PAGE);
		}
		int story = lines(font, about(plant, "about"), PAGE) + lines(font, about(plant, "fact"), PAGE);
		return names > 4 || card > 5 || story > 12 ? "%s: names %d of 4, card %d of 5, story %d of 12; ".formatted(plant.id(), names, card, story) : "";
	}

	static @Nullable String tooLong(Font font, String what, Component text, int width, int most) {
		int lines = lines(font, text, width);
		return lines > most ? "%s: %d of %d; ".formatted(what, lines, most) : null;
	}
}
