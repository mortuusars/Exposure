package io.github.mortuusars.exposure.world.entity.stand;

import io.github.mortuusars.exposure.network.packet.clientbound.ClientboundEquipmentStandSyncRotationsPacket;
import io.github.mortuusars.mortaar.network.Packets;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public interface RotatableEquipmentStand {
    default void syncRotationToClients() {
        Entity entity = (Entity)this;
        Packets.sendToClients(new ClientboundEquipmentStandSyncRotationsPacket(entity.getId(), entity.getYRot(), entity.getXRot()), pl -> true);
    }

    default void syncRotationToClient(ServerPlayer player) {
        Entity entity = (Entity)this;
        Packets.sendToClient(new ClientboundEquipmentStandSyncRotationsPacket(entity.getId(), entity.getYRot(), entity.getXRot()), player);
    }
}
