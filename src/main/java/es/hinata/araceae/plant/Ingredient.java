package es.hinata.araceae.plant;

import es.hinata.araceae.Araceae;
import java.util.Locale;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Lo que se echa a un sustrato: el agua que guarda, el aire que deja y cuanto se deshace, sobre 100. */
public enum Ingredient {
	SOIL(70, 10, 70, 0x523828), BARK(25, 60, 30, 0x8A5A36), MOSS(85, 20, 50, 0x8FA048), PERLITE(20, 55, 0, 0xEDEAE0), CHARCOAL(15, 55, 0, 0x2F2B2C), SAND(15, 30, 10, 0xD9C68E);

	private final int water;
	private final int air;
	private final int decay;
	private final int color;
	private final TagKey<Item> tag = TagKey.create(Registries.ITEM, Araceae.id("mix/" + this.id()));

	Ingredient(int water, int air, int decay, int color) {
		this.water = water;
		this.air = air;
		this.decay = decay;
		this.color = color;
	}

	public String id() {
		return this.name().toLowerCase(Locale.ROOT);
	}

	public int water() {
		return this.water;
	}

	public int air() {
		return this.air;
	}

	public int decay() {
		return this.decay;
	}

	public int color() {
		return this.color;
	}

	public boolean matches(ItemStack stack) {
		return stack.is(this.tag);
	}
}
