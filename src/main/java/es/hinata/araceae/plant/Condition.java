package es.hinata.araceae.plant;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Lo mas urgente que le pasa a una planta, dicho en una frase con su remedio. */
public enum Condition {
	GOOD, WEAK, DRY, SUNBURNT, DARK, COLD, CRAMPED, ROOTBOUND, ALBINO, THIRSTY, BUGS;

	public MutableComponent text() {
		return Component.translatable("message.araceae.health." + this.name().toLowerCase(Locale.ROOT));
	}
}
