package io.github.mortuusars.exposure.world.inventory;

import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.world.entity.stand.CameraStand;
import io.github.mortuusars.exposure.world.inventory.container.ItemAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.Nullable;

public class CameraConfigurationOnStandMenu extends CameraConfigurationMenu {
    protected CameraConfigurationOnStandMenu(@Nullable MenuType<?> menuType, int containerId, Inventory playerInventory, CameraStand stand) {
        super(menuType, containerId, playerInventory, new ItemAccess.OnStand(stand));
    }

    public CameraConfigurationOnStandMenu(int containerId, Inventory playerInventory, CameraStand stand) {
        this(Exposure.MenuTypes.CAMERA_CONFIGURATION_ON_STAND.get(), containerId, playerInventory, stand);
    }

    public static CameraConfigurationOnStandMenu fromNetwork(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buffer) {
        if (!(playerInventory.player.level().getEntity(buffer.readInt()) instanceof CameraStand stand)) {
            throw new IllegalStateException("Cannot open attachments on stand: Camera Stand entity does not exist on client.");
        }
        return new CameraConfigurationOnStandMenu(containerId, playerInventory, stand);
    }
}
