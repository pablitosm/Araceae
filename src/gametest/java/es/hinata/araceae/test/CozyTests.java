package es.hinata.araceae.test;

import es.hinata.araceae.plant.Look;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.Variety;
import es.hinata.araceae.registry.ModBlocks;
import es.hinata.araceae.world.CozyCorner;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** El rincon acogedor: hacen falta varias distintas, tuyas y con buena cara. */
public final class CozyTests {
	private static void plant(GameTestHelper helper, int x, Variety variety, boolean tended) {
		var pos = new BlockPos(x, 2, 1);
		helper.setBlock(pos.below(), Blocks.GRASS_BLOCK);
		helper.setBlock(pos, ModBlocks.PLANTS.get(variety));
		if (tended) {
			ModBlocks.PLANTS.get(variety).tend(helper.getLevel(), helper.absolutePos(pos));
		}
	}

	@GameTest
	public void plantsMakeACozyCorner(GameTestHelper helper) {
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		var at = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(3, 2, 3)));
		player.snapTo(at.x, at.y, at.z);
		player.setHealth(10);
		for (int x = 1; x <= 5; x++) {
			plant(helper, x, Variety.ALOE_VERA, true);
		}
		CozyCorner.rest(player);
		helper.assertTrue(player.getHealth() == 10 && !player.hasEffect(CozyCorner.COZY), "five of the same are enough");
		for (int x = 1; x <= 5; x++) {
			plant(helper, x, Variety.values()[x], x < 5);
		}
		CozyCorner.rest(player);
		helper.assertTrue(player.getHealth() == 10, "a wild one counts");
		plant(helper, 5, Variety.values()[5], true);
		CozyCorner.rest(player);
		helper.assertTrue(player.getHealth() == 11 && player.hasEffect(CozyCorner.COZY), "no cozy corner: " + player.getHealth());
		// Las que cuelgan de un techo alto tambien, hasta el borde; mas alla no.
		player.setHealth(10);
		for (int up : new int[] {5, 6}) {
			player.snapTo(at.x, at.y - up, at.z);
			player.setHealth(10);
			CozyCorner.rest(player);
			helper.assertValueEqual(player.getHealth(), up == 5 ? 11F : 10F, "plants " + up + " blocks above");
		}
		player.snapTo(at.x, at.y, at.z);
		player.setHealth(11);
		var first = new BlockPos(1, 2, 1);
		helper.setBlock(first, helper.getBlockState(first).setValue(PlantBlock.LOOK, Look.WILTED));
		CozyCorner.rest(player);
		helper.assertTrue(player.getHealth() == 11, "a limp one counts");
		player.discard();
		helper.succeed();
	}

	/** Cuantas mas distintas, mas visitas y sus logros; curar, cura lo mismo. */
	@GameTest
	public void morePlantsBringVisitors(GameTestHelper helper) {
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		var at = Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(3, 2, 3)));
		player.snapTo(at.x, at.y, at.z);
		player.setHealth(10);
		var advancements = helper.getLevel().getServer().getAdvancements();
		for (int i = 0; i < CozyCorner.LOTS; i++) {
			var pos = new BlockPos(1 + i % 5, 2, 1 + i / 5 * 2);
			helper.setBlock(pos.below(), Blocks.GRASS_BLOCK);
			helper.setBlock(pos, ModBlocks.PLANTS.get(Variety.values()[i]));
			ModBlocks.PLANTS.get(Variety.values()[i]).tend(helper.getLevel(), helper.absolutePos(pos));
			player.setHealth(10);
			player.removeAllEffects();
			float before = player.getHealth();
			CozyCorner.rest(player);
			int count = i + 1;
			var effect = player.getEffect(CozyCorner.COZY);
			helper.assertValueEqual(effect == null ? -1 : effect.getAmplifier(), count >= 15 ? 2 : count >= 10 ? 1 : count >= 5 ? 0 : -1, "level with " + count);
			helper.assertValueEqual(player.getHealth() - before, count >= 5 ? 1F : 0F, "healed with " + count);
			for (var goal : java.util.Map.of("cozy", 5, "butterflies", 10, "greenhouse", 15).entrySet()) {
				boolean done = player.getAdvancements().getOrStartProgress(advancements.get(es.hinata.araceae.Araceae.id(goal.getKey()))).isDone();
				helper.assertValueEqual(done, count >= goal.getValue(), goal.getKey() + " with " + count);
			}
		}
		player.discard();
		helper.succeed();
	}
}
