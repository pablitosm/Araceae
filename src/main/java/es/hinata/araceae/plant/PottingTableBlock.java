package es.hinata.araceae.plant;

import es.hinata.araceae.menu.PottingMenu;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** Mesa de jardinero, donde se mezclan los sustratos. Ocupa dos bloques, como una cama; las primeras eran de uno, y siguen valiendo. */
public final class PottingTableBlock extends Block {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
	private static final VoxelShape HALF = Block.box(0, 0, 0, 16, 14, 16);
	private static final VoxelShape SINGLE = Shapes.or(Block.box(0, 11, 0, 16, 14, 16), Block.box(1, 0, 1, 15, 11, 15));

	/** Que mitad es, vista de frente. */
	public enum Part implements StringRepresentable {
		SINGLE, LEFT, RIGHT;

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(Locale.ROOT);
		}

		Part other() {
			return this == LEFT ? RIGHT : this == RIGHT ? LEFT : SINGLE;
		}
	}

	public PottingTableBlock(BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, Part.SINGLE));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, PART);
	}

	/** Hacia donde esta la otra mitad. */
	private static Direction towardsOther(BlockState state) {
		Direction right = state.getValue(FACING).getCounterClockWise();
		return state.getValue(PART) == Part.LEFT ? right : right.getOpposite();
	}

	/** Crece hacia la derecha de quien la pone y, si no cabe, hacia la izquierda. */
	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
		var level = context.getLevel();
		for (Part part : new Part[] {Part.LEFT, Part.RIGHT}) {
			var state = this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()).setValue(PART, part);
			BlockPos other = context.getClickedPos().relative(towardsOther(state));
			if (level.getBlockState(other).canBeReplaced(context) && level.getWorldBorder().isWithinBounds(other)) {
				return state;
			}
		}
		return null;
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
		super.setPlacedBy(level, pos, state, by, stack);
		if (!level.isClientSide() && state.getValue(PART) != Part.SINGLE) {
			level.setBlock(pos.relative(towardsOther(state)), state.setValue(PART, state.getValue(PART).other()), Block.UPDATE_ALL);
		}
	}

	/** Sin su otra mitad no se tiene. */
	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos near, BlockState neighbour, RandomSource random) {
		if (state.getValue(PART) != Part.SINGLE && side == towardsOther(state) && !neighbour.equals(state.setValue(PART, state.getValue(PART).other()))) {
			return Blocks.AIR.defaultBlockState();
		}
		return super.updateShape(state, level, ticks, pos, side, near, neighbour, random);
	}

	/** Solo suelta la mesa la mitad izquierda: en creativo hay que quitarla antes para que no caiga. */
	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide() && player.preventsBlockDrops() && state.getValue(PART) == Part.RIGHT) {
			BlockPos other = pos.relative(towardsOther(state));
			if (level.getBlockState(other).is(this)) {
				level.setBlock(other, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
			}
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) {
		var turned = state.rotate(mirror.getRotation(state.getValue(FACING)));
		return mirror == Mirror.NONE ? turned : turned.setValue(PART, state.getValue(PART).other());
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(PART) == Part.SINGLE ? SINGLE : HALF;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!level.isClientSide()) {
			player.openMenu(new SimpleMenuProvider((id, inventory, reader) -> new PottingMenu(id, inventory, level, pos), this.getName()));
		}
		return InteractionResult.SUCCESS;
	}
}
