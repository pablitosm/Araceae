package es.hinata.araceae.client;

import es.hinata.araceae.plant.PlantBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** El juego solo prueba los bloques por los que pasa la mirada, y la copa de una planta alta esta en el de encima del suyo. */
public final class TallPick {
	/** El servidor no acepta un clic a mas de un bloque del centro del que se pulsa. */
	private static final double HIGHEST = 1.49;

	private TallPick() {
	}

	/** Lo que se mira, contando las copas. hit: lo que ha encontrado el juego. */
	public static HitResult pick(Entity viewer, double range, float partial, HitResult hit) {
		var eye = viewer.getEyePosition(partial);
		var end = hit.getType() == HitResult.Type.MISS ? eye.add(viewer.getViewVector(partial).scale(range)) : hit.getLocation();
		var level = viewer.level();
		BlockHitResult top = BlockGetter.traverseBlocks(eye, end, level, (blocks, at) -> {
			BlockPos pos = at.below();
			var state = blocks.getBlockState(pos);
			if (!(state.getBlock() instanceof PlantBlock)) {
				return null;
			}
			var shape = state.getShape(blocks, pos);
			return shape.max(Direction.Axis.Y) > 1 ? shape.clip(eye, end, pos) : null;
		}, blocks -> null);
		return top == null ? hit : lowered(top);
	}

	private static BlockHitResult lowered(BlockHitResult hit) {
		var at = hit.getLocation();
		double highest = hit.getBlockPos().getY() + HIGHEST;
		return at.y <= highest ? hit : new BlockHitResult(at.with(Direction.Axis.Y, highest), hit.getDirection(), hit.getBlockPos(), hit.isInside());
	}
}
