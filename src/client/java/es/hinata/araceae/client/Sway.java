package es.hinata.araceae.client;

import es.hinata.araceae.plant.PlantBlockEntity;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.ObjIntConsumer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** El balanceo de las plantas al tocarlas y las hojas que se abren al salir. Solo se redibujan mientras se mueven. */
final class Sway {
	private static final int TICKS = 16;
	/** Lo que se inclina al principio, en pixeles por pixel de alto. */
	private static final float REACH = 0.13F;
	private static final Map<PlantBlockEntity, Integer> MOVING = new LinkedHashMap<>();
	/** Lo que tarda en abrirse una hoja nueva. */
	private static final int OPENING = 30;
	/** Mas lejos no se aprecia, y redibujar una casa llena por cada hoja costaria lo suyo. */
	private static final double SEEN = 16;
	private static final Map<PlantBlockEntity, Integer> OPENED = new LinkedHashMap<>();

	private Sway() {
	}

	static void register() {
		PlantBlockEntity.swayer = plant -> MOVING.put(plant, 0);
		PlantBlockEntity.opener = plant -> {
			var player = Minecraft.getInstance().player;
			if (player != null && plant.getBlockPos().closerToCenterThan(player.position(), SEEN)) {
				OPENED.put(plant, 0);
				plant.open(0);
			}
		};
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			advance(client.level, MOVING, TICKS, (plant, age) -> plant.lean(age >= TICKS ? 0 : lean(age)));
			advance(client.level, OPENED, OPENING, (plant, age) -> plant.open(open(age)));
		});
	}

	private static void advance(@Nullable Level level, Map<PlantBlockEntity, Integer> plants, int ticks, ObjIntConsumer<PlantBlockEntity> draw) {
		plants.entrySet().removeIf(each -> {
			var plant = each.getKey();
			if (plant.isRemoved() || plant.getLevel() != level) {
				return true;
			}
			int age = each.getValue() + 1;
			each.setValue(age);
			draw.accept(plant, age);
			return age >= ticks;
		});
	}

	/** Deprisa al principio y despacio al final. */
	private static float open(int age) {
		float left = 1 - Math.min(1, (float) age / OPENING);
		return 1 - left * left;
	}

	/** De un lado a otro, cada vez menos. */
	private static float lean(int age) {
		return (float) Math.sin(age * 0.9) * REACH * (1 - (float) age / TICKS);
	}
}
