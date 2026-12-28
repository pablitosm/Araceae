package es.hinata.araceae.plant;

import es.hinata.araceae.Hint;
import es.hinata.araceae.item.PlantedItem;
import es.hinata.araceae.item.SubstrateItem;
import es.hinata.araceae.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Prediction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Maceta. Se pone vacia, luego el sustrato y luego la planta. En las pequenas la planta de encima baja hasta la tierra. */
public class PotBlock extends Block implements EntityBlock {
	/** Lo que se ve dentro. PLAIN es la tierra de las macetas de antes, y por eso es la de por defecto: al ponerla sale EMPTY. */
	public enum Fill implements StringRepresentable {
		PLAIN, EMPTY, SOIL, BARK, MOSS, GRIT;

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(java.util.Locale.ROOT);
		}

		static Fill of(Mix mix) {
			return switch (mix.main()) {
				case SOIL -> SOIL;
				case BARK, CHARCOAL -> BARK;
				case MOSS -> MOSS;
				case PERLITE, SAND -> GRIT;
			};
		}
	}

	public static final EnumProperty<Fill> FILL = EnumProperty.create("fill", Fill.class);
	/** Lo que baja la planta en una maceta pequena, en pixeles. */
	public static final int SINK = 7;
	private static final VoxelShape SMALL = Block.column(10, 0, 16 - SINK);

	private final boolean small;
	private final VoxelShape shape;

	/** Una maceta pequena. */
	public PotBlock(BlockBehaviour.Properties properties) {
		this(true, SMALL, properties);
	}

	/** Una de un bloque de alto. width: lo que mide de ancho su dibujo. */
	public PotBlock(int width, BlockBehaviour.Properties properties) {
		this(false, Block.column(width, 0, 16), properties);
	}

	private PotBlock(boolean small, VoxelShape shape, BlockBehaviour.Properties properties) {
		super(properties);
		this.small = small;
		this.shape = shape;
		this.registerDefaultState(this.stateDefinition.any().setValue(FILL, Fill.PLAIN));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FILL);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new PotBlockEntity(pos, state);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FILL, Fill.EMPTY);
	}

	public boolean small() {
		return this.small;
	}

	/** Lo que baja la planta para llegar a la tierra, en pixeles. */
	public int sink() {
		return this.small ? SINK : 0;
	}

	/** Cierto si tiene ranuras para que respiren las raices. */
	public boolean slotted() {
		return false;
	}

	/** Lo que baja una planta en lo que tenga debajo. */
	public static int sink(BlockGetter level, BlockPos plant) {
		return level.getBlockState(plant.below()).getBlock() instanceof PotBlock pot ? pot.sink() : SINK;
	}

	/** Lo que sobresale el borde de la maceta de debajo por encima del suelo de la planta, en pixeles: por debajo no se la ve bien. */
	static int rim(BlockGetter level, BlockPos plant) {
		var below = level.getBlockState(plant.below());
		return below.getBlock() instanceof PotBlock ? (int) Math.round(below.getShape(level, plant.below()).max(Direction.Axis.Y) * 16) - 16 : -16;
	}

	/** La edad a la que se le queda pequena a la planta. */
	public int maxAge() {
		return PlantBlock.ADULT;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return this.shape;
	}

	/** La llena, o le cambia el sustrato aunque tenga planta. mix null es tierra de las de antes. */
	public static void fill(ServerLevel level, BlockPos pos, @org.jspecify.annotations.Nullable Mix mix) {
		level.setBlock(pos, level.getBlockState(pos).setValue(FILL, mix == null ? Fill.PLAIN : Fill.of(mix)), Block.UPDATE_ALL);
		if (level.getBlockEntity(pos) instanceof PotBlockEntity pot) {
			pot.fill(mix);
		}
		level.playSound(null, pos, SoundEvents.COMPOSTER_FILL, SoundSource.BLOCKS, 1, 0.9F + level.getRandom().nextFloat() * 0.2F);
	}

	/** Lo que se recupera al vaciarla. */
	private static ItemStack contents(BlockState state, @org.jspecify.annotations.Nullable BlockEntity entity) {
		if (state.getValue(FILL) == Fill.EMPTY) {
			return ItemStack.EMPTY;
		}
		var pot = entity instanceof PotBlockEntity found ? found : null;
		return pot == null || pot.mix() == null ? new ItemStack(Items.DIRT) : SubstrateItem.of(pot.mix(), 1);
	}

	@Override
	protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
		var drops = new ArrayList<>(super.getDrops(state, params));
		var contents = contents(state, params.getOptionalParameter(LootContextParams.BLOCK_ENTITY));
		// La tierra de las de antes venia con la maceta.
		if (!contents.isEmpty() && state.getValue(FILL) != Fill.PLAIN) {
			drops.add(contents);
		}
		return drops;
	}

	// Regar, curar o mirar la planta tambien vale pulsando la maceta.

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		var above = level.getBlockState(pos.above());
		boolean empty = state.getValue(FILL) == Fill.EMPTY;
		boolean planted = above.getBlock() instanceof PlantBlock;
		if (!player.mayBuild() && (isFilling(stack, state) || !planted && stack.is(ItemTags.SHOVELS))) {
			return InteractionResult.PASS;
		}
		if (isFilling(stack, state)) {
			if (level instanceof ServerLevel serverLevel) {
				var old = contents(state, level.getBlockEntity(pos));
				fill(serverLevel, pos, stack.is(Items.DIRT) ? Mix.of(Mix.SCOOPS, 0, 0, 0, 0, 0) : SubstrateItem.mix(stack));
				stack.consume(1, player);
				give(player, old);
				if (planted) {
					Hint.show(player, "renewed");
				}
			}
			return InteractionResult.SUCCESS;
		}
		if (!planted && !empty && stack.is(ItemTags.SHOVELS)) {
			if (level instanceof ServerLevel serverLevel) {
				give(player, contents(state, level.getBlockEntity(pos)));
				level.setBlock(pos, state.setValue(FILL, Fill.EMPTY), Block.UPDATE_ALL);
				if (level.getBlockEntity(pos) instanceof PotBlockEntity pot) {
					pot.fill(null);
				}
				serverLevel.playSound(null, pos, SoundEvents.SHOVEL_FLATTEN, SoundSource.BLOCKS, 1, 1);
				stack.hurtAndBreak(1, player, hand);
			}
			return InteractionResult.SUCCESS;
		}
		if (above.canBeReplaced() && isPlantable(stack)) {
			if (empty) {
				Hint.show(player, "needs_substrate");
				return InteractionResult.SUCCESS;
			}
			// Plantar vale por cualquier lado de la maceta: si no, por el costado iria al suelo.
			if (hit.getDirection() != Direction.UP) {
				return stack.useOn(new UseOnContext(player, hand, hit.withDirection(Direction.UP)));
			}
		}
		return planted && !isPot(stack) ? above.useItemOn(stack, level, player, hand, hit.withPosition(pos.above()))
				: super.useItemOn(stack, state, level, pos, player, hand, hit);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		var above = level.getBlockState(pos.above());
		if (above.getBlock() instanceof PlantBlock) {
			return above.useWithoutItem(level, player, hit.withPosition(pos.above()));
		}
		// Si lo de la otra mano sirve aqui, le toca a esa.
		if (player.getMainHandItem().isEmpty() && (isFilling(player.getOffhandItem(), state) || isPlantable(player.getOffhandItem()))) {
			return InteractionResult.PASS;
		}
		if (state.getValue(FILL) == Fill.EMPTY && player.getMainHandItem().isEmpty()) {
			Hint.show(player, "needs_substrate");
			return InteractionResult.SUCCESS;
		}
		return super.useWithoutItem(state, level, pos, player, hit);
	}

	/** Cierto si llenaria la maceta: cualquier sustrato, y si esta vacia tambien tierra. */
	private static boolean isFilling(ItemStack stack, BlockState state) {
		return stack.is(ModItems.SUBSTRATE) || state.getValue(FILL) == Fill.EMPTY && stack.is(Items.DIRT);
	}

	private static boolean isPlantable(ItemStack stack) {
		return PlantedItem.isUprooted(stack) || Block.byItem(stack.getItem()) instanceof PlantBlock || stack.is(ModItems.SEEDS);
	}

	private static void give(Player player, ItemStack stack) {
		if (!stack.isEmpty() && !player.hasInfiniteMaterials()) {
			player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
		}
	}

	public static boolean isPot(ItemStack stack) {
		return Block.byItem(stack.getItem()) instanceof PotBlock;
	}
}
