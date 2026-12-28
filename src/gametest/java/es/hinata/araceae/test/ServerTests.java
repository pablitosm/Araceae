package es.hinata.araceae.test;

import com.mojang.blaze3d.platform.InputConstants;
import es.hinata.araceae.client.AlbumScreen;
import es.hinata.araceae.client.GuideScreen;
import es.hinata.araceae.client.MeterScreen;
import es.hinata.araceae.client.PottingScreen;
import es.hinata.araceae.item.Album;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.Variety;
import es.hinata.araceae.registry.ModBlocks;
import es.hinata.araceae.world.CozyCorner;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

/** Juega en un servidor de verdad, en otro proceso, el de ARACEAE_SERVER. Solo mira lo que ve el jugador.
 * El servidor tiene que dar permisos a quien entra, y reiniciarse cuando sale. */
public final class ServerTests implements FabricClientGameTest {
	private static final BlockPos PLANT = new BlockPos(0, 200, 2);
	private static final BlockPos ANSWER = new BlockPos(5, 196, 0);

	@Override
	public void runTest(ClientGameTestContext context) {
		String address = System.getenv("ARACEAE_SERVER");
		if (address == null) {
			return;
		}
		join(context, address);
		// Los permisos llegan un poco despues de entrar.
		context.waitTicks(40);
		run(context, "gamerule random_tick_speed 0", "gamerule advance_time false", "time set noon", "gamemode creative", "tp @s 0.5 210 0.5");
		context.waitFor(client -> client.level.hasChunkAt(PLANT) && client.player.blockPosition().getX() == 0, 400);
		run(context, "fill -8 199 -8 8 199 8 grass_block", "fill -8 200 -8 8 206 8 air", "kill @e[type=item]", "tp @s 0.5 200 0.5 0 40", "gamemode survival");
		see(context, "the floor", client -> client.level.getBlockState(PLANT.below()).is(Blocks.GRASS_BLOCK));
		guide(context);
		meterAndAlbum(context);
		shears(context);
		seedsAndWater(context);
		table(context);
		cozy(context);
		// Lo que tiene que seguir ahi despues de reiniciar el servidor.
		run(context, "clear", "fill -8 200 -8 8 206 8 air", "setblock 0 200 2 araceae:philodendron_pink_princess[age=3]{tended:1b,water:63,vigor:88,name:\"Paco\"}", "tp @s 0.5 200 0.5 0 35", "give @s araceae:album");
		see(context, "the plant to keep", client -> client.level.getBlockState(PLANT).is(ModBlocks.PLANTS.get(Variety.PHILODENDRON_PINK_PRINCESS)));
		context.waitTicks(20);
		leave(context);
		join(context, address);
		see(context, "the plant after the restart", client -> client.level.getBlockState(PLANT).is(ModBlocks.PLANTS.get(Variety.PHILODENDRON_PINK_PRINCESS)));
		context.waitTicks(40);
		answers(context, "data block 0 200 2 {tended:1b,water:63,vigor:88,name:\"Paco\"}");
		see(context, "the album after the restart", client -> Album.of(client.player).containsKey(Variety.MONSTERA_DELICIOSA));
		context.takeScreenshot("server_back");
		leave(context);
	}

	private static void guide(ClientGameTestContext context) {
		run(context, "clear", "give @s araceae:guide");
		hold(context);
		use(context);
		opens(context, GuideScreen.class);
	}

	private static void meterAndAlbum(ClientGameTestContext context) {
		run(context, "clear", "setblock 0 200 2 araceae:monstera_deliciosa[age=3]{tended:1b,water:70,vigor:100}", "give @s araceae:plant_meter", "tp @s 0.5 200 0.5 0 35");
		hold(context);
		context.takeScreenshot("server_light");
		use(context);
		opens(context, MeterScreen.class);
		run(context, "clear", "give @s araceae:album");
		hold(context);
		use(context);
		see(context, "the photo in the album", client -> Album.of(client.player).containsKey(Variety.MONSTERA_DELICIOSA));
		run(context, "tp @s 0.5 200 0.5 0 -60");
		context.waitTicks(5);
		use(context);
		opens(context, AlbumScreen.class);
	}

	private static void shears(ClientGameTestContext context) {
		var block = ModBlocks.PLANTS.get(Variety.MONSTERA_DELICIOSA);
		run(context, "clear", "setblock 0 200 2 air", "fill 0 200 3 0 202 3 araceae:moss_pole", "fill 0 200 2 0 202 2 araceae:monstera_deliciosa[age=3,support=south]", "give @s shears", "tp @s 0.5 200 0.5 0 40");
		see(context, "the climber", client -> client.level.getBlockState(PLANT.above(2)).is(block));
		hold(context);
		use(context);
		see(context, "the cut", client -> client.level.isEmptyBlock(PLANT.above()) && client.level.getBlockState(PLANT).getValue(PlantBlock.AGE) == 1);
		run(context, "execute as @e[type=item] at @s run tp @s 0.5 200 0.5");
		see(context, "the cuttings", client -> client.player.getInventory().countItem(block.asItem()) == 3);
	}

	private static void seedsAndWater(ClientGameTestContext context) {
		run(context, "kill @e[type=item]", "clear", "fill 0 200 2 0 202 3 air", "give @s araceae:seeds[araceae:variety=spathiphyllum_wallisii]", "tp @s 0.5 200 0.5 0 45");
		hold(context);
		use(context);
		see(context, "the seedling", client -> client.level.getBlockState(PLANT).getBlock() instanceof PlantBlock);
		run(context, "clear", "setblock 0 200 2 araceae:spathiphyllum_wallisii[age=3]{tended:1b,water:10,vigor:100}", "give @s araceae:watering_can", "tp @s 0.5 200 0.5 0 35");
		hold(context);
		use(context);
		answers(context, "data block 0 200 2 {water:100}");
	}

	private static void table(ClientGameTestContext context) {
		run(context, "clear", "setblock 0 200 2 araceae:potting_table[facing=north,part=left] strict", "setblock -1 200 2 araceae:potting_table[facing=north,part=right] strict", "tp @s 0.5 200 0.5 0 40");
		see(context, "the table", client -> client.level.getBlockState(PLANT).is(ModBlocks.POTTING_TABLE));
		context.waitTicks(5);
		use(context);
		opens(context, PottingScreen.class);
	}

	private static void cozy(ClientGameTestContext context) {
		run(context, "fill -8 200 -8 8 206 8 air");
		String[] plants = {"monstera_deliciosa", "aloe_vera", "ficus_lyrata", "spathiphyllum_wallisii", "goeppertia_orbifolia"};
		for (int i = 0; i < plants.length; i++) {
			run(context, "setblock %d 200 3 araceae:%s[age=2]{tended:1b,water:100,vigor:100}".formatted(4 - i * 2, plants[i]));
		}
		see(context, "the cozy corner", client -> client.player.hasEffect(CozyCorner.COZY));
		context.takeScreenshot("server_cozy");
	}

	private static void join(ClientGameTestContext context, String address) {
		// Puede que aun este arrancando: se intenta hasta que deja.
		for (int i = 0; i < 40; i++) {
			context.runOnClient(client -> ConnectScreen.startConnecting(new TitleScreen(), client, ServerAddress.parseString(address), new ServerData("test", address, ServerData.Type.OTHER), false, null));
			for (int wait = 0; wait < 60; wait++) {
				context.waitTick();
				if (context.computeOnClient(client -> client.level != null && client.player != null && client.gui.screen() == null)) {
					return;
				}
			}
		}
		throw new AssertionError("could not join " + address);
	}

	private static void leave(ClientGameTestContext context) {
		context.runOnClient(client -> client.disconnectFromWorld(net.minecraft.network.chat.Component.literal("Disconnected")));
		context.runOnClient(client -> client.gui.setScreen(new TitleScreen()));
		// Tiempo de verdad: los ticks de la prueba van mas rapidos, y volveria a entrar antes de que el servidor se apague.
		long until = System.nanoTime() + 3_000_000_000L;
		while (System.nanoTime() < until) {
			context.waitTick();
		}
	}

	private static void run(ClientGameTestContext context, String... commands) {
		for (String command : commands) {
			context.runOnClient(client -> client.player.connection.sendCommand(command));
			context.waitTick();
		}
	}

	private static void hold(ClientGameTestContext context) {
		context.getInput().pressKey(options -> options.keyHotbarSlots[0]);
		context.waitTicks(12);
	}

	private static void use(ClientGameTestContext context) {
		context.getInput().pressKey(options -> options.keyUse);
	}

	private static void opens(ClientGameTestContext context, Class<? extends Screen> screen) {
		see(context, screen.getSimpleName(), client -> screen.isInstance(client.gui.screen()));
		context.waitTicks(10);
		context.takeScreenshot("server_" + screen.getSimpleName().toLowerCase(java.util.Locale.ROOT));
		context.getInput().pressKey(InputConstants.KEY_ESCAPE);
		see(context, screen.getSimpleName() + " closed", client -> client.gui.screen() == null);
		context.waitTicks(5);
	}

	/** Lo que solo sabe el servidor: pone un bloque si es verdad, y ese se ve. */
	private static void answers(ClientGameTestContext context, String condition) {
		run(context, "setblock 5 196 0 stone", "execute if " + condition + " run setblock 5 196 0 gold_block");
		see(context, condition, client -> client.level.getBlockState(ANSWER).is(Blocks.GOLD_BLOCK));
	}

	private static void see(ClientGameTestContext context, String what, Predicate<Minecraft> check) {
		for (int i = 0; i < 160; i++) {
			if (context.computeOnClient(client -> client.level != null && check.test(client))) {
				System.out.println("SERVIDOR bien: " + what);
				return;
			}
			context.waitTick();
		}
		context.takeScreenshot("server_failed");
		throw new AssertionError("on the server, the player does not see " + what);
	}
}
