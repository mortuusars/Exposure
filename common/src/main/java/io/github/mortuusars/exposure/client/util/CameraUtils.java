package io.github.mortuusars.exposure.client.util;

import io.github.mortuusars.mortaar.client.Minecrft;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

public class CameraUtils {
    public static void setCameraEntity(@Nullable Entity entity) {
        if (Minecrft.get().cameraEntity == entity) {
            return;
        }

        // Not using Minecraft#setCameraEntity because it updates postEffect
        Minecrft.get().cameraEntity = entity;

        if (entity != null) {
            // Set eye height to final value to skip transition animation
            Minecrft.get().gameRenderer.getMainCamera().eyeHeight = entity.getEyeHeight();
            Minecrft.get().gameRenderer.getMainCamera().eyeHeightOld = entity.getEyeHeight();
            Minecrft.get().gameRenderer.getMainCamera().reset();
        }
    }

    public static void resetCameraEntity() {
        if (Minecrft.get().cameraEntity != Minecrft.playerOrThrow()) {
            setCameraEntity(Minecrft.playerOrThrow());
        }
    }
}