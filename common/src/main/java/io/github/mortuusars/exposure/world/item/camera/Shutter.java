package io.github.mortuusars.exposure.world.item.camera;

import com.mojang.logging.LogUtils;
import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.network.packet.clientbound.ClientboundShutterOpenedPacket;
import io.github.mortuusars.exposure.world.entity.stand.CameraStand;
import io.github.mortuusars.exposure.world.entity.viewfinder.CameraHolder;
import io.github.mortuusars.exposure.world.camera.component.ShutterSpeed;
import io.github.mortuusars.exposure.server.CameraInstance;
import io.github.mortuusars.exposure.server.CameraInstances;
import io.github.mortuusars.mortaar.network.Packets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public class Shutter {
    private static final Logger LOGGER = LogUtils.getLogger();

    public @Nullable CameraSound openSound = new CameraSound(
          Exposure.SoundEvents.CAMERA_SHUTTER_OPEN, Exposure.SoundEvents.CAMERA_SHUTTER_OPEN_MUFFLED);
    public @Nullable CameraSound closeSound = new CameraSound(
          Exposure.SoundEvents.CAMERA_SHUTTER_CLOSE, Exposure.SoundEvents.CAMERA_SHUTTER_CLOSE_MUFFLED);
    public @Nullable CameraSound filmAdvanceSound = new CameraSound(
          Exposure.SoundEvents.CAMERA_FILM_ADVANCE, Exposure.SoundEvents.CAMERA_FILM_ADVANCE_MUFFLED);
    public @Nullable CameraSound filmAdvanceLastSound = new CameraSound(
          Exposure.SoundEvents.CAMERA_FILM_ADVANCE_LAST, Exposure.SoundEvents.CAMERA_FILM_ADVANCE_LAST_MUFFLED);

    protected CameraItem camera;

    public Shutter(CameraItem camera) {
        this.camera = camera;
    }

    public ShutterState getState(ItemStack stack) {
        return stack.getOrDefault(Exposure.DataComponents.SHUTTER_STATE, ShutterState.CLOSED);
    }

    public void setState(ItemStack stack, ShutterState state) {
        stack.set(Exposure.DataComponents.SHUTTER_STATE, state.equals(ShutterState.CLOSED) ? null : state);
    }

    public boolean isOpen(ItemStack stack) {
        return getState(stack).isOpen();
    }

    protected boolean shouldClose(ItemStack stack, long gameTime) {
        ShutterState state = getState(stack);
        boolean projecting = CameraInstances.getOptional(stack).map(CameraInstance::isWaitingForProjection).orElse(false);
        return state.isOpen() && !projecting && gameTime >= state.getCloseTick();
    }

    // --

    /**
     * @return true if shutter state has changed.
     */
    public boolean tick(CameraHolder holder, ServerLevel level, ItemStack stack) {
        long gameTime = holder.asHolderEntity().level().getGameTime();
        if (shouldClose(stack, gameTime)) {
            ShutterState state = getState(stack);
            if (gameTime - state.getCloseTick() > 200) {
                // Silently set to closed if passed long ago, to not show effects (sound, etc.) confusingly.
                setState(stack, ShutterState.CLOSED);
            } else {
                close(holder, level, stack);
            }
            return true;
        }
        return false;
    }

    public void open(CameraHolder holder, ServerLevel level, ItemStack stack, ShutterSpeed shutterSpeed) {
        if (isOpen(stack)) {
            LOGGER.warn("Attempted to open the shutter when it's already open.");
            return;
        }

        setState(stack, ShutterState.open(level.getGameTime(), shutterSpeed));

        boolean muffled = camera.isMuffled(stack);

        if (!muffled) {
            holder.asHolderEntity().gameEvent(GameEvent.ITEM_INTERACT_FINISH);
        }

        if (openSound != null) {
            camera.playServerSound(holder.asHolderEntity(), stack, openSound, !muffled ? 1.5f : 1, 1f, 0.2f);
        }

        // Makes the shutter in viewfinder overlay appear properly
        Packets.sendToAllClients(new ClientboundShutterOpenedPacket(camera.getOrCreateId(stack)));
    }

    /**
     * Will not be executed when closing time should've been "long" ago.
     * When camera wasn't in inventory at the time of closing, for example.
     */
    public void close(CameraHolder holder, ServerLevel level, ItemStack stack) {
        if (!isOpen(stack)) {
            LOGGER.warn("Attempted to close the shutter when it's not open.");
            return;
        }

        setState(stack, ShutterState.CLOSED);

        boolean muffled = camera.isMuffled(stack);

        if (!muffled) {
            holder.asHolderEntity().gameEvent(GameEvent.ITEM_INTERACT_FINISH);
        }

        if (closeSound != null) {
            camera.playServerSound(holder.asHolderEntity(), stack, closeSound, !muffled ? 1.5f : 1, 1f, 0.2f);
        }

        putCameraOnCooldown(holder, level, stack);

        CameraAttachment.FILM.ifPresent(stack, (filmItem, filmStack) -> {
            if (filmAdvanceLastSound != null && filmItem.isFull(filmStack)) {
                camera.playServerSound(holder.asHolderEntity(), stack,
                      filmAdvanceLastSound, !muffled ? 1.5f : 1, 1, 0.1f);
            } else if (filmAdvanceSound != null) {
                float fullness = filmItem.getFullness(filmStack);
                String soundInstanceId = holder.asHolderEntity().getId() + camera.getOrCreateId(stack).uuid().toString();
                camera.playUniqueServerSound(soundInstanceId, holder.asHolderEntity(), stack,
                      filmAdvanceSound, !muffled ? 1.5f : 1, 0.9f + 0.2f * fullness, 0.1f);
            }
        });
    }

    protected void putCameraOnCooldown(CameraHolder holder, ServerLevel level, ItemStack stack) {
        int cooldown = CameraInstances.getOptional(stack)
              .map(CameraInstance::getDeferredCooldown)
              .orElse(CameraItem.BASE_COOLDOWN);

        if (cooldown > 0) {
            if (holder instanceof Player player) {
                player.getCooldowns().addCooldown(camera, cooldown);
            } else if (holder instanceof CameraStand stand) {
                stand.startCooldown(cooldown);
            }
        }
    }
}
