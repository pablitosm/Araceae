package es.hinata.araceae.plant;

import java.util.Locale;

/**
 * Lo que les gusta a las raices: entre cuanta y cuanta agua guarda el sustrato y cuanto aire como poco. La receta es una que lo cumple;
 * vale cualquier otra mezcla que tambien lo cumpla. En las demas la planta vive igual de bien, solo que crece mas despacio.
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

	public boolean suits(Mix mix) {
		return this.suits(mix, false);
	}

	private boolean suits(Mix mix, boolean slotted) {
		return mix.air() + (slotted ? SLOTS_AIR : 0) >= this.minAir && mix.water() >= this.minWater && mix.water() <= this.maxWater;
	}

	/** Un esqueje se conforma con el de enraizar o con el suyo de adulta. */
	public static boolean suits(Variety plant, int age, Mix mix, boolean slotted) {
		return plant.soil().suits(mix, slotted) || age < 2 && ROOTING.suits(mix, slotted);
	}
}
