package es.hinata.araceae.test;

import es.hinata.araceae.item.VarietyItem;
import es.hinata.araceae.item.WateringCanItem;
import es.hinata.araceae.plant.Ailment;
import es.hinata.araceae.plant.Bloom;
import es.hinata.araceae.plant.Care;
import es.hinata.araceae.plant.ClimbingPlantBlock;
import es.hinata.araceae.plant.DeadPlantBlock;
import es.hinata.araceae.plant.Health;
import es.hinata.araceae.plant.Leaves;
import es.hinata.araceae.plant.Look;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.PlantBlockEntity;
import es.hinata.araceae.plant.PotBlock;
import es.hinata.araceae.plant.Support;
import es.hinata.araceae.plant.Variety;
import es.hinata.araceae.registry.ModBlocks;
import es.hinata.araceae.registry.ModItems;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** El mod entero como lo vive un jugador: dias que pasan, flores, macetas y un jardin en el que se toca de todo. */
public final class GardenTests {
	private static final BlockPos POS = new BlockPos(3, 2, 3);
	private static final int DAY = 18;

	private static PlantBlock plant(Variety variety) {
		return ModBlocks.PLANTS.get(variety);
	}

	private static PlantBlockEntity entity(GameTestHelper helper, BlockPos at) {
		return (PlantBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(at));
	}

	private static void floor(GameTestHelper helper, Block block) {
		for (int x = 0; x < 7; x++) {
			for (int z = 0; z < 7; z++) {
				helper.setBlock(new BlockPos(x, 1, z), block);
			}
		}
	}

	private static ServerPlayer player(GameTestHelper helper) {
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		var at = Vec3.atBottomCenterOf(helper.absolutePos(POS.south(2)));
		player.snapTo(at.x, at.y, at.z);
		return player;
	}

	private static void click(GameTestHelper helper, ServerPlayer player, ItemStack stack, BlockPos at, Direction side) {
		var pos = helper.absolutePos(at);
		player.setItemInHand(InteractionHand.MAIN_HAND, stack);
		player.gameMode.useItemOn(player, helper.getLevel(), stack, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos).add(side.getUnitVec3().scale(0.5)), side, pos, false));
	}

	private static void click(GameTestHelper helper, ServerPlayer player, ItemStack stack, BlockPos at) {
		click(helper, player, stack, at, Direction.UP);
	}

	private static List<ItemStack> collect(GameTestHelper helper) {
		var items = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(POS)).inflate(6, 8, 6)).stream().filter(ItemEntity::isAlive).toList();
		var stacks = items.stream().map(item -> item.getItem().copy()).toList();
		items.forEach(ItemEntity::discard);
		return stacks;
	}

	private static int count(List<ItemStack> stacks, Item item) {
		return stacks.stream().filter(s -> s.is(item)).mapToInt(ItemStack::getCount).sum();
	}

	static void settleLight(ServerLevel level, BlockPos pos) {
		var engine = level.getChunkSource().getLightEngine();
		var done = engine.waitForPendingTasks(pos.getX() >> 4, pos.getZ() >> 4).orTimeout(20, TimeUnit.SECONDS);
		while (!done.isDone()) {
			engine.tryScheduleUpdate();
			LockSupport.parkNanos(1_000_000);
		}
		done.join();
	}

	private static void tick(GameTestHelper helper, BlockPos at) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(at);
		level.getBlockState(pos).randomTick(level, pos, level.getRandom());
	}

	/** Un invernadero: luz de lampara, agua cerca y sitio. */
	private static void greenhouse(GameTestHelper helper) {
		floor(helper, Blocks.GRASS_BLOCK);
		helper.setBlock(new BlockPos(0, 1, 0), Blocks.WATER);
		helper.setBlock(POS.above(3), Blocks.GLOWSTONE);
		settleLight(helper.getLevel(), helper.absolutePos(POS));
	}

	/** Regando y dando jabon, de esqueje a adulta, flor, polen de otra, fruto y semillas que nacen. Solo pasa el tiempo. */
	@GameTest(maxTicks = 400)
	public void aWholeLifeInRealTime(GameTestHelper helper) {
		greenhouse(helper);
		var player = player(helper);
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var log = new StringBuilder();
		for (Variety variety : Variety.values()) {
			for (int x = 1; x < 6; x++) {
				for (int z = 1; z < 6; z++) {
					helper.setBlock(new BlockPos(x, 2, z), Blocks.AIR);
				}
			}
			click(helper, player, new ItemStack(plant(variety)), POS.below());
			helper.assertBlockPresent(plant(variety), POS);
			helper.assertValueEqual(Health.of(level, pos, variety), Health.GOOD, "place of " + variety);
			int adult = 0;
			int flower = 0;
			for (int i = 1; i < DAY * 400 && (adult == 0 || flower == 0 && variety.flowers()); i++) {
				var care = entity(helper, POS).care();
				if (care.water() < 35) {
					click(helper, player, PotionContents.createItemStack(Items.POTION, Potions.WATER), POS);
				}
				care.treat(care.ailment().remedy());
				// Lo blanco de una variegada se poda; aqui interesa el tiempo, asi que se vuelve verde sin mas.
				if (!plant(variety).hasChlorophyll(helper.getBlockState(POS))) {
					click(helper, player, new ItemStack(Items.SHEARS), POS);
				}
				tick(helper, POS);
				helper.assertBlockPresent(plant(variety), POS);
				adult = adult == 0 && helper.getBlockState(POS).getValue(PlantBlock.AGE) == PlantBlock.ADULT ? i : adult;
				flower = flower == 0 && helper.getBlockState(POS).getValue(PlantBlock.BLOOM) == Bloom.FLOWER ? i : flower;
			}
			helper.assertTrue(adult > 3 && adult < DAY * 60, variety + " adult after ticks: " + adult);
			log.append("%s %d/%d  ".formatted(variety.id(), adult / DAY, flower / DAY));
			if (variety.flowers()) {
				helper.assertTrue(flower > 0, variety + " never flowers");
				click(helper, player, VarietyItem.of(ModItems.POLLEN, variety, 1), POS);
				helper.assertValueEqual(helper.getBlockState(POS).getValue(PlantBlock.BLOOM), Bloom.POLLINATED, variety + " with pollen");
				for (int i = 0; i < DAY * 60 && helper.getBlockState(POS).getValue(PlantBlock.BLOOM) == Bloom.POLLINATED; i++) {
					entity(helper, POS).care().water(entity(helper, POS).care().water() < 35 ? 35 : 0);
					entity(helper, POS).care().treat(entity(helper, POS).care().ailment().remedy());
					tick(helper, POS);
				}
				helper.assertValueEqual(helper.getBlockState(POS).getValue(PlantBlock.BLOOM), Bloom.FRUIT, variety + " ripe");
				collect(helper);
				click(helper, player, ItemStack.EMPTY, POS);
				var seeds = collect(helper).stream().filter(s -> s.is(ModItems.SEEDS)).findFirst().orElseThrow();
				helper.assertValueEqual(VarietyItem.variety(seeds), variety, "seeds");
				helper.setBlock(POS, Blocks.AIR);
				helper.setBlock(POS.below(), ModBlocks.POTS.get("clear_cup"));
				click(helper, player, seeds, POS.below());
				helper.assertTrue(helper.getBlockState(POS).getBlock() instanceof PlantBlock born && born.variety().species() == variety.species(), "born from " + variety);
				helper.setBlock(POS, Blocks.AIR);
				helper.setBlock(POS.below(), Blocks.GRASS_BLOCK);
			}
			collect(helper);
		}
		System.out.println("DIAS adulta/flor: " + log);
		player.discard();
		helper.succeed();
	}

	/** Arrancar una planta madura da tambien sus semillas, y del cruce que toca. */
	@GameTest
	public void diggingUpARipePlantKeepsTheSeeds(GameTestHelper helper) {
		floor(helper, Blocks.GRASS_BLOCK);
		var player = player(helper);
		var pos = helper.absolutePos(POS);
		var mother = plant(Variety.PHILODENDRON_VERRUCOSUM);
		var flower = mother.defaultBlockState().setValue(PlantBlock.AGE, 3).setValue(PlantBlock.BLOOM, Bloom.FLOWER);
		helper.setBlock(POS, flower);
		click(helper, player, VarietyItem.of(ModItems.POLLEN, Variety.PHILODENDRON_MELANOCHRYSUM, 1), POS);
		helper.getLevel().setBlock(pos, helper.getBlockState(POS).setValue(PlantBlock.BLOOM, Bloom.FRUIT), Block.UPDATE_ALL);
		player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		player.gameMode.destroyBlock(pos);
		var drops = collect(helper);
		helper.assertValueEqual(count(drops, mother.asItem()), 1, "plants");
		var seeds = drops.stream().filter(s -> s.is(ModItems.SEEDS)).findFirst().orElseThrow();
		helper.assertTrue(VarietyItem.variety(seeds) == Variety.PHILODENDRON_SPLENDID && seeds.getCount() >= 2, "seeds: " + seeds);
		player.discard();
		helper.succeed();
	}

	/** Todas las plantas con todos los males: se le nota, lo que no es su remedio no la cura, y el suyo si. En el suelo, en maceta y trepando. */
	@GameTest(maxTicks = 400)
	public void everyPlantIsCuredOfEverything(GameTestHelper helper) {
		var level = helper.getLevel();
		var player = player(helper);
		int cured = 0;
		for (Variety variety : Variety.values()) {
			for (int where = 0; where < (plant(variety) instanceof ClimbingPlantBlock ? 3 : 2); where++) {
				int height = where == 2 ? 3 : 1;
				for (Ailment ailment : Ailment.values()) {
					for (int y = 5; y >= 0; y--) {
						helper.setBlock(POS.above(y), Blocks.AIR);
						helper.setBlock(POS.north().above(y), Blocks.AIR);
					}
					if (ailment == Ailment.NONE) {
						continue;
					}
					helper.setBlock(POS.below(), where == 1 ? ModBlocks.POTS.get("face_pot") : Blocks.GRASS_BLOCK);
					helper.setBlock(POS.north().below(), Blocks.GRASS_BLOCK);
					for (int y = 0; y < height; y++) {
						if (where == 2) {
							helper.setBlock(POS.north().above(y), ModBlocks.MOSS_POLE);
						}
						var pos = helper.absolutePos(POS.above(y));
						level.setBlock(pos, Block.updateFromNeighbourShapes(plant(variety).defaultBlockState().setValue(PlantBlock.AGE, 3), level, pos), Block.UPDATE_ALL);
					}
					plant(variety).tend(level, helper.absolutePos(POS));
					var care = entity(helper, POS).care();
					String name = ailment + " on " + variety + (where == 1 ? " in a pot" : where == 2 ? " on a pole" : "");
					helper.assertTrue(care.infect(ailment), "not infected: " + name);
					// Tocarla por arriba es tocar la planta entera.
					var touched = POS.above(height - 1);
					for (var wrong : List.of(new ItemStack(ModItems.SOAP), new ItemStack(ModItems.FUNGICIDE))) {
						if (wrong.is(ModItems.SOAP) && ailment.remedy() == Ailment.Remedy.SOAP || wrong.is(ModItems.FUNGICIDE) && ailment.remedy() == Ailment.Remedy.FUNGICIDE) {
							continue;
						}
						click(helper, player, wrong, touched);
						helper.assertValueEqual(wrong.getCount(), 1, "wrong remedy spent: " + name);
						helper.assertValueEqual(care.ailment(), ailment, "cured by the wrong remedy: " + name);
					}
					// Regar tambien le pone el aspecto que le toca.
					plant(variety).water(level, helper.absolutePos(touched));
					for (int y = 0; y < height; y++) {
						helper.assertValueEqual(helper.getBlockState(POS.above(y)).getValue(PlantBlock.LOOK), ailment.look(), "look of " + name);
					}
					var remedy = new ItemStack(switch (ailment.remedy()) {
						case SOAP -> ModItems.SOAP;
						case FUNGICIDE -> ModItems.FUNGICIDE;
						default -> Items.SHEARS;
					});
					click(helper, player, remedy, touched);
					helper.assertValueEqual(care.ailment(), Ailment.NONE, "not cured: " + name);
					helper.assertTrue(remedy.is(Items.SHEARS) ? remedy.getDamageValue() == 1 : player.getMainHandItem().is(Items.GLASS_BOTTLE), "remedy not spent: " + name);
					for (int y = 0; y < height; y++) {
						helper.assertValueEqual(helper.getBlockState(POS.above(y)).getValue(PlantBlock.LOOK), Look.HEALTHY, "look after curing " + name);
						helper.assertValueEqual(helper.getBlockState(POS.above(y)).getValue(PlantBlock.AGE), 3, "it lost leaves curing " + name);
					}
					cured++;
				}
			}
		}
		System.out.println("CURADAS " + cured);
		collect(helper);
		player.discard();
		helper.succeed();
	}

	/** Sed y sol: se le nota, y con agua o con sombra vuelve a estar sana. Tambien al podar se van las hojas quemadas. */
	@GameTest
	public void everyPlantRecoversFromThirstAndSun(GameTestHelper helper) {
		greenhouse(helper);
		var player = player(helper);
		var random = RandomSource.create(5);
		for (Variety variety : Variety.values()) {
			for (Look look : new Look[] {Look.WILTED, Look.BURNT}) {
				for (boolean cut : new boolean[] {false, true}) {
					helper.setBlock(POS, Blocks.AIR);
					helper.setBlock(POS, plant(variety).defaultBlockState().setValue(PlantBlock.AGE, 3));
					plant(variety).tend(helper.getLevel(), helper.absolutePos(POS));
					var care = entity(helper, POS).care();
					var site = new Care.Site(look == Look.BURNT ? Health.SUNBURNT : Health.GOOD, false, true, false);
					for (int i = 0; i < 100 && care.look() != look; i++) {
						if (look == Look.BURNT && care.water() < 40) {
							care.water(40);
						}
						care.treat(care.ailment().remedy());
						care.step(site, variety, random);
					}
					helper.assertValueEqual(care.look(), look, "never " + look + ": " + variety);
					tick(helper, POS);
					if (care.ailment() == Ailment.NONE && care.vigor() > 0) {
						helper.assertValueEqual(helper.getBlockState(POS).getValue(PlantBlock.LOOK), look, "look of " + variety);
					}
					care.treat(care.ailment().remedy());
					if (look == Look.WILTED) {
						click(helper, player, new ItemStack(ModItems.WATERING_CAN), POS);
						helper.assertTrue(helper.getBlockState(POS).getValue(PlantBlock.LOOK) != Look.WILTED, "still limp after watering: " + variety);
					} else if (cut) {
						click(helper, player, new ItemStack(Items.SHEARS), POS);
						helper.assertTrue(helper.getBlockState(POS).getValue(PlantBlock.LOOK) != Look.BURNT, "burnt leaves left after pruning: " + variety);
					}
					for (int i = 0; i < 40; i++) {
						care.water(care.water() < 40 ? 35 : 0);
						care.treat(care.ailment().remedy());
						tick(helper, POS);
					}
					care.treat(care.ailment().remedy());
					helper.assertValueEqual(care.look(), Look.HEALTHY, "it does not recover from " + look + ": " + variety);
				}
			}
		}
		collect(helper);
		player.discard();
		helper.succeed();
	}

	private static List<PotBlock> pots() {
		var pots = new ArrayList<>(ModBlocks.POTS.values());
		pots.add((PotBlock) ModBlocks.POT);
		return pots;
	}

	/** Una planta que se seca se queda en su maceta, a la altura de la tierra, y se puede plantar otra encima. */
	@GameTest
	public void deadPlantsStayInTheirPot(GameTestHelper helper) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var player = player(helper);
		var block = plant(Variety.PILEA_PEPEROMIOIDES);
		for (PotBlock pot : pots()) {
			for (Direction side : new Direction[] {Direction.UP, Direction.NORTH}) {
				helper.setBlock(POS, Blocks.AIR);
				helper.setBlock(POS.below(), pot);
				click(helper, player, new ItemStack(block), POS.below());
				for (int i = 0; i < 400 && helper.getBlockState(POS).is(block); i++) {
					tick(helper, POS);
				}
				helper.assertBlockPresent(ModBlocks.DEAD_PLANT, POS);
				helper.assertValueEqual(helper.getBlockState(POS).getValue(DeadPlantBlock.SUNK), pot.small(), "sunk in " + pot);
				// Algo cambia al lado: sigue ahi.
				helper.setBlock(POS.east(), Blocks.STONE);
				helper.setBlock(POS.east(), Blocks.AIR);
				helper.assertBlockPresent(ModBlocks.DEAD_PLANT, POS);
				click(helper, player, new ItemStack(block), POS.below(), side);
				helper.assertBlockPresent(block, POS);
			}
		}
		helper.setBlock(POS, ModBlocks.DEAD_PLANT);
		level.destroyBlock(pos.below(), true);
		helper.assertBlockPresent(Blocks.AIR, POS);
		player.discard();
		helper.succeed();
	}

	/** Cambiar de cualquier maceta a cualquiera otra no cambia nada de la planta. */
	@GameTest
	public void repottingKeepsEverything(GameTestHelper helper) {
		var player = player(helper);
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		for (Variety variety : new Variety[] {Variety.EPIPREMNUM_AUREUM, Variety.MONSTERA_DELICIOSA_ALBO, Variety.FICUS_LYRATA}) {
			for (PotBlock from : pots()) {
				for (PotBlock to : pots()) {
					for (int age = 0; age <= from.maxAge() && from != to; age++) {
						helper.setBlock(POS, Blocks.AIR);
						helper.setBlock(POS.below(), from);
						click(helper, player, new ItemStack(plant(variety)), POS.below());
						for (int i = 0; i < 40 && helper.getBlockState(POS).getValue(PlantBlock.AGE) < age; i++) {
							plant(variety).grow(helper.getBlockState(POS), level, pos, level.getRandom());
						}
						entity(helper, POS).care().water(11);
						int water = entity(helper, POS).care().water();
						var before = helper.getBlockState(POS);
						int[] leaves = plant(variety).leaves(before, level, pos);
						player.getInventory().clearContent();
						click(helper, player, new ItemStack(Items.IRON_SHOVEL), POS);
						var stack = player.getInventory().getNonEquipmentItems().stream().filter(s -> s.is(ModItems.PLANTED)).findFirst().orElseThrow().copy();
						helper.setBlock(POS.below(), to);
						click(helper, player, stack, POS.below());
						String name = variety + " aged " + age + " from " + from + " to " + to;
						boolean fits = age <= to.maxAge();
						helper.assertValueEqual(stack.getCount(), fits ? 0 : 1, "plants left: " + name);
						if (!fits) {
							helper.assertBlockPresent(Blocks.AIR, POS);
							continue;
						}
						var now = helper.getBlockState(POS);
						helper.assertValueEqual(now.getValue(PlantBlock.AGE), age, "age: " + name);
						helper.assertValueEqual(now.getValue(PlantBlock.SUNK), to.small(), "sunk: " + name);
						helper.assertValueEqual(entity(helper, POS).care().water(), water, "water: " + name);
						helper.assertTrue(Arrays.equals(leaves, plant(variety).leaves(now, level, pos)), "leaves: " + name);
					}
				}
			}
		}
		player.discard();
		helper.succeed();
	}

	/** Polvo de hueso a mano: llega a adulta, no se gasta en balde y en un vasito se para. */
	@GameTest
	public void boneMealByHand(GameTestHelper helper) {
		var player = player(helper);
		for (Variety variety : Variety.values()) {
			for (Block below : new Block[] {Blocks.GRASS_BLOCK, ModBlocks.POTS.get("clear_cup")}) {
				helper.setBlock(POS, Blocks.AIR);
				helper.setBlock(POS.below(), below);
				click(helper, player, new ItemStack(plant(variety)), POS.below());
				for (int i = 0; i < 200; i++) {
					if (!plant(variety).hasChlorophyll(helper.getBlockState(POS))) {
						click(helper, player, new ItemStack(Items.SHEARS), POS);
					}
					click(helper, player, new ItemStack(Items.BONE_MEAL), POS);
				}
				int most = below instanceof PotBlock ? 2 : 3;
				helper.assertValueEqual(helper.getBlockState(POS).getValue(PlantBlock.AGE), most, "age of " + variety + " on " + below);
				var more = new ItemStack(Items.BONE_MEAL, 5);
				click(helper, player, more, POS);
				helper.assertValueEqual(more.getCount(), 5, "bone meal wasted on " + variety);
			}
		}
		collect(helper);
		player.discard();
		helper.succeed();
	}

	/** Cada una echa los hijuelos que le tocan y ni uno mas; en maceta pequena, ninguno. */
	@GameTest
	public void runnersOfEveryPlant(GameTestHelper helper) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		for (Variety variety : Variety.values()) {
			for (boolean potted : new boolean[] {false, true}) {
				for (int x = 0; x < 7; x++) {
					for (int z = 0; z < 7; z++) {
						helper.setBlock(new BlockPos(x, 2, z), Blocks.AIR);
					}
				}
				floor(helper, Blocks.GRASS_BLOCK);
				if (potted) {
					helper.setBlock(POS.below(), ModBlocks.POTS.get("white_pot"));
				}
				level.setBlock(pos, Block.updateFromNeighbourShapes(plant(variety).defaultBlockState().setValue(PlantBlock.AGE, 3), level, pos), Block.UPDATE_ALL);
				for (int i = 0; i < 150; i++) {
					plant(variety).grow(level.getBlockState(pos), level, pos, level.getRandom());
				}
				int young = -1;
				for (BlockPos near : BlockPos.betweenClosed(pos.offset(-3, -1, -3), pos.offset(3, 1, 3))) {
					young += level.getBlockState(near).is(plant(variety)) ? 1 : 0;
				}
				// Desde una sola planta solo se llega a los cuatro lados.
				helper.assertValueEqual(young, potted ? 0 : Math.min(4, variety.runners()), "runners of " + variety + (potted ? " in a pot" : ""));
			}
		}
		helper.succeed();
	}

	/** En la nieve se hiela al raso, pero no bajo techo, tampoco si es de cristal. */
	@GameTest
	public void glassRoofsKeepTheFrostOut(GameTestHelper helper) {
		floor(helper, Blocks.GRASS_BLOCK);
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var server = level.getServer();
		var source = server.createCommandSourceStack().withLevel(level);
		// Los bordes de un bioma son irregulares: con un cubo pequeno alrededor basta.
		String at = "%d %d %d %d %d %d".formatted(pos.getX() - 8, pos.getY() - 4, pos.getZ() - 8, pos.getX() + 8, pos.getY() + 8, pos.getZ() + 8);
		var old = level.getBiome(pos).unwrapKey().orElseThrow().identifier();
		server.getCommands().performPrefixedCommand(source, "fillbiome " + at + " minecraft:snowy_plains");
		// La sala de pruebas tiene techo: se abre encima de la planta y luego se cierra.
		var lid = new BlockPos(pos.getX(), level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) - 1, pos.getZ());
		var ceiling = level.getBlockState(lid);
		level.setBlock(lid, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		settleLight(level, pos);
		boolean open = Health.freezing(level, pos);
		helper.setBlock(POS.above(3), Blocks.GLASS);
		settleLight(level, pos);
		boolean glass = Health.freezing(level, pos);
		server.getCommands().performPrefixedCommand(source, "fillbiome " + at + " " + old);
		level.setBlock(lid, ceiling, Block.UPDATE_ALL);
		helper.assertTrue(open, "no frost in the open");
		helper.assertTrue(!glass, "frost under glass");
		helper.succeed();
	}

	/** Un jardin donde un jugador usa de todo en cualquier sitio mientras pasa el tiempo. Tras cada cosa, todo tiene que cuadrar. */
	@GameTest(maxTicks = 600)
	public void aGardenWhereEverythingHappens(GameTestHelper helper) {
		greenhouse(helper);
		var level = helper.getLevel();
		var player = player(helper);
		var random = RandomSource.create(20261224);
		Block[] grounds = {Blocks.GRASS_BLOCK, Blocks.DIRT, ModBlocks.POT, ModBlocks.POTS.get("clear_cup"), ModBlocks.POTS.get("face_pot"), ModBlocks.POTS.get("stand_pot"), Blocks.STONE, Blocks.FARMLAND};
		int[] seen = new int[Look.values().length];
		int dead = 0;
		for (int i = 0; i < 40000; i++) {
			var at = new BlockPos(1 + random.nextInt(5), 2 + (random.nextInt(4) == 0 ? random.nextInt(3) : 0), 1 + random.nextInt(5));
			var here = helper.getBlockState(at);
			String what;
			int does = random.nextInt(100);
			if (does < 45) {
				tick(helper, at);
				what = "time at " + at;
			} else if (does < 48) {
				var ground = grounds[random.nextInt(grounds.length)];
				// Con una planta encima no se puede: para eso esta trasplantar.
				if (!(helper.getBlockState(new BlockPos(at.getX(), 2, at.getZ())).getBlock() instanceof PlantBlock)) {
					helper.setBlock(new BlockPos(at.getX(), 1, at.getZ()), ground);
				}
				what = "ground " + ground + " at " + at;
			} else if (does < 51) {
				level.destroyBlock(helper.absolutePos(at), true);
				what = "breaking " + here;
			} else if (does < 53 && here.getBlock() instanceof PlantBlock block) {
				var base = block.base(level, helper.absolutePos(at));
				((PlantBlockEntity) level.getBlockEntity(base)).care().infect(Ailment.values()[random.nextInt(Ailment.values().length)]);
				// Se nota la siguiente vez que pasa el tiempo.
				level.getBlockState(base).randomTick(level, base, level.getRandom());
				what = "illness";
			} else {
				var variety = Variety.values()[random.nextInt(Variety.values().length)];
				ItemStack[] stacks = {new ItemStack(plant(variety)), new ItemStack(plant(variety)), VarietyItem.of(ModItems.SEEDS, variety, 1), VarietyItem.of(ModItems.POLLEN, variety, 1), new ItemStack(Items.SHEARS), new ItemStack(Items.BRUSH),
						new ItemStack(ModItems.WATERING_CAN), new ItemStack(ModItems.WATERING_CAN), PotionContents.createItemStack(Items.POTION, Potions.WATER), new ItemStack(ModItems.SOAP), new ItemStack(ModItems.FUNGICIDE), new ItemStack(Items.BONE_MEAL), new ItemStack(Items.BONE_MEAL), new ItemStack(Items.BONE_MEAL),
						new ItemStack(ModBlocks.MOSS_POLE), new ItemStack(ModBlocks.MOSS_POLE), new ItemStack(ModBlocks.POT), new ItemStack(ModBlocks.POTS.get("clear_cup")), new ItemStack(ModBlocks.POTS.get("tile_pot")), new ItemStack(ModItems.METER), ItemStack.EMPTY};
				var stack = stacks[random.nextInt(stacks.length)];
				what = "using " + stack + " on " + here + " at " + at;
				click(helper, player, stack, random.nextInt(3) == 0 ? at.below() : at, Direction.values()[random.nextInt(6)]);
				player.closeContainer();
				player.getInventory().clearContent();
			}
			if (i % 50 == 0) {
				collect(helper);
			}
			for (int x = 0; x < 7; x++) {
				for (int z = 0; z < 7; z++) {
					for (int y = 1; y < 8; y++) {
						var look = new BlockPos(x, y, z);
						var state = helper.getBlockState(look);
						dead += state.is(ModBlocks.DEAD_PLANT) || state.is(Blocks.DEAD_BUSH) ? 1 : 0;
						if (state.getBlock() instanceof PlantBlock) {
							seen[state.getValue(PlantBlock.LOOK).ordinal()]++;
							String wrong = wrong(helper, look, state);
							helper.assertTrue(wrong == null, "step " + i + ", after " + what + ": " + state + " at " + look + " " + wrong);
						}
					}
				}
			}
		}
		System.out.println("JARDIN aspectos vistos: " + Arrays.toString(seen) + ", secas " + dead);
		helper.assertTrue(Arrays.stream(seen).allMatch(n -> n > 0) && dead > 0, "not everything happened: " + Arrays.toString(seen) + " " + dead);
		collect(helper);
		player.discard();
		helper.succeed();
	}

	/** Lo que no cuadra en una planta, o null. */
	private static String wrong(GameTestHelper helper, BlockPos at, BlockState state) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(at);
		var block = (PlantBlock) state.getBlock();
		var below = level.getBlockState(pos.below());
		int age = state.getValue(PlantBlock.AGE);
		if (!(level.getBlockEntity(pos) instanceof PlantBlockEntity)) {
			return "has no data";
		}
		if (!state.canSurvive(level, pos)) {
			return "floats over " + below;
		}
		if (state.getValue(PlantBlock.SUNK) != (below.getBlock() instanceof PotBlock pot && pot.small())) {
			return "is at the wrong height over " + below;
		}
		if (below.getBlock() instanceof PotBlock pot && age > pot.maxAge()) {
			return "is too big for " + below;
		}
		if (state.getValue(PlantBlock.BLOOM) != Bloom.NONE && (age < PlantBlock.ADULT || !block.variety().flowers())) {
			return "blooms too soon";
		}
		int leaves = block.leaves(state, level, pos).length;
		if (leaves < Leaves.least(age, block.isHeld(state)) || leaves > Leaves.most(age, block.isHeld(state))) {
			return "has " + leaves + " leaves";
		}
		if (state.hasProperty(ClimbingPlantBlock.SUPPORT) && !state.getValue(PlantBlock.SUNK) && state.getValue(ClimbingPlantBlock.SUPPORT) != Support.find(level, pos, state.getValue(ClimbingPlantBlock.SUPPORT))) {
			return "holds on to nothing";
		}
		var base = (PlantBlockEntity) level.getBlockEntity(block.base(level, pos));
		if (base.care().tended() && base.care().look() != state.getValue(PlantBlock.LOOK)) {
			return "should look " + base.care().look();
		}
		return null;
	}

	/** La regadera se llena en agua quieta y no en seco. */
	@GameTest
	public void fillingTheCan(GameTestHelper helper) {
		floor(helper, Blocks.STONE);
		var player = player(helper);
		var can = new ItemStack(ModItems.WATERING_CAN);
		can.setDamageValue(WateringCanItem.USES);
		player.setItemInHand(InteractionHand.MAIN_HAND, can);
		var stand = Vec3.atBottomCenterOf(helper.absolutePos(POS));
		player.snapTo(stand.x, stand.y, stand.z, 0, 90);
		player.gameMode.useItem(player, helper.getLevel(), can, InteractionHand.MAIN_HAND);
		helper.assertValueEqual(can.getDamageValue(), WateringCanItem.USES, "filled from stone");
		helper.setBlock(POS.below(), Blocks.WATER);
		player.gameMode.useItem(player, helper.getLevel(), can, InteractionHand.MAIN_HAND);
		helper.assertValueEqual(player.getMainHandItem().getDamageValue(), 0, "filled from water");
		player.discard();
		helper.succeed();
	}
}
