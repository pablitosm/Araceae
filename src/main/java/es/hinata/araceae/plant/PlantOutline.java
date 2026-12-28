package es.hinata.araceae.plant;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * La caja de una planta, justo del tamano de lo que se ve de ella. De ancho no pasa de su bloque, para no tapar a las de al lado.
 * Si arriba y abajo es muy distinta, como un arbol o un esqueje con una hoja alta, son dos, una encima de otra.
 */
final class PlantOutline {
	/** De lo que depende. Las hojas nunca se modifican, se cambian enteras, asi que basta con mirar si son las mismas. */
	record Key(int[] leaves, BlockState state, int walls, boolean roof, int down, int rim) {
	}

	/** La ultima que se ha calculado: se pregunta en cada imagen por la planta a la que se apunta. */
	record Made(Key key, VoxelShape shape) {
	}

	/** El brote mas pequeno tampoco baja de aqui, ni lo que asoma de la maceta, o no habria quien le diera. */
	private static final float LEAST = 4;
	/** Se parte en dos si asi se queda en esto de lo que ocupaba. */
	private static final double WORTH = 0.75;
	/** Lo que asoma del soporte el tallo de una trepadora. */
	private static final float STEM = 2;
	/** Donde empieza la flor agarrada, a lo hondo, y la columna de su dibujo que cae ahi. */
	private static final float HELD_BLOOM = 0.6F;
	private static final int HELD_BLOOM_FROM = 5;

	/** Lo que ocupa un trozo de la planta, en pixeles. */
	private record Part(float x0, float y0, float z0, float x1, float y1, float z1) {
		static Part between(float xa, float ya, float za, float xb, float yb, float zb) {
			return new Part(Math.min(xa, xb), Math.min(ya, yb), Math.min(za, zb), Math.max(xa, xb), Math.max(ya, yb), Math.max(za, zb));
		}

		Part with(Part other) {
			return new Part(Math.min(this.x0, other.x0), Math.min(this.y0, other.y0), Math.min(this.z0, other.z0), Math.max(this.x1, other.x1), Math.max(this.y1, other.y1), Math.max(this.z1, other.z1));
		}

		Part cut(float from, float to) {
			return new Part(this.x0, Math.max(this.y0, from), this.z0, this.x1, Math.min(this.y1, to), this.z1);
		}

		/** Dentro del bloque y con un minimo de ancho. */
		Part fit() {
			float[] x = PlantOutline.fit(this.x0, this.x1);
			float[] z = PlantOutline.fit(this.z0, this.z1);
			return new Part(x[0], this.y0, z[0], x[1], this.y1, z[1]);
		}

		double volume() {
			return (double) (this.x1 - this.x0) * (this.y1 - this.y0) * (this.z1 - this.z0);
		}

		VoxelShape shape() {
			return Block.box(this.x0, this.y0, this.z0, this.x1, this.y1, this.z1);
		}
	}

	private final List<Part> parts = new ArrayList<>();

	private PlantOutline() {
	}

	static VoxelShape of(PlantBlock plant, BlockState state, BlockGetter level, BlockPos pos) {
		var support = support(state);
		boolean loose = support == null;
		var entity = level.getBlockEntity(pos) instanceof PlantBlockEntity found ? found : null;
		var key = new Key(entity == null ? null : entity.leaves(), state, LeafSpot.walls(level, pos, state, loose && plant.variety().tall()),
				!loose && LeafSpot.roof(level, pos), loose && state.getValue(PlantBlock.SUNK) ? -PotBlock.sink(level, pos) : 0, loose ? PotBlock.rim(level, pos) : -16);
		if (entity == null) {
			return make(plant, key, plant.leaves(new int[0], state, pos), support, pos);
		}
		var made = entity.outline;
		if (made == null || !made.key.equals(key)) {
			made = new Made(key, make(plant, key, plant.leaves(key.leaves, state, pos), support, pos));
			entity.outline = made;
		}
		return made.shape;
	}

	private static @Nullable Direction support(BlockState state) {
		return state.hasProperty(ClimbingPlantBlock.SUPPORT) ? state.getValue(ClimbingPlantBlock.SUPPORT).side() : null;
	}

	private static VoxelShape make(PlantBlock plant, Key key, int[] leaves, @Nullable Direction support, BlockPos pos) {
		var outline = new PlantOutline();
		if (support == null) {
			outline.loose(plant, key, leaves, LeafSpot.turn(pos));
		} else {
			outline.held(plant, key, leaves, support, LeafSpot.turn(pos));
		}
		return outline.shape(key.rim);
	}

	private void loose(PlantBlock plant, Key key, int[] leaves, float turn) {
		var drawing = PlantDrawing.of(plant.variety());
		for (int leaf : leaves) {
			this.add(LeafSpot.loose(plant.pick(drawing.free(), leaf), leaf, drawing.reach(Leaves.age(leaf)), turn, key.down, key.walls, 1));
		}
		this.around(drawing.trunk().get(key.state.getValue(PlantBlock.AGE)), key.down);
		var bloom = key.state.getValue(PlantBlock.BLOOM);
		if (bloom != Bloom.NONE) {
			this.around(drawing.bloom().get(bloom.ordinal() - 1), key.down);
		}
	}

	private void held(PlantBlock plant, Key key, int[] leaves, Direction support, float turn) {
		var drawing = PlantDrawing.of(plant.variety());
		int age = key.state.getValue(PlantBlock.AGE);
		for (int i = 0; i < leaves.length; i++) {
			this.add(LeafSpot.held(plant.pick(drawing.held(), leaves[i]), leaves[i], i, drawing.flat(), turn, support, age, key.walls, key.roof, 1));
		}
		this.against(drawing.stem().get(age), support, 0, STEM);
		var bloom = key.state.getValue(PlantBlock.BLOOM);
		if (bloom != Bloom.NONE) {
			var piece = drawing.heldBloom().get(bloom.ordinal() - 1);
			this.against(piece, support, HELD_BLOOM, HELD_BLOOM + piece.x1() - HELD_BLOOM_FROM);
		}
	}

	private void add(LeafSpot leaf) {
		float cos = (float) Math.cos(Math.toRadians(leaf.angle()));
		float sin = (float) Math.sin(Math.toRadians(leaf.angle()));
		this.parts.add(Part.between(leaf.x() + cos * leaf.from(), leaf.bottom(), leaf.z() + sin * leaf.from(), leaf.x() + cos * leaf.to(), leaf.top(), leaf.z() + sin * leaf.to()));
	}

	/** Un dibujo en cruz en el centro. */
	private void around(PlantDrawing.Piece piece, int down) {
		if (!piece.isEmpty()) {
			float out = Math.max(piece.reach(), piece.size() / 2F - piece.x0());
			this.parts.add(new Part(8 - out, down + piece.size() - piece.y1(), 8 - out, 8 + out, down + piece.size() - piece.y0(), 8 + out));
		}
	}

	/** Un dibujo pegado al soporte, visto de frente. El de 32 va al doble de ancho y solo se ve su mitad de arriba. */
	private void against(PlantDrawing.Piece piece, Direction support, float near, float far) {
		if (piece.isEmpty()) {
			return;
		}
		int top = Math.min(piece.size(), 16);
		// De frente, la derecha del dibujo es la izquierda del soporte.
		var right = support.getClockWise();
		float from = piece.x0() - piece.size() / 2F;
		float to = piece.reach();
		float x = 8 + support.getStepX() * 8;
		float z = 8 + support.getStepZ() * 8;
		this.parts.add(Part.between(x - support.getStepX() * near + right.getStepX() * from, Math.max(0, top - piece.y1()), z - support.getStepZ() * near + right.getStepZ() * from,
				x - support.getStepX() * far + right.getStepX() * to, top - piece.y0(), z - support.getStepZ() * far + right.getStepZ() * to));
	}

	/** rim: hasta donde la tapa el borde de su maceta. */
	private VoxelShape shape(int rim) {
		if (this.parts.isEmpty()) {
			this.parts.add(new Part(8, 0, 8, 8, LEAST, 8));
		}
		var whole = this.within(-32, 64);
		float top = Math.max(whole.y1, Math.max(whole.y0, rim) + LEAST);
		var one = new Part(whole.x0, whole.y0, whole.z0, whole.x1, top, whole.z1);
		Part low = null;
		Part high = null;
		double least = one.volume() * WORTH;
		for (Part part : this.parts) {
			for (float at : new float[] {part.y0, part.y1}) {
				if (at < one.y0 + LEAST || at > whole.y1 - LEAST) {
					continue;
				}
				var under = this.within(whole.y0, at);
				var over = this.within(at, whole.y1);
				if (under != null && over != null && under.volume() + over.volume() < least) {
					least = under.volume() + over.volume();
					low = new Part(under.x0, whole.y0, under.z0, under.x1, at, under.z1);
					high = new Part(over.x0, at, over.z0, over.x1, whole.y1, over.z1);
				}
			}
		}
		return low == null ? one.shape() : Shapes.or(low.shape(), high.shape());
	}

	/** Lo que ocupa entre esas dos alturas. */
	private @Nullable Part within(float from, float to) {
		Part all = null;
		for (Part part : this.parts) {
			if (part.y0 < to && part.y1 > from) {
				var piece = part.cut(from, to);
				all = all == null ? piece : all.with(piece);
			}
		}
		return all == null ? null : all.fit();
	}

	/** El hueco de ese ancho que cabe en el bloque, con un minimo. */
	static float[] fit(float from, float to) {
		float low = Math.clamp(from, 0, 16);
		float high = Math.clamp(to, 0, 16);
		float more = Math.max(0, LEAST - (high - low)) / 2;
		low = Math.clamp(low - more, 0, 16 - LEAST);
		return new float[] {low, Math.min(16, Math.max(high + more, low + LEAST))};
	}
}
