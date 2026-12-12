package io.github.mortuusars.exposure.client.viewfinder.camera;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.client.gui.component.CycleButton;
import io.github.mortuusars.exposure.client.gui.screen.camera.button.FocalLengthButton;
import io.github.mortuusars.exposure.client.gui.screen.camera.button.FrameCounterButton;
import io.github.mortuusars.exposure.client.gui.screen.camera.button.ShutterSpeedButton;
import io.github.mortuusars.exposure.client.viewfinder.ViewfinderControlsScreen;
import io.github.mortuusars.exposure.world.camera.component.*;
import io.github.mortuusars.exposure.world.item.camera.CameraItem;
import io.github.mortuusars.mortaar.client.Minecrft;
import io.github.mortuusars.mortaar.client.gui.Sprites;
import io.github.mortuusars.mortaar.client.resource.ColorScheme;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

public class CameraViewfinderControlsScreen extends ViewfinderControlsScreen<CameraViewfinderInterface> {
    public static final WidgetSprites SHUTTER_SPEED_SPRITES =
          Sprites.threeStates(Exposure.resource("camera_controls/shutter_speed_dial"));
    public static final WidgetSprites FOCAL_LENGTH_SPRITES =
          Sprites.threeStates(Exposure.resource("camera_controls/focal_length"));
    public static final WidgetSprites FRAME_COUNTER_SPRITES =
          Sprites.threeStates(Exposure.resource("camera_controls/frame_counter"));
    public static final ResourceLocation SEPARATOR_SPRITE =
          Exposure.resource("camera_controls/button_separator");

    protected static final int SEPARATOR_WIDTH = 1;
    protected static final int BUTTON_HEIGHT = 18;
    protected static final int SIDE_BUTTONS_WIDTH = 49;
    protected static final int BUTTON_WIDTH = 15;

    protected int mainFontColor;
    protected int edgeFontColor;
    protected int edgeFocusedFontColor;

    public CameraViewfinderControlsScreen(CameraViewfinderInterface viewfinder) {
        super(viewfinder);
        mainFontColor = ColorScheme.getColor(CameraViewfinderInterface.MAIN_FONT_COLOR);
        edgeFontColor = ColorScheme.getColor(CameraViewfinderInterface.EDGE_FONT_COLOR);
        edgeFocusedFontColor = ColorScheme.getColor(CameraViewfinderInterface.EDGE_FOCUSED_FONT_COLOR);
    }

    @Override
    protected void init() {
        super.init();

        boolean hasFlash = getInterface().getCamera().getItem() instanceof CameraItem camera
              && camera.hasFlash(getInterface().getCamera());

        int elementX = leftPos + 128 - (SIDE_BUTTONS_WIDTH + 1 + BUTTON_WIDTH + 1 + BUTTON_WIDTH + 1 + (hasFlash ? BUTTON_WIDTH + 1 : 0) + SIDE_BUTTONS_WIDTH) / 2;
        int elementY = topPos + 238;

        // Order of adding influences TAB key behavior

        Button shutterSpeedButton = createShutterSpeedButton();
        addRenderableWidget(shutterSpeedButton);

        FocalLengthButton focalLengthButton = new FocalLengthButton(
              elementX, elementY, SIDE_BUTTONS_WIDTH, BUTTON_HEIGHT, FOCAL_LENGTH_SPRITES, mainFontColor, edgeFontColor);
        focalLengthButton.setTooltip(Tooltip.create(Component.translatable("gui.exposure.camera_controls.focal_length.tooltip")));
        addRenderableOnly(focalLengthButton);
        elementX += focalLengthButton.getWidth();

        addSeparator(elementX, elementY);
        elementX += SEPARATOR_WIDTH;

        Button compositionGuideButton = createCompositionGuideButton();
        compositionGuideButton.setX(elementX);
        compositionGuideButton.setY(elementY);
        addRenderableWidget(compositionGuideButton);
        elementX += compositionGuideButton.getWidth();

        addSeparator(elementX, elementY);
        elementX += SEPARATOR_WIDTH;

        Button selfTimerButton = createSelfTimerButton();
        selfTimerButton.setX(elementX);
        selfTimerButton.setY(elementY);
        addRenderableWidget(selfTimerButton);
        elementX += selfTimerButton.getWidth();

        addSeparator(elementX, elementY);
        elementX += SEPARATOR_WIDTH;

        if (hasFlash) {
            Button flashModeButton = createFlashModeButton();
            flashModeButton.setX(elementX);
            flashModeButton.setY(elementY);
            addRenderableWidget(flashModeButton);
            elementX += flashModeButton.getWidth();

            addSeparator(elementX, elementY);
            elementX += SEPARATOR_WIDTH;
        }

        addRenderableOnly(new FrameCounterButton(elementX, elementY, SIDE_BUTTONS_WIDTH, BUTTON_HEIGHT, FRAME_COUNTER_SPRITES,
              getInterface(), mainFontColor, edgeFontColor));
    }

    protected @NotNull Button createShutterSpeedButton() {
        List<ShutterSpeed> shutterSpeeds = getInterface().getCamera().getItem() instanceof CameraItem cameraItem
              ? cameraItem.getAvailableShutterSpeeds()
              : List.of(ShutterSpeed.DEFAULT);
        ShutterSpeed currentShutterSpeed = Exposure.CameraSettings.SHUTTER_SPEED.getOrDefault(getInterface().getCamera());

        return new ShutterSpeedButton(leftPos + 94, topPos + 226, 69, 12, shutterSpeeds,
              currentShutterSpeed, speed -> SHUTTER_SPEED_SPRITES, mainFontColor, edgeFontColor, edgeFocusedFontColor)
              .setDefaultTooltip(Tooltip.create(Component.translatable("gui.exposure.camera_controls.shutter_speed.tooltip")))
              .onCycle(speed -> Exposure.CameraSettings.SHUTTER_SPEED.changeAndSend(getInterface().getViewfinder(), speed));
    }

    protected @NotNull Button createCompositionGuideButton() {
        List<CompositionGuide> guides = CompositionGuides.getGuides();
        CompositionGuide currentGuide = Exposure.CameraSettings.COMPOSITION_GUIDE.getOrDefault(getInterface().getCamera());
        Function<CompositionGuide, WidgetSprites> spritesFunc = guide -> Sprites.threeStates(guide.buttonSpriteLocation());

        return new CycleButton<>(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT, guides, currentGuide, spritesFunc)
              .setDefaultTooltip(Tooltip.create(Component.translatable("gui.exposure.camera_controls.composition_guide.tooltip")))
              .setTooltips(guide -> Component.translatable("gui.exposure.camera_controls.composition_guide.tooltip")
                    .append(CommonComponents.NEW_LINE)
                    .append(guide.translate().withStyle(ChatFormatting.GRAY)))
              .onCycle(guide -> Exposure.CameraSettings.COMPOSITION_GUIDE.changeAndSend(getInterface().getViewfinder(), guide));
    }

    protected @NotNull Button createSelfTimerButton() {
        List<SelfTimer> values = Arrays.asList(SelfTimer.values());
        SelfTimer currentValue = Exposure.CameraSettings.SELF_TIMER.getOrDefault(getInterface().getCamera());
        Function<SelfTimer, WidgetSprites> spritesFunc = mode -> Sprites.threeStates(
              Exposure.resource("camera_controls/self_timer/timer_" + mode.getSerializedName()));

        return new CycleButton<>(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT, values, currentValue, spritesFunc)
              .setDefaultTooltip(Tooltip.create(Component.translatable("gui.exposure.camera_controls.self_timer.tooltip")))
              .setTooltips(mode -> Component.translatable("gui.exposure.camera_controls.self_timer.tooltip")
                    .append(CommonComponents.NEW_LINE)
                    .append(mode.translate().withStyle(ChatFormatting.GRAY)))
              .onCycle(value -> Exposure.CameraSettings.SELF_TIMER.changeAndSend(getInterface().getViewfinder(), value));
    }

    protected @NotNull Button createFlashModeButton() {
        List<FlashMode> modes = Arrays.asList(FlashMode.values());
        FlashMode currentMode = Exposure.CameraSettings.FLASH_MODE.getOrDefault(getInterface().getCamera());
        Function<FlashMode, WidgetSprites> spritesFunc = mode -> Sprites.threeStates(
              Exposure.resource("camera_controls/flash_mode/flash_" + mode.getSerializedName()));

        return new CycleButton<>(0, 0, BUTTON_WIDTH, BUTTON_HEIGHT, modes, currentMode, spritesFunc)
              .setDefaultTooltip(Tooltip.create(Component.translatable("gui.exposure.camera_controls.flash_mode.tooltip")))
              .setTooltips(mode -> Component.translatable("gui.exposure.camera_controls.flash_mode.tooltip")
                    .append(CommonComponents.NEW_LINE)
                    .append(mode.translate().withStyle(ChatFormatting.GRAY)))
              .onCycle(mode -> Exposure.CameraSettings.FLASH_MODE.changeAndSend(getInterface().getViewfinder(), mode));
    }

    protected void addSeparator(int x, int y) {
        ImageWidget sprite = ImageWidget.sprite(SEPARATOR_WIDTH, BUTTON_HEIGHT, SEPARATOR_SPRITE);
        sprite.setX(x);
        sprite.setY(y);
        addRenderableOnly(sprite);
    }

    // -- Input

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == InputConstants.MOUSE_BUTTON_LEFT
              && getInterface().getSelfie().isInSelfieMode()
              && Minecrft.options().keySprint.isDown) {
            getInterface().getSelfie().rotateCamera(-dragX, -dragY, true);
            return true;
        }

        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }
}
