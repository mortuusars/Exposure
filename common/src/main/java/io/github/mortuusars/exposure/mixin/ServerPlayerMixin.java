package io.github.mortuusars.exposure.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin extends Player {
    @Shadow
    public abstract ServerLevel serverLevel();

    public ServerPlayerMixin(Level level, BlockPos pos, float yRot, GameProfile gameProfile) {
        super(level, pos, yRot, gameProfile);
    }

//    @Inject(method = "drop(Z)Z", at = @At(value = "HEAD"))
//    void onDrop(boolean dropStack, CallbackInfoReturnable<Boolean> cir) {
//        ServerEvents.itemDrop(((ServerPlayer) (Object) this));
//    }

//    @Override
//    public void setActiveExposureCamera(Camera camera) {
//        super.setActiveExposureCamera(camera);
//        Packets.sendToAllClients(camera.createSyncPacket());
//    }
//
//    @Override
//    public void removeActiveExposureCamera() {
//        super.removeActiveExposureCamera();
//        Packets.sendToAllClients(new ClientboundActiveCameraRemovePacket(getId()));
//    }

    // --

//    @Override
//    public void setExposureViewfinder(ActiveViewfinder viewfinder) {
//        super.openExposureViewfinder(viewfinder);
//        Packets.sendToAllClients(viewfinder.createSetPacket());
//    }
//
//    @Override
//    public boolean removeExposureViewfinder() {
//        if (super.closeExposureViewfinder()) {
//            Packets.sendToAllClients(new CommonViewfinderClosePacket(getId()));
//            return true;
//        }
//        return false;
//    }

//    @Inject(method = "tick", at = @At("RETURN"))
//    private void onTick(CallbackInfo ci) {
//        ServerEvents.playerTick(((ServerPlayer) (Object) this));
//    }
}
