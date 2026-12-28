package es.hinata.araceae.test;

import com.mojang.blaze3d.platform.InputConstants;
import es.hinata.araceae.client.MeterScreen;
import es.hinata.araceae.client.PottingScreen;
import es.hinata.araceae.item.Album;
import es.hinata.araceae.menu.PottingMenu;
import es.hinata.araceae.plant.Ingredient;
import es.hinata.araceae.plant.Mix;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.PlantBlockEntity;
import es.hinata.araceae.plant.Variety;
import es.hinata.araceae.registry.ModBlocks;
import es.hinata.araceae.registry.ModItems;
import es.hinata.araceae.world.CozyCorner;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Dos jugadores de verdad en un servidor aparte, el de ARACEAE_PAIR, que les da permisos. Blas es el invitado; el otro prepara cada escena y
 * la comprueba. Los dos siguen los mismos pasos y se esperan poniendo bloques de oro. Un fallo se apunta y se sigue, para no dejar solo al otro.
 */
public final class PairTests implements FabricClientGameTest {
	private static final String GUEST = "Blas";
	private static final BlockPos LOW = new BlockPos(0, 200, 2);
	private static final BlockPos HIGH = LOW.above();
	private static final Vec3 AIM = new Vec3(0.5, 200.85, 2.5);
	private static final BlockPos ANSWER = new BlockPos(5, 196, 0);
	private static final String GOOD = "{tended:1b,water:100,vigor:100}";

	private ClientGameTestContext context;
	private String address;
	private boolean host;
	private int step;
	private final List<String> wrong = new ArrayList<>();

	@Override
	public void runTest(ClientGameTestContext context) {
		this.address = System.getenv("ARACEAE_PAIR");
		if (this.address == null) {
			return;
		}
		this.context = context;
		this.host = !context.computeOnClient(client -> client.getUser().getName()).equals(GUEST);
		this.join();
		this.wait("both players", client -> client.getConnection().getOnlinePlayers().size() == 2, 120);
		// Los permisos llegan un poco despues de entrar.
		context.waitTicks(60);
		if (this.host) {
			this.run("gamerule random_tick_speed 0", "gamerule advance_time false", "gamerule send_command_feedback false", "time set noon", "gamemode creative @a", "tp @a 0.5 210 0.5");
			this.wait("the chunk", client -> client.level.hasChunkAt(LOW) && client.player.getY() > 190);
			this.run("fill -10 193 -10 10 206 12 air", "fill -10 199 -10 10 199 12 grass_block", "gamemode survival @a", "scoreboard objectives add n dummy");
		}
		this.wait("the floor", client -> client.level.getBlockState(LOW.below()).is(Blocks.GRASS_BLOCK));
		this.meet();
		this.places();

		for (int i = 0; i < Integer.parseInt(System.getenv().getOrDefault("ARACEAE_ROUNDS", "4")); i++) {
			this.both("lift " + i, () -> {
				this.potted("white_pot", "pilea_peperomioides[age=3,sunk=true]{tended:1b,water:100,vigor:100,name:\"Paco\"}");
			}, true, () -> {
				this.count("planted", "planted", 1);
				this.answers("pot and plant are gone", "block 0 200 2 air");
			});
			this.both("shovel " + i, () -> {
				this.potted("white_pot", "pilea_peperomioides[age=3,sunk=true]" + GOOD);
				this.run("give @a iron_shovel");
			}, false, () -> {
				this.count("planted", "planted", 1);
				this.answers("the pot stays", "block 0 200 2 araceae:white_pot");
			});
			this.both("fruit " + i, () -> {
				this.potted("white_pot", "pilea_peperomioides[age=3,sunk=true,bloom=fruit]" + GOOD);
			}, false, () -> this.count("seeds", "seeds", 2, 4));
			this.both("shears " + i, () -> {
				this.run("fill 1 200 2 1 202 2 araceae:moss_pole", "fill 0 200 2 0 202 2 araceae:monstera_deliciosa[age=3,support=east]" + GOOD, "give @a shears");
			}, false, () -> this.count("cuttings", "monstera_deliciosa", 3));
			this.both("substrate " + i, () -> {
				this.run("setblock 0 200 2 araceae:white_pot[fill=bark]{mix:30}", "setblock 0 201 2 araceae:pilea_peperomioides[age=3,sunk=true]" + GOOD, "give @s araceae:substrate[araceae:mix=5]", "give " + GUEST + " araceae:substrate[araceae:mix=180]");
			}, false, () -> this.count("bags", "substrate", 2));
			this.both("tank " + i, () -> this.run("setblock 0 200 2 araceae:drip_tank[water=28]", "give @a water_bucket"), false, () -> {
				this.answers("full", "block 0 200 2 araceae:drip_tank[water=32]");
				this.count("full buckets", "minecraft:water_bucket", 1);
				this.count("empty buckets", "minecraft:bucket", 1);
			});
			this.both("soap " + i, () -> {
				this.potted("white_pot", "pilea_peperomioides[age=3,sunk=true,look=mealy]{tended:1b,water:100,vigor:100,bugs:1b}");
				this.run("give @a araceae:soap");
			}, false, () -> {
				this.count("soap", "soap", 1);
				this.answers("clean", "block 0 201 2 araceae:pilea_peperomioides[look=healthy]");
			});
			this.both("pollen " + i, () -> {
				this.potted("white_pot", "pilea_peperomioides[age=3,sunk=true,bloom=flower]" + GOOD);
				this.run("give @a araceae:pollen[araceae:variety=pilea_peperomioides]");
			}, false, () -> {
				this.count("pollen", "pollen", 1);
				this.answers("pollinated", "block 0 201 2 araceae:pilea_peperomioides[bloom=pollinated]");
			});
			this.both("planting " + i, () -> {
				this.run("setblock 0 200 2 araceae:white_pot", "give @a araceae:pilea_peperomioides");
			}, false, () -> {
				this.count("cuttings", "pilea_peperomioides", 1);
				this.answers("planted", "block 0 201 2 araceae:pilea_peperomioides");
			});
		}
		this.seen();
		this.meterCloses();
		this.sameTable();
		this.tableBreaks();
		this.albums();
		this.gift();
		this.guestLeaves();
		this.context.waitTicks(20);
		this.meet();
		if (this.host) {
			// Que el invitado salga antes, que al irse el primero se apaga el servidor.
			this.wait("the guest leaving", client -> client.getConnection().getOnlinePlayers().size() == 1);
		}
		this.leave();
		System.out.println("PAREJA fin, mal: " + this.wrong);
		if (!this.wrong.isEmpty()) {
			throw new AssertionError(this.wrong.toString());
		}
	}

	// --- Escenas

	/** La misma accion de los dos, a la vez, en el mismo sitio. */
	private void both(String name, Runnable setup, boolean crouch, Runnable check) {
		if (this.host) {
			this.clean();
			setup.run();
		}
		this.meet();
		this.hold();
		if (crouch) {
			this.context.getInput().holdKey(options -> options.keyShift);
		}
		this.context.waitTicks(8);
		// Con la maceta vacia no hay hojas a las que apuntar.
		this.aim(name.startsWith("planting") ? new Vec3(0.5, 200.5, 2.5) : AIM);
		var go = signal(this.step).south(4);
		this.meet();
		if (this.host) {
			this.run("setblock %d %d 4 gold_block".formatted(go.getX(), go.getY()));
		}
		this.wait(name + ": go", client -> client.level.getBlockState(go).is(Blocks.GOLD_BLOCK));
		System.out.println("PAREJA antes de " + name + " " + this.context.computeOnClient(client -> client.player.isShiftKeyDown() + " " + client.player.isSecondaryUseActive() + " " + client.player.getMainHandItem() + " " + client.hitResult.getLocation() + " " + client.gui.screen()));
		this.use();
		this.context.waitTicks(10);
		if (crouch) {
			this.context.getInput().releaseKey(options -> options.keyShift);
		}
		this.meet();
		if (this.host) {
			this.now = name;
			this.run("tp @e[type=item] @s");
			this.context.waitTicks(15);
			check.run();
		}
		this.meet();
	}

	private String now = "";

	/** Lo que hace uno lo ve el otro: el balanceo, el agua, el nombre y las hojas nuevas, las mismas. */
	private void seen() {
		if (this.host) {
			this.now = "seen";
			this.clean();
			this.potted("white_pot", "pilea_peperomioides[age=1,sunk=true,look=wilted]{tended:1b,water:5,vigor:100}");
			this.run("give @s araceae:watering_can", "give @s name_tag[custom_name=\"Lola\"]", "give @s bone_meal 64");
		}
		this.meet();
		if (this.host) {
			this.context.waitTicks(20);
			for (int slot = 0; slot < 3; slot++) {
				int each = slot;
				this.context.getInput().pressKey(options -> options.keyHotbarSlots[each]);
				this.context.waitTicks(8);
				this.aim(AIM);
				for (int i = 0; i < (slot == 2 ? 40 : 1); i++) {
					this.use();
					this.context.waitTicks(5);
				}
			}
			this.meet();
		} else {
			this.now = "seen";
			this.see("the sway", client -> client.level.getBlockEntity(HIGH) instanceof PlantBlockEntity plant && ((PlantBlockEntity.Drawing) plant.getRenderData()).lean() != 0);
			this.see("it perks up", client -> client.level.getBlockState(HIGH).toString().contains("look=healthy"));
			this.see("the name", client -> client.level.getBlockEntity(HIGH) instanceof PlantBlockEntity plant && plant.name() != null && plant.name().getString().equals("Lola"));
			this.see("it grows up", 40, client -> client.level.getBlockState(HIGH).getBlock() instanceof PlantBlock && client.level.getBlockState(HIGH).getValue(PlantBlock.AGE) == PlantBlock.ADULT);
			this.meet();
		}
		this.context.waitTicks(20);
		// Las compara quien lanza la prueba.
		System.out.println("PAREJA hojas " + this.context.computeOnClient(client -> Arrays.toString(((PlantBlock) client.level.getBlockState(HIGH).getBlock()).leaves(client.level.getBlockState(HIGH), client.level, HIGH))));
		this.context.takeScreenshot("pair_seen");
		this.meet();
	}

	/** Si otro se lleva la planta que estas mirando con el medidor, el libro se cierra. */
	private void meterCloses() {
		if (this.host) {
			this.now = "meter";
			this.clean();
			this.potted("white_pot", "pilea_peperomioides[age=3,sunk=true]" + GOOD);
			this.run("give @s araceae:plant_meter");
		}
		this.meet();
		this.hold();
		this.aim(AIM);
		if (this.host) {
			this.use();
			this.see("the book opens", client -> client.gui.screen() instanceof MeterScreen);
			this.meet();
			this.see("the book closes", client -> client.gui.screen() == null);
		} else {
			this.meet();
			this.crouchAndUse();
		}
		this.meet();
	}

	private void table() {
		this.run("setblock 0 200 2 araceae:potting_table[facing=north,part=left] strict", "setblock -1 200 2 araceae:potting_table[facing=north,part=right] strict");
	}

	private void press(int button) {
		this.context.runOnClient(client -> {
			if (client.player.containerMenu instanceof PottingMenu menu) {
				client.gameMode.handleInventoryButtonClick(menu.containerId, button);
			}
		});
		this.context.waitTicks(2);
	}

	/** Los dos en la misma mesa: cada uno tiene su cuenco. */
	private void sameTable() {
		this.now = "table";
		if (this.host) {
			this.clean();
			this.table();
			this.run("give @s araceae:bark 7", "give " + GUEST + " araceae:perlite 7");
		}
		this.meet();
		this.hold();
		// Con la mano vacia, que la corteza no estorbe.
		this.context.getInput().pressKey(options -> options.keyHotbarSlots[8]);
		this.context.waitTicks(5);
		this.aim(new Vec3(0.5, 200.8, 2.5));
		this.use();
		this.see("the table opens", client -> client.gui.screen() instanceof PottingScreen);
		this.meet();
		for (int i = 0; i < Mix.SCOOPS; i++) {
			this.press((this.host ? Ingredient.BARK : Ingredient.PERLITE).ordinal());
		}
		var mine = this.host ? Ingredient.BARK : Ingredient.PERLITE;
		this.see("only my scoops", client -> client.player.containerMenu instanceof PottingMenu menu && menu.scoops().size() == Mix.SCOOPS && menu.scoops().stream().allMatch(each -> each == mine));
		this.context.takeScreenshot("pair_table");
		this.meet();
		for (int i = 0; i < PottingMenu.STIRS; i++) {
			this.press(PottingMenu.STIR);
		}
		this.see("my bags", client -> client.player.getInventory().getNonEquipmentItems().stream().filter(stack -> stack.is(ModItems.SUBSTRATE)).allMatch(stack -> stack.getCount() == 4 && stack.get(ModItems.MIX).count(mine) == 5) && client.player.getInventory().countItem(ModItems.SUBSTRATE) == 4);
		this.see("what is left", owned(mine, 2));
		this.meet();
	}

	/** Y si uno la rompe mientras el otro mezcla, no pierde lo que habia echado. Siguen con la mesa abierta de antes. */
	private void tableBreaks() {
		this.now = "broken table";
		if (this.host) {
			this.press(Ingredient.BARK.ordinal());
			this.press(Ingredient.BARK.ordinal());
			this.see("two scoops in", owned(Ingredient.BARK, 0));
			this.meet();
			this.see("the table closes", client -> client.gui.screen() == null);
			this.see("the bark is back", client -> client.player.getInventory().countItem(ModItems.BARK) == 2);
		} else {
			this.context.getInput().pressKey(InputConstants.KEY_ESCAPE);
			this.meet();
			this.context.waitTicks(5);
			this.aim(new Vec3(0.5, 200.8, 2.5));
			this.context.getInput().holdKey(options -> options.keyAttack);
			this.see("the table breaks", client -> client.level.isEmptyBlock(LOW) && client.level.isEmptyBlock(LOW.west()));
			this.context.getInput().releaseKey(options -> options.keyAttack);
		}
		this.meet();
		if (this.host) {
			this.run("tp @e[type=item] @s");
			this.context.waitTicks(15);
			this.count("tables", "potting_table", 1);
		}
		this.meet();
	}

	/** Cada uno con su album: la misma planta vale para los dos. Y juntos entre plantas, los dos descansan. */
	private void albums() {
		this.now = "album";
		if (this.host) {
			this.clean();
			this.potted("white_pot", "pilea_peperomioides[age=3,sunk=true]" + GOOD);
			this.run("give @s araceae:album", "give " + GUEST + " araceae:album");
		}
		this.meet();
		this.hold();
		this.aim(AIM);
		if (this.host) {
			this.use();
			this.see("my photo", client -> Album.of(client.player).containsKey(Variety.PILEA_PEPEROMIOIDES));
			this.meet();
			this.meet();
		} else {
			this.meet();
			this.check("the photo of the other is not mine", client -> Album.of(client.player).isEmpty());
			this.use();
			this.see("my photo too", client -> Album.of(client.player).containsKey(Variety.PILEA_PEPEROMIOIDES));
			this.meet();
		}
		if (this.host) {
			String[] plants = {"monstera_deliciosa", "aloe_vera", "ficus_lyrata", "spathiphyllum_wallisii", "goeppertia_orbifolia"};
			for (int i = 0; i < plants.length; i++) {
				this.run("setblock %d 200 2 araceae:%s[age=2]%s".formatted(i < 2 ? i - 3 : i, plants[i], GOOD));
			}
		}
		this.see("the cozy corner", client -> client.player.hasEffect(CozyCorner.COZY));
		this.context.takeScreenshot("pair_cozy");
		this.meet();
	}

	/** Regalar una planta: se tira, la coge el otro y la planta en su maceta, con su nombre. */
	private void gift() {
		this.now = "gift";
		if (this.host) {
			this.clean();
			this.potted("planter", "monstera_deliciosa_albo[age=3,variegation=2]{tended:1b,water:77,vigor:100,name:\"Paco\"}");
		}
		this.meet();
		this.hold();
		if (this.host) {
			this.aim(new Vec3(0.5, 201.3, 2.5));
			this.crouchAndUse();
			this.see("it is in my hand", client -> client.player.getMainHandItem().is(ModItems.PLANTED));
			this.aim(AIM);
			this.context.getInput().pressKey(options -> options.keyDrop);
			this.context.waitTicks(10);
			this.run("tp @e[type=item] " + GUEST);
			this.meet();
		} else {
			this.meet();
			this.see("I have it", client -> client.player.getInventory().countItem(ModItems.PLANTED) == 1);
			this.check("with its name", client -> client.player.getInventory().getNonEquipmentItems().stream().anyMatch(stack -> stack.is(ModItems.PLANTED) && stack.getHoverName().getString().equals("Paco")));
			this.hold();
			this.aim(new Vec3(0.5, 200, 2.5));
			this.use();
		}
		this.see("it is planted again", client -> client.level.getBlockState(HIGH).is(ModBlocks.PLANTS.get(Variety.MONSTERA_DELICIOSA_ALBO)));
		this.context.waitTicks(10);
		if (this.host) {
			this.answers("same water and name", "data block 0 201 2 {tended:1b,water:77,name:\"Paco\"}");
			this.count("no copies", "planted", 0);
		}
		this.meet();
	}

	/** Irse con la mesa abierta y con una planta encima: al volver sigue todo. */
	private void guestLeaves() {
		this.now = "leaving";
		if (this.host) {
			this.clean();
			this.potted("white_pot", "pilea_peperomioides[age=3,sunk=true]{tended:1b,water:100,vigor:100,name:\"Rita\"}");
			this.run("setblock 3 200 3 araceae:potting_table", "give " + GUEST + " araceae:perlite 4", "item replace entity " + GUEST + " hotbar.1 from entity " + GUEST + " hotbar.0", "item replace entity " + GUEST + " hotbar.0 with air");
		}
		this.meet();
		if (this.host) {
			this.meet();
			this.wait("the guest leaving", client -> client.getConnection().getOnlinePlayers().size() == 1);
			this.context.waitTicks(20);
			this.wait("the guest coming back", client -> client.getConnection().getOnlinePlayers().size() == 2);
			this.meet();
			this.run("tp @e[type=item] @s");
			this.context.waitTicks(15);
			this.count("perlite", "perlite", 4);
			this.count("plant", "planted", 1);
		} else {
			this.hold();
			this.aim(AIM);
			this.crouchAndUse();
			this.see("Rita comes with me", client -> client.player.getMainHandItem().is(ModItems.PLANTED));
			this.context.getInput().pressKey(options -> options.keyHotbarSlots[8]);
			this.context.waitTicks(5);
			this.aim(new Vec3(3.5, 200.8, 3.5));
			this.use();
			this.see("the table opens", client -> client.gui.screen() instanceof PottingScreen);
			this.press(Ingredient.PERLITE.ordinal());
			this.press(Ingredient.PERLITE.ordinal());
			this.see("two scoops in", owned(Ingredient.PERLITE, 2));
			this.meet();
			this.leave();
			this.context.waitTicks(60);
			this.join();
			this.see("Rita is still here", client -> client.player.getInventory().getNonEquipmentItems().stream().anyMatch(stack -> stack.is(ModItems.PLANTED) && stack.getHoverName().getString().equals("Rita")));
			this.check("my album too", client -> Album.of(client.player).containsKey(Variety.PILEA_PEPEROMIOIDES));
			this.meet();
		}
		this.meet();
	}

	// --- Herramientas

	private void places() {
		if (this.host) {
			this.run("tp @s 0.5 200 0.5 0 30", "tp " + GUEST + " 0.5 200 4.5 180 30");
			this.context.waitTicks(10);
		}
	}

	private void clean() {
		this.run("clear @a", "kill @e[type=item]", "fill -6 200 -2 6 205 8 air", "kill @e[type=item]");
		this.places();
	}

	private void potted(String pot, String plant) {
		this.run("setblock 0 200 2 araceae:" + pot, "setblock 0 201 2 araceae:" + plant);
	}

	/** Un sitio distinto para cada paso, debajo del suelo. */
	private static BlockPos signal(int step) {
		return new BlockPos(step % 60, 190 - step / 60, 0);
	}

	/** Espera a que el otro llegue tambien aqui. */
	private void meet() {
		int each = ++this.step;
		var mine = signal(each);
		this.run("setblock %d %d %d gold_block".formatted(mine.getX(), mine.getY(), this.host ? 0 : 2));
		this.wait("the other at step " + each, client -> client.level.getBlockState(mine).is(Blocks.GOLD_BLOCK) && client.level.getBlockState(mine.south(2)).is(Blocks.GOLD_BLOCK));
	}

	private void hold() {
		this.context.getInput().pressKey(options -> options.keyHotbarSlots[0]);
		this.context.waitTicks(8);
	}

	private void aim(Vec3 at) {
		this.context.runOnClient(client -> client.player.lookAt(EntityAnchorArgument.Anchor.EYES, at));
		this.context.waitTicks(3);
	}

	private void use() {
		this.context.getInput().pressKey(options -> options.keyUse);
	}

	private void crouchAndUse() {
		this.context.getInput().holdKey(options -> options.keyShift);
		this.context.waitTicks(6);
		this.aim(AIM);
		this.use();
		this.context.waitTicks(4);
		this.context.getInput().releaseKey(options -> options.keyShift);
	}

	private void run(String... commands) {
		for (String command : commands) {
			this.context.runOnClient(client -> client.player.connection.sendCommand(command));
			this.context.waitTick();
		}
	}

	private void count(String what, String item, int expected) {
		this.count(what, item, expected, expected);
	}

	/** Entre los dos. */
	private void count(String what, String item, int least, int most) {
		// Lo que se tira tarda un rato en poderse recoger, y aqui los ticks pasan mas deprisa que en el servidor.
		this.within(4, client -> client.level.getEntitiesOfClass(ItemEntity.class, client.player.getBoundingBox().inflate(12)).isEmpty());
		this.run("scoreboard players set total n 0", "execute store result score total n run clear @a " + (item.contains(":") ? item : "araceae:" + item) + " 0");
		this.answers(what + " from " + least + " to " + most, "score total n matches " + least + ".." + most);
	}

	/** Lo que solo sabe el servidor: pone un bloque si es verdad, y ese se ve. */
	private void answers(String what, String condition) {
		this.run("setblock 5 196 0 stone", "execute if " + condition + " run setblock 5 196 0 gold_block");
		this.context.waitTicks(3);
		this.see(what, client -> client.level.getBlockState(ANSWER).is(Blocks.GOLD_BLOCK));
	}

	private void note(String what, boolean good) {
		System.out.println("PAREJA " + (good ? "bien: " : "MAL: ") + this.now + ", " + what);
		if (!good) {
			this.wrong.add(this.now + ", " + what);
			this.context.takeScreenshot("pair_wrong_" + this.wrong.size());
		}
	}

	private void check(String what, Predicate<Minecraft> check) {
		this.note(what, this.context.computeOnClient(check::test));
	}

	private boolean within(int seconds, Predicate<Minecraft> check) {
		long end = System.nanoTime() + seconds * 1_000_000_000L;
		do {
			if (this.context.computeOnClient(client -> client.level != null && client.player != null && check.test(client))) {
				return true;
			}
			this.context.waitTick();
		} while (System.nanoTime() < end);
		return false;
	}

	private void see(String what, Predicate<Minecraft> check) {
		this.see(what, 6, check);
	}

	private void see(String what, int seconds, Predicate<Minecraft> check) {
		this.note(what, this.within(seconds, check));
	}

	/** Lo que dice la mesa que tengo: con ella abierta, el inventario de este lado no se entera. */
	private static Predicate<Minecraft> owned(Ingredient ingredient, int count) {
		return client -> client.player.containerMenu instanceof PottingMenu menu && menu.owned(ingredient) == count;
	}

	/** Sin esto no se puede seguir. */
	private void wait(String what, Predicate<Minecraft> check) {
		this.wait(what, check, 40);
	}

	private void wait(String what, Predicate<Minecraft> check, int seconds) {
		if (!this.within(seconds, check)) {
			this.context.takeScreenshot("pair_stuck");
			throw new AssertionError("waiting for " + what + "; wrong until now: " + this.wrong);
		}
	}

	private void join() {
		for (int i = 0; i < 20; i++) {
			this.context.runOnClient(client -> ConnectScreen.startConnecting(new TitleScreen(), client, ServerAddress.parseString(this.address), new ServerData("test", this.address, ServerData.Type.OTHER), false, null));
			if (this.within(5, client -> client.gui.screen() == null)) {
				return;
			}
		}
		throw new AssertionError("could not join " + this.address);
	}

	private void leave() {
		this.context.runOnClient(client -> client.disconnectWithProgressScreen());
		this.context.runOnClient(client -> client.gui.setScreen(new TitleScreen()));
		this.context.waitTicks(10);
	}
}
