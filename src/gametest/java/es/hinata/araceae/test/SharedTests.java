package es.hinata.araceae.test;

import es.hinata.araceae.item.SubstrateItem;
import es.hinata.araceae.menu.PottingMenu;
import es.hinata.araceae.plant.DripTankBlock;
import es.hinata.araceae.plant.Ingredient;
import es.hinata.araceae.plant.Mix;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.PlantBlockEntity;
import es.hinata.araceae.plant.PotBlock;
import es.hinata.araceae.plant.PotBlockEntity;
import es.hinata.araceae.plant.PottingTableBlock;
import es.hinata.araceae.plant.Soil;
import es.hinata.araceae.plant.Variety;
import es.hinata.araceae.registry.ModBlocks;
import es.hinata.araceae.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Varios jugadores en el mismo jardin, quitandose las cosas de las manos: nada se duplica ni se pierde. */
public final class SharedTests {
	private static final BlockPos CENTER = new BlockPos(3, 2, 3);
	private static final int PLAYERS = 4;
	private static final int NAMED = 6;

	private static AABB area(GameTestHelper helper) {
		return new AABB(helper.absolutePos(CENTER)).inflate(9, 12, 9);
	}

	/** Todo lo que hay en el mundo, en el suelo y en los bolsillos. Los sacos cuentan tambien dentro de las macetas, y las macetas dentro de las plantas en la mano. */
	private static Map<String, Integer> inventory(GameTestHelper helper, List<ServerPlayer> players) {
		var level = helper.getLevel();
		var found = new TreeMap<String, Integer>();
		List<ItemStack> stacks = new ArrayList<>();
		level.getEntitiesOfClass(ItemEntity.class, area(helper), ItemEntity::isAlive).forEach(item -> stacks.add(item.getItem()));
		for (var player : players) {
			stacks.addAll(player.getInventory().getNonEquipmentItems());
			stacks.add(player.getOffhandItem());
			if (player.containerMenu instanceof PottingMenu menu) {
				menu.scoops().forEach(scoop -> found.merge("scoop " + scoop, 1, Integer::sum));
			}
		}
		for (ItemStack stack : stacks) {
			if (stack.isEmpty()) {
				continue;
			}
			var planted = stack.get(ModItems.CONTENTS);
			if (planted != null) {
				planted.pot().ifPresent(pot -> found.merge("pot", stack.getCount(), Integer::sum));
				planted.mix().ifPresent(mix -> found.merge("bag", stack.getCount(), Integer::sum));
				if (planted.name() != null) {
					found.merge("name " + planted.name().getString(), stack.getCount(), Integer::sum);
				}
			} else if (PotBlock.isPot(stack)) {
				found.merge("pot", stack.getCount(), Integer::sum);
			} else if (stack.is(ModItems.SUBSTRATE)) {
				found.merge("bag", stack.getCount(), Integer::sum);
			} else if (stack.is(ModBlocks.MOSS_POLE.asItem())) {
				found.merge("pole", stack.getCount(), Integer::sum);
			} else if (stack.is(ModItems.DRIP_TANK)) {
				found.merge("tank", stack.getCount(), Integer::sum);
			} else if (stack.is(ModItems.POTTING_TABLE)) {
				found.merge("table", stack.getCount(), Integer::sum);
			} else if (stack.is(Items.BUCKET) || stack.is(Items.WATER_BUCKET)) {
				found.merge("bucket", stack.getCount(), Integer::sum);
			} else {
				for (Ingredient each : Ingredient.values()) {
					if (each.matches(stack)) {
						found.merge("scoop " + each, stack.getCount(), Integer::sum);
					}
				}
			}
		}
		var center = helper.absolutePos(CENTER);
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-6, -4, -6), center.offset(6, 9, 6))) {
			var state = level.getBlockState(pos);
			if (state.getBlock() instanceof PotBlock) {
				found.merge("pot", 1, Integer::sum);
				if (level.getBlockEntity(pos) instanceof PotBlockEntity pot && pot.mix() != null) {
					found.merge("bag", 1, Integer::sum);
				}
			} else if (state.is(ModBlocks.MOSS_POLE)) {
				found.merge("pole", 1, Integer::sum);
			} else if (state.is(ModBlocks.DRIP_TANK)) {
				found.merge("tank", 1, Integer::sum);
			} else if (state.is(ModBlocks.POTTING_TABLE) && state.getValue(PottingTableBlock.PART) != PottingTableBlock.Part.RIGHT) {
				found.merge("table", 1, Integer::sum);
			} else if (state.getBlock() instanceof PlantBlock && level.getBlockEntity(pos) instanceof PlantBlockEntity plant && plant.name() != null) {
				found.merge("name " + plant.name().getString(), 1, Integer::sum);
			}
		}
		return found;
	}

	private static int of(Map<String, Integer> found, String what) {
		return found.getOrDefault(what, 0);
	}

	/** Sesenta partidas cortas: cuatro jugadores hacen de todo en las mismas macetas, la misma mesa y el mismo deposito, y se cuenta tras cada cosa. */
	@GameTest(maxTicks = 600)
	public void nothingIsLostBetweenSeveral(GameTestHelper helper) {
		var level = helper.getLevel();
		int lifted = 0;
		int mixed = 0;
		for (int round = 0; round < 60; round++) {
			var random = RandomSource.create(1000 + round);
			for (BlockPos pos : BlockPos.betweenClosed(0, 1, 0, 6, 8, 6)) {
				level.setBlock(helper.absolutePos(pos), (pos.getY() == 1 ? Blocks.GRASS_BLOCK : Blocks.AIR).defaultBlockState(), net.minecraft.world.level.block.Block.UPDATE_ALL | net.minecraft.world.level.block.Block.UPDATE_SUPPRESS_DROPS);
			}
			level.getEntitiesOfClass(ItemEntity.class, area(helper)).forEach(ItemEntity::discard);
			var players = new ArrayList<ServerPlayer>();
			for (int i = 0; i < PLAYERS; i++) {
				var player = helper.makeMockServerPlayerInLevel();
				player.setGameMode(GameType.SURVIVAL);
				var at = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(i % 2 * 6, 2, i / 2 * 6)));
				player.snapTo(at.x, at.y, at.z);
				var bag = player.getInventory();
				// El primer hueco, vacio, para levantar plantas.
				ItemStack[] kit = {ItemStack.EMPTY, new ItemStack(Items.IRON_SHOVEL), new ItemStack(Items.SHEARS), new ItemStack(ModBlocks.POTS.get(i % 2 == 0 ? "white_pot" : "stand_pot"), 2), SubstrateItem.of(Soil.values()[i].recipe(), 3),
						new ItemStack(ModBlocks.MOSS_POLE, 2), new ItemStack(Items.WATER_BUCKET), new ItemStack(i == 0 ? ModItems.DRIP_TANK : i == 1 ? ModItems.POTTING_TABLE : ModItems.WATERING_CAN), new ItemStack(ModItems.METER)};
				for (int slot = 0; slot < kit.length; slot++) {
					bag.setItem(slot, kit[slot]);
				}
				bag.setItem(20, new ItemStack(ModItems.PERLITE, 12));
				bag.setItem(21, new ItemStack(ModItems.BARK, 12));
				players.add(player);
			}
			for (int i = 0; i < NAMED; i++) {
				var at = new BlockPos(1 + i % 3 * 2, 2, 2 + i / 3 * 2);
				var variety = new Variety[] {Variety.MONSTERA_DELICIOSA, Variety.PILEA_PEPEROMIOIDES, Variety.MONSTERA_DELICIOSA_ALBO}[i % 3];
				helper.setBlock(at, i < 3 ? ModBlocks.POT : ModBlocks.POTS.get("face_pot"));
				PotBlock.fill(level, helper.absolutePos(at), Soil.AROID.recipe());
				var plant = ModBlocks.PLANTS.get(variety);
				helper.setBlock(at.above(), plant.defaultBlockState().setValue(PlantBlock.AGE, 3));
				plant.tend(level, helper.absolutePos(at.above()));
				((PlantBlockEntity) level.getBlockEntity(helper.absolutePos(at.above()))).setName(Component.literal("n" + i));
			}
			helper.setBlock(new BlockPos(3, 2, 6), ModBlocks.POTTING_TABLE);
			helper.setBlock(new BlockPos(3, 2, 0), ModBlocks.DRIP_TANK.defaultBlockState().setValue(DripTankBlock.WATER, 20));
			var start = inventory(helper, players);
			var before = start;
			int made = 0;
			for (int step = 0; step < 400; step++) {
				var player = players.get(random.nextInt(PLAYERS));
				// Casi siempre donde hay algo, para que se peleen por ello.
				int spot = random.nextInt(NAMED + 2);
				var at = helper.absolutePos(random.nextInt(3) == 0 ? new BlockPos(random.nextInt(7), 1 + random.nextInt(4), random.nextInt(7))
						: spot < NAMED ? new BlockPos(1 + spot % 3 * 2, 2 + random.nextInt(2), 2 + spot / 3 * 2) : new BlockPos(3, 2, spot == NAMED ? 6 : 0));
				boolean busy = player.containerMenu instanceof PottingMenu;
				var state = level.getBlockState(at);
				int does = random.nextInt(100);
				String what;
				boolean broke = false;
				if (player.containerMenu instanceof PottingMenu menu && does < 88) {
					// Con el cuenco lleno se remueve hasta el final, o se abandona.
					int button = menu.scoops().size() == Mix.SCOOPS ? PottingMenu.STIR : random.nextInt(8) == 0 ? PottingMenu.EMPTY_BOWL : random.nextBoolean() ? Ingredient.PERLITE.ordinal() : Ingredient.BARK.ordinal();
					int was = menu.made();
					for (int i = 0; i < (button == PottingMenu.STIR ? PottingMenu.STIRS : 1); i++) {
						menu.clickMenuButton(player, button);
					}
					made += menu.made() - was;
					what = "button " + button;
				} else if (!busy && does < 6 || does == 88) {
					player.closeContainer();
					player.getInventory().setSelectedSlot(random.nextInt(9));
					if (state.getBlock() instanceof PlantBlock || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT_PATH) || state.isAir()) {
						what = "nothing";
					} else {
						broke = level.getBlockState(at.above()).getBlock() instanceof PlantBlock;
						what = "breaking " + state;
						player.gameMode.destroyBlock(at);
					}
				} else if (!busy && does < 12 || does == 89) {
					player.getInventory().setSelectedSlot(random.nextInt(9));
					what = "dropping " + player.getMainHandItem();
					player.drop(player.getInventory().removeItem(player.getInventory().getSelectedSlot(), 64), false, Prediction.SERVER_ONLY);
				} else if (!busy && does < 30 || does == 90) {
					what = "picking up";
					for (var item : level.getEntitiesOfClass(ItemEntity.class, area(helper), ItemEntity::isAlive)) {
						if (random.nextInt(3) == 0 && player.getInventory().add(item.getItem())) {
							item.discard();
						}
					}
				} else {
					if (random.nextBoolean()) {
						player.closeContainer();
					}
					player.getInventory().setSelectedSlot(random.nextInt(3) == 0 ? 0 : random.nextInt(9));
					player.setShiftKeyDown(random.nextBoolean());
					var stack = player.getMainHandItem();
					var side = Direction.values()[random.nextInt(6)];
					what = "using " + stack + " on " + state + " crouching " + player.isShiftKeyDown();
					player.gameMode.useItemOn(player, level, stack, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at).add(side.getUnitVec3().scale(0.5)), side, at, false));
					player.setShiftKeyDown(false);
					lifted += player.getMainHandItem().is(ModItems.PLANTED) && !stack.is(ModItems.PLANTED) ? 1 : 0;
				}
				var now = inventory(helper, players);
				String where = "round " + round + " step " + step + ", after " + what + " at " + at + ": ";
				for (String each : new String[] {"pot", "pole", "tank", "table", "bucket"}) {
					helper.assertValueEqual(of(now, each), of(start, each), where + each);
				}
				helper.assertValueEqual(of(now, "bag"), of(start, "bag") + made * PottingMenu.BATCH, where + "bags");
				for (Ingredient each : new Ingredient[] {Ingredient.PERLITE, Ingredient.BARK}) {
					// Al llenar una maceta se gasta un saco, pero sigue dentro.
					int spent = of(start, "scoop " + each) - of(now, "scoop " + each);
					helper.assertTrue(spent >= 0 && spent <= made * Mix.SCOOPS, where + each + " spent " + spent + " in " + made);
				}
				helper.assertValueEqual(of(start, "scoop PERLITE") + of(start, "scoop BARK") - of(now, "scoop PERLITE") - of(now, "scoop BARK"), made * Mix.SCOOPS, where + "scoops");
				for (int i = 0; i < NAMED; i++) {
					int plants = of(now, "name n" + i);
					int had = of(before, "name n" + i);
					helper.assertTrue(plants == had || broke && plants < had, where + "plants called n" + i + " went from " + had + " to " + plants);
				}
				before = now;
			}
			mixed += made;
			players.forEach(player -> {
				player.closeContainer();
				player.discard();
			});
		}
		level.getEntitiesOfClass(ItemEntity.class, area(helper)).forEach(ItemEntity::discard);
		System.out.println("COMPARTIDO levantadas " + lifted + ", tandas " + mixed);
		helper.assertTrue(lifted > 50 && mixed > 20, "too little happened: " + lifted + " lifted, " + mixed + " mixed");
		helper.succeed();
	}
}
