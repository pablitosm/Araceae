package es.hinata.araceae.item;

import es.hinata.araceae.Araceae;
import es.hinata.araceae.plant.Care;
import es.hinata.araceae.plant.ClimbingPlantBlock;
import es.hinata.araceae.plant.DripTankBlock;
import es.hinata.araceae.plant.Look;
import es.hinata.araceae.plant.Variety;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.component.WrittenBookContent;

/** Las paginas del libro tal como se leen en un atril; en la mano lo dibuja GuideScreen. Los textos estan en tools/guide.mjs; los datos de cada planta salen de Variety. */
public final class Guide {
	/** Los dibujos son letras de una fuente propia; el orden es el de los enum. */
	private static final Style PICTURE = Style.EMPTY.withFont(new FontDescription.Resource(Araceae.id("guide"))).withColor(0xFFFFFF);
	private static final int PLANT_PICTURES = 0xE000;
	private static final int LOOK_PICTURES = 0xE100;
	private static final int TOOL_PICTURES = 0xE200;
	/** Lo que ocupa un dibujo, en lineas, y lo que hay que correrlo para que quede en el centro. */
	private static final String BELOW_PICTURE = "\n\n\n\n";
	private static final String BEFORE_PICTURE = " ".repeat(10);

	/** picture es 0 si no lleva; args son los huecos del texto. */
	private record Section(String id, boolean listed, int picture, Object... args) {
	}

	private static final List<Section> SECTIONS = List.of(
			new Section("start", true, 0),
			new Section("watering", true, TOOL_PICTURES, WateringCanItem.USES, Care.DRY, Care.SOGGY),
			new Section("drip", false, 0, DripTankBlock.RANGE, DripTankBlock.BUCKET, DripTankBlock.CAPACITY),
			new Section("light", true, 0),
			new Section("place", true, 0),
			new Section("reading", true, TOOL_PICTURES + 3),
			new Section("album", false, 0, Variety.values().length),
			new Section("substrate", false, 0),
			new Section("moving", false, 0),
			new Section("orchids", false, 0, Variety.PHALAENOPSIS_AMABILIS.soggy(), Care.REST),
			new Section("problems", true, 0),
			new Section("thirst", false, look(Look.WILTED)),
			new Section("root_rot", false, look(Look.YELLOW)),
			new Section("sunburn", false, look(Look.BURNT)),
			new Section("leaf_spot", false, look(Look.SPOTTED)),
			new Section("spider_mites", false, look(Look.INFESTED)),
			new Section("thrips", false, look(Look.INFESTED)),
			new Section("mealybugs", false, look(Look.MEALY)),
			new Section("tools", true, 0),
			new Section("remedies", false, TOOL_PICTURES + 1),
			new Section("pots", true, 0),
			new Section("pot_recipes", false, 0),
			new Section("growing", true, 0, ClimbingPlantBlock.MAX_HEIGHT),
			new Section("cuttings", true, 0),
			new Section("seeds", true, TOOL_PICTURES + 2),
			new Section("hybrids", false, 0),
			new Section("variegation", true, 0));
	private static final int COVER_PAGES = 2;
	private static final int FIRST_LIST = COVER_PAGES + SECTIONS.size() + 1;
	/** Los grupos de cada pagina de la lista, para que quepan. */
	private static final List<List<Variety.Group>> LISTS = List.of(
			List.of(Variety.Group.MONSTERA, Variety.Group.ALOCASIA, Variety.Group.FLOWER), List.of(Variety.Group.PHILODENDRON),
			List.of(Variety.Group.EPIPREMNUM, Variety.Group.AROID), List.of(Variety.Group.PALM, Variety.Group.FERN),
			List.of(Variety.Group.DRACAENA, Variety.Group.SUCCULENT), List.of(Variety.Group.TREE, Variety.Group.TRAILING), List.of(Variety.Group.LEAFY, Variety.Group.ANTHURIUM), List.of(Variety.Group.ORCHID));

	private Guide() {
	}

	public static WrittenBookContent content() {
		// Sin titulo, el libro usa el nombre traducido del objeto.
		return new WrittenBookContent(Filterable.passThrough(""), "Araceae", 0, pages().stream().map(Filterable::passThrough).toList(), true);
	}

	/** El texto de un apartado, con sus numeros puestos. */
	public static Component body(String section) {
		for (Section each : SECTIONS) {
			if (each.id().equals(section)) {
				return text(section + ".text", each.args());
			}
		}
		throw new IllegalArgumentException(section);
	}

	public static List<Component> pages() {
		List<Component> pages = new ArrayList<>();
		pages.add(Component.empty().append("\n").append(heading("cover")).append("\n\n").append(picture(PLANT_PICTURES)).append(text("cover.text")).append("\n\n").append(text("cover.hint").withStyle(ChatFormatting.DARK_GRAY)));
		pages.add(index());
		for (Section section : SECTIONS) {
			var page = Component.empty().append(back(heading(section.id()), 2)).append("\n");
			if (section.picture() != 0) {
				page.append(picture(section.picture()));
			}
			page.append(text(section.id() + ".text", section.args()));
			pages.add(page);
		}
		LISTS.forEach(groups -> pages.add(list(groups)));
		for (Variety variety : Variety.values()) {
			pages.add(plant(variety));
		}
		return pages;
	}

	private static Component index() {
		var page = Component.empty().append(heading("index")).append("\n");
		for (int i = 0; i < SECTIONS.size(); i++) {
			if (SECTIONS.get(i).listed()) {
				page.append(link(text(SECTIONS.get(i).id()), COVER_PAGES + i + 1)).append("\n");
			}
		}
		return page.append(link(text("plants"), FIRST_LIST));
	}

	private static Component list(List<Variety.Group> groups) {
		var page = Component.empty();
		for (Variety.Group group : groups) {
			page.append(back(heading("group." + group.name().toLowerCase(Locale.ROOT)), 2)).append("\n");
			for (Variety variety : Variety.values()) {
				if (variety.group() == group) {
					page.append(link(text("short." + variety.id()), pageOf(variety))).append("\n");
				}
			}
		}
		return page;
	}

	public static int pageOf(Variety variety) {
		return FIRST_LIST + LISTS.size() + variety.ordinal();
	}

	private static Component plant(Variety variety) {
		int list = FIRST_LIST;
		while (!LISTS.get(list - FIRST_LIST).contains(variety.group())) {
			list++;
		}
		return Component.empty().append(back(title(text("name." + variety.id())), list)).append("\n").append(picture(PLANT_PICTURES + variety.ordinal()))
				.append(text("habit." + variety.habit().name().toLowerCase(Locale.ROOT))).append(variety.tall() ? text("tall") : Component.empty()).append("\n")
				.append(text("water." + variety.thirst())).append("\n")
				.append(text(variety.likesSun() ? "sun.yes" : "sun.no", variety.minLight())).append("\n")
				.append(text("note." + variety.id()).withStyle(ChatFormatting.DARK_GRAY));
	}

	private static int look(Look look) {
		return LOOK_PICTURES + look.ordinal();
	}

	private static MutableComponent text(String key, Object... args) {
		return Component.translatable("guide.araceae." + key, args);
	}

	private static MutableComponent heading(String id) {
		return title(text(id));
	}

	private static MutableComponent title(MutableComponent text) {
		return text.withStyle(ChatFormatting.BOLD, ChatFormatting.DARK_GREEN);
	}

	private static MutableComponent link(MutableComponent text, int page) {
		return text.withStyle(style -> style.withColor(ChatFormatting.DARK_BLUE).withClickEvent(new ClickEvent.ChangePage(page)));
	}

	/** Pulsar el titulo vuelve atras. */
	private static MutableComponent back(MutableComponent title, int page) {
		return title.withStyle(style -> style.withClickEvent(new ClickEvent.ChangePage(page)).withHoverEvent(new HoverEvent.ShowText(text("back"))));
	}

	private static Component picture(int letter) {
		return Component.literal(BEFORE_PICTURE).append(Component.literal(String.valueOf((char) letter)).setStyle(PICTURE)).append(BELOW_PICTURE);
	}
}
