package es.hinata.araceae.test;

import com.mojang.blaze3d.platform.InputConstants;
import es.hinata.araceae.client.AlbumScreen;
import es.hinata.araceae.client.GuideScreen;
import es.hinata.araceae.client.MeterScreen;
import es.hinata.araceae.item.Album;
import es.hinata.araceae.item.Guide;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.Variety;
import es.hinata.araceae.registry.ModBlocks;
import java.util.Arrays;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.locale.Language;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;

/** Coloca las plantas en un mundo plano y saca capturas para mirarlas. */
public final class LookTests implements FabricClientGameTest {
	/** Quince hojas de muestra, en el orden en que salen. */
	private static final String LEAVES = """
			68
			129752676
			259504453
			389240645
			518992069
			648728278
			778480086
			908216278
			1037967910
			93977623
			223713543
			353466135
			483201415
			612953751
			742689687
			""";
	@Override
	public void runTest(ClientGameTestContext context) {
		if (System.getenv("ARACEAE_PHOTOS") != null || System.getenv("ARACEAE_VIDEO") != null || System.getenv("ARACEAE_WILD") != null || System.getenv("ARACEAE_SERVER") != null || System.getenv("ARACEAE_PAIR") != null || System.getenv("ARACEAE_SHAPES") != null) {
			return;
		}
		try (var world = context.worldBuilder().create()) {
			var server = world.getServer();
			server.runCommand("time set noon");
			server.runCommand("gamerule block_drops false");
			server.runCommand("gamerule send_command_feedback false");
			server.runCommand("gamemode creative @a");
			var all = Variety.values();
			if (System.getenv("ARACEAE_README") != null) {
				readme(context, server);
				return;
			}
			if (System.getenv("ARACEAE_METER") != null) {
				server.runCommand("gamemode survival @a");
				if (System.getenv("ARACEAE_METER").equals("cajas")) {
					outlines(context, server);
					return;
				}
				if (System.getenv("ARACEAE_METER").equals("fps")) {
					frames(context, server);
					return;
				}
				if (System.getenv("ARACEAE_METER").equals("can")) {
					can(context, server);
					return;
				}
				if (System.getenv("ARACEAE_METER").equals("cozy")) {
					server.runCommand("gamemode creative @a");
					cozy(context, server);
					return;
				}
				if (System.getenv("ARACEAE_METER").equals("mods")) {
					mods(context, server);
					return;
				}
				if (System.getenv("ARACEAE_METER").equals("album")) {
					album(context, server);
					return;
				}
				guide(context, server);
				server.runCommand("clear @a");
				lightMeter(context, server);
				server.runCommand("clear @a");
				potting(context, server);
				server.runCommand("clear @a");
				meter(context, server);
				album(context, server);
				cutting(context, server);
				recipesWork(context, server);
				return;
			}
			if (System.getenv("ARACEAE_GARDEN") != null) {
				garden(server);
				context.waitTicks(60);
				for (int x : new int[] {27, 11, -5, -21}) {
					server.runCommand("tp @a %d.5 -56 -1.5 0 14".formatted(x));
					context.waitTicks(20);
					context.takeScreenshot("garden_" + (27 - x));
				}
				server.runCommand("tp @a 0.5 -58 -23 180 22");
				context.waitTicks(20);
				context.takeScreenshot("garden_sick");
				server.runCommand("tp @a 0.5 -60 0.5 0 0");
				context.waitTicks(5);
				return;
			}
			sway(context, server);
			// La misma planta echando hojas: las viejas no se mueven.
			server.runCommand("fill -3 -60 9 3 -57 9 oak_planks");
			server.runCommand("tp @a 0.5 -60 3.5 0 0");
			for (int n = 1; n <= 15; n++) {
				String leaves = LEAVES.lines().limit(n).collect(java.util.stream.Collectors.joining(","));
				int age = n < 3 ? 0 : n < 6 ? 1 : n < 10 ? 2 : 3;
				for (int i = 0; i < 3; i++) {
					String plant = new String[] {"monstera_deliciosa", "philodendron_gloriosum", "ficus_lyrata"}[i];
					if (n == 1) {
						server.runCommand("setblock %d -60 7 araceae:%s".formatted(2 - i * 2, plant));
					}
					server.runCommand("setblock %d -60 7 araceae:%s[age=%d]{leaves:[I;%s]}".formatted(2 - i * 2, plant, age, leaves));
				}
				if (n == 1 || n == 4 || n == 7 || n == 10 || n == 15) {
					context.waitTicks(12);
					context.takeScreenshot("growing_" + n);
				}
			}
			server.runCommand("fill -3 -60 7 3 -57 9 air");
			// Apretadas: cada una distinta, y sin parpadeos donde se cruzan.
			String[] crowd = {"monstera_deliciosa", "strelitzia_reginae", "goeppertia_orbifolia"};
			for (int i = 0; i < 48; i++) {
				String plant = crowd[i / 16];
				server.runCommand("setblock %d -60 %d araceae:%s[age=3%s]".formatted(8 - i / 16 * 6 - i % 4, 4 + i % 16 / 4, plant, i / 16 == 1 ? ",bloom=flower" : ""));
			}
			server.runCommand("fill -11 -60 9 -8 -56 9 jungle_log");
			for (int i = 0; i < 16; i++) {
				server.runCommand("setblock %d %d 8 araceae:%s[age=3,support=south]".formatted(-8 - i % 4, -60 + i / 4, i % 4 < 2 ? "monstera_deliciosa" : "epipremnum_aureum"));
			}
			context.getInput().resizeWindow(1600, 900);
			server.runCommand("fill -4 -59 -1 4 -59 -1 barrier");
			server.runCommand("tp @a -0.5 -58 -0.5 0 14");
			context.waitTicks(30);
			context.takeScreenshot("crowd");
			server.runCommand("fill -11 -60 -1 9 -56 9 air");
			// Contra la pared, en rincones y con flor: ninguna hoja se mete dentro.
			server.runCommand("fill -5 -60 5 5 -56 5 calcite");
			server.runCommand("fill 5 -60 1 5 -56 4 calcite");
			server.runCommand("fill -5 -60 1 -5 -56 4 glass");
			String[] wall = {"monstera_deliciosa[age=3,support=south]", "hoya_carnosa[age=3,support=south,bloom=flower]", "monstera_dubia[age=3,support=south]", "strelitzia_reginae[age=3,bloom=flower]", "ficus_lyrata[age=3]"};
			for (int i = 0; i < wall.length; i++) {
				server.runCommand("setblock %d -60 4 araceae:planter".formatted(4 - i * 2));
				server.runCommand("setblock %d -59 4 araceae:%s".formatted(4 - i * 2, wall[i]));
			}
			server.runCommand("tp @a 0.5 -60 -0.5 0 5");
			context.waitTicks(30);
			context.takeScreenshot("wall");
			server.runCommand("fill -5 -60 1 5 -56 5 air");
			context.getInput().resizeWindow(854, 480);
			// El ave del paraiso: flor, polinizada y fruto; en maceta y en el suelo.
			String[] birds = {"flower", "pollinated", "fruit"};
			for (int i = 0; i < 3; i++) {
				server.runCommand("setblock %d -60 4 araceae:strelitzia_reginae[age=3,bloom=%s]".formatted(3 - i * 2, birds[i]));
			}
			server.runCommand("setblock 5 -60 4 araceae:white_pot");
			server.runCommand("setblock 5 -59 4 araceae:strelitzia_reginae[age=3,bloom=flower]");
			server.runCommand("tp @a 2.5 -60 -0.5 0 -4");
			context.waitTicks(30);
			context.takeScreenshot("paradise");
			server.runCommand("fill -5 -60 4 7 -58 4 air");
			nextToVanilla(context, server);
			for (int i = 0; i < all.length; i++) {
				int x = 13 - (i % 14) * 2;
				int y = -60 + i / 14 * 2;
				int z = 9 + (i / 14) * 3;
				server.runCommand("setblock %d %d %d araceae:planter".formatted(x, y, z));
				server.runCommand("setblock %d %d %d araceae:%s[age=3]".formatted(x, y + 1, z, all[i].id()));
			}
			server.runCommand("tp @a 0.5 -56 0 0 0");
			context.waitTicks(40);
			context.takeScreenshot("all_adults");

			server.runCommand("fill -15 -60 3 15 -48 24 air");
			String[] climbers = {"monstera_deliciosa", "monstera_deliciosa_albo", "monstera_deliciosa_thai", "monstera_adansonii", "monstera_dubia", "philodendron_pink_princess", "epipremnum_aureum"};
			for (int i = 0; i < climbers.length; i++) {
				int x = i * 2 - 6;
				server.runCommand("fill %d -60 7 %d -57 7 %s".formatted(x, x, i == 4 ? "jungle_log" : "araceae:moss_pole"));
				for (int y = 0; y < 4; y++) {
					server.runCommand("setblock %d %d 6 araceae:%s[age=%d,support=south]".formatted(x, -60 + y, climbers[i], y == 3 ? 1 : 3));
				}
			}
			server.runCommand("tp @a 0.5 -59.5 1.2 0 -4");
			context.waitTicks(30);
			context.takeScreenshot("climbers");
			server.runCommand("tp @a -9 -59.5 6.5 -90 0");
			context.waitTicks(10);
			context.takeScreenshot("climbers_side");

			server.runCommand("fill -9 -60 3 9 -52 14 air");
			String[] staged = {"monstera_deliciosa", "philodendron_gloriosum", "anthurium_clarinervium", "alocasia_reginula"};
			String[] blooms = {"none", "flower", "pollinated", "fruit"};
			for (int i = 0; i < 4; i++) {
				for (int j = 0; j < 4; j++) {
					server.runCommand("setblock %d -60 %d araceae:%s[age=%d]".formatted(j * 2 - 8, 4 + i * 2, staged[i], j));
					server.runCommand("setblock %d -60 %d araceae:%s[age=3,bloom=%s]".formatted(j * 2 + 1, 4 + i * 2, staged[i], blooms[j]));
				}
			}
			server.runCommand("tp @a 0.5 -57.5 1 0 28");
			context.waitTicks(30);
			context.takeScreenshot("stages_and_blooms");

			// Todas en el inventario, de 36 en 36.
			for (int first = 0; first < all.length; first += 36) {
				server.runCommand("clear @a");
				for (int i = first; i < Math.min(all.length, first + 36); i++) {
					server.runCommand("give @a araceae:" + all[i].id());
				}
				server.runCommand("gamemode survival @a");
				context.waitTicks(5);
				context.getInput().pressKey(options -> options.keyInventory);
				context.waitTicks(5);
				context.takeScreenshot("items_" + first);
				context.setScreen(() -> null);
			}
			server.runCommand("clear @a");
			server.runCommand("give @a araceae:monstera_deliciosa_albo[block_state={variegation:\"2\"}]");
			server.runCommand("give @a araceae:monstera_deliciosa_albo[block_state={variegation:\"0\"}]");
			server.runCommand("give @a araceae:moss_pole");
			for (String tool : new String[] {"planter", "watering_can", "soap"}) {
				server.runCommand("give @a araceae:" + tool);
			}
			for (String seed : new String[] {"philodendron_glorious", "monstera_deliciosa", "vanda_coerulea", "caladium_bicolor"}) {
				server.runCommand("give @a araceae:seeds[araceae:variety=\"" + seed + "\"]");
			}
			server.runCommand("give @a araceae:pollen[araceae:variety=\"alocasia_reginula\"]");
			server.runCommand("gamemode survival @a");
			context.waitTicks(10);
			context.getInput().pressKey(options -> options.keyInventory);
			context.waitTicks(5);
			context.takeScreenshot("items");
			context.setScreen(() -> null);
			guide(context, server);
			server.runCommand("gamemode creative @a");
			server.runCommand("clear @a");
			server.runCommand("fill -12 -60 0 12 -52 14 air");
			pots(server, 3, 5);
			server.runCommand("tp @a 0.5 -58.6 0.2 0 30");
			context.waitTicks(30);
			context.takeScreenshot("pots");
			server.runCommand("fill -12 -60 0 12 -52 14 air");
			for (int age = 0; age < 3; age++) {
				server.runCommand("setblock %d -60 2 araceae:clear_cup".formatted(1 - age));
				server.runCommand("setblock %d -59 2 araceae:monstera_deliciosa_albo[age=%d]".formatted(1 - age, age));
			}
			server.runCommand("tp @a 0.5 -60 0.4 0 42");
			context.waitTicks(20);
			context.takeScreenshot("cups");
			server.runCommand("fill -12 -60 0 12 -52 14 air");
			String[] fancy = {"clear_cup", "terracotta_pot", "face_pot", "leaf_pot", "tile_pot", "basket_pot", "stand_pot"};
			for (int i = 0; i < fancy.length; i++) {
				server.runCommand("setblock %d -60 4 araceae:%s".formatted(3 - i, fancy[i]));
				server.runCommand("setblock %d -59 4 araceae:%s[age=1]".formatted(3 - i, i % 2 == 0 ? "monstera_deliciosa" : "alocasia_reginula"));
			}
			server.runCommand("tp @a 0.5 -60 0.8 0 18");
			context.waitTicks(20);
			context.takeScreenshot("fancy");
			meter(context, server);
			cutting(context, server);
			recipesWork(context, server);
		}
	}

	/** Abre el libro con clic derecho, comprueba en los dos idiomas que todas las paginas caben y fotografia algunas. */
	private static void guide(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("clear @a");
		server.runCommand("give @a araceae:guide");
		context.waitTicks(5);
		for (String language : new String[] {"en_us", "es_es"}) {
			context.runOnClient(client -> {
				client.getLanguageManager().setSelected(language);
				client.getLanguageManager().onResourceManagerReload(client.getResourceManager());
				var pages = Guide.pages();
				var wrong = new StringBuilder();
				for (int i = 0; i < pages.size(); i++) {
					String text = pages.get(i).getString();
					int lines = client.font.split(pages.get(i), 114).size() - (text.endsWith("\n") ? 1 : 0);
					if (lines > 14 || text.contains("guide.araceae")) {
						wrong.append("[page %d, %d lines: %s] ".formatted(i + 1, lines, text.strip().lines().findFirst().orElse("")));
					}
				}
				wrong.append(GuideScreen.overflow(client.font));
				if (!wrong.isEmpty()) {
					throw new AssertionError("guide in " + language + ": " + wrong);
				}
			});
		}
		context.getInput().pressKey(options -> options.keyUse);
		context.waitForScreen(GuideScreen.class);
		context.waitTicks(3);
		context.takeScreenshot("guide_cover");
		// El segundo enlace del indice, la quinta cinta y la flecha de atras.
		int riego = click(context, 170, 52);
		int plantas = click(context, 306, 146);
		int antes = click(context, 20, 184);
		if (riego != 2 || plantas <= riego || antes != plantas - 1) {
			throw new AssertionError("guide clicks opened %d, %d and %d".formatted(riego, plantas, antes));
		}
		for (String page : new String[] {"start", "watering", "drip", "album", "light", "place", "reading", "cozy", "substrate", "moving", "orchids", "pots", "growing", "cuttings", "seeds", "hybrids", "variegation", "problems", "thirst", "sunburn", "pale", "bugs", "recipes", "plants",
				"monstera_deliciosa_thai", "epipremnum_pinnatum", "cattleya_labiata", "ficus_lyrata", "hedera_helix"}) {
			context.runOnClient(client -> ((GuideScreen) client.gui.screen()).open(page));
			context.waitTicks(8);
			context.takeScreenshot("guide_" + page);
			for (int more = 1; page.equals("recipes") && more < 5; more++) {
				context.getInput().pressKey(InputConstants.KEY_RIGHT);
				context.waitTicks(8);
				context.takeScreenshot("guide_recipes_" + more);
			}
			if (page.equals("plants") || page.equals("ficus_lyrata")) {
				context.getInput().pressKey(InputConstants.KEY_RIGHT);
				context.waitTicks(8);
				context.takeScreenshot("guide_" + page + "_next");
			}
		}
		context.setScreen(() -> null);
	}

	/** Pega una foto con el raton, la ve en el album, la pulsa, y repasa el album a medias y completo. Y el deposito, con cada nivel. */
	private static void album(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("fill -12 -60 0 12 -52 14 air");
		for (int i = 0; i < 5; i++) {
			server.runCommand("setblock %d -60 3 araceae:drip_tank[water=%d]".formatted(2 - i, i * 8));
		}
		server.runCommand("setblock -3 -60 3 araceae:face_pot");
		server.runCommand("setblock 3 -60 3 minecraft:copper_block");
		server.runCommand("tp @a 0.5 -60 0.5 0 25");
		context.waitTicks(10);
		context.takeScreenshot("tank");
		server.runCommand("fill -12 -60 0 12 -52 14 air");
		server.runCommand("clear @a");
		server.runCommand("give @a araceae:album");
		server.runCommand("setblock 0 -60 2 araceae:monstera_deliciosa[age=3]{tended:1b,water:70,vigor:100}");
		server.runCommand("tp @a 0.5 -60 0.5 0 35");
		context.waitTicks(10);
		context.getInput().pressKey(options -> options.keyUse);
		context.waitTicks(10);
		context.takeScreenshot("album_added");
		server.runCommand("setblock 0 -60 2 air");
		server.runCommand("tp @a 0.5 -60 0.5 0 -60");
		for (String language : new String[] {"es_es", "en_us"}) {
			context.runOnClient(client -> {
				client.getLanguageManager().setSelected(language);
				client.getLanguageManager().onResourceManagerReload(client.getResourceManager());
				String wrong = AlbumScreen.overflow(client.font);
				if (!wrong.isEmpty() || Album.of(client.player).size() != 1) {
					throw new AssertionError("album in " + language + " with " + Album.of(client.player) + ": " + wrong);
				}
			});
		}
		for (int have : new int[] {1, 24, Variety.values().length}) {
			server.runOnServer(running -> {
				var player = running.getPlayerList().getPlayers().getFirst();
				for (int i = 0; Album.of(player).size() < have; i++) {
					Album.add(player, Variety.values()[have == 24 ? i * 3 % Variety.values().length : i], i / 2 + 1);
				}
			});
			context.waitTicks(5);
			context.getInput().pressKey(options -> options.keyUse);
			context.waitForScreen(AlbumScreen.class);
			context.waitTicks(3);
			context.takeScreenshot("album_%d_0".formatted(have));
			int size = context.computeOnClient(client -> ((AlbumScreen) client.gui.screen()).size());
			for (int page = 1; page < size - have; page++) {
				context.getInput().pressKey(InputConstants.KEY_RIGHT);
				context.waitTicks(8);
				context.takeScreenshot("album_%d_%d".formatted(have, page));
			}
			context.getInput().pressKey(InputConstants.KEY_HOME);
			context.waitTicks(8);
			context.getInput().pressKey(InputConstants.KEY_RIGHT);
			context.waitTicks(8);
			point(context, 30, 40);
			context.takeScreenshot("album_%d_hover".formatted(have));
			context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
			context.waitTicks(8);
			if (context.computeOnClient(client -> ((AlbumScreen) client.gui.screen()).spread()) != size - have) {
				throw new AssertionError("the first photo did not open its page");
			}
			context.takeScreenshot("album_%d_photo".formatted(have));
			context.setScreen(() -> null);
			if (have == 24) {
				// Morir no borra las fotos, tampoco para el cliente.
				server.runCommand("gamerule keep_inventory true");
				server.runCommand("kill @a");
				context.waitTicks(20);
				context.runOnClient(client -> client.player.respawn());
				context.waitTicks(20);
				context.setScreen(() -> null);
				if (context.computeOnClient(client -> Album.of(client.player).size()) != have) {
					throw new AssertionError("the client lost the album after dying");
				}
				server.runCommand("tp @a 0.5 -60 0.5 0 -60");
			}
		}
	}

	private static void point(ClientGameTestContext context, int x, int y) {
		double[] point = context.computeOnClient(client -> {
			var window = client.getWindow();
			double scale = window.getGuiScale();
			return new double[] {((window.getGuiScaledWidth() - 316) / 2 + x) * scale, ((window.getGuiScaledHeight() - 200) / 2 + y) * scale};
		});
		context.getInput().setCursorPos(point[0], point[1]);
		context.waitTicks(2);
	}

	/** Pulsa en un punto de la guia, contado desde su esquina, y dice que pagina queda abierta. */
	private static int click(ClientGameTestContext context, int x, int y) {
		point(context, x, y);
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(8);
		return context.computeOnClient(client -> ((GuideScreen) client.gui.screen()).spread());
	}

	/** El libro del medidor: que quepan los textos de todas las plantas en los dos idiomas, y las paginas de una sana, una con problemas y una silvestre. */
	/** Lo que ensena la guia se puede fabricar tal cual. */
	private static void recipesWork(ClientGameTestContext context, TestServerContext server) {
		server.runOnServer(running -> GuideScreen.eachRecipe((grid, result) -> {
			var input = CraftingInput.of(3, 3, grid);
			var made = running.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, running.overworld()).map(found -> found.value().assemble(input)).orElse(ItemStack.EMPTY);
			if (!made.is(result.getItem()) || made.getCount() != result.getCount()) {
				throw new AssertionError("the guide says " + grid + " makes " + result + ", but it makes " + made);
			}
		}));
		// Como queda una planta seca en cada clase de maceta.
		server.runCommand("fill -12 -60 0 12 -52 14 air");
		String[] pots = {"planter", "stand_pot", "clear_cup", "terracotta_pot", "face_pot", "basket_pot"};
		for (int i = 0; i < pots.length; i++) {
			server.runCommand("setblock %d -60 4 araceae:%s".formatted(3 - i, pots[i]));
			server.runCommand("setblock %d -59 4 araceae:dead_plant[sunk=%s]".formatted(3 - i, i > 1));
		}
		server.runCommand("tp @a 0.5 -59 0.5 0 22");
		context.waitTicks(10);
		context.takeScreenshot("dead_plants");
	}

	/** Con el raton y las teclas: cortar una trepadora de tres, recoger lo que cae y plantarlo en un vasito. */
	private static void cutting(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("fill -12 -60 0 12 -52 14 air");
		server.runCommand("gamemode survival @a");
		server.runCommand("clear @a");
		server.runCommand("gamerule block_drops true");
		server.runCommand("item replace entity @a hotbar.0 with shears");
		for (int y = -60; y < -57; y++) {
			server.runCommand("setblock 0 %d 3 araceae:moss_pole".formatted(y));
		}
		for (int y = -60; y < -57; y++) {
			server.runCommand("setblock 0 %d 2 araceae:monstera_deliciosa[age=3,support=south]".formatted(y));
		}
		server.runCommand("setblock 1 -60 1 araceae:clear_cup");
		server.runCommand("tp @a 0.5 -60 0.5 0 40");
		context.getInput().pressKey(options -> options.keyHotbarSlots[0]);
		context.waitTicks(10);
		context.takeScreenshot("cut_before");
		context.getInput().pressKey(options -> options.keyUse);
		context.waitTicks(10);
		context.takeScreenshot("cut_after");
		var block = ModBlocks.PLANTS.get(Variety.MONSTERA_DELICIOSA);
		context.runOnClient(client -> {
			var base = new BlockPos(0, -60, 2);
			if (!client.level.getBlockState(base).is(block) || client.level.getBlockState(base).getValue(PlantBlock.AGE) != 1 || !client.level.isEmptyBlock(base.above()) || !client.level.isEmptyBlock(base.above(2))) {
				throw new AssertionError("after the cut the player sees " + client.level.getBlockState(base) + " and " + client.level.getBlockState(base.above()));
			}
		});
		// Pasa por encima para recogerlos.
		server.runCommand("execute as @e[type=item] run data modify entity @s PickupDelay set value 0s");
		server.runCommand("execute as @e[type=item] at @s run tp @s 0.5 -60 0.5");
		context.waitFor(client -> client.player.getInventory().countItem(block.asItem()) == 3);
		context.waitTicks(5);
		server.runCommand("clear @a");
		server.runCommand("item replace entity @a hotbar.1 with araceae:monstera_deliciosa 3");
		context.getInput().pressKey(options -> options.keyHotbarSlots[1]);
		// En la hierba y en el vasito.
		String[][] places = {{"-2.5 -60 0.5 0 45", "-3 -60 2"}, {"1.5 -60 -0.5 0 40", "1 -59 1"}};
		int left = 3;
		for (String[] place : places) {
			server.runCommand("tp @a " + place[0]);
			context.waitTicks(10);
			context.getInput().pressKey(options -> options.keyUse);
			context.waitTicks(10);
			context.takeScreenshot("cut_planted_" + left--);
			int now = left;
			context.runOnClient(client -> {
				int[] at = Arrays.stream(place[1].split(" ")).mapToInt(Integer::parseInt).toArray();
				var state = client.level.getBlockState(new BlockPos(at[0], at[1], at[2]));
				int have = client.player.getInventory().countItem(block.asItem());
				if (!state.is(block) || have != now) {
					var hit = client.hitResult instanceof net.minecraft.world.phys.BlockHitResult b ? b.getBlockPos() + " " + b.getDirection() + " " + client.level.getBlockState(b.getBlockPos()) : "nothing";
					throw new AssertionError("not planted at " + place[1] + ": " + state + ", " + have + " left, looking at " + hit);
				}
			});
		}
		server.runCommand("gamerule block_drops false");
		server.runCommand("gamemode creative @a");
		server.runCommand("fill -12 -60 0 12 -52 14 air");
		server.runCommand("clear @a");
	}

	/** En una balda, a la altura de los ojos, se apunta a la parte que se mete en la maceta. Y el servidor acepta el clic. */
	private static void shelfOutlines(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("gamerule random_tick_speed 0");
		server.runCommand("clear @a");
		server.runCommand("fill -1 -60 2 1 -56 3 air");
		server.runCommand("setblock 0 -60 2 stone");
		var pos = new BlockPos(0, -58, 2);
		for (String pot : new String[] {"white_pot", "clear_cup", "orchid_pot"}) {
			for (String plant : new String[] {"pilea_peperomioides", "ficus_lyrata", "monstera_deliciosa"}) {
				for (int age = 0; age < 3; age++) {
					server.runCommand("setblock 0 -58 2 air");
					server.runCommand("setblock 0 -59 2 araceae:" + pot);
					server.runCommand("setblock 0 -58 2 araceae:%s[age=%d,sunk=true]{tended:1b,water:10}".formatted(plant, age));
					server.runCommand("item replace entity @a weapon.mainhand with araceae:watering_can");
					// La de orquidea llega justo a la altura de los ojos: se mira por encima de su borde.
					server.runCommand("tp @a 0.5 -60 0.5 0 " + (pot.equals("orchid_pot") ? -3 : 0));
					context.waitTicks(6);
					String what = plant + " " + age + " in " + pot + " on a shelf";
					context.runOnClient(client -> {
						if (!(client.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit) || !hit.getBlockPos().equals(pos)) {
							throw new AssertionError("aiming at " + what + " hits " + client.hitResult.getType() + " " + client.hitResult.getLocation());
						}
					});
					context.getInput().pressKey(options -> options.keyUse);
					context.waitTicks(6);
					server.runOnServer(running -> {
						if (!(running.overworld().getBlockEntity(pos) instanceof es.hinata.araceae.plant.PlantBlockEntity found) || found.care().water() < 99) {
							throw new AssertionError("watering does nothing to " + what);
						}
					});
				}
			}
		}
		// Las secas tambien se meten en la maceta.
		server.runCommand("tp @a 0.5 -60 0.5 0 0");
		for (String[] dry : new String[][] {{"white_pot", "false"}, {"clear_cup", "true"}}) {
			server.runCommand("setblock 0 -58 2 air");
			server.runCommand("setblock 0 -59 2 araceae:" + dry[0]);
			server.runCommand("setblock 0 -58 2 araceae:dead_plant[sunk=true,cup=" + dry[1] + "]");
			context.waitTicks(6);
			context.runOnClient(client -> {
				if (!(client.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit) || !hit.getBlockPos().equals(pos)) {
					throw new AssertionError("aiming at a dead plant in " + dry[0] + " hits " + client.hitResult.getType() + " " + client.hitResult.getLocation());
				}
			});
		}
		context.takeScreenshot("caja_balda");
		server.runCommand("clear @a");
		server.runCommand("fill -1 -60 2 1 -56 3 air");
	}

	/** Apuntando a lo alto de una planta de cada tipo se le da a ella, y se ve su caja. */
	private static void outlines(ClientGameTestContext context, TestServerContext server) {
		shelfOutlines(context, server);
		server.runCommand("tp @a 0.5 -60 0.5 0 0");
		server.runCommand("gamerule random_tick_speed 0");
		record View(String plant, int age, String pot, String more) {
		}
		for (View view : new View[] {new View("monstera_deliciosa", 3, "white_pot", ""), new View("monstera_deliciosa", 0, "white_pot", ""), new View("strelitzia_reginae", 3, "planter", ",bloom=flower"),
				new View("pilea_peperomioides", 2, "white_pot", ""), new View("pilea_peperomioides", 3, "", ""), new View("dracaena_trifasciata", 3, "white_pot", ""), new View("aloe_vera", 1, "white_pot", ""),
				new View("howea_forsteriana", 3, "white_pot", ""), new View("nephrolepis_exaltata", 3, "white_pot", ""), new View("phalaenopsis_amabilis", 3, "orchid_pot", ",bloom=flower"),
				new View("ficus_lyrata", 3, "white_pot", ""), new View("hedera_helix", 3, "", ",support=south"), new View("monstera_dubia", 3, "", ",support=south"), new View("spathiphyllum_wallisii", 3, "stand_pot", ",bloom=flower")}) {
			boolean held = view.more.contains("support");
			server.runCommand("fill -1 -60 2 1 -57 3 air");
			if (held) {
				server.runCommand("fill 0 -60 3 0 -58 3 stone");
			}
			if (!view.pot.isEmpty()) {
				server.runCommand("setblock 0 -60 2 araceae:" + view.pot);
			}
			var pos = new BlockPos(0, view.pot.isEmpty() ? -60 : -59, 2);
			server.runCommand("setblock 0 " + pos.getY() + " 2 araceae:" + view.plant + "[age=" + view.age + view.more + (view.pot.isEmpty() || view.pot.equals("planter") || view.pot.equals("stand_pot") ? "" : ",sunk=true") + "]{tended:1b,water:10}");
			context.waitTicks(15);
			// Un poco por debajo de lo mas alto, por el centro de la caja.
			String look = context.computeOnClient(client -> {
				var box = client.level.getBlockState(pos).getShape(client.level, pos).toAabbs().stream().max(java.util.Comparator.comparingDouble(part -> part.maxY)).orElseThrow();
				double y = pos.getY() + box.maxY - 0.06;
				double z = pos.getZ() + (box.minZ + box.maxZ) / 2 - 0.5;
				double x = pos.getX() + (box.minX + box.maxX) / 2 - 0.5;
				double pitch = Math.toDegrees(Math.atan2(client.player.getEyeY() - y, Math.hypot(x, z)));
				System.out.println("BOX " + view + " " + box);
				return Math.toDegrees(Math.atan2(-x, z)) + " " + pitch;
			});
			server.runCommand("tp @a 0.5 -60 0.5 " + look);
			context.waitTicks(10);
			context.runOnClient(client -> {
				if (!(client.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit) || !hit.getBlockPos().equals(pos)) {
					throw new AssertionError("aiming at the top of " + view + " hits " + (client.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit ? hit.getBlockPos() + " " + hit.getType() : client.hitResult));
				}
			});
			if (view.plant.equals("strelitzia_reginae")) {
				// Y el servidor acepta el clic.
				server.runCommand("item replace entity @a weapon.mainhand with araceae:watering_can");
				context.waitTicks(5);
				context.getInput().pressKey(options -> options.keyUse);
				context.waitTicks(10);
				server.runOnServer(running -> {
					if (!(running.overworld().getBlockEntity(pos) instanceof es.hinata.araceae.plant.PlantBlockEntity plant) || plant.care().water() < 99) {
						throw new AssertionError("watering it from the top does nothing");
					}
				});
				server.runCommand("clear @a");
				context.waitTicks(30);
			}
			context.takeScreenshot("caja_" + view.plant + "_" + view.age);
		}
	}

	/** Para mirar con otros mods puestos: un jardin de dia y de noche, las semillas en el buscador de JEI y el icono en Mod Menu. */
	private static void mods(ClientGameTestContext context, TestServerContext server) {
		context.getInput().resizeWindow(1600, 900);
		server.runCommand("gamerule random_tick_speed 0");
		var all = Variety.values();
		for (int i = 0; i < 40; i++) {
			String at = "%d %%d %d".formatted(9 - i % 10 * 2, 3 + i / 10 * 2);
			server.runCommand("setblock " + at.formatted(-60) + " araceae:white_pot");
			server.runCommand("setblock " + at.formatted(-59) + " araceae:%s[age=3,sunk=true]{tended:1b,water:100,vigor:100}".formatted(all[i * 2 % all.length].id()));
		}
		server.runCommand("setblock 0 -60 2 lantern");
		server.runCommand("tp @a 0.5 -58.5 -0.5 0 22");
		// Los sombreados tardan en compilarse.
		context.waitTicks(200);
		context.takeScreenshot("mods_day");
		server.runCommand("time set midnight");
		context.waitTicks(40);
		context.takeScreenshot("mods_night");
		server.runCommand("time set noon");
		server.runCommand("tp @a 1.5 -60 1.2 0 -5");
		context.waitTicks(40);
		context.takeScreenshot("mods_near");
		context.getInput().pressKey(options -> options.keyInventory);
		context.waitTicks(10);
		context.getInput().holdControl();
		context.getInput().pressKey(InputConstants.KEY_F);
		context.getInput().releaseControl();
		context.getInput().typeChars("@araceae seeds");
		context.waitTicks(20);
		context.takeScreenshot("mods_search");
		if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("modmenu")) {
			context.setScreen(() -> {
				try {
					return (net.minecraft.client.gui.screens.Screen) Class.forName("com.terraformersmc.modmenu.gui.ModsScreen").getConstructor(net.minecraft.client.gui.screens.Screen.class).newInstance((Object) null);
				} catch (ReflectiveOperationException e) {
					throw new AssertionError(e);
				}
			});
			context.waitTicks(20);
			context.takeScreenshot("mods_list");
			modMenuLinks(context);
		}
		context.setScreen(() -> null);
	}

	/** Los botones de la web y de avisar de fallos estan encendidos y preguntan antes de abrir la direccion buena. */
	private static void modMenuLinks(ClientGameTestContext context) {
		context.runOnClient(client -> client.gui.screen().children().stream().filter(net.minecraft.client.gui.components.EditBox.class::isInstance).map(net.minecraft.client.gui.components.EditBox.class::cast).findFirst().orElseThrow().setValue("araceae"));
		context.waitTicks(10);
		context.takeScreenshot("mods_ours");
		var list = context.computeOnClient(client -> client.gui.screen());
		for (String[] each : new String[][] {{"Website", "https://github.com/pablitosm/Araceae"}, {"Issues", "https://github.com/pablitosm/Araceae/issues"}}) {
			context.runOnClient(client -> {
				var button = client.gui.screen().children().stream().filter(net.minecraft.client.gui.components.AbstractWidget.class::isInstance).map(net.minecraft.client.gui.components.AbstractWidget.class::cast)
						.filter(widget -> widget.getMessage().getString().contains(each[0])).findFirst().orElseThrow(() -> new AssertionError("no button " + each[0]));
				if (!button.isActive()) {
					throw new AssertionError(each[0] + " is off");
				}
				button.onClick(new net.minecraft.client.input.MouseButtonEvent(button.getX() + 2, button.getY() + 2, new net.minecraft.client.input.MouseButtonInfo(0, 0)), false);
			});
			context.waitTicks(5);
			context.takeScreenshot("mods_link_" + each[0].toLowerCase(java.util.Locale.ROOT));
			context.runOnClient(client -> {
				var asked = client.gui.screen();
				if (!(asked instanceof net.minecraft.client.gui.screens.ConfirmLinkScreen) || !asked.getNarrationMessage().getString().contains(each[1])) {
					throw new AssertionError(each[0] + " leads to " + asked + ": " + (asked == null ? "" : asked.getNarrationMessage().getString()));
				}
				System.out.println("MODMENU bien: " + each[0] + " -> " + each[1]);
			});
			context.setScreen(() -> list);
			context.waitTicks(5);
		}
	}

	/** Lo que tarda en dibujarse la misma vista sin nada, con helechos del juego y con plantas nuestras, quietas y echando hojas. */
	private static void frames(ClientGameTestContext context, TestServerContext server) {
		context.getInput().resizeWindow(1920, 1080);
		context.runOnClient(client -> {
			client.options.enableVsync().set(false);
			client.options.framerateLimit().set(260);
			// Si no, al minuto sin tocar nada el juego se queda en 30.
			client.options.inactivityFpsLimit().set(net.minecraft.client.InactivityFpsLimit.MINIMIZED);
		});
		server.runCommand("gamerule random_tick_speed 0");
		server.runCommand("tp @a 0.5 -52 -6 0 30");
		var plants = java.util.List.copyOf(ModBlocks.PLANTS.values());
		// Dos vueltas, para ver cuanto baila la medida.
		for (int round = 0; round < 2; round++) {
			for (String what : new String[] {"empty", "ferns", "plants", "potted", "opening"}) {
				server.runOnServer(running -> {
					var level = running.overworld();
					for (int i = 0; i < 1024; i++) {
						var pos = new BlockPos(i % 32 - 16, -60, i / 32 * 1);
						boolean pot = what.equals("potted") || what.equals("opening");
						var plant = plants.get(i % plants.size());
						var state = plant.defaultBlockState().setValue(es.hinata.araceae.plant.PlantBlock.AGE, 3);
						int quiet = net.minecraft.world.level.block.Block.UPDATE_CLIENTS | net.minecraft.world.level.block.Block.UPDATE_KNOWN_SHAPE;
						level.setBlock(pos.above(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), quiet);
						level.setBlock(pos, what.equals("empty") ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : what.equals("ferns") ? net.minecraft.world.level.block.Blocks.FERN.defaultBlockState()
								: pot ? ModBlocks.POTS.get("white_pot").defaultBlockState() : state, quiet);
						if (pot) {
							level.setBlock(pos.above(), state.setValue(es.hinata.araceae.plant.PlantBlock.SUNK, true), quiet);
							plant.tend(level, pos.above());
							plant.grow(level.getBlockState(pos.above()), level, pos.above(), level.getRandom());
						}
					}
				});
				context.waitTicks(80);
				if (what.equals("opening")) {
					// Diez hojas nuevas a la vez, que en una casa asi no pasa nunca.
					server.runOnServer(running -> {
						for (int i = 0; i < 10; i++) {
							var pos = new BlockPos(i * 3 - 14, -59, 4 + i % 3);
							if (running.overworld().getBlockState(pos).getBlock() instanceof es.hinata.araceae.plant.PlantBlock plant) {
								plant.grow(running.overworld().getBlockState(pos), running.overworld(), pos, running.overworld().getRandom());
							}
						}
					});
					context.waitTicks(3);
				}
				double[] times = context.computeOnClient(client -> {
					double[] each = new double[300];
					for (int i = 0; i < each.length; i++) {
						long start = System.nanoTime();
						client.renderFrame(false);
						each[i] = (System.nanoTime() - start) / 1e6;
					}
					java.util.Arrays.sort(each);
					return each;
				});
				System.out.printf("FRAMES %d %-8s average %.2f ms, half under %.2f ms, slowest 1%% %.2f ms%n", round, what, java.util.Arrays.stream(times).average().orElse(0), times[150], times[297]);
				if (round == 0) {
					context.takeScreenshot("fps_" + what);
				}
			}
		}
	}

	/** La regadera por todos los lados: en la mano, en el inventario, en un marco y en el suelo. */
	private static void can(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("setblock 2 -60 3 araceae:white_pot");
		server.runCommand("setblock 2 -59 3 araceae:spathiphyllum_wallisii[age=3]{tended:1b,water:80,vigor:100}");
		server.runCommand("fill -3 -60 5 3 -57 5 oak_planks");
		server.runCommand("summon item_frame 0 -59 4 {Facing:2b,Item:{id:\"araceae:watering_can\",count:1}}");
		server.runCommand("summon item -1.5 -60 2.5 {Item:{id:\"araceae:watering_can\",count:1},PickupDelay:32767}");
		server.runCommand("give @a araceae:watering_can");
		server.runCommand("tp @a 0.5 -60 0.5 0 15");
		context.waitTicks(30);
		context.takeScreenshot("can_hand");
		for (var view : new net.minecraft.client.CameraType[] {net.minecraft.client.CameraType.THIRD_PERSON_BACK, net.minecraft.client.CameraType.THIRD_PERSON_FRONT}) {
			context.runOnClient(client -> client.options.setCameraType(view));
			context.waitTicks(5);
			context.takeScreenshot("can_" + view.name().toLowerCase(java.util.Locale.ROOT));
		}
		context.runOnClient(client -> client.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));
		context.getInput().pressKey(options -> options.keyInventory);
		context.waitTicks(10);
		context.takeScreenshot("can_inventory");
		context.runOnClient(client -> client.player.closeContainer());
		server.runCommand("clear @a");
		// Con la mano derecha vacia, lo de la izquierda tambien vale: con los botones de verdad.
		server.runCommand("gamemode survival @a");
		server.runCommand("setblock 0 -59 2 air");
		server.runCommand("setblock 0 -60 2 araceae:white_pot[fill=empty]");
		server.runCommand("item replace entity @a weapon.offhand with araceae:substrate");
		server.runCommand("tp @a 0.5 -60 0.5 0 38");
		context.waitTicks(10);
		context.getInput().pressKey(options -> options.keyUse);
		context.waitTicks(10);
		server.runOnServer(running -> {
			if (running.overworld().getBlockState(new BlockPos(0, -60, 2)).getValue(es.hinata.araceae.plant.PotBlock.FILL) == es.hinata.araceae.plant.PotBlock.Fill.EMPTY) {
				throw new AssertionError("the substrate of the off hand does not fill the pot");
			}
		});
		server.runCommand("setblock 0 -59 2 araceae:spathiphyllum_wallisii[age=3]{tended:1b,water:10,vigor:100}");
		server.runCommand("item replace entity @a weapon.offhand with araceae:watering_can");
		server.runCommand("tp @a 0.5 -60 0.5 0 30");
		context.waitTicks(10);
		context.getInput().pressKey(options -> options.keyUse);
		context.waitTicks(10);
		server.runOnServer(running -> {
			if (!(running.overworld().getBlockEntity(new BlockPos(0, -59, 2)) instanceof es.hinata.araceae.plant.PlantBlockEntity plant) || plant.care().water() < 99) {
				throw new AssertionError("the watering can of the off hand does not water");
			}
		});
		server.runCommand("gamemode creative @a");
		server.runCommand("clear @a");
	}

	/** Lo cozy: macetas de premio, hojas tiernas, una planta con nombre, visitas y los logros. */
	private static void cozy(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("fill -12 -60 0 12 -52 14 air");
		server.runCommand("gamerule block_drops false");
		var prizes = ModBlocks.POTS.keySet().stream().filter(name -> name.startsWith("album_") || name.equals("golden_pot")).toList();
		server.runCommand("fill -4 -60 5 3 -60 5 oak_planks");
		for (int i = 0; i < prizes.size(); i++) {
			String place = "%d %d %d".formatted(3 - i % 8, i < 8 ? -60 : -59, i < 8 ? 3 : 5);
			server.runCommand("setblock %s araceae:%s".formatted(place, prizes.get(i)));
		}
		server.runCommand("tp @a 0 -60 0.2 0 22");
		context.waitTicks(20);
		context.takeScreenshot("cozy_pots");
		// Una hoja que sale con el jugador delante: a medio abrir y abierta.
		String[] grown = {"monstera_deliciosa", "goeppertia_orbifolia", "monstera_deliciosa_albo", "philodendron_gloriosum"};
		server.runCommand("fill -12 -60 0 12 -52 14 air");
		for (int n = 12; n <= 13; n++) {
			String leaves = LEAVES.lines().limit(n).collect(java.util.stream.Collectors.joining(","));
			for (int i = 0; i < grown.length; i++) {
				server.runCommand((n == 12 ? "setblock %d -60 4 araceae:%s[age=3]{leaves:[I;%s]}" : "data merge block %d -60 4 {leaves:[I;%3$s]}").formatted(3 - i * 2, grown[i], leaves));
			}
			server.runCommand("tp @a 0.5 -60 0.5 0 20");
			context.waitTicks(n == 12 ? 20 : 6);
			context.takeScreenshot("cozy_leaf_" + (n == 12 ? "before" : "opening"));
		}
		context.waitTicks(40);
		context.takeScreenshot("cozy_leaf_open");
		// Con nombre: el cartel y el libro.
		server.runCommand("data merge block 3 -60 4 {name:\"Paco\",tended:1b}");
		server.runCommand("give @a araceae:plant_meter");
		server.runCommand("tp @a 3.5 -60 2 0 45");
		context.waitTicks(15);
		context.takeScreenshot("cozy_name");
		context.getInput().pressKey(options -> options.keyUse);
		context.waitTicks(15);
		context.takeScreenshot("cozy_name_book");
		context.runOnClient(client -> client.player.closeContainer());
		server.runCommand("clear @a");
		// Quince distintas: vienen mariposas, y de noche luciernagas. Sin que el tiempo pase, para que el sol no las queme.
		server.runCommand("gamerule random_tick_speed 0");
		server.runCommand("fill -12 -60 0 12 -52 14 air");
		for (int i = 0; i < 15; i++) {
			server.runCommand("setblock %d -60 %d araceae:%s".formatted(3 - i % 5 * 2 + 1, 3 + i / 5, prizes.get(i)));
			server.runCommand("setblock %d -59 %d araceae:%s[age=3]{tended:1b,water:100,vigor:100}".formatted(3 - i % 5 * 2 + 1, 3 + i / 5, Variety.values()[20 + i * 3].id()));
		}
		server.runCommand("tp @a 0.5 -60 0.8 0 15");
		context.waitTicks(200);
		context.takeScreenshot("cozy_butterflies");
		server.runCommand("time set midnight");
		context.waitTicks(320);
		for (int i = 0; i < 3; i++) {
			context.waitTicks(25);
			context.takeScreenshot("cozy_fireflies_" + i);
		}
		server.runCommand("gamerule random_tick_speed 3");
		server.runCommand("time set noon");
		server.runCommand("advancement grant @a from araceae:root");
		context.waitTicks(260);
		context.runOnClient(client -> client.gui.setScreen(new net.minecraft.client.gui.screens.advancements.AdvancementsScreen(client.player.connection.getAdvancements())));
		context.waitTicks(10);
		context.takeScreenshot("cozy_goals");
		context.runOnClient(client -> client.gui.setScreen(null));
		server.runCommand("clear @a");
	}

	/** El cartel del medidor de luz: una bien, una que se quema, una a oscuras y un hueco. */
	private static void lightMeter(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("fill -12 -60 0 12 -52 14 air");
		server.runCommand("give @a araceae:plant_meter");
		server.runCommand("fill -5 -60 8 5 -56 8 oak_planks");
		server.runCommand("fill -5 -56 1 -1 -56 8 oak_planks");
		server.runCommand("fill -6 -60 1 -6 -56 8 oak_planks");
		server.runCommand("setblock -3 -57 4 lantern[hanging=true]");
		String[][] scenes = {{"burns", "4", "goeppertia_orbifolia"}, {"sunny", "2", "aloe_vera"}, {"good", "-3", "monstera_deliciosa"}, {"dark", "-5", "vanda_coerulea"}};
		for (String[] scene : scenes) {
			server.runCommand("setblock %s -60 3 araceae:white_pot".formatted(scene[1]));
			server.runCommand("setblock %s -59 3 araceae:%s[age=3]".formatted(scene[1], scene[2]));
		}
		for (String language : new String[] {"en_us", "es_es"}) {
			context.runOnClient(client -> {
				client.getLanguageManager().setSelected(language);
				client.getLanguageManager().onResourceManagerReload(client.getResourceManager());
				String wrong = es.hinata.araceae.client.LightMeterHud.overflow(client.font);
				if (!wrong.isEmpty()) {
					throw new AssertionError("light meter in " + language + ": " + wrong);
				}
			});
			// Los textos se miden en los dos idiomas; las fotos, solo en uno.
			for (String[] scene : language.equals("es_es") ? scenes : new String[0][]) {
				server.runCommand("tp @a %s -60 0.6 0 32".formatted(Integer.parseInt(scene[1]) + 0.5));
				context.waitTicks(15);
				context.takeScreenshot("light_" + language + "_" + scene[0]);
			}
			server.runCommand("tp @a 0.5 -60 0.6 0 50");
			context.waitTicks(15);
			context.takeScreenshot("light_" + language + "_spot");
		}
	}

	private static double[] onTable(ClientGameTestContext context, double x, double y) {
		return context.computeOnClient(client -> {
			var window = client.getWindow();
			double scale = window.getGuiScale();
			return new double[] {((window.getGuiScaledWidth() - 320) / 2 + x) * scale, ((window.getGuiScaledHeight() - 200) / 2 + y) * scale};
		});
	}

	/** La mesa de sustratos con el raton de verdad: elegir receta, echar las paladas y remover en circulos. */
	private static void potting(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("fill -12 -60 0 12 -52 14 air");
		server.runCommand("setblock 0 -60 2 araceae:potting_table[facing=north,part=left] strict");
		server.runCommand("setblock -1 -60 2 araceae:potting_table[facing=north,part=right] strict");
		server.runCommand("give @a araceae:potting_table");
		server.runCommand("tp @a 0.5 -60 0.5 0 40");
		for (String item : new String[] {"dirt 9", "araceae:bark 24", "moss_block 6", "araceae:perlite 11", "charcoal 5", "sand 8"}) {
			server.runCommand("give @a " + item);
		}
		context.waitTicks(20);
		context.takeScreenshot("table_block");
		server.runCommand("tp @a 0 -59 -0.6 0 28");
		context.waitTicks(10);
		context.takeScreenshot("table_front");
		context.runOnClient(client -> client.player.getInventory().setSelectedSlot(6));
		server.runCommand("tp @a 1.8 -59.4 0 40 25");
		context.waitTicks(15);
		context.takeScreenshot("table_side");
		server.runCommand("tp @a 0.5 -60 0.5 0 40");
		context.waitTicks(10);
		context.runOnClient(client -> client.player.getInventory().setSelectedSlot(8));
		int made = 0;
		for (String language : new String[] {"en_us", "es_es"}) {
			context.runOnClient(client -> {
				client.getLanguageManager().setSelected(language);
				client.getLanguageManager().onResourceManagerReload(client.getResourceManager());
				String wrong = es.hinata.araceae.client.PottingScreen.overflow(client.font);
				if (!wrong.isEmpty()) {
					throw new AssertionError("potting table in " + language + ": " + wrong);
				}
			});
			context.getInput().pressKey(options -> options.keyUse);
			context.waitForScreen(es.hinata.araceae.client.PottingScreen.class);
			for (int soil = 0; soil < es.hinata.araceae.plant.Soil.values().length; soil++) {
				double[] tab = onTable(context, 24 + soil * 16, 26);
				context.getInput().setCursorPos(tab[0], tab[1]);
				context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
				double[] away = onTable(context, 226, 195);
				context.getInput().setCursorPos(away[0], away[1]);
				context.waitTicks(3);
				context.takeScreenshot("table_" + language + "_" + soil);
			}
			var recipe = language.equals("en_us") ? es.hinata.araceae.plant.Soil.AROID : es.hinata.araceae.plant.Soil.ORCHID;
			double[] tab = onTable(context, 24 + recipe.ordinal() * 16, 26);
			context.getInput().setCursorPos(tab[0], tab[1]);
			context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
			int added = 0;
			for (var each : es.hinata.araceae.plant.Ingredient.values()) {
				for (int i = 0; i < recipe.recipe().count(each); i++) {
					double[] jar = onTable(context, 156 + each.ordinal() * 28, 30);
					context.getInput().setCursorPos(jar[0], jar[1]);
					context.waitTicks(2);
					context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
					context.waitTicks(3);
					if (++added == 3) {
						context.takeScreenshot("table_" + language + "_adding");
					}
				}
			}
			double[] start = onTable(context, 226 + 36, 102);
			context.getInput().setCursorPos(start[0], start[1]);
			context.waitTicks(2);
			context.takeScreenshot("table_" + language + "_full");
			context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_LEFT);
			for (int i = 1; i <= 100; i++) {
				double[] at = onTable(context, 226 + Math.cos(i * 0.4) * 36, 102 + Math.sin(i * 0.4) * 19);
				context.getInput().setCursorPos(at[0], at[1]);
				context.waitTick();
				if (i == 48) {
					context.takeScreenshot("table_" + language + "_stirring");
				}
			}
			context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_LEFT);
			context.waitTicks(4);
			context.takeScreenshot("table_" + language + "_done");
			made += 4;
			int bags = context.computeOnClient(client -> client.player.getInventory().countItem(es.hinata.araceae.registry.ModItems.SUBSTRATE));
			if (bags != made) {
				throw new AssertionError("bags after stirring in " + language + ": " + bags);
			}
			context.getInput().pressKey(InputConstants.KEY_ESCAPE);
			context.waitForScreen(null);
			context.waitTicks(5);
		}
		// Las macetas con cada sustrato, y lo que se lleva en la mano.
		server.runCommand("fill -1 -60 2 0 -60 2 air strict");
		String[] fills = {"plain", "empty", "soil", "bark", "moss", "grit"};
		for (int i = 0; i < fills.length; i++) {
			server.runCommand("setblock %d -60 3 araceae:white_pot[fill=%s]".formatted(3 - i, fills[i]));
			server.runCommand("setblock %d -60 4 araceae:clear_cup[fill=%s,roots=3]".formatted(3 - i, fills[i]));
			server.runCommand("setblock %d -60 5 araceae:planter[fill=%s]".formatted(3 - i, fills[i]));
			server.runCommand("setblock %d -60 6 araceae:stand_pot[fill=%s]".formatted(3 - i, fills[i]));
		}
		server.runCommand("tp @a 0.5 -58.5 0.5 0 42");
		context.waitTicks(20);
		context.takeScreenshot("pots_filled");
		server.runCommand("fill -12 -60 0 12 -52 14 air");
		// Las de orquidea: vacias, con corteza y con su planta, al lado de un vasito.
		String[] orchidPots = {"orchid_pot", "orchid_ceramic_pot", "orchid_basket", "clear_cup"};
		String[] orchids = {"phalaenopsis_schilleriana[age=3,bloom=flower]", "cattleya_labiata[age=3,bloom=flower]", "vanda_coerulea[age=3,bloom=flower]", "phalaenopsis_amabilis[age=1]"};
		for (int i = 0; i < orchidPots.length; i++) {
			server.runCommand("setblock %d -60 2 araceae:%s[fill=empty]".formatted(2 - i, orchidPots[i]));
			server.runCommand("setblock %d -60 4 araceae:%s[fill=bark]".formatted(2 - i, orchidPots[i]));
			server.runCommand("setblock %d -59 4 araceae:%s".formatted(2 - i, orchids[i]));
		}
		server.runCommand("tp @a 1 -59.6 0.2 0 30");
		context.waitTicks(20);
		context.takeScreenshot("orchid_pots");
		server.runCommand("clear @a");
		server.runCommand("fill -4 -60 2 4 -60 2 air");
		server.runCommand("tp @a 1 -60 1.6 0 32");
		context.waitTicks(20);
		context.takeScreenshot("orchid_pots_near");
		server.runCommand("fill -12 -60 0 12 -52 14 air");
		server.runCommand("clear @a");
		String[] moved = {"cattleya_labiata terracotta_pot", "monstera_deliciosa planter", "ficus_lyrata stand_pot", "aloe_vera face_pot", "ludisia_discolor roots", "epipremnum_aureum clear_cup", "phalaenopsis_schilleriana orchid_pot", "cattleya_labiata orchid_ceramic_pot", "vanda_coerulea orchid_basket"};
		for (String each : moved) {
			String[] parts = each.split(" ");
			server.runCommand("give @a araceae:planted[custom_model_data={strings:[\"%s\",\"%s\"]}]".formatted(parts[1], parts[0]));
		}
		server.runCommand("tp @a 0.5 -60 0.5 0 0");
		context.runOnClient(client -> client.player.getInventory().setSelectedSlot(0));
		context.waitTicks(20);
		context.takeScreenshot("planted_hand");
		context.getInput().pressKey(options -> options.keyInventory);
		context.waitTicks(10);
		context.takeScreenshot("planted_inventory");
		context.getInput().pressKey(InputConstants.KEY_ESCAPE);
		context.waitForScreen(null);
	}

	private static void meter(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("fill -12 -60 0 12 -52 14 air");
		server.runCommand("give @a araceae:plant_meter");
		server.runCommand("setblock 2 -61 3 water");
		server.runCommand("tp @a 0.5 -60 0.5 0 35");
		for (String language : new String[] {"en_us", "es_es"}) {
			context.runOnClient(client -> {
				client.getLanguageManager().setSelected(language);
				client.getLanguageManager().onResourceManagerReload(client.getResourceManager());
				var wrong = new StringBuilder();
				for (Variety plant : Variety.values()) {
					wrong.append(MeterScreen.overflow(client.font, plant, ModBlocks.PLANTS.get(plant).getName()));
					for (String part : new String[] {"name", "family", "origin", "size", "about", "fact", "light", "water", "air", "warmth", "soil", "pets"}) {
						if (!Language.getInstance().has("book.araceae." + plant.id() + "." + part)) {
							wrong.append("%s has no %s; ".formatted(plant.id(), part));
						}
					}
				}
				if (!wrong.isEmpty()) {
					throw new AssertionError("plant meter in " + language + ": " + wrong);
				}
			});
		}
		String[][] scenes = {
				{"healthy", "monstera_deliciosa[age=2]", "{tended:1b,water:70,vigor:100}"},
				{"sick", "philodendron_pink_princess[age=1,look=mealy]", "{tended:1b,water:12,vigor:35,bugs:1b}"},
				{"wild", "monstera_deliciosa_thai[age=3]", "{}"}};
		for (String[] scene : scenes) {
			server.runCommand("setblock 0 -60 2 air");
			server.runCommand("setblock 0 -60 2 araceae:" + scene[1] + scene[2]);
			context.waitTicks(10);
			context.getInput().pressKey(options -> options.keyUse);
			context.waitForScreen(MeterScreen.class);
			context.waitTicks(5);
			for (int spread = 0; spread < MeterScreen.SPREADS; spread++) {
				context.takeScreenshot("meter_" + scene[0] + "_" + spread);
				context.getInput().pressKey(InputConstants.KEY_RIGHT);
				context.waitTicks(spread == 0 ? 2 : 10);
				if (spread == 0) {
					context.takeScreenshot("meter_" + scene[0] + "_turning");
					context.waitTicks(10);
				}
			}
			// Como lo cierra el jugador: asi se entera tambien el servidor.
			context.getInput().pressKey(InputConstants.KEY_ESCAPE);
			context.waitForScreen(null);
			context.waitTicks(5);
		}
	}

	/** Todas las macetas en filas, cada una con una planta que le pega. */
	private static void pots(TestServerContext server, int front, int back) {
		String[] plants = {"monstera_deliciosa", "alocasia_reginula", "anthurium_clarinervium", "epipremnum_aureum", "philodendron_pink_princess", "philodendron_gloriosum", "monstera_adansonii", "monstera_deliciosa_albo"};
		int i = 0;
		for (String pot : ModBlocks.POTS.keySet()) {
			int x = 6 - i % 13;
			int z = front + i / 13 * (back - front);
			server.runCommand("setblock %d -60 %d araceae:%s".formatted(x, z, pot));
			server.runCommand("setblock %d -59 %d araceae:%s[age=%d]{tended:1b,water:70,vigor:100}".formatted(x, z, plants[i % plants.length], pot.equals("stand_pot") ? 3 : pot.equals("clear_cup") ? 0 : 1 + i % 2));
			i++;
		}
	}

	/** Las macetas de premio en una terraza, cada una con una planta de su familia. */
	private static void prizes(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("fill -12 -60 -4 12 -52 14 air");
		server.runCommand("fill -12 -61 -2 12 -61 14 moss_block");
		server.runCommand("fill -12 -60 6 12 -52 8 jungle_leaves[persistent=true]");
		server.runCommand("fill -5 -60 5 5 -60 5 stripped_oak_wood");
		String[] low = {"album_monstera_pot", "album_anthurium_pot", "album_fern_pot", "album_orchid_pot", "golden_pot", "album_flower_pot", "album_alocasia_pot", "album_succulent_pot", "album_epipremnum_pot"};
		String[] lowPlants = {"monstera_adansonii[age=2]", "anthurium_andraeanum[age=3]", "adiantum_raddianum[age=2]", "phalaenopsis_schilleriana[age=3,bloom=flower]", "monstera_deliciosa_albo[age=2]", "streptocarpus_ionanthus[age=3,bloom=flower]", "alocasia_reginula[age=2]", "echeveria_elegans[age=3]", "epipremnum_neon[age=2]"};
		String[] high = {"album_palm_pot", "album_leafy_pot", "album_philodendron_pot", "album_trailing_pot", "album_tree_pot", "album_aroid_pot", "album_dracaena_pot"};
		String[] highPlants = {"chamaedorea_elegans[age=3]", "goeppertia_orbifolia[age=3]", "philodendron_gloriosum[age=3]", "tradescantia_zebrina[age=3]", "ficus_benjamina[age=2]", "caladium_bicolor[age=3]", "dracaena_laurentii[age=3]"};
		for (int i = 0; i < low.length; i++) {
			server.runCommand("setblock %d -60 4 araceae:%s".formatted(4 - i, low[i]));
			server.runCommand("setblock %d -59 4 araceae:%s".formatted(4 - i, lowPlants[i]));
		}
		for (int i = 0; i < high.length; i++) {
			server.runCommand("setblock %d -59 5 araceae:%s".formatted(3 - i, high[i]));
			server.runCommand("setblock %d -58 5 araceae:%s".formatted(3 - i, highPlants[i]));
		}
		context.getInput().pressKey(InputConstants.KEY_F1);
		server.runCommand("tp @a 0.5 -59.6 -1.2 0 6");
		context.waitTicks(60);
		context.takeScreenshot("readme_prizes");
		context.getInput().pressKey(InputConstants.KEY_F1);
		server.runCommand("fill -12 -60 -4 12 -52 14 air");
	}

	/** Las fotos del README, que luego recorta tools/readme.mjs: macetas en una terraza, y el panel y el libro sobre negro. */
	private static void readme(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("gamerule random_tick_speed 0");
		shelves(context, server);
		context.getInput().resizeWindow(1600, 900);
		prizes(context, server);
		server.runCommand("fill -12 -61 -2 12 -61 14 moss_block");
		server.runCommand("fill -12 -60 6 12 -52 8 jungle_leaves[persistent=true]");
		server.runCommand("fill -5 -60 5 5 -60 5 stripped_oak_wood");
		String[] low = {"clear_cup", "face_pot", "orchid_pot", "leaf_pot", "terracotta_pot", "tile_pot", "light_blue_pot", "basket_pot", "clear_cup"};
		String[] lowPlants = {"monstera_deliciosa_albo[age=1]", "alocasia_reginula[age=2]", "phalaenopsis_amabilis[age=3,bloom=flower]", "anthurium_clarinervium[age=3]", "monstera_deliciosa[age=2]", "philodendron_pink_princess[age=2]", "monstera_obliqua[age=2]", "epipremnum_aureum[age=3]", "monstera_deliciosa[age=0]"};
		for (int i = 0; i < low.length; i++) {
			server.runCommand("setblock %d -60 4 araceae:%s".formatted(4 - i, low[i]));
			server.runCommand("setblock %d -59 4 araceae:%s".formatted(4 - i, lowPlants[i]));
		}
		String[] high = {"stand_pot", "yellow_pot", "stand_pot", "white_pot", "stand_pot"};
		String[] highPlants = {"monstera_deliciosa_albo[age=3]", "philodendron_gloriosum[age=2]", "monstera_deliciosa[age=3]", "philodendron_glorious[age=2]", "philodendron_pink_princess[age=3]"};
		for (int i = 0; i < high.length; i++) {
			server.runCommand("setblock %d -59 5 araceae:%s".formatted(4 - i * 2, high[i]));
			server.runCommand("setblock %d -58 5 araceae:%s".formatted(4 - i * 2, highPlants[i]));
		}
		context.getInput().pressKey(InputConstants.KEY_F1);
		server.runCommand("tp @a 0.5 -59.6 -1.2 0 6");
		context.waitTicks(60);
		context.takeScreenshot("readme_pots");
		context.getInput().pressKey(InputConstants.KEY_F1);

		server.runCommand("fill -4 -60 -4 4 -54 4 black_concrete hollow");
		server.runCommand("setblock 0 -59 2 grass_block");
		server.runCommand("setblock 0 -58 2 araceae:monstera_deliciosa_albo[age=3]{tended:1b,water:18,vigor:64,bugs:1b}");
		server.runCommand("setblock 1 -58 2 light[level=13]");
		server.runCommand("give @a araceae:plant_meter");
		server.runCommand("tp @a 0.5 -59 0.2 0 0");
		context.waitTicks(20);
		context.getInput().pressKey(options -> options.keyUse);
		context.waitForScreen(MeterScreen.class);
		context.waitTicks(5);
		for (int spread = 0; spread < MeterScreen.SPREADS; spread++) {
			context.takeScreenshot("readme_meter_" + spread);
			context.getInput().pressKey(InputConstants.KEY_RIGHT);
			context.waitTicks(12);
		}
		context.setScreen(() -> null);
		server.runCommand("fill -3 -59 -3 3 -55 3 air");
		server.runCommand("kill @e[type=item]");
		server.runCommand("clear @a");
		server.runCommand("give @a araceae:guide");
		context.waitTicks(10);
		context.getInput().pressKey(options -> options.keyUse);
		context.waitForScreen(GuideScreen.class);
		context.waitTicks(5);
		for (String page : new String[] {"thirst", "plants"}) {
			context.runOnClient(client -> ((GuideScreen) client.gui.screen()).open(page));
			context.waitTicks(12);
			context.takeScreenshot("readme_guide_" + page);
		}
		context.setScreen(() -> null);
		server.runCommand("clear @a");
		server.runCommand("gamemode survival @a");
		for (String item : new String[] {"dirt 12", "araceae:bark 24", "moss_block 9", "araceae:perlite 16", "charcoal 7", "sand 10"}) {
			server.runCommand("give @a " + item);
		}
		server.runCommand("setblock 0 -58 2 araceae:potting_table[facing=north]");
		context.runOnClient(client -> {
			client.player.getInventory().setSelectedSlot(8);
			client.gui.toastManager().clear();
		});
		context.waitTicks(10);
		context.getInput().pressKey(options -> options.keyUse);
		context.waitForScreen(es.hinata.araceae.client.PottingScreen.class);
		context.runOnClient(client -> ((es.hinata.araceae.client.PottingScreen) client.gui.screen()).choose(es.hinata.araceae.plant.Soil.AROID));
		for (int button : new int[] {0, 1, 1, 3, 4}) {
			context.runOnClient(client -> client.gameMode.handleInventoryButtonClick(client.player.containerMenu.containerId, button));
			context.waitTicks(3);
		}
		double[] start = onTable(context, 226 + 36, 102);
		context.getInput().setCursorPos(start[0], start[1]);
		context.waitTicks(2);
		context.getInput().holdMouse(InputConstants.MOUSE_BUTTON_LEFT);
		for (int i = 1; i <= 21; i++) {
			double[] at = onTable(context, 226 + Math.cos(i * 0.4) * 36, 102 + Math.sin(i * 0.4) * 19);
			context.getInput().setCursorPos(at[0], at[1]);
			context.waitTick();
		}
		context.runOnClient(client -> client.gui.toastManager().clear());
		context.takeScreenshot("readme_table");
		context.getInput().releaseMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.getInput().pressKey(InputConstants.KEY_ESCAPE);
		context.waitForScreen(null);
		server.runCommand("setblock 0 -58 2 air");
		server.runCommand("clear @a");
		server.runCommand("give @a araceae:album");
		context.runOnClient(client -> client.player.getInventory().setSelectedSlot(0));
		server.runOnServer(running -> {
			var player = running.getPlayerList().getPlayers().getFirst();
			for (int i = 0; Album.of(player).size() < 28; i++) {
				Album.add(player, Variety.values()[i * 12 % 71 % Variety.values().length], i + 1);
			}
		});
		context.waitTicks(5);
		context.getInput().pressKey(options -> options.keyUse);
		context.waitForScreen(AlbumScreen.class);
		context.getInput().setCursorPos(0, 0);
		for (int spread = 0; spread < 2; spread++) {
			context.waitTicks(12);
			context.takeScreenshot("readme_album_" + spread);
			context.getInput().pressKey(InputConstants.KEY_RIGHT);
		}
		context.setScreen(() -> null);
	}

	private static float lean(ClientGameTestContext context, int y) {
		return context.computeOnClient(client -> client.level.getBlockEntity(new net.minecraft.core.BlockPos(0, y, 2)) instanceof es.hinata.araceae.plant.PlantBlockEntity plant
				&& plant.getRenderData() instanceof es.hinata.araceae.plant.PlantBlockEntity.Drawing drawing ? drawing.lean() : Float.NaN);
	}

	/** Al tocarla se balancea entera, y se para sola. */
	private static void sway(ClientGameTestContext context, TestServerContext server) {
		server.runCommand("fill 0 -60 3 0 -59 3 jungle_log");
		server.runCommand("setblock 0 -60 2 araceae:monstera_deliciosa[age=3,support=south]{tended:1b,water:90,vigor:100}");
		server.runCommand("setblock 0 -59 2 araceae:monstera_deliciosa[age=3,support=south]");
		server.runCommand("tp @a 0.5 -60 -0.5 0 20");
		context.waitTicks(20);
		context.takeScreenshot("sway_0");
		context.getInput().pressKey(options -> options.keyUse);
		float most = 0;
		for (int i = 1; i <= 8; i++) {
			context.waitTicks(1);
			most = Math.max(most, Math.min(Math.abs(lean(context, -60)), Math.abs(lean(context, -59))));
			if (i == 4) {
				context.takeScreenshot("sway_1");
			}
		}
		context.waitTicks(30);
		if (!(most > 0.05F) || lean(context, -60) != 0 || lean(context, -59) != 0) {
			throw new AssertionError("sway: " + most + ", then " + lean(context, -60) + " and " + lean(context, -59));
		}
		server.runCommand("fill 0 -60 2 0 -59 3 air");
	}

	/** Estanterias vistas de frente y de lejos, para que tools/readme.mjs sepa donde cae cada planta y escriba su nombre en la madera. */
	private static void shelves(ClientGameTestContext context, TestServerContext server) {
		context.getInput().resizeWindow(1920, 1080);
		int fov = context.computeOnClient(client -> client.options.fov().get());
		context.runOnClient(client -> client.options.fov().set(30));
		context.getInput().pressKey(InputConstants.KEY_F1);
		String[] pots = {"terracotta", "white", "face", "basket", "light_blue", "leaf", "yellow", "tile", "white", "terracotta", "pink", "basket", "leaf", "terracotta", "face", "cyan", "white", "tile"};
		String[] looks = {"healthy", "wilted", "yellow", "burnt", "mealy"};
		var all = Variety.values();
		// De 18 en 18 y, al final, la balda de las enfermas.
		int pages = (all.length + 17) / 18;
		for (int page = 0; page <= pages; page++) {
			boolean sick = page == pages;
			int rows = sick || all.length - page * 18 <= 6 ? 1 : 3;
			server.runCommand("fill -16 -61 -22 18 -61 9 moss_block");
			server.runCommand("fill -16 -60 7 18 -42 8 jungle_leaves[persistent=true]");
			server.runCommand("fill -16 -60 9 18 -42 9 black_concrete");
			for (int row = 0; row < rows; row++) {
				int y = -60 + 4 * (rows - 1 - row);
				server.runCommand("fill -9 %d 5 10 %d 5 dark_oak_planks".formatted(y, y));
				for (int i = 0; i < 6; i++) {
					int n = row * 6 + i;
					if (sick ? i >= looks.length : page * 18 + n >= all.length) {
						break;
					}
					String plant = sick ? "monstera_deliciosa[age=3,look=" + looks[i] + "]" : all[page * 18 + n].id() + (all[page * 18 + n] == Variety.STRELITZIA_REGINAE || all[page * 18 + n].group() == Variety.Group.ORCHID ? "[age=3,bloom=flower]" : "[age=3]");
					server.runCommand("setblock %d %d 5 araceae:%s_pot".formatted(8 - i * 3, y + 1, sick ? "terracotta" : pots[n]));
					server.runCommand("setblock %d %d 5 araceae:%s".formatted(8 - i * 3, y + 2, plant));
				}
			}
			int stand = rows == 1 ? -61 : -57;
			server.runCommand("setblock 1 %d -20 barrier".formatted(stand));
			server.runCommand("setblock 0 %d -20 barrier".formatted(stand));
			server.runCommand("tp @a 1.0 %d -19.0 0 0".formatted(stand + 1));
			context.waitTicks(60);
			context.takeScreenshot(sick ? "readme_problems" : "readme_plants_" + page);
			server.runCommand("fill -16 -60 -22 18 -42 9 air");
		}
		server.runCommand("kill @e[type=item]");
		context.runOnClient(client -> client.options.fov().set(fov));
		context.getInput().pressKey(InputConstants.KEY_F1);
	}

	private static void label(TestServerContext server, double x, double y, double z, String text) {
		server.runCommand("summon text_display %s %s %s {text:\"%s\",billboard:\"center\"}".formatted(x + 0.5, y, z + 0.5, text));
	}

	/** Mundo de muestra para pasear: etapas, trepando, comparacion con vanilla y todas las adultas. */
	private static final int GARDEN_ROW = 18;

	private static void garden(TestServerContext server) {
		for (String command : new String[] {"defaultgamemode creative", "gamerule block_drops true", "setworldspawn 0 -60 0", "gamerule respawn_radius 0", "gamerule random_tick_speed 0", "gamerule spawn_mobs false"}) {
			server.runCommand(command);
		}
		// Una fila por planta, de esqueje a adulta y con flor; al final, trepando si trepa.
		var all = Variety.values();
		for (int i = 0; i < all.length; i++) {
			int x = 34 - i % GARDEN_ROW * 4;
			int back = i / GARDEN_ROW * 22;
			var id = all[i].id();
			server.runCommand("summon text_display %s -57.4 %s {text:{translate:\"block.araceae.%s\"},billboard:\"center\",line_width:80}".formatted(x + 0.5, back + 4.5, id));
			for (int age = 0; age < 4; age++) {
				server.runCommand("setblock %d -60 %d araceae:%s[age=%d]".formatted(x, back + 5 + age * 2, id, age));
			}
			server.runCommand("setblock %d -60 %d araceae:%s[age=3,bloom=flower]".formatted(x, back + 14, id));
			if (!all[i].habit().climbs()) {
				continue;
			}
			server.runCommand("fill %d -60 %d %d -57 %d %s".formatted(x, back + 19, x, back + 19, all[i] == Variety.MONSTERA_DUBIA ? "jungle_log" : "araceae:moss_pole"));
			for (int y = 0; y < 4; y++) {
				server.runCommand("setblock %d %d %d araceae:%s[age=%d,support=south]".formatted(x, y - 60, back + 18, id, y == 3 ? 2 : 3));
			}
		}
		String[] vanilla = {"fern", "sweet_berry_bush[age=3]", "oxeye_daisy", "azalea", "allium", "cornflower"};
		label(server, 39, -58.3, 5, "Vanilla");
		for (int i = 0; i < vanilla.length; i++) {
			server.runCommand("setblock 39 -60 %d %s".formatted(5 + i * 2, vanilla[i]));
		}
		label(server, 0, -57.5, -7, "Todas, en maceta");
		for (int i = 0; i < all.length; i++) {
			int x = 26 - i % 18 * 3;
			int z = -6 - i / 18 * 4;
			server.runCommand("setblock %d -60 %d araceae:planter".formatted(x, z));
			server.runCommand("setblock %d -59 %d araceae:%s[age=3]".formatted(x, z, all[i].id()));
		}
		sick(server, -28);
		pots(server, 3, 4);
		server.runCommand("setblock 8 -60 3 lectern[facing=north,has_book=true]{Book:{id:\"araceae:guide\",count:1}}");
		String[] tools = {"araceae:plant_meter", "araceae:watering_can", "araceae:soap", "shears", "brush", "araceae:guide"};
		server.runCommand("setblock 9 -60 3 barrel[facing=up]");
		for (int i = 0; i < tools.length; i++) {
			server.runCommand("item replace block 9 -60 3 container.%d with %s".formatted(i, tools[i]));
		}
		server.runCommand("tp @a 0.5 -55 -3 0 18");
	}

	/** Lo que se ve cuando algo va mal, con su nombre. */
	private static void sick(TestServerContext server, int z) {
		String[] looks = {"healthy", "wilted", "yellow", "burnt", "mealy"};
		String[] care = {"water:70,vigor:100", "water:8,vigor:55", "water:80,vigor:45", "water:60,vigor:50,burnt:1b", "water:60,vigor:80,bugs:1b"};
		String[] names = {"Sana", "Con sed", "Sin luz", "Quemada", "Bichitos"};
		String[] plants = {"anthurium_clarinervium", "philodendron_pink_princess", "monstera_deliciosa"};
		for (int i = 0; i < looks.length; i++) {
			int x = i * 3 - 7;
			label(server, x, -57.2, z - 2, names[i]);
			for (int j = 0; j < plants.length; j++) {
				server.runCommand("setblock %d -60 %d araceae:%s[age=3,look=%s]{tended:1b,%s}".formatted(x, z - j * 3, plants[j], looks[i], care[i]));
			}
		}
	}

	/** Las del mod en fila con plantas de vanilla, para ver si pegan. Siempre la misma escena. */
	private static void nextToVanilla(ClientGameTestContext context, TestServerContext server) {
		context.getInput().pressKey(InputConstants.KEY_F1);
		String[] ground = {"minecraft:fern", "araceae:monstera_deliciosa[age=3]", "minecraft:sweet_berry_bush[age=3]", "araceae:monstera_deliciosa_albo[age=3]",
				"minecraft:oxeye_daisy", "araceae:anthurium_clarinervium[age=3]", "minecraft:azalea"};
		for (int i = 0; i < ground.length; i++) {
			server.runCommand("setblock %d -60 4 %s".formatted(3 - i, ground[i]));
		}
		server.runCommand("tp @a 0.5 -60 0.3 0 16");
		context.waitTicks(40);
		context.takeScreenshot("vanilla_ground");
		server.runCommand("fill -9 -60 3 9 -52 14 air");
		String[] wall = {"minecraft:vine[south=true]", "araceae:monstera_dubia[age=3,support=south]", "araceae:monstera_deliciosa[age=3,support=south]", "araceae:monstera_deliciosa_albo[age=3,support=south]"};
		for (int i = 0; i < wall.length; i++) {
			int x = 3 - i * 2;
			server.runCommand("fill %d -60 5 %d -58 5 %s".formatted(x, x, i < 2 ? "jungle_log" : "araceae:moss_pole"));
			for (int y = -60; y < -57; y++) {
				server.runCommand("setblock %d %d 4 %s".formatted(x, y, wall[i]));
			}
		}
		server.runCommand("tp @a 1.5 -60 -0.2 -8 0");
		context.waitTicks(30);
		context.takeScreenshot("vanilla_climb");
		server.runCommand("fill -9 -60 3 9 -52 14 air");
		context.getInput().pressKey(InputConstants.KEY_F1);
	}
}
