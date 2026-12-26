package io.github.mortuusars.exposure.world.inventory.slot;

import io.github.mortuusars.exposure.world.item.camera.CameraAttachment;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class CameraAttachmentSlot extends Slot {
    protected List<CameraAttachment<?>> types;
    protected final Player player;

    public CameraAttachmentSlot(Container container, int slot, int x, int y, List<CameraAttachment<?>> types, Player player) {
        super(container, slot, x, y);
        this.types = types;
        this.player = player;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return types.stream().anyMatch(type -> type.accepts(stack));
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        for (CameraAttachment<?> type : types) {
            if (type.accepts(stack)) {
                return type.maxCount().get();
            }
        }
        return super.getMaxStackSize(stack);
    }

    @Override
    public void setByPlayer(ItemStack newStack, ItemStack oldStack) {
        super.setByPlayer(newStack, oldStack);
        if (!ItemStack.matches(newStack, oldStack)) {
            if (newStack.isEmpty()) {
                for (CameraAttachment<?> type : types) {
                    if (type.accepts(oldStack)) {
                        type.playRemoveSoundSided(player);
                        return;
                    }
                }
                return;
            }

            for (CameraAttachment<?> type : types) {
                if (type.accepts(newStack)) {
                    type.playInsertSoundSided(player);
                    return;
                }
            }
        }
    }
}
