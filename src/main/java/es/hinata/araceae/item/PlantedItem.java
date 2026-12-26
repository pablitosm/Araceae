package es.hinata.araceae.item;

import es.hinata.araceae.Hint;
import es.hinata.araceae.plant.Planted;
import es.hinata.araceae.registry.ModItems;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;

/** Una planta que se esta cambiando de sitio. */
public final class PlantedItem extends Item {
	public PlantedItem(Properties properties) {
		super(properties);
	}

	public static ItemStack of(Planted planted) {
		var stack = new ItemStack(ModItems.PLANTED);
		stack.set(ModItems.CONTENTS, planted);
		// Para el dibujo: la maceta, o las raices, y la planta encima.
		String pot = planted.pot().map(block -> BuiltInRegistries.BLOCK.getKey(block).getPath()).orElse("roots");
		stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of(pot, planted.plant().variety().id()), List.of()));
		return stack;
	}

	/** Cierto si va sin maceta. */
	public static boolean isUprooted(ItemStack stack) {
		var planted = stack.get(ModItems.CONTENTS);
		return planted != null && planted.pot().isEmpty();
	}

	@Override
	public Component getName(ItemStack stack) {
		var planted = stack.get(ModItems.CONTENTS);
		return planted == null ? super.getName(stack) : planted.name() != null ? planted.name() : Component.translatable("item.araceae.planted." + (planted.pot().isPresent() ? "pot" : "roots"), planted.plant().variety().displayName());
	}

	@Override
	public InteractionResult useOn(UseOnContext use) {
		var planted = use.getItemInHand().get(ModItems.CONTENTS);
		if (planted == null) {
			return InteractionResult.PASS;
		}
		var context = new BlockPlaceContext(use);
		var player = use.getPlayer();
		if (player != null && !player.mayUseItemAt(context.getClickedPos(), context.getClickedFace(), use.getItemInHand())) {
			return InteractionResult.FAIL;
		}
		if (use.getLevel() instanceof ServerLevel level) {
			String obstacle = planted.obstacle(level, context.getClickedPos());
			if (obstacle == null) {
				planted.place(level, context.getClickedPos());
				use.getItemInHand().shrink(1);
				if (player != null) {
					// Tambien en creativo, que si no le devuelve la cuenta al objeto: es una planta concreta, no una mas.
					player.setItemInHand(use.getHand(), ItemStack.EMPTY);
				}
			} else if (player != null) {
				Hint.show(player, obstacle, planted.pieces().size());
			}
		}
		return InteractionResult.SUCCESS;
	}
}
