package es.hinata.araceae.test;

import es.hinata.araceae.item.WateringCanItem;
import es.hinata.araceae.menu.MeterMenu;
import es.hinata.araceae.plant.Ailment;
import es.hinata.araceae.plant.Care;
import es.hinata.araceae.plant.ClimbingPlantBlock;
import es.hinata.araceae.plant.Condition;
import es.hinata.araceae.plant.CupBlock;
import es.hinata.araceae.plant.Health;
import es.hinata.araceae.plant.Leaves;
import es.hinata.araceae.plant.Look;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.PlantBlockEntity;
import es.hinata.araceae.plant.Planted;
import es.hinata.araceae.plant.PotBlock;
import es.hinata.araceae.plant.Support;
import es.hinata.araceae.plant.Variety;
import es.hinata.araceae.registry.ModBlocks;
import es.hinata.araceae.registry.ModItems;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Riego, luz y enfermedades. */
public final class CareTests {
	private static final BlockPos POS = new BlockPos(3, 2, 3);
	private static final Care.Site GOOD = new Care.Site(Health.GOOD, false, true, false);
	private static final Care.Site SUN = new Care.Site(Health.SUNBURNT, false, true, false);

	private static BlockState state(Variety variety, int age) {
		return ModBlocks.PLANTS.get(variety).defaultBlockState().setValue(PlantBlock.AGE, age);
	}

	private static Care care(GameTestHelper helper, BlockPos pos) {
		return ((PlantBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(pos))).care();
	}

	private static void plant(GameTestHelper helper, BlockPos pos, BlockState state, boolean tended) {
		helper.setBlock(pos.below(), Blocks.GRASS_BLOCK);
		helper.setBlock(pos, state);
		if (tended) {
			((PlantBlock) state.getBlock()).tend(helper.getLevel(), helper.absolutePos(pos));
		}
	}

	private static int leaves(GameTestHelper helper) {
		var state = helper.getBlockState(POS);
		return ((PlantBlock) state.getBlock()).leaves(state, helper.getLevel(), helper.absolutePos(POS)).length;
	}

	private static void tick(GameTestHelper helper, BlockPos pos, int times) {
		ServerLevel level = helper.getLevel();
		for (int i = 0; i < times; i++) {
			level.getBlockState(helper.absolutePos(pos)).randomTick(level, helper.absolutePos(pos), level.getRandom());
		}
	}

	private static void use(GameTestHelper helper, ServerPlayer player, ItemStack stack) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		player.setItemInHand(InteractionHand.MAIN_HAND, stack);
		level.getBlockState(pos).useItemOn(stack, level, player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
	}

	/** Sin regar. Las plagas se le quitan, porque taparian lo mustio y aqui se mira la sed. */
	@GameTest
	public void neglectKillsLeafByLeaf(GameTestHelper helper) {
		for (int plant = 0; plant < 25; plant++) {
			plant(helper, POS, state(Variety.MONSTERA_ADANSONII, 3), true);
			boolean wilted = false;
			int ticks = 0;
			int leaves = 0;
			int grown = 0;
			while (!helper.getBlockState(POS).is(Blocks.DEAD_BUSH) && ticks < 400) {
				int before = leaves(helper);
				wilted |= helper.getBlockState(POS).getValue(PlantBlock.LOOK) == Look.WILTED;
				care(helper, POS).treat(care(helper, POS).ailment().remedy());
				tick(helper, POS, 1);
				ticks++;
				var now = helper.getBlockState(POS);
				int left = now.is(Blocks.DEAD_BUSH) ? 0 : leaves(helper);
				helper.assertTrue(before - left <= 1, "it lost " + (before - left) + " leaves at once");
				leaves += Math.max(0, before - left);
				grown += Math.max(0, left - before);
			}
			helper.assertBlockPresent(Blocks.DEAD_BUSH, POS);
			helper.assertTrue(leaves == Leaves.least(PlantBlock.ADULT, false) + grown, "leaves lost one by one: " + leaves);
			helper.assertTrue(wilted, "it never looked thirsty");
			helper.assertTrue(ticks > 18, "it died in less than a day: " + ticks);
			helper.setBlock(POS, Blocks.AIR);
		}
		helper.succeed();
	}

	@GameTest
	public void wildPlantsNeedNoCare(GameTestHelper helper) {
		plant(helper, POS, state(Variety.MONSTERA_ADANSONII, 3), false);
		tick(helper, POS, 400);
		helper.assertBlockPresent(ModBlocks.PLANTS.get(Variety.MONSTERA_ADANSONII), POS);
		helper.assertValueEqual(helper.getBlockState(POS).getValue(PlantBlock.LOOK), Look.HEALTHY, "look");
		helper.succeed();
	}

	/** Regando cuando toca, cien dias sin perder una hoja; lo unico que llega es algun trip suelto. */
	@GameTest
	public void goodCareIsEnough(GameTestHelper helper) {
		for (Variety variety : Variety.values()) {
			var care = new Care();
			var random = RandomSource.create(7);
			int visits = 0;
			int pests = 0;
			for (int i = 0; i < 1800; i++) {
				if (care.water() < 35) {
					care.water(35);
					visits++;
				}
				if (care.treat(Ailment.Remedy.SOAP)) {
					pests++;
				}
				helper.assertTrue(care.step(GOOD, variety, random), variety + " lost a leaf");
			}
			helper.assertTrue(care.vigor() > 80 && visits < 180 && pests < 15, variety + ": vigour " + care.vigor() + ", watered " + visits + ", pests " + pests);
		}
		helper.succeed();
	}

	@GameTest
	public void tooMuchWaterRotsTheRoots(GameTestHelper helper) {
		int[] rotten = new int[2];
		for (int pot = 0; pot < 2; pot++) {
			for (int i = 0; i < 300; i++) {
				var care = new Care();
				var random = RandomSource.create(i);
				care.water(100);
				helper.assertTrue(!care.thrives(), "grows waterlogged");
				for (int j = 0; j < 20; j++) {
					care.step(new Care.Site(Health.GOOD, false, true, pot == 1), Variety.MONSTERA_DELICIOSA, random);
				}
				rotten[pot] += care.ailment() == Ailment.ROOT_ROT ? 1 : 0;
			}
		}
		helper.assertTrue(rotten[0] > 230 && rotten[1] > 60 && rotten[1] < 200, "rotten in soil " + rotten[0] + ", in a planter " + rotten[1]);
		helper.succeed();
	}

	@GameTest
	public void sunBurnsVariegatedFaster(GameTestHelper helper) {
		var pink = new Care();
		var green = new Care();
		for (int i = 0; i < 5; i++) {
			pink.step(SUN, Variety.PHILODENDRON_PINK_PRINCESS, RandomSource.create(3));
			green.step(SUN, Variety.PHILODENDRON_ERUBESCENS, RandomSource.create(3));
		}
		helper.assertValueEqual(pink.look(), Look.BURNT, "look");
		helper.assertTrue(pink.vigor() < green.vigor() && green.vigor() < 80, "vigour " + pink.vigor() + " and " + green.vigor());
		// De noche no quema.
		var night = new Care();
		night.step(new Care.Site(Health.SUNBURNT, false, false, false), Variety.PHILODENDRON_PINK_PRINCESS, RandomSource.create(3));
		helper.assertValueEqual(night.look(), Look.HEALTHY, "look at night");
		// A la sombra se recupera.
		pink.water(40);
		for (int i = 0; i < 20; i++) {
			pink.step(GOOD, Variety.PHILODENDRON_PINK_PRINCESS, RandomSource.create(3));
		}
		helper.assertValueEqual(pink.look(), Look.HEALTHY, "look after some shade");
		helper.succeed();
	}

	@GameTest
	public void everyAilmentHasItsRemedy(GameTestHelper helper) {
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		for (Ailment ailment : Ailment.values()) {
			if (ailment == Ailment.NONE) {
				continue;
			}
			plant(helper, POS, state(Variety.ANTHURIUM_CLARINERVIUM, 0), true);
			var care = care(helper, POS);
			care.infect(ailment);
			var soap = new ItemStack(ModItems.SOAP);
			var fungicide = new ItemStack(ModItems.FUNGICIDE);
			var wrong = ailment.remedy() == Ailment.Remedy.SOAP ? fungicide : soap;
			use(helper, player, wrong);
			helper.assertValueEqual(care.ailment(), ailment, "after the wrong remedy");
			helper.assertValueEqual(wrong.getCount(), 1, "wrong remedy spent");
			tick(helper, POS, 1);
			// La arana puede irse sola; el aspecto se mira en las demas.
			if (care.ailment() == ailment) {
				helper.assertValueEqual(helper.getBlockState(POS).getValue(PlantBlock.LOOK), ailment.look(), "look of " + ailment);
			}
			switch (ailment.remedy()) {
				case SOAP -> use(helper, player, soap);
				case FUNGICIDE -> use(helper, player, fungicide);
				default -> use(helper, player, new ItemStack(Items.SHEARS));
			}
			helper.assertValueEqual(care.ailment(), Ailment.NONE, "after treating " + ailment);
			if (ailment.remedy() != Ailment.Remedy.SHEARS) {
				helper.assertTrue(player.getMainHandItem().is(Items.GLASS_BOTTLE), "bottle back");
			}
			helper.assertTrue(!care.infect(ailment), "no protection after treating");
			helper.setBlock(POS, Blocks.AIR);
		}
		player.discard();
		helper.succeed();
	}

	@GameTest
	public void wateringByHand(GameTestHelper helper) {
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		plant(helper, POS, state(Variety.ANTHURIUM_CLARINERVIUM, 1), true);
		int before = care(helper, POS).water();
		var can = new ItemStack(ModItems.WATERING_CAN);
		use(helper, player, can);
		helper.assertValueEqual(care(helper, POS).water(), before + 35, "water from the can");
		helper.assertValueEqual(can.getDamageValue(), 1, "can used");
		use(helper, player, PotionContents.createItemStack(Items.POTION, Potions.WATER));
		helper.assertValueEqual(care(helper, POS).water(), before + 70, "water from a bottle");
		helper.assertTrue(player.getMainHandItem().is(Items.GLASS_BOTTLE), "bottle back");
		can.setDamageValue(WateringCanItem.USES);
		use(helper, player, can);
		helper.assertValueEqual(care(helper, POS).water(), before + 70, "an empty can waters");
		// Rellenar mirando a un charco.
		helper.setBlock(new BlockPos(1, 1, 1), Blocks.WATER);
		var pond = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(1, 2, 1)));
		player.snapTo(pond.x, pond.y, pond.z, 0, 90);
		ModItems.WATERING_CAN.use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
		helper.assertValueEqual(can.getDamageValue(), 0, "can refilled");
		player.discard();
		helper.succeed();
	}

	@GameTest
	public void pestsSpreadToNeighbours(GameTestHelper helper) {
		var other = POS.east(2);
		var wild = POS.west(2);
		plant(helper, POS, state(Variety.ANTHURIUM_CLARINERVIUM, 3), true);
		plant(helper, other, state(Variety.ALOCASIA_REGINULA, 3), true);
		plant(helper, wild, state(Variety.ALOCASIA_REGINULA, 3), false);
		for (int i = 0; i < 600 && care(helper, other).ailment() == Ailment.NONE; i++) {
			if (i % 5 == 0) {
				// Siempre viva y con trips.
				helper.setBlock(POS, Blocks.AIR);
				plant(helper, POS, state(Variety.ANTHURIUM_CLARINERVIUM, 3), true);
				care(helper, POS).infect(Ailment.THRIPS);
			}
			tick(helper, POS, 1);
		}
		helper.assertValueEqual(care(helper, other).ailment(), Ailment.THRIPS, "neighbour");
		helper.assertValueEqual(helper.getBlockState(other).getValue(PlantBlock.LOOK), Look.INFESTED, "look of the neighbour");
		helper.assertValueEqual(care(helper, wild).ailment(), Ailment.NONE, "wild neighbour");
		helper.succeed();
	}

	/** Una trepadora entera es una planta: se riega por cualquier tramo y se seca de arriba abajo. */
	@GameTest
	public void climbersShareTheirRoots(GameTestHelper helper) {
		var level = helper.getLevel();
		var block = ModBlocks.PLANTS.get(Variety.MONSTERA_DELICIOSA);
		for (int y = 0; y < 3; y++) {
			helper.setBlock(POS.north().above(y), ModBlocks.MOSS_POLE);
		}
		var climbing = state(Variety.MONSTERA_DELICIOSA, 3).setValue(ClimbingPlantBlock.SUPPORT, Support.NORTH);
		plant(helper, POS, climbing, true);
		helper.setBlock(POS.above(), climbing);
		helper.setBlock(POS.above(2), climbing);
		block.water(level, helper.absolutePos(POS.above(2)));
		helper.assertValueEqual(care(helper, POS).water(), 85, "water at the roots");
		care(helper, POS).infect(Ailment.ROOT_ROT);
		tick(helper, POS, 1);
		helper.assertValueEqual(helper.getBlockState(POS.above(2)).getValue(PlantBlock.LOOK), Look.YELLOW, "look at the top");
		for (int i = 0; i < 100 && helper.getBlockState(POS.above(2)).is(block); i++) {
			tick(helper, POS, 1);
		}
		helper.assertBlockPresent(Blocks.AIR, POS.above(2));
		helper.assertBlockPresent(block, POS.above());
		helper.assertValueEqual(helper.getBlockState(POS).getValue(PlantBlock.AGE), 3, "age at the bottom");
		helper.succeed();
	}

	@GameTest
	public void careIsSaved(GameTestHelper helper) {
		plant(helper, POS, state(Variety.ALOCASIA_REGINULA, 2), true);
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		care(helper, POS).water(13);
		care(helper, POS).infect(Ailment.MEALYBUGS);
		var saved = level.getBlockEntity(pos).saveWithFullMetadata(level.registryAccess());
		var loaded = ((PlantBlockEntity) BlockEntity.loadStatic(pos, level.getBlockState(pos), saved, level.registryAccess())).care();
		helper.assertTrue(loaded.tended() && loaded.water() == 63 && loaded.vigor() == 80 && loaded.ailment() == Ailment.MEALYBUGS, "care after loading");
		helper.succeed();
	}

	private static PotBlock pot(String name) {
		return ModBlocks.POTS.get(name);
	}

	@GameTest
	public void everyPotHoldsAPlantAndDropsItself(GameTestHelper helper) {
		var level = helper.getLevel();
		var below = helper.absolutePos(POS.below());
		ModBlocks.POTS.forEach((name, pot) -> {
			helper.setBlock(POS.below(), pot);
			helper.setBlock(POS, state(Variety.EPIPREMNUM_AUREUM, 1));
			// setBlock no ajusta el estado; un cambio al lado, si.
			level.setBlock(helper.absolutePos(POS), Block.updateFromNeighbourShapes(helper.getBlockState(POS), level, helper.absolutePos(POS)), Block.UPDATE_ALL);
			helper.assertBlockPresent(ModBlocks.PLANTS.get(Variety.EPIPREMNUM_AUREUM), POS);
			helper.assertValueEqual(helper.getBlockState(POS).getValue(PlantBlock.SUNK), pot.small(), "sunk in " + name);
			helper.assertTrue(Block.getDrops(level.getBlockState(below), level, below, null, null, ItemStack.EMPTY).stream().anyMatch(s -> s.is(pot.asItem())), "drop of " + name);
			helper.setBlock(POS, Blocks.AIR);
		});
		helper.succeed();
	}

	/** Del vasito a una maceta: no pierde edad ni cuidados, y devuelve el vasito. */
	@GameTest
	public void cuttingsOutgrowTheirCup(GameTestHelper helper) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var block = ModBlocks.PLANTS.get(Variety.ANTHURIUM_CLARINERVIUM);
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		helper.setBlock(POS.below(), pot("clear_cup"));
		level.setBlock(pos, state(Variety.ANTHURIUM_CLARINERVIUM, 0).setValue(PlantBlock.SUNK, true), Block.UPDATE_ALL);
		block.tend(level, pos);
		helper.assertValueEqual(helper.getBlockState(POS.below()).getValue(CupBlock.ROOTS), 1, "roots of a cutting");
		for (int i = 0; i < 12; i++) {
			block.grow(level.getBlockState(pos), level, pos, level.getRandom());
		}
		helper.assertValueEqual(helper.getBlockState(POS).getValue(PlantBlock.AGE), 2, "age in a cup");
		helper.assertValueEqual(leaves(helper), Leaves.most(2, false), "leaves in a cup");
		helper.assertValueEqual(helper.getBlockState(POS.below()).getValue(CupBlock.ROOTS), 3, "roots of a young plant");
		// Regar pulsando el vaso.
		var can = new ItemStack(ModItems.WATERING_CAN);
		var hit = new BlockHitResult(Vec3.atCenterOf(pos.below()), Direction.NORTH, pos.below(), false);
		level.getBlockState(pos.below()).useItemOn(can, level, player, InteractionHand.MAIN_HAND, hit);
		helper.assertValueEqual(care(helper, POS).water(), 85, "water through the pot");
		var planted = Planted.lift(level, pos, false);
		helper.setBlock(POS.below(), pot("face_pot"));
		planted.place(level, pos);
		helper.assertValueEqual(care(helper, POS).water(), 85, "water after repotting");
		block.grow(level.getBlockState(pos), level, pos, level.getRandom());
		helper.assertValueEqual(helper.getBlockState(POS).getValue(PlantBlock.AGE), 3, "age after repotting");
		planted = Planted.lift(level, pos, false);
		helper.setBlock(POS.below(), pot("clear_cup"));
		helper.assertValueEqual(planted.obstacle(level, pos), "pot_too_small", "an adult in a cup");
		helper.setBlock(POS.below(), ModBlocks.POT);
		helper.assertTrue(planted.obstacle(level, pos) == null, "an adult does not fit in the planter");
		planted.place(level, pos);
		helper.assertValueEqual(helper.getBlockState(POS).getValue(PlantBlock.SUNK), false, "sunk in the planter");
		player.discard();
		helper.succeed();
	}

	@GameTest
	public void smallPotsKeepClimbersDown(GameTestHelper helper) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var block = ModBlocks.PLANTS.get(Variety.EPIPREMNUM_AUREUM);
		for (int y = -1; y < 3; y++) {
			helper.setBlock(POS.north().above(y), ModBlocks.MOSS_POLE);
		}
		helper.setBlock(POS.below(), pot("white_pot"));
		helper.setBlock(POS, Block.updateFromNeighbourShapes(state(Variety.EPIPREMNUM_AUREUM, 3), level, pos));
		helper.assertValueEqual(helper.getBlockState(POS).getValue(ClimbingPlantBlock.SUPPORT), Support.NONE, "support in a small pot");
		block.grow(level.getBlockState(pos), level, pos, level.getRandom());
		helper.assertBlockPresent(Blocks.AIR, POS.above());
		// En la grande se agarra y sube, y ya no vuelve a una pequena.
		var planted = Planted.lift(level, pos, false);
		helper.setBlock(POS.below(), ModBlocks.POT);
		planted.place(level, pos);
		helper.assertValueEqual(helper.getBlockState(POS).getValue(ClimbingPlantBlock.SUPPORT), Support.NORTH, "support in the planter");
		block.grow(level.getBlockState(pos), level, pos, level.getRandom());
		helper.assertBlockPresent(block, POS.above());
		planted = Planted.lift(level, pos, false);
		helper.setBlock(POS.below(), pot("white_pot"));
		helper.assertValueEqual(planted.obstacle(level, pos), "pot_too_small", "a climbing plant in a small pot");
		helper.succeed();
	}

	/** El medidor abre una lectura que se actualiza sola y se cierra si la planta desaparece. */
	@GameTest
	public void meterReadsThePlant(GameTestHelper helper) {
		var player = helper.makeMockServerPlayerInLevel();
		var pos = helper.absolutePos(POS);
		player.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 2.5, 180, 0);
		plant(helper, POS, state(Variety.ALOCASIA_REGINULA, 2), true);
		care(helper, POS).infect(Ailment.THRIPS);
		use(helper, player, new ItemStack(ModItems.METER));
		helper.assertTrue(player.containerMenu instanceof MeterMenu, "the meter opens nothing");
		var menu = (MeterMenu) player.containerMenu;
		helper.assertTrue(menu.tended() && menu.water() == 50 && menu.vigor() == 80 && menu.age() == 2, "reading: " + menu.water() + " " + menu.vigor() + " " + menu.age());
		helper.assertValueEqual(menu.variety(), Variety.ALOCASIA_REGINULA, "variety");
		helper.assertValueEqual(menu.condition(), Condition.THRIPS, "condition");
		helper.assertTrue(!menu.humid(), "humid without water");
		care(helper, POS).treat(Ailment.Remedy.SOAP);
		care(helper, POS).water(60);
		helper.setBlock(new BlockPos(1, 1, 3), Blocks.WATER);
		for (int i = 0; i < 10; i++) {
			menu.broadcastChanges();
		}
		helper.assertTrue(menu.water() == 110 && menu.humid(), "it does not update: " + menu.water());
		helper.assertValueEqual(menu.condition(), Condition.SOGGY, "condition after watering");
		helper.assertTrue(menu.stillValid(player), "closed too soon");
		helper.setBlock(POS, Blocks.AIR);
		helper.assertTrue(!menu.stillValid(player), "still open without a plant");
		player.discard();
		helper.succeed();
	}
}
