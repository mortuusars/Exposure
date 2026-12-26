package io.github.mortuusars.exposure.client.gui.screen.widget;

import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.data.Filter;
import io.github.mortuusars.mortaar.util.color.Color;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;
import java.util.function.Supplier;

public class FilterCameraPartWidget extends CameraPartWidget {
    public static final ResourceLocation EMPTY_TEXTURE = Exposure.resource("textures/gui/filter/empty.png");

    protected final Supplier<Optional<Filter>> filterProvider;
    protected int filterTextureX;
    protected int filterTextureY;
    protected int filterTextureWidth;
    protected int filterTextureHeight;

    public FilterCameraPartWidget(WidgetSprites sprites, int x, int y, int width, int height, Component message,
                                  Supplier<Optional<Filter>> filterProvider,
                                  int filterTextureX, int filterTextureY, int filterTextureWidth, int filterTextureHeight) {
        super(sprites, x, y, width, height, message);
        this.filterProvider = filterProvider;
        this.filterTextureX = filterTextureX;
        this.filterTextureY = filterTextureY;
        this.filterTextureWidth = filterTextureWidth;
        this.filterTextureHeight = filterTextureHeight;
    }

    @Override
    public void renderTexture(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        filterProvider.get().ifPresentOrElse(
              filter -> renderFilter(graphics, mouseX, mouseY, partialTick, filter.attachmentTexture(), filter.attachmentTintColor()),
              () -> {
                  if (isHoveredOrFocused()) {
                      renderFilter(graphics, mouseX, mouseY, partialTick, EMPTY_TEXTURE, Color.WHITE);
                  }
              });
        super.renderTexture(graphics, mouseX, mouseY, partialTick);
    }

    public void renderFilter(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, ResourceLocation texture, Color tint) {
        graphics.blit(texture, getX() + filterTextureX, getY() + filterTextureY, isHoveredOrFocused() ? 1 : 0,
              0, 0, filterTextureWidth, filterTextureHeight, filterTextureWidth, filterTextureHeight);
    }
}
