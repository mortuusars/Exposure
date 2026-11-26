package io.github.mortuusars.exposure.client.render;

import io.github.mortuusars.exposure.client.animation.Animation;
import io.github.mortuusars.exposure.client.viewfinder.ViewfinderInterface;
import io.github.mortuusars.mortaar.util.Easing;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class FovModifier {
    private static double lastFov = -1;
    private static @Nullable Animation restoringAnimation;

    private static double overrideFov = -1;

    public static boolean shouldOverride() {
        return overrideFov != -1
              || (ViewfinderInterface.getCurrent() instanceof ViewfinderInterface viewfinder && viewfinder.isLookingThrough());
    }

    /**
     * Sets fov value regardless of viewfinder or settings. Don't forget to cancel with {@link FovModifier#cancelOverride()}.
     */
    public static void setOverride(double fov) {
        overrideFov = fov;
    }

    public static void cancelOverride() {
        overrideFov = -1;
    }

    // --

    public static double modify(double originalValue) {
        if (overrideFov != -1) {
            return overrideFov;
        }

        @Nullable ViewfinderInterface viewfinder = ViewfinderInterface.getCurrent();
        if (viewfinder == null || !viewfinder.isLookingThrough()) {
            //TODO: test with stand and in hand
            return restoreToOriginal(originalValue);
        }

        restoringAnimation = null;
        lastFov = viewfinder.getZoom().getCurrentFov();
        return lastFov;
    }

    private static double restoreToOriginal(double originalValue) {
        if (lastFov == -1) {
            return originalValue;
        }

        if (restoringAnimation == null) {
            restoringAnimation = new Animation(300, Easing.OUT_EXPO);
        }

        double fov = Mth.lerp(restoringAnimation.getValue(), lastFov, originalValue);

        if (restoringAnimation.isFinished()) {
            restoringAnimation = null;
            lastFov = -1;
        }

        return fov;
    }
}
