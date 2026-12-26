package es.hinata.araceae.plant;

import es.hinata.araceae.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;

/** Lado por el que se agarra una trepadora. */
public enum Support implements StringRepresentable {
	NONE("none", null), NORTH("north", Direction.NORTH), SOUTH("south", Direction.SOUTH), EAST("east", Direction.EAST), WEST("west", Direction.WEST);

	private final String name;
	private final Direction side;

	Support(String name, Direction side) {
		this.name = name;
		this.side = side;
	}

	/** El de ese lado; NONE para arriba y abajo. */
	public static Support of(Direction side) {
		for (Support support : values()) {
			if (support.side == side) {
				return support;
			}
		}
		return NONE;
	}

	/** Hacia donde esta el soporte, o null si va suelta. */
	public Direction side() {
		return this.side;
	}

	@Override
	public String getSerializedName() {
		return this.name;
	}

	private boolean holds(BlockGetter level, BlockPos pos) {
		if (this.side == null) {
			return false;
		}
		BlockPos neighbour = pos.relative(this.side);
		var state = level.getBlockState(neighbour);
		return state.is(ModBlocks.MOSS_POLE) || state.isFaceSturdy(level, neighbour, this.side.getOpposite());
	}

	/** El mismo lado de antes si aun aguanta; si no, el primero que sirva. */
	public static Support find(BlockGetter level, BlockPos pos, Support current) {
		if (current.holds(level, pos)) {
			return current;
		}
		for (Support support : values()) {
			if (support.holds(level, pos)) {
				return support;
			}
		}
		return NONE;
	}
}
