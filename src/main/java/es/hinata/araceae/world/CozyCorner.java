package es.hinata.araceae.world;

import es.hinata.araceae.Araceae;
import es.hinata.araceae.plant.Look;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.Variety;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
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
	/** Con tantas vienen mariposas de dia y luciernagas de noche, y con las siguientes, muchas mas. No cura mas: es de adorno. */
	public static final int MANY = 10;
	public static final int LOTS = 15;
	private static final int[] VISITORS = {0, 3, 6};
	public static final int RANGE = 5;
	private static final int HEIGHT_RANGE = 3;
	/** Cada 5 segundos, medio corazon. */
	private static final int INTERVAL = 100;
	/** Solo el icono: la cura la da el rincon, y se apaga solo al alejarse. */
	public static final Holder<MobEffect> COZY = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Araceae.id("cozy"), new MobEffect(MobEffectCategory.BENEFICIAL, 0x7FAE4A) {
	});

	public static final SimpleParticleType BUTTERFLY = Registry.register(BuiltInRegistries.PARTICLE_TYPE, Araceae.id("butterfly"), FabricParticleTypes.simple());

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
		if (player.isSpectator() || !player.isAlive()) {
			return;
		}
		var plants = plants(player.level(), player.blockPosition());
		if (plants.size() < PLANTS) {
			return;
		}
		int tier = plants.size() >= LOTS ? 2 : plants.size() >= MANY ? 1 : 0;
		player.addEffect(new MobEffectInstance(COZY, INTERVAL + 40, tier, true, false, true));
		player.heal(1);
		visit(player.level(), List.copyOf(plants.values()), VISITORS[tier]);
	}

	private static void visit(ServerLevel level, List<BlockPos> plants, int visitors) {
		boolean day = level.isBrightOutside();
		var visitor = day ? BUTTERFLY : ParticleTypes.FIREFLY;
		// Por encima de la planta: las luciernagas solo viven en el aire. Y son tan pequenas que hacen falta el doble.
		for (int i = 0; i < (day ? visitors : visitors * 2); i++) {
			var pos = plants.get(level.getRandom().nextInt(plants.size()));
			level.sendParticles(visitor, pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 1, 0.3, 0.1, 0.3, 0);
		}
	}

	/** Las distintas que hay cerca, cultivadas y con buena cara, y donde esta una de cada. */
	public static Map<Variety, BlockPos> plants(ServerLevel level, BlockPos center) {
		var found = new EnumMap<Variety, BlockPos>(Variety.class);
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-RANGE, -HEIGHT_RANGE, -RANGE), center.offset(RANGE, HEIGHT_RANGE, RANGE))) {
			if (level.hasChunkAt(pos) && level.getBlockState(pos).getBlock() instanceof PlantBlock plant && level.getBlockState(pos).getValue(PlantBlock.LOOK) == Look.HEALTHY && plant.isTended(level, pos)) {
				found.put(plant.variety(), pos.immutable());
			}
		}
		return found;
	}
}
