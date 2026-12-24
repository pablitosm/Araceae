package es.hinata.araceae.plant;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.function.ToIntFunction;
import org.jspecify.annotations.Nullable;

/** Un sustrato: las paladas de cada ingrediente, en un solo numero. */
public record Mix(int code) {
	public static final int SCOOPS = 5;
	private static final int BASE = SCOOPS + 1;
	private static final int CODES = (int) Math.pow(BASE, Ingredient.values().length);
	public static final Codec<Mix> CODEC = Codec.intRange(0, CODES - 1).xmap(Mix::new, Mix::code);

	/** En el orden de Ingredient. */
	public static Mix of(int... scoops) {
		int code = 0;
		for (int i = scoops.length - 1; i >= 0; i--) {
			code = code * BASE + scoops[i];
		}
		return new Mix(code);
	}

	public static Mix of(List<Ingredient> scoops) {
		int[] counts = new int[Ingredient.values().length];
		scoops.forEach(each -> counts[each.ordinal()]++);
		return of(counts);
	}

	public int count(Ingredient ingredient) {
		return this.code / (int) Math.pow(BASE, ingredient.ordinal()) % BASE;
	}

	private int average(ToIntFunction<Ingredient> of) {
		int sum = 0;
		int scoops = 0;
		for (Ingredient each : Ingredient.values()) {
			sum += this.count(each) * of.applyAsInt(each);
			scoops += this.count(each);
		}
		return scoops == 0 ? 0 : sum / scoops;
	}

	/** El agua que guarda. */
	public int water() {
		return this.average(Ingredient::water);
	}

	/** El aire que deja a las raices. */
	public int air() {
		return this.average(Ingredient::air);
	}

	/** De lo que mas lleva, que es lo que se ve en la maceta. */
	public Ingredient main() {
		Ingredient main = Ingredient.SOIL;
		for (Ingredient each : Ingredient.values()) {
			main = this.count(each) > this.count(main) ? each : main;
		}
		return main;
	}

	/** El color de todo mezclado. */
	public int color() {
		return 0xFF000000 | this.average(each -> each.color() >> 16 & 255) << 16 | this.average(each -> each.color() >> 8 & 255) << 8 | this.average(each -> each.color() & 255);
	}

	/** La receta que es, o null si es cosecha propia. */
	public @Nullable Soil recipe() {
		for (Soil soil : Soil.values()) {
			if (soil.recipe().equals(this)) {
				return soil;
			}
		}
		return null;
	}
}
