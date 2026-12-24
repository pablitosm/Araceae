package es.hinata.araceae.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import es.hinata.araceae.plant.Bloom;
import es.hinata.araceae.plant.ClimbingPlantBlock;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.Support;
import es.hinata.araceae.plant.Variety;
import es.hinata.araceae.registry.ModBlocks;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Una mata silvestre: varias plantas de la misma especie, juntas y de distinta edad. Las trepadoras salen ya subidas a un tronco. */
public record WildPatch(List<Kind> plants) implements Feature {
	public static final MapCodec<WildPatch> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Kind.CODEC.listOf().fieldOf("plants").forGetter(WildPatch::plants)).apply(instance, WildPatch::new));
	/** Una de cada tantas matas esconde una planta rara. */
	private static final int RARE = 40;
	private static final int REACH = 4;
	/** Hasta donde buscan un tronco las trepadoras. */
	private static final int SEARCH = 7;
	private static final int DEPTH = 4;
	private static final int VINE = 5;

	/** rare: las variedades raras que pueden salir entre las suyas. */
	public record Kind(Variety plant, int weight, List<Variety> rare) {
		private static final Codec<Kind> CODEC = RecordCodecBuilder.create(instance -> instance.group(
				Variety.CODEC.fieldOf("plant").forGetter(Kind::plant),
				Codec.intRange(1, 1000).fieldOf("weight").forGetter(Kind::weight),
				Variety.CODEC.listOf().optionalFieldOf("rare", List.of()).forGetter(Kind::rare)).apply(instance, Kind::new));
	}

	@Override
	public MapCodec<WildPatch> codec() {
		return CODEC;
	}

	private Kind pick(RandomSource random) {
		int ticket = random.nextInt(this.plants.stream().mapToInt(Kind::weight).sum());
		for (Kind kind : this.plants) {
			ticket -= kind.weight();
			if (ticket < 0) {
				return kind;
			}
		}
		throw new IllegalStateException();
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		var kind = this.pick(random);
		boolean climbs = kind.plant().habit().climbs();
		int wanted = climbs || kind.plant().tall() ? 2 + random.nextInt(3) : 3 + random.nextInt(4);
		boolean rare = !kind.rare().isEmpty() && random.nextInt(RARE) == 0;
		int placed = 0;
		for (BlockPos column : climbs ? columns(random, origin, SEARCH) : columns(random, origin, REACH)) {
			if (placed == wanted) {
				break;
			}
			// La rara es la primera, para que no se quede sin sitio.
			var block = ModBlocks.PLANTS.get(rare && placed == 0 ? kind.rare().get(random.nextInt(kind.rare().size())) : kind.plant());
			var pos = ground(level, column, block.defaultBlockState());
			if (pos != null && (climbs ? climb(level, random, pos, block) : random.nextInt(3) == 0 && stand(level, random, pos, block))) {
				placed++;
			}
		}
		if (climbs && placed == 0) {
			// Sin troncos cerca, una suelta y pequena por el suelo.
			var block = ModBlocks.PLANTS.get(kind.plant());
			var pos = ground(level, origin, block.defaultBlockState());
			return pos != null && set(level, pos, block.defaultBlockState().setValue(PlantBlock.AGE, 1 + random.nextInt(2)));
		}
		return placed > 0;
	}

	/** Las columnas de alrededor, de cerca a lejos y con algo de desorden. */
	private static List<BlockPos> columns(RandomSource random, BlockPos origin, int reach) {
		record Column(BlockPos pos, double order) {
		}
		List<Column> columns = new ArrayList<>();
		for (int x = -reach; x <= reach; x++) {
			for (int z = -reach; z <= reach; z++) {
				columns.add(new Column(origin.offset(x, 0, z), Math.hypot(x, z) + random.nextFloat() * 3));
			}
		}
		return columns.stream().sorted(Comparator.comparingDouble(Column::order)).map(Column::pos).toList();
	}

	/** El suelo de esa columna, cerca de la altura de partida, si ahi puede vivir. */
	private static BlockPos ground(WorldGenLevel level, BlockPos column, BlockState plant) {
		for (int y = DEPTH; y >= -DEPTH; y--) {
			var pos = column.above(y);
			if (free(level, pos) && !level.getBlockState(pos.below()).canBeReplaced()) {
				return plant.canSurvive(level, pos) ? pos : null;
			}
		}
		return null;
	}

	private static boolean free(WorldGenLevel level, BlockPos pos) {
		var state = level.getBlockState(pos);
		return state.isAir() || state.canBeReplaced() && state.getFluidState().isEmpty() && !(state.getBlock() instanceof PlantBlock);
	}

	private static boolean stand(WorldGenLevel level, RandomSource random, BlockPos pos, PlantBlock block) {
		int age = age(random);
		if (age == PlantBlock.ADULT && block.variety().tall() && !free(level, pos.above())) {
			age--;
		}
		var state = block.defaultBlockState().setValue(PlantBlock.AGE, age);
		if (age == PlantBlock.ADULT) {
			if (block.variety().tall()) {
				// Que no le queden hierbas altas ni lianas entre las hojas.
				level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
			}
			if (block.variety().flowers() && random.nextInt(3) == 0) {
				state = state.setValue(PlantBlock.BLOOM, Bloom.FLOWER);
			}
		}
		return set(level, pos, state);
	}

	/** Sube por el tronco mientras haya sitio. Todos los tramos menos el de arriba son adultos, como al crecer. */
	private static boolean climb(WorldGenLevel level, RandomSource random, BlockPos pos, PlantBlock block) {
		var side = trunk(level, pos);
		if (side == Support.NONE) {
			return false;
		}
		int height = 1;
		int wanted = 1 + random.nextInt(VINE);
		while (height < wanted && free(level, pos.above(height)) && level.getBlockState(pos.above(height).relative(side.side())).is(BlockTags.LOGS)) {
			height++;
		}
		for (int i = 0; i < height; i++) {
			int age = i < height - 1 ? PlantBlock.ADULT : age(random);
			set(level, pos.above(i), block.defaultBlockState().setValue(PlantBlock.AGE, age).setValue(ClimbingPlantBlock.SUPPORT, side));
		}
		return true;
	}

	/** La mitad, adultas. */
	private static int age(RandomSource random) {
		return Math.min(PlantBlock.ADULT, 1 + random.nextInt(4));
	}

	private static Support trunk(WorldGenLevel level, BlockPos pos) {
		for (Support support : Support.values()) {
			if (support.side() != null && level.getBlockState(pos.relative(support.side())).is(BlockTags.LOGS)) {
				return support;
			}
		}
		return Support.NONE;
	}

	/** Si habia una hierba de dos bloques, se quita entera. */
	private static boolean set(WorldGenLevel level, BlockPos pos, BlockState state) {
		var above = level.getBlockState(pos.above());
		if (above.is(level.getBlockState(pos).getBlock()) && above.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
			level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
		}
		for (Direction side : Direction.Plane.HORIZONTAL) {
			// La hierba de al lado la taparia.
			if (level.getBlockState(pos.relative(side)).is(Blocks.SHORT_GRASS)) {
				level.setBlock(pos.relative(side), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
			}
		}
		return level.setBlock(pos, state, Block.UPDATE_CLIENTS);
	}
}
