package io.github.mortuusars.exposure.client.gui.screen.camera;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import io.github.mortuusars.exposure.Config;
import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.client.gui.screen.ItemListScreen;
import io.github.mortuusars.exposure.client.gui.screen.element.ToggleImageButton;
import io.github.mortuusars.exposure.client.gui.screen.widget.CameraPartWidget;
import io.github.mortuusars.exposure.client.gui.screen.widget.FilterCameraPartWidget;
import io.github.mortuusars.exposure.client.input.Keyboard;
import io.github.mortuusars.exposure.data.Filters;
import io.github.mortuusars.exposure.data.Lenses;
import io.github.mortuusars.exposure.world.inventory.CameraConfigurationMenu;
import io.github.mortuusars.exposure.world.inventory.slot.CameraAttachmentSlot;
import io.github.mortuusars.exposure.world.item.camera.CameraAttachment;
import io.github.mortuusars.mortaar.client.Minecrft;
import io.github.mortuusars.mortaar.client.gui.Sprites;
import io.github.mortuusars.mortaar.util.Pos2i;
import io.github.mortuusars.mortaar.util.supporter.Supporters;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.StreamSupport;

public class CameraConfigurationScreen extends ExtendedContainerScreen<CameraConfigurationMenu> {
    public static final ResourceLocation TEXTURE = Exposure.resource("textures/gui/camera_configuration.png");

    public static final ResourceLocation FILM_SLOT_PLACEHOLDER_SPRITE =
          Exposure.resource("camera_attachments/slot_placeholder_film");
    public static final ResourceLocation FLASH_OR_MUFFLING_SLOT_PLACEHOLDER_SPRITE =
          Exposure.resource("camera_attachments/slot_placeholder_flash_or_muffling");
    public static final ResourceLocation LENS_SLOT_PLACEHOLDER_SPRITE =
          Exposure.resource("camera_attachments/slot_placeholder_lens");
    public static final ResourceLocation FILTER_SLOT_PLACEHOLDER_SPRITE =
          Exposure.resource("camera_attachments/slot_placeholder_filter");

    public static final WidgetSprites PART_FILM_SPRITES =
          Sprites.normalAndHighlighted(Exposure.resource("camera_attachments/parts/part_film"));
    public static final WidgetSprites PART_BODY_SPRITES =
          Sprites.normalAndHighlighted(Exposure.resource("camera_attachments/parts/part_body"));
    public static final WidgetSprites PART_VIEWFINDER_SPRITES =
          Sprites.normalAndHighlighted(Exposure.resource("camera_attachments/parts/part_viewfinder"));
    public static final WidgetSprites PART_SHUTTER_SPEED_DIAL_SPRITES =
          Sprites.normalAndHighlighted(Exposure.resource("camera_attachments/parts/part_shutter_speed_dial"));
    public static final WidgetSprites PART_SELF_TIMER_SPRITES =
          Sprites.normalAndHighlighted(Exposure.resource("camera_attachments/parts/part_self_timer"));
    public static final WidgetSprites PART_RELEASE_BUTTON_SPRITES =
          Sprites.normalAndHighlighted(Exposure.resource("camera_attachments/parts/part_release_button"));
    public static final WidgetSprites PART_FLASH_SPRITES =
          Sprites.normalAndHighlighted(Exposure.resource("camera_attachments/parts/part_flash"));
    public static final WidgetSprites PART_MUFFLING_SPRITES =
          Sprites.normalAndHighlighted(Exposure.resource("camera_attachments/parts/part_muffling"));
    public static final WidgetSprites PART_LENS_BUILT_IN_SPRITES =
          Sprites.normalAndHighlighted(Exposure.resource("camera_attachments/parts/part_lens_built_in"));
    public static final WidgetSprites PART_LENS_ATTACHED_SPRITES =
          Sprites.normalAndHighlighted(Exposure.resource("camera_attachments/parts/part_lens_attached"));
    public static final WidgetSprites PART_FILTER_BUILT_IN_SPRITES =
          Sprites.normalAndHighlighted(Exposure.resource("camera_attachments/parts/part_filter_built_in"));
    public static final WidgetSprites PART_FILTER_ATTACHED_SPRITES =
          Sprites.normalAndHighlighted(Exposure.resource("camera_attachments/parts/part_filter_attached"));

    public static final WidgetSprites SKIN_REGULAR_BUTTON_SPRITES =
          Sprites.threeStates(Exposure.resource("camera_attachments/regular"));
    public static final WidgetSprites SKIN_GOLD_BUTTON_SPRITES =
          Sprites.threeStates(Exposure.resource("camera_attachments/gold"));

    protected long lastHoveredPartChange = -1L;

    protected final Player player;

    protected CameraPartWidget filmPart;
    protected CameraPartWidget bodyPart;
    protected CameraPartWidget flashPart;
    protected CameraPartWidget mufflingPart;
    protected CameraPartWidget lensBuiltInPart;
    protected CameraPartWidget lensAttachedPart;
    protected CameraPartWidget filterBuiltInPart;
    protected CameraPartWidget filterAttachedPart;

    protected float grayedOutOpacity = 0f;
    protected boolean hasHoveredOverPart;

    public CameraConfigurationScreen(CameraConfigurationMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, TEXTURE);
        this.player = playerInventory.player;
    }

    @Override
    protected void init() {
        this.imageHeight = 185;
        inventoryLabelY = this.imageHeight - 94;
        super.init();

        filmPart = new CameraPartWidget(PART_FILM_SPRITES, getLeftPos() + 3, getTopPos() + 3, 170, 99,
              Component.translatable("gui.exposure.camera_configuration.part.film.tooltip"));
        filmPart.setShape(List.of(
              new Pos2i(46, 30),
              new Pos2i(72, 17),
              new Pos2i(77, 17),
              new Pos2i(86, 22),
              new Pos2i(59, 36),
              new Pos2i(59, 68),
              new Pos2i(58, 68),
              new Pos2i(46, 62),
              new Pos2i(46, 49),
              new Pos2i(44, 48),
              new Pos2i(44, 39),
              new Pos2i(46, 38)
        ));
        filmPart.setOnPressAction(() -> ItemListScreen.show(
              Component.translatable("gui.exposure.film_rolls"), Exposure.Tags.Items.FILM_ROLLS));
        filmPart.setCustomTooltip(Component.translatable("gui.exposure.camera_configuration.part.film.tooltip"));
        addRenderableWidget(filmPart);

        bodyPart = new CameraPartWidget(PART_BODY_SPRITES, getLeftPos() + 3, getTopPos() + 3, 170, 99,
              Component.translatable("gui.exposure.camera_configuration.part.body.tooltip"));
        bodyPart.setShape(List.of(
              new Pos2i(59, 36),
              new Pos2i(86, 22),
              new Pos2i(87, 22),
              new Pos2i(114, 36),
              new Pos2i(114, 47),
              new Pos2i(109, 44),
              new Pos2i(108, 44),
              new Pos2i(91, 53),
              new Pos2i(91, 75),
              new Pos2i(96, 77),
              new Pos2i(87, 82),
              new Pos2i(86, 82),
              new Pos2i(59, 68)
        ));

        List<ItemStack> bodyStacks = new ArrayList<>();
        bodyStacks.addAll(StreamSupport.stream(
              BuiltInRegistries.ITEM.getTagOrEmpty(Exposure.Tags.Items.MUFFLING).spliterator(), false).map(ItemStack::new).toList());
        bodyStacks.addAll(StreamSupport.stream(
              BuiltInRegistries.ITEM.getTagOrEmpty(Exposure.Tags.Items.FLASHES).spliterator(), false).map(ItemStack::new).toList());
        bodyPart.setOnPressAction(() -> ItemListScreen.show(
              Component.translatable("gui.exposure.body_attachments"), bodyStacks));
        bodyPart.setCustomTooltip(Component.translatable("gui.exposure.camera_configuration.part.body.tooltip"));
        addRenderableWidget(bodyPart);

        CameraPartWidget viewfinderPart = new CameraPartWidget(PART_VIEWFINDER_SPRITES, getLeftPos() + 3, getTopPos() + 3, 170, 99,
              Component.translatable("gui.exposure.camera_configuration.part.viewfinder.tooltip"));
        viewfinderPart.setShape(List.of(
              new Pos2i(64, 36),
              new Pos2i(88, 24),
              new Pos2i(89, 24),
              new Pos2i(108, 34),
              new Pos2i(108, 35),
              new Pos2i(87, 46),
              new Pos2i(85, 46)
        ));
        Component controlsKey = Keyboard.getCameraControlsKeyMapping().getTranslatedKeyMessage().copy().withStyle(ChatFormatting.GRAY);
        Component middleClick = Config.Client.VIEWFINDER_MIDDLE_CLICK_CONTROLS.get()
              ? Component.translatable("gui.exposure.camera_configuration.part.viewfinder.tooltip.or_middle_click")
              : Component.empty();
        Component selfieKey = Minecrft.options().keyTogglePerspective.getTranslatedKeyMessage().copy().withStyle(ChatFormatting.GRAY);
        Component sprintKey = Minecrft.options().keySprint.getTranslatedKeyMessage().copy().withStyle(ChatFormatting.GRAY);
        viewfinderPart.setCustomTooltip(Component.translatable(
              "gui.exposure.camera_configuration.part.viewfinder.tooltip", controlsKey, middleClick, selfieKey, sprintKey));
        addRenderableWidget(viewfinderPart);

        CameraPartWidget shutterSpeedDialPart = new CameraPartWidget(PART_SHUTTER_SPEED_DIAL_SPRITES, getLeftPos() + 3, getTopPos() + 3, 170, 99,
              Component.translatable("gui.exposure.camera_configuration.part.shutter_speed_dial.tooltip"));
        shutterSpeedDialPart.setShape(List.of(
              new Pos2i(65, 47),
              new Pos2i(69, 45),
              new Pos2i(70, 45),
              new Pos2i(80, 50),
              new Pos2i(80, 63),
              new Pos2i(76, 65),
              new Pos2i(75, 65),
              new Pos2i(65, 60)
        ));
        shutterSpeedDialPart.setCustomTooltip(Component.translatable("gui.exposure.camera_configuration.part.shutter_speed_dial.tooltip"));
        addRenderableWidget(shutterSpeedDialPart);

        CameraPartWidget selfTimerPart = new CameraPartWidget(PART_SELF_TIMER_SPRITES, getLeftPos() + 3, getTopPos() + 3, 170, 99,
              Component.translatable("gui.exposure.camera_configuration.part.self_timer.tooltip"));
        selfTimerPart.setShape(List.of(
              new Pos2i(76, 69),
              new Pos2i(85, 73),
              new Pos2i(85, 79),
              new Pos2i(81, 81),
              new Pos2i(73, 78),
              new Pos2i(73, 72)
        ));
        MutableComponent selfTimerTooltip = Component.translatable("gui.exposure.camera_configuration.part.self_timer.tooltip",
              Config.Server.TIMER_ATTRACTS_MOB_ATTENTION.get()
                    ? Component.translatable("gui.exposure.camera_configuration.part.self_timer_attention.tooltip")
                    : Component.empty());
        selfTimerPart.setCustomTooltip(selfTimerTooltip);
        addRenderableWidget(selfTimerPart);

        CameraPartWidget releaseButtonPart = new CameraPartWidget(PART_RELEASE_BUTTON_SPRITES, getLeftPos() + 3, getTopPos() + 3, 170, 99,
              Component.translatable("gui.exposure.camera_configuration.part.release_button.tooltip"));
        releaseButtonPart.setShape(List.of(
              new Pos2i(86, 73),
              new Pos2i(93, 73),
              new Pos2i(93, 80),
              new Pos2i(86, 80)
        ));
        releaseButtonPart.setOnPressAction(this::openWikiUrl);
        releaseButtonPart.setCustomTooltip(Component.translatable("gui.exposure.camera_configuration.part.release_button.tooltip"));
        addRenderableWidget(releaseButtonPart);

        flashPart = new CameraPartWidget(PART_FLASH_SPRITES, getLeftPos() + 3, getTopPos() + 3, 170, 99,
              Component.translatable("gui.exposure.camera_configuration.part.flash.tooltip"));
        flashPart.setShape(List.of(
              new Pos2i(90, 24),
              new Pos2i(111, 14),
              new Pos2i(113, 14),
              new Pos2i(126, 21),
              new Pos2i(126, 44),
              new Pos2i(117, 48),
              new Pos2i(114, 47),
              new Pos2i(114, 36)
        ));
        flashPart.setCustomTooltip(Component.translatable("gui.exposure.camera_configuration.part.flash.tooltip"));
        addRenderableWidget(flashPart);

        mufflingPart = new CameraPartWidget(PART_MUFFLING_SPRITES, getLeftPos() + 3, getTopPos() + 3, 170, 99,
              Component.translatable("gui.exposure.camera_configuration.part.muffling.tooltip"));
        mufflingPart.setShape(List.of(
              new Pos2i(81, 19),
              new Pos2i(87, 13),
              new Pos2i(97, 15),
              new Pos2i(97, 15),
              new Pos2i(112, 26),
              new Pos2i(112, 35)
        ));
        mufflingPart.setCustomTooltip(Component.translatable("gui.exposure.camera_configuration.part.muffling.tooltip"));
        addRenderableWidget(mufflingPart);

        lensBuiltInPart = new CameraPartWidget(PART_LENS_BUILT_IN_SPRITES, getLeftPos() + 3, getTopPos() + 3, 170, 99,
              Component.translatable("gui.exposure.camera_configuration.part.lens.tooltip"));
        lensBuiltInPart.setShape(List.of(
              new Pos2i(91, 52),
              new Pos2i(108, 44),
              new Pos2i(118, 49),
              new Pos2i(118, 70),
              new Pos2i(100, 79),
              new Pos2i(91, 75)
        ));
        lensBuiltInPart.setOnPressAction(() -> ItemListScreen.show(Component.translatable("gui.exposure.lenses"), Exposure.Tags.Items.LENSES));
        lensBuiltInPart.setCustomTooltip(Component.translatable("gui.exposure.camera_configuration.part.lens.tooltip"));
        addRenderableWidget(lensBuiltInPart);

        lensAttachedPart = new CameraPartWidget(PART_LENS_ATTACHED_SPRITES, getLeftPos() + 3, getTopPos() + 3, 170, 99,
              Component.translatable("gui.exposure.camera_configuration.part.lens.tooltip"));
        lensAttachedPart.setShape(List.of(
              new Pos2i(91, 52),
              new Pos2i(108, 44),
              new Pos2i(109, 44),
              new Pos2i(126, 52),
              new Pos2i(126, 74),
              new Pos2i(108, 83),
              new Pos2i(91, 75)
        ));
        lensAttachedPart.setOnPressAction(() -> ItemListScreen.show(
              Component.translatable("gui.exposure.lenses"), Exposure.Tags.Items.LENSES));
        lensAttachedPart.setCustomTooltip(Component.translatable("gui.exposure.camera_configuration.part.lens.tooltip"));
        addRenderableWidget(lensAttachedPart);

        filterBuiltInPart = new FilterCameraPartWidget(PART_FILTER_BUILT_IN_SPRITES, getLeftPos() + 3, getTopPos() + 3, 170, 99,
              Component.translatable("gui.exposure.camera_configuration.part.filter.tooltip"),
              () -> Filters.of(Minecrft.registryAccess(), getMenu().getSlot(3).getItem()),
              85, 40, 48, 48);
        filterBuiltInPart.setShape(List.of(
              new Pos2i(101, 58),
              new Pos2i(116, 52),
              new Pos2i(116, 69),
              new Pos2i(101, 75)
        ));
        filterBuiltInPart.setOnPressAction(() -> ItemListScreen.show(
              Component.translatable("gui.exposure.filters"), Exposure.Tags.Items.FILTERS));
        filterBuiltInPart.setCustomTooltip(Component.translatable("gui.exposure.camera_configuration.part.filter.tooltip"));
        addRenderableWidget(filterBuiltInPart);

        filterAttachedPart = new FilterCameraPartWidget(PART_FILTER_ATTACHED_SPRITES, getLeftPos() + 3, getTopPos() + 3, 170, 99,
              Component.translatable("gui.exposure.camera_configuration.part.filter.tooltip"),
              () -> Filters.of(Minecrft.registryAccess(), getMenu().getSlot(3).getItem()),
              85 + 8, 40 + 4, 48, 48);
        filterAttachedPart.setShape(List.of(
              new Pos2i(109, 62),
              new Pos2i(124, 56),
              new Pos2i(124, 73),
              new Pos2i(109, 79)
        ));
        filterAttachedPart.setOnPressAction(() -> ItemListScreen.show(
              Component.translatable("gui.exposure.filters"), Exposure.Tags.Items.FILTERS));
        filterAttachedPart.setCustomTooltip(Component.translatable("gui.exposure.camera_configuration.part.filter.tooltip"));
        addRenderableWidget(filterAttachedPart);

        if (Supporters.isEligibleForGoldenRewards(Minecrft.playerOrThrow().getUUID())) {
            ToggleImageButton button = new ToggleImageButton(leftPos + 8, topPos + 18, 7, 7,
                  SKIN_GOLD_BUTTON_SPRITES, SKIN_REGULAR_BUTTON_SPRITES, this::changeSkin);
            button.setState(getMenu().getItemAccess().getStack().getOrDefault(Exposure.DataComponents.CAMERA_GOLD, false));
            button.setTooltip(Tooltip.create(Component.translatable("gui.exposure.camera_configuration.change_skin")));
            addRenderableWidget(button);
        }
    }

    @Override
    protected void updateWidgets() {
        boolean flashAttached = CameraAttachment.FLASH.accepts(getMenu().getSlot(1).getItem());
        flashPart.active = flashAttached;
        flashPart.visible = flashAttached;

        boolean mufflingAttached = CameraAttachment.MUFFLING.accepts(getMenu().getSlot(1).getItem());
        mufflingPart.active = mufflingAttached;
        mufflingPart.visible = mufflingAttached;

        boolean lensAttached = getMenu().getSlot(2).hasItem();
        lensBuiltInPart.active = !lensAttached;
        lensBuiltInPart.visible = !lensAttached;
        filterBuiltInPart.active = !lensAttached;
        filterBuiltInPart.visible = !lensAttached;
        lensAttachedPart.active = lensAttached;
        lensAttachedPart.visible = lensAttached;
        filterAttachedPart.active = lensAttached;
        filterAttachedPart.visible = lensAttached;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        chooseHoveredPart();
        super.render(graphics, mouseX, mouseY, partialTick);
        renderGrayedOutPartOverlay(graphics, mouseX, mouseY, partialTick);
    }

    protected void chooseHoveredPart() {
        @Nullable CameraPartWidget hoveredPart = null;

        // Choosing the topmost part (by going from last to first) to prevent selecting more than one (when parts are overlapping):
        for (int i = renderables.size() - 1; i >= 0; i--) {
            if (renderables.get(i) instanceof CameraPartWidget part && part.isActive() && part.visible && part.isMouseOverShape()) {
                hoveredPart = part;
                break;
            }
        }

        // Highlight the part if hovering over its slot:
        if (hoveredPart == null && hoveredSlot instanceof CameraAttachmentSlot attachmentSlot) {
            hoveredPart = switch (attachmentSlot.getContainerSlot()) {
                case 0 -> filmPart;
                case 1 -> {
                    if (CameraAttachment.FLASH.accepts(attachmentSlot.getItem())) yield flashPart;
                    if (CameraAttachment.MUFFLING.accepts(attachmentSlot.getItem())) yield mufflingPart;
                    else yield bodyPart;
                }
                case 2 -> attachmentSlot.hasItem() ? lensAttachedPart : lensBuiltInPart;
                case 3 -> {
                    boolean lensAttached = getMenu().getSlot(2).hasItem();
                    yield lensAttached ? filterAttachedPart : filterBuiltInPart;
                }
                default -> null;
            };
        }

        // Properly handle keyboard focusing with tab or arrow keys
        if (hoveredPart == null && getFocused() instanceof CameraPartWidget focusedPart) {
            hoveredPart = focusedPart;
        }

        // Time check is to prevent flickering when moving the mouse over diagonal edges of the part shape:
        if (!CameraPartWidget.hovered.refersTo(hoveredPart) && Util.getMillis() - lastHoveredPartChange > 50) {
            CameraPartWidget.hovered = new WeakReference<>(hoveredPart);
            lastHoveredPartChange = Util.getMillis();
            if (!CameraPartWidget.hovered.refersTo(null)) {
                Minecrft.get().getSoundManager().play(SimpleSoundInstance.forUI(Exposure.SoundEvents.CAMERA_LENS_CLICK.get(), 1f, 0.75f));
            }
        }
    }

    protected void renderGrayedOutPartOverlay(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (!CameraPartWidget.hovered.refersTo(null)) {
            grayedOutOpacity = Mth.clamp(grayedOutOpacity + partialTick / 2, 0, 1);
        } else {
            grayedOutOpacity = Mth.clamp(grayedOutOpacity - partialTick / 2, 0, 1);
        }

        if (grayedOutOpacity > 0) {
            int color = FastColor.ARGB32.color((int) (grayedOutOpacity * 127), 0xC6C6C6);
            graphics.fill(getLeftPos() + 30, getTopPos() + 14, getLeftPos() + 30 + 116, getTopPos() + 14 + 74,
                  0, color);
        }
    }

    @Override
    protected void renderSlotPlaceholders(@NotNull GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.enableBlend();
        renderSlotPlaceholder(graphics, getMenu().getSlot(0), FILM_SLOT_PLACEHOLDER_SPRITE);
        renderSlotPlaceholder(graphics, getMenu().getSlot(1), FLASH_OR_MUFFLING_SLOT_PLACEHOLDER_SPRITE);
        renderSlotPlaceholder(graphics, getMenu().getSlot(2), LENS_SLOT_PLACEHOLDER_SPRITE);
        renderSlotPlaceholder(graphics, getMenu().getSlot(3), FILTER_SLOT_PLACEHOLDER_SPRITE);
    }

    @Override
    public @NotNull List<Component> getTooltipFromContainerItem(ItemStack stack) {
        List<Component> tooltip = super.getTooltipFromContainerItem(stack);

        Lenses.getFocalRange(Minecrft.registryAccess(), stack)
              .ifPresent(focalRange -> tooltip.add(Component.translatable("gui.exposure.camera_controls.focal_range", focalRange.getSerializedName())
                    .withStyle(ChatFormatting.GOLD)));

        Filters.of(Minecrft.registryAccess(), stack).filter(f -> Minecrft.options().advancedItemTooltips).ifPresent(filter ->
              tooltip.add(Component.literal(filter.shader().toString()).withStyle(ChatFormatting.GRAY)));

        return tooltip;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == InputConstants.KEY_F1) {
            openWikiUrl();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    // --

    protected void openWikiUrl() {
        ConfirmLinkScreen.confirmLinkNow(this, "https://moddedmc.wiki/project/exposure");
    }

    protected void changeSkin(boolean gold) {
        int buttonId = gold
              ? CameraConfigurationMenu.SKIN_GOLD_BUTTON_ID
              : CameraConfigurationMenu.SKIN_REGULAR_BUTTON_ID;
        Minecrft.gameModeOrThrow().handleInventoryButtonClick(getMenu().containerId, buttonId);
    }
}
