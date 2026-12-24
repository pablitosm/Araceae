package es.hinata.araceae.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** El album del coleccionista: en la mano se abre; en una planta, que lo mira PlantBlock, pega su foto. */
public final class AlbumItem extends Item {
	/** Abre la pantalla: la pone el cliente. */
	public static Runnable opener = () -> {
	};

	public AlbumItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (level.isClientSide()) {
			opener.run();
		}
		return InteractionResult.SUCCESS;
	}
}
