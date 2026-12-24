package es.hinata.araceae.item;

import es.hinata.araceae.plant.Ingredient;
import es.hinata.araceae.plant.Mix;
import es.hinata.araceae.plant.Soil;
import es.hinata.araceae.registry.ModItems;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.TooltipDisplay;

/** Un saquito de sustrato: llena una maceta. */
public final class SubstrateItem extends Item {
	public SubstrateItem(Properties properties) {
		super(properties);
	}

	public static ItemStack of(Mix mix, int count) {
		var stack = new ItemStack(ModItems.SUBSTRATE, count);
		stack.set(ModItems.MIX, mix);
		stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of(), List.of(mix.color())));
		return stack;
	}

	public static Mix mix(ItemStack stack) {
		return stack.getOrDefault(ModItems.MIX, Soil.HOUSE.recipe());
	}

	/** El de su receta, o "mezcla propia". */
	public static Component name(Mix mix) {
		var recipe = mix.recipe();
		return Component.translatable("mix.araceae." + (recipe == null ? mix.count(Ingredient.SOIL) == Mix.SCOOPS ? "plain" : "own" : recipe.id()));
	}

	@Override
	public Component getName(ItemStack stack) {
		return name(mix(stack));
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
		var mix = mix(stack);
		for (Ingredient each : Ingredient.values()) {
			if (mix.count(each) > 0) {
				lines.accept(Component.translatable("gui.araceae.potting.scoops", mix.count(each), Component.translatable("mix.araceae.of." + each.id())).withStyle(ChatFormatting.GRAY));
			}
		}
		lines.accept(Component.translatable("gui.araceae.potting.numbers", mix.water(), mix.air()).withStyle(ChatFormatting.DARK_GREEN));
	}
}
