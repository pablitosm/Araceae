package es.hinata.araceae.plant;

import es.hinata.araceae.Hint;
import es.hinata.araceae.item.Album;
import es.hinata.araceae.item.PlantedItem;
import es.hinata.araceae.item.VarietyItem;
import es.hinata.araceae.item.WateringCanItem;
import es.hinata.araceae.menu.MeterMenu;
import es.hinata.araceae.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Prediction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** Planta de sitio fijo: crece, echa hijuelos, florece y da fruto. Las trepadoras y las variegadas anaden lo suyo. */
public class PlantBlock extends VegetationBlock implements BonemealableBlock, EntityBlock {
	/** Esqueje o plantula, juvenil, joven y adulta. */
	public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
	public static final EnumProperty<Bloom> BLOOM = EnumProperty.create("bloom", Bloom.class);
	public static final EnumProperty<Look> LOOK = EnumProperty.create("look", Look.class);
	/** Metida en una maceta pequena. */
	public static final BooleanProperty SUNK = BooleanProperty.create("sunk");
	public static final int ADULT = 3;
	private static final int BLOOM_CHANCE = 10;
	private static final int RIPEN_CHANCE = 5;
	private static final int RUNNER_RANGE = 3;
	/** Lo que se acelera en el sustrato que le gusta. */
	private static final float FAVOURITE = 1.5F;
	private static final int DAY = 24000;
	private static final VoxelShape[] SHAPES = {Block.column(8, 0, 7), Block.column(12, 0, 11), Block.column(14, 0, 15), Block.column(16, 0, 16)};

	private static final VoxelShape[] SUNK_SHAPES = {Block.column(8, -PotBlock.SINK, 3), Block.column(12, -PotBlock.SINK, 4), Block.column(14, -PotBlock.SINK, 8), Block.column(16, -PotBlock.SINK, 9)};

	/** En el vasito solo caben hasta jovenes. */
	private static final VoxelShape[] CUP_SHAPES = {Block.column(8, -CupBlock.CUP_SINK, 1), Block.column(12, -CupBlock.CUP_SINK, 2), Block.column(14, -CupBlock.CUP_SINK, 5), Block.column(16, -CupBlock.CUP_SINK, 6)};

	protected final Variety variety;

	public PlantBlock(Variety variety, BlockBehaviour.Properties properties) {
		super(properties);
		this.variety = variety;
		this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0).setValue(BLOOM, Bloom.NONE).setValue(LOOK, Look.HEALTHY).setValue(SUNK, false));
	}

	public Variety variety() {
		return this.variety;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AGE, BLOOM, LOOK, SUNK);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new PlantBlockEntity(pos, state);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return (!state.getValue(SUNK) ? SHAPES : PotBlock.sink(level, pos) == CupBlock.CUP_SINK ? CUP_SHAPES : SUNK_SHAPES)[state.getValue(AGE)];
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

	// --- Crecer

	/** Lo que cambia en la planta al sacar una hoja nueva. */
	protected BlockState newLeaf(BlockState state, RandomSource random) {
		return state;
	}

	/** Lo blanca que esta. */
	public int variegation(BlockState state) {
		return 1;
	}

	/** Cierto si trepa por un soporte. */
	public boolean isHeld(BlockState state) {
		return false;
	}

	public int[] leaves(BlockState state, BlockGetter level, BlockPos pos) {
		int[] saved = level.getBlockEntity(pos) instanceof PlantBlockEntity plant ? plant.leaves() : new int[0];
		return this.leaves(saved, state, pos);
	}

	/** Las que se ven, a partir de las guardadas. */
	public int[] leaves(int[] saved, BlockState state, BlockPos pos) {
		return Leaves.of(saved, state.getValue(AGE), this.variegation(state), this.isHeld(state), pos);
	}

	/** Cambia a la vez el estado y las hojas. */
	private void change(BlockState state, int[] leaves, ServerLevel level, BlockPos pos) {
		var before = level.getBlockState(pos);
		if (before.equals(state)) {
			level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
		} else {
			this.change(state, level, pos);
		}
		if (level.getBlockEntity(pos) instanceof PlantBlockEntity plant) {
			plant.setLeaves(leaves);
			level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
		}
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		Health health = Health.of(level, pos, this.variety);
		BlockPos base = this.base(level, pos);
		if (level.getBlockEntity(base) instanceof PlantBlockEntity plant && plant.care().tended()) {
			if (base.equals(pos)) {
				this.age(plant, health, level, pos, random);
				state = level.getBlockState(pos);
			}
			if (!plant.care().thrives()) {
				return;
			}
		}
		if (health.slowdown() > 0 && random.nextInt(health.slowdown()) == 0) {
			this.live(state, level, pos, random);
		}
	}

	/** Cierto si su maceta lleva el sustrato que le gusta. En cualquier otro, y en el suelo, tambien crece bien. */
	public boolean likesSoil(BlockGetter level, BlockPos base) {
		var state = level.getBlockState(base);
		return state.is(this) && level.getBlockEntity(base.below()) instanceof PotBlockEntity pot && pot.suits(this.variety, state.getValue(AGE));
	}

	/** Pasa el tiempo para una planta cultivada: bebe y se le nota lo que le falta. */
	private void age(PlantBlockEntity plant, Health health, ServerLevel level, BlockPos pos, RandomSource random) {
		Care care = plant.care();
		care.step(new Care.Site(health, level.isRainingAt(pos), level.isBrightOutside()), this.variety, random);
		if (care.water() < DripTankBlock.THIRSTY && DripTankBlock.drink(level, pos)) {
			care.water(Care.MAX_WATER);
		}
		this.refresh(plant, level, pos);
	}

	/** Donde estan las raices, que es donde se guardan los cuidados. */
	public BlockPos base(BlockGetter level, BlockPos pos) {
		return pos;
	}

	/** El tramo mas alto de la planta que nace en esa base. */
	BlockPos top(BlockGetter level, BlockPos base) {
		BlockPos top = base;
		while (level.getBlockState(top.above()).is(this) && this.base(level, top.above()).equals(base)) {
			top = top.above();
		}
		return top;
	}

	/** Guarda los cuidados y pone toda la planta con el aspecto que le toca. */
	private void refresh(PlantBlockEntity plant, ServerLevel level, BlockPos base) {
		plant.setChanged();
		Look look = plant.care().look();
		BlockPos pos = base;
		do {
			var state = level.getBlockState(pos);
			if (state.getValue(LOOK) != look) {
				level.setBlock(pos, state.setValue(LOOK, look), Block.UPDATE_CLIENTS);
			}
			pos = pos.above();
		} while (level.getBlockState(pos).is(this) && this.base(level, pos).equals(base));
	}

	/** Desde ahora depende de quien la cuide. */
	public void tend(ServerLevel level, BlockPos pos) {
		BlockPos base = this.base(level, pos);
		if (level.getBlockEntity(base) instanceof PlantBlockEntity plant) {
			plant.care().tend();
			this.refresh(plant, level, base);
		}
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
		super.setPlacedBy(level, pos, state, by, stack);
		if (level instanceof ServerLevel serverLevel) {
			this.tend(serverLevel, pos);
		}
	}

	/** Un momento de vida en buenas condiciones. */
	private void live(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (state.getValue(BLOOM) == Bloom.POLLINATED) {
			if (random.nextInt(RIPEN_CHANCE) == 0) {
				this.change(state.setValue(BLOOM, Bloom.FRUIT), level, pos);
				this.announce(level, pos, ParticleTypes.HAPPY_VILLAGER, SoundEvents.AMETHYST_BLOCK_CHIME);
			}
		} else if (random.nextFloat() * this.slowness(state, level, pos) < this.leavesToCome(state)) {
			int[] before = level.getBlockEntity(pos) instanceof PlantBlockEntity plant ? plant.leaves() : null;
			this.grow(state, level, pos, random);
			if (level.getBlockEntity(pos) instanceof PlantBlockEntity plant && plant.leaves() != before) {
				boolean grownUp = state.getValue(AGE) < ADULT && level.getBlockState(pos).getValue(AGE) == ADULT;
				// Las adultas sacan hojas toda la vida: en una casa llena, si sonaran todas no se callaria nunca.
				this.announce(level, pos, ParticleTypes.HAPPY_VILLAGER, grownUp ? SoundEvents.AMETHYST_BLOCK_CHIME : state.getValue(AGE) < ADULT ? SoundEvents.BIG_DRIPLEAF_TILT_UP : null);
			}
		} else if (state.getValue(AGE) == ADULT && state.getValue(BLOOM) == Bloom.NONE && this.variety.flowers() && random.nextInt(BLOOM_CHANCE) == 0) {
			this.change(state.setValue(BLOOM, Bloom.FLOWER), level, pos);
			this.announce(level, pos, ParticleTypes.CHERRY_LEAVES, SoundEvents.AMETHYST_BLOCK_CHIME);
		}
	}

	/** Avisa, sin molestar, de que a una planta tuya le ha pasado algo bueno. */
	private void announce(ServerLevel level, BlockPos pos, ParticleOptions particle, @Nullable SoundEvent sound) {
		if (!this.isTended(level, pos)) {
			return;
		}
		level.sendParticles(particle, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.25, 0.25, 0.25, 0);
		if (sound != null) {
			level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.35F, 1.1F + level.getRandom().nextFloat() * 0.3F);
		}
	}

	/** Las hojas que separan esta edad de la siguiente: salen mas seguidas para que hacerse adulta cueste lo mismo que antes. */
	private int leavesToCome(BlockState state) {
		int age = state.getValue(AGE);
		return age == ADULT ? 1 : Leaves.least(age + 1, this.isHeld(state)) - Leaves.least(age, this.isHeld(state));
	}

	/** Cierto si le toca crecer y no tiene sitio. Las hojas que caben a esta edad si le salen. */
	private boolean isStuck(BlockState state, int leaves, LevelReader level, BlockPos pos) {
		return state.getValue(AGE) < ADULT && leaves >= Leaves.most(state.getValue(AGE), this.isHeld(state)) && (this.isCramped(state, level, pos) || isRootbound(state, level, pos));
	}

	/** En un vasito los esquejes arraigan el doble de rapido, y en su sustrato favorito todo va mas deprisa. */
	protected float slowness(BlockState state, LevelReader level, BlockPos pos) {
		boolean rooting = state.getValue(AGE) < 2 && level.getBlockState(pos.below()).getBlock() instanceof CupBlock;
		int slowness = rooting ? Math.max(1, this.variety.slowness() / 2) : this.variety.slowness();
		return this.likesSoil(level, this.base(level, pos)) ? slowness / FAVOURITE : slowness;
	}

	/** Cierto si la maceta se le ha quedado pequena. */
	private static boolean isRootbound(BlockState state, LevelReader level, BlockPos pos) {
		return level.getBlockState(pos.below()).getBlock() instanceof PotBlock pot && state.getValue(AGE) >= pot.maxAge() && state.getValue(AGE) < ADULT;
	}

	/** Cierto si para hacerse adulta le falta el bloque de encima. */
	public boolean isCramped(BlockState state, LevelReader level, BlockPos pos) {
		return this.variety.tall() && state.getValue(AGE) == ADULT - 1 && !level.isEmptyBlock(pos.above());
	}

	/** Un paso: una hoja mas, distinta de las otras. De adulta, ademas, trepa o se extiende, y cuando no caben mas hojas se cae la mas vieja. */
	public void grow(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		int[] leaves = this.leaves(state, level, pos);
		if (this.isStuck(state, leaves.length, level, pos)) {
			return;
		}
		int age = state.getValue(AGE);
		boolean full = leaves.length >= Leaves.most(age, this.isHeld(state));
		if (full && age == ADULT) {
			leaves = Leaves.shed(leaves);
		} else if (full) {
			age++;
		}
		var grown = this.newLeaf(state.setValue(AGE, age), random);
		this.change(grown, Leaves.sprout(leaves, age, this.variegation(grown), random), level, pos);
		if (state.getValue(AGE) == ADULT) {
			this.proliferate(grown, level, pos, random);
		}
	}

	protected void proliferate(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (this.variety.runners() == 0 || state.getValue(SUNK)) {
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
			if (level.isEmptyBlock(target) && !(level.getBlockState(target.below()).getBlock() instanceof PotBlock) && this.mayPlaceOn(level.getBlockState(target.below()), level, target.below())) {
				this.change(this.adapt(shoot, level, target), level, target);
				if (level.getBlockEntity(this.base(level, pos)) instanceof PlantBlockEntity plant && plant.care().tended()) {
					this.tend(level, target);
				}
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
		return state.setValue(SUNK, level.getBlockState(pos.below()).getBlock() instanceof PotBlock pot && pot.small());
	}

	protected final void change(BlockState state, ServerLevel level, BlockPos pos) {
		level.setBlock(pos, state, Block.UPDATE_ALL);
		level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
	}

	/** Las palmeras y las suculentas viven tambien en la arena. */
	@Override
	protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
		if (state.getValueOrElse(PotBlock.FILL, PotBlock.Fill.PLAIN) == PotBlock.Fill.EMPTY) {
			return false;
		}
		return super.mayPlaceOn(state, level, pos) || state.is(BlockTags.SAND) && (this.variety.group() == Variety.Group.PALM || this.variety.group() == Variety.Group.SUCCULENT);
	}

	// --- Cuidados

	/** Lo que hace un objeto al usarlo en la planta, ya en el servidor. */
	@FunctionalInterface
	private interface Use {
		void on(ItemStack stack, BlockState state, ServerLevel level, BlockPos pos, Player player, InteractionHand hand);
	}

	/** Lo que hace ese objeto en una planta asi, o null si nada. */
	private @Nullable Use use(ItemStack stack, BlockState state) {
		boolean flower = state.getValue(BLOOM) == Bloom.FLOWER;
		if (stack.is(ModItems.WATERING_CAN) || isWater(stack)) {
			return this::useWater;
		} else if (stack.is(Items.NAME_TAG)) {
			return this::useNameTag;
		} else if (stack.is(ModItems.METER)) {
			return this::useMeter;
		} else if (stack.is(ItemTags.SHOVELS)) {
			return this::useShovel;
		} else if (stack.is(ModItems.SOAP)) {
			return this::useSoap;
		} else if (stack.is(ModItems.ALBUM)) {
			return (album, now, level, pos, player, hand) -> Hint.show(player, this.collect(level, pos, player));
		} else if (stack.is(Items.SHEARS)) {
			return this::useShears;
		} else if (stack.is(Items.BRUSH) && flower) {
			return this::useBrush;
		} else if (stack.is(ModItems.POLLEN) && flower) {
			return this::usePollen;
		}
		return null;
	}

	private static boolean isWater(ItemStack stack) {
		return stack.is(Items.POTION) && stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER);
	}

	private boolean isPotted(BlockGetter level, BlockPos pos) {
		return level.getBlockState(this.base(level, pos).below()).getBlock() instanceof PotBlock;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (this.isPotted(level, pos)) {
			if (PotBlock.isPot(stack)) {
				Hint.show(player, "how_to_repot");
				return InteractionResult.SUCCESS;
			}
			if (stack.is(ModItems.SUBSTRATE)) {
				BlockPos pot = this.base(level, pos).below();
				return level.getBlockState(pot).useItemOn(stack, level, player, hand, hit.withPosition(pot));
			}
		}
		var use = this.use(stack, state);
		if (use == null) {
			return super.useItemOn(stack, state, level, pos, player, hand, hit);
		}
		// En modo aventura se puede cuidar, pero no llevarse nada ni cortarlo.
		if (!player.mayBuild() && (stack.is(ItemTags.SHOVELS) || stack.is(Items.SHEARS))) {
			return InteractionResult.PASS;
		}
		if (level instanceof ServerLevel serverLevel) {
			use.on(stack, state, serverLevel, pos, player, hand);
		}
		return InteractionResult.SUCCESS;
	}

	private void useWater(ItemStack stack, BlockState state, ServerLevel level, BlockPos pos, Player player, InteractionHand hand) {
		if (isWater(stack)) {
			player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
		} else if (!WateringCanItem.pour(stack, player)) {
			Hint.show(player, "can_empty");
			return;
		}
		this.water(level, pos);
		this.cheer(level, pos);
		Hint.show(player, this.report(level.getBlockState(pos), level, pos));
	}

	private void useNameTag(ItemStack stack, BlockState state, ServerLevel level, BlockPos pos, Player player, InteractionHand hand) {
		var name = stack.get(DataComponents.CUSTOM_NAME);
		if (name == null) {
			Hint.show(player, "blank_tag");
		} else if (level.getBlockEntity(this.base(level, pos)) instanceof PlantBlockEntity plant) {
			plant.setName(name);
			stack.consume(1, player);
			this.cheer(level, pos);
			Hint.show(player, this.report(state, level, pos));
		}
	}

	private void useMeter(ItemStack stack, BlockState state, ServerLevel level, BlockPos pos, Player player, InteractionHand hand) {
		player.openMenu(new SimpleMenuProvider((id, inventory, reader) -> new MeterMenu(id, level, pos), Objects.requireNonNullElse(this.name(level, pos), CommonComponents.EMPTY)));
	}

	private void useShovel(ItemStack stack, BlockState state, ServerLevel level, BlockPos pos, Player player, InteractionHand hand) {
		if (!this.isTended(level, pos)) {
			Hint.show(player, "wild_stays");
			return;
		}
		stack.hurtAndBreak(1, player, hand);
		player.getInventory().placeItemBackInInventory(PlantedItem.of(Planted.lift(level, this.base(level, pos), false)), Prediction.SERVER_ONLY);
	}

	private void useSoap(ItemStack stack, BlockState state, ServerLevel level, BlockPos pos, Player player, InteractionHand hand) {
		if (!this.clean(level, pos)) {
			Hint.show(player, "wrong_remedy");
			return;
		}
		player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
		play(level, pos, SoundEvents.BOTTLE_EMPTY);
		this.cheer(level, pos);
	}

	private void useShears(ItemStack stack, BlockState state, ServerLevel level, BlockPos pos, Player player, InteractionHand hand) {
		if (!this.canPrune(state, level, pos)) {
			Hint.show(player, "too_small_to_cut");
			return;
		}
		this.prune(level, pos);
		stack.hurtAndBreak(1, player, hand);
	}

	private void useBrush(ItemStack stack, BlockState state, ServerLevel level, BlockPos pos, Player player, InteractionHand hand) {
		this.collectPollen(state, level, pos);
		stack.hurtAndBreak(1, player, hand);
	}

	private void usePollen(ItemStack stack, BlockState state, ServerLevel level, BlockPos pos, Player player, InteractionHand hand) {
		if (this.pollinate(state, level, pos, VarietyItem.variety(stack))) {
			stack.consume(1, player);
		} else {
			Hint.show(player, "incompatible");
		}
	}

	/** El que le han puesto con una etiqueta, o null. */
	public @Nullable Component name(BlockGetter level, BlockPos pos) {
		return level.getBlockEntity(this.base(level, pos)) instanceof PlantBlockEntity plant ? plant.name() : null;
	}

	/** Como esta, y si tiene nombre, quien es. */
	private Component report(BlockState state, ServerLevel level, BlockPos pos) {
		var name = this.name(level, pos);
		var condition = this.condition(state, level, pos).text();
		return name == null ? condition : Component.translatable("message.araceae.named", name, condition);
	}

	public boolean isTended(BlockGetter level, BlockPos pos) {
		return level.getBlockEntity(this.base(level, pos)) instanceof PlantBlockEntity plant && plant.care().tended();
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		// Agachado y con las manos vacias se levanta con maceta y todo.
		if (player.isSecondaryUseActive() && player.mayBuild() && player.getMainHandItem().isEmpty() && this.isPotted(level, pos)) {
			if (level instanceof ServerLevel serverLevel) {
				player.setItemInHand(InteractionHand.MAIN_HAND, PlantedItem.of(Planted.lift(serverLevel, this.base(level, pos), true)));
			}
			return InteractionResult.SUCCESS;
		}
		if (state.getValue(BLOOM) == Bloom.FRUIT) {
			if (level instanceof ServerLevel serverLevel) {
				this.harvest(state, serverLevel, pos);
			}
			return InteractionResult.SUCCESS;
		}
		// Con algo en la mano se deja pasar, para poder colocar bloques al lado. Y si lo de la otra mano sirve aqui, le toca a esa.
		if (!player.getMainHandItem().isEmpty() || this.use(player.getOffhandItem(), state) != null || this.isPotted(level, pos) && player.getOffhandItem().is(ModItems.SUBSTRATE)) {
			return InteractionResult.PASS;
		}
		if (level instanceof ServerLevel serverLevel) {
			Hint.show(player, this.report(state, serverLevel, pos));
			this.cheer(serverLevel, pos);
		}
		return InteractionResult.SUCCESS;
	}

	/** Un mimo: se balancea entera y, si tiene buena cara, suelta corazones. */
	private void cheer(ServerLevel level, BlockPos pos) {
		BlockPos base = this.base(level, pos);
		for (BlockPos piece = this.top(level, base); piece.getY() >= base.getY(); piece = piece.below()) {
			level.blockEvent(piece, this, 0, 0);
		}
		play(level, pos, SoundEvents.BIG_DRIPLEAF_TILT_UP);
		if (level.getBlockState(pos).getValue(LOOK) == Look.HEALTHY) {
			level.sendParticles(ParticleTypes.HEART, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 3, 0.3, 0.2, 0.3, 0);
			play(level, pos, SoundEvents.AMETHYST_BLOCK_CHIME);
		}
	}

	/** Llega a los clientes que la ven, que son quienes la mueven. */
	@Override
	protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int event, int value) {
		return level.getBlockEntity(pos) instanceof PlantBlockEntity plant && plant.triggerEvent(event, value);
	}

	/** Pega su foto en el album si es cultivada, adulta y sana. Devuelve lo que hay que decirle al jugador. */
	private Component collect(ServerLevel level, BlockPos pos, Player player) {
		var photos = Album.of(player);
		int total = Variety.values().length;
		if (photos.containsKey(this.variety)) {
			return Component.translatable("message.araceae.album.already", photos.size(), total);
		}
		if (!(level.getBlockEntity(this.base(level, pos)) instanceof PlantBlockEntity plant) || !plant.care().tended()) {
			return Component.translatable("message.araceae.album.wild");
		}
		// Cuenta la base: la punta de una trepadora casi siempre es joven.
		if (level.getBlockState(this.base(level, pos)).getValue(AGE) != ADULT) {
			return Component.translatable("message.araceae.album.small");
		}
		if (plant.care().look() != Look.HEALTHY) {
			return Component.translatable("message.araceae.album.sick");
		}
		Album.add(player, this.variety, (int) (level.getOverworldClockTime() / DAY) + 1);
		if (player instanceof ServerPlayer collector) {
			Album.award(collector);
		}
		boolean complete = photos.size() + 1 == total;
		level.sendParticles(complete ? ParticleTypes.TOTEM_OF_UNDYING : ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, complete ? 80 : 12, 0.4, 0.4, 0.4, 0.3);
		play(level, pos, complete ? SoundEvents.UI_TOAST_CHALLENGE_COMPLETE.value() : SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT);
		return complete ? Component.translatable("message.araceae.album.complete", total) : Component.translatable("message.araceae.album.added", this.variety.displayName(), photos.size() + 1, total);
	}

	/** Regar una silvestre es hacerse cargo de ella. */
	public void water(ServerLevel level, BlockPos pos) {
		this.tend(level, pos);
		BlockPos base = this.base(level, pos);
		if (level.getBlockEntity(base) instanceof PlantBlockEntity plant) {
			plant.care().water(Care.MAX_WATER);
			this.refresh(plant, level, base);
		}
		level.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 12, 0.3, 0.2, 0.3, 0);
		play(level, pos, SoundEvents.BOTTLE_EMPTY);
	}

	/** Le quita los bichitos. Falso si no tenia. */
	public boolean clean(ServerLevel level, BlockPos pos) {
		BlockPos base = this.base(level, pos);
		if (!(level.getBlockEntity(base) instanceof PlantBlockEntity plant) || !plant.care().clean()) {
			return false;
		}
		this.refresh(plant, level, base);
		return true;
	}

	/** Lo mas urgente. El resto lo cuenta el medidor. */
	public Condition condition(BlockState state, ServerLevel level, BlockPos pos) {
		Care care = level.getBlockEntity(this.base(level, pos)) instanceof PlantBlockEntity plant && plant.care().tended() ? plant.care() : null;
		if (care != null && care.problem() != null) {
			return care.problem();
		}
		if (isRootbound(state, level, pos)) {
			return Condition.ROOTBOUND;
		}
		if (this.isCramped(state, level, pos)) {
			return Condition.CRAMPED;
		}
		Condition place = Condition.valueOf(Health.of(level, pos, this.variety).name());
		return place == Condition.GOOD && care != null && !care.thrives() ? Condition.WEAK : place;
	}

	/** Por la base, si ya es joven o tiene tramos encima; por un tramo de arriba, siempre. */
	public boolean canPrune(BlockState state, BlockGetter level, BlockPos pos) {
		BlockPos base = this.base(level, pos);
		return state.getValue(AGE) >= 2 || !pos.equals(base) || !this.top(level, base).equals(base);
	}

	/** Corta por ahi: cae todo lo que hay de ese tramo para arriba, un esqueje por tramo. La base rebrota. */
	public void prune(ServerLevel level, BlockPos pos) {
		BlockPos base = this.base(level, pos);
		// De arriba abajo, para que ninguno se quede sin apoyo antes de tiempo.
		for (BlockPos piece = this.top(level, base); piece.getY() >= pos.getY() && !piece.equals(base); piece = piece.below()) {
			this.takeCutting(level, piece);
			level.destroyBlock(piece, false);
		}
		if (pos.equals(base)) {
			this.cutBack(level, base);
		}
		if (level.getBlockEntity(base) instanceof PlantBlockEntity plant && plant.care().tended()) {
			plant.care().prune();
			this.refresh(plant, level, base);
		}
		play(level, pos, SoundEvents.SHEEP_SHEAR);
	}

	/** Suelta un esqueje con nudo y, si lo hay, el fruto. */
	private void takeCutting(ServerLevel level, BlockPos pos) {
		var state = level.getBlockState(pos);
		if (state.getValue(BLOOM) == Bloom.FRUIT) {
			this.harvest(state, level, pos);
		}
		Block.popResource(level, pos, this.cutting(this.offspring(state, level.getRandom())));
	}

	/** Deja la base juvenil, con las hojas pequenas que tuviera. */
	private void cutBack(ServerLevel level, BlockPos base) {
		var state = level.getBlockState(base);
		int age = Math.min(state.getValue(AGE), 1);
		if (state.getValue(AGE) <= age) {
			return;
		}
		this.takeCutting(level, base);
		if (level.getBlockEntity(base) instanceof PlantBlockEntity plant) {
			plant.setSeeds(null);
		}
		var stump = state.setValue(AGE, age).setValue(BLOOM, Bloom.NONE);
		int least = Leaves.least(age, this.isHeld(stump));
		int[] leaves = Leaves.small(this.leaves(state, level, base), age, least);
		while (leaves.length < least) {
			leaves = Leaves.sprout(leaves, age, this.variegation(stump), level.getRandom());
		}
		this.change(stump, leaves, level, base);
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
		Block.popResource(level, pos, fruit(seeds, level.getRandom()));
		this.change(state.setValue(BLOOM, Bloom.NONE), level, pos);
		play(level, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES);
	}

	/** Arrancarla con el fruto maduro no lo echa a perder. */
	@Override
	protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
		var drops = super.getDrops(state, params);
		if (state.getValue(BLOOM) != Bloom.FRUIT) {
			return drops;
		}
		var seeds = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof PlantBlockEntity plant && plant.seeds() != null ? plant.seeds() : this.variety;
		var more = new ArrayList<>(drops);
		more.add(fruit(seeds, params.getLevel().getRandom()));
		return more;
	}

	/** De 2 a 4 semillas. */
	private static ItemStack fruit(Variety seeds, RandomSource random) {
		return VarietyItem.of(ModItems.SEEDS, seeds, 2 + random.nextInt(3));
	}

	private static void play(ServerLevel level, BlockPos pos, SoundEvent sound) {
		level.playSound(null, pos, sound, SoundSource.BLOCKS, 1, 0.9F + level.getRandom().nextFloat() * 0.2F);
	}

	@Override
	protected ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData) {
		return this.cutting(state);
	}

	// --- Polvo de hueso: adelanta una hoja la mitad de las veces, pero no hace trepar ni extenderse.

	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
		return state.getValue(AGE) < ADULT && state.getValue(LOOK) == Look.HEALTHY
				&& !this.isStuck(state, this.leaves(state, level, pos).length, level, pos);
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
