package es.hinata.araceae.plant;

import com.mojang.serialization.Codec;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.Nullable;

/** Todas las plantas del mod: especies, cultivares e hibridos. Para anadir una, aqui y en tools/plants.mjs. */
public enum Variety {
	MONSTERA_DELICIOSA(Genus.MONSTERA, Habit.CLIMBER, 5, 0, true),
	MONSTERA_DELICIOSA_ALBO(MONSTERA_DELICIOSA, 8, true),
	MONSTERA_DELICIOSA_AUREA(MONSTERA_DELICIOSA, 8, true),
	/** Sale del laboratorio, no de semilla, y su dibujo es estable. */
	MONSTERA_DELICIOSA_THAI(MONSTERA_DELICIOSA, 7, false),
	MONSTERA_ADANSONII(Genus.MONSTERA, Habit.CLIMBER, 4, 0, false),
	MONSTERA_OBLIQUA(Genus.MONSTERA, Habit.CLIMBER, 9, 3, false),
	MONSTERA_DUBIA(Genus.MONSTERA, Habit.SHINGLE, 6, 0, false),
	PHILODENDRON_ERUBESCENS(Genus.PHILODENDRON, Habit.CLIMBER, 5, 0, false),
	PHILODENDRON_PINK_PRINCESS(PHILODENDRON_ERUBESCENS, 8, true),
	PHILODENDRON_GLORIOSUM(Genus.PHILODENDRON, Habit.CREEPER, 7, 5, false),
	PHILODENDRON_MELANOCHRYSUM(Genus.PHILODENDRON, Habit.CLIMBER, 7, 0, false),
	PHILODENDRON_VERRUCOSUM(Genus.PHILODENDRON, Habit.CLIMBER, 7, 0, false),
	PHILODENDRON_GLORIOUS(Genus.PHILODENDRON, Habit.CREEPER, 5, 4, false),
	PHILODENDRON_SPLENDID(Genus.PHILODENDRON, Habit.CLIMBER, 5, 0, false),
	ANTHURIUM_CLARINERVIUM(Genus.ANTHURIUM, Habit.ROSETTE, 7, 0, false),
	ANTHURIUM_WAROCQUEANUM(Genus.ANTHURIUM, Habit.ROSETTE, 9, 0, false),
	ALOCASIA_REGINULA(Genus.ALOCASIA, Habit.ROSETTE, 6, 3, false),
	EPIPREMNUM_AUREUM(Genus.EPIPREMNUM, Habit.CLIMBER, 3, 6, true);

	public enum Genus {
		MONSTERA(9, 2), PHILODENDRON(9, 2), ANTHURIUM(9, 3), ALOCASIA(11, 3), EPIPREMNUM(7, 1);

		private final int minLight;
		private final int thirst;

		Genus(int minLight, int thirst) {
			this.minLight = minLight;
			this.thirst = thirst;
		}
	}

	private static final Map<String, Variety> BY_ID = Arrays.stream(values()).collect(Collectors.toMap(Variety::id, Function.identity()));
	public static final Codec<Variety> CODEC = Codec.STRING.xmap(Variety::byId, Variety::id);

	/** Mutaciones que pueden salir de semilla; la Thai no esta porque es de laboratorio. */
	private static final Map<Variety, List<Variety>> MUTATIONS = Map.of(
			MONSTERA_DELICIOSA, List.of(MONSTERA_DELICIOSA_ALBO, MONSTERA_DELICIOSA_AUREA),
			PHILODENDRON_ERUBESCENS, List.of(PHILODENDRON_PINK_PRINCESS));
	private static final Map<Set<Variety>, Variety> HYBRIDS = Map.of(
			Set.of(PHILODENDRON_GLORIOSUM, PHILODENDRON_MELANOCHRYSUM), PHILODENDRON_GLORIOUS,
			Set.of(PHILODENDRON_VERRUCOSUM, PHILODENDRON_MELANOCHRYSUM), PHILODENDRON_SPLENDID);
	/** Una semilla de madre variegada casi nunca lo conserva; una de madre verde casi nunca muta. */
	private static final float KEEPS_VARIEGATION = 0.05F;
	private static final float MUTATES = 0.005F;

	private final Genus genus;
	private final Habit habit;
	private final int slowness;
	private final int runners;
	private final boolean likesSun;
	private final @Nullable Variety species;
	private final boolean unstable;

	Variety(Genus genus, Habit habit, int slowness, int runners, boolean likesSun) {
		this.genus = genus;
		this.habit = habit;
		this.slowness = slowness;
		this.runners = runners;
		this.likesSun = likesSun;
		this.species = null;
		this.unstable = false;
	}

	/** Cultivar de una especie ya puesta. */
	Variety(Variety species, int slowness, boolean unstable) {
		this.genus = species.genus;
		this.habit = species.habit;
		this.slowness = slowness;
		this.runners = species.runners;
		// Lo blanco se quema con el sol directo.
		this.likesSun = false;
		this.species = species;
		this.unstable = unstable;
	}

	public static Variety byId(String id) {
		return BY_ID.getOrDefault(id, MONSTERA_DELICIOSA);
	}

	public String id() {
		return this.name().toLowerCase(Locale.ROOT);
	}

	public Component displayName() {
		return Component.translatable("block.araceae." + this.id());
	}

	public Genus genus() {
		return this.genus;
	}

	public Habit habit() {
		return this.habit;
	}

	/** Un paso de crecimiento cada tantos ticks aleatorios, de media. */
	public int slowness() {
		return this.slowness;
	}

	/** Cuantas plantas iguales tolera cerca antes de dejar de echar hijuelos; 0 si no se extiende. */
	public int runners() {
		return this.runners;
	}

	public boolean likesSun() {
		return this.likesSun;
	}

	/** Luz con la que ya vive. Los cultivares variegados piden algo mas: tienen menos verde. */
	public int minLight() {
		return this.genus.minLight + (this.species == null ? 0 : 1);
	}

	/** Agua que gasta cada vez. */
	public int thirst() {
		return this.genus.thirst;
	}

	/** Su variegacion cambia de hoja en hoja y de esqueje en esqueje. */
	public boolean unstable() {
		return this.unstable;
	}

	public Variety species() {
		return this.species == null ? this : this.species;
	}

	/** Suelta y adulta ocupa dos bloques de alto. */
	public boolean tall() {
		return switch (this.species()) {
			case MONSTERA_DELICIOSA, PHILODENDRON_ERUBESCENS, PHILODENDRON_MELANOCHRYSUM, PHILODENDRON_VERRUCOSUM, PHILODENDRON_SPLENDID, ANTHURIUM_WAROCQUEANUM -> true;
			default -> false;
		};
	}

	/** Lo que llevan las semillas al polinizar esta planta con otra, o null si no son compatibles. */
	public @Nullable Variety cross(Variety father) {
		return this.species() == father.species() ? this : HYBRIDS.get(Set.of(this.species(), father.species()));
	}

	/** Que nace de verdad al sembrar una semilla de esta planta. */
	public Variety sow(RandomSource random) {
		if (this.species != null) {
			return random.nextFloat() < KEEPS_VARIEGATION ? this : this.species;
		}
		var mutations = MUTATIONS.getOrDefault(this, List.of());
		return !mutations.isEmpty() && random.nextFloat() < MUTATES ? mutations.get(random.nextInt(mutations.size())) : this;
	}
}
