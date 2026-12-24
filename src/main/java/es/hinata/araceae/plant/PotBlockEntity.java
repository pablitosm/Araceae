package es.hinata.araceae.plant;

import es.hinata.araceae.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** El sustrato de una maceta y lo que lleva deshecho. Las de antes de la mesa no tienen: llevan tierra sin mas. */
public final class PotBlockEntity extends BlockEntity {
	private @Nullable Mix mix;
	private int wear;

	public PotBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlocks.POT_ENTITY, pos, state);
	}

	public @Nullable Mix mix() {
		return this.mix;
	}

	public int wear() {
		return this.wear;
	}

	public void fill(@Nullable Mix mix, int wear) {
		this.mix = mix;
		this.wear = wear;
		this.setChanged();
	}

	/** Se va deshaciendo, un poco cada vez que la planta vive. */
	public void age() {
		if (this.mix != null && this.wear < Mix.MAX_WEAR) {
			this.wear++;
			this.setChanged();
		}
	}

	public Soil.Fit fit(Variety plant, int age) {
		return this.mix == null ? Soil.Fit.GOOD : Soil.fit(plant, age, this.mix, this.wear, this.getBlockState().getBlock() instanceof PotBlock pot && pot.slotted());
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.storeNullable("mix", Mix.CODEC, this.mix);
		output.putInt("wear", this.wear);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.mix = input.read("mix", Mix.CODEC).orElse(null);
		this.wear = input.getIntOr("wear", 0);
	}
}
