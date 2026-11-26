package io.github.mortuusars.exposure.network.packet.clientbound;

import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.client.viewfinder.ViewfinderInterface;
import io.github.mortuusars.exposure.client.viewfinder.camera.CameraViewfinderInterface;
import io.github.mortuusars.exposure.world.camera.CameraId;
import io.github.mortuusars.mortaar.network.packet.Packet;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

public record ClientboundShutterOpenedPacket(CameraId cameraId) implements Packet {
    public static final ResourceLocation ID = Exposure.resource("shutter_opened");
    public static final Type<ClientboundCameraViewfinderInHandOpenPacket> TYPE = new Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundShutterOpenedPacket> STREAM_CODEC = StreamCodec.composite(
          CameraId.STREAM_CODEC, ClientboundShutterOpenedPacket::cameraId,
          ClientboundShutterOpenedPacket::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    public boolean handle(PacketFlow flow, Player player) {
        Client.shutterOpened(cameraId);
        return true;
    }

    public static class Client {
        public static void shutterOpened(CameraId cameraId) {
            if (ViewfinderInterface.getCurrent() instanceof CameraViewfinderInterface viewfinderInterface
                  && cameraId.matches(viewfinderInterface.getCamera())) {
                viewfinderInterface.getOverlay().startRenderingShutter();
            }
        }
    }
}
