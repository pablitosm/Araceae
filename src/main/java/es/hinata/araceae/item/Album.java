package es.hinata.araceae.item;

import com.mojang.serialization.Codec;
import es.hinata.araceae.Araceae;
import es.hinata.araceae.plant.Variety;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.player.Player;

/** Las plantas que ha conseguido cada jugador y el dia de cada una. Va con el jugador y no con el objeto: perder el album no borra las fotos. */
public final class Album {
	private static final AttachmentType<Map<Variety, Integer>> PHOTOS = AttachmentRegistry.create(Araceae.id("album"), builder -> builder
			.persistent(Codec.unboundedMap(Variety.CODEC, Codec.INT))
			.syncWith(ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8.map(Variety::byId, Variety::id), ByteBufCodecs.VAR_INT), AttachmentSyncPredicate.targetOnly())
			.copyOnDeath());

	private Album() {
	}

	public static Map<Variety, Integer> of(Player player) {
		return Collections.unmodifiableMap(player.getAttachedOrElse(PHOTOS, Map.of()));
	}

	/** Falso si ya la tenia. */
	public static boolean add(Player player, Variety variety, int day) {
		Map<Variety, Integer> photos = new EnumMap<>(Variety.class);
		photos.putAll(of(player));
		if (photos.putIfAbsent(variety, day) != null) {
			return false;
		}
		player.setAttached(PHOTOS, photos);
		return true;
	}

	/** Carga la clase, y con ella el registro. */
	public static void register() {
	}
}
