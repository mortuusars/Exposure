package io.github.mortuusars.exposure.mixin;

import io.github.mortuusars.exposure.world.entity.stand.RotatableEquipmentStand;
import io.github.mortuusars.mortaar.network.Packets;
import io.github.mortuusars.exposure.network.packet.clientbound.ClientboundEquipmentStandSyncRotationsPacket;
import io.github.mortuusars.exposure.world.entity.stand.CameraStand;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerEntity.class)
public class ServerEntityMixin {
    @Shadow @Final private Entity entity;

    // We need to send stand's full rotation values, because vanilla packets have limited data (bytes as rotations, for example).

    @Inject(method = "addPairing", at = @At("RETURN"))
    private void onAddPairing(ServerPlayer player, CallbackInfo ci) {
        if (this.entity instanceof RotatableEquipmentStand stand) {
            stand.syncRotationToClient(player);
        }
    }

    @Inject(method = "sendChanges", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerEntity;sendDirtyEntityData()V"))
    private void onSendChanges(CallbackInfo ci) {
        if (this.entity instanceof RotatableEquipmentStand stand) {
            stand.syncRotationToClients();
        }
    }
}
