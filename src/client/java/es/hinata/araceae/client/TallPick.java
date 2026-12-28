package es.hinata.araceae.client;

import es.hinata.araceae.plant.DeadPlantBlock;
import es.hinata.araceae.plant.PlantBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** El juego solo prueba los bloques por los que pasa la mirada, y una planta se sale del suyo: la copa de las altas por arriba, y en maceta pequena, por abajo. */
public final class TallPick {
	/** El servidor no acepta un clic a mas de un bloque del centro del que se pulsa. */
	private static final double HIGHEST = 1.49;
	private static final double LOWEST = -0.49;

	private TallPick() {
	}

	/** Lo que se mira, contando lo que asoma por arriba y por abajo. hit: lo que ha encontrado el juego. */
	public static HitResult pick(Entity viewer, double range, float partial, HitResult hit) {
		var eye = viewer.getEyePosition(partial);
		var end = hit.getType() == HitResult.Type.MISS ? eye.add(viewer.getViewVector(partial).scale(range)) : hit.getLocation();
		var level = viewer.level();
		BlockHitResult found = BlockGetter.traverseBlocks(eye, end, level, (blocks, at) -> {
			var top = clip(blocks, at.below(), eye, end);
			var bottom = clip(blocks, at.above(), eye, end);
			return top == null || bottom != null && bottom.getLocation().distanceToSqr(eye) < top.getLocation().distanceToSqr(eye) ? bottom : top;
		}, blocks -> null);
		return found == null ? hit : reachable(found);
	}

	/** Donde da la mirada en esa planta, si se sale de su bloque. */
	private static @Nullable BlockHitResult clip(BlockGetter level, BlockPos pos, Vec3 eye, Vec3 end) {
		var state = level.getBlockState(pos);
		if (!(state.getBlock() instanceof PlantBlock) && !(state.getBlock() instanceof DeadPlantBlock)) {
			return null;
		}
		var shape = state.getShape(level, pos);
		return shape.max(Direction.Axis.Y) > 1 || shape.min(Direction.Axis.Y) < 0 ? shape.clip(eye, end, pos) : null;
	}

	private static BlockHitResult reachable(BlockHitResult hit) {
		var at = hit.getLocation();
		int floor = hit.getBlockPos().getY();
		double y = Math.clamp(at.y, floor + LOWEST, floor + HIGHEST);
		return at.y == y ? hit : new BlockHitResult(at.with(Direction.Axis.Y, y), hit.getDirection(), hit.getBlockPos(), hit.isInside());
	}
}
