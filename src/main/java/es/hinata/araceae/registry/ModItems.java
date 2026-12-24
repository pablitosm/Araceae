package es.hinata.araceae.registry;

import es.hinata.araceae.Araceae;
import es.hinata.araceae.item.AlbumItem;
import es.hinata.araceae.item.CuttingItem;
import es.hinata.araceae.item.Guide;
import es.hinata.araceae.item.GuideItem;
import es.hinata.araceae.item.PlantedItem;
import es.hinata.araceae.item.SeedItem;
import es.hinata.araceae.item.SubstrateItem;
import es.hinata.araceae.item.VarietyItem;
import es.hinata.araceae.item.WateringCanItem;
import es.hinata.araceae.plant.Mix;
import es.hinata.araceae.plant.Planted;
import es.hinata.araceae.plant.Soil;
import es.hinata.araceae.plant.Variety;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public final class ModItems {
	/** De que planta es un polen o una semilla. */
	public static final DataComponentType<Variety> VARIETY = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Araceae.id("variety"),
			DataComponentType.<Variety>builder().persistent(Variety.CODEC).networkSynchronized(ByteBufCodecs.STRING_UTF8.map(Variety::byId, Variety::id)).build());

	/** De que esta hecho un sustrato. */
	public static final DataComponentType<Mix> MIX = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Araceae.id("mix"),
			DataComponentType.<Mix>builder().persistent(Mix.CODEC).networkSynchronized(ByteBufCodecs.VAR_INT.map(Mix::new, Mix::code)).build());
	/** La planta que se lleva en la mano. */
	public static final DataComponentType<Planted> CONTENTS = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Araceae.id("planted"),
			DataComponentType.<Planted>builder().persistent(Planted.CODEC).networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(Planted.CODEC)).build());

	static {
		ModBlocks.POTS.forEach((name, block) -> register(name, properties -> new BlockItem(block, properties.useBlockDescriptionPrefix())));
		ModBlocks.PLANTS.forEach((variety, block) -> register(variety.id(),
				properties -> new CuttingItem(block, properties.useBlockDescriptionPrefix().compostable(ContextIntProviders.COMPOSTABLE_LOW))));
	}

	public static final Item MOSS_POLE = register("moss_pole", properties -> new BlockItem(ModBlocks.MOSS_POLE, properties.useBlockDescriptionPrefix()));
	public static final Item POT = register("planter", properties -> new BlockItem(ModBlocks.POT, properties.useBlockDescriptionPrefix()));
	public static final Item DRIP_TANK = register("drip_tank", properties -> new BlockItem(ModBlocks.DRIP_TANK, properties.useBlockDescriptionPrefix()));
	public static final Item POTTING_TABLE = register("potting_table", properties -> new BlockItem(ModBlocks.POTTING_TABLE, properties.useBlockDescriptionPrefix()));
	public static final Item BARK = register("bark", Item::new);
	public static final Item PERLITE = register("perlite", Item::new);
	public static final Item SUBSTRATE = register("substrate", SubstrateItem::new);
	/** No esta en el creativo: solo sale de recoger una planta. */
	public static final Item PLANTED = register("planted", properties -> new PlantedItem(properties.stacksTo(1)));
	/** Usado en una planta abre su lectura. */
	/** Lo que ensena lo dibuja LightMeterHud, en el cliente. */
	public static final Item LIGHT_METER = register("light_meter", properties -> new Item(properties.stacksTo(1)));
	public static final Item METER = register("plant_meter", properties -> new Item(properties.stacksTo(1)));
	public static final Item WATERING_CAN = register("watering_can", WateringCanItem::new);
	/** Contra las plagas. */
	public static final Item SOAP = register("soap", Item::new);
	/** Contra los hongos. */
	public static final Item FUNGICIDE = register("fungicide", Item::new);
	public static final Item GUIDE = register("guide", properties -> new GuideItem(properties.stacksTo(1).component(DataComponents.WRITTEN_BOOK_CONTENT, Guide.content())));
	public static final Item ALBUM = register("album", properties -> new AlbumItem(properties.stacksTo(1)));
	public static final Item POLLEN = register("pollen", VarietyItem::new);
	public static final Item SEEDS = register("seeds", SeedItem::new);

	private ModItems() {
	}

	private static Item register(String name, Function<Item.Properties, Item> factory) {
		var key = ResourceKey.create(Registries.ITEM, Araceae.id(name));
		Item item = factory.apply(new Item.Properties().setId(key));
		if (item instanceof BlockItem blockItem) {
			blockItem.registerBlocks(Item.BY_BLOCK, item);
		}
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	/** Carga la clase, y con ella los objetos, y crea su pestana del modo creativo. */
	public static void register() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Araceae.id("main"), FabricCreativeModeTab.builder()
				.title(Component.translatable("itemGroup.araceae"))
				.icon(() -> new ItemStack(ModBlocks.PLANTS.get(Variety.MONSTERA_DELICIOSA_ALBO)))
				.displayItems((parameters, output) -> {
					output.accept(GUIDE);
					output.accept(ALBUM);
					ModBlocks.PLANTS.values().forEach(output::accept);
					output.accept(MOSS_POLE);
					output.accept(POT);
					ModBlocks.POTS.values().forEach(output::accept);
					output.accept(POTTING_TABLE);
					output.accept(BARK);
					output.accept(PERLITE);
					for (Soil soil : Soil.values()) {
						output.accept(SubstrateItem.of(soil.recipe(), 1));
					}
					output.accept(METER);
					output.accept(LIGHT_METER);
					output.accept(WATERING_CAN);
					output.accept(DRIP_TANK);
					output.accept(SOAP);
					output.accept(FUNGICIDE);
					for (Variety variety : Variety.values()) {
						if (variety.flowers()) {
							output.accept(VarietyItem.of(SEEDS, variety, 1));
						}
					}
				})
				.build());
	}
}
