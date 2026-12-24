package es.hinata.araceae.test;

import com.mojang.blaze3d.platform.InputConstants;
import es.hinata.araceae.plant.Variety;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;

/** Coloca las plantas en un mundo plano y saca capturas para mirarlas. */
public final class LookTests implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		try (var world = context.worldBuilder().create()) {
			var server = world.getServer();
			server.runCommand("time set noon");
			server.runCommand("gamerule block_drops false");
			server.runCommand("gamemode creative @a");
			var all = Variety.values();
			if (System.getenv("ARACEAE_GARDEN") != null) {
				garden(server);
				context.waitTicks(60);
				context.takeScreenshot("garden");
				return;
			}
			nextToVanilla(context, server);
			for (int i = 0; i < all.length; i++) {
				int x = (i % 6) * 2 - 5;
				int y = -60 + i / 6;
				int z = 5 + (i / 6) * 3;
				server.runCommand("setblock %d %d %d araceae:planter".formatted(x, y, z));
				server.runCommand("setblock %d %d %d araceae:%s[age=3]".formatted(x, y + 1, z, all[i].id()));
			}
			server.runCommand("tp @a 0.5 -57.5 2 0 15");
			context.waitTicks(40);
			context.takeScreenshot("all_adults");

			server.runCommand("fill -9 -60 3 9 -52 14 air");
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

			server.runCommand("clear @a");
			for (Variety variety : all) {
				server.runCommand("give @a araceae:" + variety.id());
			}
			server.runCommand("give @a araceae:monstera_deliciosa_albo[block_state={variegation:\"2\"}]");
			server.runCommand("give @a araceae:monstera_deliciosa_albo[block_state={variegation:\"0\"}]");
			server.runCommand("give @a araceae:moss_pole");
			server.runCommand("give @a araceae:planter");
			server.runCommand("give @a araceae:seeds[araceae:variety=\"philodendron_glorious\"]");
			server.runCommand("give @a araceae:pollen[araceae:variety=\"alocasia_reginula\"]");
			server.runCommand("gamemode survival @a");
			context.waitTicks(10);
			context.getInput().pressKey(options -> options.keyInventory);
			context.waitTicks(5);
			context.takeScreenshot("items");
			context.setScreen(() -> null);
		}
	}

	private static void label(TestServerContext server, double x, double y, double z, String text) {
		server.runCommand("summon text_display %s %s %s {text:\"%s\",billboard:\"center\"}".formatted(x + 0.5, y, z + 0.5, text));
	}

	/** Mundo de muestra para pasear: etapas, trepando, comparacion con vanilla y todas las adultas. */
	private static void garden(TestServerContext server) {
		for (String command : new String[] {"defaultgamemode creative", "setworldspawn 0 -60 0", "gamerule respawn_radius 0", "gamerule random_tick_speed 0", "gamerule spawn_mobs false"}) {
			server.runCommand(command);
		}
		String[] redone = {"monstera_deliciosa", "monstera_deliciosa_albo", "monstera_deliciosa_thai", "monstera_deliciosa_aurea", "anthurium_clarinervium", "monstera_dubia"};
		String[] names = {"Deliciosa", "Albo", "Thai", "Aurea", "Clarinervium", "Dubia"};
		for (int i = 0; i < redone.length; i++) {
			int x = 8 - i * 4;
			label(server, x, -58.3, 5, names[i]);
			for (int age = 0; age < 4; age++) {
				server.runCommand("setblock %d -60 %d araceae:%s[age=%d]".formatted(x, 5 + age * 2, redone[i], age));
			}
			server.runCommand("setblock %d -60 13 araceae:%s[age=3,bloom=flower]".formatted(x, redone[i]));
			if (i == 4) {
				continue;
			}
			server.runCommand("fill %d -60 18 %d -57 18 %s".formatted(x, x, i == 5 ? "jungle_log" : "araceae:moss_pole"));
			for (int y = 0; y < 4; y++) {
				server.runCommand("setblock %d %d 17 araceae:%s[age=%d,support=south]".formatted(x, y - 60, redone[i], y == 3 ? 2 : 3));
			}
		}
		String[] vanilla = {"fern", "sweet_berry_bush[age=3]", "oxeye_daisy", "azalea", "allium", "cornflower"};
		label(server, 13, -58.3, 5, "Vanilla");
		for (int i = 0; i < vanilla.length; i++) {
			server.runCommand("setblock 13 -60 %d %s".formatted(5 + i * 2, vanilla[i]));
		}
		label(server, 0, -57.5, -7, "Todas (12 con el aspecto antiguo)");
		var all = Variety.values();
		for (int i = 0; i < all.length; i++) {
			int x = 12 - i % 9 * 3;
			int z = -6 - i / 9 * 4;
			server.runCommand("setblock %d -60 %d araceae:planter".formatted(x, z));
			server.runCommand("setblock %d -59 %d araceae:%s[age=3]".formatted(x, z, all[i].id()));
		}
		server.runCommand("tp @a 2.5 -57.5 2 -8 22");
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
