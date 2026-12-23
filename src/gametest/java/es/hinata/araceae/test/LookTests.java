package es.hinata.araceae.test;

import es.hinata.araceae.plant.Variety;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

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
}
