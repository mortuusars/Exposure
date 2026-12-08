package io.github.mortuusars.exposure.client.capture.action;

import io.github.mortuusars.exposure.client.viewfinder.ViewfinderInterface;
import io.github.mortuusars.exposure.client.viewfinder.camera.CameraViewfinderInterface;
import io.github.mortuusars.exposure.world.entity.viewfinder.CameraHolder;
import io.github.mortuusars.mortaar.client.Minecrft;
import net.minecraft.client.CameraType;

public class ForceRegularOrSelfieCameraTypeAction implements CaptureAction {
    protected final CameraHolder holder;
    protected CameraType cameraTypeBeforeCapture = CameraType.FIRST_PERSON;

    //TODO: replace with ForceCameraTypeAction, accept type from CaptureParameters
    public ForceRegularOrSelfieCameraTypeAction(CameraHolder holder) {
        this.holder = holder;
    }

    @Override
    public void beforeCapture() {
        cameraTypeBeforeCapture = Minecrft.options().getCameraType();
        if (cameraTypeBeforeCapture == CameraType.THIRD_PERSON_BACK
              || (cameraTypeBeforeCapture == CameraType.THIRD_PERSON_FRONT && !cameraInHandInSelfieMode())) {
            Minecrft.options().setCameraType(CameraType.FIRST_PERSON);
        }
    }

    protected boolean cameraInHandInSelfieMode() {
        return ViewfinderInterface.getCurrent() instanceof CameraViewfinderInterface viewfinder
            && viewfinder.getSelfie().isInSelfieMode();
    }

    @Override
    public void afterCapture() {
        Minecrft.options().setCameraType(cameraTypeBeforeCapture);
    }
}
