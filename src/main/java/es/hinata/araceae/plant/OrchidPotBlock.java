package es.hinata.araceae.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Maceta de orquidea, con ranuras: entra mas aire, y asi le valen mas sustratos a la planta. */
public final class OrchidPotBlock extends ClearPotBlock {
	private final VoxelShape shape;

	/** width: lo que mide de ancho su dibujo. */
	public OrchidPotBlock(int width, BlockBehaviour.Properties properties) {
		super(properties);
		this.shape = Block.column(width, 0, 10);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return this.shape;
	}

	@Override
	public boolean slotted() {
		return true;
	}
}
