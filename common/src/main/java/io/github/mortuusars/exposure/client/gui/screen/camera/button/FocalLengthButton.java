package io.github.mortuusars.exposure.client.gui.screen.camera.button;

import io.github.mortuusars.mortaar.client.Minecrft;
import io.github.mortuusars.exposure.util.Fov;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.NotNull;

public class FocalLengthButton extends ImageButton {
    protected int mainFontColor;
    protected int highlightFontColor;

    public FocalLengthButton(int x, int y, int width, int height, WidgetSprites sprites, int mainFontColor, int highlightFontColor) {
        super(x, y, width, height, sprites, button -> {}, Component.empty());
        this.mainFontColor = mainFontColor;
        this.highlightFontColor = highlightFontColor;
    }

    @Override
    public void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);

        int focalLength = (int) Math.round(Fov.fovToFocalLength(getCurrentFov()));

        Font font = Minecraft.getInstance().font;
        MutableComponent text = Component.translatable("gui.exposure.camera_controls.focal_length", focalLength);
        int textWidth = font.width(text);
        int xPos = 17 + (29 - textWidth) / 2;

        guiGraphics.drawString(font, text, getX() + xPos, getY() + 8, highlightFontColor, false);
        guiGraphics.drawString(font, text, getX() + xPos, getY() + 7, mainFontColor, false);
    }

    protected double getCurrentFov() {
        return Minecrft.gameRenderer().getFov(Minecrft.gameRenderer().getMainCamera(),
              Minecrft.get().getTimer().getGameTimeDeltaTicks(), true);
    }
}
