package es.hinata.araceae.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import es.hinata.araceae.plant.Bloom;
import es.hinata.araceae.plant.ClimbingPlantBlock;
import es.hinata.araceae.plant.LeafSpot;
import es.hinata.araceae.plant.Leaves;
import es.hinata.araceae.plant.Look;
import es.hinata.araceae.plant.MossPoleBlock;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.PlantBlockEntity;
import es.hinata.araceae.plant.PlantDrawing;
import es.hinata.araceae.plant.PotBlock;
import es.hinata.araceae.plant.Support;
import java.util.ArrayList;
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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** Dibuja las hojas una a una alrededor del tallo, cada una donde y como le salio a la planta. */
public final class LeavesModel implements BlockStateModel {
	private static final int LEVELS = 3;
	/** Tras los aspectos, el de la hoja recien salida. */
	private static final int TENDER = Look.values().length;
	/** Lado del dibujo de la flor grande. */
	private static final int FLOWER = 32;

	public record Unbaked(Identifier plant, boolean variegated, Optional<Identifier> roots, Optional<Identifier> flower) implements CustomUnbakedBlockStateModel {
		public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				Identifier.CODEC.fieldOf("plant").forGetter(Unbaked::plant),
				Codec.BOOL.fieldOf("variegated").forGetter(Unbaked::variegated),
				Identifier.CODEC.optionalFieldOf("roots").forGetter(Unbaked::roots),
				Identifier.CODEC.optionalFieldOf("flower").forGetter(Unbaked::flower)).apply(instance, Unbaked::new));

		@Override
		public MapCodec<Unbaked> codec() {
			return CODEC;
		}

		@Override
		public void resolveDependencies(Resolver resolver) {
		}

		@Override
		public BlockStateModel bake(ModelBaker baker) {
			var roots = this.roots.map(texture -> new Piece(new PlantDrawing.Piece(16, 0, 0, 7, 1), this.same(texture, baker))).orElse(null);
			var drawing = PlantDrawing.of(((PlantBlock) BuiltInRegistries.BLOCK.getValue(this.plant)).variety());
			return new LeavesModel(drawing, roots, this.flower.map(texture -> this.halves(texture, baker)).orElse(null), this.pieces("free", drawing.free(), baker), this.pieces("held", drawing.held(), baker));
		}

		/** Por momento de la floracion, la mitad derecha del dibujo y la izquierda. */
		private Piece[][] halves(Identifier flower, ModelBaker baker) {
			var halves = new Piece[Bloom.values().length][];
			for (Bloom bloom : Bloom.values()) {
				if (bloom != Bloom.NONE) {
					var materials = this.same(flower.withSuffix("_" + bloom.getSerializedName()), baker);
					halves[bloom.ordinal()] = new Piece[] {new Piece(new PlantDrawing.Piece(FLOWER, FLOWER / 2, 0, FLOWER, FLOWER), materials), new Piece(new PlantDrawing.Piece(FLOWER, FLOWER / 2, 0, 0, FLOWER), materials)};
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

		private List<List<Piece>> pieces(String kind, List<List<PlantDrawing.Piece>> ages, ModelBaker baker) {
			var pieces = new ArrayList<List<Piece>>();
			for (int age = 0; age < ages.size(); age++) {
				var drawn = new ArrayList<Piece>();
				for (int i = 0; i < ages.get(age).size(); i++) {
					var materials = new Material.Baked[LEVELS][TENDER + 1];
					for (int level = 0; level < LEVELS; level++) {
						String name = "block/" + this.plant.getPath() + "/" + kind + "_" + age + "_" + i + (this.variegated ? "_" + level : "");
						for (Look look : Look.values()) {
							materials[level][look.ordinal()] = this.leaf(look == Look.HEALTHY ? name : name + "_" + look.getSerializedName(), baker);
						}
						materials[level][TENDER] = this.leaf(name + "_tender", baker);
					}
					drawn.add(new Piece(ages.get(age).get(i), materials));
				}
				pieces.add(drawn);
			}
			return pieces;
		}
	}

	private record Piece(PlantDrawing.Piece box, Material.Baked[][] materials) {
	}

	private final PlantDrawing drawing;
	private final @Nullable Piece roots;
	private final Piece @Nullable [][] flower;
	private final List<List<Piece>> free;
	private final List<List<Piece>> held;

	private LeavesModel(PlantDrawing drawing, @Nullable Piece roots, Piece @Nullable [][] flower, List<List<Piece>> free, List<List<Piece>> held) {
		this.drawing = drawing;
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
		float turn = LeafSpot.turn(pos);
		int[] leaves = plant.leaves(drawing.leaves(), state, pos);
		// La ultima que ha echado es de un verde mas tierno, hasta que sale otra. Las silvestres no guardan hojas: no tienen.
		int newest = drawing.leaves().length > 0 && leaves[leaves.length - 1] == drawing.leaves()[drawing.leaves().length - 1] ? leaves.length - 1 : -1;
		int tender = look == Look.HEALTHY.ordinal() ? TENDER : look;
		if (support == Support.NONE) {
			int walls = LeafSpot.walls(level, pos, state, plant.variety().tall());
			int down = state.getValue(PlantBlock.SUNK) ? -PotBlock.sink(level, pos) : 0;
			for (int i = 0; i < leaves.length; i++) {
				float open = i == newest ? drawing.open() : 1;
				var piece = PlantBlock.pick(this.free, leaves[i]);
				quad(emitter, piece, leaves[i], i == newest ? tender : look, LeafSpot.loose(piece.box, leaves[i], this.drawing.reach(Leaves.age(leaves[i])), turn, down, walls, open), lean, down);
			}
			if (this.flower != null && state.getValue(PlantBlock.BLOOM) != Bloom.NONE) {
				this.flower(emitter, state.getValue(PlantBlock.BLOOM), down, walls, lean);
			}
			return;
		}
		int age = state.getValue(PlantBlock.AGE);
		int walls = LeafSpot.walls(level, pos, state, false);
		boolean roof = LeafSpot.roof(level, pos);
		for (int i = 0; i < leaves.length; i++) {
			float open = i == newest ? drawing.open() : 1;
			var piece = PlantBlock.pick(this.held, leaves[i]);
			var spot = LeafSpot.held(piece.box, leaves[i], i, this.drawing.flat(), turn, support.side(), age, walls, roof, open);
			// Agarrada solo se mueve la hoja, desde donde nace.
			quad(emitter, piece, leaves[i], i == newest ? tender : look, spot, lean, spot.top() - (piece.box.y1() - piece.box.y0()));
		}
		if (this.roots != null && level.getBlockState(pos.relative(support.side())).getBlock() instanceof MossPoleBlock) {
			this.roots(emitter, support.side(), LeafSpot.stemTop(age));
		}
	}

	/** Raices aereas hasta el tutor del bloque de al lado: dos, a dos alturas. */
	private void roots(QuadEmitter emitter, Direction side, float height) {
		float angle = (float) Math.toDegrees(Math.atan2(side.getStepZ(), side.getStepX()));
		for (float at : new float[] {0.25F, 0.75F}) {
			for (float edge : new float[] {-0.5F, 0.5F}) {
				quad(emitter, this.roots, 0, 0, LeafSpot.at(this.roots.box, 8 + side.getStepX() * 7 + side.getStepZ() * edge, 8 + side.getStepZ() * 7 + side.getStepX() * edge, angle, 0, height * at, 1), 0, 0);
			}
		}
	}

	/** La flor del ave del paraiso, tan alta como la planta: cuatro medios dibujos que tampoco se meten en la pared. */
	private void flower(QuadEmitter emitter, Bloom bloom, int down, int walls, float lean) {
		var halves = this.flower[bloom.ordinal()];
		for (int i = 0; i < 4; i++) {
			quad(emitter, halves[i / 2], 0, 0, LeafSpot.at(halves[i / 2].box, 8, 8, LeafSpot.squeeze(walls, i / 4F + 1 / 30F, FLOWER / 2F), 0, down, 1), lean, down);
		}
	}

	/** Una hoja con sus dos caras. lean: lo que se inclina por cada pixel que sube desde ground. */
	private static void quad(QuadEmitter emitter, Piece piece, int leaf, int look, LeafSpot spot, float lean, float ground) {
		var box = piece.box;
		float cos = (float) Math.cos(Math.toRadians(spot.angle()));
		float sin = (float) Math.sin(Math.toRadians(spot.angle()));
		var material = piece.materials[Math.min(Leaves.variegation(leaf), piece.materials.length - 1)][look];
		for (int face = 0; face < 2; face++) {
			for (int i = 0; i < 4; i++) {
				// Arriba, abajo, abajo, arriba; la otra cara, al reves.
				int corner = face == 0 ? i : 3 - i;
				boolean far = corner >= 2;
				boolean low = corner == 1 || corner == 2;
				float out = far ? spot.to() : spot.from();
				float y = low ? spot.bottom() : spot.top();
				float push = lean * (y - ground);
				emitter.pos(i, (spot.x() + cos * out + push) / 16, y / 16, (spot.z() + sin * out + push / 2) / 16);
				emitter.uv(i, (far ? box.x1() : box.x0()) / (float) box.size(), (low ? box.y1() : box.y0()) / (float) box.size());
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
		return this.free.getFirst().getFirst().materials[1][0];
	}

	@Override
	public int materialFlags() {
		return 0;
	}
}
