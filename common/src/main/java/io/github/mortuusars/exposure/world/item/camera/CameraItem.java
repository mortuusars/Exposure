package io.github.mortuusars.exposure.world.item.camera;

import com.google.common.base.Preconditions;
import io.github.mortuusars.exposure.*;
import io.github.mortuusars.exposure.data.*;
import io.github.mortuusars.exposure.world.camera.component.FlashMode;
import io.github.mortuusars.exposure.world.entity.stand.FlashStand;
import io.github.mortuusars.exposure.world.entity.viewfinder.CameraHolder;
import io.github.mortuusars.exposure.world.entity.viewfinder.CameraControlledViewfinderInHand;
import io.github.mortuusars.exposure.world.entity.viewfinder.ViewfinderOperator;
import io.github.mortuusars.exposure.world.inventory.tooltip.CameraTooltip;
import io.github.mortuusars.mortaar.util.color.Color;
import io.github.mortuusars.exposure.world.camera.*;
import io.github.mortuusars.exposure.world.camera.capture.CaptureType;
import io.github.mortuusars.exposure.world.camera.component.FocalRange;
import io.github.mortuusars.exposure.world.camera.component.SelfTimer;
import io.github.mortuusars.exposure.world.camera.component.ShutterSpeed;
import io.github.mortuusars.exposure.world.camera.capture.CaptureParameters;
import io.github.mortuusars.exposure.world.camera.capture.Projection;
import io.github.mortuusars.exposure.world.camera.film.properties.FilmProperties;
import io.github.mortuusars.exposure.world.camera.frame.*;
import io.github.mortuusars.exposure.world.entity.stand.CameraStand;
import io.github.mortuusars.exposure.world.item.FilmRollItem;
import io.github.mortuusars.exposure.world.item.InterplanarProjectorItem;
import io.github.mortuusars.exposure.world.item.SensitiveFilmItem;
import io.github.mortuusars.exposure.world.item.component.StoredItemStack;
import io.github.mortuusars.exposure.world.inventory.CameraInHandAttachmentsMenu;
import io.github.mortuusars.mortaar.network.Packets;
import io.github.mortuusars.exposure.network.packet.clientbound.ClientboundCaptureStartPacket;
import io.github.mortuusars.exposure.server.CameraInstance;
import io.github.mortuusars.exposure.server.CameraInstances;
import io.github.mortuusars.exposure.world.level.LevelUtil;
import io.github.mortuusars.exposure.world.level.storage.ExposureIdentifier;
import io.github.mortuusars.exposure.util.*;
import io.github.mortuusars.exposure.world.sound.Sound;
import io.github.mortuusars.mortaar.Platform;
import io.github.mortuusars.mortaar.world.item.ApplicationTargetItem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class CameraItem extends Item implements ApplicationTargetItem {
    public static final int BASE_COOLDOWN = 2;
    public static final int PROJECT_COOLDOWN = 20;

    public CameraSound viewfinderOpenSound = new CameraSound(
          Exposure.SoundEvents.CAMERA_VIEWFINDER_OPEN, Exposure.SoundEvents.CAMERA_VIEWFINDER_OPEN_MUFFLED);
    public CameraSound viewfinderCloseSound = new CameraSound(
          Exposure.SoundEvents.CAMERA_VIEWFINDER_CLOSE, Exposure.SoundEvents.CAMERA_VIEWFINDER_CLOSE_MUFFLED);
    public CameraSound releaseButtonSound = new CameraSound(
          Exposure.SoundEvents.CAMERA_RELEASE_BUTTON_CLICK, Exposure.SoundEvents.CAMERA_RELEASE_BUTTON_CLICK_MUFFLED);

    protected Shutter shutter;
    protected Timer timer;
    protected Flash flash;
    protected List<CameraAttachment<?>> attachments;
    protected List<ShutterSpeed> availableShutterSpeeds;

    public CameraItem(Properties properties) {
        super(properties);
        this.shutter = createShutter();
        this.timer = createTimer();
        this.flash = createFlash();
        this.attachments = defineAttachments();
        this.availableShutterSpeeds = defineShutterSpeeds();
    }

    protected Shutter createShutter() {
        return new Shutter(this);
    }

    protected Timer createTimer() {
        return new Timer(this);
    }

    protected Flash createFlash() {
        return new Flash();
    }

    protected @NotNull List<CameraAttachment<?>> defineAttachments() {
        return List.of(CameraAttachment.FILM, CameraAttachment.FLASH, CameraAttachment.LENS, CameraAttachment.FILTER);
    }

    protected List<ShutterSpeed> defineShutterSpeeds() {
        return List.of(
              new ShutterSpeed("1/500"),
              new ShutterSpeed("1/250"),
              new ShutterSpeed("1/125"),
              new ShutterSpeed("1/60"),
              new ShutterSpeed("1/30"),
              new ShutterSpeed("1/15"),
              new ShutterSpeed("1/8"),
              new ShutterSpeed("1/4"),
              new ShutterSpeed("1/2"),
              new ShutterSpeed("1\"")
        );
    }

    public boolean hasAttachmentsMenu() {
        return true;
    }

    // --

    public Shutter getShutter() {
        return shutter;
    }

    public Timer getTimer() {
        return timer;
    }

    public Flash getFlash() {
        return flash;
    }

    // --

    public boolean isMuffled(ItemStack stack) {
        return CameraAttachment.MUFFLING.isPresent(stack);
    }

    public boolean hasFlash(ItemStack cameraStack) {
        return CameraAttachment.FLASH.isPresent(cameraStack);
    }

    public boolean shouldFlashFire(ItemStack camera, int lightLevel) {
        return switch (Exposure.CameraSettings.FLASH_MODE.getOrDefault(camera)) {
            case ON -> true;
            case AUTO -> lightLevel < 8;
            case REMOTE, OFF -> false;
        };
    }

    protected FlashResult handleFlash(ServerPlayer executingPlayer, ItemStack stack, int lightLevel, Entity cameraHolder) {
        // Light direction gets narrower and hits further when camera is zoomed in
        // Using an actual FOV, as CameraSettings#ZOOM is dependent on the lens, and is not reliable in this case
        double fov = getFov(executingPlayer.level(), stack);
        // >=90 -> 0
        // <=40 -> 1
        double beamFocus = Mth.clamp(Mth.map(fov, 40.0, 90.0, 1.0, 0.0), 0.0, 1.0);

        List<FlashSource> flashSources = new ArrayList<>();

        boolean firedFromCamera = shouldFlashFire(stack, lightLevel)
              && getFlash().fire(
              executingPlayer.serverLevel(),
              cameraHolder.getEyePosition().add(0, getYPositionOffset(stack), 0),
              cameraHolder.getLookAngle(),
              executingPlayer,
              cameraHolder,
              45 - (22.5 * beamFocus),
              20 + (16 * beamFocus)
        );

        if (firedFromCamera) {
            flashSources.add(new FlashSource(
                  cameraHolder.getEyePosition().add(0, getYPositionOffset(stack), 0),
                  cameraHolder.getLookAngle(),
                  cameraHolder.getId()));
            executingPlayer.awardStat(Exposure.Stats.FLASHES_TRIGGERED.get());
        }

        if (firedFromCamera || Exposure.CameraSettings.FLASH_MODE.getOrDefault(stack) == FlashMode.REMOTE) {
            List<FlashStand> nearbyStands = executingPlayer.level().getEntitiesOfClass(
                  FlashStand.class, new AABB(cameraHolder.blockPosition()).inflate(64));

            for (FlashStand flashStand : nearbyStands) {
                if (flashSources.size() > 8) break;
                if (!flashStand.isPrimed()) continue;

                float distance = cameraHolder.distanceTo(flashStand);
                if (distance > 64)
                    continue;
                if (distance > 32
                      && (!LevelUtil.hasLineOfSight(cameraHolder, flashStand)
                      || !Vec3Util.isInPeripheral(cameraHolder, flashStand, 80)))
                    continue;
                if (distance > 16
                      && !Vec3Util.isInPeripheral(cameraHolder, flashStand, 80))
                    continue;

                if (flashStand.activate(executingPlayer)) {
                    executingPlayer.awardStat(Exposure.Stats.FLASHES_TRIGGERED.get());
                    flashSources.add(new FlashSource(flashStand.getEyePosition(), flashStand.getLookAngle(), flashStand.getId()));
                }
            }
        }

        return new FlashResult(firedFromCamera, flashSources);
    }

    public List<ShutterSpeed> getAvailableShutterSpeeds() {
        return availableShutterSpeeds;
    }

    public List<CameraAttachment<?>> getAttachments() {
        return attachments;
    }

    public CameraAttachment<?> getFilmAttachment() {
        return CameraAttachment.FILM;
    }

    public @NotNull FilmProperties getFilmProperties(ItemStack stack) {
        ItemStack filmStack = getFilmAttachment().get(stack).getForReading();
        if (!(filmStack.getItem() instanceof SensitiveFilmItem filmItem)) {
            throw new IllegalStateException("Cannot take a photo without SensitiveFilmItem in the camera. stack: " + stack);
        }
        return filmItem.getFilmProperties(filmStack);
    }

    public ResourceLocation getCaptureType(ItemStack stack) {
        return CaptureType.CAMERA;
    }

    public float getMaxSelfieCameraDistance(ItemStack stack) {
        return (float) Config.Server.MAX_SELFIE_CAMERA_DISTANCE.getAsDouble();
    }

    public float getYPositionOffset(ItemStack stack) {
        return Config.Server.WAIST_LEVEL_VIEWFINDER.get() ? -0.35f : 0.0f;
    }

    public float getScaleOnStand() {
        return 0.9f;
    }

    public float getCropFactor() {
        return 0.875f; // Crops viewfinder border
    }

    public FocalRange getFocalRange(RegistryAccess registryAccess, ItemStack stack) {
        return CameraAttachment.LENS.map(stack, lensStack -> Lenses.getFocalRangeOrDefault(registryAccess, lensStack))
              .orElse(FocalRange.getDefault());
    }

    public double getFov(Level level, ItemStack stack) {
        double zoom = Exposure.CameraSettings.ZOOM.getOrDefault(stack);
        FocalRange focalRange = getFocalRange(level.registryAccess(), stack);
        return focalRange.fovFromZoom(zoom);
    }

    /**
     * Fov of what's seen when looking through viewfinder.
     */
    public double getViewfinderFov(Level level, ItemStack stack) {
        return getFov(level, stack) * getCropFactor();
    }

    public PointOfView getPointOfView(CameraHolder holder, ItemStack stack) {
        if (isInSelfieMode(stack)) {
            return PointOfView.of(holder)
                  .reverseDirection()
                  .limitMaxDistance(holder, getMaxSelfieCameraDistance(stack))
                  .rotateX(-Exposure.CameraSettings.SELFIE_ROTATION_X.getOrDefault(stack))
                  .rotateY(-Exposure.CameraSettings.SELFIE_ROTATION_Y.getOrDefault(stack));
        } else {
            PointOfView pov = PointOfView.of(holder);
            return holder instanceof CameraStand
                  ? pov
                  : pov.move(0, getYPositionOffset(stack), 0);
        }
    }

    public Optional<Filter> getFilter(RegistryAccess registryAccess, ItemStack stack) {
        return CameraAttachment.FILTER.map(stack, filter -> Filters.of(registryAccess, filter)).flatMap(Function.identity());
    }

    public Optional<ResourceLocation> getFilterLocation(RegistryAccess registryAccess, ItemStack stack) {
        return getFilter(registryAccess, stack).map(Filter::shader);
    }

    protected Optional<ColorChannel> getChromaticChannel(ItemStack stack) {
        return CameraAttachment.FILTER.map(stack, ColorChannel::fromFilterStack).orElse(Optional.empty());
    }

    protected Optional<Projection> getProjection(ItemStack stack) {
        return CameraAttachment.FILTER.map(stack, (filterItem, filterStack) ->
                    filterItem instanceof InterplanarProjectorItem projectorItem
                          ? projectorItem.getProjection(filterStack)
                          : Optional.<Projection>empty())
              .orElse(Optional.empty());
    }

    // --

    public CameraId getOrCreateId(ItemStack stack) {
        if (!stack.has(Exposure.DataComponents.CAMERA_ID)) {
            stack.set(Exposure.DataComponents.CAMERA_ID, CameraId.create());
        }
        return stack.get(Exposure.DataComponents.CAMERA_ID);
    }

    public boolean isInSelfieMode(ItemStack stack) {
        return Exposure.CameraSettings.SELFIE_MODE.getOrDefault(stack);
    }

    public boolean isViewfinderOpen(ItemStack stack) {
        return stack.getOrDefault(Exposure.DataComponents.CAMERA_ACTIVE, false);
    }

    public void setActive(ItemStack stack, boolean active) {
        stack.set(Exposure.DataComponents.CAMERA_ACTIVE, active ? true : null);
    }

    public boolean isDisassembled(ItemStack stack) {
        return stack.getOrDefault(Exposure.DataComponents.CAMERA_DISASSEMBLED, false);
    }

    public void setDisassembled(ItemStack stack, boolean disassembled) {
        stack.set(Exposure.DataComponents.CAMERA_DISASSEMBLED, disassembled ? true : null);
    }

    public long getLastActionTime(ItemStack stack) {
        return stack.getOrDefault(Exposure.DataComponents.CAMERA_LAST_ACTION_TIME, -1L);
    }

    public void setLastActionTime(ItemStack stack, long lastActionTime) {
        stack.set(Exposure.DataComponents.CAMERA_LAST_ACTION_TIME, lastActionTime >= 0 ? lastActionTime : null);
    }

    public void actionPerformed(ItemStack stack, ViewfinderOperator operator) {
        setLastActionTime(stack, operator.asOperatorEntity().level().getGameTime());
        operator.asOperatorEntity().gameEvent(GameEvent.ITEM_INTERACT_FINISH);
    }

    public void actionPerformed(ItemStack stack, Entity holder) {
        setLastActionTime(stack, holder.level().getGameTime());
        holder.gameEvent(GameEvent.ITEM_INTERACT_FINISH);
    }

    public void openViewfinder(Entity operator, Entity holder, ItemStack stack) {
        setActive(stack, true);
        setDisassembled(stack, false);
        playSidedSound(holder, stack, viewfinderOpenSound, 1, 1, 0.2f);
        //TODO: game event?
    }

    public void closeViewfinder(Entity operator, Entity holder, ItemStack stack) {
        setActive(stack, false);
        Exposure.CameraSettings.SELFIE_MODE.set(stack, false);
        playSidedSound(holder, stack, viewfinderCloseSound, 1, 1, 0.2f);
        //TODO: game event?
    }

    public int calculateCooldownAfterShot(ItemStack stack, CaptureParameters captureParameters) {
        if (captureParameters.projection().isPresent()) return PROJECT_COOLDOWN;
        //Ticks
        if (captureParameters.flash().wasUsed()) return getFlash().cooldown;
        return BASE_COOLDOWN;
    }

    // --

    @Override
    public boolean canApplyCarried(Player player, AbstractContainerMenu menu, Slot slot, ItemStack carried) {
        for (CameraAttachment<?> attachment : getAttachments()) {
            if (attachment.matches(carried) && (attachment.isEmpty(slot.getItem()) || carried.getCount() == 1)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public @NotNull Optional<TooltipComponent> getTooltipImage(@NotNull ItemStack stack) {
        return Optional.of(new CameraTooltip(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> components, TooltipFlag tooltipFlag) {
        if (Config.Client.CAMERA_SHOW_FILM_FRAMES_IN_TOOLTIP.get()) {
            CameraAttachment.FILM.ifPresent(stack, (filmItem, filmStack) -> {
                int exposed = filmItem.getStoredFramesCount(filmStack);
                int max = filmItem.getMaxFrameCount(filmStack);
                components.add(Component.translatable("item.exposure.camera.tooltip.film_roll_frames", exposed, max));
            });
        }

        if (Config.Client.CAMERA_SHOW_TOOLTIP_DETAILS.get()) {
            if (!Screen.hasShiftDown()) {
                components.add(Component.translatable("tooltip.exposure.hold_for_details"));
                return;
            }

            if (stack.getEntityRepresentation() instanceof CameraStand) {
                components.add(Component.translatable("item.exposure.camera.tooltip.details_attachments_screen_on_stand"));
                components.add(Component.translatable("item.exposure.camera.tooltip.details_hotswap_on_stand"));
            } else {
                components.add(Component.translatable("item.exposure.camera.tooltip.details_attachments_screen"));
                components.add(Component.translatable("item.exposure.camera.tooltip.details_hotswap"));
            }
        }
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack otherStack, Slot slot, ClickAction action, Player player, SlotAccess access) {
        if (action != ClickAction.SECONDARY) return false;

        if (getShutter().isOpen(stack)) {
            player.playSound(Exposure.SoundEvents.CAMERA_LENS_CLICK.get(), 0.9f, 1f); // TODO: sound
            player.displayClientMessage(Component.translatable("item.exposure.camera.camera_attachments.fail.shutter_open")
                  .withStyle(ChatFormatting.RED), true);
            return true;
        }

        return hotswap(player, stack, otherStack, access) != InteractionResult.PASS;
    }

    public InteractionResult handleStandSneakInteraction(CameraStand stand, Player player, InteractionHand hand, ItemStack cameraStack) {
        ItemStack itemInHand = player.getItemInHand(hand);
        int slot = hand == InteractionHand.OFF_HAND ? Inventory.SLOT_OFFHAND : player.getInventory().selected;
        SlotAccess access = SlotAccess.forContainer(player.getInventory(), slot);
        return hotswap(stand, cameraStack, itemInHand, access);
    }

    protected InteractionResult hotswap(CameraHolder holder, ItemStack stack, ItemStack otherStack, SlotAccess access) {
        for (CameraAttachment<?> attachment : getAttachments()) {
            StoredItemStack storedStack = attachment.get(stack);
            int maxCount = attachment.maxCount().get();

            // Remove
            if (otherStack.isEmpty()) {
                if (storedStack.isEmpty()) continue;

                access.set(storedStack.getCopy());
                attachment.set(stack, ItemStack.EMPTY);
                attachment.playRemoveSoundSided(holder.asHolderEntity());
                return InteractionResult.SUCCESS;
            }

            if (attachment.matches(otherStack)) {
                // Insertion
                if (storedStack.isEmpty() || ItemStack.isSameItemSameComponents(storedStack.getForReading(), otherStack)) {
                    int availableCount = Math.max(0, maxCount - storedStack.getForReading().getCount());
                    if (availableCount == 0) {
                        holder.asHolderEntity().playSound(Exposure.SoundEvents.CAMERA_LENS_CLICK.get(), 0.9f, 1f);
                        return InteractionResult.FAIL; // No space
                    }

                    ItemStack insertedStack = otherStack.split(availableCount);
                    insertedStack.setCount(insertedStack.getCount() + storedStack.getForReading().getCount());
                    attachment.set(stack, insertedStack);
                    access.set(otherStack);
                    attachment.playInsertSoundSided(holder.asHolderEntity());
                    return InteractionResult.SUCCESS;
                }

                // Swap

                if (otherStack.getCount() > maxCount) {
                    holder.asHolderEntity().playSound(Exposure.SoundEvents.CAMERA_LENS_CLICK.get(), 0.9f, 1f);
                    return InteractionResult.FAIL; // Cannot swap when holding more than can be inserted
                }

                ItemStack returnedStack = storedStack.getCopy();
                attachment.set(stack, otherStack);
                access.set(returnedStack);
                attachment.playInsertSoundSided(holder.asHolderEntity());
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    public InteractionResultHolder<ItemStack> openCameraAttachments(@NotNull Player player, ItemStack stack, boolean openedFromGUI) {
        Preconditions.checkArgument(stack.getItem() instanceof CameraItem, "%s is not a CameraItem.", stack);

        int cameraSlot = getMatchingSlotInInventory(player.getInventory(), stack);
        if (cameraSlot < 0) {
            Exposure.LOGGER.error("Cannot open camera attachments: slot index is not found for item '{}'.", stack);
            return InteractionResultHolder.fail(stack);
        }

        return openCameraAttachments(player, cameraSlot, openedFromGUI);
    }

    public InteractionResultHolder<ItemStack> openCameraAttachments(@NotNull Player player, int slotIndex, boolean openedFromGUI) {
        Preconditions.checkArgument(slotIndex >= 0,
              "slotIndex '%s' is invalid. Should be larger than 0", slotIndex);
        ItemStack stack = player.getInventory().getItem(slotIndex);
        Preconditions.checkArgument(stack.getItem() instanceof CameraItem,
              "Item in slotIndex '%s' is not a CameraItem but '%s'.", slotIndex, stack);

        if (getShutter().isOpen(stack)) {
            player.displayClientMessage(Component.translatable("item.exposure.camera.camera_attachments.fail.shutter_open")
                  .withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }

        getOrCreateId(stack);

        if (player instanceof ServerPlayer serverPlayer) {
            getTimer().stop(stack);

            MenuProvider menuProvider = new MenuProvider() {
                @Override
                public @NotNull Component getDisplayName() {
                    return stack.get(DataComponents.CUSTOM_NAME) != null
                          ? stack.getHoverName() : Component.translatable("container.exposure.camera");
                }

                @Override
                public @NotNull AbstractContainerMenu createMenu(int containerId, @NotNull Inventory playerInventory, @NotNull Player player) {
                    return new CameraInHandAttachmentsMenu(containerId, playerInventory, slotIndex, openedFromGUI);
                }
            };

            Platform.openMenu(serverPlayer, menuProvider, buffer -> {
                buffer.writeInt(slotIndex);
                buffer.writeBoolean(openedFromGUI);
            });
        }

        setDisassembled(stack, true);
        Sound.play(player, Exposure.SoundEvents.CAMERA_DISASSEMBLED.get(), SoundSource.PLAYERS, 0.9f, 0.9f, 0.2f);

        return InteractionResultHolder.success(stack);
    }

    // --

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (entity instanceof CameraHolder holder) {
            tick(holder, stack);
        }

        if (!level.isClientSide()
              && entity instanceof ViewfinderOperator operator
              && (isViewfinderOpen(stack) || isInSelfieMode(stack))
              && (!(operator.getExposureViewfinder() instanceof CameraControlledViewfinderInHand viewfinderInHand)
              || !viewfinderInHand.getCameraId().equals(getOrCreateId(stack)))) {
            setActive(stack, false);
            Exposure.CameraSettings.SELFIE_MODE.set(stack, false);
        }
    }

    public boolean tick(CameraHolder holder, ItemStack stack) {
        Level level = holder.asHolderEntity().level();
        if (!(level instanceof ServerLevel serverLevel)) return false;

        boolean shutterStateChanged = getShutter().tick(holder, serverLevel, stack);
        boolean timerChanged = getTimer().tick(holder, serverLevel, stack);

        boolean projectionChanged = CameraInstances.getOptional(stack).map(instance -> {
            CameraInstance.ProjectionState state = instance.getProjectionState(level);
            switch (state) {
                case SUCCESSFUL, FAILED, TIMED_OUT -> {
                    handleProjectionResult(serverLevel, holder, stack, state, instance.getProjectionError(level));
                    instance.stopWaitingForProjection();
                    return true;
                }
            }
            return false;
        }).orElse(false);

        if (ExposureServer.debugHighlightEntitiesInFrame && isViewfinderOpen(stack)) {
            testEntitiesInFrame(stack, level, holder);
        }

        return shutterStateChanged || timerChanged || projectionChanged;
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (hand == InteractionHand.MAIN_HAND
              && player.getOffhandItem().getItem() instanceof CameraItem camera
              && camera.isViewfinderOpen(player.getOffhandItem())) {
            return InteractionResultHolder.pass(stack);
        }

        if (player.getExposureViewfinder() == null) {
            if (player.isSecondaryUseActive()) {
                return openCameraAttachments(player, stack, false);
            }

            if (!level.isClientSide()) {
                player.openExposureViewfinder(new CameraControlledViewfinderInHand(player, player, hand, getOrCreateId(stack)));
            }

            return InteractionResultHolder.consume(stack); // To not swing the arm
        }

        return release(player, stack);
    }

    public boolean canTakePhoto(CameraHolder holder, ItemStack stack) {
        return !isOnCooldown(holder, stack)
              && !getTimer().isTicking(holder, stack)
              && !getShutter().isOpen(stack)
              && CameraAttachment.FILM.map(stack, FilmRollItem::canAddFrame).orElse(false) // TODO: move to a method so that Instant Camera could override it
              && CameraInstances.canReleaseShutter(CameraId.ofStack(stack));
    }

    public boolean isOnCooldown(CameraHolder holder, ItemStack stack) {
        if (holder.asHolderEntity() instanceof Player player) {
            return player.getCooldowns().isOnCooldown(this);
        } else if (holder instanceof CameraStand stand) {
            return stand.isOnCooldown();
        }
        return false;
    }

    public float getCooldownPercent(CameraHolder holder, ItemStack stack) {
        if (holder.asHolderEntity() instanceof Player player) {
            return player.getCooldowns().isOnCooldown(stack.getItem())
                  ? player.getCooldowns().getCooldownPercent(stack.getItem(), 0)
                  : 0;
        } else if (holder instanceof CameraStand stand) {
            return stand.isOnCooldown()
                  ? stand.getCooldownPercent()
                  : 0;
        }
        return 0;
    }

    public @NotNull InteractionResultHolder<ItemStack> release(CameraHolder holder, ItemStack stack) {
        Entity entity = holder.asHolderEntity();
        Level level = entity.level();

        playSidedSound(entity, stack, releaseButtonSound, 1f, 1f, 0.1f);

        if (level.isClientSide || !canTakePhoto(holder, stack)) {
            return InteractionResultHolder.consume(stack);
        }

        //TODO: rewrite. it's hard to understand what it's actually doing
        if (getTimer().getEndTick(stack) != level.getGameTime()) {
            SelfTimer selfTimer = Exposure.CameraSettings.SELF_TIMER.getOrDefault(stack);
            if (selfTimer != SelfTimer.OFF) {
                getTimer().start(holder, stack, selfTimer.getTicks());
                return InteractionResultHolder.consume(stack);
            }
        }

        if (holder.getPlayerExecutingExposure() instanceof ServerPlayer executingPlayer) {
            takePhoto(holder, executingPlayer, stack);
        } else {
            Exposure.LOGGER.error("Cannot start capture: camera holder '{}' does not have valid executing player.", holder);
        }

        return InteractionResultHolder.consume(stack);
    }

    protected void takePhoto(CameraHolder holder, ServerPlayer executingPlayer, ItemStack stack) {
        ServerLevel level = executingPlayer.serverLevel();
        Entity holderEntity = holder.asHolderEntity();

        ShutterSpeed shutterSpeed = Exposure.CameraSettings.SHUTTER_SPEED.getOrDefault(stack);

        getShutter().open(holder, level, stack, shutterSpeed);

        CameraId cameraId = getOrCreateId(stack);
        String exposureId = ExposureIdentifier.createId(executingPlayer);
        int lightLevel = LevelUtil.getLightLevelAt(level, holderEntity.blockPosition());

        FlashResult flashResult = hasFlash(stack)
              ? handleFlash(executingPlayer, stack, lightLevel, holderEntity)
              : FlashResult.NOT_USED;

        CaptureParameters captureParameters = new CaptureParameters.Builder(exposureId)
              .setCameraID(cameraId)
              .setCameraHolder(holder)
              .setFov(getFov(level, stack))
              .setCropFactor(getCropFactor())
              .setFilter(getFilterLocation(level.registryAccess(), stack).orElse(null))
              .setProjection(getProjection(stack))
              .setChromaticChannel(getChromaticChannel(stack))
              .setFilmProperties(getFilmProperties(stack))
              .setFlashResult(flashResult)
              .extraData(CaptureParameters.SHUTTER_SPEED, Exposure.CameraSettings.SHUTTER_SPEED.getOrDefault(stack))
              .extraData(CaptureParameters.LIGHT_LEVEL, lightLevel)
              .build();

        if (shutterSpeed.shouldCauseTickingSound() || captureParameters.projection().isPresent()) {
            int duration = Math.max(shutterSpeed.getDurationTicks(), captureParameters.projection()
                  .map(l -> Config.Server.PROJECT_TIMEOUT_TICKS.get()).orElse(0));
            Sound.playShutterTicking(holderEntity, cameraId, duration, isMuffled(stack));
        }

        CameraInstances.createOrUpdate(cameraId, instance -> {
            int cooldown = calculateCooldownAfterShot(stack, captureParameters);
            instance.setDeferredCooldown(cooldown);

            captureParameters.projection()
                  .ifPresent(fileLoading -> instance.waitForProjection(level.getGameTime() + Config.Server.PROJECT_TIMEOUT_TICKS.get()));
        });

        addNewFrame(level, holder, stack, captureParameters);

        ExposureServer.exposureRepository().expect(executingPlayer, exposureId);
        Packets.sendToClient(new ClientboundCaptureStartPacket(getCaptureType(stack), captureParameters), executingPlayer);
    }

    // --

    public void addNewFrame(ServerLevel level, CameraHolder holder, ItemStack stack, CaptureParameters captureParameters) {
        boolean projecting = captureParameters.projection().isPresent();

        PointOfView pov = getPointOfView(holder, stack);
        double fov = getViewfinderFov(level, stack);

        List<BlockPos> positionsInFrame = !projecting ? getPositionsInFrame(holder, pov, fov) : Collections.emptyList();
        List<LivingEntity> entitiesInFrame = !projecting ? EntitiesInFrame.get(holder, pov, fov) : Collections.emptyList();

        Frame frame = createFrame(holder, level, stack, captureParameters, positionsInFrame, entitiesInFrame);
        addFrameToFilm(stack, frame);
        onFrameAdded(holder, level, stack, frame, positionsInFrame, entitiesInFrame);
    }

    public Frame createFrame(CameraHolder holder, ServerLevel level, ItemStack stack, CaptureParameters captureParameters,
                             List<BlockPos> positionsInFrame, List<LivingEntity> entitiesInFrame) {
        return Frame.create()
              .setIdentifier(ExposureIdentifier.id(captureParameters.id()))
              .setType(captureParameters.filmProperties().type())
              .setPhotographer(new Photographer(holder))
              .setEntitiesInFrame(entitiesInFrame.stream()
                    .limit(Exposure.MAX_ENTITIES_IN_FRAME)
                    .map(entity -> EntityInFrame.of(holder.asHolderEntity(), entity, data ->
                          PlatformHelper.postModifyEntityInFrameExtraDataEvent(holder, stack, entity, data)))
                    .toList())
              .addExtraData(Frame.SHUTTER_SPEED, Exposure.CameraSettings.SHUTTER_SPEED.getOrDefault(stack))
              .addExtraData(Frame.TIMESTAMP, UnixTimestamp.Seconds.now())
              .updateExtraData(data -> addFrameExtraData(holder, level, stack, captureParameters, positionsInFrame, entitiesInFrame, data))
              .toImmutable();
    }

    protected void addFrameExtraData(CameraHolder holder, ServerLevel level, ItemStack camera, CaptureParameters params,
                                     List<BlockPos> positionsInFrame, List<LivingEntity> entitiesInFrame, ExtraData data) {
        Entity cameraHolder = holder.asHolderEntity();
        boolean projecting = params.projection().isPresent();

        if (projecting) {
            data.put(Frame.PROJECTED, true);
            return;
        }

        if (params.flash().wasUsed()) {
            data.put(Frame.FLASH, true);
        }
        if (isInSelfieMode(camera)) {
            data.put(Frame.SELFIE, true);
        }
        if (holder instanceof CameraStand) {
            data.put(Frame.ON_STAND, true);
        }

        double zoom = Exposure.CameraSettings.ZOOM.getOrDefault(camera);
        FocalRange focalRange = getFocalRange(level.registryAccess(), camera);
        int focalLength = (int) focalRange.focalLengthFromZoom(zoom);
        data.put(Frame.FOCAL_LENGTH, focalLength);

        params.extraData().get(CaptureParameters.LIGHT_LEVEL)
              .ifPresent(lightLevel -> data.put(Frame.LIGHT_LEVEL, lightLevel));

        if (params.filmProperties().type() == ExposureType.BLACK_AND_WHITE) {
            params.singleChannel().ifPresent(channel ->
                  data.put(Frame.COLOR_CHANNEL, channel));
        }

        data.put(Frame.POSITION, cameraHolder.position());
        data.put(Frame.PITCH, cameraHolder.getXRot());
        data.put(Frame.YAW, cameraHolder.getYRot());

        data.put(Frame.DAY_TIME, (int) level.getDayTime());
        data.put(Frame.DIMENSION, level.dimension().location());

        BlockPos blockPos = cameraHolder.blockPosition();

        int surfaceHeight = level.getHeight(Heightmap.Types.WORLD_SURFACE, cameraHolder.getBlockX(), cameraHolder.getBlockZ());
        level.updateSkyBrightness();
        int skyLight = level.getBrightness(LightLayer.SKY, blockPos);

        if (cameraHolder.isUnderWater()) {
            data.put(Frame.UNDERWATER, true);
        }
        if (cameraHolder.getBlockY() < Math.min(level.getSeaLevel(), surfaceHeight) && skyLight == 0) {
            data.put(Frame.IN_CAVE, true);
        } else if (!cameraHolder.isUnderWater()) {
            Biome.Precipitation precipitation = level.getBiome(blockPos).value().getPrecipitationAt(blockPos);
            if (level.isThundering() && precipitation != Biome.Precipitation.NONE)
                data.put(Frame.WEATHER, precipitation == Biome.Precipitation.SNOW ? "Snowstorm" : "Thunder");
            else if (level.isRaining() && precipitation != Biome.Precipitation.NONE)
                data.put(Frame.WEATHER, precipitation == Biome.Precipitation.SNOW ? "Snow" : "Rain");
            else
                data.put(Frame.WEATHER, "Clear");
        }

        // Most common biome:
        positionsInFrame.stream()
              .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
              .entrySet()
              .stream()
              .max(Map.Entry.comparingByValue())
              .map(Map.Entry::getKey)
              .flatMap(pos -> level.getBiome(pos).unwrapKey().map(ResourceKey::location))
              .ifPresent(biome -> data.put(Frame.BIOME, biome));

        List<ResourceLocation> structures = positionsInFrame.stream()
              .map(pos -> LevelUtil.getStructuresAt(level, pos))
              .flatMap(List::stream)
              .collect(Collectors.toSet()) // Remove duplicates
              .stream()
              .toList();
        if (!structures.isEmpty()) {
            data.put(Frame.STRUCTURES, structures);
        }

        PlatformHelper.postModifyFrameExtraDataEvent(holder, camera, params, positionsInFrame, entitiesInFrame, data);
    }

    /**
     * Fires 5 rays from camera and obtains positions where they landed. <br>
     * First ray is in the center (equals to look direction).<br>
     * Next are: top left, top right, bottom left, bottom right.
     * These 4 are roughly in positions where rule of thirds cross points are.
     */
    public List<BlockPos> getPositionsInFrame(CameraHolder cameraHolder, PointOfView pov, double fov) {
        // offset roughly corresponds to rule of thirds distance
        float offsetDegrees = (float) ((fov * getCropFactor()) / 4.3);

        return Vec3Util.getProbeVectors(pov.dir(), offsetDegrees).stream()
              .map(direction -> {
                  Vec3 endPos = pov.pos().add(direction.scale(100));
                  return cameraHolder.asHolderEntity().level().clip(
                        new ClipContext(pov.pos(), endPos, ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, cameraHolder.asHolderEntity()));
              })
              .filter(hit -> hit.getType() != HitResult.Type.MISS)
              .map(BlockHitResult::getBlockPos)
              .toList();
    }

    public void addFrameToFilm(ItemStack stack, Frame frame) {
        CameraAttachment.FILM.ifPresentOrElse(stack, (filmItem, filmStack) -> {
            ItemStack updatedFilmStack = filmStack.copy();
            filmItem.addFrame(updatedFilmStack, frame);
            CameraAttachment.FILM.set(stack, updatedFilmStack);
        }, () -> Exposure.LOGGER.error("Cannot add frame: no film attachment is present."));
    }

    public void onFrameAdded(CameraHolder holder, ServerLevel level, ItemStack stack, Frame frame,
                             List<BlockPos> positionsInFrame, List<LivingEntity> entitiesInFrame) {
        if (holder.getPlayerAwardedForExposure() != null) {
            ExposureServer.frameHistory().add(holder.getPlayerAwardedForExposure(), frame);
        }

        entitiesInFrame.forEach(entity -> entityCaptured(holder, stack, entity));

        if (holder.getPlayerAwardedForExposure() instanceof ServerPlayer awardedPlayer) {
            awardedPlayer.awardStat(Exposure.Stats.FILM_FRAMES_EXPOSED.get());
            Exposure.CriteriaTriggers.FRAME_EXPOSED.get().trigger(
                  awardedPlayer, holder, stack, frame, positionsInFrame, entitiesInFrame);
        }

        PlatformHelper.postFrameAddedEvent(holder, stack, frame, positionsInFrame, entitiesInFrame);
    }

    protected void entityCaptured(CameraHolder cameraHolder, ItemStack stack, LivingEntity entity) {
        if (cameraHolder.asHolderEntity() instanceof ServerPlayer player && entity instanceof EnderMan enderMan) {
            boolean lookingAtAngryEnderMan = player.equals(enderMan.getTarget()) && enderMan.isLookingAtMe(player);

            if (lookingAtAngryEnderMan) {
                // I wanted to implement this in a predicate,
                // but it's tricky because EntitySubPredicates do not get the player in their 'match' method.
                // So it's just easier to hardcode it like this.
                Exposure.CriteriaTriggers.PHOTOGRAPH_ENDERMAN_EYES.get().trigger(player);
            }
        }
    }

    public void handleProjectionResult(ServerLevel level, CameraHolder holder, ItemStack stack,
                                       CameraInstance.ProjectionState projectionState, Optional<TranslatableError> error) {
        StoredItemStack filter = CameraAttachment.FILTER.get(stack);
        if (filter.isEmpty()) return;
        if (!(filter.getItem() instanceof InterplanarProjectorItem interplanarProjector)) return;
        if (!interplanarProjector.isConsumable(filter.getForReading())) return;

        Entity entity = holder.asHolderEntity();

        if (projectionState == CameraInstance.ProjectionState.FAILED || projectionState == CameraInstance.ProjectionState.TIMED_OUT) {
            ItemStack filterStack = filter.getCopy().transmuteCopy(Exposure.Items.BROKEN_INTERPLANAR_PROJECTOR.get());
            error.ifPresent(err -> filterStack.set(Exposure.DataComponents.INTERPLANAR_PROJECTOR_ERROR_CODE, err.code()));
            CameraAttachment.FILTER.set(stack, filterStack);
            Sound.play(entity, Exposure.SoundEvents.INTERPLANAR_PROJECTOR_BSOD.get());
            if (getShutter().isOpen(stack)) {
                getShutter().close(holder, level, stack);
            }
            return;
        }

        ItemStack filterStack = filter.getCopy();
        filterStack.shrink(1);
        CameraAttachment.FILTER.set(stack, filterStack);

        if (projectionState == CameraInstance.ProjectionState.SUCCESSFUL) {
            if (holder.getPlayerAwardedForExposure() instanceof ServerPlayer awardedPlayer) {
                Exposure.CriteriaTriggers.SUCCESSFULLY_PROJECT_IMAGE.get().trigger(awardedPlayer);
            }
            Sound.play(entity, Exposure.SoundEvents.INTERPLANAR_PROJECTOR_PROJECT.get(), entity.getSoundSource(), 0.8f, 1.1f);
            for (int i = 0; i < 16; i++) {
                level.sendParticles(ParticleTypes.PORTAL, entity.getX(), entity.getY() + 1.2, entity.getZ(), 2,
                      entity.getRandom().nextGaussian() * 0.3, entity.getRandom().nextGaussian() * 0.3, entity.getRandom().nextGaussian() * 0.3, 0.01);
            }
        }
    }

    public void playServerSound(Entity holderEntity, ItemStack stack, CameraSound sound, float volume, float pitch, float pitchVariability) {
        boolean muffled = isMuffled(stack);
        Sound.play(holderEntity, sound.get(muffled), holderEntity.getSoundSource(), volume, pitch, pitchVariability);
    }

    public void playSidedSound(Entity holderEntity, ItemStack stack, CameraSound sound, float volume, float pitch, float pitchVariability) {
        boolean muffled = isMuffled(stack);
        Sound.playSided(holderEntity, sound.get(muffled), holderEntity.getSoundSource(), volume, pitch, pitchVariability);
    }

    public void playUniqueServerSound(String id, Entity holderEntity, ItemStack stack, CameraSound sound, float volume, float pitch, float pitchVariability) {
        boolean muffled = isMuffled(stack);
        Sound.playUnique(id, holderEntity, sound.get(muffled), holderEntity.getSoundSource(), volume, pitch, pitchVariability);
    }

    // -- Util

    protected int getMatchingSlotInInventory(Inventory inventory, ItemStack stack) {
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i).equals(stack)) {
                return i;
            }
        }
        return -1;
    }

    protected void testEntitiesInFrame(ItemStack stack, Level level, CameraHolder holder) {
        PointOfView pov = getPointOfView(holder, stack);

        double fov = getViewfinderFov(level, stack);
        List<LivingEntity> entities = EntitiesInFrame.get(holder.asHolderEntity(), pov, fov);
        for (LivingEntity livingEntity : entities) {
            livingEntity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 2, 1, true, false, false));
        }
    }

    protected void testPositionsInFrame(ItemStack stack, Level level, Player player) {
        if (level.isClientSide && level.getGameTime() % 2 == 0) {
            List<BlockPos> positionsInFrame = getPositionsInFrame(player, getPointOfView(player, stack), getViewfinderFov(level, stack));
            for (BlockPos pos : positionsInFrame) {
                level.addAlwaysVisibleParticle(ParticleTypes.EXPLOSION, true, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0, 0, 0);
            }
        }
    }

    // --

    public static int getTintColor(ItemStack stack, int tintIndex) {
        if (tintIndex == 1) {
            boolean shutterOpen = stack.getItem() instanceof CameraItem cameraItem && cameraItem.getShutter().isOpen(stack);

            StoredItemStack filter = CameraAttachment.FILTER.get(stack);
            if (filter.isEmpty()) return shutterOpen ? 0xFF333333 : -1;
            if (filter.getForReading().getItem() instanceof BlockItem item && item.getBlock() instanceof StainedGlassPaneBlock pane) {
                return shutterOpen
                      ? Color.argb(pane.getColor().getTextureDiffuseColor()).multiply(0.2f).withAlpha(255).getARGB()
                      : pane.getColor().getTextureDiffuseColor();
            }
            if (filter.getForReading().is(Exposure.Items.INTERPLANAR_PROJECTOR.get()))
                return shutterOpen ? 0xFF051A0F : 0xFF50B27E;
            if (filter.getForReading().is(Exposure.Items.BROKEN_INTERPLANAR_PROJECTOR.get()))
                return shutterOpen ? 0xFF003D76 : 0xFF54ADFF;
            return -1;
        }

        return -1;
    }
}