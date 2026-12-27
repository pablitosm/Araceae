package es.hinata.araceae.test;

import es.hinata.araceae.item.WateringCanItem;
import es.hinata.araceae.menu.MeterMenu;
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
	private static final Care.Site GOOD = new Care.Site(Health.GOOD, false, true);
	private static final Care.Site SUN = new Care.Site(Health.SUNBURNT, false, true);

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

	/** Deja pasar los dias hasta que tenga esa agua. */
	static void dry(Care care, int water) {
		while (care.water() > water) {
			care.step(GOOD, Variety.MONSTERA_DELICIOSA, RandomSource.create(1));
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

	/** Dos meses sin mirarla, a oscuras y sin agua: se pone fea, pero ni se muere ni pierde una hoja. */
	@GameTest
	public void neglectNeverKills(GameTestHelper helper) {
		for (Variety variety : Variety.values()) {
			plant(helper, POS, state(variety, 3), true);
			int before = leaves(helper);
			tick(helper, POS, 76);
			// Con bichitos saldrian ellos en vez de la sed.
			care(helper, POS).clean();
			tick(helper, POS, 1);
			if (!care(helper, POS).bugs()) {
				helper.assertValueEqual(helper.getBlockState(POS).getValue(PlantBlock.LOOK), Look.WILTED, "look of " + variety);
			}
			care(helper, POS).infest();
			tick(helper, POS, 1000);
			helper.assertBlockPresent(ModBlocks.PLANTS.get(variety), POS);
			helper.assertValueEqual(helper.getBlockState(POS).getValue(PlantBlock.AGE), 3, "age of " + variety);
			helper.assertTrue(leaves(helper) >= before, variety + " lost leaves");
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

	/** Regando solo cuando se pone mustia, toca cada 4 o 5 dias, y los bichitos son una rareza. */
	@GameTest
	public void wateringIsNowAndThen(GameTestHelper helper) {
		int bugs = 0;
		for (Variety variety : Variety.values()) {
			var care = new Care();
			var random = RandomSource.create(variety.ordinal());
			int waterings = 0;
			for (int i = 0; i < 18 * 100; i++) {
				if (care.look() == Look.WILTED) {
					care.water(Care.MAX_WATER);
					helper.assertValueEqual(care.look(), Look.HEALTHY, "it does not perk up at once: " + variety);
					waterings++;
				}
				care.step(GOOD, variety, random);
				bugs += care.clean() ? 1 : 0;
			}
			float days = 100F / waterings;
			helper.assertTrue(days >= 4 && days <= 5, variety + " is thirsty every " + days + " days");
			helper.assertTrue(care.vigor() > 80, variety + ": vigour " + care.vigor());
		}
		// 78 plantas durante 100 dias: de media, 28.
		helper.assertTrue(bugs > 8 && bugs < 55, "bugs in 7800 days: " + bugs);
		helper.succeed();
	}

	/** A oscuras o con frio amarillea y no crece; en un buen sitio se recupera en menos de un dia. */
	@GameTest
	public void badPlacesOnlyMakeItPale(GameTestHelper helper) {
		for (Health place : new Health[] {Health.DARK, Health.COLD}) {
			var care = new Care();
			for (int i = 0; i < 18 * 100; i++) {
				care.step(new Care.Site(place, false, true), Variety.CALADIUM_BICOLOR, RandomSource.create(1));
				care.water(Care.MAX_WATER);
			}
			helper.assertTrue(care.look() == Look.YELLOW && !care.thrives(), "look in a " + place + " place: " + care.look());
			for (int i = 0; i < 18; i++) {
				care.step(GOOD, Variety.CALADIUM_BICOLOR, RandomSource.create(1));
			}
			helper.assertTrue(care.look() == Look.HEALTHY && care.thrives(), "it does not recover from a " + place + " place");
		}
		helper.succeed();
	}

	@GameTest
	public void youCannotWaterTooMuch(GameTestHelper helper) {
		plant(helper, POS, state(Variety.ALOE_VERA, 3), true);
		var block = ModBlocks.PLANTS.get(Variety.ALOE_VERA);
		for (int i = 0; i < 200; i++) {
			block.water(helper.getLevel(), helper.absolutePos(POS));
		}
		helper.assertValueEqual(care(helper, POS).water(), Care.MAX_WATER, "water");
		helper.assertTrue(care(helper, POS).thrives() && care(helper, POS).problem() == null, "it suffers from too much water");
		helper.succeed();
	}

	@GameTest
	public void sunBurnsVariegatedFaster(GameTestHelper helper) {
		var pink = new Care();
		var green = new Care();
		for (int i = 1; i <= 14; i++) {
			pink.step(SUN, Variety.PHILODENDRON_PINK_PRINCESS, RandomSource.create(3));
			green.step(SUN, Variety.PHILODENDRON_ERUBESCENS, RandomSource.create(3));
			helper.assertValueEqual(pink.look(), i < 6 ? Look.HEALTHY : Look.BURNT, "variegated after " + i);
			helper.assertValueEqual(green.look(), i < 12 ? Look.HEALTHY : Look.BURNT, "green after " + i);
		}
		helper.assertTrue(pink.vigor() < green.vigor() && green.vigor() < Care.MAX_VIGOR, "vigour " + pink.vigor() + " and " + green.vigor());
		// Un rato a la sombra a tiempo, o lluvia, y no llega a quemarse; de noche ni sube ni baja.
		var moved = new Care();
		for (int i = 0; i < 60; i++) {
			moved.step(i % 9 < 5 ? SUN : i % 9 < 6 ? new Care.Site(Health.SUNBURNT, false, false) : GOOD, Variety.PHILODENDRON_PINK_PRINCESS, RandomSource.create(3));
			moved.clean();
			moved.water(Care.MAX_WATER);
			helper.assertValueEqual(moved.look(), Look.HEALTHY, "in the sun now and then, " + i);
		}
		// Al podar empieza de cero: no se vuelve a quemar enseguida.
		green.prune();
		for (int i = 1; i <= 11; i++) {
			green.step(SUN, Variety.PHILODENDRON_ERUBESCENS, RandomSource.create(3));
		}
		helper.assertValueEqual(green.look(), Look.HEALTHY, "look after pruning");
		// De noche no quema.
		var night = new Care();
		night.step(new Care.Site(Health.SUNBURNT, false, false), Variety.PHILODENDRON_PINK_PRINCESS, RandomSource.create(3));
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
	public void soapIsForBugs(GameTestHelper helper) {
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		plant(helper, POS, state(Variety.ANTHURIUM_CLARINERVIUM, 0), true);
		var soap = new ItemStack(ModItems.SOAP);
		use(helper, player, soap);
		helper.assertValueEqual(soap.getCount(), 1, "soap spent on a clean plant");
		care(helper, POS).infest();
		tick(helper, POS, 1);
		helper.assertValueEqual(helper.getBlockState(POS).getValue(PlantBlock.LOOK), Look.MEALY, "look with bugs");
		helper.assertTrue(!care(helper, POS).thrives(), "it grows with bugs");
		use(helper, player, soap);
		helper.assertTrue(!care(helper, POS).bugs() && player.getMainHandItem().is(Items.GLASS_BOTTLE), "after the soap");
		player.discard();
		helper.succeed();
	}

	@GameTest
	public void wateringByHand(GameTestHelper helper) {
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		plant(helper, POS, state(Variety.ANTHURIUM_CLARINERVIUM, 1), true);
		dry(care(helper, POS), 20);
		var can = new ItemStack(ModItems.WATERING_CAN);
		use(helper, player, can);
		helper.assertValueEqual(care(helper, POS).water(), Care.MAX_WATER, "water from the can");
		helper.assertValueEqual(can.getDamageValue(), 1, "can used");
		dry(care(helper, POS), 20);
		use(helper, player, PotionContents.createItemStack(Items.POTION, Potions.WATER));
		helper.assertValueEqual(care(helper, POS).water(), Care.MAX_WATER, "water from a bottle");
		helper.assertTrue(player.getMainHandItem().is(Items.GLASS_BOTTLE), "bottle back");
		dry(care(helper, POS), 20);
		can.setDamageValue(WateringCanItem.USES);
		use(helper, player, can);
		helper.assertValueEqual(care(helper, POS).water(), 20, "an empty can waters");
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
	public void bugsStayWhereTheyAre(GameTestHelper helper) {
		plant(helper, POS, state(Variety.ANTHURIUM_CLARINERVIUM, 3), true);
		plant(helper, POS.east(), state(Variety.ALOCASIA_REGINULA, 3), true);
		care(helper, POS).infest();
		tick(helper, POS, 500);
		helper.assertTrue(care(helper, POS).bugs() && !care(helper, POS.east()).bugs(), "bugs spread");
		helper.succeed();
	}

	/** Una trepadora entera es una planta: se riega por cualquier tramo y se le nota en todos. */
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
		dry(care(helper, POS), 20);
		block.water(level, helper.absolutePos(POS.above(2)));
		helper.assertValueEqual(care(helper, POS).water(), Care.MAX_WATER, "water at the roots");
		care(helper, POS).infest();
		tick(helper, POS, 1);
		helper.assertValueEqual(helper.getBlockState(POS.above(2)).getValue(PlantBlock.LOOK), Look.MEALY, "look at the top");
		tick(helper, POS, 300);
		helper.assertBlockPresent(block, POS.above(2));
		helper.assertBlockPresent(block, POS.above());
		helper.assertValueEqual(helper.getBlockState(POS).getValue(PlantBlock.AGE), 3, "age at the bottom");
		helper.succeed();
	}

	@GameTest
	public void careIsSaved(GameTestHelper helper) {
		plant(helper, POS, state(Variety.ALOCASIA_REGINULA, 2), true);
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		dry(care(helper, POS), 63);
		care(helper, POS).infest();
		var saved = level.getBlockEntity(pos).saveWithFullMetadata(level.registryAccess());
		var loaded = ((PlantBlockEntity) BlockEntity.loadStatic(pos, level.getBlockState(pos), saved, level.registryAccess())).care();
		helper.assertTrue(loaded.tended() && loaded.water() == 63 && loaded.vigor() == care(helper, POS).vigor() && loaded.bugs(), "care after loading");
		// De un mundo de antes: encharcada y con hongos. Se lee la planta, ya curada.
		saved.putInt("water", 140);
		saved.putString("ailment", "leaf_spot");
		saved.remove("bugs");
		var old = ((PlantBlockEntity) BlockEntity.loadStatic(pos, level.getBlockState(pos), saved, level.registryAccess())).care();
		helper.assertTrue(old.tended() && old.water() == Care.MAX_WATER && old.problem() == null, "an old plant after loading");
		var before = (net.minecraft.nbt.CompoundTag) BlockState.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, level.getBlockState(pos)).getOrThrow();
		before.getCompoundOrEmpty("Properties").putString("look", "spotted");
		var now = BlockState.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, before).resultOrPartial().orElseThrow();
		helper.assertTrue(now.is(level.getBlockState(pos).getBlock()) && now.getValue(PlantBlock.AGE) == 2 && now.getValue(PlantBlock.LOOK) == Look.HEALTHY, "an old state: " + now);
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
		dry(care(helper, POS), 20);
		var can = new ItemStack(ModItems.WATERING_CAN);
		var hit = new BlockHitResult(Vec3.atCenterOf(pos.below()), Direction.NORTH, pos.below(), false);
		level.getBlockState(pos.below()).useItemOn(can, level, player, InteractionHand.MAIN_HAND, hit);
		helper.assertValueEqual(care(helper, POS).water(), Care.MAX_WATER, "water through the pot");
		var planted = Planted.lift(level, pos, false);
		helper.setBlock(POS.below(), pot("face_pot"));
		planted.place(level, pos);
		helper.assertValueEqual(care(helper, POS).water(), Care.MAX_WATER, "water after repotting");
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

	/** El sol se dice antes que la maceta pequena, y una quemada que ya esta a la sombra se esta recuperando. */
	@GameTest
	public void theSunIsMentionedFirst(GameTestHelper helper) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		helper.setBlock(POS.below(), ModBlocks.POTS.get("clear_cup"));
		var small = state(Variety.ANTHURIUM_CLARINERVIUM, 1);
		var block = (PlantBlock) small.getBlock();
		helper.setBlock(POS, small);
		block.tend(level, pos);
		GardenTests.settleLight(level, pos);
		helper.assertValueEqual(block.condition(level.getBlockState(pos), level, pos), Condition.SUNBURNT, "in the sun");
		for (int i = 0; i < 12; i++) {
			care(helper, POS).step(SUN, Variety.ANTHURIUM_CLARINERVIUM, RandomSource.create(3));
		}
		helper.assertTrue(care(helper, POS).burnt(), "not burnt");
		helper.setBlock(POS.below(), Blocks.GRASS_BLOCK);
		helper.setBlock(POS.above(2), net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("red_stained_glass")));
		GardenTests.settleLight(level, pos);
		helper.assertValueEqual(block.condition(level.getBlockState(pos), level, pos), Condition.HEALING, "burnt in the shade");
		helper.succeed();
	}

	/** El medidor abre una lectura que se actualiza sola y se cierra si la planta desaparece. */
	@GameTest
	public void meterReadsThePlant(GameTestHelper helper) {
		var player = helper.makeMockServerPlayerInLevel();
		var pos = helper.absolutePos(POS);
		player.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 2.5, 180, 0);
		plant(helper, POS, state(Variety.ALOCASIA_REGINULA, 2), true);
		dry(care(helper, POS), 15);
		care(helper, POS).infest();
		int vigor = care(helper, POS).vigor();
		use(helper, player, new ItemStack(ModItems.METER));
		helper.assertTrue(player.containerMenu instanceof MeterMenu, "the meter opens nothing");
		var menu = (MeterMenu) player.containerMenu;
		helper.assertTrue(menu.tended() && menu.water() == 15 && menu.vigor() == vigor && menu.age() == 2, "reading: " + menu.water() + " " + menu.vigor() + " " + menu.age());
		helper.assertValueEqual(menu.variety(), Variety.ALOCASIA_REGINULA, "variety");
		helper.assertValueEqual(menu.condition(), Condition.BUGS, "condition");
		helper.assertTrue(!menu.humid(), "humid without water");
		care(helper, POS).clean();
		care(helper, POS).water(5);
		helper.setBlock(new BlockPos(1, 1, 3), Blocks.WATER);
		for (int i = 0; i < 10; i++) {
			menu.broadcastChanges();
		}
		helper.assertTrue(menu.water() == 20 && menu.humid(), "it does not update: " + menu.water());
		helper.assertValueEqual(menu.condition(), Condition.THIRSTY, "condition without bugs");
		helper.assertTrue(menu.stillValid(player), "closed too soon");
		helper.setBlock(POS, Blocks.AIR);
		helper.assertTrue(!menu.stillValid(player), "still open without a plant");
		player.discard();
		helper.succeed();
	}
}
