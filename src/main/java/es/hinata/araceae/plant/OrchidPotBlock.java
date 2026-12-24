package es.hinata.araceae.plant;

import net.minecraft.world.level.block.state.BlockBehaviour;

/** Maceta de orquidea, con ranuras: entra aire y escurre antes. A una planta de tierra se le seca. */
public final class OrchidPotBlock extends ClearPotBlock {
	public OrchidPotBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	public boolean slotted() {
		return true;
	}
}
