package io.github.mortuusars.exposure.world.entity.viewfinder;

import io.github.mortuusars.exposure.network.packet.clientbound.ClientboundCameraViewfinderInHandOpenPacket;
import io.github.mortuusars.exposure.world.camera.CameraId;
import io.github.mortuusars.exposure.world.item.camera.CameraItem;
import io.github.mortuusars.mortaar.network.packet.Packet;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class CameraControlledViewfinderInHand extends ControlledViewfinderInHand {
    protected final CameraHolder cameraHolder;
    protected final CameraId cameraId;

    public CameraControlledViewfinderInHand(ViewfinderOperator operator, CameraHolder holder, InteractionHand hand, CameraId cameraId) {
        super(operator, holder, hand);
        cameraHolder = holder;
        this.cameraId = cameraId;
    }

    public CameraId getCameraId() {
        return cameraId;
    }

    @Override
    public CameraHolder getHolder() {
        return cameraHolder;
    }

    // --

    public void open() {
        ItemStack item = getItem();
        if (item.getItem() instanceof CameraItem camera) {
            camera.openViewfinder(operator.asOperatorEntity(), (Entity) holder, item);
        }
    }

    public void close() {
        ItemStack item = getItem();
        if (item.getItem() instanceof CameraItem camera && camera.isViewfinderOpen(item) && getCameraId().matches(item)) {
            camera.closeViewfinder(getOperator().asOperatorEntity(), getHolder().asHolderEntity(), item);
        }

        InteractionHand oppositeHand = getHand() == InteractionHand.MAIN_HAND
                ? InteractionHand.OFF_HAND
                : InteractionHand.MAIN_HAND;
        ItemStack itemInHand = ((LivingEntity) getHolder()).getItemInHand(oppositeHand);
        if (itemInHand.getItem() instanceof CameraItem cameraItem && cameraItem.isViewfinderOpen(itemInHand) && getCameraId().matches(itemInHand)) {
            cameraItem.closeViewfinder(getOperator().asOperatorEntity(), getHolder().asHolderEntity(), itemInHand);
        }

        if (getHolder() instanceof Player player) {
            for (ItemStack stack : player.getInventory().items) {
                if (stack.getItem() instanceof CameraItem cameraItem && cameraItem.isViewfinderOpen(stack) && getCameraId().matches(stack)) {
                    cameraItem.closeViewfinder(player, player, stack);
                }
            }
        }
    }

    @Override
    public void activate(@Nullable Player player) {
        ItemStack item = getItem();
        if (item.getItem() instanceof CameraItem camera) {
            camera.release(getHolder(), item);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        ItemStack item = getItem();
        return item.getItem() instanceof CameraItem && cameraId.matches(item);
    }

    @Override
    public Packet createClientboundPacket() {
        return new ClientboundCameraViewfinderInHandOpenPacket(
              getOperator().asOperatorEntity().getId(),
              getHolder().asHolderEntity().getId(),
              getHand(),
              getCameraId());
    }
}
