package es.hinata.araceae.menu;

import es.hinata.araceae.plant.Condition;
import es.hinata.araceae.plant.Health;
import es.hinata.araceae.plant.Mix;
import es.hinata.araceae.plant.PlantBlock;
import es.hinata.araceae.plant.PlantBlockEntity;
import es.hinata.araceae.plant.PotBlockEntity;
import es.hinata.araceae.plant.Soil;
import es.hinata.araceae.plant.VariegatedPlantBlock;
import es.hinata.araceae.plant.Variety;
import es.hinata.araceae.registry.ModBlocks;
import es.hinata.araceae.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** Lectura de una planta. No tiene huecos: solo numeros, que se vuelven a medir mientras esta abierta. */
public final class MeterMenu extends AbstractContainerMenu {
	private static final int VARIETY = 0;
	private static final int VARIEGATION = 1;
	private static final int AGE = 2;
	private static final int TENDED = 3;
	private static final int WATER = 4;
	private static final int VIGOR = 5;
	private static final int LIGHT = 6;
	private static final int HUMID = 7;
	private static final int OPEN_SKY = 8;
	private static final int FREEZING = 9;
	private static final int CONDITION = 10;
	/** La mezcla de su maceta, o -1. Va en dos numeros porque no cabe en uno. */
	private static final int MIX = 11;
	private static final int MIX_HIGH = 12;
	private static final int FIT = 13;
	private static final int WEAR = 14;
	private static final int COUNT = 15;
	private static final int HALF = 1 << 12;
	/** Ticks entre medidas. */
	private static final int INTERVAL = 10;

	private final ContainerData data = new SimpleContainerData(COUNT);
	private final @Nullable ServerLevel level;
	private final BlockPos pos;
	private int ticks;

	/** En el cliente. */
	public MeterMenu(int id, Inventory inventory) {
		this(id, null, BlockPos.ZERO);
	}

	public MeterMenu(int id, @Nullable ServerLevel level, BlockPos pos) {
		super(ModMenus.METER, id);
		this.level = level;
		this.pos = pos.immutable();
		this.measure();
		this.addDataSlots(this.data);
	}

	private void measure() {
		if (this.level == null || !(this.level.getBlockState(this.pos).getBlock() instanceof PlantBlock block)) {
			return;
		}
		BlockState state = this.level.getBlockState(this.pos);
		this.data.set(VARIETY, block.variety().ordinal());
		this.data.set(VARIEGATION, state.getValueOrElse(VariegatedPlantBlock.VARIEGATION, 1));
		this.data.set(AGE, state.getValue(PlantBlock.AGE));
		if (this.level.getBlockEntity(block.base(this.level, this.pos)) instanceof PlantBlockEntity plant) {
			this.data.set(TENDED, plant.care().tended() ? 1 : 0);
			this.data.set(WATER, plant.care().water());
			this.data.set(VIGOR, plant.care().vigor());
		}
		BlockPos base = block.base(this.level, this.pos);
		var pot = this.level.getBlockEntity(base.below()) instanceof PotBlockEntity found && found.mix() != null ? found : null;
		this.data.set(MIX, pot == null ? -1 : pot.mix().code() % HALF);
		this.data.set(MIX_HIGH, pot == null ? 0 : pot.mix().code() / HALF);
		this.data.set(WEAR, pot == null ? 0 : pot.wear());
		this.data.set(FIT, block.fit(this.level, base).ordinal());
		this.data.set(LIGHT, this.level.getRawBrightness(this.pos, 0));
		this.data.set(HUMID, Health.humid(this.level, this.pos) ? 1 : 0);
		this.data.set(OPEN_SKY, this.level.canSeeSky(this.pos) ? 1 : 0);
		this.data.set(FREEZING, Health.freezing(this.level, this.pos) ? 1 : 0);
		this.data.set(CONDITION, block.condition(state, this.level, this.pos).ordinal());
	}

	@Override
	public void broadcastChanges() {
		if (++this.ticks % INTERVAL == 0) {
			this.measure();
		}
		super.broadcastChanges();
	}

	public Variety variety() {
		return Variety.values()[this.data.get(VARIETY)];
	}

	/** El esqueje de esta planta, para dibujarla y decir su nombre. */
	public ItemStack icon() {
		var block = ModBlocks.PLANTS.get(this.variety());
		return block.cutting(block.defaultBlockState().trySetValue(VariegatedPlantBlock.VARIEGATION, this.data.get(VARIEGATION)));
	}

	public int age() {
		return this.data.get(AGE);
	}

	/** Falso si es silvestre, que ni bebe ni enferma. */
	public boolean tended() {
		return this.data.get(TENDED) == 1;
	}

	public int water() {
		return this.data.get(WATER);
	}

	public int vigor() {
		return this.data.get(VIGOR);
	}

	public int light() {
		return this.data.get(LIGHT);
	}

	public boolean humid() {
		return this.data.get(HUMID) == 1;
	}

	public boolean openSky() {
		return this.data.get(OPEN_SKY) == 1;
	}

	public boolean freezing() {
		return this.data.get(FREEZING) == 1;
	}

	/** Null si esta en el suelo o en una maceta de las de antes. */
	public @Nullable Mix mix() {
		return this.data.get(MIX) < 0 ? null : new Mix(this.data.get(MIX_HIGH) * HALF + this.data.get(MIX));
	}

	public int wear() {
		return this.data.get(WEAR);
	}

	public Soil.Fit fit() {
		return Soil.Fit.values()[this.data.get(FIT)];
	}

	public Condition condition() {
		return Condition.values()[this.data.get(CONDITION)];
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slot) {
		return ItemStack.EMPTY;
	}

	@Override
	public boolean stillValid(Player player) {
		return this.level == null || this.level.getBlockState(this.pos).getBlock() instanceof PlantBlock block
				&& stillValid(ContainerLevelAccess.create(this.level, this.pos), player, block);
	}
}
