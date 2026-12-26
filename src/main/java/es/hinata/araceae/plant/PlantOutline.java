package es.hinata.araceae.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** La caja de una planta, justo del tamano de lo que se ve de ella. De ancho no pasa de su bloque, para no tapar a las de al lado. */
final class PlantOutline {
	/** De lo que depende. Las hojas nunca se modifican, se cambian enteras, asi que basta con mirar si son las mismas. */
	record Key(int[] leaves, BlockState state, int walls, boolean roof, int down) {
	}

	/** La ultima que se ha calculado: se pregunta en cada imagen por la planta a la que se apunta. */
	record Made(Key key, VoxelShape shape) {
	}

	/** El brote mas pequeno tampoco baja de aqui, o no habria quien le diera. */
	private static final float LEAST = 6;
	/** Lo que asoma del soporte el tallo de una trepadora. */
	private static final float STEM = 2;
	/** Donde empieza la flor agarrada, a lo hondo, y la columna de su dibujo que cae ahi. */
	private static final float HELD_BLOOM = 0.6F;
	private static final int HELD_BLOOM_FROM = 5;

	private float x0 = 16;
	private float y0 = 32;
	private float z0 = 16;
	private float x1;
	private float y1 = -16;
	private float z1;

	private PlantOutline() {
	}

	static VoxelShape of(PlantBlock plant, BlockState state, BlockGetter level, BlockPos pos) {
		var support = support(state);
		boolean loose = support == null;
		var entity = level.getBlockEntity(pos) instanceof PlantBlockEntity found ? found : null;
		var key = new Key(entity == null ? null : entity.leaves(), state, LeafSpot.walls(level, pos, state, loose && plant.variety().tall()),
				!loose && LeafSpot.roof(level, pos), loose && state.getValue(PlantBlock.SUNK) ? -PotBlock.sink(level, pos) : 0);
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
		return outline.shape();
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
		this.add(leaf.x() + cos * leaf.from(), leaf.bottom(), leaf.z() + sin * leaf.from());
		this.add(leaf.x() + cos * leaf.to(), leaf.top(), leaf.z() + sin * leaf.to());
	}

	/** Un dibujo en cruz en el centro. */
	private void around(PlantDrawing.Piece piece, int down) {
		if (!piece.isEmpty()) {
			float out = Math.max(piece.reach(), piece.size() / 2F - piece.x0());
			this.add(8 - out, down + piece.size() - piece.y1(), 8 - out);
			this.add(8 + out, down + piece.size() - piece.y0(), 8 + out);
		}
	}

	/** Un dibujo pegado al soporte, visto de frente. El de 32 va al doble de ancho y solo se ve su mitad de arriba. */
	private void against(PlantDrawing.Piece piece, Direction support, float near, float far) {
		if (piece.isEmpty()) {
			return;
		}
		int top = Math.min(piece.size(), 16);
		for (float across : new float[] {piece.x0() - piece.size() / 2F, piece.reach()}) {
			for (float out : new float[] {near, far}) {
				// De frente, la derecha del dibujo es la izquierda del soporte.
				var right = support.getClockWise();
				float x = 8 + support.getStepX() * (8 - out) + right.getStepX() * across;
				float z = 8 + support.getStepZ() * (8 - out) + right.getStepZ() * across;
				this.add(x, Math.max(0, top - piece.y1()), z);
				this.add(x, top - piece.y0(), z);
			}
		}
	}

	private void add(float x, float y, float z) {
		this.x0 = Math.min(this.x0, x);
		this.y0 = Math.min(this.y0, y);
		this.z0 = Math.min(this.z0, z);
		this.x1 = Math.max(this.x1, x);
		this.y1 = Math.max(this.y1, y);
		this.z1 = Math.max(this.z1, z);
	}

	private VoxelShape shape() {
		float[] x = fit(this.x0, this.x1);
		float[] z = fit(this.z0, this.z1);
		return Block.box(x[0], this.y0, z[0], x[1], Math.max(this.y1, this.y0 + LEAST), z[1]);
	}

	/** Dentro del bloque y con un minimo de ancho. */
	private static float[] fit(float from, float to) {
		float low = Math.clamp(from, 0, 16);
		float high = Math.clamp(to, 0, 16);
		float more = Math.max(0, LEAST - (high - low)) / 2;
		low = Math.clamp(low - more, 0, 16 - LEAST);
		return new float[] {low, Math.min(16, Math.max(high + more, low + LEAST))};
	}
}
