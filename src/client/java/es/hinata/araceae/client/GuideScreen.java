package es.hinata.araceae.client;

import static es.hinata.araceae.client.PlantBook.*;

import es.hinata.araceae.item.Guide;
import es.hinata.araceae.plant.Variety;
import es.hinata.araceae.registry.ModBlocks;
import es.hinata.araceae.registry.ModItems;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

/** La guia, con el mismo libro del medidor: temas con foto, problemas con su remedio, recetas y dos dobles paginas por planta. */
public final class GuideScreen extends Screen {
	/** Un tema: su texto en tools/guide.mjs y su foto. */
	private record Topic(String id, String photo) {
	}

	private static final List<Topic> CARE = List.of(new Topic("start", "monstera_adansonii_wild"), new Topic("watering", "spathiphyllum_wallisii_home"), new Topic("light", "ficus_lyrata_home"),
			new Topic("place", "maranta_leuconeura_wild"), new Topic("reading", "goeppertia_orbifolia_home"), new Topic("pots", "guide_pots_home"), new Topic("growing", "monstera_deliciosa_wild"),
			new Topic("cuttings", "guide_cups_home"), new Topic("seeds", "anthurium_andraeanum_home"), new Topic("hybrids", "philodendron_splendid_home"), new Topic("variegation", "monstera_deliciosa_albo_home"));

	/** Cada problema y lo que lo arregla. */
	private static final Map<String, List<ItemLike>> PROBLEMS = new LinkedHashMap<>();

	/** Una receta, por filas; null es un hueco. */
	private record Recipe(ItemLike result, int count, ItemLike[]... rows) {
		private Component name() {
			return new ItemStack(this.result).getHoverName();
		}

		/** Con una sola fila, el nombre va debajo de todo; si no, bajo lo que sale. */
		private boolean flat() {
			return this.rows.length == 1;
		}

		private int height(Font font) {
			return this.flat() ? SLOT + 16 : Math.max(this.rows.length * SLOT, SLOT + 2 + LINE * lines(font, this.name(), NAME)) + 6;
		}
	}

	private static final int SLOT = 17;
	/** Lo ancho del nombre junto a la cuadricula. */
	private static final int NAME = PAGE - 3 * SLOT - 6;
	private static final List<Recipe> RECIPES;

	static {
		PROBLEMS.put("thirst", List.of(ModItems.WATERING_CAN));
		PROBLEMS.put("root_rot", List.of(Items.SHEARS));
		PROBLEMS.put("sunburn", List.of(Items.OAK_LEAVES));
		PROBLEMS.put("leaf_spot", List.of(ModItems.FUNGICIDE, Items.SHEARS));
		PROBLEMS.put("spider_mites", List.of(ModItems.SOAP, Items.WATER_BUCKET));
		PROBLEMS.put("thrips", List.of(ModItems.SOAP));
		PROBLEMS.put("mealybugs", List.of(ModItems.SOAP));

		var pots = ModBlocks.POTS;
		var white = pots.get("white_pot");
		RECIPES = List.of(
				new Recipe(ModItems.WATERING_CAN, 1, row(null, null, Items.COPPER_INGOT), row(Items.COPPER_INGOT, Items.BUCKET, null)),
				new Recipe(ModItems.METER, 1, row(Items.COPPER_INGOT), row(Items.REDSTONE), row(Items.STICK)),
				new Recipe(ModItems.SOAP, 1, row(Items.GLASS_BOTTLE, Items.CHARCOAL, Items.WHEAT_SEEDS)),
				new Recipe(ModItems.FUNGICIDE, 1, row(Items.GLASS_BOTTLE, Items.COPPER_NUGGET, Items.BONE_MEAL)),
				new Recipe(ModItems.MOSS_POLE, 4, row(Items.MOSS_BLOCK), row(Items.STICK), row(Items.MOSS_BLOCK)),
				new Recipe(ModItems.POT, 1, row(Items.BRICK, Items.DIRT, Items.BRICK), row(null, Items.BRICK, null)),
				new Recipe(pots.get("clear_cup"), 4, row(Items.GLASS_PANE, Items.DIRT, Items.GLASS_PANE), row(null, Items.GLASS_PANE, null)),
				new Recipe(pots.get("basket_pot"), 1, row(Items.BAMBOO, Items.DIRT, Items.BAMBOO), row(Items.BAMBOO, Items.BAMBOO, Items.BAMBOO)),
				new Recipe(pots.get("stand_pot"), 1, row(null, white, null), row(Items.STICK, null, Items.STICK)),
				new Recipe(pots.get("terracotta_pot"), 1, row(Items.FLOWER_POT, Items.DIRT)),
				new Recipe(pots.get("face_pot"), 1, row(white, Items.INK_SAC)),
				new Recipe(pots.get("leaf_pot"), 1, row(white, Items.VINE)),
				new Recipe(pots.get("tile_pot"), 1, row(white, Items.LAPIS_LAZULI)),
				new Recipe(ModBlocks.PLANTS.get(Variety.MONSTERA_DELICIOSA_THAI), 1, row(ModBlocks.PLANTS.get(Variety.MONSTERA_DELICIOSA), Items.GLASS_BOTTLE), row(Items.SUGAR, Items.DIAMOND)));
	}

	private static final int THUMB_WIDTH = 24;
	private static final int THUMB_HEIGHT = 18;
	private static final int PLANT_ROW = 20;
	private static final int GROUP_ROW = 13;

	/** Por donde se quedo abierta. */
	private static int lastSpread;

	private final List<Spread> spreads = new ArrayList<>();
	private final Map<Variety, Integer> plants = new EnumMap<>(Variety.class);
	private final Map<Variety, Integer> lists = new EnumMap<>(Variety.class);
	private final Map<String, Integer> topics = new LinkedHashMap<>();
	private final PlantBook book;

	public GuideScreen() {
		super(ModItems.GUIDE.getDefaultInstance().getHoverName());
		this.spreads.add(new Spread(this::cover, this::contents));
		for (Topic topic : CARE) {
			this.add(topic.id(), graphics -> this.scene(graphics, topic), graphics -> this.book().paragraph(graphics, Guide.body(topic.id()), RIGHT, this.book().heading(graphics, RIGHT, text(topic.id())), PAGE, INK));
		}
		this.add("problems", this::gallery, graphics -> this.book().paragraph(graphics, Guide.body("problems"), RIGHT, this.book().heading(graphics, RIGHT, text("problems")), PAGE, INK));
		PROBLEMS.forEach((id, remedies) -> this.add(id, graphics -> this.symptoms(graphics, id), graphics -> this.remedy(graphics, id, remedies)));

		var recipes = recipePages(this.font);
		for (int i = 0; i < recipes.size(); i += 2) {
			var left = recipes.get(i);
			var right = i + 1 < recipes.size() ? recipes.get(i + 1) : List.<Recipe>of();
			this.add("recipes", graphics -> this.recipes(graphics, LEFT, left), graphics -> this.recipes(graphics, RIGHT, right));
		}

		var pages = plantPages();
		int first = this.spreads.size();
		for (int i = 0; i < pages.size(); i += 2) {
			var left = pages.get(i);
			var right = i + 1 < pages.size() ? pages.get(i + 1) : List.of();
			this.add("plants", graphics -> this.list(graphics, LEFT, left), graphics -> this.list(graphics, RIGHT, right));
		}
		for (int i = 0; i < pages.size(); i++) {
			for (Object row : pages.get(i)) {
				if (row instanceof Variety plant) {
					this.lists.put(plant, first + i / 2);
				}
			}
		}
		// En el mismo orden que la lista.
		for (var page : pages) {
			for (Object row : page) {
				if (row instanceof Variety plant) {
					this.plants.put(plant, this.spreads.size());
					this.spreads.add(new Spread(graphics -> this.portrait(graphics, plant), graphics -> this.care(graphics, plant)));
					this.spreads.add(new Spread(graphics -> this.book().origins(graphics, plant), graphics -> this.book().story(graphics, plant)));
				}
			}
		}
		this.book = new PlantBook(this.font, List.of(new Tab(BOOK, text("index"), 0), new Tab(CAN, text("care"), 1), new Tab(BUG, text("problems"), this.topics.get("problems")),
				new Tab(HAMMER, text("recipes"), this.topics.get("recipes")), new Tab(LEAF, text("plants"), first)), this.spreads, lastSpread);
	}

	private void add(String topic, Page left, Page right) {
		this.topics.putIfAbsent(topic, this.spreads.size());
		this.spreads.add(new Spread(left, right));
	}

	private PlantBook book() {
		return this.book;
	}

	private static ItemLike[] row(ItemLike... items) {
		return items;
	}

	private static Component text(String key, Object... args) {
		return Component.translatable("guide.araceae." + key, args);
	}

	// --- Portada e indice

	private void cover(GuiGraphicsExtractor graphics) {
		this.book.photo(graphics, "monstera_deliciosa_home", Component.translatable("gui.araceae.book.photo.home"), -1.4F);
		int y = this.book.centered(graphics, text("cover").copy().withStyle(ChatFormatting.BOLD), BELOW_PHOTO, INK);
		this.book.centered(graphics, text("cover.text"), y + 2, FADED);
	}

	private void contents(GuiGraphicsExtractor graphics) {
		int y = this.book.heading(graphics, RIGHT, text("index"));
		for (var topic : this.topics.entrySet()) {
			if (!PROBLEMS.containsKey(topic.getKey())) {
				this.book.link(graphics, text(topic.getKey()), RIGHT, y, PAGE, LINE, RIGHT + 4, topic.getValue());
				y += LINE;
			}
		}
	}

	// --- Temas

	private void scene(GuiGraphicsExtractor graphics, Topic topic) {
		this.book.photo(graphics, topic.photo(), caption(topic), topic.photo().endsWith("wild") ? 1.2F : -1.2F);
		this.book.note(graphics, LEFT, BELOW_PHOTO + 3, text(topic.id() + ".tip"), true);
	}

	private static Component caption(Topic topic) {
		return topic.photo().startsWith("guide_") ? text(topic.id() + ".photo") : text("name." + topic.photo().substring(0, topic.photo().lastIndexOf('_')));
	}

	// --- Problemas

	private void gallery(GuiGraphicsExtractor graphics) {
		int y = TOP + 2;
		for (String id : PROBLEMS.keySet()) {
			this.thumb(graphics, "guide_" + id + "_home", text(id), LEFT, y, this.topics.get(id));
			y += 23;
		}
	}

	private void thumb(GuiGraphicsExtractor graphics, String photo, Component name, int x, int y, int spread) {
		graphics.fill(x, y, x + THUMB_WIDTH, y + THUMB_HEIGHT, FADED);
		graphics.fill(x, y, x + THUMB_WIDTH - 1, y + THUMB_HEIGHT - 1, 0xFFFFFDF5);
		print(graphics, photo, x + 1, y + 1, THUMB_WIDTH - 3, THUMB_HEIGHT - 3, 2.1F);
		this.book.link(graphics, name, x, y, PAGE, THUMB_HEIGHT, x + THUMB_WIDTH + 5, spread);
	}

	private void symptoms(GuiGraphicsExtractor graphics, String id) {
		this.book.photo(graphics, "guide_" + id + "_home", text(id), -1.2F);
		this.book.paragraph(graphics, text(id + ".looks"), LEFT, BELOW_PHOTO + 3, PAGE, INK);
	}

	private void remedy(GuiGraphicsExtractor graphics, String id, List<ItemLike> items) {
		int y = this.book.heading(graphics, RIGHT, text(id));
		y = this.book.need(graphics, RIGHT, y, LENS, text("why"), text(id + ".why"));
		this.book.need(graphics, RIGHT, y, YES, text("fix"), text(id + ".fix"));
		y = ARROW_Y - 6 - 20 * items.size();
		for (ItemLike item : items) {
			var stack = new ItemStack(item);
			this.slot(graphics, stack, RIGHT, y);
			graphics.text(this.font, stack.getHoverName(), RIGHT + SLOT + 5, y + 5, FADED, false);
			y += 20;
		}
	}

	// --- Recetas

	private static List<List<Recipe>> recipePages(Font font) {
		List<List<Recipe>> pages = new ArrayList<>();
		int left = 0;
		for (Recipe recipe : RECIPES) {
			if (recipe.height(font) > left) {
				pages.add(new ArrayList<>());
				left = ARROW_Y - BODY;
			}
			pages.getLast().add(recipe);
			left -= recipe.height(font);
		}
		return pages;
	}

	private void recipes(GuiGraphicsExtractor graphics, int x, List<Recipe> recipes) {
		if (recipes.isEmpty()) {
			return;
		}
		int y = this.book.heading(graphics, x, text("recipes"));
		for (Recipe recipe : recipes) {
			for (int i = 0; i < recipe.rows().length; i++) {
				var row = recipe.rows()[i];
				for (int j = 0; j < row.length; j++) {
					if (row[j] != null) {
						this.slot(graphics, new ItemStack(row[j]), x + j * SLOT, y + i * SLOT);
					}
				}
			}
			var result = new ItemStack(recipe.result());
			int side = x + 3 * SLOT + 6;
			this.slot(graphics, result, side, y);
			if (recipe.count() > 1) {
				graphics.text(this.font, "x" + recipe.count(), side + SLOT + 4, y + 5, FADED, false);
			}
			this.book.paragraph(graphics, recipe.name(), recipe.flat() ? x : side, y + SLOT + 2, recipe.flat() ? PAGE : NAME, INK);
			y += recipe.height(this.font);
		}
	}

	private void slot(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {
		graphics.fill(x, y, x + SLOT, y + SLOT, 0xFFC6B083);
		graphics.fill(x + 1, y + 1, x + SLOT, y + SLOT, 0xFFFFFAEA);
		graphics.fill(x + 1, y + 1, x + SLOT - 1, y + SLOT - 1, 0xFFEBDDB6);
		graphics.fakeItem(stack, x, y);
		if (this.book.hovered(x, y, SLOT, SLOT)) {
			this.book.tooltip(graphics, stack.getHoverName());
		}
	}

	// --- Plantas

	/** La lista en paginas: grupos, con su nombre encima, y plantas. */
	private static List<List<Object>> plantPages() {
		List<List<Object>> pages = new ArrayList<>();
		int left = 0;
		for (Variety.Group group : Variety.Group.values()) {
			boolean first = true;
			for (Variety plant : Variety.values()) {
				if (plant.group() != group) {
					continue;
				}
				int height = PLANT_ROW + (first ? GROUP_ROW : 0);
				if (height > left) {
					pages.add(new ArrayList<>());
					left = ARROW_Y - TOP;
					first = true;
					height = PLANT_ROW + GROUP_ROW;
				}
				if (first) {
					pages.getLast().add(group);
				}
				pages.getLast().add(plant);
				left -= height;
				first = false;
			}
		}
		return pages;
	}

	private void list(GuiGraphicsExtractor graphics, int x, List<?> rows) {
		int y = TOP;
		for (Object row : rows) {
			if (row instanceof Variety plant) {
				this.thumb(graphics, plant.id() + "_home", text("short." + plant.id()), x, y, this.plants.get(plant));
				y += PLANT_ROW;
			} else if (row instanceof Variety.Group group) {
				graphics.text(this.font, name(group).copy().withStyle(ChatFormatting.BOLD), x, y + 1, GREEN, false);
				y += GROUP_ROW;
			}
		}
	}

	private static Component name(Variety.Group group) {
		return text("group." + group.name().toLowerCase(Locale.ROOT));
	}

	private void portrait(GuiGraphicsExtractor graphics, Variety plant) {
		this.book.portrait(graphics, plant, text("name." + plant.id()), Component.empty());
		var back = text("back.list", name(plant.group()));
		int width = this.font.width(back);
		this.book.link(graphics, back, LEFT + PAGE - width, ARROW_Y - 1, width, LINE, LEFT + PAGE - width, this.lists.get(plant));
	}

	private void care(GuiGraphicsExtractor graphics, Variety plant) {
		int y = this.book.heading(graphics, RIGHT, text("care"));
		for (var row : careRows(plant).entrySet()) {
			icon(graphics, RIGHT, y - 2, row.getKey());
			y = this.book.paragraph(graphics, row.getValue(), RIGHT + 16, y, PAGE - 16, INK) + 5;
		}
		this.book.note(graphics, RIGHT, 135, text("tip." + plant.id()), true);
	}

	private static Map<Integer, Component> careRows(Variety plant) {
		Map<Integer, Component> rows = new LinkedHashMap<>();
		rows.put(SOIL, Component.empty().append(text("habit." + plant.habit().name().toLowerCase(Locale.ROOT))).append(plant.tall() ? text("tall") : Component.empty()));
		rows.put(WATER, text("water." + plant.thirst()));
		rows.put(SUN, text(plant.likesSun() ? "sun.yes" : "sun.no", plant.minLight()));
		rows.put(CLOUD, Component.translatable("gui.araceae.book.needs.air." + (plant.hardy() ? "any" : "humid")));
		rows.put(PAW, about(plant, "pets"));
		return rows;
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

	@Override
	public void removed() {
		lastSpread = this.book.spread();
	}

	/** Abre una planta, un tema o un problema por su nombre. */
	public void open(String id) {
		var spread = this.topics.get(id);
		this.book.open(spread != null ? spread : this.plants.get(Variety.byId(id)));
	}

	public int spread() {
		return this.book.spread();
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

	/** La tecla del inventario tambien la cierra, como en los demas menus. */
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
		int body = (ARROW_Y - BODY) / LINE;
		wrong.add(tooLong(font, "cover", text("cover").copy().withStyle(ChatFormatting.BOLD), PAGE, 3));
		wrong.add(tooLong(font, "cover.text", text("cover.text"), PAGE, 2));
		wrong.add(tooLong(font, "problems", Guide.body("problems"), PAGE, body));
		for (Topic topic : CARE) {
			wrong.add(tooLong(font, topic.id(), Guide.body(topic.id()), PAGE, body));
			wrong.add(tooLong(font, topic.id() + ".tip", text(topic.id() + ".tip"), PAGE - 14, 3));
			wrong.add(tooLong(font, topic.id() + " photo", caption(topic).copy().withStyle(ChatFormatting.ITALIC), PAGE - 8, 1));
		}
		PROBLEMS.forEach((id, items) -> {
			wrong.add(tooLong(font, id + ".looks", text(id + ".looks"), PAGE, 5));
			int lines = lines(font, text(id + ".why"), PAGE - 16) + lines(font, text(id + ".fix"), PAGE - 16);
			if (BODY + lines * LINE + 30 > ARROW_Y - 6 - 20 * items.size()) {
				wrong.add("%s: %d lines; ".formatted(id, lines));
			}
		});
		for (Recipe recipe : RECIPES) {
			wrong.add(tooLong(font, "recipe of " + recipe.name().getString(), recipe.name(), recipe.flat() ? PAGE : NAME, recipe.flat() ? 1 : 4));
		}
		for (Variety plant : Variety.values()) {
			wrong.add(PlantBook.overflow(font, plant, text("name." + plant.id())));
			wrong.add(tooLong(font, "short " + plant.id(), text("short." + plant.id()), PAGE - THUMB_WIDTH - 5, 2));
			wrong.add(tooLong(font, "note " + plant.id(), text("tip." + plant.id()), PAGE - 14, 3));
			int y = BODY;
			for (Component row : careRows(plant).values()) {
				y += lines(font, row, PAGE - 16) * LINE + 5;
			}
			if (y > 138) {
				wrong.add("care of %s: %d of 138; ".formatted(plant.id(), y));
			}
		}
		wrong.removeIf(line -> line == null || line.isEmpty());
		return String.join("", wrong);
	}
}
