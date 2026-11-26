package io.github.mortuusars.exposure.network.packet.common;

import com.mojang.logging.LogUtils;
import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.world.entity.viewfinder.ViewfinderOperator;
import io.github.mortuusars.mortaar.network.packet.Packet;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public record CommonViewfinderClosePacket(int operatorId) implements Packet {
    public static final ResourceLocation ID = Exposure.resource("viewfinder_close");
    public static final Type<CommonViewfinderClosePacket> TYPE = new Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, CommonViewfinderClosePacket> STREAM_CODEC = StreamCodec.composite(
          ByteBufCodecs.VAR_INT, CommonViewfinderClosePacket::operatorId,
          CommonViewfinderClosePacket::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    public boolean handle(PacketFlow flow, Player player) {
        if (!(player.level().getEntity(operatorId) instanceof ViewfinderOperator operator)) {
            LogUtils.getLogger().error("Failed to close viewfinder: operator is not found.");
            return false;
        }
        operator.closeExposureViewfinder();
        return true;
    }
}
