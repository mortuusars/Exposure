package io.github.mortuusars.exposure.network.packet.serverbound;

import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.world.entity.stand.SpyglassStand;
import io.github.mortuusars.mortaar.client.Minecrft;
import io.github.mortuusars.mortaar.network.packet.Packet;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public record ServerboundSpyglassStandSetZoomPacket(int standId, float zoom) implements Packet {
    public static final ResourceLocation ID = Exposure.resource("spyglass_stand_set_zoom");
    public static final Type<ServerboundSpyglassStandSetZoomPacket> TYPE = new Type<>(ID);

    public static final StreamCodec<FriendlyByteBuf, ServerboundSpyglassStandSetZoomPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ServerboundSpyglassStandSetZoomPacket::standId,
            ByteBufCodecs.FLOAT, ServerboundSpyglassStandSetZoomPacket::zoom,
            ServerboundSpyglassStandSetZoomPacket::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    public boolean handle(PacketFlow flow, Player player) {
        if (player.level().getEntity(standId) instanceof SpyglassStand stand) {
            stand.setZoom(zoom);
            Minecrft.levelOrThrow().playSound(player, stand,
                  Exposure.SoundEvents.CAMERA_LENS_RING_CLICK.get(), SoundSource.PLAYERS, 0.75f, 1f);
            return true;
        }
        return false;
    }
}
