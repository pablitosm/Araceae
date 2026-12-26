package es.hinata.araceae.client;

import es.hinata.araceae.Araceae;
import es.hinata.araceae.item.Album;
import es.hinata.araceae.item.AlbumItem;
import es.hinata.araceae.item.GuideItem;
import es.hinata.araceae.registry.ModMenus;
import es.hinata.araceae.world.CozyCorner;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.WritableRegistry;

public final class AraceaeClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		CustomUnbakedBlockStateModel.register(Araceae.id("leaves"), LeavesModel.Unbaked.CODEC);
		Sway.register();
		ParticleProviderRegistry.getInstance().register(CozyCorner.BUTTERFLY, ButterflyParticle.Provider::new);
		GuideItem.opener = () -> Minecraft.getInstance().gui.setScreen(new GuideScreen());
		AlbumItem.opener = () -> Minecraft.getInstance().gui.setScreen(new AlbumScreen(Album.of(Minecraft.getInstance().player)));
		MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN, ModMenus.METER, MeterScreen::new);
		MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN, ModMenus.POTTING, PottingScreen::new);
		HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, Araceae.id("light_meter"), LightMeterHud::draw);
	}
}
