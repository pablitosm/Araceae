package es.hinata.araceae.client;

import es.hinata.araceae.Araceae;
import es.hinata.araceae.item.SubstrateItem;
import es.hinata.araceae.menu.PottingMenu;
import es.hinata.araceae.plant.Ingredient;
import es.hinata.araceae.plant.Mix;
import es.hinata.araceae.plant.Soil;
import es.hinata.araceae.plant.Variety;
import es.hinata.araceae.registry.ModItems;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

/**
 * La mesa de sustratos: a la izquierda, la receta en un papel; a la derecha, los ingredientes en la balda y el cuenco. Se echan cinco paladas
 * y se remueve arrastrando el raton en circulos. El dibujo sale de tools/potting.mjs.
 */
public final class PottingScreen extends AbstractContainerScreen<PottingMenu> {
	private static final Identifier ART = Araceae.id("textures/gui/potting_table.png");
	private static final int WIDTH = 320;
	private static final int HEIGHT = 200;
	private static final int INK = 0xFF4A3424;
	private static final int FADED = 0xFF8A6D4E;
	private static final int GREEN = 0xFF3F6B2A;
	private static final int CHALK = 0xFFE9EDE4;
	private static final int CHALK_GOOD = 0xFFB9DC8A;
	private static final int CHALK_BAD = 0xFFF0A890;
	private static final int WATER_COLOR = 0xFF5B8FE0;
	private static final int AIR_COLOR = 0xFFD8D2B4;

	private static final int PAPER = 16;
	private static final int PAPER_WIDTH = 112;
	private static final int SHELF = 142;
	private static final int JAR = 28;
	private static final int BOWL_X = 226;
	private static final int BOWL_Y = 102;
	private static final int BOWL_WIDTH = 60;
	private static final int BOWL_HEIGHT = 32;
	private static final int BOARD = 146;
	private static final int BOARD_WIDTH = 160;
	private static final double QUARTER = Math.PI / 2;
	private static final int DONE_MILLIS = 2200;
	private static final int CHUNKS = 84;
	private static final ItemLike[] JARS = {Items.DIRT, ModItems.BARK, Items.MOSS_BLOCK, ModItems.PERLITE, Items.CHARCOAL, Items.SAND};

	/** Un trocito: donde cae y donde acaba, en partes del cuenco. */
	private record Chunk(float fromX, float fromY, float toX, float toY, int size, float shade) {
	}

	private static final Chunk[][] HEAPS = new Chunk[Mix.SCOOPS][CHUNKS];

	static {
		var random = new Random(7);
		for (int scoop = 0; scoop < Mix.SCOOPS; scoop++) {
			double angle = scoop * Math.TAU / Mix.SCOOPS - 1.2;
			for (int i = 0; i < CHUNKS; i++) {
				double far = Math.sqrt(random.nextDouble()) * 0.93;
				double where = random.nextDouble() * Math.TAU;
				HEAPS[scoop][i] = new Chunk((float) (Math.cos(angle) * 0.48 + random.nextGaussian() * 0.17), (float) (Math.sin(angle) * 0.46 + random.nextGaussian() * 0.17),
						(float) (Math.cos(where) * far), (float) (Math.sin(where) * far), 4 + random.nextInt(4), 0.78F + random.nextFloat() * 0.4F);
			}
		}
	}

	private Soil chosen = Soil.HOUSE;
	private boolean stirring;
	private double lastAngle;
	private double pending;
	/** Lo que ha girado la mezcla, para dibujarla. */
	private double swirl;
	private int made;
	private long doneAt;
	private Mix last = Soil.HOUSE.recipe();
	private double mouseX;
	private double mouseY;

	public PottingScreen(PottingMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, WIDTH, HEIGHT);
	}

	private static Component text(String key, Object... args) {
		return Component.translatable("gui.araceae.potting." + key, args);
	}

	private static Component about(Soil soil) {
		return Component.translatable("mix.araceae.about." + soil.id());
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		art(graphics, this.leftPos, this.topPos, 0, 0, WIDTH, HEIGHT);
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics) {
		var window = this.minecraft.getWindow();
		this.mouseX = this.minecraft.mouseHandler.getScaledXPos(window) - this.leftPos;
		this.mouseY = this.minecraft.mouseHandler.getScaledYPos(window) - this.topPos;
		if (this.menu.made() != this.made) {
			this.made = this.menu.made();
			this.doneAt = Util.getMillis();
			this.stirring = false;
		}
		var scoops = this.menu.scoops();
		if (scoops.size() == Mix.SCOOPS) {
			this.last = Mix.of(scoops);
		}
		this.recipe(graphics);
		this.shelf(graphics, scoops);
		this.bowl(graphics, scoops);
		this.board(graphics, scoops);
	}

	private static void art(GuiGraphicsExtractor graphics, int x, int y, int u, int v, int width, int height) {
		graphics.blit(GuiPipeline.TEXTURED, ART, x, y, u, v, width, height, 512, 512);
	}

	private boolean over(int x, int y, int width, int height) {
		return this.mouseX >= x && this.mouseX < x + width && this.mouseY >= y && this.mouseY < y + height;
	}

	private void tooltip(GuiGraphicsExtractor graphics, Component text) {
		graphics.setTooltipForNextFrame(this.font, text, (int) this.mouseX + this.leftPos, (int) this.mouseY + this.topPos);
	}

	// --- El papel

	private void recipe(GuiGraphicsExtractor graphics) {
		for (Soil soil : Soil.values()) {
			int x = PAPER + soil.ordinal() * 16;
			if (soil == this.chosen) {
				graphics.fill(x, 17, x + 16, 36, 0x50C4694A);
				graphics.fill(x, 35, x + 16, 37, 0xFFC4694A);
			}
			graphics.fakeItem(SubstrateItem.of(soil.recipe(), 1), x, 18);
			if (this.over(x, 17, 16, 20)) {
				this.tooltip(graphics, SubstrateItem.name(soil.recipe()));
			}
		}
		int y = 42;
		for (var line : this.font.split(SubstrateItem.name(this.chosen.recipe()).copy().withStyle(ChatFormatting.BOLD), PAPER_WIDTH)) {
			graphics.text(this.font, line, PAPER, y, INK, false);
			y += 10;
		}
		graphics.text(this.font, about(this.chosen), PAPER, y, FADED, false);
		// Las cinco paladas, que se van tachando al echarlas.
		y = 74;
		var left = new ArrayList<>(this.menu.scoops());
		int x = PAPER;
		for (Ingredient each : Ingredient.values()) {
			for (int i = 0; i < this.chosen.recipe().count(each); i++) {
				graphics.fakeItem(new ItemStack(JARS[each.ordinal()]), x + 3, y);
				if (left.remove(each)) {
					PlantBook.icon(graphics, x + 9, y + 8, PlantBook.YES);
				}
				if (this.over(x, y, 22, 17)) {
					this.tooltip(graphics, Component.translatable("mix.araceae.of." + each.id()));
				}
				x += 22;
			}
		}
		var recipe = this.chosen.recipe();
		this.bar(graphics, PAPER, 98, PAPER_WIDTH, text("water"), recipe.water(), WATER_COLOR, INK);
		this.bar(graphics, PAPER, 110, PAPER_WIDTH, text("air"), recipe.air(), 0xFFB99A58, INK);
		graphics.text(this.font, text("faster"), PAPER, 123, FADED, false);
		graphics.text(this.font, text("for"), PAPER, 137, GREEN, false);
		if (this.chosen == Soil.ROOTING) {
			y = 149;
			for (var line : this.font.split(text("for.cuttings"), PAPER_WIDTH)) {
				graphics.text(this.font, line, PAPER, y, INK, false);
				y += 10;
			}
			return;
		}
		var plants = Arrays.stream(Variety.values()).filter(plant -> plant.soil() == this.chosen && plant.species() == plant).toList();
		int shown = Math.min(8, plants.size());
		for (int i = 0; i < shown; i++) {
			// Si no caben todas van pasando, despacio.
			var plant = plants.get(plants.size() <= 8 ? i : (int) ((Util.getMillis() / 3000 + i) % plants.size()));
			int px = PAPER + i % 4 * 28;
			int py = 147 + i / 4 * 20;
			graphics.fill(px, py, px + 26, py + 18, 0xFFFFFDF5);
			PlantBook.print(graphics, plant.id() + "_home", px + 1, py + 1, 24, 16, 1.9F);
			if (this.over(px, py, 26, 18)) {
				this.tooltip(graphics, plant.displayName());
			}
		}
	}

	/** Etiqueta a la izquierda y la barra detras, con sus rayitas en los limites. */
	private void bar(GuiGraphicsExtractor graphics, int x, int y, int width, Component label, int value, int color, int ink, int... marks) {
		int start = 66;
		graphics.text(this.font, label, x, y, ink, false);
		int length = width - start;
		graphics.fill(x + start, y, x + width, y + 8, 0xFF6B4E30);
		graphics.fill(x + start + 1, y + 1, x + width - 1, y + 7, 0xFFD6C294);
		graphics.fill(x + start + 1, y + 1, x + start + 1 + (length - 2) * value / 100, y + 7, color);
		graphics.fill(x + start + 1, y + 1, x + start + 1 + (length - 2) * value / 100, y + 2, 0x50FFFFFF);
		for (int mark : marks) {
			int at = x + start + 1 + (length - 2) * mark / 100;
			graphics.fill(at, y - 1, at + 1, y + 9, 0xFFF7C948);
		}
	}

	// --- La balda

	private void shelf(GuiGraphicsExtractor graphics, List<Ingredient> scoops) {
		for (Ingredient each : Ingredient.values()) {
			int x = SHELF + each.ordinal() * JAR;
			int needed = this.chosen.recipe().count(each) - (int) scoops.stream().filter(scoop -> scoop == each).count();
			boolean room = scoops.size() < Mix.SCOOPS;
			boolean hovered = room && this.over(x, 11, JAR - 1, 35);
			if (room && needed > 0) {
				art(graphics, x + 1, 11, 330, 0, 26, 34);
			}
			int owned = this.menu.owned(each);
			graphics.pose().pushMatrix();
			graphics.pose().translate(x + 6, hovered ? 13 : 15);
			graphics.fakeItem(new ItemStack(JARS[each.ordinal()]), 0, 0);
			graphics.pose().popMatrix();
			String count = owned >= 999 ? "-" : String.valueOf(owned);
			graphics.text(this.font, count, x + 14 - this.font.width(count) / 2, 35, owned == 0 ? CHALK_BAD : CHALK, true);
			if (this.over(x, 11, JAR - 1, 35)) {
				graphics.setComponentTooltipForNextFrame(this.font, List.of(text("how." + each.id()), text("numbers", each.water(), each.air()).copy().withStyle(ChatFormatting.GRAY)), (int) this.mouseX + this.leftPos, this.topPos + 68);
			}
		}
	}

	// --- El cuenco

	private boolean overBowl(double x, double y) {
		double dx = (x - BOWL_X) / (BOWL_WIDTH + 6);
		double dy = (y - BOWL_Y) / (BOWL_HEIGHT + 6);
		return dx * dx + dy * dy <= 1;
	}

	private void bowl(GuiGraphicsExtractor graphics, List<Ingredient> scoops) {
		float mixed = scoops.size() < Mix.SCOOPS ? 0 : (float) Math.min(1, (this.menu.stirred() + this.pending / QUARTER) / PottingMenu.STIRS);
		float ease = mixed * mixed * (3 - 2 * mixed);
		// Se dibujan salteados para que, al mezclarse, ningun ingrediente tape a los demas.
		for (int i = 0; i < CHUNKS; i++) {
			for (int scoop = 0; scoop < scoops.size(); scoop++) {
				var chunk = HEAPS[scoop][i];
				double x = chunk.fromX + (chunk.toX - chunk.fromX) * ease;
				double y = chunk.fromY + (chunk.toY - chunk.fromY) * ease;
				double far = Math.min(0.93, Math.hypot(x, y));
				// Por el centro da mas vueltas que por el borde.
				double angle = Math.atan2(y, x) + this.swirl * (1.15 - far * 0.5);
				int px = BOWL_X + (int) Math.round(Math.cos(angle) * far * BOWL_WIDTH);
				int py = BOWL_Y + (int) Math.round(Math.sin(angle) * far * BOWL_HEIGHT);
				int half = chunk.size / 2;
				graphics.fill(px - half, py - half + 1, px - half + chunk.size, py - half + chunk.size, 0x46000000);
				graphics.fill(px - half, py - half, px - half + chunk.size, py - half + chunk.size - 1, shade(scoops.get(scoop).color(), chunk.shade));
			}
		}
		float done = (Util.getMillis() - this.doneAt) / (float) DONE_MILLIS;
		if (this.made > 0 && done < 1) {
			graphics.pose().pushMatrix();
			graphics.pose().translate(BOWL_X - 16, BOWL_Y - 16 - 10 * (float) Math.sin(done * Math.PI));
			graphics.pose().scale(2, 2);
			graphics.fakeItem(SubstrateItem.of(this.last, 1), 0, 0);
			graphics.pose().popMatrix();
			var count = Component.literal("x" + PottingMenu.BATCH);
			graphics.text(this.font, count, BOWL_X + 18, BOWL_Y + 4, CHALK, true);
		} else if (scoops.size() == Mix.SCOOPS) {
			boolean here = this.overBowl(this.mouseX, this.mouseY);
			art(graphics, (here ? (int) this.mouseX : BOWL_X + 14) - 4, (here ? (int) this.mouseY : BOWL_Y - 6) - 22, 330, 40, 26, 26);
		} else if (!scoops.isEmpty() && this.overBowl(this.mouseX, this.mouseY)) {
			this.tooltip(graphics, text("empty"));
		}
	}

	private static int shade(int color, float by) {
		int out = 0xFF;
		for (int shift = 16; shift >= 0; shift -= 8) {
			out = out << 8 | Math.min(255, Math.round((color >> shift & 255) * by));
		}
		return out;
	}

	// --- La pizarra: como va quedando

	private void board(GuiGraphicsExtractor graphics, List<Ingredient> scoops) {
		var now = scoops.isEmpty() ? null : Mix.of(scoops);
		this.bar(graphics, BOARD, 152, BOARD_WIDTH, text("water"), now == null ? 0 : now.water(), WATER_COLOR, CHALK, this.chosen.minWater(), this.chosen.maxWater());
		this.bar(graphics, BOARD, 163, BOARD_WIDTH, text("air"), now == null ? 0 : now.air(), AIR_COLOR, CHALK, this.chosen.minAir());
		int missing = Mix.SCOOPS - scoops.size();
		Component line = this.made > 0 && Util.getMillis() - this.doneAt < DONE_MILLIS ? text("done", PottingMenu.BATCH) : missing == 1 ? text("add.one") : missing > 0 ? text("add", missing)
				: this.stirring && this.menu.stirred() > 0 || !this.overBowl(this.mouseX, this.mouseY) && Util.getMillis() / 2500 % 2 == 0 ? suits(Mix.of(scoops), false) : text("stir");
		boolean favourite = missing == 0 && !suitable(Mix.of(scoops)).isEmpty();
		graphics.text(this.font, line, BOARD, 176, favourite ? CHALK_GOOD : CHALK, false);
		if (missing == 0 && this.over(BOARD, 174, BOARD_WIDTH, 12)) {
			this.tooltip(graphics, suits(Mix.of(scoops), true));
		}
	}

	private static List<Soil> suitable(Mix mix) {
		return Arrays.stream(Soil.values()).filter(soil -> soil.suits(mix)).toList();
	}

	/** Para quien vale; si es una receta, primero la suya. En la pizarra cabe una y cuantas mas hay; al pasar el raton salen todas. */
	private static Component suits(Mix mix, boolean all) {
		var good = new ArrayList<>(suitable(mix));
		if (good.isEmpty()) {
			return text("suits.none");
		}
		if (mix.recipe() != null && good.remove(mix.recipe())) {
			good.addFirst(mix.recipe());
		}
		var names = Component.empty().append(text("suit." + good.getFirst().id()));
		for (int i = 1; all && i < good.size(); i++) {
			names.append(", ").append(text("suit." + good.get(i).id()));
		}
		if (!all && good.size() > 1) {
			names.append(" +" + (good.size() - 1));
		}
		return text("suits", names);
	}

	// --- Raton

	private void press(int button) {
		this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, button);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double x = event.x() - this.leftPos;
		double y = event.y() - this.topPos;
		if (!event.isLeftMouse()) {
			return super.mouseClicked(event, doubleClick);
		}
		if (y >= 17 && y < 37 && x >= PAPER && x < PAPER + Soil.values().length * 16) {
			this.chosen = Soil.values()[(int) (x - PAPER) / 16];
			return true;
		}
		if (y >= 11 && y < 46 && x >= SHELF && x < SHELF + JAR * Ingredient.values().length) {
			this.press((int) (x - SHELF) / JAR);
			return true;
		}
		if (this.overBowl(x, y)) {
			if (this.menu.scoops().size() == Mix.SCOOPS) {
				this.stirring = true;
				this.lastAngle = angle(x, y);
			} else if (!this.menu.scoops().isEmpty()) {
				this.press(PottingMenu.EMPTY_BOWL);
			}
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	private static double angle(double x, double y) {
		return Math.atan2((y - BOWL_Y) / BOWL_HEIGHT, (x - BOWL_X) / BOWL_WIDTH);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (!this.stirring) {
			return super.mouseDragged(event, dx, dy);
		}
		double now = angle(event.x() - this.leftPos, event.y() - this.topPos);
		double turned = Math.IEEEremainder(now - this.lastAngle, Math.TAU);
		this.lastAngle = now;
		this.swirl += turned * 0.7;
		this.pending += Math.abs(turned);
		while (this.pending >= QUARTER) {
			this.pending -= QUARTER;
			this.press(PottingMenu.STIR);
		}
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		this.stirring = false;
		return super.mouseReleased(event);
	}

	/** Para las pruebas: elige una receta por su nombre. */
	public void choose(Soil soil) {
		this.chosen = soil;
	}

	/** Lo que no cabria, o vacio. Lo miran las pruebas, en cada idioma. */
	public static String overflow(Font font) {
		var wrong = new StringBuilder();
		for (Soil soil : Soil.values()) {
			int lines = font.split(SubstrateItem.name(soil.recipe()).copy().withStyle(ChatFormatting.BOLD), PAPER_WIDTH).size();
			if (lines > 2 || font.width(about(soil)) > PAPER_WIDTH + 4 || font.width(suits(soil.recipe(), false)) > BOARD_WIDTH + 2) {
				wrong.append("mix %s: %d lines, %d of %d, %d of %d; ".formatted(soil.id(), lines, font.width(about(soil)), PAPER_WIDTH, font.width(suits(soil.recipe(), false)), BOARD_WIDTH));
			}
		}
		for (Component each : List.of(text("water"), text("air"))) {
			if (font.width(each) > 65) {
				wrong.append("%s: %d of 65; ".formatted(each.getString(), font.width(each)));
			}
		}
		if (font.width(text("faster")) > PAPER_WIDTH + 2) {
			wrong.append("faster: %d of %d; ".formatted(font.width(text("faster")), PAPER_WIDTH));
		}
		for (Component each : List.of(text("stir"), text("suits.none"), text("done", 4), text("add", 5))) {
			if (font.width(each) > BOARD_WIDTH + 2) {
				wrong.append("%s: %d of %d; ".formatted(each.getString(), font.width(each), BOARD_WIDTH));
			}
		}
		return wrong.toString();
	}
}
