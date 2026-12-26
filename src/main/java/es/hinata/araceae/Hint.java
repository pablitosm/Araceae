package es.hinata.araceae;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Las frases que salen un momento encima de la barra. */
public final class Hint {
	private Hint() {
	}

	/** La de message.araceae con ese nombre. */
	public static void show(Player player, String key, Object... args) {
		show(player, Component.translatable("message.araceae." + key, args));
	}

	/** Solo desde el servidor: en el cliente no hace nada. */
	public static void show(Player player, Component message) {
		if (player instanceof ServerPlayer serverPlayer) {
			serverPlayer.sendSystemMessage(message, true);
		}
	}
}
