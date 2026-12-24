package es.hinata.araceae.test;

import es.hinata.araceae.plant.PlantBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Un mundo de verdad: busca los biomas de ARACEAE_WILD, cuenta lo que crece en ellos y lo fotografia donde mas hay. */
public final class WildTests implements FabricClientGameTest {
	private static final int CHUNKS = 5;
	private static final int NEAR = 6;

	/** Donde poner la camara, y hacia donde. */
	private record View(Vec3 eye, float yaw, float pitch, int seen) {
	}

	@Override
	public void runTest(ClientGameTestContext context) {
		String wanted = System.getenv("ARACEAE_WILD");
		if (wanted == null) {
			return;
		}
		try (var world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(settings -> {
			settings.setSeed("araceae");
			settings.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE);
			settings.setGenerateStructures(false);
			settings.setWorldType(settings.getNormalPresetList().stream().filter(entry -> entry.preset() != null && entry.preset().is(WorldPresets.NORMAL)).findFirst().orElseThrow());
		}).create()) {
			var server = world.getServer();
			server.runCommand("gamerule send_command_feedback false");
			server.runCommand("gamerule advance_time false");
			server.runCommand("gamerule random_tick_speed 0");
			server.runCommand("time set 4000");
			server.runCommand("weather clear");
			server.runCommand("gamemode spectator @a");
			context.runOnClient(client -> client.gui.hud.toggle());
			for (String name : wanted.split(",")) {
				var views = server.computeOnServer(running -> look(running.overworld(), name));
				for (int i = 0; i < views.size(); i++) {
					var view = views.get(i);
					server.runCommand("effect give @a night_vision infinite 0 true");
					server.runCommand(String.format(java.util.Locale.ROOT, "tp @a %.2f %.2f %.2f %.1f %.1f", view.eye().x, view.eye().y - 1.62, view.eye().z, view.yaw(), view.pitch()));
					context.waitTicks(i == 0 ? 60 : 25);
					context.takeScreenshot("wild_" + name + "_" + i);
				}
			}
			// Que el mundo quede listo para jugar en el ultimo bioma.
			for (String command : new String[] {"gamerule send_command_feedback true", "gamerule advance_time true", "gamerule random_tick_speed 3", "effect clear @a", "gamemode creative @a", "execute as @p at @s run setworldspawn ~ ~ ~", "give @a araceae:album", "give @a araceae:guide", "give @a shears"}) {
				server.runCommand(command);
			}
			context.waitTicks(5);
		}
	}

	private static List<View> look(ServerLevel level, String name) {
		var biome = ResourceKey.create(Registries.BIOME, Identifier.withDefaultNamespace(name));
		var found = level.findClosestBiome3d(holder -> holder.is(biome), BlockPos.ZERO.atY(name.endsWith("caves") ? 0 : 80), 12000, 64, 64);
		if (found == null) {
			System.out.println("SILVESTRES " + name + ": no hay");
			return List.of();
		}
		var middle = found.getFirst();
		Map<String, Integer> counts = new TreeMap<>();
		List<BlockPos> plants = new ArrayList<>();
		int area = 0;
		for (int x = -CHUNKS; x <= CHUNKS; x++) {
			for (int z = -CHUNKS; z <= CHUNKS; z++) {
				var chunk = level.getChunk((middle.getX() >> 4) + x, (middle.getZ() >> 4) + z, ChunkStatus.FULL, true);
				var in = new boolean[1];
				chunk.findBlocks(state -> state.getBlock() instanceof PlantBlock, (pos, state) -> {
					if (level.getBiome(pos).is(biome)) {
						in[0] = true;
						plants.add(pos.immutable());
						if (!level.getBlockState(pos.below()).is(state.getBlock())) {
							counts.merge(((PlantBlock) state.getBlock()).variety().id(), 1, Integer::sum);
						}
					}
				});
				area += level.getBiome(chunk.getPos().getMiddleBlockPosition(middle.getY())).is(biome) ? 1 : 0;
			}
		}
		System.out.println("SILVESTRES " + name + ": " + counts.values().stream().mapToInt(i -> i).sum() + " en " + area + " chunks en " + middle.toShortString() + " " + counts);
		List<View> views = new ArrayList<>();
		List<BlockPos> left = new ArrayList<>(plants);
		while (views.size() < 3 && !left.isEmpty()) {
			var center = left.stream().max(java.util.Comparator.comparingLong(pos -> left.stream().filter(other -> other.closerThan(pos, NEAR)).count())).orElseThrow();
			var group = left.stream().filter(other -> other.closerThan(center, NEAR)).toList();
			left.removeIf(other -> other.closerThan(center, NEAR * 3));
			View best = null;
			for (int turn = 0; turn < 16; turn++) {
				for (int far = 3; far < 8; far += 2) {
					for (int up = 1; up < 4; up++) {
						double angle = turn * Math.PI / 8;
						var eye = Vec3.atCenterOf(center).add(Math.cos(angle) * far, up, Math.sin(angle) * far);
						if (!level.getBlockState(BlockPos.containing(eye)).isAir()) {
							continue;
						}
						int seen = (int) group.stream().filter(plant -> {
							var hit = level.clip(new ClipContext(eye, Vec3.atCenterOf(plant), ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, CollisionContext.empty()));
							return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().equals(plant);
						}).count();
						if (best == null || seen > best.seen()) {
							var to = Vec3.atCenterOf(center).subtract(eye);
							best = new View(eye, (float) Math.toDegrees(Math.atan2(-to.x, to.z)), (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())), seen);
						}
					}
				}
			}
			if (best != null) {
				views.add(best);
			}
		}
		return views;
	}
}
