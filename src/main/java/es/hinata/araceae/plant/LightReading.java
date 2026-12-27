package es.hinata.araceae.plant;

import es.hinata.araceae.Araceae;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/**
 * La luz de un sitio y, si hay una planta, como le sienta. Con las mismas cuentas que Health, que son de dia aunque sea de noche.
 * Lo que sobra no es el numero, sino el sol directo. Vale en el servidor y en el cliente.
 */
public record LightReading(@Nullable Variety plant, @Nullable Component name, int light, boolean sun) {
	public static final int MAX = 15;
	/** Lo que deja pasar la luz pero para el sol, como un toldo. Lo que quita luz, como unas hojas, ya da sombra sin estar aqui. */
	private static final TagKey<Block> SHADE = TagKey.create(Registries.BLOCK, Araceae.id("shade"));

	public enum Verdict {
		GOOD, SUNNY, DARK, BURNS
	}

	public static LightReading at(Level level, BlockPos pos) {
		var plant = level.getBlockState(pos).getBlock() instanceof PlantBlock found ? found : null;
		return new LightReading(plant == null ? null : plant.variety(), plant == null ? null : plant.name(level, pos), light(level, pos), sun(level, pos));
	}

	/** De lo que se apunta: la planta, la que hay en la maceta, o el hueco que queda delante. */
	public static LightReading of(Level level, BlockHitResult hit) {
		var pos = hit.getBlockPos();
		var block = level.getBlockState(pos).getBlock();
		return at(level, block instanceof PlantBlock ? pos : block instanceof PotBlock ? pos.above() : pos.relative(hit.getDirection()));
	}

	static int light(Level level, BlockPos pos) {
		return level.getRawBrightness(pos, 0);
	}

	static boolean sun(Level level, BlockPos pos) {
		if (!level.canSeeSky(pos)) {
			return false;
		}
		int top = level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ());
		for (var above = pos.above().mutable(); above.getY() < top; above.move(Direction.UP)) {
			if (level.getBlockState(above).is(SHADE)) {
				return false;
			}
		}
		return true;
	}

	public Verdict verdict(Variety variety) {
		return this.light < variety.minLight() ? Verdict.DARK : !this.sun ? Verdict.GOOD : variety.likesSun() ? Verdict.SUNNY : Verdict.BURNS;
	}
}
