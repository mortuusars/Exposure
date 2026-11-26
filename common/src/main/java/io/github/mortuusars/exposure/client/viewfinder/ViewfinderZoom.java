package io.github.mortuusars.exposure.client.viewfinder;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.mortuusars.exposure.client.util.ZoomDirection;
import io.github.mortuusars.exposure.world.camera.component.FocalRange;
import io.github.mortuusars.mortaar.client.Minecrft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.Mth;

public class ViewfinderZoom extends ViewfinderComponent<ViewfinderInterface> {
    protected float step = 8f;
    protected float preciseModifier = 0.25f;

    protected FocalRange focalRange;
    protected double targetFov;
    protected double currentFov;

    public ViewfinderZoom(ViewfinderInterface viewfinderInterface, FocalRange focalRange, double zoom) {
        super(viewfinderInterface);
        this.focalRange = focalRange;
        this.targetFov = focalRange.fovFromZoom(zoom);
        this.currentFov = Minecrft.options().fov().get();
    }

    public float getStep() {
        return step;
    }

    public ViewfinderZoom setStep(float step) {
        this.step = step;
        return this;
    }

    public float getPreciseModifier() {
        return preciseModifier;
    }

    public ViewfinderZoom setPreciseModifier(float modifier) {
        this.preciseModifier = modifier;
        return this;
    }

    // --

    public FocalRange getFocalRange() {
        return focalRange;
    }

    public ViewfinderZoom setFocalRange(FocalRange range) {
        this.focalRange = range;
        this.targetFov = range.clampFov(targetFov);
        return this;
    }

    public double getFov() {
        return targetFov;
    }

    /**
     * Value that the FOV is currently at. This is for use in game rendering, etc.
     */
    public double getCurrentFov() {
        return currentFov;
    }

    /**
     * Zoom is the delta value between focal range's min and max.
     */
    public double getZoom() {
        return getFocalRange().zoomFromFov(getFov());
    }

    public double getFocalLength() {
        return getFocalRange().focalLengthFromZoom(getZoom());
    }

    // --

    @Override
    public void update(DeltaTracker deltaTracker) {
        currentFov = Mth.lerp(Mth.clamp(deltaTracker.getGameTimeDeltaTicks(), 0, 1), currentFov, targetFov);
    }

    public void zoom(ZoomDirection direction, boolean precise) {
        currentFov = getCurrentFov();

        double step = getStep() * (1f - Mth.clamp((focalRange.min() - currentFov) / focalRange.min(), 0.3f, 1f));
        double inertia = Math.abs(targetFov - currentFov) * 0.8f; // Faster zoom if mouse scrolled rapidly.
        double change = step + inertia;
        if (precise) {
            change *= getPreciseModifier();
        }

        double prevFov = targetFov;

        double fov = focalRange.clampFov(targetFov + (direction == ZoomDirection.IN ? -change : +change));

        if (!Mth.equal(prevFov, fov)) {
            targetFov = fov;
            onChanged();
        }
    }

    protected void onChanged() {

    }

    // --

    @Override
    public boolean keyPressed(int key, int scanCode, int action, int modifiers) {
        if (action == InputConstants.PRESS || action == InputConstants.REPEAT) {
            if (key == InputConstants.KEY_ADD || key == InputConstants.KEY_EQUALS) {
                zoom(ZoomDirection.IN, Screen.hasShiftDown());
                return true;
            }

            if (key == 333 /*KEY_SUBTRACT*/ || key == InputConstants.KEY_MINUS) {
                zoom(ZoomDirection.OUT, Screen.hasShiftDown());
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double amount) {
        zoom(amount > 0 ? ZoomDirection.IN : ZoomDirection.OUT, Screen.hasShiftDown());
        return true;
    }
}
