package es.hinata.araceae.plant;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import es.hinata.araceae.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jspecify.annotations.Nullable;

/** Una planta entera en la mano, con sus hojas y sus cuidados: con su maceta, o solo con las raices. */
public record Planted(Optional<Block> pot, Optional<Mix> mix, List<Piece> pieces) {
	/** Un tramo; los demas, menos en las trepadoras, tienen solo uno. */
	public record Piece(BlockState state, CompoundTag data) {
		private static final Codec<Piece> CODEC = RecordCodecBuilder.create(each -> each.group(
				BlockState.CODEC.fieldOf("state").forGetter(Piece::state), CompoundTag.CODEC.fieldOf("data").forGetter(Piece::data)).apply(each, Piece::new));
	}

	public static final Codec<Planted> CODEC = RecordCodecBuilder.create(each -> each.group(
			BuiltInRegistries.BLOCK.byNameCodec().optionalFieldOf("pot").forGetter(Planted::pot), Mix.CODEC.optionalFieldOf("mix").forGetter(Planted::mix),
			Piece.CODEC.listOf().fieldOf("pieces").forGetter(Planted::pieces)).apply(each, Planted::new));

	/** El que le hayan puesto, o null. */
	public @Nullable Component name() {
		return this.pieces.isEmpty() ? null : this.pieces.getFirst().data().read("name", ComponentSerialization.CODEC).orElse(null);
	}

	public PlantBlock plant() {
		return !this.pieces.isEmpty() && this.pieces.getFirst().state().getBlock() instanceof PlantBlock plant ? plant : ModBlocks.PLANTS.get(Variety.MONSTERA_DELICIOSA);
	}

	/** Saca la planta de esa base sin que suelte nada, y la maceta si va con ella. */
	public static Planted lift(ServerLevel level, BlockPos base, boolean withPot) {
		var block = (PlantBlock) level.getBlockState(base).getBlock();
		List<Piece> pieces = new ArrayList<>();
		BlockPos top = block.top(level, base);
		for (BlockPos pos = base; pos.getY() <= top.getY(); pos = pos.above()) {
			var entity = level.getBlockEntity(pos);
			if (entity instanceof PlantBlockEntity plant) {
				// Las que salian de la posicion se apuntan, o en otro sitio serian otras.
				plant.setLeaves(block.leaves(level.getBlockState(pos), level, pos));
			}
			pieces.add(new Piece(level.getBlockState(pos), entity == null ? new CompoundTag() : entity.saveCustomOnly(level.registryAccess())));
		}
		// De arriba abajo, para que ninguno se caiga antes de tiempo.
		for (BlockPos pos = top; pos.getY() >= base.getY(); pos = pos.below()) {
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
		}
		BlockPos below = base.below();
		var pot = level.getBlockState(below).getBlock();
		if (!withPot || !(pot instanceof PotBlock)) {
			play(level, base);
			return new Planted(Optional.empty(), Optional.empty(), pieces);
		}
		var soil = level.getBlockEntity(below) instanceof PotBlockEntity found ? found : null;
		var planted = new Planted(Optional.of(pot), Optional.ofNullable(soil == null ? null : soil.mix()), pieces);
		level.setBlock(below, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
		play(level, base);
		return planted;
	}

	/** Lo que impide ponerla ahi, como final de message.araceae, o null si cabe. pos es donde va lo de mas abajo. */
	public @Nullable String obstacle(ServerLevel level, BlockPos pos) {
		if (this.pieces.isEmpty()) {
			return "no_room";
		}
		BlockPos base = this.pot.isPresent() ? pos.above() : pos;
		for (BlockPos each = pos; each.getY() < base.getY() + this.pieces.size(); each = each.above()) {
			if (!level.isInWorldBounds(each) || !level.getBlockState(each).canBeReplaced()) {
				return "no_room";
			}
		}
		var first = this.pieces.getFirst().state();
		var pot = this.pot.isPresent() ? this.pot.get() : level.getBlockState(base.below()).getBlock();
		// Como cualquier bloque, la maceta no se pone encima de nadie.
		if (this.pot.isPresent() && !level.isUnobstructed(this.pot.get().defaultBlockState(), pos, CollisionContext.empty())) {
			return "no_room";
		}
		// Encima de otra trepadora igual aguantaria, pero pasaria a ser un tramo suyo y perderia su nombre y sus cuidados.
		if (this.pot.isEmpty() && (pot instanceof PlantBlock || !first.canSurvive(level, base))) {
			return pot instanceof PotBlock ? "needs_substrate" : "needs_soil";
		}
		if (pot instanceof PotBlock found && (first.getValue(PlantBlock.AGE) > found.maxAge() || this.pieces.size() > 1 && found.small())) {
			return "pot_too_small";
		}
		for (int i = 1; i < this.pieces.size(); i++) {
			if (Support.find(level, base.above(i), Support.NONE) == Support.NONE) {
				return "needs_support";
			}
		}
		return null;
	}

	/** Antes hay que mirar obstacle. */
	public void place(ServerLevel level, BlockPos pos) {
		BlockPos base = pos;
		if (this.pot.isPresent()) {
			level.setBlock(pos, this.pot.get().defaultBlockState(), Block.UPDATE_ALL);
			PotBlock.fill(level, pos, this.mix.orElse(null));
			base = pos.above();
		}
		for (int i = 0; i < this.pieces.size(); i++) {
			var piece = this.pieces.get(i);
			BlockPos at = base.above(i);
			var block = (PlantBlock) piece.state().getBlock();
			var state = block.adapt(piece.state(), level, at);
			level.setBlock(at, state, Block.UPDATE_ALL);
			if (level.getBlockEntity(at) instanceof PlantBlockEntity plant) {
				plant.loadCustomOnly(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), piece.data()));
				plant.setChanged();
				level.sendBlockUpdated(at, state, state, Block.UPDATE_CLIENTS);
			}
		}
		play(level, base);
	}

	private static void play(ServerLevel level, BlockPos pos) {
		level.playSound(null, pos, SoundEvents.CROP_PLANTED.value(), SoundSource.BLOCKS, 1, 0.9F + level.getRandom().nextFloat() * 0.2F);
	}
}
