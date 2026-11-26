package io.github.mortuusars.exposure.client.viewfinder;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.mortuusars.exposure.integration.Mods;
import io.github.mortuusars.exposure.integration.shoulder_surfing.ShoulderSurfingCompat;
import io.github.mortuusars.mortaar.client.Minecrft;
import net.minecraft.client.CameraType;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

public class ViewfinderCameraHandler extends ViewfinderComponent<ViewfinderInterface> {
    protected final Predicate<CameraType> supportedTypes;

    protected @Nullable CameraType cameraTypeBeforeOpening;

    public ViewfinderCameraHandler(ViewfinderInterface viewfinderInterface, Predicate<CameraType> supportedTypes) {
        super(viewfinderInterface);
        this.supportedTypes = supportedTypes;
    }

    public boolean isSupportedCameraType(CameraType type) {
        return supportedTypes.test(type);
    }

    public void cycleCameraType() {
        CameraType current = Minecrft.options().getCameraType();

        for (CameraType type = current.cycle(); type != current; type = type.cycle()) {
            if (isSupportedCameraType(type)) {
                Minecrft.options().setCameraType(type);
                cameraTypeChanged(current, type);
                return;
            }
        }

        //TODO: custom sound event
        Minecrft.get().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.COMPARATOR_CLICK, 1.5f));
    }

    protected void cameraTypeChanged(CameraType previous, CameraType current) {
    }

    // --

    @Override
    public void open() {
        if (Mods.SHOULDER_SURFING.isLoaded()) {
            ShoulderSurfingCompat.onViewfinderOpen();
            return;
        }

        cameraTypeBeforeOpening = Minecrft.options().getCameraType();
        if (!isSupportedCameraType(cameraTypeBeforeOpening)) {
            for (CameraType type : CameraType.values()) {
                if (isSupportedCameraType(type)) {
                    Minecrft.options().setCameraType(type);
                    return;
                }
            }
            throw new IllegalStateException("At least one camera type should be supported!");
        }
    }

    @Override
    public void close() {
        if (Mods.SHOULDER_SURFING.isLoaded()) {
            ShoulderSurfingCompat.onViewfinderClose();
            return;
        }

        if (cameraTypeBeforeOpening != null) {
            Minecrft.options().setCameraType(cameraTypeBeforeOpening);
            cameraTypeBeforeOpening = null;
        }
    }

    // -- Input

    @Override
    public boolean keyPressed(int key, int scanCode, int action, int modifiers) {
        if (action == InputConstants.PRESS && Minecrft.options().keyTogglePerspective.matches(key, scanCode)) {
            cycleCameraType();
            return true;
        }

        return false;
    }
}
