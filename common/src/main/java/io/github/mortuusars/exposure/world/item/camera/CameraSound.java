package io.github.mortuusars.exposure.world.item.camera;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

public record CameraSound(Supplier<SoundEvent> regular, Supplier<SoundEvent> muffled) {
    public CameraSound(Supplier<SoundEvent> sound) {
        this(sound, sound);
    }

    public SoundEvent get(boolean muffled) {
        return muffled ? this.muffled.get() : this.regular.get();
    }

    public SoundEvent get(ItemStack stack) {
        return get(CameraAttachment.MUFFLING.isPresent(stack));
    }

    public SoundEvent getRegular() {
        return regular.get();
    }

    public SoundEvent getMuffled() {
        return muffled.get();
    }
}
