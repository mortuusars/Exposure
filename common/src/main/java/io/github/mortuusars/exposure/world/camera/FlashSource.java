package io.github.mortuusars.exposure.world.camera;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mortuusars.mortaar.network.codec.StreamCodecs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public record FlashSource(Vec3 position, Vec3 direction, int entityId) {
    public static final Codec<FlashSource> CODEC = RecordCodecBuilder.create(i -> i.group(
          Vec3.CODEC.fieldOf("position").forGetter(FlashSource::position),
          Vec3.CODEC.fieldOf("direction").forGetter(FlashSource::direction),
          Codec.INT.optionalFieldOf("entity_id", -1).forGetter(FlashSource::entityId)
    ).apply(i, FlashSource::new));

    public static final StreamCodec<FriendlyByteBuf, FlashSource> STREAM_CODEC = StreamCodec.composite(
          StreamCodecs.VEC3, FlashSource::position,
          StreamCodecs.VEC3, FlashSource::direction,
          ByteBufCodecs.INT, FlashSource::entityId,
          FlashSource::new
    );

    public @Nullable Entity findEntity(Level level) {
        return level.getEntity(entityId);
    }
}
