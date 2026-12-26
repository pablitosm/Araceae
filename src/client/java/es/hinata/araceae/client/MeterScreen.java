package es.hinata.araceae.client;

import static es.hinata.araceae.client.PlantBook.*;

import es.hinata.araceae.item.SubstrateItem;
import es.hinata.araceae.menu.MeterMenu;
import es.hinata.araceae.plant.Care;
import es.hinata.araceae.plant.Condition;
import es.hinata.araceae.plant.Variety;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** El medidor abre un libro sobre la planta: como esta ahora, lo que le gusta en la realidad y su historia. */
public final class MeterScreen extends AbstractContainerScreen<MeterMenu> {
	private static final int WATER_COLOR = 0xFF4A7FD6;
	private static final int VIGOR_COLOR = 0xFF6BA544;
	private static final int LIGHT_COLOR = 0xFFE0B63C;
	private static final int LOW_COLOR = 0xFFC8513F;
	private static final int MAX_LIGHT = 15;
	private static final int WEAK = 50;
	public static final int SPREADS = 3;

	private final PlantBook book = new PlantBook(this.font, List.of(new Tab(LENS, label("today"), 0), new Tab(CAN, label("likes"), 1), new Tab(BOOK, label("story"), 2)), List.of(
			new Spread(this::portrait, this::today), new Spread(this::likes, this::home),
			new Spread(graphics -> this.book().origins(graphics, this.menu.variety()), graphics -> this.book().story(graphics, this.menu.variety()))), 0);

	public MeterScreen(MeterMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, WIDTH, HEIGHT);
	}

	private PlantBook book() {
		return this.book;
	}

	private static Component label(String key) {
		return Component.translatable("gui.araceae.book." + key);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		this.book.cover(graphics, this.leftPos, this.topPos);
	}

	/** Aqui el origen ya es la esquina del libro. */
	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics) {
		this.book.pages(graphics, this.leftPos, this.topPos);
	}

	// --- Como esta

	private void portrait(GuiGraphicsExtractor graphics) {
		var age = Component.translatable("message.araceae.age." + this.menu.age());
		// El titulo es el nombre que le hayan puesto, o nada.
		var name = this.title.getString().isEmpty() ? this.menu.icon().getHoverName() : Component.literal(this.font.plainSubstrByWidth(this.title.getString(), PAGE - 10));
		this.book.portrait(graphics, this.menu.variety(), name, this.menu.tended() ? age : Component.translatable("gui.araceae.meter.wild", age));
	}

	private void today(GuiGraphicsExtractor graphics) {
		int y = this.book.heading(graphics, RIGHT, label("today"));
		var variety = this.menu.variety();
		boolean tended = this.menu.tended();
		this.bar(graphics, y, WATER, "water", tended, this.menu.water(), Care.MAX_WATER, this.waterIsGood(), WATER_COLOR, Care.DRY);
		this.bar(graphics, y + 23, HEART, "vigour", tended, this.menu.vigor(), Care.MAX_VIGOR, this.menu.vigor() >= WEAK, VIGOR_COLOR);
		this.bar(graphics, y + 46, SUN, "light", true, this.menu.light(), MAX_LIGHT, this.menu.light() >= variety.minLight(), LIGHT_COLOR, variety.minLight());
		this.row(graphics, y + 70, CLOUD, "air", this.menu.freezing() ? "freezing" : this.menu.humid() ? "humid" : "dry", this.menu.freezing());
		this.row(graphics, y + 83, WINDOW, "sun", !this.menu.openSky() ? "shade" : variety.likesSun() ? "direct" : "burns", !this.sunIsGood());
		this.book.note(graphics, RIGHT, y + 101, this.menu.condition().text(), this.menu.condition() == Condition.GOOD || this.menu.condition() == Condition.DRY);
	}

	private boolean waterIsGood() {
		return !this.menu.tended() || this.menu.water() >= Care.DRY;
	}

	private boolean airIsGood() {
		return !this.menu.freezing() && (this.menu.humid() || this.menu.variety().hardy());
	}

	private boolean sunIsGood() {
		return !this.menu.openSky() || this.menu.variety().likesSun();
	}

	private void row(GuiGraphicsExtractor graphics, int y, int icon, String label, String value, boolean bad) {
		icon(graphics, RIGHT, y - 2, icon);
		graphics.text(this.font, Component.translatable("gui.araceae.meter." + label), RIGHT + 15, y, INK, false);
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
		graphics.fill(x, y + 1, x + filled, y + 7, good ? color : LOW_COLOR);
		graphics.fill(x, y + 1, x + filled, y + 2, 0x60FFFFFF);
		graphics.fill(x, y + 6, x + filled, y + 7, 0x28000000);
		for (int mark : marks) {
			graphics.fill(x + mark * width / max, y - 1, x + mark * width / max + 1, y + 9, INK);
		}
	}

	// --- Lo que le gusta

	private void likes(GuiGraphicsExtractor graphics) {
		int y = this.book.heading(graphics, LEFT, label("likes"));
		y = this.need(graphics, LEFT, y, SUN, "light");
		y = this.need(graphics, LEFT, y, WATER, "water");
		y = this.need(graphics, LEFT, y, CLOUD, "air");
		this.need(graphics, LEFT, y, WARMTH, "warmth");
	}

	private void home(GuiGraphicsExtractor graphics) {
		int y = this.book.heading(graphics, RIGHT, label("more"));
		y = this.need(graphics, RIGHT, y, SOIL, "soil");
		this.need(graphics, RIGHT, y, PAW, "pets");

		// La ficha de lo que pide en el juego, con lo que ya cumple.
		var variety = this.menu.variety();
		y = 106;
		art(graphics, RIGHT, y, 0, 326, 128, 73);
		graphics.text(this.font, label("needs").copy().withStyle(ChatFormatting.BOLD), RIGHT + 5, y + 3, INK, false);
		this.check(graphics, y + 13, this.menu.light() >= variety.minLight(), Component.translatable("gui.araceae.book.needs.light", variety.minLight()));
		this.check(graphics, y + 24, this.waterIsGood(), Component.translatable("gui.araceae.book.needs.water", Care.DRY));
		// Ni el aire humedo ni el sustrato hacen falta, solo ayudan: si no los tiene, no salen en rojo.
		this.bonus(graphics, y + 35, CLOUD, this.airIsGood(), label("needs.air." + (variety.hardy() ? "any" : "humid")));
		this.check(graphics, y + 46, this.sunIsGood(), label("needs.sun." + (variety.likesSun() ? "any" : "shade")));
		// Lo que pide, y si pasas el raton, lo que tiene.
		this.bonus(graphics, y + 57, SOIL, this.menu.soilLiked(), SubstrateItem.name(variety.soil().recipe()));
		if (this.book.hovered(RIGHT, y + 56, PAGE, 12)) {
			var mix = this.menu.mix();
			var now = mix == null ? label("needs.soil.ground") : SubstrateItem.name(mix);
			this.book.tooltip(graphics, Component.translatable("gui.araceae.book.needs.soil." + (this.menu.soilLiked() ? "liked" : "faster"), now));
		}
	}

	private void check(GuiGraphicsExtractor graphics, int y, boolean met, Component text) {
		icon(graphics, RIGHT + 4, y - 1, met ? YES : NO);
		graphics.text(this.font, text, RIGHT + 18, y + 1, met ? INK : BAD, false);
	}

	private void bonus(GuiGraphicsExtractor graphics, int y, int icon, boolean met, Component text) {
		icon(graphics, RIGHT + 4, y - 1, met ? YES : icon);
		graphics.text(this.font, text, RIGHT + 18, y + 1, met ? INK : FADED, false);
	}

	private int need(GuiGraphicsExtractor graphics, int x, int y, int icon, String part) {
		return this.book.need(graphics, x, y, icon, label(part), about(this.menu.variety(), part));
	}

	// --- Pasar pagina

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		return event.isLeftMouse() && this.book.click(event.x() - this.leftPos, event.y() - this.topPos) || super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
		this.book.scroll(vertical);
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		return this.book.key(event.key()) || super.keyPressed(event);
	}

	/** Lo que no cabria en sus paginas para esta planta, o vacio. Lo miran las pruebas, en cada idioma. */
	public static String overflow(Font font, Variety plant, Component name) {
		var wrong = new StringBuilder(PlantBook.overflow(font, plant, name));
		for (String part : new String[] {"light", "water", "air", "warmth", "soil", "pets"}) {
			var problem = tooLong(font, plant.id() + " " + part, about(plant, part), PAGE - 16, 2);
			wrong.append(problem == null ? "" : problem);
		}
		return wrong.toString();
	}
}
