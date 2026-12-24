package es.hinata.araceae.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import es.hinata.araceae.plant.ClimbingPlantBlock;
import es.hinata.araceae.plant.Leaves;
import es.hinata.araceae.plant.Look;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.PotBlock;
import es.hinata.araceae.plant.Support;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.model.loading.v1.CustomUnbakedBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/** Dibuja las hojas una a una alrededor del tallo, cada una donde y como le salio a la planta. */
public final class LeavesModel implements BlockStateModel {
	private static final int LEVELS = 3;
	private static final int[] STEM_TOP = {6, 11, 16, 16};
	/** Fila del dibujo por la que una hoja de trepadora se une al tallo. */
	private static final int NODE = 2;

	/** Dibujos por edad de la planta; cada uno, [lado de la textura, x0, y0, x1, y1] de lo que ocupa. */
	public record Unbaked(Identifier plant, boolean variegated, boolean flat, List<List<List<Integer>>> free, List<List<List<Integer>>> held) implements CustomUnbakedBlockStateModel {
		private static final Codec<List<List<List<Integer>>>> PIECES = Codec.INT.listOf(5, 5).listOf().listOf();
		public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Identifier.CODEC.fieldOf("plant").forGetter(Unbaked::plant),
				Codec.BOOL.fieldOf("variegated").forGetter(Unbaked::variegated),
				Codec.BOOL.fieldOf("flat").forGetter(Unbaked::flat),
				PIECES.fieldOf("free").forGetter(Unbaked::free),
				PIECES.optionalFieldOf("held", List.of()).forGetter(Unbaked::held)).apply(instance, Unbaked::new));

		@Override
		public MapCodec<Unbaked> codec() {
			return CODEC;
		}

		@Override
		public void resolveDependencies(Resolver resolver) {
		}

		@Override
		public BlockStateModel bake(ModelBaker baker) {
			return new LeavesModel(this.flat, this.pieces("free", this.free, baker), this.pieces("held", this.held, baker));
		}

		private Piece[][] pieces(String kind, List<List<List<Integer>>> ages, ModelBaker baker) {
			var pieces = new Piece[ages.size()][];
			for (int age = 0; age < pieces.length; age++) {
				pieces[age] = new Piece[ages.get(age).size()];
				for (int i = 0; i < pieces[age].length; i++) {
					var box = ages.get(age).get(i);
					var materials = new Material.Baked[LEVELS][Look.values().length];
					for (int level = 0; level < LEVELS; level++) {
						for (Look look : Look.values()) {
							String name = "block/" + this.plant.getPath() + "/" + kind + "_" + age + "_" + i + (this.variegated ? "_" + level : "")
									+ (look == Look.HEALTHY ? "" : "_" + look.getSerializedName());
							materials[level][look.ordinal()] = baker.materials().get(new Material(this.plant.withPath(name)), () -> this.plant + " leaves");
						}
					}
					pieces[age][i] = new Piece(box.get(0), box.get(1), box.get(2), box.get(3), box.get(4), materials);
				}
			}
			return pieces;
		}
	}

	private record Piece(int size, int x0, int y0, int x1, int y1, Material.Baked[][] materials) {
	}

	private final boolean flat;
	private final Piece[][] free;
	private final Piece[][] held;

	private LeavesModel(boolean flat, Piece[][] free, Piece[][] held) {
		this.flat = flat;
		this.free = free;
		this.held = held;
	}

	@Override
	public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<Direction> cullTest) {
		if (!(state.getBlock() instanceof PlantBlock plant)) {
			return;
		}
		int[] saved = level.getBlockEntityRenderData(pos) instanceof int[] leaves ? leaves : new int[0];
		var support = state.hasProperty(ClimbingPlantBlock.SUPPORT) ? state.getValue(ClimbingPlantBlock.SUPPORT) : Support.NONE;
		int look = state.getValue(PlantBlock.LOOK).ordinal();
		// Un pelin de giro propio de cada sitio: dos vecinas nunca tienen hojas en el mismo plano, que parpadearian.
		float turn = ((Leaves.seed(pos) & 0xFF) / 255F - 0.5F) * 2.4F;
		for (int leaf : plant.leaves(saved, state, pos)) {
			if (support == Support.NONE) {
				this.loose(emitter, leaf, look, turn, state.getValue(PlantBlock.SUNK) ? -PotBlock.SINK : 0);
			} else {
				this.climbing(emitter, leaf, look, turn, support, state.getValue(PlantBlock.AGE));
			}
		}
	}

	private static Piece pick(Piece[][] pieces, int leaf) {
		var drawn = pieces[Leaves.age(leaf)];
		return drawn[Leaves.drawing(leaf) % drawn.length];
	}

	/** Alrededor del centro, mirando a cualquier lado. */
	private void loose(QuadEmitter emitter, int leaf, int look, float turn, int down) {
		var piece = pick(this.free, leaf);
		float angle = (Leaves.direction(leaf) + 0.5F) * 360 / Leaves.DIRECTIONS + turn;
		quad(emitter, piece, leaf, look, 8, 8, angle, piece.x0 - piece.size / 2F, down + piece.size - piece.y1);
	}

	/** Contra el soporte: a cualquier altura del tallo y solo hacia fuera. */
	private void climbing(QuadEmitter emitter, int leaf, int look, float turn, Support support, int age) {
		var piece = pick(this.held, leaf);
		float side = (Leaves.direction(leaf) + 0.5F) / Leaves.DIRECTIONS * 2 - 1;
		float spread = this.flat ? Math.signum(side) * 84 : side * 78;
		float node = 3 + (STEM_TOP[age] - 3) * (Leaves.height(leaf) + 0.5F) / Leaves.HEIGHTS;
		var wall = support.side();
		float outwards = (float) Math.toDegrees(Math.atan2(-wall.getStepZ(), -wall.getStepX()));
		quad(emitter, piece, leaf, look, 8 + wall.getStepX() * 7, 8 + wall.getStepZ() * 7, outwards + spread + turn, piece.x0, Math.max(0.05F, node + NODE - piece.y1));
	}

	/** Una hoja: un plano que sale del eje (x, z), con las dos caras. Todo en pixeles. */
	private static void quad(QuadEmitter emitter, Piece piece, int leaf, int look, float x, float z, float angle, float from, float bottom) {
		float cos = (float) Math.cos(Math.toRadians(angle));
		float sin = (float) Math.sin(Math.toRadians(angle));
		float to = from + piece.x1 - piece.x0;
		float top = bottom + piece.y1 - piece.y0;
		var material = piece.materials[Math.min(Leaves.variegation(leaf), LEVELS - 1)][look];
		for (int face = 0; face < 2; face++) {
			for (int i = 0; i < 4; i++) {
				// Arriba, abajo, abajo, arriba; la otra cara, al reves.
				int corner = face == 0 ? i : 3 - i;
				boolean far = corner >= 2;
				boolean low = corner == 1 || corner == 2;
				float out = far ? to : from;
				emitter.pos(i, (x + cos * out) / 16, (low ? bottom : top) / 16, (z + sin * out) / 16);
				emitter.uv(i, (far ? piece.x1 : piece.x0) / (float) piece.size, (low ? piece.y1 : piece.y0) / (float) piece.size);
			}
			emitter.color(-1, -1, -1, -1);
			emitter.materialBake(material, MutableQuadView.BAKE_NORMALIZED);
			emitter.cullFace(null);
			emitter.shadeDirectionOverride(Direction.UP);
			emitter.ambientOcclusion(TriState.FALSE);
			emitter.emit();
		}
	}

	/** Sin sitio no se sabe que hojas son: aqui no hay nada que dar. */
	@Override
	public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
	}

	@Override
	public Material.Baked particleMaterial() {
		return this.free[0][0].materials[1][0];
	}

	@Override
	public int materialFlags() {
		return 0;
	}
}
