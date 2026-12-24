package es.hinata.araceae;

import es.hinata.araceae.item.Album;
import es.hinata.araceae.registry.ModBlocks;
import es.hinata.araceae.registry.ModItems;
import es.hinata.araceae.registry.ModMenus;
import es.hinata.araceae.registry.ModWorldgen;
import es.hinata.araceae.world.CozyCorner;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public final class Araceae implements ModInitializer {
	public static final String ID = "araceae";

	@Override
	public void onInitialize() {
		ModBlocks.register();
		ModItems.register();
		Album.register();
		ModMenus.register();
		ModWorldgen.register();
		CozyCorner.register();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ID, path);
	}
}
