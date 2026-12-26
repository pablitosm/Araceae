package es.hinata.araceae.plant;

import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Lo que ocupan los dibujos de una planta, por edad: sus hojas sueltas y agarradas a un soporte, y el tronco o el tallo. Y por momento
 * de la floracion, la flor suelta y la agarrada. Lo mide tools/plants.mjs; hace falta tambien en el servidor, para la caja a la que se apunta.
 */
public record PlantDrawing(boolean flat, List<List<Piece>> free, List<List<Piece>> held, List<Piece> trunk, List<Piece> stem, List<Piece> bloom, List<Piece> heldBloom) {
	/** Un dibujo: el lado de la textura y lo que ocupa en ella. En las flores cuenta tambien lo que suben, asi que puede salirse por arriba. */
	public record Piece(int size, int x0, int y0, int x1, int y1) {
		private static final Codec<Piece> CODEC = Codec.INT.listOf(5, 5).xmap(box -> new Piece(box.get(0), box.get(1), box.get(2), box.get(3), box.get(4)),
				piece -> List.of(piece.size, piece.x0, piece.y0, piece.x1, piece.y1));

		public boolean isEmpty() {
			return this.x1 <= this.x0;
		}

		/** Lo que sale del centro hacia la derecha. */
		public float reach() {
			return this.x1 - this.size / 2F;
		}
	}

	private static final Codec<PlantDrawing> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.BOOL.fieldOf("flat").forGetter(PlantDrawing::flat),
			Piece.CODEC.listOf().listOf().fieldOf("free").forGetter(PlantDrawing::free),
			Piece.CODEC.listOf().listOf().optionalFieldOf("held", List.of()).forGetter(PlantDrawing::held),
			Piece.CODEC.listOf().fieldOf("trunk").forGetter(PlantDrawing::trunk),
			Piece.CODEC.listOf().optionalFieldOf("stem", List.of()).forGetter(PlantDrawing::stem),
			Piece.CODEC.listOf().fieldOf("bloom").forGetter(PlantDrawing::bloom),
			Piece.CODEC.listOf().optionalFieldOf("held_bloom", List.of()).forGetter(PlantDrawing::heldBloom)).apply(instance, PlantDrawing::new));
	private static final Map<Variety, PlantDrawing> ALL = load();

	private static Map<Variety, PlantDrawing> load() {
		try (var file = Objects.requireNonNull(PlantDrawing.class.getResourceAsStream("/assets/araceae/drawings.json"), "drawings.json");
				var reader = new InputStreamReader(file, StandardCharsets.UTF_8)) {
			return Codec.unboundedMap(Variety.CODEC, CODEC).parse(JsonOps.INSTANCE, JsonParser.parseReader(reader)).getOrThrow();
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	public static PlantDrawing of(Variety variety) {
		return ALL.get(variety);
	}

	/** Lo que sale la hoja mas larga de esa edad. */
	public float reach(int age) {
		float reach = 0;
		for (Piece piece : this.free.get(age)) {
			reach = Math.max(reach, piece.reach());
		}
		return reach;
	}
}
