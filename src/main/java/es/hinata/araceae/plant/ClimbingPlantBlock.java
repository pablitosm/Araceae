package es.hinata.araceae.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** De adulta sube un bloque mas mientras tenga donde agarrarse. */
public class ClimbingPlantBlock extends PlantBlock {
	public static final EnumProperty<Support> SUPPORT = EnumProperty.create("support", Support.class);
	public static final int MAX_HEIGHT = 6;

	public ClimbingPlantBlock(Variety variety, BlockBehaviour.Properties properties) {
		super(variety, properties);
		this.registerDefaultState(this.defaultBlockState().setValue(SUPPORT, Support.NONE));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(SUPPORT);
	}

	@Override
	protected BlockState adapt(BlockState state, BlockGetter level, BlockPos pos) {
		return state.setValue(SUPPORT, Support.find(level, pos, state.getValue(SUPPORT)));
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.adapt(this.defaultBlockState(), context.getLevel(), context.getClickedPos());
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side,
			BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
		BlockState updated = super.updateShape(state, level, ticks, pos, side, neighbourPos, neighbour, random);
		return updated.is(this) ? this.adapt(updated, level, pos) : updated;
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return super.canSurvive(state, level, pos)
				|| level.getBlockState(pos.below()).is(this) && Support.find(level, pos, Support.NONE) != Support.NONE;
	}

	/** Los tramos comparten raiz. */
	@Override
	public BlockPos base(BlockGetter level, BlockPos pos) {
		BlockPos base = pos;
		while (level.getBlockState(base.below()).is(this)) {
			base = base.below();
		}
		return base;
	}

	/** Agarrada crece por tramos de un bloque. */
	@Override
	public boolean isCramped(BlockState state, LevelReader level, BlockPos pos) {
		return state.getValue(SUPPORT) == Support.NONE && super.isCramped(state, level, pos);
	}

	@Override
	protected void proliferate(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		BlockPos above = pos.above();
		int height = 1;
		while (height < MAX_HEIGHT && level.getBlockState(pos.below(height)).is(this)) {
			height++;
		}
		if (height < MAX_HEIGHT && level.isEmptyBlock(above) && Support.find(level, above, Support.NONE) != Support.NONE) {
			this.change(this.adapt(this.offspring(state, random), level, above), level, above);
		} else {
			super.proliferate(state, level, pos, random);
		}
	}
}
