package es.hinata.araceae.plant;

import java.util.Arrays;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;

/**
 * Las hojas de una planta, de la mas vieja a la mas nueva. Cada una es un entero que no cambia mientras vive:
 * edad de la planta al salir (2 bits), variegacion (2), hacia donde mira (6), altura (4) y dibujo (16).
 */
public final class Leaves {
	public static final int DIRECTIONS = 64;
	public static final int HEIGHTS = 16;
	/** Hojas con las que se llega a cada edad y, al final, las que caben. Agarrada a un soporte lleva menos por bloque. */
	private static final int[] LOOSE = {1, 3, 6, 10, 16};
	private static final int[] HELD = {1, 2, 4, 6, 9};
	/** De que edad son las hojas de una planta que no hemos visto crecer. */
	private static final int[][] BORN = {{0}, {0, 1}, {1, 1, 2}, {2, 2, 3}};
	private static final int TRIES = 6;

	private Leaves() {
	}

	public static int least(int age, boolean held) {
		return (held ? HELD : LOOSE)[age];
	}

	/** Las que caben sin pasar de edad. */
	public static int most(int age, boolean held) {
		return (held ? HELD : LOOSE)[age + 1] - 1;
	}

	/** Las guardadas, ajustadas a la edad. Las silvestres no guardan nada: salen de su posicion, igual en servidor y cliente. */
	public static int[] of(int[] saved, int age, int variegation, boolean held, BlockPos pos) {
		int least = least(age, held);
		int most = most(age, held);
		if (saved.length > most) {
			return Arrays.copyOfRange(saved, saved.length - most, saved.length);
		}
		if (saved.length >= least) {
			return saved;
		}
		int[] leaves = Arrays.copyOf(saved, least);
		int seed = seed(pos);
		for (int i = saved.length; i < least; i++) {
			int hash = mix(seed + i * 0x9E3779B9);
			// 25 de 64 es casi el angulo de oro: se reparten solas y ninguna repite.
			leaves[i] = pack(BORN[age][Math.min(i, BORN[age].length - 1)], variegation, seed + i * 25, (seed >>> 8) + i * 7 + (hash & 1), hash >>> 8);
		}
		return leaves;
	}

	/** Anade una hoja al azar, en el lado mas despejado de los que prueba. */
	public static int[] sprout(int[] leaves, int age, int variegation, RandomSource random) {
		int direction = 0;
		int room = -1;
		for (int i = 0; i < TRIES; i++) {
			int candidate = random.nextInt(DIRECTIONS);
			int free = DIRECTIONS;
			for (int leaf : leaves) {
				int apart = Math.floorMod(candidate - direction(leaf), DIRECTIONS);
				free = Math.min(free, Math.min(apart, DIRECTIONS - apart));
			}
			if (free > room) {
				room = free;
				direction = candidate;
			}
		}
		int[] more = Arrays.copyOf(leaves, leaves.length + 1);
		more[leaves.length] = pack(age, variegation, direction, random.nextInt(HEIGHTS), random.nextInt());
		return more;
	}

	/** Se cae la mas vieja. */
	public static int[] shed(int[] leaves) {
		return Arrays.copyOfRange(leaves, 1, leaves.length);
	}

	/** Las mas viejas de las que no pasan de esa edad: las grandes se van con el corte. */
	public static int[] small(int[] leaves, int age, int count) {
		return Arrays.stream(leaves).filter(leaf -> age(leaf) <= age).limit(count).toArray();
	}

	private static int pack(int age, int variegation, int direction, int height, int drawing) {
		return age | variegation << 2 | (direction & DIRECTIONS - 1) << 4 | (height & HEIGHTS - 1) << 10 | (drawing & 0xFFFF) << 14;
	}

	public static int age(int leaf) {
		return leaf & 3;
	}

	public static int variegation(int leaf) {
		return leaf >> 2 & 3;
	}

	public static int direction(int leaf) {
		return leaf >> 4 & DIRECTIONS - 1;
	}

	public static int height(int leaf) {
		return leaf >> 10 & HEIGHTS - 1;
	}

	public static int drawing(int leaf) {
		return leaf >> 14 & 0xFFFF;
	}

	/** Numero propio de cada sitio. */
	public static int seed(BlockPos pos) {
		return mix(pos.getX() * 73428767 ^ pos.getY() * 912931 ^ pos.getZ() * 42317861);
	}

	private static int mix(int n) {
		n = (n ^ n >>> 16) * 0x45D9F3B;
		n = (n ^ n >>> 16) * 0x45D9F3B;
		return n ^ n >>> 16;
	}
}
