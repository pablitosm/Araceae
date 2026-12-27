package es.hinata.araceae.item;

import es.hinata.araceae.Araceae;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.VariegatedPlantBlock;
import es.hinata.araceae.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/** Hasta que no se siembra no se sabe si la planta sera variegada. */
public final class SeedItem extends VarietyItem {
	public SeedItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext use) {
		var context = new BlockPlaceContext(use);
		var level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		var stack = context.getItemInHand();
		var player = context.getPlayer();
		var species = ModBlocks.PLANTS.get(variety(stack)).getStateForPlacement(context);
		if (!context.canPlace() || species == null || !species.canSurvive(level, pos) || player != null && !player.mayUseItemAt(pos, context.getClickedFace(), stack)) {
			return InteractionResult.FAIL;
		}
		if (level instanceof ServerLevel serverLevel) {
			var state = ModBlocks.PLANTS.get(variety(stack).sow(level.getRandom())).getStateForPlacement(context);
			serverLevel.setBlock(pos, state, Block.UPDATE_ALL);
			state.getBlock().setPlacedBy(serverLevel, pos, state, player, stack);
			serverLevel.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(player, state));
			serverLevel.playSound(null, pos, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1, 1);
			if (player instanceof ServerPlayer sower) {
				reward(sower, state);
			}
			stack.consume(1, player);
		}
		return InteractionResult.SUCCESS;
	}

	/** Criarla tambien es conseguirla: no hace falta cortarle un esqueje para el logro. */
	private static void reward(ServerPlayer player, BlockState sown) {
		var block = (PlantBlock) sown.getBlock();
		String goal = block.variety().isHybrid() ? "hybrid" : block instanceof VariegatedPlantBlock ? "variegated" : null;
		var advancement = goal == null ? null : player.level().getServer().getAdvancements().get(Araceae.id(goal));
		if (advancement != null) {
			player.getAdvancements().award(advancement, "sown");
		}
	}
}
