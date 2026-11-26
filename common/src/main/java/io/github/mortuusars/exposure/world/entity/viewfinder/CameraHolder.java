package io.github.mortuusars.exposure.world.entity.viewfinder;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Represents an entity that actually has the camera. Player or Camera Stand, for example.
 * Injected in {@link net.minecraft.world.entity.player.Player} and others in the future.<br>
 * Injected interfaces must have all methods as 'default'.
 */
public interface CameraHolder extends ViewfinderHolder {
    /**
     * Player that captures the image (renders it). If missing - photo will not be taken.
     */
    default @Nullable Player getPlayerExecutingExposure() {
        throw new IllegalStateException("This method must be implemented, " +
              "and should return a player that will render the image.");
    }

    /**
     * Used to trigger advancements and award stats.
     */
    default @Nullable Player getPlayerAwardedForExposure() {
        throw new IllegalStateException("This method must be implemented, " +
              "and should return a player that will receive advancements or stats for exposure (if applicable).");
    }

    /**
     * Entity that will be treated as an author of a photo.
     */
    default @NotNull Entity getExposureAuthor() {
        throw new IllegalStateException("This method must be implemented, " +
              "and should return an entity that will be treated as an author of a photo.");
    }
}
