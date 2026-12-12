package io.github.mortuusars.exposure.world.item.camera;

import com.mojang.serialization.Codec;
import io.github.mortuusars.exposure.world.entity.viewfinder.ControlledViewfinder;
import io.github.mortuusars.exposure.world.entity.viewfinder.ViewfinderOperator;
import io.github.mortuusars.mortaar.network.Packets;
import io.github.mortuusars.exposure.network.packet.serverbound.ServerboundViewfinderSetSettingPacket;
import io.github.mortuusars.exposure.world.sound.Sound;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * Allows easier changing of various camera settings, without creating a separate network packet for each type.<br>
 * <br>
 * The concept is similar to SynchedEntityData, but reversed - client is choosing what to set.
 * Client only needs to call {@link CameraSetting#changeAndSend} when the value is changed,
 * and it will be applied to the camera and sent to the server.<br>
 * <br>
 * As the client is in charge, this system should only be used for benign things, that do not affect the balance.<br>
 * <br>
 * Each setting must be registered to {@link CameraSettingRegistry} to work.<br>
 * <br>
 * Requires {@link ControlledViewfinder} to be active on the {@link ViewfinderOperator}.
 */
public record CameraSetting<T>(DataComponentType<T> type, T defaultValue, Optional<CameraSound> sound) {
    public static final Codec<CameraSetting<?>> CODEC = ResourceLocation.CODEC.xmap(CameraSettingRegistry::byId, CameraSettingRegistry::idOf);
    public static final StreamCodec<ByteBuf, CameraSetting<?>> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, CameraSettingRegistry::idOf,
            CameraSettingRegistry::byId
    );

    public CameraSetting(DataComponentType<T> component, T defaultValue, CameraSound sound) {
        this(component, defaultValue, Optional.ofNullable(sound));
    }

    public CameraSetting(DataComponentType<T> component, T defaultValue) {
        this(component, defaultValue, Optional.empty());
    }

    // --

    /**
     * Gets the value from the stack, if it's present or default value if it's not.
     */
    public T getOrDefault(ItemStack stack) {
        return stack.getOrDefault(type, defaultValue);
    }

    // --

    /**
     * Sets the ItemStack component associated with this setting to the provided value.<br>
     * If value matches the default - component will be removed instead.
     * @return {@code true} if stack data has actually changed.
     */
    public boolean set(ItemStack stack, T value) {
        if (!stack.isEmpty() && stack.getItem() instanceof CameraItem camera) {
            T currentValue = getOrDefault(stack);
            if (!value.equals(currentValue)) {
                stack.set(type, value.equals(defaultValue) ? null : value);
                return true;
            }

        }
        return false;
    }

    /**
     * Sets the value and triggers effects (sound, animation, etc.).<br>
     * @return {@code true} if stack data has actually changed and effects were triggered.
     */
    public boolean change(ControlledViewfinder viewfinder, T value) {
        ItemStack stack = viewfinder.getItem();
        if (set(stack, value)) {
            CameraItem camera = ((CameraItem) stack.getItem());
            camera.actionPerformed(stack, viewfinder.getOperator());
            // Sound is played from the holder position, otherwise sound is played wrongly while controlling the viewfinder on stand.
            sound.ifPresent(sound -> Sound.playSided(viewfinder.getHolder().asHolderEntity(), sound.get(camera.isMuffled(stack)),
                  viewfinder.getOperator().asOperatorEntity().getSoundSource(), 1f, 1f, 0f));
            return true;
        }
        return false;
    }

    /**
     * Changes the setting and sends a packet to the server, thus should only be called on the client side.
     * @return {@code true} if stack data has actually changed and sent to server.
     */
    public boolean changeAndSend(ControlledViewfinder viewfinder, T value) {
        if (change(viewfinder, value)) {
            byte[] bytes = encodeValue(viewfinder.getOperator().asOperatorEntity().registryAccess(), value);
            Packets.sendToServer(new ServerboundViewfinderSetSettingPacket(this, bytes));
            return true;
        }
        return false;
    }

    /**
     * Decodes the value from bytes and applies it to the stack.
     * @return {@code true} if stack data has actually changed.
     */
    public boolean decodeAndChange(ControlledViewfinder viewfinder, byte[] bytes) {
        T value = decodeValue(viewfinder.getOperator().asOperatorEntity().registryAccess(), bytes);
        return change(viewfinder, value);
    }

    // --

    private byte[] encodeValue(RegistryAccess registryAccess, T value) {
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), registryAccess);
        try {
            type.streamCodec().encode(buffer, value);
            return buffer.array().clone();
        } finally {
            buffer.release();
        }
    }

    private T decodeValue(RegistryAccess registryAccess, byte[] bytes) {
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), registryAccess);
        try {
            buffer.writeBytes(bytes);
            return type.streamCodec().decode(buffer);
        } finally {
            buffer.release();
        }
    }
}
