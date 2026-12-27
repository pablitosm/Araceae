package es.hinata.araceae.plant;

import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * Agua, vigor y bichitos de una planta cultivada. Las silvestres no lo usan: se cuidan solas. Nada la mata ni le quita hojas: si le falta
 * algo se pone fea y deja de crecer, y en cuanto lo tiene se recupera. Avanza con los ticks aleatorios, unos 18 por dia de juego.
 */
public final class Care {
	/** Con menos se pone mustia. De llena hasta aqui pasan algo mas de 4 dias. */
	public static final int DRY = 25;
	/** Un riego la deja llena, y mas no le cabe: no se puede encharcar. */
	public static final int MAX_WATER = 100;
	public static final int MAX_VIGOR = 100;
	/** Lo menos que le queda, para que nunca tarde mucho en recuperarse. */
	private static final int MIN_VIGOR = 20;
	/** Con menos vigor no crece. */
	public static final int WEAK = 50;
	private static final int FIRST_VIGOR = 80;
	private static final int PALE = 60;
	private static final int UNSCARRED = 90;
	private static final int RAIN = 15;
	/** Los ratos de sol que aguanta antes de quemarse: un dia largo. Lo blanco y lo rosa, que no tienen con que defenderse, algo mas de medio. */
	private static final int SUN = 12;
	private static final int VARIEGATED_SUN = 6;
	/** A la sombra se le pasa el doble de rapido. */
	private static final int SHADE = 2;
	/** Una vez cada muchos meses por planta: con cincuenta en casa, una visita por semana. */
	private static final float BUGS = 0.0002F;

	/** Lo que le llega de fuera. */
	public record Site(Health health, boolean rain, boolean day) {
	}

	private boolean tended;
	private int water = MAX_WATER;
	private int vigor = FIRST_VIGOR;
	/** El sol que lleva acumulado. De noche no baja: solo a la sombra. */
	private int sun;
	private boolean burnt;
	private boolean bugs;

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

	public boolean bugs() {
		return this.bugs;
	}

	/** Un rato de vida. */
	public void step(Site site, Variety variety, RandomSource random) {
		if (site.rain()) {
			this.water(RAIN);
		} else {
			this.water = Math.max(0, this.water - 1);
		}
		this.bugs |= random.nextFloat() < BUGS;
		boolean exposed = site.health() == Health.SUNBURNT;
		boolean hardened = variety.species() == variety;
		int limit = hardened ? SUN : VARIEGATED_SUN;
		boolean shining = exposed && site.day() && !site.rain();
		this.sun = shining ? Math.min(limit, this.sun + 1) : exposed ? this.sun : Math.max(0, this.sun - SHADE);
		boolean burning = shining && this.sun >= limit;
		int harm = burning ? hardened ? 5 : 9 : site.health() == Health.DARK ? 4 : site.health() == Health.COLD ? 10 : 0;
		this.vigor = Math.clamp(harm > 0 ? this.vigor - harm : this.vigor + (site.health() == Health.GOOD ? 6 : 3), MIN_VIGOR, MAX_VIGOR);
		this.burnt = burning || this.burnt && (this.sun > 0 || this.vigor < UNSCARRED);
	}

	public void water(int amount) {
		this.water = Math.min(MAX_WATER, this.water + amount);
	}

	public void infest() {
		this.bugs = true;
	}

	/** Falso si no tenia bichitos. */
	public boolean clean() {
		boolean had = this.bugs;
		this.bugs = false;
		return had;
	}

	/** Cierto si le quedan marcas del sol. */
	public boolean burnt() {
		return this.burnt;
	}

	/** Al podar se van las hojas quemadas, y las nuevas empiezan de cero. */
	public void prune() {
		this.sun = 0;
		this.burnt = false;
	}

	/** Cierto si le quedan fuerzas para crecer y florecer. */
	public boolean thrives() {
		return !this.bugs && this.water >= DRY && this.vigor >= WEAK;
	}

	public Look look() {
		return this.bugs ? Look.MEALY : this.water < DRY ? Look.WILTED : this.burnt ? Look.BURNT : this.vigor < PALE ? Look.YELLOW : Look.HEALTHY;
	}

	/** Lo mas urgente de la propia planta, o null si solo depende del sitio. */
	public @Nullable Condition problem() {
		return this.bugs ? Condition.BUGS : this.water < DRY ? Condition.THIRSTY : null;
	}

	public void save(ValueOutput output) {
		if (!this.tended) {
			return;
		}
		output.putBoolean("tended", true);
		output.putInt("water", this.water);
		output.putInt("vigor", this.vigor);
		output.putInt("sun", this.sun);
		output.putBoolean("burnt", this.burnt);
		output.putBoolean("bugs", this.bugs);
	}

	/** Las enfermedades de los mundos de antes no se leen: esas plantas ya estan curadas. */
	public void load(ValueInput input) {
		this.tended = input.getBooleanOr("tended", false);
		this.water = Math.clamp(input.getIntOr("water", MAX_WATER), 0, MAX_WATER);
		this.vigor = Math.clamp(input.getIntOr("vigor", FIRST_VIGOR), MIN_VIGOR, MAX_VIGOR);
		this.burnt = input.getBooleanOr("burnt", false);
		this.sun = Math.clamp(input.getIntOr("sun", this.burnt ? SUN : 0), 0, SUN);
		this.bugs = input.getBooleanOr("bugs", false);
	}
}
