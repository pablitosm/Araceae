package es.hinata.araceae.plant;

import es.hinata.araceae.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** El sustrato de una maceta. Las de antes de la mesa no tienen: llevan tierra sin mas. */
public final class PotBlockEntity extends BlockEntity {
	private @Nullable Mix mix;

	public PotBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlocks.POT_ENTITY, pos, state);
	}

	public @Nullable Mix mix() {
		return this.mix;
	}

	public void fill(@Nullable Mix mix) {
		this.mix = mix;
		this.setChanged();
	}

	/** Cierto si es de los que le gustan a esa planta. */
	public boolean suits(Variety plant, int age) {
		return this.mix != null && Soil.suits(plant, age, this.mix, this.getBlockState().getBlock() instanceof PotBlock pot && pot.slotted());
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.storeNullable("mix", Mix.CODEC, this.mix);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.mix = input.read("mix", Mix.CODEC).orElse(null);
	}
}
