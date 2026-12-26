package es.hinata.araceae.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/** Una mariposa que revolotea un rato entre las plantas y se va. */
final class ButterflyParticle extends SingleQuadParticle {
	/** El dibujo es blanco y se tine: naranja, azul, amarilla, blanca y rosa, apagadas como las flores del juego. */
	private static final int[] COLORS = {0xE8923A, 0x7FA6DC, 0xEBCF58, 0xF2F0E4, 0xE59AB4};
	private static final int FLAP = 3;
	private static final int FADE = 15;

	private final SpriteSet sprites;
	private final float size;
	private double heading;

	private ButterflyParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
		super(level, x, y, z, sprites.first());
		this.sprites = sprites;
		this.size = 0.1F + this.random.nextFloat() * 0.04F;
		this.quadSize = 0;
		this.heading = this.random.nextFloat() * Math.TAU;
		this.lifetime = 120 + this.random.nextInt(80);
		this.friction = 1;
		int color = COLORS[this.random.nextInt(COLORS.length)];
		this.setColor((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F);
	}

	@Override
	public void tick() {
		this.heading += (this.random.nextFloat() - 0.5) * 0.7;
		// Sube y baja a saltitos, sin alejarse mucho.
		this.setParticleSpeed(Math.cos(this.heading) * 0.025, Math.sin(this.age * 0.35) * 0.02, Math.sin(this.heading) * 0.025);
		super.tick();
		this.setSprite(this.sprites.get(this.age / FLAP % 2, 1));
		this.quadSize = this.size * Math.min(1, Math.min(this.age, this.lifetime - this.age) / (float) FADE);
	}

	@Override
	protected Layer getLayer() {
		return Layer.OPAQUE;
	}

	record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
		@Override
		public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, RandomSource random) {
			return new ButterflyParticle(level, x, y, z, this.sprites);
		}
	}
}
