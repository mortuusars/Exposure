package io.github.mortuusars.exposure.world.inventory;

import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.world.inventory.container.ItemAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.Nullable;

public class CameraConfigurationInInventoryMenu extends CameraConfigurationMenu {
    protected CameraConfigurationInInventoryMenu(@Nullable MenuType<?> menuType, int containerId, Inventory playerInventory, int cameraSlotIndex) {
        super(menuType, containerId, playerInventory, new ItemAccess.InInventory(playerInventory, cameraSlotIndex));
    }

    public CameraConfigurationInInventoryMenu(int containerId, Inventory playerInventory, int cameraSlotIndex) {
        this(Exposure.MenuTypes.CAMERA_CONFIGURATION_IN_INVENTORY.get(), containerId, playerInventory, cameraSlotIndex);
    }

    public static CameraConfigurationInInventoryMenu fromNetwork(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buffer) {
        return new CameraConfigurationInInventoryMenu(containerId, playerInventory, buffer.readInt());
    }
}
