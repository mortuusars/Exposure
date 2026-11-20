package io.github.mortuusars.exposure.network.packet.clientbound;

import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.world.entity.stand.RotatableEquipmentStand;
import io.github.mortuusars.mortaar.network.packet.Packet;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public record ClientboundEquipmentStandSyncRotationsPacket(int entityId, float yRot, float xRot) implements Packet {
    public static final ResourceLocation ID = Exposure.resource("equipment_stand_sync_rotations");
    public static final Type<ClientboundEquipmentStandSyncRotationsPacket> TYPE = new Type<>(ID);

    public static final StreamCodec<FriendlyByteBuf, ClientboundEquipmentStandSyncRotationsPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ClientboundEquipmentStandSyncRotationsPacket::entityId,
            ByteBufCodecs.FLOAT, ClientboundEquipmentStandSyncRotationsPacket::yRot,
            ByteBufCodecs.FLOAT, ClientboundEquipmentStandSyncRotationsPacket::xRot,
            ClientboundEquipmentStandSyncRotationsPacket::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    public boolean handle(PacketFlow direction, Player player) {
        if (player.level().getEntity(entityId) instanceof Entity entity && entity instanceof RotatableEquipmentStand stand) {
            entity.setYRot(yRot);
            entity.setXRot(xRot);
        }
        return true;
    }
}