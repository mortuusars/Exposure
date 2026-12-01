package io.github.mortuusars.exposure.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.mortuusars.exposure.client.viewfinder.ViewfinderInterface;

public class Mouse {
    private static final boolean[] heldMouseButtons = new boolean[12];

    public static boolean isMouseButtonHeld(int button) {
        return button >= 0 && button < heldMouseButtons.length && heldMouseButtons[button];
    }

    public static boolean buttonPressed(int button, int action, int modifiers) {
        if (button >= 0 && button < heldMouseButtons.length) {
            heldMouseButtons[button] = action == InputConstants.PRESS;
        }

        return ViewfinderInterface.getCurrent() instanceof ViewfinderInterface viewfinder
              && viewfinder.mouseClicked(button, action);
    }

    public static boolean scrolled(double amount) {
        return ViewfinderInterface.getCurrent() instanceof ViewfinderInterface viewfinder
              && viewfinder.mouseScrolled(amount);
    }

    public static double modifySensitivity(double original) {
        return ViewfinderInterface.getCurrent() instanceof ViewfinderInterface viewfinder
              ? viewfinder.modifyMouseSensitivity(original)
              : original;
    }

    public static boolean turnPlayer(double yRot, double xRot) {
        return ViewfinderInterface.getCurrent() instanceof ViewfinderInterface viewfinder
              && viewfinder.turnPlayer(yRot, xRot);
    }
}
