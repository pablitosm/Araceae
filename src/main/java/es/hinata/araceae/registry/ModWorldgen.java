package es.hinata.araceae.registry;

import es.hinata.araceae.Araceae;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.GenerationStep;

/** Plantas silvestres: en la selva bastantes; en pantanos, sabanas y bosques, pocas. */
public final class ModWorldgen {
	private ModWorldgen() {
	}

	public static void register() {
		for (String place : new String[] {"jungle", "swamp", "savanna", "forest"}) {
			var biomes = TagKey.create(Registries.BIOME, Araceae.id("wild_" + place));
			BiomeModifications.addFeature(context -> context.hasTag(biomes), GenerationStep.Decoration.VEGETAL_DECORATION,
					ResourceKey.create(Registries.PLACED_FEATURE, Araceae.id("wild_" + place)));
		}
	}
}
