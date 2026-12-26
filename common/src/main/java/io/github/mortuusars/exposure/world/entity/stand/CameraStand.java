package io.github.mortuusars.exposure.world.entity.stand;

import io.github.mortuusars.exposure.Config;
import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.PlatformHelper;
import io.github.mortuusars.exposure.world.entity.viewfinder.ControlledViewfinderOnStand;
import io.github.mortuusars.exposure.world.entity.viewfinder.CameraHolder;
import io.github.mortuusars.exposure.world.entity.viewfinder.ViewfinderOperator;
import io.github.mortuusars.exposure.world.inventory.CameraConfigurationOnStandMenu;
import io.github.mortuusars.exposure.world.item.InterplanarProjectorItem;
import io.github.mortuusars.exposure.world.item.camera.CameraAttachment;
import io.github.mortuusars.exposure.world.item.camera.CameraItem;
import io.github.mortuusars.exposure.world.sound.Sound;
import io.github.mortuusars.mortaar.Platform;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class CameraStand extends ViewfinderStand implements CameraHolder {
    protected static final EntityDataAccessor<Integer> DATA_ID_COOLDOWN_TIME =
          SynchedEntityData.defineId(CameraStand.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Integer> DATA_ID_COOLDOWN =
          SynchedEntityData.defineId(CameraStand.class, EntityDataSerializers.INT);
    protected static final EntityDataAccessor<Boolean> DATA_ID_MALFUNCTIONED =
          SynchedEntityData.defineId(CameraStand.class, EntityDataSerializers.BOOLEAN);

    protected UUID ownerPlayerId = Util.NIL_UUID;

    public CameraStand(EntityType<? extends CameraStand> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ID_COOLDOWN_TIME, 0);
        builder.define(DATA_ID_COOLDOWN, 0);
        builder.define(DATA_ID_MALFUNCTIONED, false);
    }

    // --

    public int getCooldownTime() {
        return getEntityData().get(DATA_ID_COOLDOWN_TIME);
    }

    public void setCooldownTime(int cooldown) {
        getEntityData().set(DATA_ID_COOLDOWN_TIME, cooldown);
    }

    public int getCooldown() {
        return getEntityData().get(DATA_ID_COOLDOWN);
    }

    public void setCooldown(int cooldown) {
        getEntityData().set(DATA_ID_COOLDOWN, cooldown);
    }

    public void startCooldown(int cooldown) {
        setCooldownTime(cooldown);
        setCooldown(cooldown);
    }

    public boolean isOnCooldown() {
        return getCooldown() > 0;
    }

    public float getCooldownPercent() {
        float cooldownTime = getCooldownTime();
        float cooldown = getCooldown();
        return Mth.clamp(cooldown / cooldownTime, 0.0F, 1.0F);
    }

    public boolean isMalfunctioned() {
        return getEntityData().get(DATA_ID_MALFUNCTIONED);
    }

    public void setMalfunctioned(boolean malfunctioned) {
        getEntityData().set(DATA_ID_MALFUNCTIONED, malfunctioned);
    }

    public UUID getOwnerPlayerUuid() {
        return ownerPlayerId;
    }

    public Optional<Player> getOwnerPlayer() {
        return Optional.ofNullable(level().getPlayerByUUID(getOwnerPlayerUuid()));
    }

    public void setOwnerPlayer(Player player) {
        this.ownerPlayerId = player.getUUID();
    }

    public Optional<? extends Player> getClosestPlayerInRange() {
        return level().players().stream()
              .min(Comparator.comparingDouble(player -> player.distanceTo(this)))
              .filter(this::isInRangeForPhoto);
    }

    // -- Camera Holder

    public boolean isInRangeForPhoto(Player player) {
        return player.distanceTo(this) < Config.Server.CAMERA_STAND_WORKING_RANGE.get();
    }

    @Override
    public @Nullable Player getPlayerExecutingExposure() {
        if (Config.Server.CAMERA_STAND_FALLBACK_TO_OTHER_PLAYERS.get()) {
            return getOwnerPlayer().filter(this::isInRangeForPhoto).or(this::getClosestPlayerInRange).orElse(null);
        } else {
            return getOwnerPlayer().filter(this::isInRangeForPhoto).orElse(null);
        }
    }

    @Override
    public @Nullable Player getPlayerAwardedForExposure() {
        return getOwnerPlayer().or(this::getClosestPlayerInRange).orElse(null);
    }

    @Override
    public @NotNull Entity getExposureAuthor() {
        return getOwnerPlayer().or(this::getClosestPlayerInRange).map(pl -> (Entity) pl).orElse(this);
    }

    // -- Interact

    @Override
    public @NotNull InteractionResult interact(Player player, InteractionHand hand) {
        if (!canUse(player)) {
            player.displayClientMessage(Component.translatable("gui.exposure.camera_stand.error.in_use")
                  .withStyle(ChatFormatting.RED), true);
            return InteractionResult.FAIL;
        }

        if (isMalfunctioned()) {
            if (!isClientSide()) {
                setMalfunctioned(false);
                playSound(SoundEvents.SMITHING_TABLE_USE, 0.9f, 1.3f);
                showRepairingParticles();
            }

            return InteractionResult.SUCCESS;
        }

        ItemStack handStack = player.getItemInHand(hand);

        if (handStack.is(Items.DEBUG_STICK)) {
            malfunction();
            return InteractionResult.SUCCESS;
        }

        return !player.isSecondaryUseActive()
              ? handleRegularInteraction(player, hand)
              : handleSneakingInteraction(player, hand);
    }

    @Override
    protected @NotNull InteractionResult handleRegularInteraction(Player player, InteractionHand hand) {
        if (PlatformHelper.isCreateDeployer(player, hand)) {
            return Config.Server.CREATE_DEPLOYER_STAND_HOTSWAP.get()
                  ? handleSneakingInteraction(player, hand)
                  : InteractionResult.CONSUME;
        }

        if (!isClientSide()) {
            if (getOwnerPlayerUuid().equals(Util.NIL_UUID)) {
                setOwnerPlayer(player);
            }

            forceItemUpdateOnClient();
            player.openExposureViewfinder(new ControlledViewfinderOnStand(player, this));
        }
        return InteractionResult.CONSUME; // To not cause arm swing, which causes viewfinder use/attack animation.
    }

    @Override
    protected InteractionResult handleSneakingInteraction(Player player, InteractionHand hand) {
        if (isOnCooldown()) return InteractionResult.FAIL;
        ItemStack cameraStack = getItem();
        if (!(cameraStack.getItem() instanceof CameraItem cameraItem)) return InteractionResult.PASS;

        ItemStack handStack = player.getItemInHand(hand);

        if (cameraItem.getShutter().isOpen(cameraStack)) {
            return InteractionResult.FAIL;
        }

        if (handStack.isEmpty() && cameraItem.hasAttachmentsMenu()) {
            return openAttachmentsMenu(player, hand);
        }

        InteractionResult result = cameraItem.handleStandSneakInteraction(this, player, hand, cameraStack);
        if (result == InteractionResult.FAIL) {
            return InteractionResult.FAIL;
        }

        if (result == InteractionResult.PASS) {
            return cameraItem.hasAttachmentsMenu()
                  ? openAttachmentsMenu(player, hand)
                  : InteractionResult.PASS;
        }

        cameraItem.getTimer().stop(cameraStack);
        forceItemUpdateOnClient();
        return result;
    }

    public boolean canUse(Player player) {
        //TODO: review
        return (getOperator() == null || player.equals(getOperator())) && level().players().stream()
              .filter(pl -> !pl.equals(player))
              .noneMatch(pl -> pl.containerMenu instanceof CameraConfigurationOnStandMenu);
    }

    public InteractionResult openAttachmentsMenu(Player player, InteractionHand hand) {
        if (!canUse(player)) {
            player.displayClientMessage(Component.translatable("gui.exposure.camera_stand.error.in_use")
                  .withStyle(ChatFormatting.RED), true);
            return InteractionResult.FAIL;
        }

        ItemStack cameraStack = getItem();

        if (cameraStack.isEmpty() || !(cameraStack.getItem() instanceof CameraItem cameraItem))
            return InteractionResult.FAIL;

        if (cameraItem.getShutter().isOpen(cameraStack)) {
            player.displayClientMessage(Component.translatable("item.exposure.camera.camera_attachments.fail.shutter_open")
                  .withStyle(ChatFormatting.RED), true);
            return InteractionResult.FAIL;
        }

        cameraItem.getOrCreateId(cameraStack);

        if (player instanceof ServerPlayer serverPlayer) {
            setOperator(serverPlayer);
            cameraItem.getTimer().stop(cameraStack);

            MenuProvider menuProvider = new MenuProvider() {
                @Override
                public @NotNull Component getDisplayName() {
                    return cameraStack.get(DataComponents.CUSTOM_NAME) != null
                          ? cameraStack.getHoverName() : Component.translatable("container.exposure.camera");
                }

                @Override
                public @NotNull AbstractContainerMenu createMenu(int containerId, @NotNull Inventory playerInventory, @NotNull Player player) {
                    return new CameraConfigurationOnStandMenu(containerId, playerInventory, CameraStand.this);
                }
            };

            forceItemUpdateOnClient();

            Platform.openMenu(serverPlayer, menuProvider, buffer -> buffer.writeInt(getId()));
        }

        cameraItem.setDisassembled(cameraStack, true);
        Sound.play(player, Exposure.SoundEvents.GENERIC_CLICK.get(), SoundSource.PLAYERS, 0.9f, 0.9f, 0.2f);

        return InteractionResult.SUCCESS;
    }

    @Override
    public void openViewfinder(ViewfinderOperator operator) {
        super.openViewfinder(operator);
        if (getItem().getItem() instanceof CameraItem camera) {
            camera.openViewfinder((Entity) operator, this, getItem());
        }
    }

    @Override
    public void closeViewfinder() {
        if (getItem().getItem() instanceof CameraItem camera) {
            camera.closeViewfinder((Entity) getOperator(), this, getItem());
        }
        super.closeViewfinder();
    }

    @Override
    public boolean activate(@Nullable Player player) {
        return activate();
    }

    @Override
    public boolean activate() {
        if (!isOnCooldown() && !isMalfunctioned() && getItem().getItem() instanceof CameraItem cameraItem) {
            if (getPlayerExecutingExposure() instanceof Player executingPlayer && !shouldMalfunction(executingPlayer)) {
                cameraItem.release(this, getItem());
                forceItemUpdateOnClient();
            } else {
                malfunction();
            }
            return true;
        }
        return false;
    }

    protected boolean shouldMalfunction(Player player) {
        if (!Config.Server.CAMERA_STAND_FALLBACK_TO_OTHER_PLAYERS_PROJECTOR.get()
              && CameraAttachment.FILTER.get(getItem()).getItem() instanceof InterplanarProjectorItem
              && !player.getUUID().equals(getOwnerPlayerUuid())) {
            return true;
        }

        return false;
    }

    protected void malfunction() {
        if (getItem().isEmpty()) return;
        //TODO: malfunction can occur not only from range, should change this:
        if (Config.Server.CAMERA_STAND_RANGE_MALFUNCTION.isFalse()) return;
        if (getOperator() != null) {
            getOperator().closeExposureViewfinder();
        }
        setMalfunctioned(true);
        playSound(Exposure.SoundEvents.GENERIC_CLICK.get());
    }

    // --

    @Override
    public void tick() {
        super.tick();

        int cooldown = getCooldown();
        if (cooldown > 0) {
            setCooldown(cooldown - 1);
        }

        if (isClientSide()) {
            return;
        }

        if (getItem().getItem() instanceof CameraItem cameraItem && cameraItem.tick(this, getItem())) {
            forceItemUpdateOnClient();
        }

//        @Nullable CameraOperator operator = getExposureCameraOperator().orElse(null);
//        if (operator == null) {
//            if (getItem().getItem() instanceof CameraItem cameraItem && cameraItem.isActive(getItem())) {
//                cameraItem.deactivate(this, this, getItem());
//            }
//        } else {
////            if (!isInInteractionRange(operator.asOperatorEntity())
////                  || getItem().isEmpty()
////                  || (getItem().getItem() instanceof CameraItem && !isCameraActive() && !(operator instanceof Player player
////                  && player.containerMenu instanceof CameraOnStandAttachmentsMenu))) {
//////                stopControlling();
////            }
//        }
    }

    protected void showRepairingParticles() {
        if (this.level() instanceof ServerLevel) {
            ((ServerLevel) this.level())
                  .sendParticles(
                        new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HOPPER.defaultBlockState()),
                        this.getX(),
                        this.getY(0.75f),
                        this.getZ(),
                        4,
                        (this.getBbWidth() / 8.0F),
                        (this.getBbHeight() / 8.0F),
                        (this.getBbWidth() / 8.0F),
                        0.05
                  );
        }
    }

    // --

    @Override
    public boolean isControlledByLocalInstance() {
        return getOperator() instanceof Player player && player.isLocalPlayer() || super.isControlledByLocalInstance();
    }

    // -- Save/Load

    @Override
    protected String getItemSaveKey() {
        return "Camera";
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);

        tag.putInt("CooldownTime", getCooldownTime());
        tag.putInt("Cooldown", getCooldown());
        tag.putBoolean("Malfunctioned", isMalfunctioned());

        if (!ownerPlayerId.equals(Util.NIL_UUID)) {
            tag.putUUID("Owner", ownerPlayerId);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        setCooldownTime(tag.getInt("CooldownTime"));
        setCooldown(tag.getInt("Cooldown"));
        setMalfunctioned(tag.getBoolean("Malfunctioned"));

        if (tag.contains("Owner", CompoundTag.TAG_INT_ARRAY)) {
            ownerPlayerId = tag.getUUID("Owner");
        }
    }
}
