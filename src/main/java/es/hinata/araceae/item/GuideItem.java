package es.hinata.araceae.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.WrittenBookItem;
import net.minecraft.world.level.Level;

/** La guia. En la mano abre su propio libro; en un atril se lee como un libro escrito, con las paginas de Guide. */
public final class GuideItem extends WrittenBookItem {
	/** Abre la pantalla: la pone el cliente. */
	public static Runnable opener = () -> {
	};

	public GuideItem(Item.Properties properties) {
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
