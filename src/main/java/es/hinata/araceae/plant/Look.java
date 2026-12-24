package es.hinata.araceae.plant;

import java.util.Locale;
import net.minecraft.util.StringRepresentable;

/** Lo que se ve en las hojas: es la pista de que le pasa. */
public enum Look implements StringRepresentable {
	HEALTHY, WILTED, YELLOW, BURNT, SPOTTED, INFESTED, MEALY;

	@Override
	public String getSerializedName() {
		return this.name().toLowerCase(Locale.ROOT);
	}
}
