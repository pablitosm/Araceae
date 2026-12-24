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
	MONSTERA_DELICIOSA(Group.MONSTERA, Habit.CLIMBER, 5, 0, true, true),
	MONSTERA_DELICIOSA_ALBO(MONSTERA_DELICIOSA, 8, true),
	MONSTERA_DELICIOSA_AUREA(MONSTERA_DELICIOSA, 8, true),
	/** Sale del laboratorio, no de semilla, y su dibujo es estable. */
	MONSTERA_DELICIOSA_THAI(MONSTERA_DELICIOSA, 7, false),
	MONSTERA_ADANSONII(Group.MONSTERA, Habit.CLIMBER, 4, 0, false, false),
	MONSTERA_OBLIQUA(Group.MONSTERA, Habit.CLIMBER, 9, 3, false, false),
	MONSTERA_DUBIA(Group.MONSTERA, Habit.SHINGLE, 6, 0, false, false),
	PHILODENDRON_ERUBESCENS(Group.PHILODENDRON, Habit.CLIMBER, 5, 0, false, true),
	PHILODENDRON_PINK_PRINCESS(PHILODENDRON_ERUBESCENS, 8, true),
	PHILODENDRON_GLORIOSUM(Group.PHILODENDRON, Habit.CREEPER, 7, 5, false, false),
	PHILODENDRON_MELANOCHRYSUM(Group.PHILODENDRON, Habit.CLIMBER, 7, 0, false, true),
	PHILODENDRON_VERRUCOSUM(Group.PHILODENDRON, Habit.CLIMBER, 7, 0, false, true),
	PHILODENDRON_GLORIOUS(Group.PHILODENDRON, Habit.CREEPER, 5, 4, false, false),
	PHILODENDRON_SPLENDID(Group.PHILODENDRON, Habit.CLIMBER, 5, 0, false, true),
	ANTHURIUM_CLARINERVIUM(Group.ANTHURIUM, Habit.ROSETTE, 7, 0, false, false),
	ANTHURIUM_WAROCQUEANUM(Group.ANTHURIUM, Habit.ROSETTE, 9, 0, false, true),
	ALOCASIA_REGINULA(Group.ALOCASIA, Habit.ROSETTE, 6, 3, false, false),
	EPIPREMNUM_AUREUM(Group.EPIPREMNUM, Habit.CLIMBER, 3, 6, true, false),
	EPIPREMNUM_MARBLE_QUEEN(EPIPREMNUM_AUREUM, 4, false),
	EPIPREMNUM_NEON(EPIPREMNUM_AUREUM, 4, false),
	EPIPREMNUM_PINNATUM(Group.EPIPREMNUM, Habit.CLIMBER, 4, 4, false, false),
	SCINDAPSUS_PICTUS(Group.AROID, Habit.CLIMBER, 5, 3, false, false),
	SYNGONIUM_PODOPHYLLUM(Group.AROID, Habit.CLIMBER, 3, 4, false, false),
	PHILODENDRON_HEDERACEUM(Group.PHILODENDRON, Habit.CLIMBER, 3, 4, false, false),
	PHILODENDRON_BRASIL(PHILODENDRON_HEDERACEUM, 4, false),
	ZAMIOCULCAS_ZAMIIFOLIA(Group.DRACAENA, Habit.ROSETTE, 6, 0, false, false),
	SPATHIPHYLLUM_WALLISII(Group.AROID, Habit.ROSETTE, 4, 0, false, false),
	AGLAONEMA_COMMUTATUM(Group.AROID, Habit.ROSETTE, 5, 0, false, false),
	DIEFFENBACHIA_SEGUINE(Group.AROID, Habit.ROSETTE, 4, 0, false, true),
	CALADIUM_BICOLOR(Group.AROID, Habit.ROSETTE, 4, 0, false, false),
	ANTHURIUM_ANDRAEANUM(Group.ANTHURIUM, Habit.ROSETTE, 5, 0, false, false),
	CHAMAEDOREA_ELEGANS(Group.PALM, Habit.UPRIGHT, 5, 0, false, false),
	HOWEA_FORSTERIANA(Group.PALM, Habit.UPRIGHT, 7, 0, false, true),
	DYPSIS_LUTESCENS(Group.PALM, Habit.UPRIGHT, 5, 0, false, true),
	RHAPIS_EXCELSA(Group.PALM, Habit.UPRIGHT, 7, 0, false, true),
	PHOENIX_ROEBELENII(Group.PALM, Habit.UPRIGHT, 7, 0, true, true),
	NEPHROLEPIS_EXALTATA(Group.FERN, Habit.ROSETTE, 3, 5, false, false),
	ADIANTUM_RADDIANUM(Group.FERN, Habit.ROSETTE, 4, 3, false, false),
	ASPLENIUM_NIDUS(Group.FERN, Habit.ROSETTE, 6, 0, false, false),
	PLATYCERIUM_BIFURCATUM(Group.FERN, Habit.ROSETTE, 7, 0, false, false),
	PHLEBODIUM_AUREUM(Group.FERN, Habit.ROSETTE, 5, 3, false, false),
	ASPARAGUS_SETACEUS(Group.FERN, Habit.ROSETTE, 4, 0, false, false),
	DRACAENA_TRIFASCIATA(Group.DRACAENA, Habit.ROSETTE, 6, 3, true, false),
	DRACAENA_LAURENTII(DRACAENA_TRIFASCIATA, 7, false),
	DRACAENA_FRAGRANS(Group.DRACAENA, Habit.UPRIGHT, 6, 0, false, true),
	DRACAENA_REFLEXA(Group.DRACAENA, Habit.UPRIGHT, 6, 0, false, true),
	DRACAENA_MARGINATA(Group.DRACAENA, Habit.UPRIGHT, 6, 0, true, true),
	CHLOROPHYTUM_COMOSUM(Group.DRACAENA, Habit.ROSETTE, 3, 6, false, false),
	FICUS_ELASTICA(Group.TREE, Habit.UPRIGHT, 5, 0, true, true),
	FICUS_TINEKE(FICUS_ELASTICA, 7, false),
	FICUS_LYRATA(Group.TREE, Habit.UPRIGHT, 6, 0, false, true),
	FICUS_BENJAMINA(Group.TREE, Habit.UPRIGHT, 5, 0, true, true),
	STRELITZIA_REGINAE(Group.TREE, Habit.UPRIGHT, 7, 0, true, true),
	PACHIRA_AQUATICA(Group.TREE, Habit.UPRIGHT, 5, 0, false, true),
	HEPTAPLEURUM_ARBORICOLA(Group.TREE, Habit.UPRIGHT, 4, 0, false, true),
	GOEPPERTIA_ORBIFOLIA(Group.LEAFY, Habit.ROSETTE, 6, 0, false, false),
	GOEPPERTIA_INSIGNIS(Group.LEAFY, Habit.ROSETTE, 5, 0, false, false),
	MARANTA_LEUCONEURA(Group.LEAFY, Habit.ROSETTE, 4, 3, false, false),
	BEGONIA_MACULATA(Group.LEAFY, Habit.ROSETTE, 4, 0, false, false),
	PILEA_PEPEROMIOIDES(Group.LEAFY, Habit.ROSETTE, 3, 5, false, false),
	PEPEROMIA_ARGYREIA(Group.LEAFY, Habit.ROSETTE, 5, 0, false, false),
	TRADESCANTIA_ZEBRINA(Group.TRAILING, Habit.CREEPER, 2, 7, false, false),
	HOYA_CARNOSA(Group.TRAILING, Habit.CLIMBER, 7, 0, false, false),
	HEDERA_HELIX(Group.TRAILING, Habit.CLIMBER, 3, 5, true, false),
	ALOE_VERA(Group.SUCCULENT, Habit.ROSETTE, 5, 3, true, false),
	CRASSULA_OVATA(Group.SUCCULENT, Habit.ROSETTE, 7, 0, true, false),
	ECHEVERIA_ELEGANS(Group.SUCCULENT, Habit.ROSETTE, 5, 4, true, false),
	HAWORTHIOPSIS_ATTENUATA(Group.SUCCULENT, Habit.ROSETTE, 6, 4, false, false),
	PHALAENOPSIS_AMABILIS(Group.ORCHID, Habit.ROSETTE, 8, 0, false, false),
	STREPTOCARPUS_IONANTHUS(Group.FLOWER, Habit.ROSETTE, 4, 0, false, false),
	PHALAENOPSIS_SCHILLERIANA(Group.ORCHID, Habit.ROSETTE, 8, 0, false, false),
	CATTLEYA_LABIATA(Group.ORCHID, Habit.ROSETTE, 9, 0, false, false),
	VANDA_COERULEA(Group.ORCHID, Habit.ROSETTE, 10, 0, false, false),
	DENDROBIUM_NOBILE(Group.ORCHID, Habit.ROSETTE, 7, 0, false, false),
	ONCIDIUM_SPHACELATUM(Group.ORCHID, Habit.ROSETTE, 6, 0, false, false),
	CYMBIDIUM_LOWIANUM(Group.ORCHID, Habit.ROSETTE, 8, 0, false, false),
	PAPHIOPEDILUM_INSIGNE(Group.ORCHID, Habit.ROSETTE, 9, 0, false, false),
	LUDISIA_DISCOLOR(Group.ORCHID, Habit.ROSETTE, 5, 3, false, false);

	/** Plantas que se cuidan igual: un genero, o varios parecidos. */
	public enum Group {
		MONSTERA(9, 2, false), PHILODENDRON(9, 2, false), ANTHURIUM(9, 3, false), ALOCASIA(11, 3, false), EPIPREMNUM(7, 1, false),
		AROID(8, 2, false), PALM(9, 2, false), FERN(7, 3, false), DRACAENA(7, 1, true), TREE(10, 2, true), LEAFY(8, 3, false),
		TRAILING(8, 2, true), SUCCULENT(11, 1, true), FLOWER(9, 2, false), ORCHID(9, 1, false);

		private final int minLight;
		private final int thirst;
		private final boolean hardy;

		Group(int minLight, int thirst, boolean hardy) {
			this.minLight = minLight;
			this.thirst = thirst;
			this.hardy = hardy;
		}
	}

	private static final Map<String, Variety> BY_ID = Arrays.stream(values()).collect(Collectors.toMap(Variety::id, Function.identity()));
	public static final Codec<Variety> CODEC = Codec.STRING.xmap(Variety::byId, Variety::id);

	/** Mutaciones que pueden salir de semilla; la Thai no esta porque es de laboratorio. */
	private static final Map<Variety, List<Variety>> MUTATIONS = Map.of(
			MONSTERA_DELICIOSA, List.of(MONSTERA_DELICIOSA_ALBO, MONSTERA_DELICIOSA_AUREA),
			PHILODENDRON_ERUBESCENS, List.of(PHILODENDRON_PINK_PRINCESS),
			PHILODENDRON_HEDERACEUM, List.of(PHILODENDRON_BRASIL),
			EPIPREMNUM_AUREUM, List.of(EPIPREMNUM_MARBLE_QUEEN, EPIPREMNUM_NEON),
			DRACAENA_TRIFASCIATA, List.of(DRACAENA_LAURENTII),
			FICUS_ELASTICA, List.of(FICUS_TINEKE));
	private static final Map<Set<Variety>, Variety> HYBRIDS = Map.of(
			Set.of(PHILODENDRON_GLORIOSUM, PHILODENDRON_MELANOCHRYSUM), PHILODENDRON_GLORIOUS,
			Set.of(PHILODENDRON_VERRUCOSUM, PHILODENDRON_MELANOCHRYSUM), PHILODENDRON_SPLENDID);
	/** Una semilla de madre variegada casi nunca lo conserva; una de madre verde casi nunca muta. */
	private static final float KEEPS_VARIEGATION = 0.05F;
	private static final float MUTATES = 0.005F;

	private static final int ORCHID_SOGGY = 80;
	/** Las que piden mucha mas luz, o algo menos, que una Phalaenopsis. */
	private static final Map<Variety, Integer> ORCHID_LIGHT = Map.of(CATTLEYA_LABIATA, 12, VANDA_COERULEA, 13, DENDROBIUM_NOBILE, 12, CYMBIDIUM_LOWIANUM, 12, ONCIDIUM_SPHACELATUM, 11, PAPHIOPEDILUM_INSIGNE, 8, LUDISIA_DISCOLOR, 7);

	private final Group group;
	private final Habit habit;
	private final int slowness;
	private final int runners;
	private final boolean likesSun;
	private final boolean tall;
	private final @Nullable Variety species;
	private final boolean unstable;

	Variety(Group group, Habit habit, int slowness, int runners, boolean likesSun, boolean tall) {
		this.group = group;
		this.habit = habit;
		this.slowness = slowness;
		this.runners = runners;
		this.likesSun = likesSun;
		this.tall = tall;
		this.species = null;
		this.unstable = false;
	}

	/** Cultivar de una especie ya puesta. */
	Variety(Variety species, int slowness, boolean unstable) {
		this.group = species.group;
		this.habit = species.habit;
		this.slowness = slowness;
		this.runners = species.runners;
		// Lo blanco se quema con el sol directo.
		this.likesSun = false;
		this.tall = species.tall;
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

	public Group group() {
		return this.group;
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
		if (this.group == Group.ORCHID) {
			return ORCHID_LIGHT.getOrDefault(this, this.group.minLight);
		}
		return this.group.minLight + (this.species == null ? 0 : 1);
	}

	/** El sustrato que piden sus raices. */
	public Soil soil() {
		return switch (this) {
			case ZAMIOCULCAS_ZAMIIFOLIA, DRACAENA_TRIFASCIATA, DRACAENA_LAURENTII -> Soil.GRITTY;
			case SPATHIPHYLLUM_WALLISII, AGLAONEMA_COMMUTATUM, DIEFFENBACHIA_SEGUINE, CALADIUM_BICOLOR, ASPARAGUS_SETACEUS, BEGONIA_MACULATA, PILEA_PEPEROMIOIDES, PEPEROMIA_ARGYREIA -> Soil.HOUSE;
			case HOYA_CARNOSA -> Soil.AROID;
			case PLATYCERIUM_BIFURCATUM, ONCIDIUM_SPHACELATUM, CYMBIDIUM_LOWIANUM, PAPHIOPEDILUM_INSIGNE -> Soil.DAMP_ORCHID;
			case LUDISIA_DISCOLOR -> Soil.MOIST;
			default -> switch (this.group) {
				case MONSTERA, PHILODENDRON, ANTHURIUM, ALOCASIA, EPIPREMNUM, AROID -> Soil.AROID;
				case PALM, TREE, DRACAENA, TRAILING, FLOWER -> Soil.HOUSE;
				case FERN, LEAFY -> Soil.MOIST;
				case SUCCULENT -> Soil.GRITTY;
				case ORCHID -> Soil.ORCHID;
			};
		};
	}

	/** El agua con la que se encharca. Las orquideas se ahogan antes. */
	public int soggy() {
		return this.group == Group.ORCHID ? ORCHID_SOGGY : Care.SOGGY;
	}

	/** Agua que gasta cada vez. */
	public int thirst() {
		return this.group.thirst;
	}

	/** No le importa el aire seco. */
	public boolean hardy() {
		return this.group.hardy;
	}

	/** Los helechos se multiplican por esporas y por division: ni flor ni semillas. */
	public boolean flowers() {
		return this.group != Group.FERN || this == ASPARAGUS_SETACEUS;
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
		return this.tall;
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
