package es.hinata.araceae.plant;

import es.hinata.araceae.Hint;
import es.hinata.araceae.item.WateringCanItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Deposito de riego por goteo. No hace nada por su cuenta: son las plantas de alrededor las que beben de el cuando empiezan a secarse. */
public final class DripTankBlock extends Block {
	public static final int CAPACITY = 32;
	/** Los riegos de un cubo, los mismos que caben en la regadera. */
	public static final int BUCKET = WateringCanItem.USES;
	public static final int RANGE = 4;
	private static final int HEIGHT_RANGE = 3;
	private static final int RAIN = 4;
	/** Las plantas beben por debajo de esta agua, antes de ponerse mustias. */
	public static final int THIRSTY = 40;
	/** Los riegos que le quedan. */
	public static final IntegerProperty WATER = IntegerProperty.create("water", 0, CAPACITY);
	private static final VoxelShape SHAPE = Shapes.or(Block.column(10, 0, 14), Block.column(4, 14, 15));

	public DripTankBlock(BlockBehaviour.Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(WATER, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(WATER);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	/** Gasta un riego del deposito con agua mas cercano a la planta. Falso si no hay ninguno. */
	static boolean drink(ServerLevel level, BlockPos plant) {
		BlockPos nearest = null;
		for (BlockPos pos : BlockPos.betweenClosed(plant.offset(-RANGE, -HEIGHT_RANGE, -RANGE), plant.offset(RANGE, HEIGHT_RANGE, RANGE))) {
			if ((nearest == null || pos.distSqr(plant) < nearest.distSqr(plant)) && level.hasChunkAt(pos)
					&& level.getBlockState(pos).getBlock() instanceof DripTankBlock && level.getBlockState(pos).getValue(WATER) > 0) {
				nearest = pos.immutable();
			}
		}
		if (nearest == null) {
			return false;
		}
		var state = level.getBlockState(nearest);
		level.setBlock(nearest, state.setValue(WATER, state.getValue(WATER) - 1), Block.UPDATE_ALL);
		level.playSound(null, nearest, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON, SoundSource.BLOCKS, 0.6F, 1);
		level.sendParticles(ParticleTypes.SPLASH, plant.getX() + 0.5, plant.getY() + 0.3, plant.getZ() + 0.5, 5, 0.2, 0.1, 0.2, 0);
		return true;
	}

	private static void fill(BlockState state, Level level, BlockPos pos, int amount) {
		level.setBlock(pos, state.setValue(WATER, Math.min(CAPACITY, state.getValue(WATER) + amount)), Block.UPDATE_ALL);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!stack.is(Items.WATER_BUCKET)) {
			return super.useItemOn(stack, state, level, pos, player, hand, hit);
		}
		// Lleno tampoco se vacia el cubo en el suelo.
		if (level instanceof ServerLevel && state.getValue(WATER) < CAPACITY) {
			player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
			fill(state, level, pos, BUCKET);
			level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1, 1);
		}
		tell(level, pos, player);
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!player.getMainHandItem().isEmpty() || player.getOffhandItem().is(Items.WATER_BUCKET)) {
			return InteractionResult.PASS;
		}
		tell(level, pos, player);
		return InteractionResult.SUCCESS;
	}

	private static void tell(Level level, BlockPos pos, Player player) {
		Hint.show(player, "tank", level.getBlockState(pos).getValue(WATER), CAPACITY);
	}

	@Override
	public void handlePrecipitation(BlockState state, Level level, BlockPos pos, Biome.Precipitation precipitation) {
		if (precipitation == Biome.Precipitation.RAIN && state.getValue(WATER) < CAPACITY) {
			fill(state, level, pos, RAIN);
		}
	}

	// Un comparador dice cuanto queda.

	@Override
	protected boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}

	@Override
	protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction side) {
		return Math.ceilDiv(state.getValue(WATER) * 15, CAPACITY);
	}
}
