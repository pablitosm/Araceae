package es.hinata.araceae.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Quimera inestable: cada hoja nueva puede salir mas verde o mas blanca. */
public final class VariegatedPlantBlock extends ClimbingPlantBlock {
	/** Casi verde, a medias, o albina del todo, que ya no crece hasta que se poda. */
	public static final IntegerProperty VARIEGATION = IntegerProperty.create("variegation", 0, 2);
	private static final float LEAF_SHIFT = 0.15F;
	private static final float CUTTING_SHIFT = 0.25F;

	public VariegatedPlantBlock(Variety variety, BlockBehaviour.Properties properties) {
		super(variety, properties);
		this.registerDefaultState(this.defaultBlockState().setValue(VARIEGATION, 1));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(VARIEGATION);
	}

	private static int shift(int variegation, float chance, RandomSource random) {
		return random.nextFloat() >= chance ? variegation : variegation == 1 ? (random.nextBoolean() ? 0 : 2) : 1;
	}

	@Override
	protected BlockState newLeaf(BlockState state, RandomSource random) {
		return state.setValue(VARIEGATION, shift(state.getValue(VARIEGATION), LEAF_SHIFT, random));
	}

	@Override
	public int variegation(BlockState state) {
		return state.getValue(VARIEGATION);
	}

	@Override
	protected BlockState offspring(BlockState parent, RandomSource random) {
		return super.offspring(parent, random).setValue(VARIEGATION, shift(parent.getValue(VARIEGATION), CUTTING_SHIFT, random));
	}

	@Override
	public boolean hasChlorophyll(BlockState state) {
		return state.getValue(VARIEGATION) < 2;
	}

	/** La albina se poda antes: es lo que se hace para que rebrote con verde. */
	@Override
	public boolean canPrune(BlockState state) {
		return super.canPrune(state) || !this.hasChlorophyll(state);
	}

	@Override
	public void prune(BlockState state, ServerLevel level, BlockPos pos) {
		super.prune(state, level, pos);
		if (!this.hasChlorophyll(state)) {
			this.change(level.getBlockState(pos).setValue(VARIEGATION, 1), level, pos);
		}
	}

	@Override
	public ItemStack cutting(BlockState state) {
		return withState(super.cutting(state), BlockItemStateProperties.EMPTY.with(VARIEGATION, state));
	}
}
