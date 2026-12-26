package io.github.mortuusars.exposure.world.inventory;

import io.github.mortuusars.exposure.world.inventory.container.ItemAccess;
import io.github.mortuusars.exposure.world.inventory.slot.DisabledSlot;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public abstract class AbstractItemContainerMenu extends AbstractContainerMenu {
    private final Player player;
    private final ItemAccess itemAccess;
    private final Container itemContainer;

    protected int playerSlotsX = 8;
    protected int playerSlotsY = 96;

    protected AbstractItemContainerMenu(@Nullable MenuType<?> menuType, int containerId, Inventory playerInventory, ItemAccess itemAccess) {
        super(menuType, containerId);
        this.player = playerInventory.player;
        this.itemAccess = itemAccess;
        this.itemContainer = createItemContainer();
        init();
    }

    public Player getPlayer() {
        return player;
    }

    public ItemAccess getItemAccess() {
        return itemAccess;
    }

    public Container getItemContainer() {
        return Objects.requireNonNull(itemContainer, "Called too early. Container has not been created yet.");
    }

    // --

    protected void init() {
        addItemContainerSlots();
        addPlayerSlots(getPlayer().getInventory(), playerSlotsX, playerSlotsY);
    }

    protected abstract Container createItemContainer();

    protected abstract void addItemContainerSlots();

    protected void addPlayerSlots(Container inventory, int x, int y) {
        int usedSlot = getItemAccess().getInventorySlot().orElse(-1);

        // Hotbar
        for (int index = 0; index < 9; index++) {
            int slotX = x + index * 18;
            int slotY = y + 58;
            addSlot(index == usedSlot
                  ? new DisabledSlot(inventory, index, slotX, slotY)
                  : new Slot(inventory, index, slotX, slotY));
        }

        // Inventory
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                int index = (column + row * 9) + 9;
                int slotX = x + column * 18;
                int slotY = y + row * 18;
                addSlot(index == usedSlot
                      ? new DisabledSlot(inventory, index, slotX, slotY)
                      : new Slot(inventory, index, slotX, slotY));
            }
        }
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        Slot slot = slots.get(index);
        ItemStack clickedStack = slot.getItem();

        if (index < getItemContainer().getContainerSize()) {
            if (!moveItemStackTo(clickedStack, getItemContainer().getContainerSize(), slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (index < slots.size()) {
            if (!moveItemStackTo(clickedStack, 0, getItemContainer().getContainerSize(), false)) {
                return ItemStack.EMPTY;
            }
        }

        slot.setByPlayer(clickedStack);
        return ItemStack.EMPTY;
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (clickType == ClickType.SWAP
              && getItemAccess().getInventorySlot().isPresent()
              && getItemAccess().getInventorySlot().getAsInt() == button) {
            // Fixes item dupe by moving the used item to another slot with 1-9 keys.
            return;
        }
        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public boolean stillValid(Player player) {
        return getItemAccess().stillValid(player);
    }
}
