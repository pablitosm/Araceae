package es.hinata.araceae.plant;

import es.hinata.araceae.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** Recuerda de que cruce son las semillas del fruto. */
public final class PlantBlockEntity extends BlockEntity {
	private @Nullable Variety seeds;

	public PlantBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlocks.PLANT_ENTITY, pos, state);
	}

	public @Nullable Variety seeds() {
		return this.seeds;
	}

	public void setSeeds(@Nullable Variety seeds) {
		this.seeds = seeds;
		this.setChanged();
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.storeNullable("seeds", Variety.CODEC, this.seeds);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.seeds = input.read("seeds", Variety.CODEC).orElse(null);
	}
}
