package es.hinata.araceae.menu;

import es.hinata.araceae.item.SubstrateItem;
import es.hinata.araceae.plant.Ingredient;
import es.hinata.araceae.plant.Mix;
import es.hinata.araceae.registry.ModBlocks;
import es.hinata.araceae.registry.ModMenus;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** El cuenco de la mesa. No tiene huecos: las paladas salen del inventario, y con el cuenco lleno se remueve. */
public final class PottingMenu extends AbstractContainerMenu {
	/** Los botones: primero uno por ingrediente. */
	public static final int EMPTY_BOWL = Ingredient.values().length;
	public static final int STIR = EMPTY_BOWL + 1;
	/** Las vueltas que hacen falta, en cuartos. */
	public static final int STIRS = 24;
	public static final int BATCH = 4;
	private static final int STIRRED = Mix.SCOOPS;
	private static final int OWNED = STIRRED + 1;
	private static final int MADE = OWNED + Ingredient.values().length;
	private static final int COUNT = MADE + 1;

	private final ContainerData data = new SimpleContainerData(COUNT);
	private final Player player;
	private final @Nullable Level level;
	private final BlockPos pos;
	/** Lo echado, para devolverlo si no se termina. */
	private final List<ItemStack> bowl = new ArrayList<>();

	/** En el cliente. */
	public PottingMenu(int id, Inventory inventory) {
		this(id, inventory, null, BlockPos.ZERO);
	}

	public PottingMenu(int id, Inventory inventory, @Nullable Level level, BlockPos pos) {
		super(ModMenus.POTTING, id);
		this.player = inventory.player;
		this.level = level;
		this.pos = pos.immutable();
		this.count();
		this.addDataSlots(this.data);
	}

	private void count() {
		if (this.level == null) {
			return;
		}
		for (Ingredient each : Ingredient.values()) {
			int owned = 0;
			for (ItemStack stack : this.player.getInventory().getNonEquipmentItems()) {
				owned += each.matches(stack) ? stack.getCount() : 0;
			}
			this.data.set(OWNED + each.ordinal(), this.player.hasInfiniteMaterials() ? 999 : owned);
		}
	}

	@Override
	public void broadcastChanges() {
		this.count();
		super.broadcastChanges();
	}

	@Override
	public boolean clickMenuButton(Player player, int button) {
		if (this.level == null || button < 0 || button > STIR) {
			return false;
		}
		if (button == EMPTY_BOWL) {
			this.giveBack();
			this.play(SoundEvents.COMPOSTER_EMPTY, 1);
		} else if (button == STIR) {
			return this.stir();
		} else {
			return this.add(Ingredient.values()[button]);
		}
		return true;
	}

	private boolean add(Ingredient ingredient) {
		if (this.bowl.size() == Mix.SCOOPS) {
			return false;
		}
		var taken = ItemStack.EMPTY;
		if (!this.player.hasInfiniteMaterials()) {
			for (ItemStack stack : this.player.getInventory().getNonEquipmentItems()) {
				if (ingredient.matches(stack)) {
					taken = stack.split(1);
					break;
				}
			}
			if (taken.isEmpty()) {
				return false;
			}
			this.player.getInventory().setChanged();
		}
		this.data.set(this.bowl.size(), ingredient.ordinal() + 1);
		this.bowl.add(taken);
		this.play(SoundEvents.COMPOSTER_FILL, 0.8F + ingredient.ordinal() * 0.1F);
		return true;
	}

	private boolean stir() {
		if (this.bowl.size() < Mix.SCOOPS) {
			return false;
		}
		this.data.set(STIRRED, this.data.get(STIRRED) + 1);
		this.play(SoundEvents.COMPOSTER_FILL_SUCCESS, 1);
		if (this.data.get(STIRRED) == STIRS) {
			var made = SubstrateItem.of(Mix.of(this.scoops()), BATCH);
			this.clear();
			this.data.set(MADE, this.data.get(MADE) + 1);
			this.player.getInventory().placeItemBackInInventory(made, Prediction.SERVER_ONLY);
			this.play(SoundEvents.ITEM_PICKUP, 1);
		}
		return true;
	}

	private void clear() {
		this.bowl.clear();
		for (int i = 0; i <= STIRRED; i++) {
			this.data.set(i, 0);
		}
	}

	private void giveBack() {
		for (ItemStack stack : this.bowl) {
			if (!stack.isEmpty()) {
				this.player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY);
			}
		}
		this.clear();
	}

	private void play(net.minecraft.sounds.SoundEvent sound, float pitch) {
		this.level.playSound(null, this.pos, sound, SoundSource.BLOCKS, 0.8F, pitch);
	}

	/** Lo que hay en el cuenco, en el orden en que se echo. */
	public List<Ingredient> scoops() {
		List<Ingredient> scoops = new ArrayList<>();
		for (int i = 0; i < Mix.SCOOPS && this.data.get(i) > 0; i++) {
			scoops.add(Ingredient.values()[this.data.get(i) - 1]);
		}
		return scoops;
	}

	public int stirred() {
		return this.data.get(STIRRED);
	}

	public int owned(Ingredient ingredient) {
		return this.data.get(OWNED + ingredient.ordinal());
	}

	/** Las tandas hechas desde que se abrio. */
	public int made() {
		return this.data.get(MADE);
	}

	@Override
	public void removed(Player player) {
		super.removed(player);
		if (this.level == null) {
			return;
		}
		var left = this.bowl.toArray(ItemStack[]::new);
		this.clear();
		if (player.isAlive()) {
			// Si se esta desconectando, su inventario ya se ha guardado: esto lo tiene en cuenta y lo suelta en el suelo.
			this.clearContainer(player, new SimpleContainer(left));
		} else {
			for (ItemStack stack : left) {
				player.drop(stack, false, Prediction.SERVER_ONLY);
			}
		}
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slot) {
		return ItemStack.EMPTY;
	}

	@Override
	public boolean stillValid(Player player) {
		return this.level == null || stillValid(ContainerLevelAccess.create(this.level, this.pos), player, ModBlocks.POTTING_TABLE);
	}
}
