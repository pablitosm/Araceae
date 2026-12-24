package es.hinata.araceae.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Lo que queda en la maceta de una planta que se ha secado. En el suelo es un arbusto seco normal, que en macetas no aguanta. */
public final class DeadPlantBlock extends VegetationBlock {
	public static final BooleanProperty SUNK = PlantBlock.SUNK;
	/** Mas abajo todavia: en un vasito. */
	public static final BooleanProperty CUP = BooleanProperty.create("cup");
	private static final VoxelShape SHAPE = Block.column(12, 0, 13);
	private static final VoxelShape SUNK_SHAPE = Block.column(12, -PotBlock.SINK, 13 - PotBlock.SINK);

	private static final VoxelShape CUP_SHAPE = Block.column(12, -CupBlock.CUP_SINK, 13 - CupBlock.CUP_SINK);

	public DeadPlantBlock(BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.defaultBlockState().setValue(SUNK, false).setValue(CUP, false));
	}

	/** La que le toca a esa maceta. */
	public BlockState in(PotBlock pot) {
		return this.defaultBlockState().setValue(SUNK, pot.small()).setValue(CUP, pot instanceof CupBlock);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(SUNK, CUP);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(CUP) ? CUP_SHAPE : state.getValue(SUNK) ? SUNK_SHAPE : SHAPE;
	}

	@Override
	protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
		return state.getBlock() instanceof PotBlock;
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side,
			BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
		BlockState updated = super.updateShape(state, level, ticks, pos, side, neighbourPos, neighbour, random);
		return updated.is(this) && level.getBlockState(pos.below()).getBlock() instanceof PotBlock pot ? this.in(pot) : updated;
	}
}
