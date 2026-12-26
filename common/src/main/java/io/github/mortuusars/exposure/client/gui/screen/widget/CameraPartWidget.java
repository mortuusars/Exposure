package io.github.mortuusars.exposure.client.gui.screen.widget;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.mortaar.client.Minecrft;
import io.github.mortuusars.mortaar.util.Pos2i;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.tooltip.BelowOrAboveWidgetTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2i;
import org.joml.Vector2ic;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

public class CameraPartWidget extends AbstractWidget {
    /**
     * Part hovering logic requires more logic than a simple isMouseOver check (because parts have irregular shapes and can overlap).
     * Screen calculates and sets this field, and each widget uses it to check hover state.
     */
    public static WeakReference<CameraPartWidget> hovered = new WeakReference<>(null);

    protected WidgetSprites sprites;

    protected @Nullable Component customTooltip;
    protected @Nullable Runnable onPressAction = null;
    protected List<Pos2i> shape = List.of(); // Relative to widget x/y coords
    protected int shapeX, shapeY, shapeWidth, shapeHeight; // Relative to widget x/y coords

    public CameraPartWidget(WidgetSprites sprites, int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
        this.sprites = sprites;
    }

    public CameraPartWidget setOnPressAction(@Nullable Runnable action) {
        this.onPressAction = action;
        return this;
    }

    /**
     * Creates a polygon shape for custom hit testing.
     *
     * @param points List of "vertices" of a shape.
     */
    public CameraPartWidget setShape(List<Pos2i> points) {
        if (points == null || points.isEmpty()) {
            shape = List.of();
            return this;
        }

        List<Pos2i> shape = new ArrayList<>(points.size());
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        for (Pos2i point : points) {
            if (point == null) continue;
            shape.add(new Pos2i(point.x, point.y));
            minX = Math.min(minX, point.x);
            minY = Math.min(minY, point.y);
            maxX = Math.max(maxX, point.x);
            maxY = Math.max(maxY, point.y);
        }

        if (shape.isEmpty()) {
            this.shape = List.of();
            this.shapeX = 0;
            this.shapeY = 0;
            this.shapeWidth = 0;
            this.shapeHeight = 0;
        } else {
            this.shape = shape;
            this.shapeX = minX;
            this.shapeY = minY;
            this.shapeWidth = maxX - minX + 1;
            this.shapeHeight = maxY - minY + 1;
        }

        return this;
    }

    public @Nullable Component getCustomTooltip() {
        return customTooltip;
    }

    public void setCustomTooltip(@Nullable Component tooltip) {
        customTooltip = tooltip;
    }

    // --

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        isHovered = hovered.refersTo(this);

        renderTexture(graphics, mouseX, mouseY, partialTick);

        if (isHovered && (isFocused() || isMouseOverShape())) {
            if (getCustomTooltip() != null && Minecrft.get().screen != null) {
                ClientTooltipPositioner positioner = isFocused() && Minecrft.get().getLastInputType().isKeyboard()
                      ? new BelowOrAboveWidgetTooltipPositioner(getRectangle())
                      : TooltipPositioner.INSTANCE;
                Minecrft.get().screen.setTooltipForNextRenderPass(
                      Minecrft.get().font.split(getCustomTooltip(), 200), positioner, true);
            }
        }
    }

    public void renderTexture(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        ResourceLocation sprite = sprites.get(isActive(), isHoveredOrFocused());
        graphics.blitSprite(sprite, getX(), getY(), isHoveredOrFocused() ? 1 : 0, getWidth(), getHeight());
    }

    public boolean isMouseOverShape() {
        // Manually getting mouse position because ints that are provided in most GUI methods
        // are not good enough for hit testing against custom shape
        double mouseX = Minecrft.get().mouseHandler.xpos()
              * Minecrft.get().getWindow().getGuiScaledWidth() / Minecrft.get().getWindow().getScreenWidth();
        double mouseY = Minecrft.get().mouseHandler.ypos()
              * Minecrft.get().getWindow().getGuiScaledHeight() / Minecrft.get().getWindow().getScreenHeight();
        return isMouseOverShape(mouseX, mouseY);
    }

    // This method is written by AI. I'm not smart enough to write this myself. Sorry.
    public boolean isMouseOverShape(double mouseX, double mouseY) {
        if (shape.size() < 3) return false;

        double x = mouseX - getX() - 0.5;
        double y = mouseY - getY() - 0.5;
        boolean inside = false;

        // My brain starts to shut off at the following line:
        for (int i = 0, j = shape.size() - 1; i < shape.size(); j = i++) {
            Pos2i a = shape.get(j);
            Pos2i b = shape.get(i);

            // And this two blocks? Hell naw
            // Did I tell you that I'm not smart enough?
            double cross = (x - a.x) * (b.y - a.y) - (y - a.y) * (b.x - a.x);
            if (Math.abs(cross) < 1.0e-7
                  && x >= Math.min(a.x, b.x) && x <= Math.max(a.x, b.x)
                  && y >= Math.min(a.y, b.y) && y <= Math.max(a.y, b.y)) {
                return true;
            }

            if ((a.y > y) != (b.y > y)
                  && x < (double) (b.x - a.x) * (y - a.y) / (b.y - a.y) + a.x) {
                inside = !inside;
            }
        }

        return inside;
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return hovered.refersTo(this) && isMouseOverShape(mouseX, mouseY);
    }

    @Override
    protected boolean clicked(double mouseX, double mouseY) {
        return super.clicked(mouseX, mouseY) && isMouseOver(mouseX, mouseY) && onPressAction != null;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (isActive() && visible && CommonInputs.selected(keyCode)) {
            playDownSound(Minecraft.getInstance().getSoundManager());
            onPress();
            return true;
        }
        return false;
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        onPress();
    }

    public boolean onPress() {
        if (onPressAction != null) {
            onPressAction.run();
            return true;
        }
        return false;
    }

    @Override
    public void playDownSound(SoundManager handler) {
        handler.play(SimpleSoundInstance.forUI(Exposure.SoundEvents.GENERIC_CLICK.get(), 1f));
    }

    @Override
    public @NotNull ScreenRectangle getRectangle() {
        // Use the shape for rectangle definition.
        // Rectangle influences tooltip position when focused with keyboard (mouse tooltip is rendered manually).
        // Dimensions are slightly larger to position the tooltip more neatly.
        return new ScreenRectangle(getX() + shapeX, getY() + shapeY, shapeWidth + 4, shapeHeight + 2);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, getMessage());
    }

    /**
     * Copy of {@link net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner} but with modified offsets.
     */
    public static class TooltipPositioner implements ClientTooltipPositioner {
        public static final ClientTooltipPositioner INSTANCE = new TooltipPositioner();

        private TooltipPositioner() {
        }

        @Override
        public @NotNull Vector2ic positionTooltip(int screenWidth, int screenHeight, int mouseX, int mouseY, int tooltipWidth, int tooltipHeight) {
            Vector2i vector2i = new Vector2i(mouseX, mouseY).add(10, 10);
            this.positionTooltip(screenWidth, screenHeight, vector2i, tooltipWidth, tooltipHeight);
            return vector2i;
        }

        private void positionTooltip(int screenWidth, int screenHeight, Vector2i tooltipPos, int tooltipWidth, int tooltipHeight) {
            if (tooltipPos.x + tooltipWidth > screenWidth) {
                tooltipPos.x = Math.max(tooltipPos.x - 24 - tooltipWidth, 4);
            }

            int i = tooltipHeight + 3;
            if (tooltipPos.y + i > screenHeight) {
                tooltipPos.y = screenHeight - i;
            }
        }
    }
}
