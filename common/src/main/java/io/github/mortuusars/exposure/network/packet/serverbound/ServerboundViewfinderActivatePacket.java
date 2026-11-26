package io.github.mortuusars.exposure.network.packet.serverbound;

import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.world.entity.viewfinder.ControlledViewfinder;
import io.github.mortuusars.mortaar.network.packet.Packet;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public class ServerboundViewfinderActivatePacket implements Packet {
    public static final ServerboundViewfinderActivatePacket INSTANCE = new ServerboundViewfinderActivatePacket();
    public static final Type<ServerboundViewfinderActivatePacket> TYPE = new Type<>(Exposure.resource("viewfinder_activate"));
    public static final StreamCodec<FriendlyByteBuf, ServerboundViewfinderActivatePacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    private ServerboundViewfinderActivatePacket() {
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    public boolean handle(PacketFlow flow, Player player) {
        if (!(player.getExposureViewfinder() instanceof ControlledViewfinder viewfinder)) {
            Exposure.LOGGER.error("Cannot activate viewfinder: '{}' is not controlling one.", player);
            return false;
        }

        viewfinder.activate(player);
        return true;
    }
}
