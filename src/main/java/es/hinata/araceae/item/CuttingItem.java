package es.hinata.araceae.item;

import es.hinata.araceae.plant.VariegatedPlantBlock;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** Esqueje. Si la variegacion no es la normal, lo dice en el nombre. */
public final class CuttingItem extends BlockItem {
	public CuttingItem(Block block, Properties properties) {
		super(block, properties);
	}

	@Override
	public Component getName(ItemStack stack) {
		var state = stack.get(DataComponents.BLOCK_STATE);
		Integer variegation = state == null ? null : state.get(VariegatedPlantBlock.VARIEGATION);
		Component name = super.getName(stack);
		return variegation == null || variegation == 1 ? name : Component.translatable("message.araceae.variegation." + variegation, name);
	}
}
