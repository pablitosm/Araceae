package es.hinata.araceae.test;

import com.mojang.blaze3d.platform.InputConstants;
import es.hinata.araceae.plant.Habit;
import es.hinata.araceae.plant.Look;
import es.hinata.araceae.plant.Variety;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.server.level.ParticleStatus;

/**
 * Las fotos del libro del medidor: cada planta en casa y al aire libre, y cada decorado vacio, para que tools/photos.mjs sepa que es
 * planta y desenfoque lo demas. Solo con ARACEAE_PHOTOS, que puede ser "all", "cover" (la portada del README), "looks" (todas con todas las enfermedades), "guide" o nombres separados por comas.
 */
public final class PhotoTests implements FabricClientGameTest {
	private static final Set<Variety> DRY = Set.of(Variety.ZAMIOCULCAS_ZAMIIFOLIA, Variety.DRACAENA_TRIFASCIATA, Variety.DRACAENA_LAURENTII, Variety.STRELITZIA_REGINAE, Variety.CHLOROPHYTUM_COMOSUM,
			Variety.ASPARAGUS_SETACEUS, Variety.ALOE_VERA, Variety.CRASSULA_OVATA, Variety.ECHEVERIA_ELEGANS, Variety.HAWORTHIOPSIS_ATTENUATA);
	private static final Set<Variety.Group> SHOWY = Set.of(Variety.Group.ANTHURIUM, Variety.Group.FLOWER, Variety.Group.ORCHID, Variety.Group.SUCCULENT);
	private static final String[] POTS = {"terracotta_pot", "white_pot", "tile_pot", "light_blue_pot", "basket_pot", "yellow_pot", "leaf_pot", "pink_pot", "green_pot", "gray_pot"};

	private static final String[] ORCHID_POTS = {"orchid_pot", "orchid_ceramic_pot", "orchid_basket"};

	/** Las de la guia: nombre y lo que se pone encima de la mesa. */
	private static final String[][] PROBLEMS = {{"thirst", "spathiphyllum_wallisii[age=3,look=wilted]", "white_pot"}, {"root_rot", "epipremnum_aureum[age=3,look=yellow]", "terracotta_pot"}, {"sunburn", "goeppertia_orbifolia[age=3,look=burnt]", "tile_pot"},
			{"leaf_spot", "anthurium_clarinervium[age=3,look=spotted]", "yellow_pot"}, {"spider_mites", "goeppertia_insignis[age=3,look=infested]", "light_blue_pot"}, {"thrips", "monstera_adansonii[age=3,look=infested]", "basket_pot"}, {"mealybugs", "crassula_ovata[age=3,look=mealy]", "pink_pot"}};
	private static final String[][] GROUPS = {{"cups", "clear_cup", "monstera_deliciosa[age=0]", "clear_cup", "monstera_deliciosa[age=1]", "clear_cup", "monstera_deliciosa[age=2]"},
			{"pots", "face_pot", "echeveria_elegans[age=3]", "leaf_pot", "pilea_peperomioides[age=3]", "tile_pot", "aloe_vera[age=3]"}};

	/** Un decorado: donde va la planta y desde donde se mira. */
	private record Scene(String name, int x, int y, int z, String camera) {
	}

	private static final Scene SHELF = new Scene("shelf", 0, -58, 4, "0.9 -59.45 1.35 8 9");
	private static final Scene WIDE = new Scene("shelfwide", 0, -58, 4, "0.75 -59.3 0.2 4 9");
	private static final Scene FLOOR = new Scene("floor", 20, -59, 4, "21.35 -59.0 -0.5 10.5 10");
	private static final Scene JUNGLE = new Scene("jungle", 40, -60, 4, "41.2 -60.1 -0.1 9.5 6");
	private static final Scene JUNGLE_NEAR = new Scene("junglenear", 40, -60, 4, "40.95 -60.85 1.3 9 4");
	private static final Scene TRUNK = new Scene("trunk", 60, -59, 4, "61.7 -59.7 0.2 18 3");
	private static final Scene FOREST = new Scene("forest", 80, -59, 4, "81.7 -59.7 0.2 18 3");
	private static final Scene SCRUB = new Scene("scrub", 100, -60, 4, "101.1 -60.2 0.0 9 5");

	private static final Scene SCRUB_NEAR = new Scene("scrubnear", 100, -60, 4, "100.95 -60.85 1.3 9 4");

	@Override
	public void runTest(ClientGameTestContext context) {
		String wanted = System.getenv("ARACEAE_PHOTOS");
		if (wanted == null) {
			return;
		}
		List<Variety> plants = new ArrayList<>();
		for (Variety plant : Variety.values()) {
			if (wanted.equals("all") || List.of(wanted.split(",")).contains(plant.id())) {
				plants.add(plant);
			}
		}
		try (var world = context.worldBuilder().create()) {
			var server = world.getServer();
			for (String line : List.of("time set 3500", "gamerule block_drops false", "gamerule send_command_feedback false", "gamerule random_tick_speed 0", "gamerule advance_time false", "gamerule spawn_mobs false",
					"forceload add -10 -10 110 20")) {
				server.runCommand(line);
			}
			context.waitTicks(20);
			for (int x = -10; x < 110; x += 20) {
				server.runCommand("fillbiome %d -62 -10 %d -50 20 %s".formatted(x, x + 19, x < 70 ? "jungle" : x < 90 ? "forest" : "savanna"));
			}
			build(server);
			server.runCommand("gamemode spectator @a");
			if (wanted.equals("looks")) {
				looks(context, server);
				return;
			}
			if (wanted.equals("cover")) {
				cover(context, server);
				return;
			}
			context.getInput().resizeWindow(944, 704);
			context.runOnClient(client -> {
				client.options.fov().set(35);
				client.options.particles().set(ParticleStatus.MINIMAL);
			});
			context.getInput().pressKey(InputConstants.KEY_F1);
			for (Scene scene : List.of(SHELF, WIDE, FLOOR, JUNGLE, JUNGLE_NEAR, TRUNK, FOREST, SCRUB, SCRUB_NEAR)) {
				server.runCommand("tp @a " + scene.camera);
				context.waitTicks(40);
				context.takeScreenshot("photo_empty_" + scene.name);
				if (wanted.equals("all") || wanted.contains("guide")) {
					guide(context, server, scene);
				}
				for (Variety plant : plants) {
					if (scene == home(plant) || scene == wild(plant)) {
						place(server, scene, plant);
						context.waitTicks(4);
						context.takeScreenshot("photo_" + (scene == home(plant) ? "home" : "wild") + "_" + scene.name + "_" + plant.id());
						server.runCommand("fill %d %d %d %d %d %d air strict".formatted(scene.x, scene == TRUNK || scene == FOREST ? scene.y - 1 : scene.y, scene.z, scene.x, scene.y + 2, scene.z));
						if (scene == SHELF || scene == FLOOR) {
							server.runCommand("setblock %d %d %d air strict".formatted(scene.x, scene.y - 1, scene.z));
						}
					}
				}
			}
		}
	}

	private static void guide(ClientGameTestContext context, TestServerContext server, Scene scene) {
		for (String[] photo : scene == SHELF ? PROBLEMS : scene == WIDE ? GROUPS : new String[0][]) {
			if (scene == SHELF) {
				server.runCommand("setblock 0 -59 4 araceae:" + photo[2]);
				server.runCommand("setblock 0 -58 4 araceae:" + photo[1]);
			} else {
				for (int i = 0; i < 3; i++) {
					server.runCommand("setblock %d -59 4 araceae:%s".formatted(1 - i, photo[1 + i * 2]));
					server.runCommand("setblock %d -58 4 araceae:%s".formatted(1 - i, photo[2 + i * 2]));
				}
			}
			context.waitTicks(4);
			context.takeScreenshot("photo_home_" + scene.name + "_guide_" + photo[0]);
			server.runCommand("fill -1 -59 4 1 -57 4 air strict");
		}
	}

	/** Cada planta en una fila con todos sus aspectos, sana la primera: adulta, pequena y, las que trepan, agarrada. Diez por foto, sobre fondo gris. */
	private static void looks(ClientGameTestContext context, TestServerContext server) {
		run(server, 140, "forceload add ~-20 -10 ~20 40", "fill ~-16 -60 6 ~16 -40 6 white_concrete", "fill ~-16 -61 -30 ~16 -61 6 white_concrete");
		context.getInput().resizeWindow(1800, 1080);
		context.runOnClient(client -> {
			client.options.fov().set(30);
			client.options.particles().set(ParticleStatus.MINIMAL);
		});
		context.getInput().pressKey(InputConstants.KEY_F1);
		server.runCommand("tp @a 140.5 -54.6 -27 0 0");
		context.waitTicks(40);
		for (String kind : List.of("adult", "small", "held")) {
			var plants = Arrays.stream(Variety.values()).filter(plant -> !kind.equals("held") || plant.habit().climbs()).toList();
			for (int first = 0; first < plants.size(); first += 10) {
				run(server, 140, "fill ~-16 -60 2 ~16 -40 5 air strict");
				for (int i = first; i < Math.min(first + 10, plants.size()); i++) {
					for (Look look : Look.values()) {
						int x = 13 - (i - first) % 2 * 15 - look.ordinal() * 2;
						int y = -48 - (i - first) / 2 * 3;
						String state = "age=%d,look=%s%s".formatted(kind.equals("small") ? 1 : 3, look.getSerializedName(), kind.equals("held") ? ",support=south" : "");
						run(server, 140, "setblock ~%d %d 3 %s strict".formatted(x, y - 1, "smooth_stone"), "setblock ~%d %d 4 %s strict".formatted(x, y, kind.equals("held") ? "oak_planks" : "air"), "setblock ~%d %d 3 araceae:%s[%s] strict".formatted(x, y, plants.get(i).id(), state));
					}
				}
				context.waitTicks(12);
				context.takeScreenshot("looks_%s_%d".formatted(kind, first / 10));
			}
		}
	}

	/** La portada del README: una mesa con plantas a la derecha y, detras, un cuarto lleno de ellas que saldra desenfocado. */
	private static void cover(ClientGameTestContext context, TestServerContext server) {
		run(server, 140, "forceload add ~-10 -10 ~10 20", "fill ~-9 -61 -6 ~9 -61 11 oak_planks", "fill ~-9 -60 11 ~9 -53 11 white_terracotta", "fill ~-9 -60 -6 ~-9 -53 11 white_terracotta", "fill ~9 -60 -6 ~9 -53 11 white_terracotta",
				"fill ~-9 -53 -6 ~9 -53 11 spruce_planks", "fill ~2 -59 11 ~6 -55 11 glass", "fill ~-6 -59 11 ~-3 -55 11 glass", "fill ~1 -60 11 ~1 -54 11 stripped_oak_log", "fill ~7 -60 11 ~7 -54 11 stripped_oak_log",
				"fill ~-2 -60 11 ~-2 -54 11 stripped_oak_log", "fill ~-7 -60 11 ~-7 -54 11 stripped_oak_log", "fill ~-9 -56 -4 ~9 -56 -4 light[level=14]", "fill ~-9 -55 6 ~9 -55 6 light[level=12]", "fill ~-4 -56 2 ~4 -56 2 light[level=15]", "fill ~-4 -58 2 ~4 -58 2 light[level=15]",
				"fill ~-7 -59 4 ~7 -59 5 spruce_slab[type=top]", "fill ~-8 -60 9 ~8 -59 10 bookshelf", "fill ~-1 -56 10 ~0 -56 10 oak_slab[type=top]", "setblock ~-1 -55 10 lantern", "setblock ~4 -58 9 lantern", "setblock ~-4 -58 9 lantern");
		String[][] back = {{"7", "epipremnum_aureum"}, {"6", "goeppertia_orbifolia"}, {"5", "nephrolepis_exaltata"}, {"3", "spathiphyllum_wallisii"}, {"2", "caladium_bicolor"}, {"1", "asplenium_nidus"}, {"-1", "begonia_maculata"}, {"-2", "adiantum_raddianum"}, {"-3", "maranta_leuconeura"}, {"-5", "aglaonema_commutatum"}, {"-6", "nephrolepis_exaltata"}};
		for (int i = 0; i < back.length; i++) {
			run(server, 140, "setblock ~%s -58 10 araceae:%s".formatted(back[i][0], POTS[i % POTS.length]), "setblock ~%s -57 10 araceae:%s[age=3]".formatted(back[i][0], back[i][1]));
		}
		server.runCommand("gamemode spectator @a");
		server.runCommand("tp @a 140.5 -57.15 -2.7 0 7");
		context.getInput().resizeWindow(1920, 1000);
		context.runOnClient(client -> {
			client.options.fov().set(30);
			client.options.particles().set(ParticleStatus.MINIMAL);
		});
		context.getInput().pressKey(InputConstants.KEY_F1);
		context.waitTicks(60);
		context.takeScreenshot("photo_empty_cover");
		String[][] front = {{"0", "leaf_pot", "goeppertia_orbifolia[age=3]"}, {"-1", "stand_pot", "monstera_deliciosa_albo[age=3]"}, {"-2", "terracotta_pot", "anthurium_andraeanum[age=3]"}, {"-3", "tile_pot", "alocasia_reginula[age=3]"}};
		for (String[] plant : front) {
			run(server, 140, "setblock ~%s -58 4 araceae:%s".formatted(plant[0], plant[1]), "setblock ~%s -57 4 araceae:%s".formatted(plant[0], plant[2]));
		}
		context.waitTicks(10);
		context.takeScreenshot("photo_home_cover_readme");
	}

	private static Scene home(Variety plant) {
		return plant.tall() || plant.habit() == Habit.UPRIGHT ? FLOOR : SHELF;
	}

	private static Scene wild(Variety plant) {
		return plant == Variety.HEDERA_HELIX ? FOREST : plant.habit().climbs() ? TRUNK : DRY.contains(plant) ? home(plant) == FLOOR ? SCRUB : SCRUB_NEAR : home(plant) == FLOOR ? JUNGLE : JUNGLE_NEAR;
	}

	private static void place(TestServerContext server, Scene scene, Variety plant) {
		String id = "araceae:" + plant.id();
		if (scene == SHELF || scene == FLOOR) {
			String pot = scene == FLOOR ? plant.ordinal() % 2 == 0 ? "planter" : "stand_pot" : plant.group() == Variety.Group.ORCHID ? ORCHID_POTS[plant.ordinal() % ORCHID_POTS.length] : POTS[plant.ordinal() % POTS.length];
			server.runCommand("setblock %d %d %d araceae:%s".formatted(scene.x, scene.y - 1, scene.z, pot));
			server.runCommand("setblock %d %d %d %s[age=3%s]".formatted(scene.x, scene.y, scene.z, id, plant.group() == Variety.Group.ORCHID ? ",bloom=flower" : ""));
		} else if (scene == TRUNK || scene == FOREST) {
			for (int i = 0; i < 3; i++) {
				server.runCommand("setblock %d %d %d %s[age=%d,support=south]".formatted(scene.x, scene.y - 1 + i, scene.z, id, i == 2 ? 2 : 3));
			}
		} else {
			boolean bloom = SHOWY.contains(plant.group()) || plant == Variety.STRELITZIA_REGINAE;
			server.runCommand("setblock %d %d %d %s[age=3%s]".formatted(scene.x, scene.y, scene.z, id, bloom ? ",bloom=flower" : ""));
		}
	}

	static void build(TestServerContext server) {
		for (int x : new int[] {0, 20}) {
			// Un cuarto con ventana a la izquierda.
			run(server, x, "fill ~-6 -61 -3 ~6 -61 8 oak_planks", "fill ~-6 -60 8 ~6 -55 8 white_terracotta", "fill ~6 -60 -3 ~6 -55 8 white_terracotta", "fill ~-6 -60 -3 ~-6 -55 8 white_terracotta",
					"fill ~-6 -55 -3 ~6 -55 8 spruce_planks", "fill ~1 -59 8 ~3 -57 8 glass", "fill ~6 -59 1 ~6 -57 5 glass", "fill ~0 -60 8 ~0 -56 8 stripped_oak_log", "fill ~4 -60 8 ~4 -56 8 stripped_oak_log",
					"fill ~-4 -60 7 ~-1 -60 7 bookshelf", "fill ~-4 -58 7 ~-2 -58 7 oak_slab[type=top]", "setblock ~-2 -57 7 lantern", "setblock ~-4 -57 7 decorated_pot", "setblock ~-3 -57 7 potted_fern",
					"setblock ~-1 -59 7 candle[candles=3]", "setblock ~-3 -59 7 lantern", "fill ~1 -60 7 ~3 -60 7 oak_stairs[facing=south]", "fill ~-2 -61 2 ~3 -61 5 white_wool", "fill ~-2 -57 1 ~3 -57 1 light[level=13]");
		}
		run(server, 0, "fill ~-2 -60 3 ~2 -60 4 spruce_slab[type=top]", "setblock ~-2 -59 4 candle[candles=2]");
		for (int x : new int[] {40, 60, 80}) {
			// Sotobosque: helechos delante y troncos detras.
			run(server, x, "fill ~-1 -57 1 ~2 -57 1 light[level=12]");
			String tree = x == 80 ? "oak" : "jungle";
			run(server, x, "fill ~-9 -61 -3 ~9 -61 16 grass_block", "fill ~-3 -61 2 ~2 -61 6 " + (x == 80 ? "podzol" : "moss_block"), "fill ~-9 -60 15 ~9 -52 15 " + tree + "_leaves[persistent=true]", "fill ~-9 -56 6 ~9 -54 15 " + tree + "_leaves[persistent=true]",
					"fill ~-5 -60 9 ~-4 -54 10 " + tree + "_log", "fill ~3 -60 12 ~4 -54 13 " + tree + "_log", "fill ~7 -60 8 ~7 -54 8 " + tree + "_log", "fill ~-8 -60 12 ~-8 -54 12 " + tree + "_log",
					"setblock ~-2 -60 8 fern", "setblock ~2 -60 7 fern", "setblock ~4 -60 8 short_grass", "setblock ~-3 -60 6 short_grass", "setblock ~0 -60 10 fern", "setblock ~1 -60 11 fern", "setblock ~-1 -60 12 azalea",
					"setblock ~5 -60 10 " + (x == 80 ? "lily_of_the_valley" : "melon"), "setblock ~-6 -60 8 mossy_cobblestone", "setblock ~2 -60 9 mossy_cobblestone", "setblock ~-3 -60 11 " + (x == 80 ? "red_mushroom" : "fern"));
		}
		run(server, 60, "fill ~0 -60 5 ~1 -52 6 jungle_log", "setblock ~2 -60 6 moss_carpet");
		run(server, 80, "fill ~0 -60 5 ~1 -52 6 oak_log", "setblock ~2 -60 6 moss_carpet");
		run(server, 100, "fill ~-9 -61 -3 ~9 -61 16 coarse_dirt", "fill ~-9 -61 9 ~9 -61 16 red_sand", "fill ~-9 -60 14 ~9 -59 16 terracotta", "fill ~-9 -58 15 ~-3 -57 16 orange_terracotta", "fill ~4 -58 15 ~9 -58 16 terracotta",
				"fill ~-5 -61 11 ~-5 -61 11 sand", "setblock ~-5 -60 11 cactus", "setblock ~-5 -59 11 cactus", "setblock ~3 -60 8 dead_bush", "setblock ~-2 -60 9 dead_bush", "setblock ~2 -60 10 granite", "setblock ~-3 -60 7 cobblestone_slab",
				"setblock ~5 -60 11 short_dry_grass", "setblock ~-1 -60 11 short_dry_grass", "setblock ~1 -60 7 short_dry_grass", "fill ~6 -60 12 ~7 -58 12 acacia_log", "fill ~3 -57 10 ~9 -56 14 acacia_leaves[persistent=true]");
	}

	static void run(TestServerContext server, int x, String... lines) {
		for (String line : lines) {
			server.runCommand("execute positioned %d 0 0 run %s".formatted(x, line));
		}
	}
}
