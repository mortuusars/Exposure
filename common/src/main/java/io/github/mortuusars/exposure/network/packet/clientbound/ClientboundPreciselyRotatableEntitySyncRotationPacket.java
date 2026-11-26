package io.github.mortuusars.exposure.network.packet.clientbound;

import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.world.entity.stand.PreciselyRotatableEntity;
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

public record ClientboundPreciselyRotatableEntitySyncRotationPacket(int entityId, float yRot, float xRot) implements Packet {
    public static final ResourceLocation ID = Exposure.resource("precisely_rotatable_entity_sync_rotation");
    public static final Type<ClientboundPreciselyRotatableEntitySyncRotationPacket> TYPE = new Type<>(ID);

    public static final StreamCodec<FriendlyByteBuf, ClientboundPreciselyRotatableEntitySyncRotationPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ClientboundPreciselyRotatableEntitySyncRotationPacket::entityId,
            ByteBufCodecs.FLOAT, ClientboundPreciselyRotatableEntitySyncRotationPacket::yRot,
            ByteBufCodecs.FLOAT, ClientboundPreciselyRotatableEntitySyncRotationPacket::xRot,
            ClientboundPreciselyRotatableEntitySyncRotationPacket::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    public boolean handle(PacketFlow direction, Player player) {
        if (player.level().getEntity(entityId) instanceof Entity entity && entity instanceof PreciselyRotatableEntity) {
            entity.lerpTo(entity.getX(), entity.getY(), entity.getZ(), yRot, xRot, 3);
        }
        return true;
    }
}