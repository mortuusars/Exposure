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


//        if (NewViewfinder.getCurrent() instanceof NewViewfinder viewfinder
//              && viewfinder.getReference() instanceof ViewfinderReferenceOnStand viewfinderOnStand) {
//            viewfinderOnStand.getStand().turn(yRot, xRot);
//            Packets.sendToServer(new ServerboundStandTurnPacket(viewfinderOnStand.getStand().getId(), yRot, xRot));
//            return true; // Prevent player turning
//        }
//
//        return false;

//        if (Minecrft.get().player != null
//              && Minecrft.get().player.getExposureViewfinder() instanceof ActiveViewfinderOnStand viewfinder) {
//            viewfinder.getStand().turn(yRot, xRot);
//            Packets.sendToServer(new ServerboundStandTurnPacket(viewfinder.getStand().getId(), yRot, xRot));
//            return true; // Prevent player turning
//        }

//        if (ActiveViewfinderClient.viewfinder() != null) {
//            return false;
//        }

//        if (CameraClient.viewfinder() != null
//              && CameraClient.viewfinder().isLookingThrough()
//              && CameraClient.viewfinder().selfie().turn(yRot, xRot)) {
//            return true; // Prevent player turning
//        }
//
//        if (controlledStand instanceof ViewfinderStand stand) {
//            controlledStand.turn(yRot, xRot);
//            Packets.sendToServer(new ServerboundStandTurnPacket(controlledStand.getId(), yRot, xRot));
//            return true; // Prevent player turning
//        }

//        if (controlledStand instanceof CameraStand cameraStand) {
//            if (cameraStand.isRemoved() || cameraStand.getOperatorId() != Minecrft.playerOrThrow().getId()) {
//                setControlledStand(null);
//                return false; // Allow turn
//            }
//
//            controlledStand.turn(yRot, xRot);
//            Packets.sendToServer(new ServerboundCameraStandTurnPacket(controlledStand.getId(), yRot, xRot));
//            return true; // Prevent player turning
//        }
//
//        if (controlledStand instanceof SpyglassStand spyglassStand) {
////            if (!Minecrft.options().keyUse.isDown()) {
////                setControlledStand(null);
////                CameraClient.resetCameraEntity();
////                return false; // Allow turn
////            }
//
//            controlledStand.turn(yRot, xRot);
//            Packets.sendToServer(new ServerboundStandTurnPacket(controlledStand.getId(), yRot, xRot));
//            return true; // Prevent player turning
//        }


//        if (controlledStand != null) {
//            if (controlledStand.isRemoved()) {
//                setControlledStand(null);
//                return false; // Allow turn
//            }
//
//            if (controlledStand.getCamera().getItem() instanceof CameraItem cameraItem) {
//                if (controlledStand.getOperatorId() != Minecrft.playerOrThrow().getId()) {
//                    setControlledStand(null);
//                    return false; // Allow turn
//                }
//            }
//
//            if (controlledStand.getCamera().is(Items.SPYGLASS)) {
//                if (!Minecrft.options().keyUse.isDown()) {
//                    setControlledStand(null);
//                    CameraClient.resetCameraEntity();
//                    return false; // Allow turn
//                }
//            }
//
////            if (!(controlledStand.getItem().getItem() instanceof CameraItem)) {
////                yRot *= -1;
//////                xRot *= -1;
////            }
//
//            controlledStand.turn(yRot, xRot);
//            Packets.sendToServer(new ServerboundCameraStandTurnPacket(controlledStand.getId(), yRot, xRot));
//            return true; // Prevent player turning
//        }

//        if (Minecrft.playerOrThrow().getActiveExposureCamera() instanceof CameraOnStand cameraOnStand) {
//            CameraStandEntity stand = cameraOnStand.getStand();
//            stand.turn(yRot, xRot);
//            Packets.sendToServer(new ServerboundCameraStandTurnPacket(stand.getId(), yRot, xRot));
//            return true;
//        }
    }
}
