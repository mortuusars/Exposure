package io.github.mortuusars.exposure.mixin.viewfinder;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.mortuusars.exposure.client.viewfinder.ViewfinderInterface;
import io.github.mortuusars.exposure.client.viewfinder.camera.CameraViewfinderInterface;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void move(float zoom, float dy, float dx);
    @Shadow
    protected abstract void setRotation(float yRot, float xRot);
    @Shadow
    private float xRot;
    @Shadow
    private float yRot;

    @ModifyReturnValue(method = "getMaxZoom", at = @At(value = "RETURN"))
    private float getMaxZoom(float original) {
        return ViewfinderInterface.getCurrent() instanceof ViewfinderInterface viewfinder
              ? viewfinder.modifyMaxCameraDistance(original)
              : original;
    }

    @Inject(method = "setup", at = @At(value = "RETURN"))
    private void onSetup(BlockGetter level, Entity entity, boolean detached, boolean thirdPersonReverse, float partialTick, CallbackInfo ci) {
        if (ViewfinderInterface.getCurrent() instanceof CameraViewfinderInterface viewfinder
              && viewfinder.isLookingThrough()) {
            if (detached && thirdPersonReverse) {
                setRotation((float) (yRot + viewfinder.getSelfie().getCameraYRot()),
                        (float) (xRot + viewfinder.getSelfie().getCameraXRot()));
            }

            if (!detached) {
                float yOffset = viewfinder.getYPositionOffset();
                move(0, yOffset, 0);
            }
        }
    }
}