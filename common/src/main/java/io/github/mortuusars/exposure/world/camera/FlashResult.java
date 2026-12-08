package io.github.mortuusars.exposure.world.camera;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Collections;
import java.util.List;

/**
 * Represents the flash state while taking a shot.
 * @param firedFromCamera Whether the flash on the camera was activated.
 * @param sources List of flashes that fired.
 */
public record FlashResult(boolean firedFromCamera, List<FlashSource> sources) {
    public static final Codec<FlashResult> CODEC = RecordCodecBuilder.create(i -> i.group(
          Codec.BOOL.optionalFieldOf("fired_from_camera", false).forGetter(FlashResult::firedFromCamera),
          FlashSource.CODEC.listOf(0, 64).optionalFieldOf("sources", Collections.emptyList()).forGetter(FlashResult::sources)
    ).apply(i, FlashResult::new));

    public static final StreamCodec<FriendlyByteBuf, FlashResult> STREAM_CODEC = StreamCodec.composite(
          ByteBufCodecs.BOOL, FlashResult::firedFromCamera,
          FlashSource.STREAM_CODEC.apply(ByteBufCodecs.list()), FlashResult::sources,
          FlashResult::new
    );

    public static final FlashResult NOT_USED = new FlashResult(false, Collections.emptyList());

    public boolean wasUsed() {
        return firedFromCamera || !sources.isEmpty();
    }
}
