package es.hinata.araceae.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import es.hinata.araceae.plant.Bloom;
import es.hinata.araceae.plant.ClimbingPlantBlock;
import es.hinata.araceae.plant.Leaves;
import es.hinata.araceae.plant.Look;
import es.hinata.araceae.plant.MossPoleBlock;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.PlantBlockEntity;
import es.hinata.araceae.plant.PotBlock;
import es.hinata.araceae.plant.Support;
import java.util.List;
import java.util.Optional;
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
import org.jspecify.annotations.Nullable;

/** Dibuja las hojas una a una alrededor del tallo, cada una donde y como le salio a la planta. */
public final class LeavesModel implements BlockStateModel {
	private static final int LEVELS = 3;
	/** Tras los aspectos, el de la hoja recien salida. */
	private static final int TENDER = Look.values().length;
	private static final int[] STEM_TOP = {6, 11, 16, 16};
	/** Fila del dibujo por la que una hoja de trepadora se une al tallo. */
	private static final int NODE = 2;
	/** Lo que se puede alejar una hoja del centro del bloque sin meterse en la pared de al lado. */
	private static final float ROOM = 7.8F;
	/** Separacion entre las hojas de una trepadora, para que dos parecidas no caigan en el mismo plano. */
	private static final float LAYER = 0.12F;
	/** Lado del dibujo de la flor grande. */
	private static final int FLOWER = 32;

	/** Dibujos por edad de la planta; cada uno, [lado de la textura, x0, y0, x1, y1] de lo que ocupa. */
	public record Unbaked(Identifier plant, boolean variegated, boolean flat, Optional<Identifier> roots, Optional<Identifier> flower, List<List<List<Integer>>> free, List<List<List<Integer>>> held) implements CustomUnbakedBlockStateModel {
		private static final Codec<List<List<List<Integer>>>> PIECES = Codec.INT.listOf(5, 5).listOf().listOf();
		public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Identifier.CODEC.fieldOf("plant").forGetter(Unbaked::plant),
				Codec.BOOL.fieldOf("variegated").forGetter(Unbaked::variegated),
				Codec.BOOL.fieldOf("flat").forGetter(Unbaked::flat),
				Identifier.CODEC.optionalFieldOf("roots").forGetter(Unbaked::roots),
				Identifier.CODEC.optionalFieldOf("flower").forGetter(Unbaked::flower),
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
			var roots = this.roots.map(texture -> new Piece(16, 0, 0, 7, 1, this.same(texture, baker))).orElse(null);
			return new LeavesModel(this.flat, roots, this.flower.map(texture -> this.halves(texture, baker)).orElse(null), this.pieces("free", this.free, baker), this.pieces("held", this.held, baker));
		}

		/** Por momento de la floracion, la mitad derecha del dibujo y la izquierda. */
		private Piece[][] halves(Identifier flower, ModelBaker baker) {
			var halves = new Piece[Bloom.values().length][];
			for (Bloom bloom : Bloom.values()) {
				if (bloom != Bloom.NONE) {
					var materials = this.same(flower.withSuffix("_" + bloom.getSerializedName()), baker);
					halves[bloom.ordinal()] = new Piece[] {new Piece(FLOWER, FLOWER / 2, 0, FLOWER, FLOWER, materials), new Piece(FLOWER, FLOWER / 2, 0, 0, FLOWER, materials)};
				}
			}
			return halves;
		}

		private Material.Baked[][] same(Identifier texture, ModelBaker baker) {
			return new Material.Baked[][] {{baker.materials().get(new Material(texture), () -> this.plant + " leaves")}};
		}

		private Material.Baked leaf(String name, ModelBaker baker) {
			return baker.materials().get(new Material(this.plant.withPath(name)), () -> this.plant + " leaves");
		}

		private Piece[][] pieces(String kind, List<List<List<Integer>>> ages, ModelBaker baker) {
			var pieces = new Piece[ages.size()][];
			for (int age = 0; age < pieces.length; age++) {
				pieces[age] = new Piece[ages.get(age).size()];
				for (int i = 0; i < pieces[age].length; i++) {
					var box = ages.get(age).get(i);
					var materials = new Material.Baked[LEVELS][TENDER + 1];
					for (int level = 0; level < LEVELS; level++) {
						String name = "block/" + this.plant.getPath() + "/" + kind + "_" + age + "_" + i + (this.variegated ? "_" + level : "");
						for (Look look : Look.values()) {
							materials[level][look.ordinal()] = this.leaf(look == Look.HEALTHY ? name : name + "_" + look.getSerializedName(), baker);
						}
						materials[level][TENDER] = this.leaf(name + "_tender", baker);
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
	private final @Nullable Piece roots;
	private final Piece @Nullable [][] flower;
	private final Piece[][] free;
	private final Piece[][] held;

	private LeavesModel(boolean flat, @Nullable Piece roots, Piece @Nullable [][] flower, Piece[][] free, Piece[][] held) {
		this.flat = flat;
		this.roots = roots;
		this.flower = flower;
		this.free = free;
		this.held = held;
	}

	@Override
	public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<Direction> cullTest) {
		if (!(state.getBlock() instanceof PlantBlock plant)) {
			return;
		}
		var drawing = level.getBlockEntityRenderData(pos) instanceof PlantBlockEntity.Drawing found ? found : new PlantBlockEntity.Drawing(new int[0], 0, 1);
		float lean = drawing.lean();
		var support = state.hasProperty(ClimbingPlantBlock.SUPPORT) ? state.getValue(ClimbingPlantBlock.SUPPORT) : Support.NONE;
		int look = state.getValue(PlantBlock.LOOK).ordinal();
		// Un pelin de giro propio de cada sitio: dos vecinas nunca tienen hojas en el mismo plano, que parpadearian.
		float turn = ((Leaves.seed(pos) & 0xFF) / 255F - 0.5F) * 2.4F;
		int[] leaves = plant.leaves(drawing.leaves(), state, pos);
		// La ultima que ha echado es de un verde mas tierno, hasta que sale otra. Las silvestres no guardan hojas: no tienen.
		int newest = drawing.leaves().length > 0 && leaves[leaves.length - 1] == drawing.leaves()[drawing.leaves().length - 1] ? leaves.length - 1 : -1;
		int tender = look == Look.HEALTHY.ordinal() ? TENDER : look;
		if (support == Support.NONE) {
			int walls = walls(level, pos) | (state.getValue(PlantBlock.AGE) == PlantBlock.ADULT && plant.variety().tall() ? walls(level, pos.above()) : 0);
			int down = state.getValue(PlantBlock.SUNK) ? -PotBlock.sink(level, pos) : 0;
			for (int i = 0; i < leaves.length; i++) {
				this.loose(emitter, leaves[i], i == newest ? tender : look, turn, down, walls, lean, i == newest ? drawing.open() : 1);
			}
			if (this.flower != null && state.getValue(PlantBlock.BLOOM) != Bloom.NONE) {
				this.flower(emitter, state.getValue(PlantBlock.BLOOM), down, walls, lean);
			}
			return;
		}
		int age = state.getValue(PlantBlock.AGE);
		int walls = walls(level, pos);
		boolean roof = level.getBlockState(pos.above()).isFaceSturdy(level, pos.above(), Direction.DOWN);
		for (int i = 0; i < leaves.length; i++) {
			this.climbing(emitter, leaves[i], i == newest ? tender : look, turn, support, age, walls, roof, i * LAYER, lean, i == newest ? drawing.open() : 1);
		}
		if (this.roots != null && level.getBlockState(pos.relative(support.side())).getBlock() instanceof MossPoleBlock) {
			this.roots(emitter, support.side(), STEM_TOP[age]);
		}
	}

	/** Los lados con pared, un bit por direccion. */
	private static int walls(BlockAndTintGetter level, BlockPos pos) {
		int walls = 0;
		for (Direction side : Direction.Plane.HORIZONTAL) {
			var next = pos.relative(side);
			if (level.getBlockState(next).isFaceSturdy(level, next, side.getOpposite())) {
				walls |= 1 << side.get2DDataValue();
			}
		}
		return walls;
	}

	/** Cierto si una hoja que sale (reach) pixeles del centro hacia ese angulo no se mete en ninguna pared. */
	private static boolean fits(int walls, float angle, float reach) {
		float x = (float) Math.cos(Math.toRadians(angle)) * reach;
		float z = (float) Math.sin(Math.toRadians(angle)) * reach;
		for (Direction side : Direction.Plane.HORIZONTAL) {
			if ((walls & 1 << side.get2DDataValue()) != 0 && x * side.getStepX() + z * side.getStepZ() > ROOM) {
				return false;
			}
		}
		return true;
	}

	/** Reparte la vuelta entera entre los angulos que caben: la planta se abre hacia donde tiene sitio y las hojas siguen separadas. */
	private static float squeeze(int walls, float part, float reach) {
		int room = 0;
		for (int angle = 0; angle < 360; angle++) {
			room += fits(walls, angle, reach) ? 1 : 0;
		}
		if (room == 0 || room == 360) {
			return part * 360;
		}
		float left = part * room;
		for (int angle = 0; angle < 360; angle++) {
			if (fits(walls, angle, reach)) {
				if (left < 1) {
					return angle + left;
				}
				left--;
			}
		}
		return part * 360;
	}

	private static Piece pick(Piece[][] pieces, int leaf) {
		var drawn = pieces[Leaves.age(leaf)];
		return drawn[Leaves.drawing(leaf) % drawn.length];
	}

	/** Alrededor del centro, mirando a cualquier lado. */
	private void loose(QuadEmitter emitter, int leaf, int look, float turn, int down, int walls, float lean, float open) {
		var piece = pick(this.free, leaf);
		// Lo que sale la mas larga de su edad: asi todas se aprietan igual y no se juntan dos.
		float reach = 0;
		for (Piece other : this.free[Leaves.age(leaf)]) {
			reach = Math.max(reach, other.x1 - other.size / 2F);
		}
		float angle = squeeze(walls, (Leaves.direction(leaf) + 0.5F) / Leaves.DIRECTIONS, reach) + turn;
		quad(emitter, piece, leaf, look, 8, 8, angle, (piece.x0 - piece.size / 2F) * open, down + (piece.size - piece.y1) * open, lean, down, open);
	}

	/** Contra el soporte: a cualquier altura del tallo y solo hacia fuera. */
	private void climbing(QuadEmitter emitter, int leaf, int look, float turn, Support support, int age, int walls, boolean roof, float layer, float lean, float open) {
		var piece = pick(this.held, leaf);
		float side = (Leaves.direction(leaf) + 0.5F) / Leaves.DIRECTIONS * 2 - 1;
		float spread = this.flat ? Math.signum(side) * 84 : side * 78;
		float node = 3 + (STEM_TOP[age] - 3) * (Leaves.height(leaf) + 0.5F) / Leaves.HEIGHTS;
		var wall = support.side();
		float outwards = (float) Math.toDegrees(Math.atan2(-wall.getStepZ(), -wall.getStepX()));
		// En un rincon la hoja se abre hacia fuera hasta que cabe.
		var beside = side > 0 ? wall.getCounterClockWise() : wall.getClockWise();
		if ((walls & 1 << beside.get2DDataValue()) != 0 && piece.x1 > ROOM) {
			float widest = (float) Math.toDegrees(Math.asin(ROOM / piece.x1)) - 2;
			spread = side * Math.min(widest, this.flat ? widest : 78);
		}
		float bottom = node + NODE - piece.y1;
		if (roof) {
			bottom = Math.min(bottom, 15.9F - (piece.y1 - piece.y0));
		}
		float axis = 7 - layer;
		bottom = Math.max(0.05F, bottom);
		// Agarrada solo se mueve la hoja, desde donde nace.
		quad(emitter, piece, leaf, look, 8 + wall.getStepX() * axis, 8 + wall.getStepZ() * axis, outwards + spread + turn, piece.x0 * open, bottom + (piece.y1 - piece.y0) * (1 - open), lean, bottom, open);
	}

	/** Raices aereas hasta el tutor del bloque de al lado: dos, a dos alturas. */
	private void roots(QuadEmitter emitter, Direction side, float height) {
		float angle = (float) Math.toDegrees(Math.atan2(side.getStepZ(), side.getStepX()));
		for (float at : new float[] {0.25F, 0.75F}) {
			for (float edge : new float[] {-0.5F, 0.5F}) {
				quad(emitter, this.roots, 0, 0, 8 + side.getStepX() * 7 + side.getStepZ() * edge, 8 + side.getStepZ() * 7 + side.getStepX() * edge, angle, 0, height * at, 0, 0, 1);
			}
		}
	}

	/** La flor del ave del paraiso, tan alta como la planta: cuatro medios dibujos que tampoco se meten en la pared. */
	private void flower(QuadEmitter emitter, Bloom bloom, int down, int walls, float lean) {
		var halves = this.flower[bloom.ordinal()];
		for (int i = 0; i < 4; i++) {
			quad(emitter, halves[i / 2], 0, 0, 8, 8, squeeze(walls, i / 4F + 1 / 30F, FLOWER / 2F), 0, down, lean, down, 1);
		}
	}

	/** Una hoja: un plano que sale del eje (x, z), con las dos caras. Todo en pixeles. lean: lo que se inclina por cada pixel que sube desde ground. open: su tamano, de 0 a 1. */
	private static void quad(QuadEmitter emitter, Piece piece, int leaf, int look, float x, float z, float angle, float from, float bottom, float lean, float ground, float open) {
		float cos = (float) Math.cos(Math.toRadians(angle));
		float sin = (float) Math.sin(Math.toRadians(angle));
		float to = from + Math.abs(piece.x1 - piece.x0) * open;
		float top = bottom + (piece.y1 - piece.y0) * open;
		var material = piece.materials[Math.min(Leaves.variegation(leaf), piece.materials.length - 1)][look];
		for (int face = 0; face < 2; face++) {
			for (int i = 0; i < 4; i++) {
				// Arriba, abajo, abajo, arriba; la otra cara, al reves.
				int corner = face == 0 ? i : 3 - i;
				boolean far = corner >= 2;
				boolean low = corner == 1 || corner == 2;
				float out = far ? to : from;
				float y = low ? bottom : top;
				float push = lean * (y - ground);
				emitter.pos(i, (x + cos * out + push) / 16, y / 16, (z + sin * out + push / 2) / 16);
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
