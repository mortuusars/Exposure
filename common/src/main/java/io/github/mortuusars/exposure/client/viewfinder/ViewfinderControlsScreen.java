package io.github.mortuusars.exposure.client.viewfinder;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.mortuusars.exposure.Config;
import io.github.mortuusars.exposure.client.input.Keyboard;
import io.github.mortuusars.exposure.client.input.Mouse;
import io.github.mortuusars.exposure.client.util.ZoomDirection;
import io.github.mortuusars.exposure.network.packet.serverbound.ServerboundViewfinderActivatePacket;
import io.github.mortuusars.mortaar.client.Minecrft;
import io.github.mortuusars.mortaar.network.Packets;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public abstract class ViewfinderControlsScreen<T extends ViewfinderInterface> extends Screen {
    protected final T viewfinder;

    protected int quickToggleTime = 7;
    protected int leftPos;
    protected int topPos;

    public ViewfinderControlsScreen(T viewfinder) {
        super(CommonComponents.EMPTY);
        this.viewfinder = viewfinder;
    }

    public T getInterface() {
        return viewfinder;
    }

    // --

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        refreshMovementKeys();
        Minecraft.getInstance().handleKeybinds();
        if (quickToggleTime > 0) {
            quickToggleTime--;
        }
    }

    @Override
    protected void init() {
        super.init();
        refreshMovementKeys();

        leftPos = (width - 256) / 2;
        topPos = getInterface().getOverlay().getOpening().getY() + getInterface().getOverlay().getOpening().getHeight() - 256;
    }

    /**
     * When screen is opened - all keys are released. If we do not refresh them - player would stop moving (if they had).
     */
    protected void refreshMovementKeys() {
        Consumer<KeyMapping> update = keyMapping -> {
            if (keyMapping.key.getType() == InputConstants.Type.MOUSE) {
                keyMapping.setDown(Mouse.isMouseButtonHeld(keyMapping.key.getValue()));
            } else {
                long windowId = Minecraft.getInstance().getWindow().getWindow();
                keyMapping.setDown(InputConstants.isKeyDown(windowId, keyMapping.key.getValue()));
            }
        };

        update.accept(Keyboard.getCameraControlsKeyMapping());
        Options opt = Minecrft.options();
        update.accept(opt.keyUp);
        update.accept(opt.keyDown);
        update.accept(opt.keyLeft);
        update.accept(opt.keyRight);
        update.accept(opt.keyJump);
        update.accept(opt.keySprint);
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (!getInterface().isLookingThrough()) {
            this.onClose();
            return;
        }

        if (Minecrft.options().hideGui) {
            return;
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        // Prevents blur from rendering.
    }

    // -- Input

    protected boolean isToggleTimeReached() {
        return quickToggleTime <= 0;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (super.keyPressed(keyCode, scanCode, modifiers)) return true;

        if (keyCode == InputConstants.KEY_ADD || keyCode == InputConstants.KEY_EQUALS) {
            getInterface().getZoom().zoom(ZoomDirection.IN, true);
            return true;
        } else if (keyCode == 333 /*KEY_SUBTRACT*/ || keyCode == InputConstants.KEY_MINUS) {
            getInterface().getZoom().zoom(ZoomDirection.OUT, true);
            return true;
        }

        return false;
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (Keyboard.getCameraControlsKeyMapping().matches(keyCode, scanCode)) {
            if (isToggleTimeReached()) {
                this.onClose();
            }

            return false;
        }

        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;

        if (button == InputConstants.MOUSE_BUTTON_RIGHT) {
            getInterface().getViewfinder().activate(Minecrft.playerOrThrow());
            Packets.sendToServer(ServerboundViewfinderActivatePacket.INSTANCE);
            return true;
        }

        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (super.mouseDragged(mouseX, mouseY, button, dragX, dragY)) return true;

        // Dragging the view with mouse
        if (button == InputConstants.MOUSE_BUTTON_LEFT) {
            double fov = getInterface().getZoom().getCurrentFov();
            int windowWidth = Minecrft.get().getWindow().getHeight();
            int windowHeight = Minecrft.get().getWindow().getHeight();
            double xRot = (dragY / windowHeight) * fov;
            double yRot = (dragX / windowWidth) * (fov * ((double) windowHeight / windowWidth));
            Minecrft.playerOrThrow().turn(-yRot * 20, -xRot * 20);
            return true;
        }

        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (Keyboard.getCameraControlsKeyMapping().matchesMouse(button)
              || (Config.Client.VIEWFINDER_MIDDLE_CLICK_CONTROLS.get() && button == InputConstants.MOUSE_BUTTON_MIDDLE)) {
            if (isToggleTimeReached()) {
                this.onClose();
            }

            return false;
        }

        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (!super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) {
            getInterface().getZoom().zoom(scrollY > 0d ? ZoomDirection.IN : ZoomDirection.OUT, true);
            return true;
        }

        return false;
    }
}
