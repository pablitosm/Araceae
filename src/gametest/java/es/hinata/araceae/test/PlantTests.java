package es.hinata.araceae.test;

import es.hinata.araceae.Araceae;
import es.hinata.araceae.item.VarietyItem;
import es.hinata.araceae.plant.Bloom;
import es.hinata.araceae.plant.ClimbingPlantBlock;
import es.hinata.araceae.plant.Health;
import es.hinata.araceae.plant.Leaves;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.PlantBlockEntity;
import es.hinata.araceae.plant.Support;
import es.hinata.araceae.plant.VariegatedPlantBlock;
import es.hinata.araceae.plant.Variety;
import es.hinata.araceae.registry.ModBlocks;
import es.hinata.araceae.registry.ModWorldgen;
import es.hinata.araceae.registry.ModItems;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class PlantTests {
	private static final BlockPos POS = new BlockPos(3, 2, 3);

	private static PlantBlock plant(Variety variety) {
		return ModBlocks.PLANTS.get(variety);
	}

	private static BlockState adult(Variety variety) {
		return plant(variety).defaultBlockState().setValue(PlantBlock.AGE, PlantBlock.ADULT);
	}

	private static void soil(GameTestHelper helper) {
		for (int x = 0; x < 7; x++) {
			for (int z = 0; z < 7; z++) {
				helper.setBlock(new BlockPos(x, 1, z), Blocks.GRASS_BLOCK);
			}
		}
	}

	private static List<ItemStack> dropped(GameTestHelper helper) {
		return helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(POS)).inflate(3)).stream().map(ItemEntity::getItem).toList();
	}

	/** Crece hasta que cambia de edad, o hasta que no le salen mas hojas. */
	private static void growUp(GameTestHelper helper, PlantBlock block, BlockPos pos) {
		var level = helper.getLevel();
		int age = level.getBlockState(pos).getValue(PlantBlock.AGE);
		for (int i = 0; i < 5 && level.getBlockState(pos).getValue(PlantBlock.AGE) == age; i++) {
			block.grow(level.getBlockState(pos), level, pos, level.getRandom());
		}
	}

	/** Las hojas salen de una en una, todas distintas, y las que habia no se mueven. */
	@GameTest
	public void leavesComeOneByOne(GameTestHelper helper) {
		soil(helper);
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var block = plant(Variety.PHILODENDRON_GLORIOSUM);
		helper.setBlock(POS, block.defaultBlockState());
		int[] before = block.leaves(level.getBlockState(pos), level, pos);
		helper.assertValueEqual(before.length, 1, "leaves of a seedling");
		for (int i = 0; i < 30; i++) {
			block.grow(level.getBlockState(pos), level, pos, level.getRandom());
			int[] now = block.leaves(level.getBlockState(pos), level, pos);
			int kept = now.length - 1;
			helper.assertTrue(now.length == before.length + 1 || now.length == before.length && now.length == Leaves.most(PlantBlock.ADULT, false), "one new leaf: " + before.length + " to " + now.length);
			helper.assertTrue(Arrays.equals(now, 0, kept, before, before.length - kept, before.length), "the old leaves stay as they were");
			helper.assertTrue(Arrays.stream(now).map(Leaves::direction).distinct().count() == now.length, "two leaves in the same place");
			before = now;
		}
		helper.assertValueEqual(before.length, Leaves.most(PlantBlock.ADULT, false), "leaves of a full plant");
		var saved = level.getBlockEntity(pos).saveWithFullMetadata(level.registryAccess());
		var loaded = (PlantBlockEntity) BlockEntity.loadStatic(pos, level.getBlockState(pos), saved, level.registryAccess());
		helper.assertTrue(Arrays.equals(loaded.leaves(), before), "leaves after loading");
		var sent = level.getBlockEntity(pos).getUpdateTag(level.registryAccess()).getIntArray("leaves").orElseThrow();
		helper.assertTrue(Arrays.equals(sent, before), "leaves sent to the client");
		block.prune(level, pos);
		int[] stump = block.leaves(level.getBlockState(pos), level, pos);
		helper.assertValueEqual(stump.length, Leaves.least(1, false), "leaves after pruning");
		helper.assertTrue(Arrays.stream(stump).allMatch(leaf -> Leaves.age(leaf) <= 1), "a pruned plant keeps no big leaves");
		helper.succeed();
	}

	/** Clic en la cara de arriba del suelo. */
	private static BlockHitResult ground(BlockPos pos) {
		return new BlockHitResult(Vec3.atCenterOf(pos.below()).add(0, 0.5, 0), Direction.UP, pos.below(), false);
	}

	@GameTest
	public void everyPlantGrowsAndDropsItself(GameTestHelper helper) {
		soil(helper);
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		for (Variety variety : Variety.values()) {
			var block = plant(variety);
			helper.setBlock(POS, block.defaultBlockState());
			for (int i = 0; i < 3; i++) {
				growUp(helper, block, pos);
			}
			var state = level.getBlockState(pos);
			helper.assertValueEqual(state.getValue(PlantBlock.AGE), 3, "age of " + variety);
			helper.assertTrue(Block.getDrops(state, level, pos, level.getBlockEntity(pos), null, ItemStack.EMPTY).stream().anyMatch(s -> s.is(block.asItem())), "drop of " + variety);
			helper.setBlock(POS, Blocks.AIR);
		}
		helper.succeed();
	}

	@GameTest
	public void climbersFollowTheirPole(GameTestHelper helper) {
		soil(helper);
		for (int y = 0; y < 3; y++) {
			helper.setBlock(POS.north().above(y), ModBlocks.MOSS_POLE);
		}
		var level = helper.getLevel();
		var block = plant(Variety.MONSTERA_DELICIOSA);
		helper.setBlock(POS, adult(Variety.MONSTERA_DELICIOSA).setValue(ClimbingPlantBlock.SUPPORT, Support.NORTH));
		for (int y = 0; y < 4; y++) {
			var pos = helper.absolutePos(POS.above(y));
			for (int i = 0; i < 6 && level.getBlockState(pos).is(block); i++) {
				block.grow(level.getBlockState(pos), level, pos, level.getRandom());
			}
		}
		helper.assertBlockPresent(block, POS.above(2));
		helper.assertValueEqual(helper.getBlockState(POS.above(2)).getValue(ClimbingPlantBlock.SUPPORT), Support.NORTH, "support");
		helper.assertBlockPresent(Blocks.AIR, POS.above(3));
		// Sin tutor arriba, el tramo alto se cae y el de abajo sigue.
		level.destroyBlock(helper.absolutePos(POS.north().above(2)), false);
		helper.assertBlockPresent(Blocks.AIR, POS.above(2));
		helper.assertBlockPresent(block, POS.above());
		helper.succeed();
	}

	@GameTest
	public void tallPlantsNeedRoom(GameTestHelper helper) {
		soil(helper);
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var block = plant(Variety.MONSTERA_DELICIOSA);
		var young = block.defaultBlockState().setValue(PlantBlock.AGE, 2);
		helper.setBlock(POS, young);
		helper.setBlock(POS.above(), Blocks.GLASS);
		growUp(helper, block, pos);
		helper.assertValueEqual(level.getBlockState(pos).getValue(PlantBlock.AGE), 2, "age under a low roof");
		// En un tutor no le hace falta.
		helper.setBlock(POS.north(), ModBlocks.MOSS_POLE);
		growUp(helper, block, pos);
		helper.assertValueEqual(level.getBlockState(pos).getValue(PlantBlock.AGE), 3, "age on a pole");
		helper.setBlock(POS.north(), Blocks.AIR);
		helper.setBlock(POS, young);
		helper.setBlock(POS.above(), Blocks.AIR);
		growUp(helper, block, pos);
		helper.assertValueEqual(level.getBlockState(pos).getValue(PlantBlock.AGE), 3, "age with room");
		helper.succeed();
	}

	@GameTest
	public void creepersSpreadWithLimit(GameTestHelper helper) {
		soil(helper);
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var block = plant(Variety.PHILODENDRON_GLORIOSUM);
		helper.setBlock(POS, adult(Variety.PHILODENDRON_GLORIOSUM));
		for (int i = 0; i < 200; i++) {
			block.grow(level.getBlockState(pos), level, pos, level.getRandom());
		}
		int plants = 0;
		for (BlockPos near : BlockPos.betweenClosed(pos.offset(-3, -1, -3), pos.offset(3, 1, 3))) {
			plants += level.getBlockState(near).is(block) ? 1 : 0;
		}
		// Ella y los cuatro lados.
		helper.assertValueEqual(plants, 5, "plants around");
		helper.succeed();
	}

	@GameTest
	public void cuttingsKeepVariegation(GameTestHelper helper) {
		soil(helper);
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var block = (VariegatedPlantBlock) plant(Variety.MONSTERA_DELICIOSA_ALBO);
		var ghost = adult(Variety.MONSTERA_DELICIOSA_ALBO).setValue(VariegatedPlantBlock.VARIEGATION, 2);
		helper.setBlock(POS, ghost);
		var drop = Block.getDrops(ghost, level, pos, null, null, ItemStack.EMPTY).getFirst();
		helper.assertValueEqual(drop.get(DataComponents.BLOCK_STATE).get(VariegatedPlantBlock.VARIEGATION), 2, "variegation of the drop");
		block.prune(level, pos);
		helper.assertValueEqual(level.getBlockState(pos), ghost.setValue(PlantBlock.AGE, 1), "a pruned ghost");
		helper.assertTrue(dropped(helper).stream().anyMatch(s -> s.is(block.asItem())), "no cutting");
		// Colocar el esqueje conserva lo que lleva guardado.
		helper.setBlock(POS, Blocks.AIR);
		var player = helper.makeMockServerPlayerInLevel();
		player.setItemInHand(InteractionHand.MAIN_HAND, drop.copy());
		drop.getItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, ground(pos)));
		helper.assertValueEqual(level.getBlockState(pos).getValue(VariegatedPlantBlock.VARIEGATION), 2, "variegation when placed");
		player.discard();
		helper.succeed();
	}

	/** Una trepadora de tres bloques en su tutor, cultivada. */
	private static void climber(GameTestHelper helper, Variety variety) {
		soil(helper);
		for (int y = 0; y < 3; y++) {
			helper.setBlock(POS.north().above(y), ModBlocks.MOSS_POLE);
		}
		for (int y = 0; y < 3; y++) {
			helper.setBlock(POS.above(y), adult(variety).setValue(ClimbingPlantBlock.SUPPORT, Support.NORTH));
		}
		plant(variety).tend(helper.getLevel(), helper.absolutePos(POS));
	}

	private static int count(GameTestHelper helper, ItemLike item) {
		return dropped(helper).stream().filter(s -> s.is(item.asItem())).mapToInt(ItemStack::getCount).sum();
	}

	/** Clic con las tijeras en la planta. Devuelve lo que se gastan. */
	private static int shear(GameTestHelper helper, BlockPos at) {
		var level = helper.getLevel();
		var pos = helper.absolutePos(at);
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		var shears = new ItemStack(Items.SHEARS);
		player.setItemInHand(InteractionHand.MAIN_HAND, shears);
		level.getBlockState(pos).useItemOn(shears, level, player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
		player.discard();
		return shears.getDamageValue();
	}

	@GameTest
	public void cuttingAClimberAtTheBottomTakesItAll(GameTestHelper helper) {
		climber(helper, Variety.MONSTERA_DELICIOSA);
		helper.assertValueEqual(shear(helper, POS), 1, "shears used");
		helper.assertBlockPresent(Blocks.AIR, POS.above());
		helper.assertBlockPresent(Blocks.AIR, POS.above(2));
		helper.assertValueEqual(helper.getBlockState(POS).getValue(PlantBlock.AGE), 1, "age of the stump");
		helper.assertValueEqual(count(helper, plant(Variety.MONSTERA_DELICIOSA)), 3, "cuttings");
		// Vuelve a crecer y a trepar.
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var block = plant(Variety.MONSTERA_DELICIOSA);
		for (int i = 0; i < 40; i++) {
			block.grow(level.getBlockState(pos), level, pos, level.getRandom());
		}
		helper.assertBlockPresent(block, POS.above());
		helper.succeed();
	}

	@GameTest
	public void cuttingAClimberHigherKeepsWhatIsBelow(GameTestHelper helper) {
		climber(helper, Variety.MONSTERA_DELICIOSA);
		// Un tramo recien salido tambien se corta.
		helper.setBlock(POS.above(2), helper.getBlockState(POS.above(2)).setValue(PlantBlock.AGE, 0));
		shear(helper, POS.above(2));
		helper.assertBlockPresent(Blocks.AIR, POS.above(2));
		helper.assertBlockPresent(plant(Variety.MONSTERA_DELICIOSA), POS.above());
		helper.assertValueEqual(count(helper, plant(Variety.MONSTERA_DELICIOSA)), 1, "cuttings from the top");
		shear(helper, POS.above());
		helper.assertBlockPresent(Blocks.AIR, POS.above());
		helper.assertValueEqual(helper.getBlockState(POS).getValue(PlantBlock.AGE), 3, "age at the bottom");
		helper.assertValueEqual(count(helper, plant(Variety.MONSTERA_DELICIOSA)), 2, "cuttings from the middle");
		helper.succeed();
	}

	/** Las que se quedaron flotando con la version anterior: un corte abajo las quita. */
	@GameTest
	public void cuttingClearsPiecesLeftInTheAir(GameTestHelper helper) {
		climber(helper, Variety.MONSTERA_DELICIOSA);
		helper.setBlock(POS, helper.getBlockState(POS).setValue(PlantBlock.AGE, 1));
		shear(helper, POS);
		helper.assertBlockPresent(Blocks.AIR, POS.above());
		helper.assertValueEqual(helper.getBlockState(POS).getValue(PlantBlock.AGE), 1, "age of the stump");
		helper.assertValueEqual(count(helper, plant(Variety.MONSTERA_DELICIOSA)), 2, "cuttings");
		helper.succeed();
	}

	/** Arrancar la base a mano tampoco deja nada en el aire. */
	@GameTest
	public void breakingTheBottomBringsItAllDown(GameTestHelper helper) {
		climber(helper, Variety.MONSTERA_DELICIOSA);
		helper.getLevel().destroyBlock(helper.absolutePos(POS), true);
		for (int y = 0; y < 3; y++) {
			helper.assertBlockPresent(Blocks.AIR, POS.above(y));
		}
		helper.assertValueEqual(count(helper, plant(Variety.MONSTERA_DELICIOSA)), 3, "cuttings");
		helper.succeed();
	}

	@GameTest
	public void everyPlantCanBeCut(GameTestHelper helper) {
		soil(helper);
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		for (Variety variety : Variety.values()) {
			for (int age = 0; age <= PlantBlock.ADULT; age++) {
				helper.setBlock(POS, Blocks.AIR);
				helper.setBlock(POS, adult(variety).setValue(PlantBlock.AGE, age).setValue(PlantBlock.BLOOM, age == PlantBlock.ADULT && variety.flowers() ? Bloom.FRUIT : Bloom.NONE));
				boolean grown = age >= 2;
				String name = variety + " at age " + age;
				helper.assertValueEqual(shear(helper, POS), grown ? 1 : 0, "shears used on " + name);
				helper.assertValueEqual(count(helper, plant(variety)), grown ? 1 : 0, "cuttings of " + name);
				var left = level.getBlockState(pos);
				helper.assertValueEqual(left.getValue(PlantBlock.AGE), Math.min(age, 1), "age left of " + name);
				helper.assertValueEqual(left.getValue(PlantBlock.BLOOM), Bloom.NONE, "bloom left of " + name);
				helper.assertTrue(Arrays.stream(plant(variety).leaves(left, level, pos)).allMatch(leaf -> Leaves.age(leaf) <= 1), "big leaves left on " + name);
				if (age == PlantBlock.ADULT && variety.flowers()) {
					helper.assertTrue(count(helper, ModItems.SEEDS) >= 2, "fruit lost with " + name);
				}
				level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(4)).forEach(ItemEntity::discard);
			}
		}
		helper.succeed();
	}

	/** Cortar no cambia los colores de la que queda, y una albina pequena no se corta, como las demas. */
	@GameTest
	public void cuttingVariegatedPlants(GameTestHelper helper) {
		soil(helper);
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var albo = adult(Variety.MONSTERA_DELICIOSA_ALBO);
		for (int i = 0; i < 60; i++) {
			helper.setBlock(POS, albo);
			plant(Variety.MONSTERA_DELICIOSA_ALBO).prune(level, pos);
			helper.assertValueEqual(level.getBlockState(pos).getValue(VariegatedPlantBlock.VARIEGATION), 1, "variegation left");
		}
		level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(4)).forEach(ItemEntity::discard);
		helper.setBlock(POS, albo.setValue(PlantBlock.AGE, 0).setValue(VariegatedPlantBlock.VARIEGATION, 2));
		shear(helper, POS);
		helper.assertValueEqual(level.getBlockState(pos).getValue(VariegatedPlantBlock.VARIEGATION), 2, "a small ghost");
		helper.assertValueEqual(level.getBlockState(pos).getValue(PlantBlock.AGE), 0, "age of a small ghost");
		helper.assertValueEqual(count(helper, plant(Variety.MONSTERA_DELICIOSA_ALBO)), 0, "free cuttings");
		helper.succeed();
	}

	/** Hojas nuevas de una planta a medias: casi siempre igual, a veces mas verde y rara vez blanca. De adulta, siempre igual. */
	@GameTest
	public void variegationIsUnstable(GameTestHelper helper) {
		soil(helper);
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var albo = plant(Variety.MONSTERA_DELICIOSA_ALBO);
		int[] seen = new int[3];
		for (int i = 0; i < 1000; i++) {
			albo.grow(albo.defaultBlockState(), level, pos, level.getRandom());
			seen[level.getBlockState(pos).getValue(VariegatedPlantBlock.VARIEGATION)]++;
		}
		helper.assertTrue(seen[0] > 40 && seen[2] > 3 && seen[0] > seen[2] && seen[1] > 840, "shifts: " + seen[0] + " " + seen[1] + " " + seen[2]);
		for (int variegation = 0; variegation < 3; variegation++) {
			var grown = adult(Variety.MONSTERA_DELICIOSA_ALBO).setValue(VariegatedPlantBlock.VARIEGATION, variegation);
			helper.setBlock(POS, grown);
			for (int i = 0; i < 300; i++) {
				albo.grow(level.getBlockState(pos), level, pos, level.getRandom());
				helper.assertValueEqual(level.getBlockState(pos), grown, "an adult after " + i + " leaves");
			}
		}
		helper.succeed();
	}

	@GameTest
	public void crossingGivesHybridSeeds(GameTestHelper helper) {
		soil(helper);
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var block = plant(Variety.PHILODENDRON_GLORIOSUM);
		var flower = adult(Variety.PHILODENDRON_GLORIOSUM).setValue(PlantBlock.BLOOM, Bloom.FLOWER);
		helper.setBlock(POS, flower);
		helper.assertTrue(!block.pollinate(flower, level, pos, Variety.MONSTERA_DELICIOSA), "crossed with another genus");
		helper.assertTrue(!block.pollinate(flower, level, pos, Variety.PHILODENDRON_VERRUCOSUM), "crossed with an incompatible species");
		helper.assertTrue(block.pollinate(flower, level, pos, Variety.PHILODENDRON_MELANOCHRYSUM), "not crossed");
		// El cruce sobrevive a guardar y cargar.
		var saved = level.getBlockEntity(pos).saveWithFullMetadata(level.registryAccess());
		var loaded = (PlantBlockEntity) BlockEntity.loadStatic(pos, level.getBlockState(pos), saved, level.registryAccess());
		helper.assertValueEqual(loaded.seeds(), Variety.PHILODENDRON_GLORIOUS, "saved cross");
		var fruit = level.getBlockState(pos).setValue(PlantBlock.BLOOM, Bloom.FRUIT);
		helper.setBlock(POS, fruit);
		block.harvest(fruit, level, pos);
		var seeds = dropped(helper).stream().filter(s -> s.is(ModItems.SEEDS)).findFirst().orElseThrow();
		helper.assertValueEqual(VarietyItem.variety(seeds), Variety.PHILODENDRON_GLORIOUS, "seeds");
		helper.assertValueEqual(level.getBlockState(pos).getValue(PlantBlock.BLOOM), Bloom.NONE, "bloom after harvest");
		helper.succeed();
	}

	/** Los mismos gestos que hace un jugador: cepillo, polen y sembrar. */
	@GameTest
	public void toolsWorkByHand(GameTestHelper helper) {
		soil(helper);
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		var flower = adult(Variety.ANTHURIUM_CLARINERVIUM).setValue(PlantBlock.BLOOM, Bloom.FLOWER);
		var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
		helper.setBlock(POS, flower);
		flower.useItemOn(new ItemStack(Items.BRUSH), level, player, InteractionHand.MAIN_HAND, hit);
		helper.assertValueEqual(level.getBlockState(pos).getValue(PlantBlock.BLOOM), Bloom.NONE, "flower spent");
		var pollen = dropped(helper).stream().filter(s -> s.is(ModItems.POLLEN)).findFirst().orElseThrow().copy();
		helper.setBlock(POS, flower);
		flower.useItemOn(pollen, level, player, InteractionHand.MAIN_HAND, hit);
		helper.assertValueEqual(level.getBlockState(pos).getValue(PlantBlock.BLOOM), Bloom.POLLINATED, "pollinated");
		helper.assertTrue(pollen.isEmpty(), "pollen spent");
		helper.setBlock(POS, Blocks.AIR);
		player.setItemInHand(InteractionHand.MAIN_HAND, VarietyItem.of(ModItems.SEEDS, Variety.ALOCASIA_REGINULA, 2));
		ModItems.SEEDS.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, ground(pos)));
		helper.assertBlockPresent(plant(Variety.ALOCASIA_REGINULA), POS);
		helper.assertTrue(((PlantBlockEntity) level.getBlockEntity(pos)).care().tended(), "a sown plant needs care");
		helper.assertValueEqual(player.getMainHandItem().getCount(), 1, "seeds left");
		player.discard();
		helper.succeed();
	}

	@GameTest
	public void seedsRarelyMutate(GameTestHelper helper) {
		var random = RandomSource.create(42);
		int mutated = 0;
		int kept = 0;
		for (int i = 0; i < 20000; i++) {
			mutated += Variety.MONSTERA_DELICIOSA.sow(random) != Variety.MONSTERA_DELICIOSA ? 1 : 0;
			kept += Variety.MONSTERA_DELICIOSA_ALBO.sow(random) == Variety.MONSTERA_DELICIOSA_ALBO ? 1 : 0;
		}
		helper.assertTrue(mutated > 60 && mutated < 145, "mutations in 20000: " + mutated);
		helper.assertTrue(kept > 850 && kept < 1150, "kept in 20000: " + kept);
		helper.succeed();
	}

	/** La luz va en otro hilo y aqui los ticks vuelan: contar ticks no basta, hay que esperar a que acabe. */
	private static void settleLight(ServerLevel level, BlockPos pos) {
		var engine = level.getChunkSource().getLightEngine();
		var done = engine.waitForPendingTasks(pos.getX() >> 4, pos.getZ() >> 4).orTimeout(20, TimeUnit.SECONDS);
		while (!done.isDone()) {
			engine.tryScheduleUpdate();
			LockSupport.parkNanos(1_000_000);
		}
		done.join();
	}

	@GameTest
	public void waterMakesTheAirHumid(GameTestHelper helper) {
		soil(helper);
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var variety = Variety.ANTHURIUM_CLARINERVIUM;
		helper.setBlock(POS, plant(variety).defaultBlockState());
		settleLight(level, pos);
		helper.assertValueEqual(Health.of(level, pos, variety), Health.SUNBURNT, "in the open");
		// El techo da luz, como un invernadero.
		helper.setBlock(POS.above(), Blocks.GLOWSTONE);
		settleLight(level, pos);
		helper.assertValueEqual(Health.of(level, pos, variety), Health.DRY, "without water");
		helper.setBlock(new BlockPos(1, 1, 3), Blocks.WATER);
		helper.assertValueEqual(Health.of(level, pos, variety), Health.GOOD, "with water");
		helper.succeed();
	}

	/** Las duras crecen bien sin agua cerca; los helechos no echan flor. */
	@GameTest
	public void hardyPlantsDoNotMindDryAir(GameTestHelper helper) {
		soil(helper);
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		helper.setBlock(POS.above(3), Blocks.GLOWSTONE);
		settleLight(level, pos);
		helper.assertValueEqual(Health.of(level, pos, Variety.CRASSULA_OVATA), Health.GOOD, "succulent in dry air");
		helper.assertValueEqual(Health.of(level, pos, Variety.NEPHROLEPIS_EXALTATA), Health.DRY, "fern in dry air");
		helper.assertTrue(!Variety.NEPHROLEPIS_EXALTATA.flowers() && Variety.CRASSULA_OVATA.flowers(), "ferns have no flowers");
		helper.succeed();
	}

	@GameTest
	public void plantsLiveInPlanters(GameTestHelper helper) {
		helper.setBlock(POS.below(), ModBlocks.POT);
		for (Variety variety : Variety.values()) {
			helper.assertTrue(adult(variety).canSurvive(helper.getLevel(), helper.absolutePos(POS)), "not in a planter: " + variety);
		}
		helper.succeed();
	}

	/** De esqueje a adulta: la mayoria siguen a medias, algunas se van al verde y muy pocas a blancas. Y las blancas tambien crecen. */
	@GameTest
	public void variegationSettles(GameTestHelper helper) {
		soil(helper);
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var albo = plant(Variety.MONSTERA_DELICIOSA_ALBO);
		int[] seen = new int[3];
		for (int i = 0; i < 1000; i++) {
			helper.setBlock(POS, Blocks.AIR);
			helper.setBlock(POS, albo);
			for (int leaf = 0; leaf < 30 && level.getBlockState(pos).getValue(PlantBlock.AGE) < PlantBlock.ADULT; leaf++) {
				albo.grow(level.getBlockState(pos), level, pos, level.getRandom());
			}
			helper.assertValueEqual(level.getBlockState(pos).getValue(PlantBlock.AGE), PlantBlock.ADULT, "age");
			seen[level.getBlockState(pos).getValue(VariegatedPlantBlock.VARIEGATION)]++;
		}
		System.out.println("ALBO de adultas: casi verdes " + seen[0] + ", a medias " + seen[1] + ", albinas " + seen[2]);
		helper.assertTrue(seen[1] > seen[0] && seen[0] > seen[2] && seen[2] > 20, "adults: " + seen[0] + " " + seen[1] + " " + seen[2]);
		helper.succeed();
	}

	/** Una etiqueta le pone nombre, y lo conserva al moverla, al cortarla y al guardar. */
	@GameTest
	public void plantsHaveNames(GameTestHelper helper) {
		soil(helper);
		var level = helper.getLevel();
		var pos = helper.absolutePos(POS);
		var block = plant(Variety.FICUS_LYRATA);
		helper.setBlock(POS, adult(Variety.FICUS_LYRATA));
		block.tend(level, pos);
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
		var tag = new ItemStack(Items.NAME_TAG, 2);
		player.setItemInHand(InteractionHand.MAIN_HAND, tag);
		player.gameMode.useItemOn(player, level, tag, InteractionHand.MAIN_HAND, ground(pos).withPosition(pos));
		helper.assertTrue(block.name(level, pos) == null && tag.getCount() == 2, "a blank tag was used");
		tag.set(DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Paco"));
		player.gameMode.useItemOn(player, level, tag, InteractionHand.MAIN_HAND, ground(pos).withPosition(pos));
		helper.assertTrue(block.name(level, pos) != null && block.name(level, pos).getString().equals("Paco") && tag.getCount() == 1, "no name");
		block.prune(level, pos);
		helper.assertTrue(block.name(level, pos) != null, "lost when pruned");
		var saved = level.getBlockEntity(pos).saveWithFullMetadata(level.registryAccess());
		helper.assertValueEqual(((PlantBlockEntity) BlockEntity.loadStatic(pos, level.getBlockState(pos), saved, level.registryAccess())).name().getString(), "Paco", "saved name");
		var planted = es.hinata.araceae.plant.Planted.lift(level, pos, false);
		helper.assertValueEqual(es.hinata.araceae.item.PlantedItem.of(planted).getHoverName().getString(), "Paco", "name in the hand");
		planted.place(level, pos);
		helper.assertTrue(block.name(level, pos) != null, "lost when moved");
		player.discard();
		helper.succeed();
	}

	/** Los medidores de luz de los mundos de antes son ahora medidores de plantas. */
	@GameTest
	public void oldLightMetersStillWork(GameTestHelper helper) {
		var ops = helper.getLevel().registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
		var old = new net.minecraft.nbt.CompoundTag();
		old.putString("id", "araceae:light_meter");
		old.putInt("count", 1);
		helper.assertTrue(ItemStack.CODEC.parse(ops, old).getOrThrow().is(ModItems.METER), "lost the light meter");
		helper.succeed();
	}

	@GameTest
	public void recipesAndWorldgenLoad(GameTestHelper helper) {
		var server = helper.getLevel().getServer();
		for (String name : ModBlocks.POTS.keySet()) {
			helper.assertTrue(server.getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, Araceae.id(name))).isPresent(), "missing recipe " + name);
		}
		for (String name : List.of("moss_pole", "planter", "monstera_deliciosa_thai", "watering_can", "soap", "guide", "plant_meter")) {
			helper.assertTrue(server.getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, Araceae.id(name))).isPresent(), "missing recipe " + name);
		}
		var features = server.registryAccess().lookupOrThrow(Registries.PLACED_FEATURE);
		var biomes = server.registryAccess().lookupOrThrow(Registries.BIOME);
		for (String place : ModWorldgen.PLACES) {
			var here = features.getOrThrow(ResourceKey.create(Registries.PLACED_FEATURE, Araceae.id("wild_" + place))).value();
			var tag = biomes.getOrThrow(TagKey.create(Registries.BIOME, Araceae.id("wild_" + place)));
			helper.assertTrue(tag.size() > 0, place + " has no biomes");
			tag.forEach(biome -> helper.assertTrue(biome.value().getGenerationSettings().hasFeature(here), place + " has no plants in " + biome));
			helper.assertTrue(!biomes.getOrThrow(Biomes.PLAINS).value().getGenerationSettings().hasFeature(here), "plains have " + place);
		}
		helper.succeed();
	}
}
