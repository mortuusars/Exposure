package io.github.mortuusars.exposure.world.inventory.container;

import io.github.mortuusars.exposure.world.entity.stand.CameraStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.OptionalInt;

public interface ItemAccess {
    ItemStack getStack();

    boolean stillValid(Player player);

    OptionalInt getInventorySlot();

    class Direct implements ItemAccess {
        protected ItemStack stack;

        public Direct(ItemStack stack) {
            this.stack = stack;
        }

        @Override
        public ItemStack getStack() {
            return stack;
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public OptionalInt getInventorySlot() {
            return OptionalInt.empty();
        }
    }

    class InInventory implements ItemAccess {
        protected Inventory inventory;
        protected int slot;

        protected ItemStack reference;

        public InInventory(Inventory inventory, int slot) {
            this.inventory = inventory;
            this.slot = slot;
            this.reference = getStack();
        }

        @Override
        public ItemStack getStack() {
            return inventory.getItem(slot);
        }

        @Override
        public OptionalInt getInventorySlot() {
            return OptionalInt.of(slot);
        }

        @Override
        public boolean stillValid(Player player) {
            // Only if it's exact same stack. Could be undesired for some implementations.
            return getStack() == reference;
        }
    }

    class OnStand implements ItemAccess {
        //TODO: use common class instead of specifically CameraStand
        protected CameraStand stand;

        public OnStand(CameraStand stand) {
            this.stand = stand;
        }

        @Override
        public ItemStack getStack() {
            return stand.getItem();
        }

        @Override
        public OptionalInt getInventorySlot() {
            return OptionalInt.empty();
        }

        @Override
        public boolean stillValid(Player player) {
            return stand.stillValid(player);
        }
    }
}
