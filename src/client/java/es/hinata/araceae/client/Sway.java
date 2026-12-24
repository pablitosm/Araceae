package es.hinata.araceae.client;

import es.hinata.araceae.plant.PlantBlockEntity;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

/** El balanceo de las plantas al tocarlas. Solo se redibujan mientras se mueven. */
final class Sway {
	private static final int TICKS = 16;
	/** Lo que se inclina al principio, en pixeles por pixel de alto. */
	private static final float REACH = 0.13F;
	private static final Map<PlantBlockEntity, Integer> MOVING = new LinkedHashMap<>();

	private Sway() {
	}

	static void register() {
		PlantBlockEntity.swayer = plant -> MOVING.put(plant, 0);
		ClientTickEvents.END_CLIENT_TICK.register(client -> MOVING.entrySet().removeIf(each -> {
			var plant = each.getKey();
			if (plant.isRemoved() || plant.getLevel() != client.level) {
				return true;
			}
			int age = each.getValue() + 1;
			each.setValue(age);
			plant.lean(age >= TICKS ? 0 : lean(age));
			return age >= TICKS;
		}));
	}

	/** De un lado a otro, cada vez menos. */
	private static float lean(int age) {
		return (float) Math.sin(age * 0.9) * REACH * (1 - (float) age / TICKS);
	}
}
