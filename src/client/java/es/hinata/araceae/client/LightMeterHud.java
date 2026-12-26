package es.hinata.araceae.client;

import es.hinata.araceae.plant.LightReading;
import es.hinata.araceae.plant.LightReading.Verdict;
import es.hinata.araceae.plant.Variety;
import es.hinata.araceae.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Con el medidor en la mano, un cartelito dice la luz de lo que se mira y si le va bien. */
public final class LightMeterHud {
	private static final int WIDTH = 196;
	private static final int HEIGHT = 48;
	private static final int PAD = 7;
	/** Por encima de los corazones y del nombre del objeto. */
	private static final int ABOVE_HOTBAR = 62;
	private static final int CELL = 10;
	private static final int INK = 0xFF4A3424;
	private static final int GREEN = 0xFF3F6B2A;
	private static final int RED = 0xFFB03A2A;
	private static final int AMBER = 0xFFA85A14;

	private LightMeterHud() {
	}

	private static Component text(String key, Object... args) {
		return Component.translatable("gui.araceae.light." + key, args);
	}

	static void draw(GuiGraphicsExtractor graphics) {
		var client = Minecraft.getInstance();
		var player = client.player;
		if (player == null || client.level == null || client.gui.screen() != null || !player.getMainHandItem().is(ModItems.METER) && !player.getOffhandItem().is(ModItems.METER)) {
			return;
		}
		boolean aiming = client.hitResult instanceof BlockHitResult && client.hitResult.getType() == HitResult.Type.BLOCK;
		var reading = aiming ? LightReading.of(client.level, (BlockHitResult) client.hitResult) : LightReading.at(client.level, player.blockPosition());
		draw(graphics, client.font, reading, aiming, (graphics.guiWidth() - WIDTH) / 2, graphics.guiHeight() - ABOVE_HOTBAR - HEIGHT);
	}

	private static final int NAME_ROOM = WIDTH - PAD * 3 - 37;

	/** El entero; si no cabe, sin el parentesis, y si tampoco, el corto de la guia. */
	private static Component name(Font font, Variety plant) {
		if (font.width(plant.displayName()) <= NAME_ROOM) {
			return plant.displayName();
		}
		String whole = plant.displayName().getString();
		int bracket = whole.indexOf(" (");
		if (bracket > 0 && font.width(whole.substring(0, bracket)) <= NAME_ROOM) {
			return Component.literal(whole.substring(0, bracket));
		}
		return Component.translatable("guide.araceae.short." + plant.id());
	}

	private static Component title(Font font, LightReading reading, boolean aiming) {
		if (reading.name() != null) {
			return Component.literal(font.plainSubstrByWidth(reading.name().getString(), NAME_ROOM));
		}
		return reading.plant() != null ? name(font, reading.plant()) : text(aiming ? "spot" : "here");
	}

	private static Component verdict(LightReading reading) {
		var plant = reading.plant();
		if (plant == null) {
			return text(reading.sun() ? "suits.sun" : "suits", reading.suited(), Variety.values().length);
		}
		return text(reading.verdict(plant).name().toLowerCase(java.util.Locale.ROOT), plant.minLight());
	}

	private static void draw(GuiGraphicsExtractor graphics, Font font, LightReading reading, boolean aiming, int x, int y) {
		graphics.fill(x + 2, y + 2, x + WIDTH + 2, y + HEIGHT + 2, 0x50000000);
		graphics.fill(x, y, x + WIDTH, y + HEIGHT, 0xFF5A3B21);
		graphics.fill(x + 1, y + 1, x + WIDTH - 1, y + HEIGHT - 1, 0xFFB9854F);
		graphics.fill(x + 3, y + 3, x + WIDTH - 3, y + HEIGHT - 3, 0xFFF5EACD);
		var plant = reading.plant();
		var number = Component.literal(reading.light() + " / " + LightReading.MAX);
		graphics.text(font, title(font, reading, aiming), x + PAD, y + 7, INK, false);
		graphics.text(font, number, x + WIDTH - PAD - font.width(number), y + 7, INK, false);
		var verdict = plant == null ? Verdict.GOOD : reading.verdict(plant);
		boolean bad = verdict == Verdict.DARK || verdict == Verdict.BURNS;
		// Quince casillas, una por punto; las que pide la planta y faltan, en rojo claro.
		int start = x + PAD + 14;
		PlantBook.icon(graphics, x + PAD, y + 18, PlantBook.SUN);
		for (int i = 0; i < LightReading.MAX; i++) {
			int cell = start + i * (CELL + 1);
			boolean lit = i < reading.light();
			boolean missing = !lit && plant != null && i < plant.minLight();
			graphics.fill(cell, y + 19, cell + CELL, y + 28, 0xFF6B4E30);
			graphics.fill(cell + 1, y + 20, cell + CELL - 1, y + 27, lit ? verdict == Verdict.BURNS ? 0xFFE8743A : 0xFFF2B632 : missing ? 0xFFE8A89A : 0xFFD6C294);
			if (lit) {
				graphics.fill(cell + 1, y + 20, cell + CELL - 1, y + 21, 0x60FFFFFF);
			}
		}
		if (plant != null) {
			// La raya del minimo.
			int mark = start + plant.minLight() * (CELL + 1) - 1;
			graphics.fill(mark, y + 17, mark + 1, y + 30, INK);
		}
		graphics.text(font, verdict(reading), x + PAD, y + 34, bad ? RED : plant == null && reading.sun() ? AMBER : GREEN, false);
	}

	/** Lo que no cabria, o vacio. Lo miran las pruebas, en cada idioma. */
	public static String overflow(Font font) {
		var wrong = new StringBuilder();
		int room = WIDTH - PAD * 2;
		for (Variety plant : Variety.values()) {
			if (font.width(name(font, plant)) > room - PAD - font.width("15 / 15")) {
				wrong.append("%s: %d; ".formatted(name(font, plant).getString(), font.width(name(font, plant))));
			}
		}
		for (Verdict each : Verdict.values()) {
			var line = text(each.name().toLowerCase(java.util.Locale.ROOT), 13);
			if (font.width(line) > room) {
				wrong.append("%s: %d of %d; ".formatted(line.getString(), font.width(line), room));
			}
		}
		for (String each : new String[] {"suits", "suits.sun"}) {
			if (font.width(text(each, 78, 78)) > room) {
				wrong.append("%s: %d of %d; ".formatted(each, font.width(text(each, 78, 78)), room));
			}
		}
		return wrong.toString();
	}
}
