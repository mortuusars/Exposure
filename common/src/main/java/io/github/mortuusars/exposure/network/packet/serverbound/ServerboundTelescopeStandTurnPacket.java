package io.github.mortuusars.exposure.network.packet.serverbound;

import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.world.entity.stand.CameraStand;
import io.github.mortuusars.exposure.world.entity.stand.TelescopeStand;
import io.github.mortuusars.mortaar.network.packet.Packet;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public record ServerboundTelescopeStandTurnPacket(int entityId, double yRot, double xRot) implements Packet {
    public static final ResourceLocation ID = Exposure.resource("telescope_stand_turn");
    public static final Type<ServerboundTelescopeStandTurnPacket> TYPE = new Type<>(ID);

    public static final StreamCodec<FriendlyByteBuf, ServerboundTelescopeStandTurnPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ServerboundTelescopeStandTurnPacket::entityId,
            ByteBufCodecs.DOUBLE, ServerboundTelescopeStandTurnPacket::yRot,
            ByteBufCodecs.DOUBLE, ServerboundTelescopeStandTurnPacket::xRot,
            ServerboundTelescopeStandTurnPacket::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    public boolean handle(PacketFlow direction, Player player) {
        if (!(player.level().getEntity(entityId) instanceof TelescopeStand stand)) return false;
        stand.turn(yRot, xRot);
        return true;
    }
}