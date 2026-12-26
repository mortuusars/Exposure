package io.github.mortuusars.exposure.world.inventory;

import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.world.inventory.container.CameraAttachmentContainer;
import io.github.mortuusars.exposure.world.inventory.container.ItemAccess;
import io.github.mortuusars.exposure.world.inventory.slot.CameraAttachmentSlot;
import io.github.mortuusars.exposure.world.item.camera.CameraAttachment;
import io.github.mortuusars.exposure.world.item.camera.CameraItem;
import io.github.mortuusars.mortaar.util.supporter.Supporters;
import net.minecraft.util.Unit;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public abstract class CameraConfigurationMenu extends AbstractItemContainerMenu {
    public static final int SKIN_REGULAR_BUTTON_ID = 100;
    public static final int SKIN_GOLD_BUTTON_ID = 101;

    protected CameraConfigurationMenu(@Nullable MenuType<?> menuType, int containerId, Inventory playerInventory, ItemAccess itemAccess) {
        super(menuType, containerId, playerInventory, itemAccess);
        getItemAccess().getStack().set(Exposure.DataComponents.CAMERA_DISASSEMBLED, Unit.INSTANCE);
    }

    @Override
    protected void init() {
        playerSlotsY = 103;
        super.init();
    }

    protected List<List<CameraAttachment<?>>> getAttachmentSlotMap() {
        List<List<CameraAttachment<?>>> list = new ArrayList<>();
        list.add(List.of(CameraAttachment.FILM));
        list.add(List.of(CameraAttachment.MUFFLING, CameraAttachment.FLASH));
        list.add(List.of(CameraAttachment.LENS));
        list.add(List.of(CameraAttachment.FILTER));
        return list;
    }

    @Override
    protected Container createItemContainer() {
        return new CameraAttachmentContainer(getAttachmentSlotMap(), getItemAccess());
    }

    @Override
    protected void addItemContainerSlots() {
        addSlot(new CameraAttachmentSlot(getItemContainer(), 0, 13, 42, List.of(CameraAttachment.FILM), getPlayer()));
        addSlot(new CameraAttachmentSlot(getItemContainer(), 1, 147, 15, List.of(CameraAttachment.MUFFLING, CameraAttachment.FLASH), getPlayer()));
        addSlot(new CameraAttachmentSlot(getItemContainer(), 2, 147, 43, List.of(CameraAttachment.LENS), getPlayer()));
        addSlot(new CameraAttachmentSlot(getItemContainer(), 3, 147, 71, List.of(CameraAttachment.FILTER), getPlayer()));
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (Supporters.isEligibleForGoldenRewards(player.getUUID())) {
            if (id == SKIN_REGULAR_BUTTON_ID) {
                ItemStack stack = getItemAccess().getStack();
                if (stack.getItem() instanceof CameraItem camera) {
                    stack.set(Exposure.DataComponents.CAMERA_GOLD, false);
                }
                return true;
            } else if (id == SKIN_GOLD_BUTTON_ID) {
                ItemStack stack = getItemAccess().getStack();
                if (stack.getItem() instanceof CameraItem camera) {
                    stack.set(Exposure.DataComponents.CAMERA_GOLD, true);
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        getItemAccess().getStack().remove(Exposure.DataComponents.CAMERA_DISASSEMBLED);
    }
}
