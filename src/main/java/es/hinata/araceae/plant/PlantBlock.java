package es.hinata.araceae.plant;

import es.hinata.araceae.item.VarietyItem;
import es.hinata.araceae.registry.ModItems;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Planta de sitio fijo: crece, echa hijuelos, florece y da fruto. Las trepadoras y las variegadas anaden lo suyo. */
public class PlantBlock extends VegetationBlock implements BonemealableBlock, EntityBlock {
	/** Esqueje o plantula, juvenil, joven y adulta. */
	public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
	public static final EnumProperty<Bloom> BLOOM = EnumProperty.create("bloom", Bloom.class);
	public static final int ADULT = 3;
	private static final int BLOOM_CHANCE = 10;
	private static final int RIPEN_CHANCE = 5;
	private static final int RUNNER_RANGE = 3;
	private static final VoxelShape[] SHAPES = {Block.column(8, 0, 7), Block.column(12, 0, 11), Block.column(14, 0, 15), Block.column(16, 0, 16)};

	protected final Variety variety;

	public PlantBlock(Variety variety, BlockBehaviour.Properties properties) {
		super(properties);
		this.variety = variety;
		this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0).setValue(BLOOM, Bloom.NONE));
	}

	public Variety variety() {
		return this.variety;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE, BLOOM);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new PlantBlockEntity(pos, state);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES[state.getValue(AGE)];
	}

	// --- Crecer

	/** Lo que cambia en la planta al sacar una hoja nueva. */
	protected BlockState newLeaf(BlockState state, RandomSource random) {
		return state;
	}

	/** Falso si no tiene verde con que alimentarse. */
	public boolean hasChlorophyll(BlockState state) {
		return true;
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		Health health = Health.of(level, pos, this.variety);
		if (health.slowdown() > 0 && this.hasChlorophyll(state) && random.nextInt(health.slowdown()) == 0) {
			this.live(state, level, pos, random);
		}
	}

	/** Un momento de vida en buenas condiciones. */
	private void live(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (state.getValue(BLOOM) == Bloom.POLLINATED) {
			if (random.nextInt(RIPEN_CHANCE) == 0) {
				this.change(state.setValue(BLOOM, Bloom.FRUIT), level, pos);
			}
		} else if (random.nextInt(this.variety.slowness()) == 0) {
			this.grow(state, level, pos, random);
		} else if (state.getValue(AGE) == ADULT && state.getValue(BLOOM) == Bloom.NONE && random.nextInt(BLOOM_CHANCE) == 0) {
			this.change(state.setValue(BLOOM, Bloom.FLOWER), level, pos);
		}
	}

	/** Cierto si para hacerse adulta le falta el bloque de encima. */
	public boolean isCramped(BlockState state, LevelReader level, BlockPos pos) {
		return this.variety.tall() && state.getValue(AGE) == ADULT - 1 && !level.isEmptyBlock(pos.above());
	}

	/** Un paso: una hoja mas y, si ya es adulta, trepar o extenderse. */
	public void grow(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (this.isCramped(state, level, pos)) {
			return;
		}
		if (state.getValue(AGE) < ADULT) {
			this.change(this.newLeaf(state.setValue(AGE, state.getValue(AGE) + 1), random), level, pos);
		} else {
			this.proliferate(state, level, pos, random);
		}
	}

	protected void proliferate(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (this.variety.runners() == 0) {
			return;
		}
		int near = 0;
		for (BlockPos other : BlockPos.betweenClosed(pos.offset(-RUNNER_RANGE, -1, -RUNNER_RANGE), pos.offset(RUNNER_RANGE, 1, RUNNER_RANGE))) {
			near += level.getBlockState(other).is(this) ? 1 : 0;
		}
		if (near > this.variety.runners()) {
			return;
		}
		BlockPos side = pos.relative(Direction.Plane.HORIZONTAL.getRandomDirection(random));
		for (BlockPos target : new BlockPos[] {side, side.above(), side.below()}) {
			var shoot = this.offspring(state, random);
			if (level.isEmptyBlock(target) && this.mayPlaceOn(level.getBlockState(target.below()), level, target.below())) {
				this.change(this.adapt(shoot, level, target), level, target);
				return;
			}
		}
	}

	/** Planta nueva con la misma genetica: esqueje, hijuelo o tramo. */
	protected BlockState offspring(BlockState parent, RandomSource random) {
		return this.defaultBlockState();
	}

	/** Ajusta el estado al sitio donde esta. */
	protected BlockState adapt(BlockState state, BlockGetter level, BlockPos pos) {
		return state;
	}

	protected final void change(BlockState state, ServerLevel level, BlockPos pos) {
		level.setBlock(pos, state, Block.UPDATE_ALL);
		level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
	}

	// --- Cuidados

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		boolean flower = state.getValue(BLOOM) == Bloom.FLOWER;
		if (stack.is(Items.SHEARS) && this.canPrune(state)) {
			if (level instanceof ServerLevel serverLevel) {
				this.prune(state, serverLevel, pos);
				stack.hurtAndBreak(1, player, hand);
			}
			return InteractionResult.SUCCESS;
		}
		if (stack.is(Items.BRUSH) && flower) {
			if (level instanceof ServerLevel serverLevel) {
				this.collectPollen(state, serverLevel, pos);
				stack.hurtAndBreak(1, player, hand);
			}
			return InteractionResult.SUCCESS;
		}
		if (stack.is(ModItems.POLLEN) && flower) {
			if (level instanceof ServerLevel serverLevel) {
				if (this.pollinate(state, serverLevel, pos, VarietyItem.variety(stack))) {
					stack.consume(1, player);
				} else {
					tell(player, Component.translatable("message.araceae.incompatible"));
				}
			}
			return InteractionResult.SUCCESS;
		}
		return super.useItemOn(stack, state, level, pos, player, hand, hit);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (state.getValue(BLOOM) == Bloom.FRUIT) {
			if (level instanceof ServerLevel serverLevel) {
				this.harvest(state, serverLevel, pos);
			}
			return InteractionResult.SUCCESS;
		}
		// Con algo en la mano se deja pasar, para poder colocar bloques al lado.
		if (!player.getMainHandItem().isEmpty()) {
			return InteractionResult.PASS;
		}
		if (level instanceof ServerLevel serverLevel) {
			tell(player, this.describe(state, serverLevel, pos));
		}
		return InteractionResult.SUCCESS;
	}

	private static void tell(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}

	/** Etapa y salud, para la linea de encima de la barra. */
	public Component describe(BlockState state, ServerLevel level, BlockPos pos) {
		String health = this.isCramped(state, level, pos) ? "cramped" : this.hasChlorophyll(state) ? Health.of(level, pos, this.variety).name().toLowerCase(Locale.ROOT) : "albino";
		return Component.translatable("message.araceae.status", this.asItem().getName(this.cutting(state)),
				Component.translatable("message.araceae.age." + state.getValue(AGE)), Component.translatable("message.araceae.health." + health));
	}

	public boolean canPrune(BlockState state) {
		return state.getValue(AGE) >= 2;
	}

	/** Saca un esqueje con nudo y deja la planta juvenil. */
	public void prune(BlockState state, ServerLevel level, BlockPos pos) {
		var random = level.getRandom();
		Block.popResource(level, pos, this.cutting(this.offspring(state, random)));
		this.change(this.newLeaf(state.setValue(AGE, 1).setValue(BLOOM, Bloom.NONE), random), level, pos);
		play(level, pos, SoundEvents.SHEEP_SHEAR);
	}

	/** Esqueje que guarda la variegacion, si la tiene. */
	public ItemStack cutting(BlockState state) {
		return new ItemStack(this);
	}

	protected static ItemStack withState(ItemStack stack, BlockItemStateProperties properties) {
		stack.set(DataComponents.BLOCK_STATE, properties);
		return stack;
	}

	/** Gasta la flor: por eso una sola planta no puede polinizarse a si misma. */
	public void collectPollen(BlockState state, ServerLevel level, BlockPos pos) {
		Block.popResource(level, pos, VarietyItem.of(ModItems.POLLEN, this.variety, 1));
		this.change(state.setValue(BLOOM, Bloom.NONE), level, pos);
		play(level, pos, SoundEvents.BRUSH_GENERIC);
	}

	public boolean pollinate(BlockState state, ServerLevel level, BlockPos pos, Variety father) {
		Variety seeds = this.variety.cross(father);
		if (seeds == null || !(level.getBlockEntity(pos) instanceof PlantBlockEntity plant)) {
			return false;
		}
		plant.setSeeds(seeds);
		this.change(state.setValue(BLOOM, Bloom.POLLINATED), level, pos);
		play(level, pos, SoundEvents.BONE_MEAL_USE);
		return true;
	}

	public void harvest(BlockState state, ServerLevel level, BlockPos pos) {
		Variety seeds = this.variety;
		if (level.getBlockEntity(pos) instanceof PlantBlockEntity plant && plant.seeds() != null) {
			seeds = plant.seeds();
			plant.setSeeds(null);
		}
		Block.popResource(level, pos, VarietyItem.of(ModItems.SEEDS, seeds, 2 + level.getRandom().nextInt(3)));
		this.change(state.setValue(BLOOM, Bloom.NONE), level, pos);
		play(level, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES);
	}

	private static void play(ServerLevel level, BlockPos pos, SoundEvent sound) {
		level.playSound(null, pos, sound, SoundSource.BLOCKS, 1, 0.9F + level.getRandom().nextFloat() * 0.2F);
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		return this.cutting(state);
	}

	// --- Polvo de hueso: adelanta un paso la mitad de las veces, pero no hace trepar ni extenderse.

	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
		return state.getValue(AGE) < ADULT && this.hasChlorophyll(state) && !this.isCramped(state, level, pos);
	}

	@Override
	public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		return random.nextBoolean();
	}

	@Override
	public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		this.grow(state, level, pos, random);
	}
}
