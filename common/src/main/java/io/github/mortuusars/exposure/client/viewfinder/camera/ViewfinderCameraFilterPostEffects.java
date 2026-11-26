package io.github.mortuusars.exposure.client.viewfinder.camera;

import io.github.mortuusars.exposure.client.viewfinder.ViewfinderPostEffects;
import io.github.mortuusars.exposure.world.item.camera.CameraItem;
import io.github.mortuusars.mortaar.client.Minecrft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class ViewfinderCameraFilterPostEffects extends ViewfinderPostEffects {
    protected CameraViewfinderInterface viewfinderInterface;

    protected @Nullable ResourceLocation lastFilterEffect;

    public ViewfinderCameraFilterPostEffects(CameraViewfinderInterface viewfinderInterface) {
        super(viewfinderInterface);
        this.viewfinderInterface = viewfinderInterface;
    }

    @Override
    public CameraViewfinderInterface getInterface() {
        return viewfinderInterface;
    }

    // --

    @Override
    public void renderTick() {
        // Updating the effect before it's being processed so it applies on the same frame
        if (getInterface().isLookingThrough()) {
            ItemStack cameraStack = getInterface().getCamera();

            Optional<ResourceLocation> filterEffect = cameraStack.getItem() instanceof CameraItem camera
                  ? camera.getFilterLocation(Minecrft.registryAccess(), cameraStack)
                  : Optional.empty();

            filterEffect.ifPresentOrElse(
                  location -> {
                      if (lastFilterEffect != null && location != lastFilterEffect) {
                          remove(lastFilterEffect);
                      }
                      apply(location);
                      lastFilterEffect = location;
                  },
                  () -> {
                      if (lastFilterEffect != null) {
                          remove(lastFilterEffect);
                      }
                  });
        }

        super.renderTick();
    }
}
