package io.github.mortuusars.exposure.network.packet.serverbound;

import com.mojang.logging.LogUtils;
import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.world.entity.stand.ViewfinderStand;
import io.github.mortuusars.mortaar.network.packet.Packet;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

public record ServerboundStandTurnPacket(int entityId, double yRot, double xRot) implements Packet {
    public static final ResourceLocation ID = Exposure.resource("stand_turn");
    public static final Type<ServerboundStandTurnPacket> TYPE = new Type<>(ID);

    public static final StreamCodec<FriendlyByteBuf, ServerboundStandTurnPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ServerboundStandTurnPacket::entityId,
            ByteBufCodecs.DOUBLE, ServerboundStandTurnPacket::yRot,
            ByteBufCodecs.DOUBLE, ServerboundStandTurnPacket::xRot,
            ServerboundStandTurnPacket::new
    );
    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    public boolean handle(PacketFlow direction, Player player) {
        if (!(player.level().getEntity(entityId) instanceof ViewfinderStand stand)) {
            LOGGER.error("Cannot handle '{}' packet: Entity id {} is not a ViewfinderStand.", ID, entityId);
            return false;
        }

        if (player.equals(stand.getOperator())) {
            stand.turn(yRot, xRot);
            return true;
        }

        return false;
    }
}