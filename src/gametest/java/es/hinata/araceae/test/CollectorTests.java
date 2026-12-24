package es.hinata.araceae.test;

import es.hinata.araceae.item.Album;
import es.hinata.araceae.plant.Ailment;
import es.hinata.araceae.plant.Care;
import es.hinata.araceae.plant.DripTankBlock;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.PlantBlockEntity;
import es.hinata.araceae.plant.Variety;
import es.hinata.araceae.registry.ModBlocks;
import es.hinata.araceae.registry.ModItems;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** El album y el deposito de riego. */
public final class CollectorTests {
	private static final BlockPos TANK = new BlockPos(3, 2, 3);
	private static final BlockPos PLANT = new BlockPos(5, 2, 3);

	private static Care care(GameTestHelper helper, BlockPos at) {
		return ((PlantBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(at))).care();
	}

	private static void plant(GameTestHelper helper, BlockPos at, Variety variety, int age, boolean tended) {
		var block = ModBlocks.PLANTS.get(variety);
		helper.setBlock(at, Blocks.AIR);
		helper.setBlock(at.below(), ModBlocks.POT);
		helper.setBlock(at, block.defaultBlockState().setValue(PlantBlock.AGE, age));
		if (tended) {
			block.tend(helper.getLevel(), helper.absolutePos(at));
		}
	}

	private static void tick(GameTestHelper helper, BlockPos at) {
		var pos = helper.absolutePos(at);
		helper.getLevel().getBlockState(pos).randomTick(helper.getLevel(), pos, helper.getLevel().getRandom());
	}

	private static void tank(GameTestHelper helper, int water) {
		helper.setBlock(TANK, ModBlocks.DRIP_TANK.defaultBlockState().setValue(DripTankBlock.WATER, water));
	}

	private static int left(GameTestHelper helper) {
		return helper.getBlockState(TANK).getValue(DripTankBlock.WATER);
	}

	private static ServerPlayer player(GameTestHelper helper) {
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		var at = Vec3.atBottomCenterOf(helper.absolutePos(TANK.south(2)));
		player.snapTo(at.x, at.y, at.z);
		return player;
	}

	private static void click(GameTestHelper helper, ServerPlayer player, ItemStack stack, BlockPos at) {
		var pos = helper.absolutePos(at);
		player.setItemInHand(InteractionHand.MAIN_HAND, stack);
		player.gameMode.useItemOn(player, helper.getLevel(), stack, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
	}

	/** Treinta dias con el deposito siempre con agua: ninguna planta pasa sed ni se encharca. */
	@GameTest(maxTicks = 400)
	public void theTankKeepsEveryPlantWatered(GameTestHelper helper) {
		helper.setBlock(PLANT.above(3), Blocks.GLOWSTONE);
		GardenTests.settleLight(helper.getLevel(), helper.absolutePos(PLANT));
		for (Variety variety : Variety.values()) {
			plant(helper, PLANT, variety, 1, true);
			int used = 0;
			for (int i = 0; i < 18 * 30; i++) {
				tank(helper, 4);
				tick(helper, PLANT);
				helper.assertBlockPresent(ModBlocks.PLANTS.get(variety), PLANT);
				var care = care(helper, PLANT);
				helper.assertTrue(care.water() >= Care.DRY && care.water() <= Care.SOGGY, variety + " with water " + care.water());
				used += 4 - left(helper);
				// Aqui solo se mira el agua.
				care.treat(care.ailment().remedy());
				if (!ModBlocks.PLANTS.get(variety).hasChlorophyll(helper.getBlockState(PLANT))) {
					helper.setBlock(PLANT, ModBlocks.PLANTS.get(variety).defaultBlockState());
					ModBlocks.PLANTS.get(variety).tend(helper.getLevel(), helper.absolutePos(PLANT));
				}
			}
			helper.assertTrue(used >= 10, variety + " drank only " + used);
			helper.setBlock(PLANT, Blocks.AIR);
		}
		helper.succeed();
	}

	/** Un deposito vacio, lejano o con plantas silvestres no riega; uno con un riego riega una vez. */
	@GameTest
	public void theTankHasLimits(GameTestHelper helper) {
		plant(helper, PLANT, Variety.EPIPREMNUM_AUREUM, 1, true);
		tank(helper, 1);
		int waterings = 0;
		for (int i = 0; i < 200 && care(helper, PLANT).water() > 5; i++) {
			int before = care(helper, PLANT).water();
			tick(helper, PLANT);
			waterings += care(helper, PLANT).water() > before ? 1 : 0;
		}
		helper.assertValueEqual(waterings, 1, "waterings of a tank with one");
		helper.assertValueEqual(left(helper), 0, "left");

		var far = TANK.east(DripTankBlock.RANGE + 1);
		plant(helper, far, Variety.EPIPREMNUM_AUREUM, 1, true);
		plant(helper, TANK.west(2), Variety.EPIPREMNUM_AUREUM, 1, false);
		helper.setBlock(PLANT, Blocks.AIR);
		tank(helper, 5);
		for (int i = 0; i < 60; i++) {
			if (helper.getBlockState(far).getBlock() instanceof PlantBlock) {
				tick(helper, far);
			}
			tick(helper, TANK.west(2));
		}
		helper.assertValueEqual(left(helper), 5, "left with nobody to water");
		helper.succeed();
	}

	/** Cuatro cubos lo llenan, el quinto no se gasta, la lluvia suma, el comparador lo cuenta y al romperlo se recupera. */
	@GameTest
	public void fillingTheTank(GameTestHelper helper) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(TANK);
		var player = player(helper);
		tank(helper, 0);
		helper.assertValueEqual(helper.getBlockState(TANK).getAnalogOutputSignal(level, pos, Direction.NORTH), 0, "signal when empty");
		for (int i = 1; i <= 4; i++) {
			click(helper, player, new ItemStack(Items.WATER_BUCKET), TANK);
			helper.assertValueEqual(left(helper), i * DripTankBlock.BUCKET, "after bucket " + i);
			helper.assertTrue(player.getMainHandItem().is(Items.BUCKET), "bucket not emptied");
		}
		click(helper, player, new ItemStack(Items.WATER_BUCKET), TANK);
		helper.assertTrue(player.getMainHandItem().is(Items.WATER_BUCKET), "a full tank took a bucket");
		helper.assertTrue(helper.getBlockState(TANK.above()).isAir(), "the bucket was poured on the floor");
		helper.assertValueEqual(helper.getBlockState(TANK).getAnalogOutputSignal(level, pos, Direction.NORTH), 15, "signal when full");
		tank(helper, 30);
		helper.getBlockState(TANK).getBlock().handlePrecipitation(helper.getBlockState(TANK), level, pos, Biome.Precipitation.SNOW);
		helper.assertValueEqual(left(helper), 30, "with snow");
		helper.getBlockState(TANK).getBlock().handlePrecipitation(helper.getBlockState(TANK), level, pos, Biome.Precipitation.RAIN);
		helper.assertValueEqual(left(helper), DripTankBlock.CAPACITY, "with rain");
		level.destroyBlock(pos, true);
		helper.assertItemEntityPresent(ModItems.DRIP_TANK, TANK, 2);
		player.discard();
		helper.succeed();
	}

	/** Solo entran las cultivadas, adultas y sanas, una vez cada una; tambien pulsando la maceta. Caben las setenta. */
	@GameTest
	public void theAlbumTakesEveryPlant(GameTestHelper helper) {
		var player = player(helper);
		var album = new ItemStack(ModItems.ALBUM);
		for (Variety variety : Variety.values()) {
			int before = Album.of(player).size();
			plant(helper, PLANT, variety, PlantBlock.ADULT, false);
			click(helper, player, album, PLANT);
			helper.assertValueEqual(Album.of(player).size(), before, variety + " wild");
			plant(helper, PLANT, variety, PlantBlock.ADULT - 1, true);
			click(helper, player, album, PLANT);
			helper.assertValueEqual(Album.of(player).size(), before, variety + " young");
			plant(helper, PLANT, variety, PlantBlock.ADULT, true);
			care(helper, PLANT).infect(Ailment.THRIPS);
			click(helper, player, album, PLANT);
			helper.assertValueEqual(Album.of(player).size(), before, variety + " sick");
			care(helper, PLANT).treat(Ailment.Remedy.SOAP);
			click(helper, player, album, before % 2 == 0 ? PLANT : PLANT.below());
			helper.assertTrue(Album.of(player).containsKey(variety), variety + " missing");
			click(helper, player, album, PLANT);
			helper.assertValueEqual(Album.of(player).size(), before + 1, variety + " twice");
			helper.assertBlockPresent(ModBlocks.PLANTS.get(variety), PLANT);
		}
		helper.assertValueEqual(Album.of(player).size(), Variety.values().length, "complete");
		helper.assertTrue(player.getMainHandItem().is(ModItems.ALBUM), "the album was used up");
		player.discard();
		helper.succeed();
	}

	/** Las fotos siguen al salir y entrar y al morir, y cada jugador tiene las suyas. */
	@GameTest
	public void theAlbumIsKept(GameTestHelper helper) {
		var player = player(helper);
		Album.add(player, Variety.FICUS_LYRATA, 3);
		Album.add(player, Variety.MONSTERA_DELICIOSA_ALBO, 12);
		var saved = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
		player.saveWithoutId(saved);
		var back = player(helper);
		helper.assertTrue(Album.of(back).isEmpty(), "shared between players");
		back.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), saved.buildResult()));
		helper.assertValueEqual(Album.of(back), Album.of(player), "after loading");
		var reborn = helper.getLevel().getServer().getPlayerList().respawn(player, false, Entity.RemovalReason.KILLED);
		helper.assertValueEqual(Album.of(reborn), Album.of(player), "after dying");
		helper.assertValueEqual(Album.of(reborn).get(Variety.MONSTERA_DELICIOSA_ALBO), 12, "day");
		back.discard();
		reborn.discard();
		helper.succeed();
	}
}
