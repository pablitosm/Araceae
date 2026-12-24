package es.hinata.araceae.plant;

import es.hinata.araceae.item.Album;
import es.hinata.araceae.item.PlantedItem;
import es.hinata.araceae.item.VarietyItem;
import es.hinata.araceae.item.WateringCanItem;
import es.hinata.araceae.menu.MeterMenu;
import es.hinata.araceae.registry.ModBlocks;
import es.hinata.araceae.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.level.block.Blocks;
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
	private static final int CONTAGION_RANGE = 3;
	private static final float CONTAGION = 0.03F;
	private static final int WATERING = 35;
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

	/** Falso si no tiene verde con que alimentarse. */
	public boolean hasChlorophyll(BlockState state) {
		return true;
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
			if (!plant.care().thrives() || !state.is(this) || this.fit(level, base).stifles()) {
				return;
			}
		}
		if (health.slowdown() > 0 && this.hasChlorophyll(state) && random.nextInt(health.slowdown()) == 0) {
			this.live(state, level, pos, random);
		}
	}

	/** Como le va el sustrato de su maceta. En el suelo, y en las macetas de antes, bien. */
	public Soil.Fit fit(BlockGetter level, BlockPos base) {
		var state = level.getBlockState(base);
		return state.is(this) && level.getBlockEntity(base.below()) instanceof PotBlockEntity pot ? pot.fit(this.variety, state.getValue(AGE)) : Soil.Fit.GOOD;
	}

	/** Pasa el tiempo para una planta cultivada: bebe, enferma, contagia y, si no puede mas, se va secando. */
	private void age(PlantBlockEntity plant, Health health, ServerLevel level, BlockPos pos, RandomSource random) {
		Care care = plant.care();
		var pot = level.getBlockState(pos.below()).getBlock() instanceof PotBlock found ? found : null;
		var site = new Care.Site(health, level.isRainingAt(pos), level.isBrightOutside(), pot != null, this.fit(level, pos), pot != null && pot.slotted());
		if (level.getBlockEntity(pos.below()) instanceof PotBlockEntity substrate) {
			substrate.age();
		}
		boolean alive = care.step(site, this.variety, random);
		if (alive && care.water() < DripTankBlock.THIRSTY && DripTankBlock.drink(level, pos)) {
			care.water(WATERING);
		}
		if (care.ailment().contagious()) {
			spread(care.ailment(), level, pos, random);
		}
		if (alive || this.wither(level, pos)) {
			this.refresh(plant, level, pos);
		}
	}

	private static void spread(Ailment ailment, ServerLevel level, BlockPos pos, RandomSource random) {
		for (BlockPos near : BlockPos.betweenClosed(pos.offset(-CONTAGION_RANGE, -1, -CONTAGION_RANGE), pos.offset(CONTAGION_RANGE, 1, CONTAGION_RANGE))) {
			if (level.hasChunkAt(near) && level.getBlockState(near).getBlock() instanceof PlantBlock block && level.getBlockEntity(near) instanceof PlantBlockEntity plant
					&& plant.care().tended() && random.nextFloat() < CONTAGION && plant.care().infect(ailment)) {
				block.refresh(plant, level, near.immutable());
			}
		}
	}

	/** Pierde el tramo de arriba, luego las hojas de una en una, las viejas primero, y al final se seca. Falso si ha muerto. */
	private boolean wither(ServerLevel level, BlockPos base) {
		BlockPos top = this.top(level, base);
		var state = level.getBlockState(base);
		if (!top.equals(base)) {
			level.destroyBlock(top, false);
			return true;
		}
		int[] leaves = this.leaves(state, level, base);
		if (leaves.length > 1) {
			int age = state.getValue(AGE);
			boolean younger = leaves.length <= Leaves.least(age, this.isHeld(state));
			this.change(state.setValue(AGE, younger ? age - 1 : age).setValue(BLOOM, Bloom.NONE), Leaves.shed(leaves), level, base);
		} else {
			this.change(level.getBlockState(base.below()).getBlock() instanceof PotBlock pot ? ModBlocks.DEAD_PLANT.in(pot) : Blocks.DEAD_BUSH.defaultBlockState(), level, base);
			return false;
		}
		return true;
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
			}
		} else if (random.nextFloat() * this.slowness(state, level, pos) < this.leavesToCome(state)) {
			this.grow(state, level, pos, random);
		} else if (state.getValue(AGE) == ADULT && state.getValue(BLOOM) == Bloom.NONE && this.variety.flowers() && random.nextInt(BLOOM_CHANCE) == 0 && this.isRested(level, pos)) {
			this.change(state.setValue(BLOOM, Bloom.FLOWER), level, pos);
		}
	}

	/** Una orquidea cultivada no vuelve a florecer hasta que la dejan secarse un poco. Al decir que si, empieza a contar otra vez. */
	private boolean isRested(ServerLevel level, BlockPos pos) {
		if (this.variety.group() != Variety.Group.ORCHID || !(level.getBlockEntity(pos) instanceof PlantBlockEntity plant) || !plant.care().tended()) {
			return true;
		}
		boolean rested = plant.care().rested();
		if (rested) {
			plant.care().bloomed();
			plant.setChanged();
		}
		return rested;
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

	/** En un vasito los esquejes arraigan el doble de rapido. */
	private int slowness(BlockState state, LevelReader level, BlockPos pos) {
		boolean rooting = state.getValue(AGE) < 2 && level.getBlockState(pos.below()).getBlock() instanceof CupBlock;
		return rooting ? Math.max(1, this.variety.slowness() / 2) : this.variety.slowness();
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

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		boolean flower = state.getValue(BLOOM) == Bloom.FLOWER;
		boolean bottle = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).is(Potions.WATER) && stack.is(Items.POTION);
		if (bottle || stack.is(ModItems.WATERING_CAN)) {
			if (level instanceof ServerLevel serverLevel) {
				if (bottle) {
					player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
				} else if (!WateringCanItem.pour(stack, player)) {
					tell(player, Component.translatable("message.araceae.can_empty"));
					return InteractionResult.SUCCESS;
				}
				this.water(serverLevel, pos);
				tell(player, this.condition(level.getBlockState(pos), serverLevel, pos).text());
			}
			return InteractionResult.SUCCESS;
		}
		if (stack.is(ModItems.METER)) {
			if (level instanceof ServerLevel serverLevel) {
				player.openMenu(new SimpleMenuProvider((id, inventory, reader) -> new MeterMenu(id, serverLevel, pos), this.variety.displayName()));
			}
			return InteractionResult.SUCCESS;
		}
		if (PotBlock.isPot(stack) && level.getBlockState(this.base(level, pos).below()).getBlock() instanceof PotBlock) {
			tell(player, Component.translatable("message.araceae.how_to_repot"));
			return InteractionResult.SUCCESS;
		}
		if (stack.is(ModItems.SUBSTRATE) && level.getBlockState(this.base(level, pos).below()).getBlock() instanceof PotBlock) {
			return level.getBlockState(this.base(level, pos).below()).useItemOn(stack, level, player, hand, hit.withPosition(this.base(level, pos).below()));
		}
		if (stack.is(ItemTags.SHOVELS)) {
			if (level instanceof ServerLevel serverLevel) {
				if (this.isTended(level, pos)) {
					stack.hurtAndBreak(1, player, hand);
					player.getInventory().placeItemBackInInventory(PlantedItem.of(Planted.lift(serverLevel, this.base(level, pos), false)), Prediction.SERVER_ONLY);
				} else {
					tell(player, Component.translatable("message.araceae.wild_stays"));
				}
			}
			return InteractionResult.SUCCESS;
		}
		if (stack.is(ModItems.SOAP) || stack.is(ModItems.FUNGICIDE)) {
			if (level instanceof ServerLevel serverLevel) {
				if (this.treat(serverLevel, pos, stack.is(ModItems.SOAP) ? Ailment.Remedy.SOAP : Ailment.Remedy.FUNGICIDE)) {
					player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
					play(serverLevel, pos, SoundEvents.BOTTLE_EMPTY);
				} else {
					tell(player, Component.translatable("message.araceae.wrong_remedy"));
				}
			}
			return InteractionResult.SUCCESS;
		}
		if (stack.is(ModItems.ALBUM)) {
			if (level instanceof ServerLevel serverLevel) {
				tell(player, this.collect(state, serverLevel, pos, player));
			}
			return InteractionResult.SUCCESS;
		}
		if (stack.is(Items.SHEARS)) {
			if (level instanceof ServerLevel serverLevel) {
				if (this.treat(serverLevel, pos, Ailment.Remedy.SHEARS)) {
					play(serverLevel, pos, SoundEvents.SHEEP_SHEAR);
				} else if (this.canPrune(state, level, pos)) {
					this.prune(serverLevel, pos);
				} else {
					tell(player, Component.translatable("message.araceae.too_small_to_cut"));
					return InteractionResult.SUCCESS;
				}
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

	private boolean isTended(BlockGetter level, BlockPos pos) {
		return level.getBlockEntity(this.base(level, pos)) instanceof PlantBlockEntity plant && plant.care().tended();
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		// Agachado y con las manos vacias se levanta con maceta y todo.
		if (player.isSecondaryUseActive() && player.getMainHandItem().isEmpty() && level.getBlockState(this.base(level, pos).below()).getBlock() instanceof PotBlock) {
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
		// Con algo en la mano se deja pasar, para poder colocar bloques al lado.
		if (!player.getMainHandItem().isEmpty()) {
			return InteractionResult.PASS;
		}
		if (level instanceof ServerLevel serverLevel) {
			tell(player, this.condition(state, serverLevel, pos).text());
		}
		return InteractionResult.SUCCESS;
	}

	/** Pega su foto en el album si es cultivada, adulta y sana. Devuelve lo que hay que decirle al jugador. */
	private Component collect(BlockState state, ServerLevel level, BlockPos pos, Player player) {
		var photos = Album.of(player);
		int total = Variety.values().length;
		if (photos.containsKey(this.variety)) {
			return Component.translatable("message.araceae.album.already", photos.size(), total);
		}
		if (!(level.getBlockEntity(this.base(level, pos)) instanceof PlantBlockEntity plant) || !plant.care().tended()) {
			return Component.translatable("message.araceae.album.wild");
		}
		if (state.getValue(AGE) != ADULT) {
			return Component.translatable("message.araceae.album.small");
		}
		if (plant.care().look() != Look.HEALTHY) {
			return Component.translatable("message.araceae.album.sick");
		}
		Album.add(player, this.variety, (int) (level.getOverworldClockTime() / DAY) + 1);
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
			plant.care().water(WATERING);
			this.refresh(plant, level, base);
		}
		level.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 12, 0.3, 0.2, 0.3, 0);
		play(level, pos, SoundEvents.BOTTLE_EMPTY);
	}

	/** Falso si ese remedio no le hace falta. */
	public boolean treat(ServerLevel level, BlockPos pos, Ailment.Remedy remedy) {
		BlockPos base = this.base(level, pos);
		if (!(level.getBlockEntity(base) instanceof PlantBlockEntity plant) || !plant.care().treat(remedy)) {
			return false;
		}
		this.refresh(plant, level, base);
		return true;
	}

	private static void tell(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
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
		if (!this.hasChlorophyll(state)) {
			return Condition.ALBINO;
		}
		Soil.Fit fit = care == null ? Soil.Fit.GOOD : this.fit(level, this.base(level, pos));
		if (fit != Soil.Fit.GOOD) {
			return Condition.valueOf("SOIL_" + fit.name());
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

	/** Deja la base juvenil, con las hojas pequenas que tuviera. Si ya era pequena no da esqueje. */
	private void cutBack(ServerLevel level, BlockPos base) {
		var state = level.getBlockState(base);
		int age = Math.min(state.getValue(AGE), 1);
		if (state.getValue(AGE) > age) {
			this.takeCutting(level, base);
		} else if (this.hasChlorophyll(state)) {
			return;
		}
		if (level.getBlockEntity(base) instanceof PlantBlockEntity plant) {
			plant.setSeeds(null);
		}
		var stump = this.resprout(state).setValue(AGE, age).setValue(BLOOM, Bloom.NONE);
		int least = Leaves.least(age, this.isHeld(stump));
		int[] leaves = this.hasChlorophyll(state) ? Leaves.small(this.leaves(state, level, base), age, least) : new int[0];
		while (leaves.length < least) {
			leaves = Leaves.sprout(leaves, age, this.variegation(stump), level.getRandom());
		}
		this.change(stump, leaves, level, base);
	}

	/** Como rebrota despues de cortarla. */
	protected BlockState resprout(BlockState state) {
		return state;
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
		return state.getValue(AGE) < ADULT && state.getValue(LOOK) == Look.HEALTHY && this.hasChlorophyll(state)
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
