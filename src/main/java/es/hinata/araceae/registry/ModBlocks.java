package es.hinata.araceae.registry;

import es.hinata.araceae.Araceae;
import es.hinata.araceae.plant.ClimbingPlantBlock;
import es.hinata.araceae.plant.MossPoleBlock;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.PlantBlockEntity;
import es.hinata.araceae.plant.VariegatedPlantBlock;
import es.hinata.araceae.plant.Variety;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
	public static final Map<Variety, PlantBlock> PLANTS = new EnumMap<>(Variety.class);
	public static final Block MOSS_POLE = register("moss_pole", Blocks.MOSS_BLOCK, properties -> new MossPoleBlock(properties.noOcclusion()));
	/** Maceta: ocupa el bloque entero para que la planta de encima no quede en el aire. */
	public static final Block POT = register("planter", Blocks.TERRACOTTA, properties -> new Block(properties.strength(0.6F).noOcclusion()));
	public static final BlockEntityType<PlantBlockEntity> PLANT_ENTITY;

	static {
		for (Variety variety : Variety.values()) {
			PLANTS.put(variety, register(variety.id(), Blocks.SHORT_GRASS, base -> {
				var properties = base.randomTicks().offsetType(BlockBehaviour.OffsetType.NONE);
				return variety.unstable() ? new VariegatedPlantBlock(variety, properties)
						: variety.habit().climbs() ? new ClimbingPlantBlock(variety, properties) : new PlantBlock(variety, properties);
			}));
		}
		PLANT_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Araceae.id("plant"),
				new BlockEntityType<>(PlantBlockEntity::new, Set.copyOf(PLANTS.values())));
	}

	private ModBlocks() {
	}

	private static <T extends Block> T register(String name, Block like, Function<BlockBehaviour.Properties, T> factory) {
		var key = ResourceKey.create(Registries.BLOCK, Araceae.id(name));
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(BlockBehaviour.Properties.ofFullCopy(like).setId(key)));
	}

	/** Carga la clase, y con ella los bloques. */
	public static void register() {
	}
}
