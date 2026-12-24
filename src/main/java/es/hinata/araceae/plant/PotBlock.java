package es.hinata.araceae.plant;

import es.hinata.araceae.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Maceta. En las pequenas la planta de encima baja hasta la tierra. */
public class PotBlock extends Block {
	/** Lo que baja la planta en una maceta pequena, en pixeles. */
	public static final int SINK = 7;
	private static final VoxelShape SMALL = Block.column(10, 0, 16 - SINK);
	private static final VoxelShape TALL = Block.column(14, 0, 16);

	private final boolean small;

	public PotBlock(boolean small, BlockBehaviour.Properties properties) {
		super(properties);
		this.small = small;
	}

	public boolean small() {
		return this.small;
	}

	/** La edad a la que se le queda pequena a la planta. */
	public int maxAge() {
		return PlantBlock.ADULT;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return this.small ? SMALL : TALL;
	}

	// Regar, curar o mirar la planta tambien vale pulsando la maceta.

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		var above = level.getBlockState(pos.above());
		// Plantar vale por cualquier lado de la maceta: si no, por el costado iria al suelo.
		if (above.canBeReplaced() && hit.getDirection() != Direction.UP && (Block.byItem(stack.getItem()) instanceof PlantBlock || stack.is(ModItems.SEEDS))) {
			return stack.useOn(new UseOnContext(player, hand, hit.withDirection(Direction.UP)));
		}
		return above.getBlock() instanceof PlantBlock && !isPot(stack) ? above.useItemOn(stack, level, player, hand, hit.withPosition(pos.above()))
				: super.useItemOn(stack, state, level, pos, player, hand, hit);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		var above = level.getBlockState(pos.above());
		return above.getBlock() instanceof PlantBlock ? above.useWithoutItem(level, player, hit.withPosition(pos.above())) : super.useWithoutItem(state, level, pos, player, hit);
	}

	public static boolean isPot(ItemStack stack) {
		return Block.byItem(stack.getItem()) instanceof PotBlock;
	}
}
