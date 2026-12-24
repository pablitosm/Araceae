package es.hinata.araceae.plant;

import net.minecraft.world.level.block.state.BlockBehaviour;

/** Maceta de orquidea, con ranuras: entra mas aire, y asi le valen mas sustratos a la planta. */
public final class OrchidPotBlock extends ClearPotBlock {
	public OrchidPotBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	public boolean slotted() {
		return true;
	}
}
