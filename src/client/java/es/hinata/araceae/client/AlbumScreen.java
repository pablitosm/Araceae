package es.hinata.araceae.client;

import static es.hinata.araceae.client.PlantBook.*;

import es.hinata.araceae.Araceae;
import es.hinata.araceae.item.Album;
import es.hinata.araceae.plant.Variety;
import es.hinata.araceae.registry.ModItems;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** El album: un hueco por planta, con su foto si ya la has tenido. Pulsar una foto abre su pagina. */
public final class AlbumScreen extends Screen {
	private static final int COLUMNS = 3;
	private static final int STEP_X = 43;
	private static final int STEP_Y = 33;
	private static final int FRAME_X = 40;
	private static final int FRAME_Y = 30;
	private static final int GROUP_ROW = 13;
	private static final int SHADOW = 24;
	private static final int BAR = 0xFF6BA544;
	private static final int GAP = 0x40C9B286;
	private static final int GAP_EDGE = 0xFFC9B286;
	private static final int SHADOW_COLOR = 0x48000000;

	/** Una fila de huecos. El primero de su grupo en la pagina lleva encima el nombre. */
	private record Row(Variety.Group group, boolean first, List<Variety> plants) {
	}

	private final Map<Variety, Integer> photos;
	private final List<Spread> spreads = new ArrayList<>();
	private final Map<Variety, Integer> plants = new EnumMap<>(Variety.class);
	private final Map<Variety.Group, Integer> groups = new EnumMap<>(Variety.Group.class);
	private final PlantBook book;

	public AlbumScreen(Map<Variety, Integer> photos) {
		super(ModItems.ALBUM.getDefaultInstance().getHoverName());
		this.photos = photos;
		this.spreads.add(new Spread(this::cover, this::contents));
		var pages = pages();
		for (int i = 0; i < pages.size(); i += 2) {
			var left = pages.get(i);
			var right = i + 1 < pages.size() ? pages.get(i + 1) : List.<Row>of();
			int spread = this.spreads.size();
			left.forEach(row -> this.groups.putIfAbsent(row.group(), spread));
			right.forEach(row -> this.groups.putIfAbsent(row.group(), spread));
			this.spreads.add(new Spread(graphics -> this.slots(graphics, LEFT, left), graphics -> this.slots(graphics, RIGHT, right)));
		}
		for (var page : pages) {
			for (Row row : page) {
				for (Variety plant : row.plants()) {
					if (photos.containsKey(plant)) {
						this.plants.put(plant, this.spreads.size());
						this.spreads.add(new Spread(graphics -> this.portrait(graphics, plant), graphics -> this.book().story(graphics, plant)));
					}
				}
			}
		}
		this.book = new PlantBook(this.font, List.of(new Tab(BOOK, guide("index"), 0), new Tab(LEAF, guide("plants"), 1)), this.spreads, 0);
	}

	private PlantBook book() {
		return this.book;
	}

	private static Component text(String key, Object... args) {
		return Component.translatable("gui.araceae.album." + key, args);
	}

	private static Component guide(String key, Object... args) {
		return Component.translatable("guide.araceae." + key, args);
	}

	private static Component name(Variety.Group group) {
		return guide("group." + group.name().toLowerCase(Locale.ROOT));
	}

	private static List<Variety> of(Variety.Group group) {
		return Arrays.stream(Variety.values()).filter(plant -> plant.group() == group).toList();
	}

	private static List<List<Row>> pages() {
		List<List<Row>> pages = new ArrayList<>();
		int left = 0;
		for (Variety.Group group : Variety.Group.values()) {
			var plants = of(group);
			for (int i = 0; i < plants.size(); i += COLUMNS) {
				boolean first = i == 0;
				if (STEP_Y + (first ? GROUP_ROW : 0) > left) {
					pages.add(new ArrayList<>());
					left = ARROW_Y - TOP;
					first = true;
				}
				pages.getLast().add(new Row(group, first, plants.subList(i, Math.min(i + COLUMNS, plants.size()))));
				left -= STEP_Y + (first ? GROUP_ROW : 0);
			}
		}
		return pages;
	}

	// --- Portada

	private void cover(GuiGraphicsExtractor graphics) {
		var last = this.photos.entrySet().stream().max(Map.Entry.comparingByValue()).map(entry -> entry.getKey().id() + "_home").orElse("guide_pots_home");
		this.book.photo(graphics, last, text(this.photos.isEmpty() ? "empty" : "last"), -1.4F);
		int total = Variety.values().length;
		int y = this.book.centered(graphics, this.title.copy().withStyle(ChatFormatting.BOLD), BELOW_PHOTO, INK);
		art(graphics, LEFT, y + 3, 0, 220, PAGE, 8);
		graphics.fill(LEFT + 1, y + 4, LEFT + 1 + this.photos.size() * (PAGE - 2) / total, y + 10, BAR);
		this.book.centered(graphics, this.photos.size() == total ? text("complete") : text("count", this.photos.size(), total), y + 15, GREEN);
	}

	private void contents(GuiGraphicsExtractor graphics) {
		int y = this.book.heading(graphics, RIGHT, guide("plants"));
		for (var group : this.groups.entrySet()) {
			this.book.link(graphics, name(group.getKey()), RIGHT, y, PAGE - 30, LINE, RIGHT + 4, group.getValue());
			this.count(graphics, group.getKey(), RIGHT, y + 1);
			y += LINE;
		}
	}

	private void count(GuiGraphicsExtractor graphics, Variety.Group group, int x, int y) {
		var plants = of(group);
		long have = plants.stream().filter(this.photos::containsKey).count();
		var count = have + "/" + plants.size();
		graphics.text(this.font, count, x + PAGE - this.font.width(count), y, have == plants.size() ? GREEN : FADED, false);
	}

	// --- Huecos

	private void slots(GuiGraphicsExtractor graphics, int x, List<Row> rows) {
		int y = TOP;
		for (Row row : rows) {
			if (row.first()) {
				graphics.text(this.font, name(row.group()).copy().withStyle(ChatFormatting.BOLD), x, y + 1, GREEN, false);
				this.count(graphics, row.group(), x, y + 1);
				y += GROUP_ROW;
			}
			for (int i = 0; i < row.plants().size(); i++) {
				this.slot(graphics, row.plants().get(i), x + i * STEP_X, y);
			}
			y += STEP_Y;
		}
	}

	private void slot(GuiGraphicsExtractor graphics, Variety plant, int x, int y) {
		var day = this.photos.get(plant);
		boolean hovered = this.book.hovered(x, y, FRAME_X, FRAME_Y);
		if (day != null) {
			graphics.fill(x + 1, y + 1, x + FRAME_X, y + FRAME_Y, FADED);
			graphics.fill(x, y, x + FRAME_X - 1, y + FRAME_Y - 1, hovered ? HOVERED : 0xFFFFFDF5);
			print(graphics, plant.id() + "_home", x + 2, y + 2, FRAME_X - 5, FRAME_Y - 5, 1.7F);
			this.book.area(x, y, FRAME_X, FRAME_Y, this.plants.get(plant));
		} else {
			graphics.fill(x, y, x + FRAME_X - 1, y + FRAME_Y - 1, GAP);
			graphics.outline(x, y, FRAME_X - 1, FRAME_Y - 1, GAP_EDGE);
			// La sombra de la planta, para ir a buscarla.
			graphics.blit(GuiPipeline.TEXTURED, Araceae.id("textures/block/" + plant.id() + "/free_3" + (plant.unstable() ? "_1" : "") + ".png"),
					x + (FRAME_X - 1 - SHADOW) / 2, y + FRAME_Y - 3 - SHADOW, 0, 0, SHADOW, SHADOW, SHADOW, SHADOW, SHADOW_COLOR);
		}
		if (hovered) {
			this.book.tooltip(graphics, day == null ? text("missing", plant.displayName(), home(plant)) : text("day", plant.displayName(), day));
		}
	}

	private void portrait(GuiGraphicsExtractor graphics, Variety plant) {
		this.book.portrait(graphics, plant, guide("name." + plant.id()), text("since", this.photos.get(plant)));
		var back = guide("back.list", name(plant.group()));
		int width = this.font.width(back);
		this.book.link(graphics, back, LEFT + PAGE - width, ARROW_Y - 1, width, LINE, LEFT + PAGE - width, this.groups.get(plant.group()));
	}

	// --- La pantalla

	private int left() {
		return (this.width - WIDTH) / 2;
	}

	private int top() {
		return (this.height - HEIGHT) / 2;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		this.book.cover(graphics, this.left(), this.top());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		graphics.pose().pushMatrix();
		graphics.pose().translate(this.left(), this.top());
		this.book.pages(graphics, this.left(), this.top());
		graphics.pose().popMatrix();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	public int spread() {
		return this.book.spread();
	}

	public int size() {
		return this.book.size();
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		return event.isLeftMouse() && this.book.click(event.x() - this.left(), event.y() - this.top()) || super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
		this.book.scroll(vertical);
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (this.minecraft.options.keyInventory.matches(event)) {
			this.onClose();
			return true;
		}
		return this.book.key(event.key()) || super.keyPressed(event);
	}

	/** Lo que no cabria, o vacio. Lo miran las pruebas, en cada idioma. */
	public static String overflow(Font font) {
		List<String> wrong = new ArrayList<>();
		for (String key : new String[] {"empty", "last"}) {
			wrong.add(tooLong(font, key, text(key).copy().withStyle(ChatFormatting.ITALIC), PAGE - 8, 1));
		}
		wrong.add(tooLong(font, "complete", text("complete"), PAGE, 2));
		wrong.add(tooLong(font, "title", ModItems.ALBUM.getDefaultInstance().getHoverName().copy().withStyle(ChatFormatting.BOLD), PAGE, 2));
		for (Variety.Group group : Variety.Group.values()) {
			wrong.add(tooLong(font, "group " + group, name(group).copy().withStyle(ChatFormatting.BOLD), PAGE - 20, 1));
		}
		wrong.removeIf(line -> line == null || line.isEmpty());
		return String.join("", wrong);
	}
}
