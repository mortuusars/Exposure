package io.github.mortuusars.exposure.client.gui.tooltip;

import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.world.entity.stand.CameraStand;
import io.github.mortuusars.exposure.world.inventory.tooltip.CameraTooltip;
import io.github.mortuusars.exposure.world.item.camera.CameraAttachment;
import io.github.mortuusars.mortaar.client.Minecrft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.stream.Stream;

public class CameraClientTooltip implements ClientTooltipComponent {
    public static final ResourceLocation SLOT_BACKGROUND_SPRITE = Exposure.resource("tooltip/camera/slot_background");
    public static final ResourceLocation SLOT_BACKGROUND_FILM_SPRITE = Exposure.resource("tooltip/camera/slot_background_film");
    public static final ResourceLocation SLOT_EXTRACT_TARGET_OVERLAY_SPRITE = Exposure.resource("tooltip/camera/slot_extract_target_overlay");
    public static final ResourceLocation SEPARATOR_SPRITE = Exposure.resource("tooltip/camera/separator");

    protected final ItemStack cameraStack;
    protected final ItemStack flashOrMufflingStack;
    protected final ItemStack lensStack;
    protected final ItemStack filterStack;
    protected final ItemStack filmStack;
    protected final List<ItemStack> rightSideItems;
    protected boolean isOnStand;

    public CameraClientTooltip(CameraTooltip tooltip) {
        cameraStack = tooltip.stack();
        filmStack = CameraAttachment.FILM.get(cameraStack).get();
        flashOrMufflingStack = CameraAttachment.FLASH.isPresent(cameraStack)
              ? CameraAttachment.FLASH.get(cameraStack).get()
              : CameraAttachment.MUFFLING.get(cameraStack).get();
        lensStack = CameraAttachment.LENS.get(cameraStack).get();
        filterStack = CameraAttachment.FILTER.get(cameraStack).get();

        rightSideItems = Stream.of(flashOrMufflingStack, lensStack, filterStack)
              .filter(stack -> !stack.isEmpty())
              .toList();
        isOnStand = cameraStack.getEntityRepresentation() instanceof CameraStand;
    }

    @Override
    public int getWidth(@NotNull Font font) {
        if (!rightSideItems.isEmpty()) {
            return 18 // Film slot
                  + 7 // Separator and its margin
                  + (rightSideItems.size() * 18) + ((rightSideItems.size() - 1) * 3 + 1); // Each slot and the margins between the slots and +1 to get away from the right border
        }

        return 20; // Film slot and 2px margin to the right edge, to not be too close
    }

    @Override
    public int getHeight() {
        return 21;
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
        // Rendering the extract target overlay is convoluted, but it'll do for now

        graphics.blitSprite(SLOT_BACKGROUND_FILM_SPRITE, x, y, 18, 18);
        if (!isOnStand && !filmStack.isEmpty() && Minecrft.playerOrThrow().containerMenu.getCarried().isEmpty()) {
            graphics.blitSprite(SLOT_EXTRACT_TARGET_OVERLAY_SPRITE, x, y, 18, 18);
        }
        renderItem(graphics, font, filmStack, x, y);

        if (!rightSideItems.isEmpty()) {
            graphics.blitSprite(SEPARATOR_SPRITE, x + 20, y, 3, 18);

            int slotX = x + 18 + 7; // Skip film slot and separator

            for (int i = 0; i < rightSideItems.size(); i++) {
                ItemStack stack = rightSideItems.get(i);
                graphics.blitSprite(SLOT_BACKGROUND_SPRITE, slotX, y, 18, 18);
                if (i == 0 && !isOnStand && filmStack.isEmpty() && Minecrft.playerOrThrow().containerMenu.getCarried().isEmpty()) {
                    graphics.blitSprite(SLOT_EXTRACT_TARGET_OVERLAY_SPRITE, slotX, y, 18, 18);
                }
                renderItem(graphics, font, stack, slotX, y);
                slotX += 21;
            }
        }
    }

    private void renderItem(GuiGraphics graphics, Font font, ItemStack stack, int x, int y) {
        graphics.renderItem(stack, x + 1, y + 1);
        graphics.renderItemDecorations(font, stack, x + 1, y + 1);
    }
}
