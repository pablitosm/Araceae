package es.hinata.araceae.registry;

import es.hinata.araceae.Araceae;
import es.hinata.araceae.plant.ClimbingPlantBlock;
import es.hinata.araceae.plant.CupBlock;
import es.hinata.araceae.plant.DeadPlantBlock;
import es.hinata.araceae.plant.DripTankBlock;
import es.hinata.araceae.plant.MossPoleBlock;
import es.hinata.araceae.plant.OrchidPotBlock;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.PlantBlockEntity;
import es.hinata.araceae.plant.PotBlock;
import es.hinata.araceae.plant.PotBlockEntity;
import es.hinata.araceae.plant.PottingTableBlock;
import es.hinata.araceae.plant.VariegatedPlantBlock;
import es.hinata.araceae.plant.Variety;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
	public static final Map<Variety, PlantBlock> PLANTS = new EnumMap<>(Variety.class);
	public static final Block MOSS_POLE = register("moss_pole", Blocks.MOSS_BLOCK, properties -> new MossPoleBlock(properties.noOcclusion()));
	/** Maceta: ocupa el bloque entero para que la planta de encima no quede en el aire. No copia a la terracota, que rota a mano no suelta nada. */
	public static final Block POT = register("planter", Blocks.FLOWER_POT, properties -> new PotBlock(14, properties.strength(0.6F).mapColor(MapColor.COLOR_ORANGE).pushReaction(PushReaction.IMMOVEABLE)));
	/** Las bonitas, por nombre y en el orden en que salen en el creativo. */
	public static final Map<String, PotBlock> POTS = new LinkedHashMap<>();
	public static final Block DRIP_TANK = register("drip_tank", Blocks.GLASS, DripTankBlock::new);
	public static final Block POTTING_TABLE = register("potting_table", Blocks.CRAFTING_TABLE, properties -> new PottingTableBlock(properties.noOcclusion().pushReaction(PushReaction.POPPED)));
	/** Sin objeto y sin forma de conseguirla: las plantas ya no se mueren, pero quedan en mundos de antes. */
	public static final DeadPlantBlock DEAD_PLANT = register("dead_plant", Blocks.DEAD_BUSH, properties -> new DeadPlantBlock(properties.offsetType(BlockBehaviour.OffsetType.NONE)));
	public static final BlockEntityType<PlantBlockEntity> PLANT_ENTITY;
	public static final BlockEntityType<PotBlockEntity> POT_ENTITY;

	static {
		POTS.put("clear_cup", register("clear_cup", Blocks.FLOWER_POT, properties -> new CupBlock(properties.sound(BlockSoundSets.GLASS))));
		for (String name : new String[] {"orchid_pot", "orchid_ceramic_pot", "orchid_basket"}) {
			var sound = name.equals("orchid_pot") ? BlockSoundSets.GLASS : name.equals("orchid_basket") ? BlockSoundSets.SCAFFOLDING : BlockSoundSets.DECORATED_POT;
			int width = name.equals("orchid_pot") ? 8 : name.equals("orchid_basket") ? 12 : 10;
			POTS.put(name, register(name, Blocks.FLOWER_POT, properties -> new OrchidPotBlock(width, properties.sound(sound))));
		}
		pot("terracotta_pot", BlockSoundSets.DECORATED_POT);
		for (DyeColor color : DyeColor.values()) {
			pot(color.getSerializedName() + "_pot", BlockSoundSets.DECORATED_POT);
		}
		for (String painted : new String[] {"face_pot", "leaf_pot", "tile_pot"}) {
			pot(painted, BlockSoundSets.DECORATED_POT);
		}
		pot("basket_pot", BlockSoundSets.SCAFFOLDING);
		POTS.put("stand_pot", register("stand_pot", Blocks.FLOWER_POT, properties -> new PotBlock(12, properties.sound(BlockSoundSets.DECORATED_POT))));
		// Los premios del album: una por familia completa, y la dorada por tenerlas todas.
		for (Variety.Group family : Variety.Group.values()) {
			pot(prize(family), BlockSoundSets.DECORATED_POT);
		}
		pot("golden_pot", BlockSoundSets.DECORATED_POT);
		for (Variety variety : Variety.values()) {
			// Como una flor y no como la hierba, que desaparece al colocar algo encima.
			PLANTS.put(variety, register(variety.id(), Blocks.DANDELION, base -> {
				var properties = base.randomTicks().offsetType(BlockBehaviour.OffsetType.NONE);
				return variety.unstable() ? new VariegatedPlantBlock(variety, properties)
						: variety.habit().climbs() ? new ClimbingPlantBlock(variety, properties) : new PlantBlock(variety, properties);
			}));
		}
		PLANT_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Araceae.id("plant"),
				new BlockEntityType<>(PlantBlockEntity::new, Set.copyOf(PLANTS.values())));
		Set<Block> pots = new HashSet<>(POTS.values());
		pots.add(POT);
		POT_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Araceae.id("pot"), new BlockEntityType<>(PotBlockEntity::new, pots));
	}

	private ModBlocks() {
	}

	/** La maceta que da el album por esa familia. */
	public static String prize(Variety.Group family) {
		return "album_" + family.id() + "_pot";
	}

	private static void pot(String name, ResourceKey<BlockSoundSet> sound) {
		POTS.put(name, register(name, Blocks.FLOWER_POT, properties -> new PotBlock(properties.sound(sound))));
	}

	private static <T extends Block> T register(String name, Block like, Function<BlockBehaviour.Properties, T> factory) {
		var key = ResourceKey.create(Registries.BLOCK, Araceae.id(name));
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(BlockBehaviour.Properties.ofFullCopy(like).setId(key)));
	}

	/** Carga la clase, y con ella los bloques. */
	public static void register() {
	}
}
