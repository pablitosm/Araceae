package es.hinata.araceae.test;

import es.hinata.araceae.item.VarietyItem;
import es.hinata.araceae.plant.Bloom;
import es.hinata.araceae.plant.ClimbingPlantBlock;
import es.hinata.araceae.plant.Leaves;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.PlantBlockEntity;
import es.hinata.araceae.plant.Support;
import es.hinata.araceae.plant.Variety;
import es.hinata.araceae.registry.ModBlocks;
import es.hinata.araceae.registry.ModItems;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Sacar esquejes, plantarlos y volver a cortar, con los mismos clics que da un jugador. */
public final class CutTests {
	private static final BlockPos POS = new BlockPos(3, 2, 3);
	private static final List<Variety> CLIMBERS = Arrays.stream(Variety.values()).filter(v -> plant(v) instanceof ClimbingPlantBlock).toList();

	private static PlantBlock plant(Variety variety) {
		return ModBlocks.PLANTS.get(variety);
	}

	private static BlockState adult(Variety variety) {
		return plant(variety).defaultBlockState().setValue(PlantBlock.AGE, PlantBlock.ADULT);
	}

	private static List<ItemEntity> items(GameTestHelper helper) {
		return helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(POS)).inflate(3, 8, 3)).stream().filter(ItemEntity::isAlive).toList();
	}

	/** Cuenta lo que hay por el suelo y lo quita. */
	private static int collect(GameTestHelper helper, ItemLike item) {
		int count = 0;
		for (ItemEntity entity : items(helper)) {
			count += entity.getItem().is(item.asItem()) ? entity.getItem().getCount() : 0;
			entity.discard();
		}
		return count;
	}

	private static ServerPlayer player(GameTestHelper helper, GameType mode) {
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(mode);
		var at = Vec3.atBottomCenterOf(helper.absolutePos(POS.south(2)));
		player.snapTo(at.x, at.y, at.z);
		return player;
	}

	/** Clic derecho de verdad, por donde pasa el servidor. */
	private static void click(GameTestHelper helper, ServerPlayer player, InteractionHand hand, ItemStack stack, BlockPos at) {
		var pos = helper.absolutePos(at);
		player.setItemInHand(hand, stack);
		player.gameMode.useItemOn(player, helper.getLevel(), stack, hand, new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false));
	}

	private static void click(GameTestHelper helper, ServerPlayer player, ItemStack stack, BlockPos at) {
		click(helper, player, InteractionHand.MAIN_HAND, stack, at);
	}

	private static void grow(GameTestHelper helper, BlockPos at, int times) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(at);
		for (int i = 0; i < times && level.getBlockState(pos).getBlock() instanceof PlantBlock block; i++) {
			block.grow(level.getBlockState(pos), level, pos, level.getRandom());
		}
	}

	private static int age(GameTestHelper helper, BlockPos at) {
		return helper.getBlockState(at).getValue(PlantBlock.AGE);
	}

	private static void poles(GameTestHelper helper, int height) {
		helper.setBlock(POS.below(), Blocks.GRASS_BLOCK);
		helper.setBlock(POS.north().below(), Blocks.GRASS_BLOCK);
		for (int y = 0; y < height; y++) {
			helper.setBlock(POS.north().above(y), ModBlocks.MOSS_POLE);
		}
	}

	private static void climber(GameTestHelper helper, Variety variety, int height) {
		for (int y = 0; y < height; y++) {
			helper.setBlock(POS.above(y), adult(variety).setValue(ClimbingPlantBlock.SUPPORT, Support.NORTH));
		}
		plant(variety).tend(helper.getLevel(), helper.absolutePos(POS));
	}

	/** Lo que se veria flotando: un tramo sobre aire o sobre un tocon que no llega hasta el. */
	private static String floating(GameTestHelper helper) {
		for (int y = 1; y < 8; y++) {
			if (helper.getBlockState(POS.above(y)).getBlock() instanceof PlantBlock) {
				var below = helper.getBlockState(POS.above(y - 1));
				if (!(below.getBlock() instanceof PlantBlock) || below.getValue(PlantBlock.AGE) < PlantBlock.ADULT) {
					return "piece " + y + " floats over " + below;
				}
			}
		}
		return null;
	}

	private static int height(GameTestHelper helper) {
		int height = 0;
		while (helper.getBlockState(POS.above(height)).getBlock() instanceof PlantBlock) {
			height++;
		}
		return height;
	}

	/** Cortar, plantar en un vasito, crecer, pasar a una maceta grande y volver a cortar: las 70. */
	@GameTest
	public void theWholeLifeOfACutting(GameTestHelper helper) {
		var player = player(helper, GameType.SURVIVAL);
		for (Variety variety : Variety.values()) {
			var block = plant(variety);
			helper.setBlock(POS.below(), ModBlocks.POT);
			helper.setBlock(POS, adult(variety));
			var shears = new ItemStack(Items.SHEARS);
			click(helper, player, shears, POS);
			helper.assertValueEqual(shears.getDamageValue(), 1, "shears used on " + variety);
			var cutting = items(helper).stream().map(ItemEntity::getItem).filter(s -> s.is(block.asItem())).findFirst().orElseThrow().copy();
			helper.assertValueEqual(collect(helper, block), 1, "cuttings of " + variety);
			helper.setBlock(POS, Blocks.AIR);
			helper.setBlock(POS.below(), ModBlocks.POTS.get("clear_cup"));
			click(helper, player, cutting, POS.below());
			helper.assertBlockPresent(block, POS);
			helper.assertTrue(cutting.isEmpty(), "cutting not spent: " + variety);
			helper.assertTrue(((PlantBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(POS))).care().tended(), "not tended: " + variety);
			helper.assertValueEqual(age(helper, POS), 0, "age of a new " + variety);
			grow(helper, POS, 30);
			helper.assertValueEqual(age(helper, POS), 2, "age in the cup of " + variety);
			var planted = es.hinata.araceae.plant.Planted.lift(helper.getLevel(), helper.absolutePos(POS), false);
			helper.setBlock(POS.below(), ModBlocks.POT);
			planted.place(helper.getLevel(), helper.absolutePos(POS));
			helper.assertBlockPresent(ModBlocks.POT, POS.below());
			grow(helper, POS, 30);
			helper.assertValueEqual(age(helper, POS), 3, "age in the planter of " + variety);
			click(helper, player, new ItemStack(Items.SHEARS), POS);
			helper.assertValueEqual(collect(helper, block), 1, "second cutting of " + variety);
			helper.assertValueEqual(age(helper, POS), 1, "stump of " + variety);
			helper.setBlock(POS, Blocks.AIR);
			collect(helper, block);
		}
		player.discard();
		helper.succeed();
	}

	/** Todas las trepadoras, a todas las alturas y por todos los tramos. */
	@GameTest
	public void everyClimberAtEveryHeight(GameTestHelper helper) {
		poles(helper, ClimbingPlantBlock.MAX_HEIGHT);
		var player = player(helper, GameType.SURVIVAL);
		for (Variety variety : CLIMBERS) {
			for (int height = 1; height <= ClimbingPlantBlock.MAX_HEIGHT; height++) {
				for (int at = 0; at < height; at++) {
					climber(helper, variety, height);
					click(helper, player, new ItemStack(Items.SHEARS), POS.above(at));
					String name = variety + ", " + height + " high, cut at " + at;
					helper.assertValueEqual(height(helper), Math.max(1, at), "left of " + name);
					helper.assertValueEqual(collect(helper, plant(variety)), height - at, "cuttings of " + name);
					helper.assertValueEqual(age(helper, POS), at == 0 ? 1 : 3, "base of " + name);
					helper.assertTrue(floating(helper) == null, name + ": " + floating(helper));
				}
			}
		}
		player.discard();
		helper.succeed();
	}

	/** Miles de cosas al azar en la misma planta. Nunca queda nada flotando ni salen esquejes de mas. */
	@GameTest(maxTicks = 400)
	public void nothingFloatsWhateverYouDo(GameTestHelper helper) {
		var random = RandomSource.create(7);
		var level = helper.getLevel();
		var player = player(helper, GameType.SURVIVAL);
		for (Variety variety : new Variety[] {Variety.MONSTERA_DELICIOSA, Variety.MONSTERA_DELICIOSA_ALBO, Variety.EPIPREMNUM_AUREUM}) {
			var block = plant(variety);
			poles(helper, 6);
			String last = "";
			for (int i = 0; i < 4000; i++) {
				int height = height(helper);
				if (height == 0) {
					helper.setBlock(POS.below(), Blocks.GRASS_BLOCK);
					click(helper, player, new ItemStack(block), POS.below());
					helper.assertBlockPresent(block, POS);
					continue;
				}
				var at = POS.above(random.nextInt(height));
				int cuttable = height - (at.getY() - POS.getY());
				int does = random.nextInt(20);
				boolean small = at.equals(POS) && age(helper, POS) < 2;
				if (does < 14) {
					last = "growing";
					grow(helper, at, 6);
				} else if (does < 16) {
					last = "cutting " + at.getY() + " of " + height;
					click(helper, player, new ItemStack(Items.SHEARS), at);
					helper.assertValueEqual(collect(helper, block), small ? cuttable - 1 : cuttable, last);
				} else if (does == 16) {
					last = "breaking " + at.getY() + " of " + height;
					level.destroyBlock(helper.absolutePos(at), true);
					helper.assertValueEqual(collect(helper, block), cuttable, last);
				} else if (does == 17) {
					last = "planting a cutting on top of " + height;
					click(helper, player, new ItemStack(block), POS.above(height - 1));
				} else if (does == 18) {
					last = "taking a pole away";
					int y = random.nextInt(6);
					level.destroyBlock(helper.absolutePos(POS.north().above(y)), false);
					poles(helper, 6);
				} else {
					last = "time";
					for (int y = 0; y < height; y++) {
						var pos = helper.absolutePos(POS.above(y));
						level.getBlockState(pos).randomTick(level, pos, random);
					}
				}
				collect(helper, block);
				String wrong = floating(helper);
				helper.assertTrue(wrong == null, variety + " after " + last + ": " + wrong);
			}
			for (int y = 7; y >= 0; y--) {
				helper.setBlock(POS.above(y), Blocks.AIR);
			}
			collect(helper, block);
		}
		player.discard();
		helper.succeed();
	}

	@GameTest
	public void shearsInEveryHandAndMode(GameTestHelper helper) {
		helper.setBlock(POS.below(), Blocks.GRASS_BLOCK);
		var block = plant(Variety.ANTHURIUM_ANDRAEANUM);
		var player = player(helper, GameType.SURVIVAL);
		helper.setBlock(POS, adult(Variety.ANTHURIUM_ANDRAEANUM));
		var shears = new ItemStack(Items.SHEARS);
		click(helper, player, InteractionHand.OFF_HAND, shears, POS);
		helper.assertValueEqual(shears.getDamageValue(), 1, "shears in the other hand");
		helper.assertValueEqual(collect(helper, block), 1, "cuttings with the other hand");
		// Las gastadas se rompen con el ultimo corte, y el esqueje sale.
		helper.setBlock(POS, adult(Variety.ANTHURIUM_ANDRAEANUM));
		var old = new ItemStack(Items.SHEARS);
		old.setDamageValue(old.getMaxDamage() - 1);
		click(helper, player, old, POS);
		helper.assertTrue(old.isEmpty(), "worn shears still there");
		helper.assertValueEqual(collect(helper, block), 1, "last cutting");
		// Insistir en el tocon no da mas.
		var again = new ItemStack(Items.SHEARS);
		for (int i = 0; i < 5; i++) {
			click(helper, player, again, POS);
		}
		helper.assertValueEqual(collect(helper, block), 0, "cuttings of a stump");
		helper.assertValueEqual(again.getDamageValue(), 0, "shears spent on a stump");
		player.setGameMode(GameType.CREATIVE);
		helper.setBlock(POS, adult(Variety.ANTHURIUM_ANDRAEANUM));
		click(helper, player, again, POS);
		helper.assertValueEqual(again.getDamageValue(), 0, "shears in creative");
		helper.assertValueEqual(collect(helper, block), 1, "cuttings in creative");
		// Mirar en espectador no corta.
		player.setGameMode(GameType.SPECTATOR);
		helper.setBlock(POS, adult(Variety.ANTHURIUM_ANDRAEANUM));
		click(helper, player, again, POS);
		helper.assertValueEqual(age(helper, POS), 3, "cut by a spectator");
		player.discard();
		helper.succeed();
	}

	/** En maceta tambien vale pulsar la maceta, y cortar una no toca a la que sube por el otro lado del tutor. */
	@GameTest
	public void neighboursAndPotsAreSafe(GameTestHelper helper) {
		poles(helper, 3);
		var player = player(helper, GameType.SURVIVAL);
		var variety = Variety.MONSTERA_DELICIOSA;
		helper.setBlock(POS.below(), ModBlocks.POT);
		climber(helper, variety, 3);
		var other = POS.north(2);
		helper.setBlock(other.below(), Blocks.GRASS_BLOCK);
		for (int y = 0; y < 3; y++) {
			helper.setBlock(other.above(y), adult(variety).setValue(ClimbingPlantBlock.SUPPORT, Support.SOUTH));
		}
		click(helper, player, new ItemStack(Items.SHEARS), POS.below());
		helper.assertValueEqual(height(helper), 1, "height after cutting from the pot");
		helper.assertBlockPresent(ModBlocks.POT, POS.below());
		helper.assertValueEqual(collect(helper, plant(variety)), 3, "cuttings from the pot");
		for (int y = 0; y < 3; y++) {
			helper.assertBlockPresent(plant(variety), other.above(y));
			helper.assertValueEqual(age(helper, other.above(y)), 3, "neighbour");
		}
		player.discard();
		helper.succeed();
	}

	/** Un esqueje o unas semillas van a la maceta aunque se pulse un costado. */
	@GameTest
	public void plantingFromAnySideOfThePot(GameTestHelper helper) {
		for (int x = 0; x < 7; x++) {
			for (int z = 0; z < 7; z++) {
				helper.setBlock(new BlockPos(x, 0, z), Blocks.GRASS_BLOCK);
			}
		}
		var player = player(helper, GameType.SURVIVAL);
		var pot = POS.below();
		var pos = helper.absolutePos(pot);
		for (var block : List.of(ModBlocks.POT, ModBlocks.POTS.get("clear_cup"), ModBlocks.POTS.get("white_pot"))) {
			for (Direction side : Direction.values()) {
				for (var stack : List.of(new ItemStack(plant(Variety.MONSTERA_DELICIOSA), 2), VarietyItem.of(ModItems.SEEDS, Variety.ALOCASIA_REGINULA, 2))) {
					helper.setBlock(POS, Blocks.AIR);
					helper.setBlock(pot, block);
					player.setItemInHand(InteractionHand.MAIN_HAND, stack);
					var hit = new BlockHitResult(Vec3.atCenterOf(pos), side, pos, false);
					player.gameMode.useItemOn(player, helper.getLevel(), stack, InteractionHand.MAIN_HAND, hit);
					String how = stack + " on the " + side + " of " + block;
					helper.assertTrue(helper.getBlockState(POS).getBlock() instanceof PlantBlock, "not planted: " + how);
					helper.assertValueEqual(stack.getCount(), 1, "left after " + how);
					// Con la maceta ya ocupada, el segundo no se pierde ni la cambia.
					var planted = helper.getBlockState(POS);
					player.gameMode.useItemOn(player, helper.getLevel(), stack, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
					helper.assertValueEqual(stack.getCount(), 1, "spent on a full pot: " + how);
					helper.assertValueEqual(helper.getBlockState(POS), planted, "plant in a full pot");
				}
			}
		}
		player.discard();
		helper.succeed();
	}

	/** Pulsar una planta con otro esqueje, semillas o un bloque en la mano no la hace desaparecer. */
	@GameTest
	public void nothingReplacesAPlant(GameTestHelper helper) {
		helper.setBlock(POS.below(), Blocks.GRASS_BLOCK);
		var player = player(helper, GameType.SURVIVAL);
		var pos = helper.absolutePos(POS);
		for (Variety variety : Variety.values()) {
			var other = variety == Variety.MONSTERA_DELICIOSA ? Variety.FICUS_LYRATA : Variety.MONSTERA_DELICIOSA;
			for (int age = 0; age <= PlantBlock.ADULT; age += 3) {
				for (var stack : List.of(new ItemStack(plant(other)), VarietyItem.of(ModItems.SEEDS, other, 1), new ItemStack(Items.STONE), new ItemStack(ModBlocks.MOSS_POLE))) {
					helper.setBlock(POS, Blocks.AIR);
					helper.setBlock(POS, adult(variety).setValue(PlantBlock.AGE, age));
					for (var target : List.of(pos, pos.below())) {
						player.setItemInHand(InteractionHand.MAIN_HAND, stack);
						player.gameMode.useItemOn(player, helper.getLevel(), stack, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(target), Direction.UP, target, false));
						helper.assertBlockPresent(plant(variety), POS);
						helper.assertValueEqual(age(helper, POS), age, "age of " + variety + " after using " + stack);
					}
					helper.setBlock(POS.above(), Blocks.AIR);
				}
			}
		}
		player.discard();
		helper.succeed();
	}

	/** El tocon guarda sus hojas al salir y entrar, y las recibe el cliente. */
	@GameTest
	public void theStumpIsSaved(GameTestHelper helper) {
		helper.setBlock(POS.below(), Blocks.GRASS_BLOCK);
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var block = plant(Variety.FICUS_LYRATA);
		helper.setBlock(POS, block.defaultBlockState());
		grow(helper, POS, 40);
		block.prune(level, pos);
		int[] leaves = block.leaves(level.getBlockState(pos), level, pos);
		var entity = level.getBlockEntity(pos);
		var loaded = (PlantBlockEntity) BlockEntity.loadStatic(pos, level.getBlockState(pos), entity.saveWithFullMetadata(level.registryAccess()), level.registryAccess());
		helper.assertTrue(Arrays.equals(loaded.leaves(), leaves), "leaves after loading");
		helper.assertTrue(Arrays.equals(entity.getUpdateTag(level.registryAccess()).getIntArray("leaves").orElseThrow(), leaves), "leaves sent");
		helper.assertValueEqual(leaves.length, Leaves.least(1, false), "leaves of the stump");
		helper.assertValueEqual(level.getBlockState(pos).getValue(PlantBlock.BLOOM), Bloom.NONE, "bloom");
		helper.succeed();
	}
}
