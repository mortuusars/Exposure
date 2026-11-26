package io.github.mortuusars.exposure.network.packet.clientbound;

import com.mojang.logging.LogUtils;
import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.world.entity.viewfinder.ControlledViewfinderOnStand;
import io.github.mortuusars.exposure.world.entity.viewfinder.ViewfinderOperator;
import io.github.mortuusars.exposure.world.entity.stand.ViewfinderStand;
import io.github.mortuusars.mortaar.network.packet.Packet;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

public record ClientboundViewfinderOnStandOpenPacket(int operatorId, int standId) implements Packet {
    public static final ResourceLocation ID = Exposure.resource("viewfinder_on_stand_open");
    public static final Type<ClientboundViewfinderOnStandOpenPacket> TYPE = new Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundViewfinderOnStandOpenPacket> STREAM_CODEC = StreamCodec.composite(
          ByteBufCodecs.VAR_INT, ClientboundViewfinderOnStandOpenPacket::operatorId,
          ByteBufCodecs.VAR_INT, ClientboundViewfinderOnStandOpenPacket::standId,
          ClientboundViewfinderOnStandOpenPacket::new
    );

    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    public boolean handle(PacketFlow flow, Player player) {
        if (!(player.level().getEntity(operatorId) instanceof ViewfinderOperator operator)) {
            LOGGER.error("Failed to open viewfinder on stand: ViewfinderOperator entity is not found.");
            return false;
        }

        if (!(player.level().getEntity(standId) instanceof ViewfinderStand stand)) {
            LOGGER.error("Failed to open viewfinder on stand: ViewfinderItemStand entity is not found.");
            return false;
        }

        operator.openExposureViewfinder(new ControlledViewfinderOnStand(operator, stand));
        return true;
    }
}
