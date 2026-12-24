package es.hinata.araceae.plant;

import java.util.Locale;

/**
 * Lo que piden las raices: entre cuanta y cuanta agua ha de guardar el sustrato y cuanto aire como poco. La receta es una que lo cumple;
 * vale cualquier otra mezcla que tambien lo cumpla.
 */
public enum Soil {
	/** Palmeras, ficus y demas plantas de casa: tierra aligerada. */
	HOUSE(Mix.of(3, 1, 0, 1, 0, 0), 38, 62, 20),
	/** Araceas: medio trepadoras, con raices gordas. */
	AROID(Mix.of(1, 2, 0, 1, 1, 0), 25, 50, 35),
	/** Orquideas que viven en los arboles: corteza y carbon, sin nada de tierra. */
	ORCHID(Mix.of(0, 4, 0, 0, 1, 0), 10, 36, 50),
	/** Orquideas que no quieren secarse del todo. */
	DAMP_ORCHID(Mix.of(0, 3, 2, 0, 0, 0), 35, 58, 35),
	/** Helechos y plantas del suelo de la selva. */
	MOIST(Mix.of(2, 0, 2, 1, 0, 0), 52, 75, 15),
	/** Suculentas: casi todo mineral. */
	GRITTY(Mix.of(1, 0, 0, 2, 0, 2), 10, 38, 25),
	/** Musgo y perlita, para que un esqueje eche raices. */
	ROOTING(Mix.of(0, 0, 3, 2, 0, 0), 45, 70, 28);

	/** Como le sienta un sustrato a una planta. */
	public enum Fit {
		GOOD, DRY, WET, PACKED;

		/** Sin aire en las raices no crece. */
		public boolean stifles() {
			return this == WET || this == PACKED;
		}
	}

	/** El aire de mas que entra por las ranuras de una maceta de orquidea. */
	public static final int SLOTS_AIR = 12;

	private final Mix recipe;
	private final int minWater;
	private final int maxWater;
	private final int minAir;

	Soil(Mix recipe, int minWater, int maxWater, int minAir) {
		this.recipe = recipe;
		this.minWater = minWater;
		this.maxWater = maxWater;
		this.minAir = minAir;
	}

	public String id() {
		return this.name().toLowerCase(Locale.ROOT);
	}

	public Mix recipe() {
		return this.recipe;
	}

	public int minWater() {
		return this.minWater;
	}

	public int maxWater() {
		return this.maxWater;
	}

	public int minAir() {
		return this.minAir;
	}

	public Fit fit(Mix mix, int wear) {
		return this.fit(mix, wear, false);
	}

	private Fit fit(Mix mix, int wear, boolean slotted) {
		return mix.air(wear) + (slotted ? SLOTS_AIR : 0) < this.minAir ? Fit.PACKED : mix.water() > this.maxWater ? Fit.WET : mix.water() < this.minWater ? Fit.DRY : Fit.GOOD;
	}

	/** Un esqueje se conforma con el de enraizar o con el suyo de adulta. */
	public static Fit fit(Variety plant, int age, Mix mix, int wear) {
		return fit(plant, age, mix, wear, false);
	}

	public static Fit fit(Variety plant, int age, Mix mix, int wear, boolean slotted) {
		Fit fit = plant.soil().fit(mix, wear, slotted);
		return age < 2 && ROOTING.fit(mix, wear, slotted) == Fit.GOOD ? Fit.GOOD : fit;
	}
}
