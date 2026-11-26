package io.github.mortuusars.exposure.client.viewfinder.camera;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.mortuusars.exposure.Config;
import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.client.viewfinder.ViewfinderOverlay;
import io.github.mortuusars.exposure.util.UnixTimestamp;
import io.github.mortuusars.exposure.world.item.BrokenInterplanarProjectorItem;
import io.github.mortuusars.exposure.world.item.FilmRollItem;
import io.github.mortuusars.exposure.world.item.camera.Attachment;
import io.github.mortuusars.exposure.world.item.camera.CameraItem;
import io.github.mortuusars.exposure.world.item.camera.CameraSettings;
import io.github.mortuusars.exposure.world.item.component.StoredItemStack;
import io.github.mortuusars.mortaar.client.Minecrft;
import io.github.mortuusars.mortaar.client.resource.ColorScheme;
import net.minecraft.SharedConstants;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class CameraViewfinderOverlay extends ViewfinderOverlay {
    public static final String SIDE_COLOR = "viewfinder.camera.side";

    public static final ResourceLocation NO_FILM_ICON_TEXTURE = Exposure.resource("textures/gui/viewfinder/no_film.png");
    public static final ResourceLocation REMAINING_FRAMES_ICON_TEXTURE = Exposure.resource("textures/gui/viewfinder/remaining_frames.png");
    public static final ResourceLocation BSOD_SAD_FACE_TEXTURE = Exposure.resource("textures/gui/viewfinder/bsod_sad_face.png");
    public static final ResourceLocation BSOD_QR_CODE_TEXTURE = Exposure.resource("textures/gui/viewfinder/bsod_qr_code.png");

    protected final CameraViewfinderInterface viewfinderInterface;

    protected boolean forceDrawShutterOnNextFrame;
    protected long forceDrawShutterUntil = -1;

    public CameraViewfinderOverlay(CameraViewfinderInterface viewfinder, ResourceLocation overlayTexture) {
        super(viewfinder, overlayTexture);
        this.viewfinderInterface = viewfinder;
        this.sideColor = ColorScheme.getColorOrDefault(SIDE_COLOR, 0xFA1A1917);
    }

    public CameraViewfinderInterface getInterface() {
        return viewfinderInterface;
    }

    @Override
    public void renderOpening(GuiGraphics graphics, DeltaTracker deltaTracker) {
        boolean drawGuide = true;

        StoredItemStack filter = Attachment.FILTER.get(getInterface().getCamera());
        if (filter.getForReading().getItem() instanceof BrokenInterplanarProjectorItem brokenProjectorItem) {
            drawGuide = false;
            String errorCode = brokenProjectorItem.getErrorCode(filter.getForReading());
            renderBSOD(graphics, deltaTracker, errorCode);
        }

        renderShutter(graphics, deltaTracker);
        super.renderOpening(graphics, deltaTracker);

        if (drawGuide) {
            ResourceLocation guideTexture = CameraSettings.COMPOSITION_GUIDE
                  .getOrDefault(getInterface().getCamera())
                  .overlayTextureLocation();
            graphics.blit(guideTexture, 0, 0, 0, 0, getOpening().getWidth(), getOpening().getHeight(), getOpening().getWidth(), getOpening().getHeight());
        }
    }

    /**
     * Usually shutter drawing is controlled by the camera shutter state,
     * but due to fast shutter speeds and occasional lag, shutter may not be drawn at all.
     * So we force shutter to render for at least some time after opening. <br><br>
     * Combination of timestamp and next frame check is for cases where lag takes so long that 'forceDrawShutterUntil' is passed without rendering.
     */
    protected void renderShutter(GuiGraphics graphics, DeltaTracker deltaTracker) {
        if (isShutterOpen() || forceDrawShutterOnNextFrame || forceDrawShutterUntil - System.currentTimeMillis() > 0) {
            graphics.fill(0, 0, getOpening().getWidth(), getOpening().getHeight(), 0xFA1F1D1B);
            forceDrawShutterOnNextFrame = false;
        }
    }

    protected boolean isShutterOpen() {
        ItemStack stack = getInterface().getCamera();
        return stack.getItem() instanceof CameraItem camera
              && camera.getShutter().isOpen(stack);
    }

    public void startRenderingShutter() {
        forceDrawShutterOnNextFrame = true;
        forceDrawShutterUntil = UnixTimestamp.Milliseconds.now() + SharedConstants.MILLIS_PER_TICK * 2;
    }

    protected void renderBSOD(GuiGraphics graphics, DeltaTracker deltaTracker, String errorCode) {
        Font font = Minecrft.get().font;

        int yCenter = (getOpening().getHeight() / 2);
        int margin = font.lineHeight;

        int x = (int) (getOpening().getWidth() * 0.125f);
        int y = yCenter;

        int sadFaceSize = font.lineHeight * 5;
        graphics.blit(BSOD_SAD_FACE_TEXTURE, x, y - sadFaceSize - margin, 0, 0, sadFaceSize, sadFaceSize, sadFaceSize, sadFaceSize);

        MutableComponent message = Component.translatable("item.exposure.broken_interplanar_projector.viewfinder.message");
        List<FormattedCharSequence> messageLines = font.split(message, (int) (getOpening().getWidth() * 0.75f));

        for (FormattedCharSequence line : messageLines) {
            graphics.drawString(font, line, x, y, 0xFFFFFFFF, false);
            y += font.lineHeight;
        }

        y += margin;

        int qrCodeTextureSize = 41;
        int qrCodeSize = switch ((int) Minecrft.get().getWindow().getGuiScale()) {
            case 1 -> qrCodeTextureSize * 3;
            case 2 -> qrCodeTextureSize * 2;
            default -> qrCodeTextureSize;
        };
        graphics.blit(BSOD_QR_CODE_TEXTURE, x, y, 0, 0, qrCodeSize, qrCodeSize, qrCodeSize, qrCodeSize);

        MutableComponent errorCodeText = Component.translatable("item.exposure.broken_interplanar_projector.viewfinder.error_code");
        graphics.drawString(font, errorCodeText, x + qrCodeSize + margin, y, 0xFFFFFFFF, false);
        y += font.lineHeight;
        graphics.drawString(font, errorCode, x + qrCodeSize + margin, y, 0xFFFFFFFF, false);
    }

    @Override
    protected void renderWidgets(GuiGraphics graphics, DeltaTracker deltaTracker) {
        if (!getInterface().isControlling()) {
            renderStatusIcons(graphics, deltaTracker, getInterface().getCamera());
        }
    }

    protected void renderStatusIcons(GuiGraphics graphics, DeltaTracker deltaTracker, ItemStack stack) {
        ItemStack filmStack = Attachment.FILM.get(stack).getForReading();

        if (filmStack.isEmpty()
              || !(filmStack.getItem() instanceof FilmRollItem filmRollItem)
              || !filmRollItem.canAddFrame(filmStack)) {
            renderNoFilmIcon(graphics, deltaTracker);
            return;
        }

        renderRemainingFramesIcon(graphics, deltaTracker, filmRollItem, filmStack);
    }

    protected void renderNoFilmIcon(GuiGraphics graphics, DeltaTracker deltaTracker) {
        int x = Minecrft.get().getWindow().getGuiScaledWidth() / 2 - 12 + Config.Client.VIEWFINDER_STATUS_ICON_OFFSET_X.get();
        int y = Minecrft.get().getWindow().getGuiScaledHeight() - 18 + Config.Client.VIEWFINDER_STATUS_ICON_OFFSET_X.get();
        graphics.blit(NO_FILM_ICON_TEXTURE, x, y, 23, 18, 0, 0, 23, 18, 23, 18);
    }

    protected void renderRemainingFramesIcon(GuiGraphics graphics, DeltaTracker deltaTracker, FilmRollItem filmRollItem, ItemStack filmStack) {
        int maxFrames = filmRollItem.getMaxFrameCount(filmStack);
        int exposedFrames = filmRollItem.getStoredFramesCount(filmStack);
        int remainingFrames = Math.max(0, maxFrames - exposedFrames);
        if (maxFrames > 5 && remainingFrames <= 3) {
            RenderSystem.setShaderTexture(0, REMAINING_FRAMES_ICON_TEXTURE);
            int x = Minecrft.get().getWindow().getGuiScaledWidth() / 2 - 17 + Config.Client.VIEWFINDER_STATUS_ICON_OFFSET_X.get();
            int y = Minecrft.get().getWindow().getGuiScaledHeight() - 15 + Config.Client.VIEWFINDER_STATUS_ICON_OFFSET_X.get();
            int vOffset = (remainingFrames - 1) * 15;
            graphics.blit(REMAINING_FRAMES_ICON_TEXTURE, x, y, 33, 15, 0, vOffset, 33, 15, 33, 45);
        }
    }
}
