package es.hinata.araceae.plant;

/** Forma de crecer. */
public enum Habit {
	/** Trepa por troncos, paredes y tutores. */
	CLIMBER,
	/** Trepadora que pega las hojas al soporte. */
	SHINGLE,
	/** Rizoma que avanza por el suelo. */
	CREEPER,
	/** Mata que no se mueve del sitio. */
	ROSETTE;

	public boolean climbs() {
		return this == CLIMBER || this == SHINGLE;
	}
}
