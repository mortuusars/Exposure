package io.github.mortuusars.exposure.network.packet.clientbound;

import com.mojang.logging.LogUtils;
import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.world.camera.CameraId;
import io.github.mortuusars.exposure.world.entity.viewfinder.CameraControlledViewfinderInHand;
import io.github.mortuusars.exposure.world.entity.viewfinder.CameraHolder;
import io.github.mortuusars.exposure.world.entity.viewfinder.ViewfinderOperator;
import io.github.mortuusars.mortaar.network.codec.StreamCodecs;
import io.github.mortuusars.mortaar.network.packet.Packet;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

public record ClientboundCameraViewfinderInHandOpenPacket(int operatorId,
                                                          int holderId,
                                                          InteractionHand hand,
                                                          CameraId cameraId) implements Packet {
    public static final ResourceLocation ID = Exposure.resource("camera_viewfinder_in_hand_open");
    public static final Type<ClientboundCameraViewfinderInHandOpenPacket> TYPE = new Type<>(ID);

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundCameraViewfinderInHandOpenPacket> STREAM_CODEC = StreamCodec.composite(
          ByteBufCodecs.VAR_INT, ClientboundCameraViewfinderInHandOpenPacket::operatorId,
          ByteBufCodecs.VAR_INT, ClientboundCameraViewfinderInHandOpenPacket::holderId,
          StreamCodecs.INTERACTION_HAND, ClientboundCameraViewfinderInHandOpenPacket::hand,
          CameraId.STREAM_CODEC, ClientboundCameraViewfinderInHandOpenPacket::cameraId,
          ClientboundCameraViewfinderInHandOpenPacket::new
    );

    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    @Override
    public boolean handle(PacketFlow flow, Player player) {
        if (!(player.level().getEntity(operatorId) instanceof ViewfinderOperator operator)) {
            LOGGER.error("Failed to open camera viewfinder in hand: ViewfinderOperator entity is not found.");
            return false;
        }

        if (!(player.level().getEntity(holderId) instanceof CameraHolder holder)) {
            LOGGER.error("Failed to open camera viewfinder in hand: CameraHolder entity is not found.");
            return false;
        }

        operator.openExposureViewfinder(new CameraControlledViewfinderInHand(operator, holder, hand, cameraId));
        return true;
    }
}
