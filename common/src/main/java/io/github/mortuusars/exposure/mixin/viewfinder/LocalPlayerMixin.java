package io.github.mortuusars.exposure.mixin.viewfinder;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.authlib.GameProfile;
import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.client.ClientViewfinderHolder;
import io.github.mortuusars.exposure.client.util.CameraUtils;
import io.github.mortuusars.exposure.client.viewfinder.ViewfinderInterface;
import io.github.mortuusars.exposure.client.viewfinder.ViewfinderDefinitions;
import io.github.mortuusars.exposure.world.entity.viewfinder.ControlledViewfinder;
import io.github.mortuusars.exposure.world.entity.viewfinder.ControlledViewfinderOnStand;
import io.github.mortuusars.mortaar.client.Minecrft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SuppressWarnings("AddedMixinMembersNamePattern")
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin extends Player implements ClientViewfinderHolder {
    // Storing viewfinder on the player gives us state resetting (when died, relogged, etc.) for free.
    // If we stored it in the static field somewhere - it would need to be manually reset.
    @Unique
    @Nullable
    private ViewfinderInterface exposure$viewfinderInterface;

    public LocalPlayerMixin(Level level, BlockPos pos, float yRot, GameProfile gameProfile) {
        super(level, pos, yRot, gameProfile);
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void onTick(CallbackInfo ci) {
        if (exposure$viewfinderInterface != null) {
            exposure$viewfinderInterface.gameTick();
        }
    }

    @WrapOperation(method = "sendPosition", at= @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isControlledCamera()Z"))
    private boolean modifyIsControlledCamera(LocalPlayer instance, Operation<Boolean> original) {
        return original.call(instance)
              // Positon is only sent when isControlledCamera is 'true'.
              // Without this player wouldn't fall on the server when controlling a stand.
              || (exposure$viewfinderInterface != null && exposure$viewfinderInterface.getViewfinder() instanceof ControlledViewfinderOnStand);
    }

    @Override
    public ViewfinderInterface getExposureViewfinderClient() {
        return exposure$viewfinderInterface;
    }

    @Override
    public void openExposureViewfinder(@NotNull ControlledViewfinder viewfinder) {
        super.openExposureViewfinder(viewfinder);

        if (getId() == Minecrft.playerOrThrow().getId()) {
            if (getExposureViewfinder() instanceof ControlledViewfinderOnStand onStand) {
                CameraUtils.setCameraEntity(onStand.getStand());
                Minecrft.stopPlayerMovement();
            }

            Minecrft.releaseUseButton();

            //TODO: Redesign
            ItemStack stack = viewfinder.getItem();
            @Nullable ResourceLocation type = stack.get(Exposure.DataComponents.VIEWFINDER_TYPE);
            if (stack.is(Items.SPYGLASS)) {
                type = Exposure.resource("spyglass");
            }
            ViewfinderDefinitions.Definition definition = ViewfinderDefinitions.get(type);
            exposure$viewfinderInterface = definition.constructor().apply(viewfinder);
            exposure$viewfinderInterface.open();
        }
    }

    @Override
    public void closeExposureViewfinder() {
        if (getExposureViewfinder() instanceof ControlledViewfinderOnStand onStand
              && onStand.getStand() == Minecrft.get().getCameraEntity()) {
            CameraUtils.resetCameraEntity();
        }

        super.closeExposureViewfinder();

        if (exposure$viewfinderInterface != null) {
            exposure$viewfinderInterface.close();
            exposure$viewfinderInterface = null;
        }
    }
}
