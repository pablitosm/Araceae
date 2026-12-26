package es.hinata.araceae.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Donde cae una hoja: un plano que sale del eje (x, z) hacia ese angulo, entre from y to y desde bottom hasta top. Todo en pixeles.
 * De aqui salen tanto el dibujo como la caja a la que se apunta, asi que siempre coinciden.
 */
public record LeafSpot(float x, float z, float angle, float from, float to, float bottom, float top) {
	private static final int[] STEM_TOP = {6, 11, 16, 16};
	/** Fila del dibujo por la que una hoja de trepadora se une al tallo. */
	private static final int NODE = 2;
	/** Lo que se puede alejar una hoja del centro del bloque sin meterse en la pared de al lado. */
	private static final float ROOM = 7.8F;
	/** Separacion entre las hojas de una trepadora, para que dos parecidas no caigan en el mismo plano. */
	private static final float LAYER = 0.12F;

	/** Alrededor del centro, mirando a cualquier lado. reach: lo que sale la mas larga de su edad; asi todas se aprietan igual y no se juntan dos. */
	public static LeafSpot loose(PlantDrawing.Piece piece, int leaf, float reach, float turn, int down, int walls, float open) {
		float angle = squeeze(walls, (Leaves.direction(leaf) + 0.5F) / Leaves.DIRECTIONS, reach) + turn;
		return at(piece, 8, 8, angle, (piece.x0() - piece.size() / 2F) * open, down + (piece.size() - piece.y1()) * open, open);
	}

	/** Contra el soporte: a cualquier altura del tallo y solo hacia fuera. index: que hoja es, de la mas vieja a la mas nueva. */
	public static LeafSpot held(PlantDrawing.Piece piece, int leaf, int index, boolean flat, float turn, Direction wall, int age, int walls, boolean roof, float open) {
		float side = (Leaves.direction(leaf) + 0.5F) / Leaves.DIRECTIONS * 2 - 1;
		float spread = flat ? Math.signum(side) * 84 : side * 78;
		float node = 3 + (STEM_TOP[age] - 3) * (Leaves.height(leaf) + 0.5F) / Leaves.HEIGHTS;
		float outwards = (float) Math.toDegrees(Math.atan2(-wall.getStepZ(), -wall.getStepX()));
		// En un rincon la hoja se abre hacia fuera hasta que cabe.
		var beside = side > 0 ? wall.getCounterClockWise() : wall.getClockWise();
		if ((walls & 1 << beside.get2DDataValue()) != 0 && piece.x1() > ROOM) {
			float widest = (float) Math.toDegrees(Math.asin(ROOM / piece.x1())) - 2;
			spread = side * Math.min(widest, flat ? widest : 78);
		}
		int height = piece.y1() - piece.y0();
		float bottom = node + NODE - piece.y1();
		if (roof) {
			bottom = Math.min(bottom, 15.9F - height);
		}
		bottom = Math.max(0.05F, bottom);
		float axis = 7 - index * LAYER;
		return at(piece, 8 + wall.getStepX() * axis, 8 + wall.getStepZ() * axis, outwards + spread + turn, piece.x0() * open, bottom + height * (1 - open), open);
	}

	/** Con el dibujo a ese tamano, de 0 a 1. */
	public static LeafSpot at(PlantDrawing.Piece piece, float x, float z, float angle, float from, float bottom, float open) {
		return new LeafSpot(x, z, angle, from, from + Math.abs(piece.x1() - piece.x0()) * open, bottom, bottom + (piece.y1() - piece.y0()) * open);
	}

	/** Un pelin de giro propio de cada sitio: dos vecinas nunca tienen hojas en el mismo plano, que parpadearian. */
	public static float turn(BlockPos pos) {
		return ((Leaves.seed(pos) & 0xFF) / 255F - 0.5F) * 2.4F;
	}

	public static int stemTop(int age) {
		return STEM_TOP[age];
	}

	/** Los lados con pared, un bit por direccion. A una alta y suelta tambien le estorban las del bloque de encima. */
	public static int walls(BlockGetter level, BlockPos pos, BlockState state, boolean tall) {
		int walls = walls(level, pos);
		return tall && state.getValue(PlantBlock.AGE) == PlantBlock.ADULT ? walls | walls(level, pos.above()) : walls;
	}

	private static int walls(BlockGetter level, BlockPos pos) {
		int walls = 0;
		for (Direction side : Direction.Plane.HORIZONTAL) {
			var next = pos.relative(side);
			if (level.getBlockState(next).isFaceSturdy(level, next, side.getOpposite())) {
				walls |= 1 << side.get2DDataValue();
			}
		}
		return walls;
	}

	public static boolean roof(BlockGetter level, BlockPos pos) {
		return level.getBlockState(pos.above()).isFaceSturdy(level, pos.above(), Direction.DOWN);
	}

	/** Cierto si una hoja que sale (reach) pixeles del centro hacia ese angulo no se mete en ninguna pared. */
	private static boolean fits(int walls, float angle, float reach) {
		float x = (float) Math.cos(Math.toRadians(angle)) * reach;
		float z = (float) Math.sin(Math.toRadians(angle)) * reach;
		for (Direction side : Direction.Plane.HORIZONTAL) {
			if ((walls & 1 << side.get2DDataValue()) != 0 && x * side.getStepX() + z * side.getStepZ() > ROOM) {
				return false;
			}
		}
		return true;
	}

	/** Reparte la vuelta entera entre los angulos que caben: la planta se abre hacia donde tiene sitio y las hojas siguen separadas. */
	public static float squeeze(int walls, float part, float reach) {
		if (walls == 0) {
			return part * 360;
		}
		int room = 0;
		for (int angle = 0; angle < 360; angle++) {
			room += fits(walls, angle, reach) ? 1 : 0;
		}
		if (room == 0 || room == 360) {
			return part * 360;
		}
		float left = part * room;
		for (int angle = 0; angle < 360; angle++) {
			if (fits(walls, angle, reach)) {
				if (left < 1) {
					return angle + left;
				}
				left--;
			}
		}
		return part * 360;
	}
}
