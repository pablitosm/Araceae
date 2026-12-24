package es.hinata.araceae.plant;

import com.mojang.serialization.Codec;
import java.util.Locale;
import net.minecraft.util.StringRepresentable;

/** Enfermedades y plagas corrientes de las araceas de interior. */
public enum Ailment implements StringRepresentable {
	NONE(0, Look.HEALTHY, Remedy.NONE),
	/** Por encharcarla. */
	ROOT_ROT(8, Look.YELLOW, Remedy.SHEARS),
	/** Hongos: por hojas mojadas o poca luz. */
	LEAF_SPOT(4, Look.SPOTTED, Remedy.FUNGICIDE),
	/** Por aire seco. */
	SPIDER_MITES(5, Look.INFESTED, Remedy.SOAP),
	/** Llegan solos, aunque la cuides bien. */
	THRIPS(5, Look.INFESTED, Remedy.SOAP),
	/** Se ceban con las plantas debiles. */
	MEALYBUGS(4, Look.INFESTED, Remedy.SOAP);

	public enum Remedy { NONE, SHEARS, FUNGICIDE, SOAP }

	public static final Codec<Ailment> CODEC = StringRepresentable.fromEnum(Ailment::values);

	private final int harm;
	private final Look look;
	private final Remedy remedy;

	Ailment(int harm, Look look, Remedy remedy) {
		this.harm = harm;
		this.look = look;
		this.remedy = remedy;
	}

	/** Vigor que quita cada vez. */
	public int harm() {
		return this.harm;
	}

	public Look look() {
		return this.look;
	}

	public Remedy remedy() {
		return this.remedy;
	}

	/** La podredumbre se queda en su maceta; lo demas pasa a las vecinas. */
	public boolean contagious() {
		return this != NONE && this != ROOT_ROT;
	}

	@Override
	public String getSerializedName() {
		return this.name().toLowerCase(Locale.ROOT);
	}
}
