package io.github.mortuusars.exposure.client.viewfinder;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.mortuusars.exposure.Config;
import io.github.mortuusars.exposure.client.ClientViewfinderHolder;
import io.github.mortuusars.exposure.client.input.Keyboard;
import io.github.mortuusars.exposure.network.packet.common.CommonViewfinderClosePacket;
import io.github.mortuusars.exposure.network.packet.serverbound.ServerboundStandTurnPacket;
import io.github.mortuusars.exposure.world.entity.viewfinder.ControlledViewfinder;
import io.github.mortuusars.exposure.world.entity.viewfinder.ControlledViewfinderOnStand;
import io.github.mortuusars.exposure.world.entity.stand.ViewfinderStand;
import io.github.mortuusars.mortaar.client.Minecrft;
import io.github.mortuusars.mortaar.network.Packets;
import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class ViewfinderInterface {
    protected ControlledViewfinder access;

    protected List<ViewfinderComponent<? extends ViewfinderInterface>> components = new ArrayList<>();

    protected @Nullable ViewfinderCameraHandler cameraHandler;
    protected @Nullable ViewfinderOverlay overlay;
    protected @Nullable ViewfinderZoom zoom;
    protected @Nullable ViewfinderPostEffects postEffects;

    protected boolean visible = true;

    public ViewfinderInterface(ControlledViewfinder access) {
        this.access = access;
    }

    public <T extends ViewfinderComponent<? extends ViewfinderInterface>> T addComponent(T component) {
        components.add(component);
        return component;
    }

    protected abstract ViewfinderOverlay createOverlay();
    protected abstract ViewfinderZoom createZoom();

    protected ViewfinderCameraHandler createCameraHandler() {
        return new ViewfinderCameraHandler(this, cameraType -> cameraType == CameraType.FIRST_PERSON);
    }

    protected ViewfinderPostEffects createPostEffects() {
        return new ViewfinderPostEffects(this);
    }

    // --

    public ControlledViewfinder getViewfinder() {
        return access;
    }

    public @NotNull ViewfinderCameraHandler getCameraHandler() {
        return Objects.requireNonNull(cameraHandler);
    }

    public @NotNull ViewfinderOverlay getOverlay() {
        return Objects.requireNonNull(overlay);
    }

    public @NotNull ViewfinderZoom getZoom() {
        return Objects.requireNonNull(zoom);
    }

    public @NotNull ViewfinderPostEffects getPostEffects() {
        return Objects.requireNonNull(postEffects);
    }

    public @Nullable ViewfinderControlsScreen<?> getControlsScreen() {
        return Minecrft.get().screen instanceof ViewfinderControlsScreen<?> screen ? screen : null;
    }

    // --

    public void open() {
        createComponents();

        for (var component : components) {
            component.open();
        }
    }

    protected void createComponents() {
        this.cameraHandler = addComponent(createCameraHandler());
        this.overlay = addComponent(createOverlay());
        this.zoom = addComponent(createZoom());
        this.postEffects = addComponent(createPostEffects());
    }

    public void close() {
        for (var component : components) {
            component.close();
        }

        if (isControlling()) {
            Minecrft.get().setScreen(null);
        }
    }

    public void openControlsScreen() {

    }

    // -- Visibility

    public boolean isVisible() {
        return visible && !Minecrft.options().hideGui;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    public void show() {
        setVisible(true);
    }

    public void hide() {
        setVisible(false);
    }

    // --

    public boolean isLookingThrough() {
        return getCameraHandler().isSupportedCameraType(Minecrft.options().getCameraType());
    }

    public boolean isControlling() {
        return getControlsScreen() != null;
    }

    public boolean canAttack() {
        return Minecrft.options().getCameraType() == CameraType.FIRST_PERSON
              && Minecrft.playerOrThrow() == Minecrft.get().getCameraEntity();
    }

    public float modifyMaxCameraDistance(float distance) {
        return distance;
    }

    // --

    public void gameTick() {
        for (var component : components) {
            component.gameTick();
        }
    }

    /**
     * Called after the world has been rendered.
     */
    public void renderTick() {
        for (var component : components) {
            component.renderTick();
        }
    }

    public void guiRenderTick() {
        for (var component : components) {
            component.guiRenderTick();
        }
    }

    // -- Render

    public void resize(int width, int height) {
        for (var component : components) {
            component.resize(width, height);
        }
    }

    public boolean render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        for (var component : components) {
            component.update(deltaTracker);
        }

        if (isLookingThrough() && isVisible()) {
            for (var component : components) {
                component.render(graphics, deltaTracker);
            }
        }

        return Config.Client.HIDE_GUI_IN_VIEWFINDER.get();
    }

    // -- Input

    public boolean keyPressed(int key, int scanCode, int action, int modifiers) {
        if (action == InputConstants.PRESS && key == InputConstants.KEY_ESCAPE || Minecrft.options().keyInventory.matches(key, scanCode)) {
            // Close on the client first, to not wait for the server response.
            // Also fixes some issues (turn packet for example) related to stand still being
            // controlled on the client for 1 tick when server is already stopped.
            Minecrft.playerOrThrow().closeExposureViewfinder();
            Packets.sendToServer(new CommonViewfinderClosePacket(Minecrft.playerOrThrow().getId()));
            return true;
        }

        if (action == InputConstants.PRESS && !isControlling() && Keyboard.getCameraControlsKeyMapping().matches(key, scanCode)) {
            openControlsScreen();
            return false; // Do not cancel the event to keep sneaking
        }

        for (var component : components) {
            if (component.keyPressed(key, scanCode, action, modifiers)) {
                return true;
            }
        }

        return false;
    }

    public boolean mouseClicked(int button, int action) {
        if (!isLookingThrough()) return false;
        if (isControlling()) return false; // Screen handles the input
        if (!canAttack() && Minecrft.options().keyAttack.matchesMouse(button)) return true; // Block attacks

        if (Keyboard.getCameraControlsKeyMapping().matchesMouse(button)) {
            openControlsScreen();
            return false; // Do not cancel the event to keep sneaking
        }

        if (Config.Client.VIEWFINDER_MIDDLE_CLICK_CONTROLS.get() && button == InputConstants.MOUSE_BUTTON_MIDDLE) {
            openControlsScreen();
            return true;
        }

        for (var component : components) {
            if (component.mouseClicked(button, action)) {
                return true;
            }
        }

        return false;
    }

    public boolean mouseScrolled(double amount) {
        if (isLookingThrough() && !isControlling() /*Screen handles the input*/) {
            for (var component : components) {
                if (component.mouseScrolled(amount)) {
                    return true;
                }
            }
        }
        return false;
    }

    public double modifyMouseSensitivity(double original) {
        if (!isLookingThrough()) {
            return original;
        }

        double scale = original / Minecraft.getInstance().options.fov().get();
        double scaledSensitivity = getZoom().getCurrentFov() * scale;
        return Mth.lerp(Config.Client.VIEWFINDER_ZOOM_SENSITIVITY_INFLUENCE.get(), original, scaledSensitivity);
    }

    public boolean turnPlayer(double yRot, double xRot) {
        for (var component : components) {
            if (component.turnPlayer(yRot, xRot)) {
                return true;
            }
        }

        if (getViewfinder() instanceof ControlledViewfinderOnStand viewfinderOnStand) {
            viewfinderOnStand.getStand().turn(yRot, xRot);
            Packets.sendToServer(new ServerboundStandTurnPacket(viewfinderOnStand.getStand().getId(), yRot, xRot));
            return true; // Prevent player turning
        }

        return false;
    }

    // --

    public static @Nullable ViewfinderInterface getCurrent() {
        return Minecrft.get().player != null
              ? ((ClientViewfinderHolder) Minecrft.get().player).getExposureViewfinderClient()
              : null;
    }

    public static @Nullable ViewfinderStand getCurrentlyControlledStand() {
        return getCurrent() instanceof ViewfinderInterface viewfinder
              && viewfinder.getViewfinder() instanceof ControlledViewfinderOnStand onStand
              ? onStand.getStand()
              : null;
    }
}
