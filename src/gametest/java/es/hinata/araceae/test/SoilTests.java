package es.hinata.araceae.test;

import es.hinata.araceae.item.PlantedItem;
import es.hinata.araceae.item.SubstrateItem;
import es.hinata.araceae.menu.MeterMenu;
import es.hinata.araceae.menu.PottingMenu;
import es.hinata.araceae.plant.Bloom;
import es.hinata.araceae.plant.Care;
import es.hinata.araceae.plant.Condition;
import es.hinata.araceae.plant.CupBlock;
import es.hinata.araceae.plant.Health;
import es.hinata.araceae.plant.Ingredient;
import es.hinata.araceae.plant.Look;
import es.hinata.araceae.plant.LightReading;
import es.hinata.araceae.plant.Mix;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.PlantBlockEntity;
import es.hinata.araceae.plant.Planted;
import es.hinata.araceae.plant.PotBlock;
import es.hinata.araceae.plant.PotBlockEntity;
import es.hinata.araceae.plant.Soil;
import es.hinata.araceae.plant.Variety;
import es.hinata.araceae.registry.ModBlocks;
import es.hinata.araceae.registry.ModItems;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Los sustratos, la mesa y llevarse las plantas de un sitio a otro. */
public final class SoilTests {
	private static final BlockPos POS = new BlockPos(3, 2, 3);
	private static final BlockPos POT = POS.below();
	private static final Mix DIRT = Mix.of(5, 0, 0, 0, 0, 0);

	private static PlantBlock plant(Variety variety) {
		return ModBlocks.PLANTS.get(variety);
	}

	private static List<PotBlock> pots() {
		List<PotBlock> pots = new ArrayList<>();
		ModBlocks.POTS.values().forEach(pot -> pots.add((PotBlock) pot));
		pots.add((PotBlock) ModBlocks.POT);
		return pots;
	}

	private static ServerPlayer player(GameTestHelper helper) {
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		var at = Vec3.atBottomCenterOf(helper.absolutePos(POS.south(2)));
		player.snapTo(at.x, at.y, at.z);
		player.getInventory().setSelectedSlot(8);
		for (int x = 0; x < 7; x++) {
			for (int z = 0; z < 7; z++) {
				helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
			}
		}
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

	private static Care care(GameTestHelper helper, BlockPos at) {
		return ((PlantBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(at))).care();
	}

	private static PotBlockEntity pot(GameTestHelper helper) {
		return (PotBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(POT));
	}

	private static PotBlock.Fill fill(GameTestHelper helper) {
		return helper.getBlockState(POT).getValue(PotBlock.FILL);
	}

	private static void clear(GameTestHelper helper) {
		helper.setBlock(POS, Blocks.AIR);
		helper.setBlock(POT, Blocks.AIR);
	}

	/** Primero la maceta, luego el sustrato y luego la planta, en todas y por cualquier lado. */
	@GameTest
	public void firstThePotThenTheSubstrateThenThePlant(GameTestHelper helper) {
		var player = player(helper);
		var block = plant(Variety.PILEA_PEPEROMIOIDES);
		for (PotBlock pot : pots()) {
			for (Item planting : new Item[] {block.asItem(), ModItems.SEEDS}) {
				for (Direction side : new Direction[] {Direction.UP, Direction.WEST}) {
					clear(helper);
					player.getInventory().clearContent();
					click(helper, player, new ItemStack(pot), POT.below());
					helper.assertBlockPresent(pot, POT);
					helper.assertValueEqual(fill(helper), PotBlock.Fill.EMPTY, "a new " + pot);
					var stack = new ItemStack(planting);
					click(helper, player, stack, POT, side);
					helper.assertBlockPresent(Blocks.AIR, POS);
					helper.assertBlockPresent(Blocks.AIR, POT.west());
					helper.assertValueEqual(stack.getCount(), 1, "planting spent on an empty " + pot);
					var bag = SubstrateItem.of(Soil.HOUSE.recipe(), 2);
					click(helper, player, bag, POT, side);
					helper.assertValueEqual(bag.getCount(), 1, "bags left");
					helper.assertValueEqual(fill(helper), PotBlock.Fill.SOIL, "filled " + pot);
					helper.assertValueEqual(pot(helper).mix(), Soil.HOUSE.recipe(), "mix in " + pot);
					click(helper, player, stack, POT, side);
					helper.assertTrue(helper.getBlockState(POS).getBlock() instanceof PlantBlock, planting + " does not go in " + pot);
					helper.assertTrue(stack.isEmpty(), "planting not spent on " + pot);
				}
			}
		}
		// El vaso ensena las raices del esqueje nuevo.
		clear(helper);
		click(helper, player, new ItemStack(ModBlocks.POTS.get("clear_cup")), POT.below());
		click(helper, player, SubstrateItem.of(Soil.ROOTING.recipe(), 1), POT);
		click(helper, player, new ItemStack(block), POT);
		helper.assertValueEqual(helper.getBlockState(POT).getValue(CupBlock.ROOTS), 1, "roots in the cup");
		helper.assertValueEqual(fill(helper), PotBlock.Fill.MOSS, "moss in the cup");
		player.discard();
		helper.succeed();
	}

	/** Cada receta le gusta a sus plantas; la tierra sola, a ninguna; y ninguna planta se queda sin receta. */
	@GameTest
	public void everyPlantHasItsMix(GameTestHelper helper) {
		for (Soil soil : Soil.values()) {
			int scoops = Arrays.stream(Ingredient.values()).mapToInt(soil.recipe()::count).sum();
			helper.assertValueEqual(scoops, Mix.SCOOPS, "scoops of " + soil);
			helper.assertTrue(soil.suits(soil.recipe()), "its own recipe for " + soil);
			helper.assertValueEqual(soil.recipe().recipe(), soil, "recipe of " + soil);
			helper.assertTrue(!soil.suits(DIRT), "plain dirt for " + soil);
		}
		for (Variety variety : Variety.values()) {
			helper.assertTrue(variety.soil() != Soil.ROOTING, variety + " lives in the rooting mix");
			helper.assertTrue(Soil.suits(variety, 0, Soil.ROOTING.recipe(), false), "cutting of " + variety);
			helper.assertTrue(Soil.suits(variety, 3, variety.soil().recipe(), false), "adult " + variety);
		}
		helper.assertValueEqual(Variety.values().length, 78, "plants");
		helper.assertTrue(!Soil.GRITTY.suits(Soil.MOIST.recipe()) && !Soil.ORCHID.suits(Soil.HOUSE.recipe()) && !Soil.MOIST.suits(Soil.ORCHID.recipe()), "every mix is the same");
		helper.succeed();
	}

	/** En cualquier sustrato crece y esta sana; en el suyo, mas deprisa. Cambiarlo no toca la planta y devuelve el de antes. */
	@GameTest(maxTicks = 400)
	public void theFavouriteMixIsABonus(GameTestHelper helper) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var player = player(helper);
		helper.setBlock(POS.above(3), Blocks.GLOWSTONE);
		helper.setBlock(new BlockPos(0, 1, 0), Blocks.WATER);
		GardenTests.settleLight(level, pos);
		int[] ticks = new int[2];
		for (int mix = 0; mix < 2; mix++) {
			for (int i = 0; i < 300; i++) {
				clear(helper);
				helper.setBlock(POT, ModBlocks.POTS.get("white_pot"));
				PotBlock.fill(level, pos.below(), mix == 0 ? DIRT : Soil.AROID.recipe());
				click(helper, player, new ItemStack(plant(Variety.ANTHURIUM_WAROCQUEANUM)), POT);
				helper.assertValueEqual(plant(Variety.ANTHURIUM_WAROCQUEANUM).likesSoil(level, pos), mix == 1, "liked");
				while (helper.getBlockState(POS).getValue(PlantBlock.AGE) < 3) {
					care(helper, POS).water(Care.MAX_WATER);
					care(helper, POS).clean();
					level.getBlockState(pos).randomTick(level, pos, level.getRandom());
					ticks[mix]++;
				}
				helper.assertValueEqual(helper.getBlockState(POS).getValue(PlantBlock.LOOK), Look.HEALTHY, "look");
			}
		}
		float faster = (float) ticks[0] / ticks[1];
		helper.assertTrue(faster > 1.2F && faster < 1.8F, "faster in its favourite mix: " + faster);
		var state = helper.getBlockState(POS);
		var bag = SubstrateItem.of(Soil.HOUSE.recipe(), 1);
		// Vale pulsar la planta o la maceta.
		click(helper, player, bag, POS);
		helper.assertTrue(bag.isEmpty() && pot(helper).mix().equals(Soil.HOUSE.recipe()), "bag not used");
		helper.assertTrue(player.getInventory().contains(SubstrateItem.of(Soil.AROID.recipe(), 1)), "the old substrate is lost");
		helper.assertValueEqual(helper.getBlockState(POS), state, "the plant changed");
		player.discard();
		helper.succeed();
	}

	/** Una pala vacia la maceta; el sustrato se recupera siempre. */
	@GameTest
	public void shovelsEmptyThePot(GameTestHelper helper) {
		var player = player(helper);
		var level = helper.getLevel();
		helper.setBlock(POT, ModBlocks.POT);
		PotBlock.fill(level, helper.absolutePos(POT), Soil.AROID.recipe());
		click(helper, player, new ItemStack(Items.IRON_SHOVEL), POT);
		helper.assertValueEqual(fill(helper), PotBlock.Fill.EMPTY, "after the shovel");
		helper.assertTrue(player.getInventory().contains(SubstrateItem.of(Soil.AROID.recipe(), 1)), "substrate back");
		// La tierra a pelo tambien llena, aunque no le guste a nadie.
		click(helper, player, new ItemStack(Items.DIRT), POT);
		helper.assertValueEqual(pot(helper).mix(), DIRT, "dirt in the pot");
		// Al romperla suelta la maceta y lo de dentro.
		PotBlock.fill(level, helper.absolutePos(POT), Soil.ORCHID.recipe());
		var drops = Block.getDrops(helper.getBlockState(POT), level, helper.absolutePos(POT), pot(helper), null, ItemStack.EMPTY);
		helper.assertTrue(drops.size() == 2 && drops.stream().anyMatch(s -> s.is(ModItems.SUBSTRATE) && SubstrateItem.mix(s).equals(Soil.ORCHID.recipe())), "drops: " + drops);
		player.discard();
		helper.succeed();
	}

	/** El medidor dice que sustrato tiene y si es su favorito, y nunca lo cuenta como un problema. */
	@GameTest
	public void theMeterReadsTheSubstrate(GameTestHelper helper) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var player = player(helper);
		helper.setBlock(POT, ModBlocks.POT);
		PotBlock.fill(level, pos.below(), Soil.ORCHID.recipe());
		click(helper, player, new ItemStack(plant(Variety.CATTLEYA_LABIATA)), POT);
		level.setBlock(pos, helper.getBlockState(POS).setValue(PlantBlock.AGE, 3), Block.UPDATE_ALL);
		for (Mix mix : new Mix[] {Soil.ORCHID.recipe(), DIRT, new Mix(46655)}) {
			PotBlock.fill(level, pos.below(), mix);
			click(helper, player, new ItemStack(ModItems.METER), POS);
			var menu = (MeterMenu) player.containerMenu;
			helper.assertValueEqual(menu.mix(), mix, "mix in the meter");
			helper.assertValueEqual(menu.soilLiked(), mix.equals(Soil.ORCHID.recipe()), "liked: " + mix);
			helper.assertTrue(menu.condition() != Condition.WEAK, "condition in " + mix);
			player.closeContainer();
		}
		player.discard();
		helper.succeed();
	}

	/** Agachado y con las manos vacias: todas las plantas, a todas las edades, se van con su maceta y vuelven identicas. */
	@GameTest
	public void plantsMoveWithTheirPot(GameTestHelper helper) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var player = player(helper);
		var there = new BlockPos(5, 1, 5);
		for (Variety variety : Variety.values()) {
			var pot = pots().get(variety.ordinal() % pots().size());
			for (int age = 0; age <= pot.maxAge(); age++) {
				clear(helper);
				helper.setBlock(there, Blocks.AIR);
				helper.setBlock(there.above(), Blocks.AIR);
				helper.setBlock(POT, pot);
				PotBlock.fill(level, pos.below(), variety.soil().recipe());
				click(helper, player, new ItemStack(plant(variety)), POT);
				for (int i = 0; i < 60 && helper.getBlockState(POS).getValue(PlantBlock.AGE) < age; i++) {
					plant(variety).grow(helper.getBlockState(POS), level, pos, level.getRandom());
				}
				CareTests.dry(care(helper, POS), 63);
				care(helper, POS).infest();
				int water = care(helper, POS).water();
				var state = helper.getBlockState(POS);
				int[] leaves = plant(variety).leaves(state, level, pos);
				player.getInventory().clearContent();
				player.setShiftKeyDown(true);
				click(helper, player, ItemStack.EMPTY, age % 2 == 0 ? POS : POT);
				player.setShiftKeyDown(false);
				String name = variety + " aged " + age + " in " + pot;
				var held = player.getMainHandItem();
				helper.assertTrue(held.is(ModItems.PLANTED) && !PlantedItem.isUprooted(held), "not picked up: " + name);
				helper.assertBlockPresent(Blocks.AIR, POS);
				helper.assertBlockPresent(Blocks.AIR, POT);
				// Guardada en un cofre y con la partida cerrada sigue igual.
				var ops = level.registryAccess().createSerializationContext(NbtOps.INSTANCE);
				held = ItemStack.CODEC.parse(ops, ItemStack.CODEC.encodeStart(ops, held).getOrThrow()).getOrThrow();
				click(helper, player, held, there.below());
				helper.assertTrue(held.isEmpty(), "still in the hand: " + name);
				helper.assertBlockPresent(pot, there);
				var soil = (PotBlockEntity) level.getBlockEntity(helper.absolutePos(there));
				helper.assertTrue(variety.soil().recipe().equals(soil.mix()), "substrate: " + name);
				var now = helper.getBlockState(there.above());
				helper.assertValueEqual(now.getValue(PlantBlock.AGE), age, "age: " + name);
				helper.assertValueEqual(now.getValue(PlantBlock.LOOK), state.getValue(PlantBlock.LOOK), "look: " + name);
				helper.assertValueEqual(now.getValue(PlantBlock.SUNK), pot.small(), "sunk: " + name);
				helper.assertTrue(care(helper, there.above()).water() == water && care(helper, there.above()).bugs() && care(helper, there.above()).tended(), "care: " + name);
				helper.assertTrue(Arrays.equals(leaves, plant(variety).leaves(now, level, helper.absolutePos(there.above()))), "leaves: " + name);
			}
		}
		helper.assertItemEntityCountIs(ModItems.SUBSTRATE, POS, 6, 0);
		player.discard();
		helper.succeed();
	}

	/** Una trepadora de tres bloques se mueve entera, y solo donde tenga en que apoyarse. */
	@GameTest
	public void climbersMoveWhole(GameTestHelper helper) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var player = player(helper);
		var block = plant(Variety.MONSTERA_DELICIOSA);
		for (int y = -1; y < 4; y++) {
			helper.setBlock(POS.north().above(y), ModBlocks.MOSS_POLE);
		}
		helper.setBlock(POT, ModBlocks.POT);
		PotBlock.fill(level, pos.below(), Soil.AROID.recipe());
		click(helper, player, new ItemStack(block), POT);
		for (int i = 0; i < 80 && !helper.getBlockState(POS.above(2)).is(block); i++) {
			for (int y = 0; y < 3; y++) {
				if (level.getBlockState(pos.above(y)).is(block)) {
					block.grow(level.getBlockState(pos.above(y)), level, pos.above(y), level.getRandom());
				}
			}
		}
		helper.assertBlockPresent(block, POS.above(2));
		player.getInventory().clearContent();
		player.setShiftKeyDown(true);
		// Se puede coger de cualquier tramo.
		click(helper, player, ItemStack.EMPTY, POS.above(2));
		player.setShiftKeyDown(false);
		var held = player.getMainHandItem();
		var planted = held.get(ModItems.CONTENTS);
		helper.assertTrue(planted != null && planted.pieces().size() >= 3, "pieces: " + planted);
		for (int y = -1; y < 4; y++) {
			helper.assertBlockPresent(Blocks.AIR, POS.above(y));
		}
		// En medio de la nada no se tiene; con algo encima no cabe.
		var open = new BlockPos(5, 1, 5);
		click(helper, player, held, open.below());
		helper.assertBlockPresent(Blocks.AIR, open);
		helper.assertValueEqual(planted.obstacle(level, helper.absolutePos(open)), "needs_support", "in the open");
		helper.setBlock(POS.above(), Blocks.STONE);
		helper.assertValueEqual(planted.obstacle(level, pos.below()), "no_room", "under a stone");
		helper.setBlock(POS.above(), Blocks.AIR);
		helper.assertValueEqual(held.getCount(), 1, "lost when refused");
		click(helper, player, held, POT.below());
		helper.assertTrue(held.isEmpty(), "not placed back");
		for (int y = 0; y < 3; y++) {
			helper.assertBlockPresent(block, POS.above(y));
		}
		player.discard();
		helper.succeed();
	}

	/** Con la pala sale con las raices: pide tierra o una maceta llena. Las silvestres no se arrancan. */
	@GameTest
	public void shovelsLiftThePlantAlone(GameTestHelper helper) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var player = player(helper);
		var block = plant(Variety.PHALAENOPSIS_AMABILIS);
		helper.setBlock(POT, Blocks.GRASS_BLOCK);
		helper.setBlock(POS, block.defaultBlockState().setValue(PlantBlock.AGE, 3));
		click(helper, player, new ItemStack(Items.IRON_SHOVEL), POS);
		helper.assertBlockPresent(block, POS);
		block.tend(level, pos);
		var shovel = new ItemStack(Items.IRON_SHOVEL);
		click(helper, player, shovel, POS);
		helper.assertBlockPresent(Blocks.AIR, POS);
		helper.assertValueEqual(shovel.getDamageValue(), 1, "shovel wear");
		var held = player.getInventory().getNonEquipmentItems().stream().filter(stack -> stack.is(ModItems.PLANTED)).findFirst().orElseThrow().copy();
		player.getInventory().clearContent();
		helper.assertTrue(PlantedItem.isUprooted(held), "it came with a pot");
		helper.setBlock(POT, Blocks.STONE);
		click(helper, player, held, POT);
		helper.assertBlockPresent(Blocks.AIR, POS);
		helper.setBlock(POT, Blocks.AIR);
		click(helper, player, new ItemStack(ModBlocks.POTS.get("white_pot")), POT.below());
		click(helper, player, held, POT);
		helper.assertBlockPresent(Blocks.AIR, POS);
		click(helper, player, SubstrateItem.of(Soil.ORCHID.recipe(), 1), POT);
		click(helper, player, held, POT, Direction.EAST);
		helper.assertBlockPresent(block, POS);
		helper.assertValueEqual(helper.getBlockState(POS).getValue(PlantBlock.AGE), 3, "age");
		helper.assertTrue(held.isEmpty() && care(helper, POS).tended(), "not placed");
		player.discard();
		helper.succeed();
	}

	private static PottingMenu table(GameTestHelper helper, ServerPlayer player) {
		helper.setBlock(POS, ModBlocks.POTTING_TABLE);
		player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		click(helper, player, ItemStack.EMPTY, POS);
		helper.assertTrue(player.containerMenu instanceof PottingMenu, "the table opens nothing");
		return (PottingMenu) player.containerMenu;
	}

	/** El medidor de luz dice lo mismo que nota la planta: a oscuras, con lampara, tras un cristal y bajo unas hojas. */
	@GameTest
	public void theLightMeterAgreesWithThePlants(GameTestHelper helper) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		Block tinted = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.withDefaultNamespace("red_stained_glass"));
		// Una caja cerrada con el techo de lo que toque.
		for (Block roof : new Block[] {Blocks.STONE, Blocks.GLASS, Blocks.OAK_LEAVES, tinted, Blocks.OAK_TRAPDOOR}) {
			for (int lamp : new int[] {0, 8, 15}) {
				for (int x = 1; x < 6; x++) {
					for (int z = 1; z < 6; z++) {
						for (int y = 1; y < 6; y++) {
							boolean wall = x == 1 || x == 5 || z == 1 || z == 5 || y == 1;
							helper.setBlock(new BlockPos(x, y, z), y == 5 ? roof : wall ? Blocks.STONE : Blocks.AIR);
						}
					}
				}
				helper.setBlock(POT, Blocks.GRASS_BLOCK);
				if (lamp > 0) {
					helper.setBlock(POS.above(2), Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, lamp));
				}
				GardenTests.settleLight(level, pos);
				for (Variety variety : Variety.values()) {
					helper.setBlock(POS, plant(variety).defaultBlockState());
					var reading = LightReading.at(level, pos);
					var health = Health.of(level, pos, variety);
					String name = variety + " under " + roof + " with lamp " + lamp + ": " + reading + ", " + health;
					helper.assertValueEqual(reading.plant(), variety, "plant");
					switch (reading.verdict(variety)) {
						case DARK -> helper.assertValueEqual(health, Health.DARK, name);
						case BURNS -> helper.assertValueEqual(health, Health.SUNBURNT, name);
						default -> helper.assertTrue(health == Health.GOOD || health == Health.DRY, name);
					}
				}
				helper.setBlock(POS, Blocks.AIR);
				var spot = LightReading.at(level, pos);
				helper.assertTrue(spot.plant() == null, "a plant in an empty spot");
				helper.assertTrue(roof != Blocks.STONE || lamp > 0 || suited(spot) == 0, "plants for a dark room: " + spot);
				helper.assertTrue(roof != Blocks.GLASS || spot.sun() && suited(spot) > 5 && suited(spot) < 30, "plants for the sun: " + spot);
				helper.assertTrue(roof == Blocks.GLASS || !spot.sun(), "no shade under " + roof + ": " + spot);
				helper.assertTrue(roof != tinted && roof != Blocks.OAK_TRAPDOOR || spot.light() == 15, "dark under " + roof + ": " + spot);
				helper.assertTrue(roof != Blocks.STONE || lamp < 15 || !spot.sun() && suited(spot) == 78, "plants under a lamp: " + spot);
			}
		}
		// Apuntando: a la planta, a su maceta y al suelo.
		helper.setBlock(POT, ModBlocks.POT);
		helper.setBlock(POS, plant(Variety.ALOE_VERA));
		for (BlockPos aimed : new BlockPos[] {pos, pos.below()}) {
			helper.assertValueEqual(LightReading.of(level, new BlockHitResult(Vec3.atCenterOf(aimed), Direction.NORTH, aimed, false)).plant(), Variety.ALOE_VERA, "aiming at " + aimed);
		}
		helper.setBlock(POS, Blocks.AIR);
		helper.assertTrue(LightReading.of(level, new BlockHitResult(Vec3.atCenterOf(pos.below()), Direction.NORTH, pos.below(), false)).plant() == null, "an empty pot");
		helper.succeed();
	}

	/** Las macetas de orquidea dan aire: con ellas a una orquidea le gustan mezclas que en otra maceta no. */
	@GameTest
	public void orchidPotsBreathe(GameTestHelper helper) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		int slotted = 0;
		for (PotBlock pot : pots()) {
			slotted += pot.slotted() ? 1 : 0;
			for (Variety variety : Variety.values()) {
				helper.setBlock(POS, Blocks.AIR);
				helper.setBlock(POT, pot);
				helper.setBlock(POS, plant(variety).defaultBlockState().setValue(PlantBlock.AGE, pot.maxAge()));
				// Con su propio sustrato van bien en todas, y si solo le falta un poco de aire, solo en estas.
				PotBlock.fill(level, pos.below(), variety.soil().recipe());
				helper.assertTrue(plant(variety).likesSoil(level, pos), variety + " in " + pot);
			}
			// Corteza y arena: poco aire para una orquidea en una maceta cerrada.
			helper.setBlock(POS, plant(Variety.CATTLEYA_LABIATA).defaultBlockState().setValue(PlantBlock.AGE, pot.maxAge()));
			PotBlock.fill(level, pos.below(), Mix.of(0, 3, 0, 0, 0, 2));
			helper.assertValueEqual(plant(Variety.CATTLEYA_LABIATA).likesSoil(level, pos), pot.slotted(), "bark and sand in " + pot);
		}
		helper.assertValueEqual(slotted, 3, "orchid pots");
		// El vasito es mas pequeno y la planta baja con el, tambien seca.
		var cup = ModBlocks.POTS.get("clear_cup");
		var orchidPot = ModBlocks.POTS.get("orchid_pot");
		helper.assertTrue(cup.sink() > orchidPot.sink(), "the cup is not smaller");
		for (PotBlock pot : new PotBlock[] {cup, orchidPot}) {
			helper.setBlock(POS, Blocks.AIR);
			helper.setBlock(POT, pot);
			helper.setBlock(POS, plant(Variety.EPIPREMNUM_AUREUM).defaultBlockState().setValue(PlantBlock.SUNK, true));
			helper.assertValueEqual((int) Math.round(level.getBlockState(pos).getShape(level, pos).min(Direction.Axis.Y) * -16), pot.sink(), "a plant in " + pot);
			helper.setBlock(POS, ModBlocks.DEAD_PLANT.in(pot));
			helper.assertValueEqual((int) Math.round(level.getBlockState(pos).getShape(level, pos).min(Direction.Axis.Y) * -16), pot.sink(), "a dead plant in " + pot);
		}
		helper.succeed();
	}

	private static int tablesOnTheFloor(GameTestHelper helper) {
		var items = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(helper.absolutePos(POS)).inflate(5)).stream().filter(item -> item.isAlive() && item.getItem().is(ModItems.POTTING_TABLE)).toList();
		int count = items.stream().mapToInt(item -> item.getItem().getCount()).sum();
		items.forEach(net.minecraft.world.entity.Entity::discard);
		return count;
	}

	/** Ocupa dos bloques: crece hacia donde quepa, se abre por las dos mitades y al romper una cae una sola mesa. */
	@GameTest
	public void theTableIsTwoBlocksLong(GameTestHelper helper) {
		var level = helper.getLevel();
		var player = player(helper);
		for (int x = 0; x < 7; x++) {
			for (int z = 0; z < 7; z++) {
				helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
			}
		}
		for (Direction look : Direction.Plane.HORIZONTAL) {
			var right = POS.relative(look.getClockWise());
			var left = POS.relative(look.getCounterClockWise());
			player.setYRot(look.toYRot());
			player.setYHeadRot(look.toYRot());
			for (boolean blocked : new boolean[] {false, true}) {
				var other = blocked ? left : right;
				for (int breaking = 0; breaking < 3; breaking++) {
					String name = "looking " + look + (blocked ? ", right blocked" : "") + ", breaking " + breaking;
					helper.setBlock(right, blocked ? Blocks.STONE : Blocks.AIR);
					var stack = new ItemStack(ModItems.POTTING_TABLE);
					click(helper, player, stack, POT);
					helper.assertTrue(stack.isEmpty(), "not placed " + name);
					helper.assertBlockPresent(ModBlocks.POTTING_TABLE, POS);
					helper.assertBlockPresent(ModBlocks.POTTING_TABLE, other);
					for (BlockPos half : new BlockPos[] {POS, other}) {
						click(helper, player, ItemStack.EMPTY, half);
						helper.assertTrue(player.containerMenu instanceof PottingMenu menu && menu.stillValid(player), "closed " + name);
						player.closeContainer();
					}
					var broken = helper.absolutePos(breaking == 0 ? POS : other);
					if (breaking == 2) {
						player.setGameMode(GameType.CREATIVE);
					}
					player.gameMode.destroyBlock(broken);
					player.setGameMode(GameType.SURVIVAL);
					helper.assertBlockPresent(Blocks.AIR, POS);
					helper.assertBlockPresent(Blocks.AIR, other);
					helper.assertValueEqual(tablesOnTheFloor(helper), breaking == 2 ? 0 : 1, "tables dropped " + name);
				}
			}
			// En creativo, rompiendo tambien la primera mitad; y sin sitio a ningun lado, no se pone.
			helper.setBlock(left, Blocks.STONE);
			var stack = new ItemStack(ModItems.POTTING_TABLE);
			click(helper, player, stack, POT);
			helper.assertBlockPresent(Blocks.AIR, POS);
			helper.assertValueEqual(stack.getCount(), 1, "spent with no room");
			helper.setBlock(left, Blocks.AIR);
			helper.setBlock(right, Blocks.AIR);
			click(helper, player, stack, POT);
			player.setGameMode(GameType.CREATIVE);
			player.gameMode.destroyBlock(helper.absolutePos(POS));
			player.setGameMode(GameType.SURVIVAL);
			helper.assertBlockPresent(Blocks.AIR, right);
			helper.assertValueEqual(tablesOnTheFloor(helper), 0, "dropped in creative");
		}
		// Las de un bloque, de antes, siguen en pie y sueltan una.
		helper.setBlock(POS, ModBlocks.POTTING_TABLE);
		helper.setBlock(POS.east(), Blocks.STONE);
		helper.setBlock(POS.west(), Blocks.STONE);
		helper.assertBlockPresent(ModBlocks.POTTING_TABLE, POS);
		level.destroyBlock(helper.absolutePos(POS), true);
		helper.assertValueEqual(tablesOnTheFloor(helper), 1, "an old table");
		player.discard();
		helper.succeed();
	}

	/** Cinco paladas y remover: salen cuatro sacos de cada receta. Lo que no se termina, vuelve. */
	@GameTest
	public void theTableMixes(GameTestHelper helper) {
		var player = player(helper);
		Item[] items = {Items.DIRT, ModItems.BARK, Items.MOSS_BLOCK, ModItems.PERLITE, Items.CHARCOAL, Items.SAND};
		for (Soil soil : Soil.values()) {
			player.getInventory().clearContent();
			for (Ingredient each : Ingredient.values()) {
				if (soil.recipe().count(each) > 0) {
					player.getInventory().add(new ItemStack(items[each.ordinal()], soil.recipe().count(each)));
				}
			}
			var menu = table(helper, player);
			// La mano queda libre para abrirla; lo demas esta en el inventario.
			for (Ingredient each : Ingredient.values()) {
				for (int i = 0; i < soil.recipe().count(each); i++) {
					helper.assertTrue(!menu.clickMenuButton(player, PottingMenu.STIR), "stirred before it is full");
					helper.assertTrue(menu.clickMenuButton(player, each.ordinal()), "no " + each + " for " + soil);
				}
				helper.assertTrue(!menu.clickMenuButton(player, each.ordinal()), "more " + each + " than there was");
			}
			for (int i = 0; i < PottingMenu.STIRS; i++) {
				helper.assertValueEqual(menu.made(), 0, "made too soon");
				helper.assertTrue(menu.clickMenuButton(player, PottingMenu.STIR), "it does not stir");
			}
			helper.assertValueEqual(menu.made(), 1, "batches of " + soil);
			helper.assertTrue(menu.scoops().isEmpty() && menu.stirred() == 0, "the bowl is not empty");
			player.closeContainer();
			helper.assertValueEqual(player.getInventory().countItem(ModItems.SUBSTRATE), PottingMenu.BATCH, "bags of " + soil);
			helper.assertTrue(player.getInventory().contains(SubstrateItem.of(soil.recipe(), 1)), "wrong bags for " + soil);
			for (Item item : items) {
				helper.assertValueEqual(player.getInventory().countItem(item), 0, item + " left");
			}
		}
		// Vaciar el cuenco o cerrar la mesa lo devuelve todo, una sola vez.
		player.getInventory().clearContent();
		player.getInventory().add(new ItemStack(Items.DIRT, 3));
		var menu = table(helper, player);
		player.getInventory().clearContent();
		player.getInventory().add(new ItemStack(Items.DIRT, 3));
		menu.clickMenuButton(player, 0);
		menu.clickMenuButton(player, 0);
		menu.clickMenuButton(player, PottingMenu.EMPTY_BOWL);
		menu.clickMenuButton(player, PottingMenu.EMPTY_BOWL);
		helper.assertValueEqual(player.getInventory().countItem(Items.DIRT), 3, "dirt after emptying");
		menu.clickMenuButton(player, 0);
		player.closeContainer();
		helper.assertValueEqual(player.getInventory().countItem(Items.DIRT), 3, "dirt after closing");
		helper.assertTrue(!menu.clickMenuButton(player, 99) && !menu.clickMenuButton(player, -1), "odd buttons");
		// En creativo no hace falta nada, ni se devuelve nada.
		player.getInventory().clearContent();
		player.setGameMode(GameType.CREATIVE);
		var free = table(helper, player);
		for (int i = 0; i < Mix.SCOOPS; i++) {
			helper.assertTrue(free.clickMenuButton(player, 1), "creative scoops");
		}
		player.closeContainer();
		helper.assertValueEqual(player.getInventory().countItem(ModItems.BARK), 0, "bark out of nowhere");
		player.setGameMode(GameType.SURVIVAL);
		table(helper, player);
		helper.setBlock(POS, Blocks.AIR);
		helper.assertTrue(!player.containerMenu.stillValid(player), "open without a table");
		player.discard();
		helper.succeed();
	}

	/** Las macetas de antes de la mesa llevan tierra que le va bien a cualquiera, y siguen valiendo. */
	@GameTest
	public void oldPotsKeepWorking(GameTestHelper helper) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var player = player(helper);
		for (PotBlock pot : pots()) {
			clear(helper);
			helper.setBlock(POT, pot);
			helper.assertValueEqual(fill(helper), PotBlock.Fill.PLAIN, "old " + pot);
			click(helper, player, new ItemStack(plant(Variety.ECHEVERIA_ELEGANS)), POT);
			helper.assertTrue(!plant(Variety.ECHEVERIA_ELEGANS).likesSoil(level, pos) && care(helper, POS).problem() == null, "plain soil in " + pot);
			var planted = Planted.lift(level, pos, true);
			helper.assertTrue(planted.obstacle(level, pos.below()) == null, "obstacle in " + pot);
			planted.place(level, pos.below());
			helper.assertValueEqual(fill(helper), PotBlock.Fill.PLAIN, "moved " + pot);
			helper.assertBlockPresent(plant(Variety.ECHEVERIA_ELEGANS), POS);
		}
		player.discard();
		helper.succeed();
	}

	/** Cuantas plantas estarian bien ahi. */
	private static long suited(LightReading spot) {
		return java.util.Arrays.stream(Variety.values()).map(spot::verdict).filter(verdict -> verdict == LightReading.Verdict.GOOD || verdict == LightReading.Verdict.SUNNY).count();
	}
}
