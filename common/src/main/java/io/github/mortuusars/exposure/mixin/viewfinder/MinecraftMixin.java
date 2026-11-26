package io.github.mortuusars.exposure.mixin.viewfinder;

import io.github.mortuusars.exposure.client.viewfinder.ViewfinderControlsScreen;
import io.github.mortuusars.exposure.network.packet.common.CommonViewfinderClosePacket;
import io.github.mortuusars.exposure.world.entity.viewfinder.ControlledViewfinderOnStand;
import io.github.mortuusars.mortaar.client.Minecrft;
import io.github.mortuusars.mortaar.network.Packets;
import io.github.mortuusars.exposure.network.packet.serverbound.ServerboundViewfinderActivatePacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow @Nullable public LocalPlayer player;
    @Shadow @Nullable public ClientLevel level;
    @Shadow @Nullable public Screen screen;

    @Inject(method = "startUseItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isHandsBusy()Z"), cancellable = true)
    void onStartUseItem(CallbackInfo ci) {
        if (player == null || player.isHandsBusy() || screen != null) return;

        if (player.getExposureViewfinder() instanceof ControlledViewfinderOnStand viewfinderOnStand) {
            viewfinderOnStand.activate(player);
            Packets.sendToServer(ServerboundViewfinderActivatePacket.INSTANCE);
            ci.cancel();
        }
    }

    @Inject(method = "startAttack", at = @At(value = "HEAD"), cancellable = true)
    void onStartAttack(CallbackInfoReturnable<Boolean> cir) {
        if (player != null && player.getExposureViewfinder() instanceof ControlledViewfinderOnStand viewfinderOnStand) {
            cir.setReturnValue(false); // Block attacks
        }
    }

    @Inject(method = "setScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;added()V"))
    void onSetScreen(Screen guiScreen, CallbackInfo ci) {
        if (player != null && player.getExposureViewfinder() != null && !(guiScreen instanceof ViewfinderControlsScreen)) {
            //TODO: find a common place for closing from client
            Minecrft.playerOrThrow().closeExposureViewfinder();
            Packets.sendToServer(new CommonViewfinderClosePacket(Minecrft.playerOrThrow().getId()));
        }
    }
}
