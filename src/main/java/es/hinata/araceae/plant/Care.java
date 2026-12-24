package es.hinata.araceae.plant;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * Agua, vigor y enfermedades de una planta cultivada. Las silvestres no lo usan: se cuidan solas.
 * Avanza con los ticks aleatorios, unos 18 por dia de juego.
 */
public final class Care {
	public static final int DRY = 25;
	public static final int SOGGY = 100;
	public static final int MAX_WATER = 150;
	/** La lluvia moja, pero no encharca. */
	private static final int RAIN_LIMIT = 90;
	public static final int MAX_VIGOR = 100;
	private static final int WEAK = 50;
	private static final int PALE = 60;
	private static final int UNSCARRED = 90;
	/** Lo que protege un tratamiento: algo mas de un dia. */
	private static final int SHIELD = 20;

	/** Lo que le llega de fuera. */
	public record Site(Health health, boolean rain, boolean day, boolean drains, Soil.Fit soil, boolean slotted) {
		public Site(Health health, boolean rain, boolean day, boolean drains, Soil.Fit soil) {
			this(health, rain, day, drains, soil, false);
		}

		public Site(Health health, boolean rain, boolean day, boolean drains) {
			this(health, rain, day, drains, Soil.Fit.GOOD);
		}
	}

	/** Hasta donde llega el vigor con las raices ahogadas: amarillea y no crece, pero no se muere solo de eso. */
	private static final int STIFLED = 55;
	/** Con menos agua que esta, una orquidea nota la sequia y se prepara para florecer. */
	public static final int REST = 35;

	/** Sin aire, las raices se pudren aunque no este encharcada. */
	private static final int ROTS = 60;

	private final int soggy;
	private boolean rested;
	private boolean tended;
	private int water = 50;
	private int vigor = 80;
	private int shield;
	private boolean burnt;
	private Ailment ailment = Ailment.NONE;

	public Care() {
		this(Variety.MONSTERA_DELICIOSA);
	}

	public Care(Variety variety) {
		this.soggy = variety.soggy();
	}

	/** El agua con la que se encharca. */
	public int soggy() {
		return this.soggy;
	}

	/** Cierto si ha pasado algo de sed desde la ultima flor. */
	public boolean rested() {
		return this.rested;
	}

	public void bloomed() {
		this.rested = false;
	}

	public boolean tended() {
		return this.tended;
	}

	public void tend() {
		this.tended = true;
	}

	public int water() {
		return this.water;
	}

	public int vigor() {
		return this.vigor;
	}

	public Ailment ailment() {
		return this.ailment;
	}

	/** Un rato de vida. Devuelve falso si no aguanta mas y pierde una hoja. */
	public boolean step(Site site, Variety variety, RandomSource random) {
		boolean burning = site.health() == Health.SUNBURNT && site.day() && !site.rain();
		this.drink(site, variety, burning);
		this.shield = Math.max(0, this.shield - 1);
		if (this.ailment == Ailment.SPIDER_MITES && site.health() == Health.GOOD && random.nextInt(8) == 0) {
			// No soportan la humedad.
			this.ailment = Ailment.NONE;
		}
		if (this.ailment == Ailment.NONE && this.shield == 0) {
			this.ailment = this.fallIll(site, random);
		}
		int harm = this.ailment.harm();
		harm += this.water == 0 ? 10 : this.water < DRY ? 5 : this.water > this.soggy ? 2 : 0;
		// Lo blanco y lo rosa no tienen con que defenderse del sol.
		harm += burning ? variety.species() == variety ? 5 : 9 : 0;
		harm += site.health() == Health.DARK ? 4 : site.health() == Health.COLD ? 10 : 0;
		int before = this.vigor;
		this.vigor = Math.clamp(harm > 0 ? this.vigor - harm : this.vigor + (site.health() == Health.GOOD ? 6 : 3), 0, MAX_VIGOR);
		if (site.soil().stifles() && harm == 0) {
			this.vigor = before > STIFLED ? before - 1 : Math.min(STIFLED, this.vigor);
		}
		this.burnt = burning || this.burnt && this.vigor < UNSCARRED;
		if (this.vigor > 0) {
			return true;
		}
		this.vigor = 40;
		return false;
	}

	private void drink(Site site, Variety variety, boolean burning) {
		if (site.rain()) {
			this.water = Math.max(this.water, Math.min(Math.min(RAIN_LIMIT, this.soggy), this.water + 15));
			return;
		}
		int used = variety.thirst() + (site.health() == Health.DRY || burning ? 1 : 0) + (site.soil() == Soil.Fit.DRY ? 2 : 0) + (site.slotted() && variety.group() != Variety.Group.ORCHID ? 1 : 0);
		// La maceta suelta lo que sobra; la tierra tarda.
		this.water = Math.max(0, this.water - (this.water > this.soggy && site.drains() && !site.soil().stifles() ? used + (site.slotted() ? 24 : 12) : used));
		this.rested |= this.water < REST;
	}

	private Ailment fallIll(Site site, RandomSource random) {
		float luck = random.nextFloat();
		if (this.water > this.soggy) {
			return luck < 0.12F ? Ailment.ROOT_ROT : Ailment.NONE;
		}
		if (site.soil().stifles() && this.water > ROTS) {
			return luck < 0.02F ? Ailment.ROOT_ROT : Ailment.NONE;
		}
		if (luck < 0.002F) {
			return Ailment.THRIPS;
		}
		if (this.vigor < WEAK) {
			return luck < 0.03F ? Ailment.MEALYBUGS : Ailment.NONE;
		}
		if (site.rain() || site.health() == Health.DARK) {
			return luck < 0.02F ? Ailment.LEAF_SPOT : Ailment.NONE;
		}
		return site.health() == Health.DRY && luck < 0.015F ? Ailment.SPIDER_MITES : Ailment.NONE;
	}

	/** Falso si ya tiene algo o esta recien tratada. */
	public boolean infect(Ailment ailment) {
		if (this.ailment != Ailment.NONE || this.shield > 0) {
			return false;
		}
		this.ailment = ailment;
		return true;
	}

	public void water(int amount) {
		this.water = Math.min(MAX_WATER, this.water + amount);
	}

	/** Falso si ese remedio no es para lo que tiene. */
	public boolean treat(Ailment.Remedy remedy) {
		if (this.ailment == Ailment.NONE || this.ailment.remedy() != remedy) {
			return false;
		}
		if (this.ailment == Ailment.ROOT_ROT) {
			// Se cambia la tierra al cortar las raices.
			this.water = 50;
			this.vigor = Math.max(10, this.vigor - 10);
		}
		this.ailment = Ailment.NONE;
		this.shield = SHIELD;
		return true;
	}

	/** Al podar se van las hojas malas. */
	public void prune() {
		this.burnt = false;
		if (this.ailment == Ailment.LEAF_SPOT) {
			this.treat(Ailment.Remedy.FUNGICIDE);
		}
	}

	/** Cierto si le quedan fuerzas para crecer y florecer. */
	public boolean thrives() {
		return this.ailment == Ailment.NONE && this.water >= DRY && this.water <= this.soggy && this.vigor >= WEAK;
	}

	public Look look() {
		if (this.ailment != Ailment.NONE) {
			return this.ailment.look();
		}
		return this.water < DRY ? Look.WILTED : this.burnt ? Look.BURNT : this.vigor < PALE ? Look.YELLOW : Look.HEALTHY;
	}

	/** Lo mas urgente de la propia planta, o null si solo depende del sitio. */
	public @Nullable Condition problem() {
		return this.ailment != Ailment.NONE ? Condition.valueOf(this.ailment.name()) : this.water > this.soggy ? Condition.SOGGY : this.water < DRY ? Condition.THIRSTY : null;
	}

	public void save(ValueOutput output) {
		if (!this.tended) {
			return;
		}
		output.putBoolean("tended", true);
		output.putInt("water", this.water);
		output.putInt("vigor", this.vigor);
		output.putInt("shield", this.shield);
		output.putBoolean("rested", this.rested);
		output.putBoolean("burnt", this.burnt);
		output.store("ailment", Ailment.CODEC, this.ailment);
	}

	public void load(ValueInput input) {
		this.tended = input.getBooleanOr("tended", false);
		this.water = input.getIntOr("water", 50);
		this.vigor = input.getIntOr("vigor", 80);
		this.shield = input.getIntOr("shield", 0);
		this.rested = input.getBooleanOr("rested", false);
		this.burnt = input.getBooleanOr("burnt", false);
		this.ailment = input.read("ailment", Ailment.CODEC).orElse(Ailment.NONE);
	}
}
