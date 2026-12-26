package es.hinata.araceae.client;

import static es.hinata.araceae.client.PlantBook.*;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Una pantalla que es solo un libro: la guia y el album. */
abstract class BookScreen extends Screen {
	protected BookScreen(Component title) {
		super(title);
	}

	protected abstract PlantBook book();

	public int spread() {
		return this.book().spread();
	}

	public int size() {
		return this.book().size();
	}

	private int left() {
		return (this.width - WIDTH) / 2;
	}

	private int top() {
		return (this.height - HEIGHT) / 2;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		this.book().cover(graphics, this.left(), this.top());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		graphics.pose().pushMatrix();
		graphics.pose().translate(this.left(), this.top());
		this.book().pages(graphics, this.left(), this.top());
		graphics.pose().popMatrix();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		return event.isLeftMouse() && this.book().click(event.x() - this.left(), event.y() - this.top()) || super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
		this.book().scroll(vertical);
		return true;
	}

	/** La tecla del inventario tambien la cierra, como en los demas menus. */
	@Override
	public boolean keyPressed(KeyEvent event) {
		if (this.minecraft.options.keyInventory.matches(event)) {
			this.onClose();
			return true;
		}
		return this.book().key(event.key()) || super.keyPressed(event);
	}
}
