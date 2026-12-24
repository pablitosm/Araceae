package es.hinata.araceae.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Vasito transparente para esquejes, la mas pequena de todas: arraigan antes, pero no caben de adultas. */
public final class CupBlock extends ClearPotBlock {
	/** Lo que baja aqui la planta, en pixeles. */
	public static final int CUP_SINK = 10;
	private static final VoxelShape CUP = Block.column(6, 0, 8);

	public CupBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	public int maxAge() {
		return PlantBlock.ADULT - 1;
	}

	@Override
	public int sink() {
		return CUP_SINK;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return CUP;
	}
}
