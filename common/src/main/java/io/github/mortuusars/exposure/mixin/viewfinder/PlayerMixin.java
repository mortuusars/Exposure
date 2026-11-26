package io.github.mortuusars.exposure.mixin.viewfinder;

import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.network.packet.common.CommonViewfinderClosePacket;
import io.github.mortuusars.exposure.world.entity.viewfinder.CameraHolder;
import io.github.mortuusars.exposure.world.entity.viewfinder.ControlledViewfinder;
import io.github.mortuusars.exposure.world.entity.viewfinder.ControlledViewfinderOnStand;
import io.github.mortuusars.exposure.world.entity.viewfinder.ViewfinderOperator;
import io.github.mortuusars.mortaar.network.Packets;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@SuppressWarnings("AddedMixinMembersNamePattern") // Collisions are unlikely
@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity implements ViewfinderOperator, CameraHolder {
    @Shadow
    public abstract boolean isLocalPlayer();

    @Unique
    @Nullable
    private ControlledViewfinder exposure$controlledViewfinder;

    protected PlayerMixin(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "blockActionRestricted", at = @At("HEAD"), cancellable = true)
    private void onBlockActionRestricted(Level level, BlockPos pos, GameType gameMode, CallbackInfoReturnable<Boolean> cir) {
        if (exposure$controlledViewfinder instanceof ControlledViewfinderOnStand) {
            cir.setReturnValue(true); // Prevent breaking blocks
        }
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void onTick(CallbackInfo ci) {
        if (!isLocalPlayer()
              && exposure$controlledViewfinder != null
              && !exposure$controlledViewfinder.stillValid()) {
            closeExposureViewfinder();
        }
    }

    // -- Viewfinder Operator

    @Override
    public @Nullable ControlledViewfinder getExposureViewfinder() {
        return exposure$controlledViewfinder;
    }

    @Override
    public void openExposureViewfinder(@NotNull ControlledViewfinder viewfinder) {
        closeExposureViewfinder(); // If present

        exposure$controlledViewfinder = viewfinder;
        viewfinder.open();
        if (!isLocalPlayer()) {
            Packets.sendToAllClients(viewfinder.createClientboundPacket());
        }
        Exposure.LOGGER.debug("{}: {} opened", isLocalPlayer() ? "Client" : "Server", viewfinder);
    }

    @Override
    public void closeExposureViewfinder() {
        if (exposure$controlledViewfinder != null) {
            exposure$controlledViewfinder.close();
            if (!isLocalPlayer()) {
                Packets.sendToAllClients(new CommonViewfinderClosePacket(getId()));
            }
            Exposure.LOGGER.debug("{}: {} closed", isLocalPlayer() ? "Client" : "Server", exposure$controlledViewfinder);
            exposure$controlledViewfinder = null;
        }
    }

    // -- Camera Holder

    @Override
    public @Nullable Player getPlayerExecutingExposure() {
        return (Player) (Object) this;
    }

    @Override
    public @Nullable Player getPlayerAwardedForExposure() {
        return (Player) (Object) this;
    }

    @Override
    public @NotNull Entity getExposureAuthor() {
        return this;
    }
}
