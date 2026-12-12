package io.github.mortuusars.exposure.client.viewfinder.camera;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.mortuusars.exposure.Config;
import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.client.input.Keyboard;
import io.github.mortuusars.exposure.client.viewfinder.ViewfinderComponent;
import io.github.mortuusars.exposure.world.item.camera.CameraItem;
import io.github.mortuusars.mortaar.client.Minecrft;
import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

public class ViewfinderSelfie extends ViewfinderComponent<CameraViewfinderInterface> {
    protected double rawXRot, rawYRot, xRot, yRot, currentXRot, currentYRot;

    public ViewfinderSelfie(CameraViewfinderInterface viewfinderInterface) {
        super(viewfinderInterface);
    }

    public float getMaxCameraDistance() {
        return getInterface().getCamera().getItem() instanceof CameraItem camera
              ? camera.getMaxSelfieCameraDistance(getInterface().getCamera())
              : Config.Server.MAX_SELFIE_CAMERA_DISTANCE.get().floatValue();
    }

    public double getCameraXRot() {
        return currentXRot;
    }

    public double getCameraYRot() {
        return currentYRot;
    }

    public double getMaxRotationXDegrees() {
        return 45.0;
    }

    public double getMaxRotationYDegrees() {
        return 45.0;
    }

    public double getRotationXStepDegrees() {
        return 5;
    }

    public double getRotationYStepDegrees() {
        return 5;
    }

    public boolean isInSelfieMode() {
        return Minecrft.options().getCameraType() == CameraType.THIRD_PERSON_FRONT;
    }

    public void updateSelfieMode() {
        boolean inSelfieMode = isInSelfieMode();
        ItemStack cameraStack = getInterface().getCamera();
        boolean cameraInSelfieMode = cameraStack.getItem() instanceof CameraItem camera
              && camera.isInSelfieMode(cameraStack);

        if (cameraInSelfieMode != inSelfieMode) {
            Exposure.CameraSettings.SELFIE_MODE.changeAndSend(getInterface().getViewfinder(), inSelfieMode);
            Exposure.CameraSettings.SELFIE_ROTATION_X.changeAndSend(getInterface().getViewfinder(), 0.0);
            Exposure.CameraSettings.SELFIE_ROTATION_Y.changeAndSend(getInterface().getViewfinder(), 0.0);
            xRot = 0;
            yRot = 0;
            rawXRot = 0;
            rawYRot = 0;
        }
    }

    public void rotateCamera(double yRot, double xRot, boolean precise) {
        double maxX = getMaxRotationXDegrees();
        double maxY = getMaxRotationYDegrees();
        this.rawXRot = Mth.clamp(this.rawXRot + xRot * 0.15, -maxX, maxX);
        this.rawYRot = Mth.clamp(this.rawYRot + yRot * 0.15, -maxY, maxY);

        double stepX = getRotationXStepDegrees() * (precise ? 0.25 : 1);
        double stepY = getRotationYStepDegrees() * (precise ? 0.25 : 1);
        double xr = ((int)this.rawXRot) - ((int)this.rawXRot) % stepX;
        double yr = ((int)this.rawYRot) - ((int)this.rawYRot) % stepY;

        if (xr != currentXRot) {
            this.currentXRot = getCameraXRot();
            this.xRot = xr;
            Exposure.CameraSettings.SELFIE_ROTATION_X.changeAndSend(getInterface().getViewfinder(), this.xRot);
        }

        if (yr != currentYRot) {
            this.currentYRot = getCameraYRot();
            this.yRot = yr;
            Exposure.CameraSettings.SELFIE_ROTATION_Y.changeAndSend(getInterface().getViewfinder(), this.yRot);
        }
    }

    public void toggleArmorVisibility() {
        //TODO: improve. Sound is not played if chest is not equipped. Maybe skip a setting if player does not have some aror.

        Config.Client.VIEWFINDER_ARMOR_VISIBILITY.set(Config.Client.VIEWFINDER_ARMOR_VISIBILITY.get().cycle());
        Minecrft.get().getSoundManager().play(SimpleSoundInstance.forUI(Exposure.SoundEvents.CAMERA_DIAL_CLICK.get(), 1f));

        switch (Config.Client.VIEWFINDER_ARMOR_VISIBILITY.get()) {
            case SHOW_ALL -> {
                ItemStack chestItem = Minecrft.playerOrThrow().getItemBySlot(EquipmentSlot.CHEST);
                if (chestItem.getItem() instanceof ArmorItem armor) {
                    Minecrft.get().getSoundManager().play(SimpleSoundInstance.forUI(armor.getEquipSound().value(), 1f, 0.75f));
                }
            }
            case HIDE_HELMET -> {
                ItemStack headItem = Minecrft.playerOrThrow().getItemBySlot(EquipmentSlot.HEAD);
                if (headItem.getItem() instanceof ArmorItem armor) {
                    Minecrft.get().getSoundManager().play(SimpleSoundInstance.forUI(armor.getEquipSound().value(), 1f, 0.75f));
                }
            }
            case HIDE_ALL -> {
                ItemStack chestItem = Minecrft.playerOrThrow().getItemBySlot(EquipmentSlot.CHEST);
                if (chestItem.getItem() instanceof ArmorItem armor) {
                    Minecrft.get().getSoundManager().play(SimpleSoundInstance.forUI(armor.getEquipSound().value(), 1f, 0.75f));
                }
            }
        }
    }

    // --


    @Override
    public void close() {
        Config.Client.SPEC.save(); // Save the armor visibility setting
    }

    @Override
    public void update(DeltaTracker deltaTracker) {
        updateSelfieMode();
        currentXRot = Mth.lerp(Mth.clamp(deltaTracker.getGameTimeDeltaTicks(), 0, 1), currentXRot, xRot);
        currentYRot = Mth.lerp(Mth.clamp(deltaTracker.getGameTimeDeltaTicks(), 0, 1), currentYRot, yRot);
    }

    // --

    @Override
    public boolean keyPressed(int key, int scanCode, int action, int modifiers) {
        if (action == InputConstants.PRESS
              && Keyboard.VIEWFINDER_TOGGLE_SELFIE_ARMOR_VISIBILITY.matches(key, scanCode)
              && isInSelfieMode()) {
            toggleArmorVisibility();
            return true;
        }
        return false;
    }

    @Override
    public boolean turnPlayer(double yRot, double xRot) {
//        ItemStack cameraStack = getInterface().getCamera();
//        boolean cameraInSelfieMode = cameraStack.getItem() instanceof CameraItem camera
//              && camera.isInSelfieMode(cameraStack);

        if (isInSelfieMode() && Minecrft.options().keySprint.isDown) {
            rotateCamera(yRot, xRot, false);
            return true;
        }

        return false;
    }
}
