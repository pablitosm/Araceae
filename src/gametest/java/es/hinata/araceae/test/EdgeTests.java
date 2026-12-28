package es.hinata.araceae.test;

import es.hinata.araceae.Araceae;
import es.hinata.araceae.item.PlantedItem;
import es.hinata.araceae.item.SubstrateItem;
import es.hinata.araceae.item.VarietyItem;
import es.hinata.araceae.menu.PottingMenu;
import es.hinata.araceae.plant.Bloom;
import es.hinata.araceae.plant.ClimbingPlantBlock;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.PlantBlockEntity;
import es.hinata.araceae.plant.Planted;
import es.hinata.araceae.plant.PotBlock;
import es.hinata.araceae.plant.PottingTableBlock;
import es.hinata.araceae.plant.Soil;
import es.hinata.araceae.plant.Support;
import es.hinata.araceae.plant.Variety;
import es.hinata.araceae.registry.ModBlocks;
import es.hinata.araceae.registry.ModItems;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Lo raro: morirse a medias, desconectarse, pistones, explosiones, agua, aventura, creativo y estructuras giradas. Nada se pierde ni se duplica. */
public final class EdgeTests {
	private static final BlockPos POS = new BlockPos(3, 2, 3);
	private static final BlockPos POT = POS.below();

	private static PlantBlock plant(Variety variety) {
		return ModBlocks.PLANTS.get(variety);
	}

	private static ServerPlayer player(GameTestHelper helper, GameType mode) {
		for (int x = 0; x < 7; x++) {
			for (int z = 0; z < 7; z++) {
				helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
			}
		}
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(mode);
		var at = Vec3.atBottomCenterOf(helper.absolutePos(POT.south(2)));
		player.snapTo(at.x, at.y, at.z);
		player.getInventory().setSelectedSlot(8);
		return player;
	}

	private static void click(GameTestHelper helper, ServerPlayer player, ItemStack stack, BlockPos at) {
		var pos = helper.absolutePos(at);
		player.setItemInHand(InteractionHand.MAIN_HAND, stack);
		player.gameMode.useItemOn(player, helper.getLevel(), stack, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false));
	}

	private static int floor(GameTestHelper helper, Item item) {
		return helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(POS)).inflate(5), found -> found.getItem().is(item)).stream().map(ItemEntity::getItem).mapToInt(ItemStack::getCount).sum();
	}

	private static void potted(GameTestHelper helper, Variety variety, int age) {
		helper.setBlock(POT, ModBlocks.POTS.get("white_pot").defaultBlockState().setValue(PotBlock.FILL, PotBlock.Fill.EMPTY));
		PotBlock.fill(helper.getLevel(), helper.absolutePos(POT), Soil.AROID.recipe());
		helper.setBlock(POS, plant(variety).defaultBlockState().setValue(PlantBlock.AGE, age));
		plant(variety).tend(helper.getLevel(), helper.absolutePos(POS));
	}

	/** Lo del cuenco vuelve aunque te mueras o te desconectes con la mesa abierta: al inventario ya no llegaria. */
	@GameTest
	public void theBowlSurvivesYou(GameTestHelper helper) {
		helper.setBlock(POS, ModBlocks.POTTING_TABLE);
		for (boolean dies : new boolean[] {true, false}) {
			var player = player(helper, GameType.SURVIVAL);
			player.getInventory().add(new ItemStack(ModItems.PERLITE, 3));
			click(helper, player, ItemStack.EMPTY, POS);
			var menu = (PottingMenu) player.containerMenu;
			int perlite = es.hinata.araceae.plant.Ingredient.PERLITE.ordinal();
			helper.assertTrue(menu.clickMenuButton(player, perlite) && menu.clickMenuButton(player, perlite), "no perlite");
			int before = floor(helper, ModItems.PERLITE);
			if (dies) {
				player.setHealth(0);
			} else {
				player.disconnect();
			}
			player.doCloseContainer();
			helper.assertValueEqual(floor(helper, ModItems.PERLITE) - before, 2, "perlite dropped when " + (dies ? "dying" : "leaving"));
			helper.assertValueEqual(player.getInventory().countItem(ModItems.PERLITE), 1, "perlite kept");
			player.discard();
		}
		helper.succeed();
	}

	/** Una maceta con planta no se puede poner donde esta uno, como cualquier otro bloque. */
	@GameTest
	public void pottedPlantsDoNotTrapYou(GameTestHelper helper) {
		var player = player(helper, GameType.SURVIVAL);
		potted(helper, Variety.PILEA_PEPEROMIOIDES, 2);
		var held = PlantedItem.of(Planted.lift(helper.getLevel(), helper.absolutePos(POS), true));
		var under = POT.south(2);
		click(helper, player, held, under.below());
		helper.assertBlockPresent(Blocks.AIR, under);
		helper.assertValueEqual(held.getCount(), 1, "lost when refused");
		click(helper, player, held, POT.below());
		helper.assertTrue(held.isEmpty(), "not placed beside");
		helper.assertBlockPresent(plant(Variety.PILEA_PEPEROMIOIDES), POS);
		player.discard();
		helper.succeed();
	}

	/** En creativo tampoco se duplica nada: ni al coger una planta, ni al plantarla, ni al romper la mesa. */
	@GameTest
	public void creativeDoesNotDuplicate(GameTestHelper helper) {
		var player = player(helper, GameType.CREATIVE);
		potted(helper, Variety.MONSTERA_DELICIOSA, 3);
		player.setShiftKeyDown(true);
		click(helper, player, ItemStack.EMPTY, POS);
		player.setShiftKeyDown(false);
		var held = player.getMainHandItem();
		helper.assertTrue(held.is(ModItems.PLANTED), "not lifted: " + held);
		click(helper, player, held, POT.below());
		helper.assertTrue(player.getMainHandItem().isEmpty(), "kept a copy");
		helper.assertBlockPresent(plant(Variety.MONSTERA_DELICIOSA), POS);
		helper.assertValueEqual(floor(helper, plant(Variety.MONSTERA_DELICIOSA).asItem()), 0, "cuttings on the floor");
		for (boolean second : new boolean[] {false, true}) {
			var at = new BlockPos(1, 1, 5);
			click(helper, player, new ItemStack(ModBlocks.POTTING_TABLE), at.below());
			var state = helper.getBlockState(at);
			helper.assertTrue(state.is(ModBlocks.POTTING_TABLE), "no table");
			BlockPos other = null;
			for (Direction side : Direction.Plane.HORIZONTAL) {
				other = helper.getBlockState(at.relative(side)).is(ModBlocks.POTTING_TABLE) ? at.relative(side) : other;
			}
			helper.assertTrue(other != null, "half a table");
			player.gameMode.destroyBlock(helper.absolutePos(second ? other : at));
			helper.assertBlockPresent(Blocks.AIR, at);
			helper.assertBlockPresent(Blocks.AIR, other);
			helper.assertValueEqual(floor(helper, ModBlocks.POTTING_TABLE.asItem()), 0, "tables on the floor");
		}
		player.discard();
		helper.succeed();
	}

	/** Al reventar, cada cosa cae como mucho una vez, y una maceta con sustrato no se lleva por delante lo que lleva dentro. */
	@GameTest
	public void explosionsDoNotDuplicate(GameTestHelper helper) {
		player(helper, GameType.SURVIVAL).discard();
		potted(helper, Variety.MONSTERA_DELICIOSA, 3);
		var at = Vec3.atCenterOf(helper.absolutePos(POS.east()));
		helper.getLevel().explode(null, at.x, at.y, at.z, 3, false, Level.ExplosionInteraction.TNT);
		helper.runAfterDelay(2, () -> {
			helper.assertBlockPresent(Blocks.AIR, POS);
			helper.assertBlockPresent(Blocks.AIR, POT);
			for (Item item : new Item[] {plant(Variety.MONSTERA_DELICIOSA).asItem(), ModBlocks.POTS.get("white_pot").asItem(), ModItems.SUBSTRATE}) {
				helper.assertTrue(floor(helper, item) <= 1, item + ": " + floor(helper, item));
			}
			helper.assertValueEqual(floor(helper, plant(Variety.MONSTERA_DELICIOSA).asItem()), 1, "cuttings");
			helper.succeed();
		});
	}

	/** Un piston rompe las macetas, como las del juego: cae cada cosa una vez, con su sustrato. La mesa se rompe entera y cae una. */
	@GameTest(maxTicks = 60)
	public void pistons(GameTestHelper helper) {
		player(helper, GameType.SURVIVAL).discard();
		potted(helper, Variety.PILEA_PEPEROMIOIDES, 2);
		var east = Blocks.PISTON.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.EAST);
		helper.setBlock(POT.west(), east);
		helper.setBlock(POT.west(2), Blocks.REDSTONE_BLOCK);
		var table = new BlockPos(3, 1, 6);
		helper.setBlock(table, ModBlocks.POTTING_TABLE.defaultBlockState().setValue(PottingTableBlock.PART, PottingTableBlock.Part.LEFT).setValue(PottingTableBlock.FACING, Direction.SOUTH));
		helper.setBlock(table.east(), ModBlocks.POTTING_TABLE.defaultBlockState().setValue(PottingTableBlock.PART, PottingTableBlock.Part.RIGHT).setValue(PottingTableBlock.FACING, Direction.SOUTH));
		helper.assertBlockPresent(ModBlocks.POTTING_TABLE, table);
		helper.setBlock(table.west(), east);
		helper.setBlock(table.west(2), Blocks.REDSTONE_BLOCK);
		helper.runAfterDelay(10, () -> {
			for (Item item : new Item[] {ModBlocks.POTS.get("white_pot").asItem(), ModItems.SUBSTRATE, plant(Variety.PILEA_PEPEROMIOIDES).asItem(), ModBlocks.POTTING_TABLE.asItem()}) {
				helper.assertValueEqual(floor(helper, item), 1, item + " on the floor");
			}
			helper.assertBlockPresent(Blocks.AIR, POS);
			helper.assertTrue(!helper.getBlockState(table.east()).is(ModBlocks.POTTING_TABLE), "half a table left");
			helper.succeed();
		});
	}

	/** El agua las rodea: ni un cubo volcado ni una riada estropean una planta. */
	@GameTest(maxTicks = 60)
	public void waterGoesAroundThem(GameTestHelper helper) {
		player(helper, GameType.SURVIVAL).discard();
		helper.setBlock(POT, Blocks.GRASS_BLOCK);
		helper.setBlock(POS, plant(Variety.FICUS_LYRATA).defaultBlockState().setValue(PlantBlock.AGE, 2));
		// Encerrada, para que solo pueda ir hacia la planta.
		for (BlockPos wall : new BlockPos[] {POT.east(), POS.east(2), POS.east().north(), POS.east().south()}) {
			helper.setBlock(wall, Blocks.STONE);
		}
		helper.setBlock(POS.east(), Blocks.WATER);
		helper.runAfterDelay(40, () -> {
			helper.assertBlockPresent(plant(Variety.FICUS_LYRATA), POS);
			helper.succeed();
		});
	}

	/** Al girar una estructura, la trepadora sigue agarrada al mismo tronco. */
	@GameTest
	public void structuresTurnTheirClimbers(GameTestHelper helper) {
		for (Variety variety : List.of(Variety.MONSTERA_DELICIOSA, Variety.MONSTERA_DELICIOSA_ALBO)) {
			for (Support support : Support.values()) {
				var state = plant(variety).defaultBlockState().setValue(ClimbingPlantBlock.SUPPORT, support);
				for (Rotation rotation : Rotation.values()) {
					var side = state.rotate(rotation).getValue(ClimbingPlantBlock.SUPPORT).side();
					helper.assertTrue(side == (support.side() == null ? null : rotation.rotate(support.side())), support + " turned " + rotation + " looks " + side);
				}
				for (Mirror mirror : Mirror.values()) {
					var side = state.mirror(mirror).getValue(ClimbingPlantBlock.SUPPORT).side();
					helper.assertTrue(side == (support.side() == null ? null : mirror.mirror(support.side())), support + " mirrored " + mirror + " looks " + side);
				}
			}
		}
		helper.succeed();
	}

	/** Lo que llevan dentro los objetos llega igual al cliente. */
	@GameTest
	public void itemsTravelOverTheNetwork(GameTestHelper helper) {
		potted(helper, Variety.MONSTERA_DELICIOSA_ALBO, 3);
		((PlantBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(POS))).setName(Component.literal("Paco"));
		var planted = PlantedItem.of(Planted.lift(helper.getLevel(), helper.absolutePos(POS), true));
		helper.assertValueEqual(planted.getHoverName().getString(), "Paco", "name");
		for (ItemStack stack : List.of(planted, SubstrateItem.of(Soil.GRITTY.recipe(), 7), VarietyItem.of(ModItems.SEEDS, Variety.HOYA_CARNOSA, 3), new ItemStack(ModItems.GUIDE))) {
			var buffer = new RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(), helper.getLevel().registryAccess());
			ItemStack.STREAM_CODEC.encode(buffer, stack);
			helper.assertTrue(ItemStack.matches(stack, ItemStack.STREAM_CODEC.decode(buffer)), stack + " changes on the way");
			helper.assertValueEqual(buffer.readableBytes(), 0, "bytes left of " + stack);
		}
		helper.succeed();
	}

	/** Todos los logros que piden un objeto se consiguen con ese objeto; los del rincon y los del album tienen su propia prueba. */
	@GameTest
	public void advancementsCanBeEarned(GameTestHelper helper) {
		var player = player(helper, GameType.SURVIVAL);
		var goals = java.util.Map.of("root", new ItemStack(plant(Variety.ALOE_VERA)), "substrate", SubstrateItem.of(Soil.HOUSE.recipe(), 1),
				"variegated", new ItemStack(plant(Variety.PHILODENDRON_PINK_PRINCESS)), "hybrid", new ItemStack(plant(Variety.PHILODENDRON_SPLENDID)));
		goals.forEach((id, stack) -> {
			var goal = helper.getLevel().getServer().getAdvancements().get(Araceae.id(id));
			helper.assertTrue(goal != null, "no advancement " + id);
			player.getInventory().clearContent();
			player.getInventory().add(stack.copy());
			player.inventoryMenu.broadcastChanges();
			helper.assertTrue(player.getAdvancements().getOrStartProgress(goal).isDone(), id + " is not given");
		});
		player.discard();
		helper.succeed();
	}

	/** Criar un hibrido o una variegada de semilla tambien da su logro, y una corriente no da ninguno. */
	@GameTest
	public void sowingEarnsTheGoalsToo(GameTestHelper helper) {
		var player = player(helper, GameType.SURVIVAL);
		var goals = helper.getLevel().getServer().getAdvancements();
		var sown = new java.util.HashSet<Variety>();
		for (Variety seed : new Variety[] {Variety.ALOCASIA_REGINULA, Variety.PHILODENDRON_GLORIOUS, Variety.MONSTERA_DELICIOSA_ALBO}) {
			for (int i = 0; i < (seed == Variety.MONSTERA_DELICIOSA_ALBO ? 400 : 1); i++) {
				helper.setBlock(POS, Blocks.AIR);
				helper.setBlock(POS.below(), Blocks.GRASS_BLOCK);
				var stack = VarietyItem.of(ModItems.SEEDS, seed, 1);
				player.setItemInHand(InteractionHand.MAIN_HAND, stack);
				var below = helper.absolutePos(POS.below());
				stack.useOn(new net.minecraft.world.item.context.UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(below), Direction.UP, below, false)));
				sown.add(((PlantBlock) helper.getBlockState(POS).getBlock()).variety());
				for (String id : new String[] {"hybrid", "variegated"}) {
					boolean due = sown.contains(id.equals("hybrid") ? Variety.PHILODENDRON_GLORIOUS : Variety.MONSTERA_DELICIOSA_ALBO);
					helper.assertValueEqual(player.getAdvancements().getOrStartProgress(goals.get(Araceae.id(id))).isDone(), due, id + " after " + sown);
				}
			}
		}
		helper.assertTrue(sown.contains(Variety.MONSTERA_DELICIOSA_ALBO), "no variegated seedling in 400");
		player.discard();
		helper.succeed();
	}

	/** Una casa enorme no se nota: mil plantas y un jugador en medio gastan una parte muy pequena de cada tick. */
	@GameTest
	public void aThousandPlantsAreCheap(GameTestHelper helper) {
		var level = helper.getLevel();
		var player = player(helper, GameType.SURVIVAL);
		potted(helper, Variety.MONSTERA_DELICIOSA, 3);
		var pos = helper.absolutePos(POS);
		var care = ((PlantBlockEntity) level.getBlockEntity(pos)).care();
		int rounds = 20000;
		long start = System.nanoTime();
		for (int i = 0; i < rounds; i++) {
			// Con sed y sin deposito, que es lo mas caro: busca uno cada vez.
			level.getBlockState(pos).randomTick(level, pos, level.getRandom());
		}
		double tick = (System.nanoTime() - start) / 1e3 / rounds;
		start = System.nanoTime();
		for (int i = 0; i < 2000; i++) {
			es.hinata.araceae.world.CozyCorner.plants(level, player.blockPosition());
		}
		double cozy = (System.nanoTime() - start) / 1e3 / 2000;
		// Cada bloque recibe de media 3 ticks aleatorios de cada 4096.
		System.out.printf("COST %.1f us per random tick (water %d), %.1f us per cozy check, %.1f us per game tick with 1000 plants%n", tick, care.water(), cozy, tick * 1000 * 3 / 4096 + cozy / 100);
		helper.assertTrue(tick * 1000 * 3 / 4096 + cozy / 100 < 1000, "too slow: " + tick + " and " + cozy);
		player.discard();
		helper.succeed();
	}

	/** La caja a la que se apunta es la de las hojas que se ven, en todas las plantas y a todas las edades. */
	@GameTest
	public void outlinesFollowTheLeaves(GameTestHelper helper) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		helper.setBlock(POT, Blocks.GRASS_BLOCK);
		var sizes = new java.util.HashSet<String>();
		for (Variety variety : Variety.values()) {
			for (int age = 0; age <= PlantBlock.ADULT; age++) {
				for (Bloom bloom : Bloom.values()) {
					helper.setBlock(POS, plant(variety).defaultBlockState().setValue(PlantBlock.AGE, age).setValue(PlantBlock.BLOOM, bloom));
					var box = helper.getBlockState(POS).getShape(level, pos).bounds();
					String what = variety + " at " + age + " " + bloom + ": " + box;
					helper.assertTrue(box.minX >= 0 && box.maxX <= 1 && box.minZ >= 0 && box.maxZ <= 1, "out of its block, " + what);
					helper.assertTrue(box.minY > -0.01 && box.minY < 0.3 && box.maxY <= 2.01, "wrong height, " + what);
					helper.assertTrue(box.getXsize() > 0.24 && box.getZsize() > 0.24 && box.getYsize() > 0.24, "too small, " + what);
					sizes.add(box.toString());
				}
			}
		}
		helper.assertTrue(sizes.size() > 200, "they all look the same: " + sizes.size());
		// Y cambia con cada hoja.
		var block = plant(Variety.FICUS_LYRATA);
		helper.setBlock(POS, block.defaultBlockState().setValue(PlantBlock.AGE, 1));
		block.tend(level, pos);
		var before = helper.getBlockState(POS).getShape(level, pos).bounds();
		for (int i = 0; i < 12; i++) {
			block.grow(helper.getBlockState(POS), level, pos, level.getRandom());
		}
		var after = helper.getBlockState(POS).getShape(level, pos).bounds();
		helper.assertTrue(after.maxY > before.maxY, "it grew but its box did not: " + before + " " + after);
		helper.succeed();
	}

	/** La caja de cada maceta, y la del deposito, mide lo mismo que su dibujo. */
	@GameTest
	public void potsAreAsBigAsTheyLook(GameTestHelper helper) {
		var blocks = new java.util.LinkedHashMap<String, net.minecraft.world.level.block.Block>(ModBlocks.POTS);
		blocks.put("planter", ModBlocks.POT);
		blocks.put("drip_tank", ModBlocks.DRIP_TANK);
		blocks.put("moss_pole", ModBlocks.MOSS_POLE);
		blocks.forEach((name, block) -> {
			var elements = elements(name);
			var low = new double[] {99, 99, 99};
			var high = new double[] {-99, -99, -99};
			for (var element : elements) {
				for (int i = 0; i < 3; i++) {
					low[i] = Math.min(low[i], element.getAsJsonObject().getAsJsonArray("from").get(i).getAsDouble());
					high[i] = Math.max(high[i], element.getAsJsonObject().getAsJsonArray("to").get(i).getAsDouble());
				}
			}
			helper.setBlock(POS, Blocks.AIR);
			helper.setBlock(POT, block);
			var pos = helper.absolutePos(POT);
			var box = helper.getBlockState(POT).getShape(helper.getLevel(), pos).bounds();
			var drawn = new net.minecraft.world.phys.AABB(low[0] / 16, low[1] / 16, low[2] / 16, high[0] / 16, high[1] / 16, high[2] / 16);
			helper.assertValueEqual(box, drawn, "the box of " + name);
		});
		helper.succeed();
	}

	private static com.google.gson.JsonArray elements(String model) {
		for (String name : new String[] {model, model + "_empty", model + "_0"}) {
			try (var file = EdgeTests.class.getResourceAsStream("/assets/araceae/models/block/" + name + ".json")) {
				if (file != null) {
					var json = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(file, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
					return json.has("elements") ? json.getAsJsonArray("elements") : elements(json.get("parent").getAsString().replace("araceae:block/", ""));
				}
			} catch (java.io.IOException e) {
				throw new java.io.UncheckedIOException(e);
			}
		}
		throw new AssertionError("no model " + model);
	}

	/** Todas las macetas se recuperan rompiendolas a mano, con lo que lleven dentro. */
	@GameTest
	public void everyPotBreaksByHand(GameTestHelper helper) {
		var player = player(helper, GameType.SURVIVAL);
		var pots = new java.util.ArrayList<PotBlock>(ModBlocks.POTS.values());
		pots.add((PotBlock) ModBlocks.POT);
		for (PotBlock pot : pots) {
			player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
			int bags = floor(helper, ModItems.SUBSTRATE);
			helper.setBlock(POT, pot);
			PotBlock.fill(helper.getLevel(), helper.absolutePos(POT), Soil.MOIST.recipe());
			player.gameMode.destroyBlock(helper.absolutePos(POT));
			helper.assertBlockPresent(Blocks.AIR, POT);
			helper.assertValueEqual(floor(helper, pot.asItem()), 1, "pots of " + pot);
			helper.assertValueEqual(floor(helper, ModItems.SUBSTRATE) - bags, 1, "bags of " + pot);
		}
		player.discard();
		helper.succeed();
	}

	/** En modo aventura se cuida una planta, pero no se desmonta. */
	@GameTest
	public void adventurersOnlyCare(GameTestHelper helper) {
		var player = player(helper, GameType.ADVENTURE);
		var block = plant(Variety.PILEA_PEPEROMIOIDES);
		potted(helper, Variety.PILEA_PEPEROMIOIDES, 3);
		var before = helper.getBlockState(POS);
		player.setShiftKeyDown(true);
		click(helper, player, ItemStack.EMPTY, POS);
		player.setShiftKeyDown(false);
		for (Item tool : new Item[] {Items.IRON_SHOVEL, Items.SHEARS}) {
			click(helper, player, new ItemStack(tool), POS);
			click(helper, player, new ItemStack(tool), POT);
		}
		click(helper, player, SubstrateItem.of(Soil.GRITTY.recipe(), 1), POT);
		click(helper, player, SubstrateItem.of(Soil.GRITTY.recipe(), 1), POS);
		helper.assertValueEqual(helper.getBlockState(POS), before, "the plant");
		var level = helper.getLevel();
		helper.assertTrue(level.getBlockEntity(helper.absolutePos(POT)) instanceof es.hinata.araceae.plant.PotBlockEntity pot && pot.mix().equals(Soil.AROID.recipe()), "the substrate changed");
		var care = ((PlantBlockEntity) level.getBlockEntity(helper.absolutePos(POS))).care();
		CareTests.dry(care, 10);
		click(helper, player, new ItemStack(ModItems.WATERING_CAN), POS);
		helper.assertValueEqual(care.water(), es.hinata.araceae.plant.Care.MAX_WATER, "water");
		helper.assertBlockPresent(block, POS);
		player.discard();
		helper.succeed();
	}

	/** Trasplantar una trepadora encima de otra igual no se la traga. */
	@GameTest
	public void transplantsAreNotSwallowed(GameTestHelper helper) {
		var level = helper.getLevel();
		var player = player(helper, GameType.SURVIVAL);
		for (int y = 0; y < 3; y++) {
			helper.setBlock(POT.north().above(y), Blocks.STONE);
		}
		helper.setBlock(POT, ModBlocks.POT);
		PotBlock.fill(level, helper.absolutePos(POT), Soil.AROID.recipe());
		var block = plant(Variety.MONSTERA_DELICIOSA);
		helper.setBlock(POS, block.defaultBlockState().setValue(PlantBlock.AGE, 3).setValue(ClimbingPlantBlock.SUPPORT, Support.NORTH));
		block.tend(level, helper.absolutePos(POS));
		var other = new BlockPos(5, 1, 5);
		helper.setBlock(other.below(), Blocks.GRASS_BLOCK);
		helper.setBlock(other, block);
		block.tend(level, helper.absolutePos(other));
		((PlantBlockEntity) level.getBlockEntity(helper.absolutePos(other))).setName(Component.literal("Paco"));
		var held = PlantedItem.of(Planted.lift(level, helper.absolutePos(other), false));
		helper.assertValueEqual(held.get(ModItems.CONTENTS).obstacle(level, helper.absolutePos(POS.above())), "needs_soil", "on top of another");
		click(helper, player, held, POS);
		helper.assertBlockPresent(Blocks.AIR, POS.above());
		helper.assertValueEqual(held.getCount(), 1, "lost");
		player.discard();
		helper.succeed();
	}

	/** Al album le vale cualquier tramo de una trepadora adulta, tambien la punta. */
	@GameTest
	public void theAlbumTakesTheTopOfAClimber(GameTestHelper helper) {
		var level = helper.getLevel();
		var player = player(helper, GameType.SURVIVAL);
		for (int y = 0; y < 3; y++) {
			helper.setBlock(POT.north().above(y), Blocks.STONE);
		}
		helper.setBlock(POT, Blocks.GRASS_BLOCK);
		var block = plant(Variety.HEDERA_HELIX);
		helper.setBlock(POS, block.defaultBlockState().setValue(PlantBlock.AGE, 3).setValue(ClimbingPlantBlock.SUPPORT, Support.NORTH));
		helper.setBlock(POS.above(), block.defaultBlockState().setValue(ClimbingPlantBlock.SUPPORT, Support.NORTH));
		block.tend(level, helper.absolutePos(POS));
		click(helper, player, new ItemStack(ModItems.ALBUM), POS.above());
		helper.assertTrue(es.hinata.araceae.item.Album.of(player).containsKey(Variety.HEDERA_HELIX), "not taken");
		player.discard();
		helper.succeed();
	}

	/** El fruto de una planta que se arranca es de su cruce. */
	@GameTest
	public void hybridFruitIsNotLost(GameTestHelper helper) {
		var player = player(helper, GameType.SURVIVAL);
		potted(helper, Variety.PHILODENDRON_GLORIOSUM, 3);
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		helper.setBlock(POS, helper.getBlockState(POS).setValue(PlantBlock.BLOOM, Bloom.FLOWER));
		helper.assertTrue(plant(Variety.PHILODENDRON_GLORIOSUM).pollinate(level.getBlockState(pos), level, pos, Variety.PHILODENDRON_MELANOCHRYSUM), "incompatible");
		helper.setBlock(POS, helper.getBlockState(POS).setValue(PlantBlock.BLOOM, Bloom.FRUIT));
		player.setShiftKeyDown(true);
		click(helper, player, ItemStack.EMPTY, POS);
		player.setShiftKeyDown(false);
		click(helper, player, player.getMainHandItem(), POT.below());
		helper.assertValueEqual(helper.getBlockState(POS).getValue(PlantBlock.BLOOM), Bloom.FRUIT, "bloom after moving");
		player.gameMode.destroyBlock(pos);
		var seeds = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(6), found -> found.getItem().is(ModItems.SEEDS));
		helper.assertValueEqual(seeds.size(), 1, "bags of seeds");
		helper.assertValueEqual(VarietyItem.variety(seeds.getFirst().getItem()), Variety.PHILODENDRON_GLORIOUS, "seeds");
		player.discard();
		helper.succeed();
	}
}
