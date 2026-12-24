package es.hinata.araceae.client;

import static es.hinata.araceae.client.PlantBook.*;

import es.hinata.araceae.item.Guide;
import es.hinata.araceae.item.SubstrateItem;
import es.hinata.araceae.plant.Variety;
import es.hinata.araceae.registry.ModBlocks;
import es.hinata.araceae.registry.ModItems;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.stream.IntStream;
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

	private static final List<Topic> CARE = List.of(new Topic("start", "monstera_adansonii_wild"), new Topic("watering", "spathiphyllum_wallisii_home"), new Topic("drip", "nephrolepis_exaltata_home"), new Topic("light", "ficus_lyrata_home"),
			new Topic("substrate", "paphiopedilum_insigne_home"), new Topic("moving", "cymbidium_lowianum_home"), new Topic("orchids", "cattleya_labiata_home"),
			new Topic("place", "maranta_leuconeura_wild"), new Topic("reading", "goeppertia_orbifolia_home"), new Topic("album", "philodendron_gloriosum_home"), new Topic("pots", "guide_pots_home"), new Topic("growing", "monstera_deliciosa_wild"),
			new Topic("cuttings", "guide_cups_home"), new Topic("seeds", "anthurium_andraeanum_home"), new Topic("hybrids", "philodendron_splendid_home"), new Topic("variegation", "monstera_deliciosa_albo_home"));

	/** Cada problema y lo que lo arregla. */
	private static final Map<String, List<ItemLike>> PROBLEMS = new LinkedHashMap<>();

	/** Una receta, por filas; null es un hueco. Si no lleva orden, va en una sola fila. */
	private record Recipe(ItemLike result, int count, boolean ordered, ItemLike[]... rows) {
		private static Recipe shaped(ItemLike result, int count, ItemLike[]... rows) {
			return new Recipe(result, count, true, rows);
		}

		private static Recipe loose(ItemLike result, ItemLike... items) {
			return new Recipe(result, 1, false, items);
		}

		private Component name() {
			// El nombre entero de la Thai no cabe en una linea.
			return this.result == ModBlocks.PLANTS.get(Variety.MONSTERA_DELICIOSA_THAI) ? text("thai") : new ItemStack(this.result).getHoverName();
		}
	}

	private static final int SLOT = 17;
	private static final int SLOT_EDGE = 0xFF8A6D45;
	private static final int SLOT_LIGHT = 0xFFF7EDD2;
	private static final int SLOT_FILL = 0xFFC9B286;
	private static final int GRID = 3;
	private static final int RECIPES_PER_PAGE = 2;
	private static final int RECIPE_HEIGHT = 72;
	/** Donde empieza lo que hay a la derecha de la cuadricula: la flecha y, tras ella, lo que sale. */
	private static final int ARROW = GRID * SLOT + 7;
	private static final int RESULT = ARROW + 23;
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
		var anyCutting = ModBlocks.PLANTS.get(Variety.MONSTERA_DELICIOSA);
		RECIPES = List.of(
				Recipe.loose(ModItems.GUIDE, Items.BOOK, anyCutting),
				Recipe.loose(ModItems.ALBUM, Items.BOOK, Items.PAPER, anyCutting),
				Recipe.shaped(ModItems.METER, 1, row(null, Items.COPPER_INGOT, null), row(null, Items.REDSTONE, null), row(null, Items.STICK, null)),
				Recipe.shaped(ModItems.LIGHT_METER, 1, row(null, Items.GLASS_PANE, null), row(null, Items.REDSTONE, null), row(null, Items.COPPER_INGOT, null)),
				Recipe.shaped(ModItems.WATERING_CAN, 1, row(null, null, Items.COPPER_INGOT), row(Items.COPPER_INGOT, Items.BUCKET, null)),
				Recipe.shaped(ModItems.DRIP_TANK, 1, row(null, Items.COPPER_INGOT, null), row(Items.GLASS, Items.BUCKET, Items.GLASS), row(null, Items.COPPER_INGOT, null)),
				Recipe.shaped(ModItems.MOSS_POLE, 4, row(null, Items.MOSS_BLOCK, null), row(null, Items.STICK, null), row(null, Items.MOSS_BLOCK, null)),
				Recipe.loose(ModItems.SOAP, Items.GLASS_BOTTLE, Items.CHARCOAL, Items.WHEAT_SEEDS),
				Recipe.loose(ModItems.FUNGICIDE, Items.GLASS_BOTTLE, Items.COPPER_NUGGET, Items.BONE_MEAL),
				Recipe.shaped(ModItems.POTTING_TABLE, 1, row(null, Items.FLOWER_POT, null), row(Items.OAK_PLANKS, Items.OAK_PLANKS, Items.OAK_PLANKS), row(Items.STICK, null, Items.STICK)),
				new Recipe(ModItems.BARK, 4, false, row(Items.OAK_LOG)),
				Recipe.shaped(ModItems.POT, 1, row(Items.BRICK, null, Items.BRICK), row(Items.BRICK, Items.BRICK, Items.BRICK)),
				Recipe.shaped(pots.get("clear_cup"), 4, row(Items.GLASS_PANE, null, Items.GLASS_PANE), row(null, Items.GLASS_PANE, null)),
				Recipe.shaped(pots.get("orchid_pot"), 2, row(Items.GLASS_PANE, null, Items.GLASS_PANE), row(Items.GLASS_PANE, Items.GLASS_PANE, Items.GLASS_PANE)),
				Recipe.loose(pots.get("orchid_ceramic_pot"), white, Items.FLINT),
				Recipe.shaped(pots.get("orchid_basket"), 1, row(null, Items.STRING, null), row(Items.STICK, null, Items.STICK), row(Items.STICK, Items.STICK, Items.STICK)),
				Recipe.loose(pots.get("terracotta_pot"), Items.FLOWER_POT),
				Recipe.loose(white, pots.get("terracotta_pot"), Items.DYE.white()),
				Recipe.shaped(pots.get("basket_pot"), 1, row(Items.BAMBOO, null, Items.BAMBOO), row(Items.BAMBOO, Items.BAMBOO, Items.BAMBOO)),
				Recipe.shaped(pots.get("stand_pot"), 1, row(null, white, null), row(Items.STICK, null, Items.STICK)),
				Recipe.loose(pots.get("face_pot"), white, Items.INK_SAC),
				Recipe.loose(pots.get("leaf_pot"), white, Items.VINE),
				Recipe.loose(pots.get("tile_pot"), white, Items.LAPIS_LAZULI),
				Recipe.loose(ModBlocks.PLANTS.get(Variety.MONSTERA_DELICIOSA_THAI), anyCutting, Items.GLASS_BOTTLE, Items.SUGAR, Items.DIAMOND));
	}

	private static final int THUMB_WIDTH = 24;
	private static final int THUMB_HEIGHT = 18;
	private static final int PLANT_ROW = 20;
	private static final int GROUP_ROW = 13;
	private static final int INDEX_LINE = 9;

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

		for (int i = 0; i < RECIPES.size(); i += 2 * RECIPES_PER_PAGE) {
			int half = Math.min(i + RECIPES_PER_PAGE, RECIPES.size());
			var left = RECIPES.subList(i, half);
			var right = RECIPES.subList(half, Math.min(half + RECIPES_PER_PAGE, RECIPES.size()));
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
			if (CARE.stream().anyMatch(each -> each.id().equals(topic.getKey()))) {
				this.book.link(graphics, text(topic.getKey()), RIGHT, y, PAGE - 20, INDEX_LINE, RIGHT + 4, topic.getValue());
				y += INDEX_LINE;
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

	/** Como en la mesa de trabajo: la cuadricula entera, la flecha y lo que sale. */
	private void recipes(GuiGraphicsExtractor graphics, int x, List<Recipe> recipes) {
		if (recipes.isEmpty()) {
			return;
		}
		int y = this.book.heading(graphics, x, text("recipes")) - 3;
		for (Recipe recipe : recipes) {
			graphics.text(this.font, recipe.name(), x, y, GREEN, false);
			int top = y + 12;
			for (int i = 0; i < GRID * GRID; i++) {
				this.slot(graphics, recipe.ordered() ? shaped(recipe, i) : loose(recipe, i), x + i % GRID * SLOT, top + i / GRID * SLOT);
			}
			int middle = top + SLOT;
			art(graphics, x + ARROW, middle + 4, 320, 200, 16, 9);
			graphics.fill(x + RESULT - 4, middle - 4, x + RESULT + SLOT + 4, middle + SLOT + 4, SLOT_EDGE);
			graphics.fill(x + RESULT - 3, middle - 3, x + RESULT + SLOT + 4, middle + SLOT + 4, SLOT_LIGHT);
			graphics.fill(x + RESULT - 3, middle - 3, x + RESULT + SLOT + 3, middle + SLOT + 3, SLOT_FILL);
			this.slot(graphics, new ItemStack(recipe.result()), x + RESULT, middle);
			if (recipe.count() > 1) {
				graphics.text(this.font, "x" + recipe.count(), x + RESULT + SLOT + 8, middle + 5, INK, false);
			}
			if (!recipe.ordered()) {
				graphics.text(this.font, text("loose"), x + ARROW, top + 2 * SLOT + 9, FADED, false);
			}
			y += RECIPE_HEIGHT;
		}
	}

	/** Lo que promete cada receta: los nueve huecos y lo que sale. Lo comprueban las pruebas. */
	public static void eachRecipe(BiConsumer<List<ItemStack>, ItemStack> check) {
		for (Recipe recipe : RECIPES) {
			check.accept(IntStream.range(0, GRID * GRID).mapToObj(i -> recipe.ordered() ? shaped(recipe, i) : loose(recipe, i)).toList(), new ItemStack(recipe.result(), recipe.count()));
		}
	}

	private static ItemStack shaped(Recipe recipe, int place) {
		int row = place / GRID;
		var item = row < recipe.rows().length ? recipe.rows()[row][place % GRID] : null;
		return item == null ? ItemStack.EMPTY : new ItemStack(item);
	}

	private static ItemStack loose(Recipe recipe, int place) {
		var items = recipe.rows()[0];
		return place < items.length ? new ItemStack(items[place]) : ItemStack.EMPTY;
	}

	private void slot(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {
		graphics.fill(x, y, x + SLOT, y + SLOT, SLOT_EDGE);
		graphics.fill(x + 1, y + 1, x + SLOT, y + SLOT, SLOT_LIGHT);
		graphics.fill(x + 1, y + 1, x + SLOT - 1, y + SLOT - 1, SLOT_FILL);
		if (stack.isEmpty()) {
			return;
		}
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
		this.book.portrait(graphics, plant, text("name." + plant.id()), home(plant));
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
		rows.put(LEAF, Component.empty().append(text("habit." + plant.habit().name().toLowerCase(Locale.ROOT))).append(plant.tall() ? text("tall") : Component.empty()));
		rows.put(WATER, text("water." + plant.thirst()));
		rows.put(SUN, text(plant.likesSun() ? "sun.yes" : "sun.no", plant.minLight()));
		rows.put(CLOUD, Component.translatable("gui.araceae.book.needs.air." + (plant.hardy() ? "any" : "humid")));
		rows.put(SOIL, SubstrateItem.name(plant.soil().recipe()));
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
		wrong.add(tooLong(font, "loose", text("loose"), PAGE - ARROW, 1));
		for (Recipe recipe : RECIPES) {
			wrong.add(tooLong(font, "recipe of " + recipe.name().getString(), recipe.name(), PAGE, 1));
		}
		for (Variety plant : Variety.values()) {
			wrong.add(PlantBook.overflow(font, plant, text("name." + plant.id())));
			int under = lines(font, text("name." + plant.id()).copy().withStyle(ChatFormatting.BOLD), PAGE) + (text("name." + plant.id()).getString().contains(about(plant, "name").getString().replace("'", "")) ? 0 : lines(font, about(plant, "name"), PAGE)) + lines(font, home(plant), PAGE);
			if (under > 5) {
				wrong.add("under the photo of %s: %d of 5; ".formatted(plant.id(), under));
			}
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
