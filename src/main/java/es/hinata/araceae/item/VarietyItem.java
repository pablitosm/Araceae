package es.hinata.araceae.item;

import es.hinata.araceae.plant.Variety;
import es.hinata.araceae.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Polen o semillas: un solo objeto que lleva dentro de que planta es. */
public class VarietyItem extends Item {
	public VarietyItem(Properties properties) {
		super(properties);
	}

	public static ItemStack of(Item item, Variety variety, int count) {
		ItemStack stack = new ItemStack(item, count);
		stack.set(ModItems.VARIETY, variety);
		return stack;
	}

	public static Variety variety(ItemStack stack) {
		return stack.getOrDefault(ModItems.VARIETY, Variety.MONSTERA_DELICIOSA);
	}

	@Override
	public Component getName(ItemStack stack) {
		return Component.translatable(this.getDescriptionId() + ".of", variety(stack).displayName());
	}
}
