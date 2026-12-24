package es.hinata.araceae.registry;

import es.hinata.araceae.Araceae;
import es.hinata.araceae.world.WildPatch;
import java.util.List;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.GenerationStep;

/** Plantas silvestres: cada una en los biomas que se parecen a su tierra. El reparto esta en tools/wild.mjs. */
public final class ModWorldgen {
	/** Los mismos de tools/wild.mjs. */
	public static final List<String> PLACES = List.of("jungle", "sparse_jungle", "bamboo_jungle", "swamp", "mangrove", "beach", "savanna", "highlands", "desert", "badlands", "flower_forest", "forest", "dark_forest", "cherry", "lush_caves");

	private ModWorldgen() {
	}

	public static void register() {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Araceae.id("wild_patch"), WildPatch.CODEC);
		for (String place : PLACES) {
			var biomes = TagKey.create(Registries.BIOME, Araceae.id("wild_" + place));
			BiomeModifications.addFeature(context -> context.hasTag(biomes), GenerationStep.Decoration.VEGETAL_DECORATION,
					ResourceKey.create(Registries.PLACED_FEATURE, Araceae.id("wild_" + place)));
		}
	}
}
