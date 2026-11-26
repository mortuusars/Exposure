package io.github.mortuusars.exposure.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.mortuusars.exposure.client.viewfinder.ViewfinderInterface;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import java.util.function.Function;

public class Keyboard {
    private static final KeyMapping OPEN_CAMERA_CONTROLS_KEY = new KeyMapping(
          "key.exposure.camera_controls", InputConstants.UNKNOWN.getValue(), "category.exposure");

    public static final KeyMapping VIEWFINDER_TOGGLE_SELFIE_ARMOR_VISIBILITY = new KeyMapping(
          "key.exposure.toggle_selfie_armor_visibility", InputConstants.KEY_H, "category.exposure");

    public static void registerKeymappings(Function<KeyMapping, KeyMapping> registerFunction) {
        registerFunction.apply(OPEN_CAMERA_CONTROLS_KEY);
        registerFunction.apply(VIEWFINDER_TOGGLE_SELFIE_ARMOR_VISIBILITY);
    }

    public static KeyMapping getCameraControlsKeyMapping() {
        return OPEN_CAMERA_CONTROLS_KEY.isUnbound()
              ? Minecraft.getInstance().options.keyShift
              : OPEN_CAMERA_CONTROLS_KEY;
    }

    public static boolean handleKeyPress(long windowId, int key, int scanCode, int action, int modifiers) {
        return ViewfinderInterface.getCurrent() instanceof ViewfinderInterface viewfinder
              && viewfinder.keyPressed(key, scanCode, action, modifiers);
    }
}
