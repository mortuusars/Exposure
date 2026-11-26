package io.github.mortuusars.exposure.network.packet.serverbound;

import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.world.entity.viewfinder.ControlledViewfinder;
import io.github.mortuusars.exposure.world.entity.viewfinder.ControlledViewfinderOnStand;
import io.github.mortuusars.exposure.world.item.camera.CameraSetting;
import io.github.mortuusars.mortaar.network.packet.Packet;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public record ServerboundViewfinderSetSettingPacket(CameraSetting<?> setting, byte[] encodedValue) implements Packet {
    public static final ResourceLocation ID = Exposure.resource("viewfinder_set_setting");
    public static final Type<ServerboundViewfinderSetSettingPacket> TYPE = new Type<>(ID);

    public static final StreamCodec<FriendlyByteBuf, ServerboundViewfinderSetSettingPacket> STREAM_CODEC = StreamCodec.composite(
            CameraSetting.STREAM_CODEC, ServerboundViewfinderSetSettingPacket::setting,
            ByteBufCodecs.byteArray(4096), ServerboundViewfinderSetSettingPacket::encodedValue,
            ServerboundViewfinderSetSettingPacket::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    public boolean handle(PacketFlow direction, Player player) {
        if (player.getExposureViewfinder() instanceof ControlledViewfinder viewfinder && viewfinder.stillValid()) {
            setting.decodeAndSet(viewfinder.getHolder(), viewfinder.getItem(), player.registryAccess(), encodedValue);
            if (viewfinder instanceof ControlledViewfinderOnStand onStand) {
                onStand.getStand().forceItemUpdateOnClient();
            }
            return true;
        }
        return false;
    }
}