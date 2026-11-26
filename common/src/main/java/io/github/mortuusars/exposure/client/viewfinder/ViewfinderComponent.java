package io.github.mortuusars.exposure.client.viewfinder;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;

public abstract class ViewfinderComponent<T extends ViewfinderInterface> {
    protected T viewfinderInterface;

    public ViewfinderComponent(T viewfinderInterface) {
        this.viewfinderInterface = viewfinderInterface;
    }

    public T getInterface() {
        return viewfinderInterface;
    }

    public void open() {}

    public void close() {}

    // -- Tick

    public void gameTick() {}

    public void renderTick() {}

    public void guiRenderTick() {}

    // -- Render

    public void resize(int width, int height) {}

    public void update(DeltaTracker deltaTracker) {}

    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {}

    // -- Input

    public boolean keyPressed(int key, int scanCode, int action, int modifiers) {
        return false;
    }

    public boolean mouseClicked(int button, int action) {
        return false;
    }

    public boolean mouseScrolled(double amount) {
        return false;
    }

    public boolean turnPlayer(double yRot, double xRot) {
        return false;
    }
}
