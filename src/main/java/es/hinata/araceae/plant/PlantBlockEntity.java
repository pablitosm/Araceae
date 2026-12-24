package es.hinata.araceae.plant;

import es.hinata.araceae.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** Guarda las hojas que le han ido saliendo, de que cruce son las semillas del fruto y, en la base de la planta, como la cuidan. */
public final class PlantBlockEntity extends BlockEntity {
	private final Care care;
	private @Nullable Variety seeds;
	/** No se modifica: se cambia entera, porque el dibujo la lee desde otros hilos. */
	private volatile int[] leaves = {};

	public PlantBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlocks.PLANT_ENTITY, pos, state);
		this.care = new Care(state.getBlock() instanceof PlantBlock block ? block.variety() : Variety.MONSTERA_DELICIOSA);
	}

	/** Quien lo cambie tiene que llamar a setChanged. */
	public Care care() {
		return this.care;
	}

	public @Nullable Variety seeds() {
		return this.seeds;
	}

	public void setSeeds(@Nullable Variety seeds) {
		this.seeds = seeds;
		this.setChanged();
	}

	/** Vacia si nunca la hemos visto crecer. Mejor preguntar a PlantBlock.leaves. */
	public int[] leaves() {
		return this.leaves;
	}

	public void setLeaves(int[] leaves) {
		this.leaves = leaves;
		this.setChanged();
	}

	/** Lo que necesita el modelo para dibujarla. */
	@Override
	public Object getRenderData() {
		return this.leaves;
	}

	// Al cliente solo le hacen falta las hojas.

	@Override
	public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
		var tag = new CompoundTag();
		tag.putIntArray("leaves", this.leaves);
		return tag;
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.storeNullable("seeds", Variety.CODEC, this.seeds);
		if (this.leaves.length > 0) {
			output.putIntArray("leaves", this.leaves);
		}
		this.care.save(output);
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		this.seeds = input.read("seeds", Variety.CODEC).orElse(null);
		this.care.load(input);
		this.leaves = input.getIntArray("leaves").orElseGet(() -> new int[0]);
		if (this.level != null && this.level.isClientSide()) {
			// Las hojas no estan en el estado del bloque: hay que pedir que se redibuje.
			this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 0);
		}
	}
}
