package es.hinata.araceae.client;

import es.hinata.araceae.registry.ModMenus;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.WritableRegistry;

public final class AraceaeClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN, ModMenus.METER, MeterScreen::new);
	}
}
