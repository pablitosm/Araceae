package es.hinata.araceae.client;

import es.hinata.araceae.Araceae;
import es.hinata.araceae.menu.MeterMenu;
import es.hinata.araceae.plant.Care;
import es.hinata.araceae.plant.Condition;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/** Panel del medidor: la planta, tres barras, el aire y el sol, y lo mas urgente. El fondo lo dibuja tools/plants.mjs. */
public final class MeterScreen extends AbstractContainerScreen<MeterMenu> {
	private static final Identifier BACKGROUND = Araceae.id("textures/gui/plant_meter.png");
	private static final int WIDTH = 176;
	private static final int HEIGHT = 148;
	private static final int MARGIN = 8;
	private static final int BAR_X = 45;
	private static final int BAR_WIDTH = 96;
	private static final int BAR_HEIGHT = 5;
	private static final int[] BAR_Y = {43, 56, 69};
	private static final int AIR_Y = 83;
	private static final int SUN_Y = 94;
	private static final int ADVICE_Y = 113;
	private static final int MAX_LIGHT = 15;
	private static final int WEAK = 50;

	/** El gris de los titulos de vanilla. */
	private static final int TEXT = 0xFF404040;
	private static final int BAD = 0xFFA02020;
	private static final int WATER = 0xFF4A7FD6;
	private static final int VIGOR = 0xFF5C9A3A;
	private static final int LIGHT = 0xFFE0B63C;
	private static final int LOW = 0xFFB84038;
	private static final int MARK = 0xFF202020;

	public MeterScreen(MeterMenu menu, Inventory inventory, Component title) {
		super(menu, inventory, title, WIDTH, HEIGHT);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		graphics.blit(GuiPipeline.TEXTURED, BACKGROUND, this.leftPos, this.topPos, 0.0F, 0.0F, WIDTH, HEIGHT, 256, 256);
	}

	/** Aqui el origen ya es la esquina del panel. */
	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics) {
		var icon = this.menu.icon();
		graphics.item(icon, MARGIN + 1, MARGIN + 1);
		int y = MARGIN;
		for (var line : this.font.split(icon.getHoverName(), WIDTH - 32 - MARGIN)) {
			graphics.text(this.font, line, 32, y, TEXT, false);
			y += 9;
		}
		boolean tended = this.menu.tended();
		var age = Component.translatable("message.araceae.age." + this.menu.age());
		graphics.text(this.font, tended ? age : Component.translatable("gui.araceae.meter.wild", age), 32, y, 0xFF707070, false);

		int water = this.menu.water();
		int light = this.menu.light();
		int minLight = this.menu.variety().minLight();
		this.bar(graphics, 0, "water", tended, water, Care.MAX_WATER, water >= Care.DRY && water <= Care.SOGGY, WATER, Care.DRY, Care.SOGGY);
		this.bar(graphics, 1, "vigour", tended, this.menu.vigor(), Care.MAX_VIGOR, this.menu.vigor() >= WEAK, VIGOR);
		this.bar(graphics, 2, "light", true, light, MAX_LIGHT, light >= minLight, LIGHT, minLight);

		boolean burns = this.menu.openSky() && !this.menu.variety().likesSun();
		this.row(graphics, AIR_Y, "air", this.menu.freezing() ? "freezing" : this.menu.humid() ? "humid" : "dry", this.menu.freezing() || !this.menu.humid() && !this.menu.variety().hardy());
		this.row(graphics, SUN_Y, "sun", !this.menu.openSky() ? "shade" : burns ? "burns" : "direct", burns);

		var condition = this.menu.condition();
		y = ADVICE_Y;
		for (var line : this.font.split(condition.text(), WIDTH - 2 * MARGIN)) {
			graphics.text(this.font, line, MARGIN, y, condition == Condition.GOOD ? TEXT : BAD, false);
			y += 10;
		}
	}

	private void row(GuiGraphicsExtractor graphics, int y, String label, String value, boolean bad) {
		graphics.text(this.font, Component.translatable("gui.araceae.meter." + label), MARGIN, y, TEXT, false);
		graphics.text(this.font, Component.translatable("gui.araceae.meter." + label + "." + value), BAR_X, y, bad ? BAD : TEXT, false);
	}

	/** marks: los limites de lo bueno, como rayitas en la barra. */
	private void bar(GuiGraphicsExtractor graphics, int index, String label, boolean known, int value, int max, boolean good, int color, int... marks) {
		int y = BAR_Y[index];
		graphics.text(this.font, Component.translatable("gui.araceae.meter." + label), MARGIN, y - 1, TEXT, false);
		if (!known) {
			graphics.text(this.font, "-", BAR_X + BAR_WIDTH + 6, y - 1, TEXT, false);
			return;
		}
		int filled = Math.clamp(value, 0, max) * BAR_WIDTH / max;
		graphics.fill(BAR_X, y, BAR_X + filled, y + BAR_HEIGHT, good ? color : LOW);
		graphics.fill(BAR_X, y, BAR_X + filled, y + 1, 0x50FFFFFF);
		for (int mark : marks) {
			int x = BAR_X + mark * BAR_WIDTH / max;
			graphics.fill(x, y, x + 1, y + BAR_HEIGHT, MARK);
		}
		graphics.text(this.font, String.valueOf(value), BAR_X + BAR_WIDTH + 6, y - 1, good ? TEXT : BAD, false);
	}
}
