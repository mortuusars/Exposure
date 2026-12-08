package io.github.mortuusars.exposure.client.viewfinder.camera;

import io.github.mortuusars.exposure.Config;
import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.client.viewfinder.*;
import io.github.mortuusars.exposure.world.camera.component.FocalRange;
import io.github.mortuusars.exposure.world.entity.viewfinder.ControlledViewfinder;
import io.github.mortuusars.exposure.world.entity.viewfinder.ControlledViewfinderOnStand;
import io.github.mortuusars.exposure.world.item.camera.CameraItem;
import io.github.mortuusars.exposure.world.item.camera.CameraSettings;
import io.github.mortuusars.mortaar.client.Minecrft;
import net.minecraft.client.CameraType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class CameraViewfinderInterface extends ViewfinderInterface {
    public static final String MAIN_FONT_COLOR = "viewfinder.camera.font.main";
    public static final String EDGE_FONT_COLOR = "viewfinder.camera.font.edge";
    public static final String EDGE_FOCUSED_FONT_COLOR = "viewfinder.camera.font.edge_focused";

    protected @Nullable ViewfinderSelfie selfie;
    protected @Nullable ViewfinderCameraFilterPostEffects postEffects;

    public CameraViewfinderInterface(ControlledViewfinder viewfinder) {
        super(viewfinder);
    }

    public ItemStack getCamera() {
        return getViewfinder().getItem();
    }

    public @NotNull ViewfinderSelfie getSelfie() {
        return Objects.requireNonNull(selfie);
    }

    @Override
    public @NotNull CameraViewfinderOverlay getOverlay() {
        return ((CameraViewfinderOverlay) super.getOverlay());
    }

    // --

    @Override
    protected void createComponents() {
        super.createComponents();
        this.selfie = addComponent(createSelfie());
    }

    // --

    @Override
    protected ViewfinderCameraHandler createCameraHandler() {
        return new ViewfinderCameraHandler(this, type -> {
            if (getViewfinder() instanceof ControlledViewfinderOnStand) {
                return type == CameraType.FIRST_PERSON;
            }
            return type == CameraType.FIRST_PERSON || type == CameraType.THIRD_PERSON_FRONT;
        });
    }

    @Override
    protected ViewfinderOverlay createOverlay() {
        return new CameraViewfinderOverlay(this, Exposure.resource("textures/gui/viewfinder/viewfinder.png"));
    }

    @Override
    protected ViewfinderZoom createZoom() {
        FocalRange focalRange = getCamera().getItem() instanceof CameraItem cameraItem
              ? cameraItem.getFocalRange(Minecrft.registryAccess(), getCamera())
              : FocalRange.getDefault();

        return new ViewfinderZoom(this, focalRange, CameraSettings.ZOOM.getOrDefault(getCamera())) {
            @Override
            protected void onChanged() {
                CameraSettings.ZOOM.setAndSync(getViewfinder(), (float) getZoom());
            }
        };
    }

    @Override
    protected ViewfinderPostEffects createPostEffects() {
        return new ViewfinderCameraFilterPostEffects(this);
    }

    protected ViewfinderSelfie createSelfie() {
        return new ViewfinderSelfie(this);
    }

    @Override
    public void openControlsScreen() {
        Minecrft.get().setScreen(new CameraViewfinderControlsScreen(this));
    }

    // --

    @Override
    public boolean canAttack() {
        return super.canAttack() &&
              // This is to not cause an error, since we check the server config.
              // TODO: Should move this check somewhere else.
              Config.Server.SPEC.isLoaded() && Config.Server.CAMERA_VIEWFINDER_ATTACK.get();
    }

    @Override
    public float modifyMaxCameraDistance(float distance) {
        return getCamera().getItem() instanceof CameraItem camera
              ? Math.min(distance, camera.getSelfieCameraDistance(getCamera()))
              : distance;
    }

    public float getYPositionOffset() {
        if (getViewfinder() instanceof ControlledViewfinderOnStand) {
            return 0;
        }
        return getCamera().getItem() instanceof CameraItem camera
              ? camera.getYPositionOffset(getCamera())
              : 0;
    }

    @Override
    public void close() {
        super.close();
//        // Saves the armor visibility setting
        //TODO: fix
//        Config.Client.SPEC.save();
    }
}
