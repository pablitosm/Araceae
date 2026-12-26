package es.hinata.araceae.plant;

import es.hinata.araceae.registry.ModBlocks;
import java.util.Arrays;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** Guarda las hojas que le han ido saliendo, de que cruce son las semillas del fruto y, en la base de la planta, como la cuidan. */
public final class PlantBlockEntity extends BlockEntity {
	/** Lo que necesita el modelo para dibujarla: sus hojas, lo que se inclina ahora mismo y lo abierta que esta la mas nueva, de 0 a 1. */
	public record Drawing(int[] leaves, float lean, float open) {
	}

	/** Lo pone el cliente: empieza a mover la planta. */
	public static Consumer<PlantBlockEntity> swayer = plant -> {
	};
	/** Lo pone el cliente: empieza a abrir la hoja nueva. */
	public static Consumer<PlantBlockEntity> opener = plant -> {
	};
	private final Care care = new Care();
	private @Nullable Variety seeds;
	/** No se modifica: se cambia entera, porque el dibujo la lee desde otros hilos. */
	private volatile int[] leaves = {};
	private volatile float lean;
	private volatile float open = 1;
	/** Solo en la base. */
	private @Nullable Component name;
	/** Lo lleva PlantOutline. */
	PlantOutline.@Nullable Made outline;

	public PlantBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlocks.PLANT_ENTITY, pos, state);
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

	public @Nullable Component name() {
		return this.name;
	}

	public void setName(Component name) {
		this.name = name;
		this.setChanged();
		// El medidor lo ensena en el cliente.
		this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), Block.UPDATE_CLIENTS);
	}

	/** Vacia si nunca la hemos visto crecer. Mejor preguntar a PlantBlock.leaves. */
	public int[] leaves() {
		return this.leaves;
	}

	public void setLeaves(int[] leaves) {
		this.leaves = leaves;
		this.setChanged();
	}

	@Override
	public Object getRenderData() {
		return new Drawing(this.leaves, this.lean, this.open);
	}

	@Override
	public boolean triggerEvent(int event, int value) {
		if (this.level != null && this.level.isClientSide()) {
			swayer.accept(this);
		}
		return true;
	}

	/** Solo en el cliente. */
	public void lean(float lean) {
		this.lean = lean;
		this.redraw();
	}

	/** Solo en el cliente. */
	public void open(float open) {
		this.open = open;
		this.redraw();
	}

	/** Ni las hojas ni lo que se inclina estan en el estado del bloque: hay que pedir que se redibuje. */
	private void redraw() {
		this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 0);
	}

	// Al cliente solo le hacen falta las hojas y el nombre.

	@Override
	public CompoundTag getUpdateTag(HolderGetter.Provider registries) {
		var tag = new CompoundTag();
		tag.putIntArray("leaves", this.leaves);
		tag.storeNullable("name", ComponentSerialization.CODEC, registries.createSerializationContext(NbtOps.INSTANCE), this.name);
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
		output.storeNullable("name", ComponentSerialization.CODEC, this.name);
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
		this.name = input.read("name", ComponentSerialization.CODEC).orElse(null);
		int[] before = this.leaves;
		this.leaves = input.getIntArray("leaves").orElseGet(() -> new int[0]);
		if (this.level != null && this.level.isClientSide()) {
			this.redraw();
			// Sin hojas de antes puede ser que acabemos de llegar: solo se abre la que sale delante de nosotros. Y al podar, la ultima ya estaba.
			if (before.length > 0 && this.leaves.length > 0 && Arrays.stream(before).noneMatch(leaf -> leaf == this.leaves[this.leaves.length - 1])) {
				opener.accept(this);
			}
		}
	}
}
