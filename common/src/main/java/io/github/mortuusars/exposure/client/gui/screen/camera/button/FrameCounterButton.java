package io.github.mortuusars.exposure.client.gui.screen.camera.button;

import io.github.mortuusars.exposure.client.viewfinder.camera.CameraViewfinderInterface;
import io.github.mortuusars.exposure.world.item.component.StoredItemStack;
import io.github.mortuusars.exposure.world.item.camera.Attachment;
import io.github.mortuusars.exposure.world.item.FilmRollItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class FrameCounterButton extends ImageButton {
    protected final CameraViewfinderInterface viewfinderInterface;
    protected int mainFontColor;
    protected int highlightFontColor;

    public FrameCounterButton(int x, int y, int width, int height, WidgetSprites sprites,
                              CameraViewfinderInterface viewfinderInterface, int mainFontColor, int highlightFontColor) {
        super(x, y, width, height, sprites, button -> {});
        this.viewfinderInterface = viewfinderInterface;
        this.mainFontColor = mainFontColor;
        this.highlightFontColor = highlightFontColor;
    }

    @Override
    public void renderWidget(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float pPartialTick) {
        MutableComponent tooltipComponent = Component.translatable("gui.exposure.camera_controls.film_frame_counter.tooltip");
        if (!Attachment.FILM.isPresent(viewfinderInterface.getCamera())) {
            tooltipComponent.append(CommonComponents.NEW_LINE)
                    .append(Component.translatable("gui.exposure.camera_controls.film_frame_counter.tooltip.no_film")
                            .withStyle(Style.EMPTY.withColor(0xdd6357)));
        }
        setTooltip(Tooltip.create(tooltipComponent));

        super.renderWidget(guiGraphics, mouseX, mouseY, pPartialTick);

        String text = createText();

        Font font = Minecraft.getInstance().font;
        int textWidth = font.width(text);
        int xPos = 15 + (27 - textWidth) / 2;

        guiGraphics.drawString(font, text, getX() + xPos, getY() + 8, highlightFontColor, false);
        guiGraphics.drawString(font, text, getX() + xPos, getY() + 7, mainFontColor, false);
    }

    protected String createText() {
        ItemStack camera = viewfinderInterface.getCamera();
        StoredItemStack film = Attachment.FILM.get(camera);

        if (film.isEmpty() || !(film.getForReading().getItem() instanceof FilmRollItem filmItem)) {
            return "-";
        }

        int exposedFrames = filmItem.getStoredFrames(film.getForReading()).size();
        int totalFrames = filmItem.getMaxFrameCount(film.getForReading());
        return exposedFrames + "/" + totalFrames;
    }
}
