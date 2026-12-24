package es.hinata.araceae.registry;

import es.hinata.araceae.Araceae;
import es.hinata.araceae.menu.MeterMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public final class ModMenus {
	public static final MenuType<MeterMenu> METER = Registry.register(BuiltInRegistries.MENU, Araceae.id("plant_meter"), new MenuType<>(MeterMenu::new, FeatureFlags.VANILLA_SET));

	private ModMenus() {
	}

	/** Carga la clase, y con ella los menus. */
	public static void register() {
	}
}
