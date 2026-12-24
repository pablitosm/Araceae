package es.hinata.araceae.plant;

import es.hinata.araceae.Araceae;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;

/** Como esta una planta en su sitio. El numero multiplica lo que tarda en crecer; 0 es que no crece. */
public enum Health {
	GOOD(1), DRY(2), SUNBURNT(3), DARK(0), COLD(0);

	private static final TagKey<Biome> HUMID = TagKey.create(Registries.BIOME, Araceae.id("humid"));
	private static final int WATER_RANGE = 4;

	private final int slowdown;

	Health(int slowdown) {
		this.slowdown = slowdown;
	}

	public int slowdown() {
		return this.slowdown;
	}

	public static Health of(ServerLevel level, BlockPos pos, Variety variety) {
		if (LightReading.light(level, pos) < variety.minLight()) {
			return DARK;
		}
		if (freezing(level, pos)) {
			return COLD;
		}
		if (LightReading.sun(level, pos) && !variety.likesSun()) {
			return SUNBURNT;
		}
		return variety.hardy() || humid(level, pos) ? GOOD : DRY;
	}

	/** Bajo techo, aunque sea de cristal, esta en invernadero y el frio no le llega. */
	public static boolean freezing(ServerLevel level, BlockPos pos) {
		return level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) <= pos.getY() && level.getBiome(pos).value().coldEnoughToSnow(pos, level.getSeaLevel());
	}

	public static boolean humid(ServerLevel level, BlockPos pos) {
		return level.getBiome(pos).is(HUMID) || waterNear(level, pos);
	}

	private static boolean waterNear(ServerLevel level, BlockPos pos) {
		for (BlockPos near : BlockPos.betweenClosed(pos.offset(-WATER_RANGE, -2, -WATER_RANGE), pos.offset(WATER_RANGE, 1, WATER_RANGE))) {
			if (level.hasChunkAt(near) && level.getFluidState(near).is(FluidTags.WATER)) {
				return true;
			}
		}
		return false;
	}
}
