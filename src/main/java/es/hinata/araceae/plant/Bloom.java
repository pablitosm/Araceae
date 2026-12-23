package es.hinata.araceae.plant;

import net.minecraft.util.StringRepresentable;

public enum Bloom implements StringRepresentable {
	NONE("none"), FLOWER("flower"), POLLINATED("pollinated"), FRUIT("fruit");

	private final String name;

	Bloom(String name) {
		this.name = name;
	}

	@Override
	public String getSerializedName() {
		return this.name;
	}
}
