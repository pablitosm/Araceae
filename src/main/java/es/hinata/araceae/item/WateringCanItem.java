package es.hinata.araceae.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/** Regadera: la barra es el agua que le queda. Se llena en cualquier agua y nunca se rompe. */
public final class WateringCanItem extends Item {
	public static final int USES = 8;

	public WateringCanItem(Properties properties) {
		super(properties.durability(USES));
	}

	/** Falso si esta vacia. */
	public static boolean pour(ItemStack stack, Player player) {
		if (player.hasInfiniteMaterials()) {
			return true;
		}
		if (stack.getDamageValue() >= USES) {
			return false;
		}
		stack.setDamageValue(stack.getDamageValue() + 1);
		return true;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		var hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
		if (stack.getDamageValue() == 0 || hit.getType() != HitResult.Type.BLOCK || !level.mayInteract(player, hit.getBlockPos())
				|| !level.getFluidState(hit.getBlockPos()).is(FluidTags.WATER)) {
			return InteractionResult.PASS;
		}
		stack.setDamageValue(0);
		level.playSound(player, player.blockPosition(), SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 1, 1);
		return InteractionResult.SUCCESS;
	}
}
