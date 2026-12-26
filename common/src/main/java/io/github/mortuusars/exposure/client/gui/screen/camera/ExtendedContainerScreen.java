package io.github.mortuusars.exposure.client.gui.screen.camera;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.mortuusars.exposure.world.inventory.slot.DisabledSlot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class ExtendedContainerScreen<T extends AbstractContainerMenu> extends AbstractContainerScreen<T> {
    protected @Nullable ResourceLocation backgroundTexture;

    public ExtendedContainerScreen(T menu, Inventory playerInventory, Component title, @Nullable ResourceLocation backgroundTexture) {
        super(menu, playerInventory, title);
        this.backgroundTexture = backgroundTexture;
    }

    @Override
    protected void init() {
        super.init();
        inventoryLabelY = imageHeight - 94;
    }

    public int getLeftPos() {
        return leftPos;
    }

    public int getTopPos() {
        return topPos;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        updateWidgets();
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    protected void updateWidgets() {

    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        renderBackgroundTexture(graphics, partialTick, mouseX, mouseY);
        renderSlotPlaceholders(graphics, partialTick, mouseX, mouseY);
    }

    protected void renderBackgroundTexture(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(backgroundTexture, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    protected void renderSlotPlaceholders(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
    }

    protected void renderSlotPlaceholder(@NotNull GuiGraphics graphics, Slot slot, ResourceLocation sprite) {
        if (!slot.hasItem()) {
            graphics.blitSprite(sprite, getLeftPos() + slot.x, getTopPos() + slot.y, 16, 16);
        }
    }

    @Override
    protected void renderSlot(GuiGraphics graphics, Slot slot) {
        super.renderSlot(graphics, slot);
        renderSlotOverlays(graphics, slot);
    }

    protected void renderSlotOverlays(GuiGraphics graphics, Slot slot) {
        if (slot instanceof DisabledSlot) {
            renderDisabledOverlay(graphics, slot.x - 1, slot.y - 1, 18, 18);
        }
    }

    protected void renderDisabledOverlay(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 300);
        RenderSystem.enableBlend();
        graphics.blitSprite(DisabledSlot.OVERLAY_SPRITE, x, y, width, height);
        RenderSystem.disableBlend();
        graphics.pose().popPose();
    }
}
