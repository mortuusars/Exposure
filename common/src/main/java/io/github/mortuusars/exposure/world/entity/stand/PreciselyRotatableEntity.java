package io.github.mortuusars.exposure.world.entity.stand;

import io.github.mortuusars.exposure.network.packet.clientbound.ClientboundPreciselyRotatableEntitySyncRotationPacket;
import io.github.mortuusars.mortaar.network.Packets;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

public interface PreciselyRotatableEntity {
    default void syncPreciseRotationToClients() {
        Entity entity = (Entity)this;
        Packets.sendToClients(new ClientboundPreciselyRotatableEntitySyncRotationPacket(entity.getId(), entity.getYRot(), entity.getXRot()), pl -> true);
    }

    default void syncPreciseRotationToClient(ServerPlayer player) {
        Entity entity = (Entity)this;
        Packets.sendToClient(new ClientboundPreciselyRotatableEntitySyncRotationPacket(entity.getId(), entity.getYRot(), entity.getXRot()), player);
    }
}
