package es.hinata.araceae.world;

import es.hinata.araceae.Araceae;
import es.hinata.araceae.plant.Look;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.Variety;
import java.util.EnumSet;
import java.util.Set;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;

/** Rincon acogedor: rodeado de varias plantas distintas, tuyas y con buena cara, uno se recupera poco a poco. */
public final class CozyCorner {
	/** Las plantas distintas que hacen falta. */
	public static final int PLANTS = 5;
	public static final int RANGE = 5;
	private static final int HEIGHT_RANGE = 3;
	/** Cada 5 segundos, medio corazon. */
	private static final int INTERVAL = 100;
	/** Solo el icono: la cura la da el rincon, y se apaga solo al alejarse. */
	public static final Holder<MobEffect> COZY = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Araceae.id("cozy"), new MobEffect(MobEffectCategory.BENEFICIAL, 0x7FAE4A) {
	});

	private CozyCorner() {
	}

	public static void register() {
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			if (level.getGameTime() % INTERVAL == 0) {
				level.players().forEach(CozyCorner::rest);
			}
		});
	}

	/** Un rato junto a las plantas. */
	public static void rest(ServerPlayer player) {
		if (player.isSpectator() || !player.isAlive() || plants(player.level(), player.blockPosition()).size() < PLANTS) {
			return;
		}
		player.addEffect(new MobEffectInstance(COZY, INTERVAL + 40, 0, true, false, true));
		player.heal(1);
	}

	/** Las distintas que hay cerca, cultivadas y con buena cara. */
	public static Set<Variety> plants(ServerLevel level, BlockPos center) {
		var found = EnumSet.noneOf(Variety.class);
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-RANGE, -HEIGHT_RANGE, -RANGE), center.offset(RANGE, HEIGHT_RANGE, RANGE))) {
			if (level.hasChunkAt(pos) && level.getBlockState(pos).getBlock() instanceof PlantBlock plant && level.getBlockState(pos).getValue(PlantBlock.LOOK) == Look.HEALTHY && plant.isTended(level, pos)) {
				found.add(plant.variety());
			}
		}
		return found;
	}
}
