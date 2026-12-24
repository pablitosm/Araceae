package es.hinata.araceae.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Vasito transparente para esquejes: se ven las raices, arraigan antes, pero no caben de adultas. */
public final class CupBlock extends PotBlock {
	/** Sin planta, y luego segun crece. */
	public static final IntegerProperty ROOTS = IntegerProperty.create("roots", 0, 3);

	public CupBlock(BlockBehaviour.Properties properties) {
		super(true, properties);
		this.registerDefaultState(this.defaultBlockState().setValue(ROOTS, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(ROOTS);
	}

	@Override
	public int maxAge() {
		return PlantBlock.ADULT - 1;
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side,
			BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
		return side != Direction.UP ? state : state.setValue(ROOTS, neighbour.getBlock() instanceof PlantBlock ? Math.min(3, neighbour.getValue(PlantBlock.AGE) + 1) : 0);
	}
}
