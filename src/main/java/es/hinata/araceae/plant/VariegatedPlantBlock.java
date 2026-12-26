package es.hinata.araceae.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Quimera inestable: mientras crece, cada hoja nueva puede salir mas verde o mas blanca. De adulta ya no cambia. */
public final class VariegatedPlantBlock extends ClimbingPlantBlock {
	/** Casi verde, a medias, o albina del todo, que es la mas rara y crece mas despacio. */
	public static final IntegerProperty VARIEGATION = IntegerProperty.create("variegation", 0, 2);
	private static final float LEAF_SHIFT = 0.1F;
	private static final float CUTTING_SHIFT = 0.25F;
	/** De las que cambian estando a medias, las que se quedan sin verde. */
	private static final float GHOSTS = 0.2F;
	private static final int GHOST_SLOWNESS = 2;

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
		return random.nextFloat() >= chance ? variegation : variegation == 1 ? (random.nextFloat() < GHOSTS ? 2 : 0) : 1;
	}

	@Override
	protected BlockState newLeaf(BlockState state, RandomSource random) {
		return state.getValue(AGE) == ADULT ? state : state.setValue(VARIEGATION, shift(state.getValue(VARIEGATION), LEAF_SHIFT, random));
	}

	@Override
	public int variegation(BlockState state) {
		return state.getValue(VARIEGATION);
	}

	@Override
	protected BlockState offspring(BlockState parent, RandomSource random) {
		return super.offspring(parent, random).setValue(VARIEGATION, shift(parent.getValue(VARIEGATION), CUTTING_SHIFT, random));
	}

	/** Sin verde se alimenta peor. */
	@Override
	protected float slowness(BlockState state, LevelReader level, BlockPos pos) {
		return super.slowness(state, level, pos) * (state.getValue(VARIEGATION) == 2 ? GHOST_SLOWNESS : 1);
	}

	@Override
	public ItemStack cutting(BlockState state) {
		return withState(super.cutting(state), BlockItemStateProperties.EMPTY.with(VARIEGATION, state));
	}
}
