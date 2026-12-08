package io.github.mortuusars.exposure.client.capture.action;

import io.github.mortuusars.exposure.world.camera.FlashSource;
import io.github.mortuusars.mortaar.client.Minecrft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Spawns particles for the capturing player.
 * This is done after the image is captured to not make them visible on the photo.
 * Particles for other players are spawned immediately by the item logic.
 */
public class FlashEffectsAction implements CaptureAction {
    protected List<FlashSource> sources;

    public FlashEffectsAction(List<FlashSource> sources) {
        this.sources = sources;
    }

    @Override
    public void afterCapture() {
        ClientLevel level = Minecrft.levelOrThrow();
        RandomSource random = level.getRandom();
        @Nullable Entity cameraEntity = Minecrft.get().getCameraEntity();

        for (FlashSource source : sources) {
            Vec3 lookAngle = source.direction();
            Vec3 effectPos = source.position().add(lookAngle.scale(0.75));

            for (int i = 0; i < 3; i++) {
                level.addParticle(ParticleTypes.END_ROD,
                      effectPos.x + random.nextFloat() - 0.5f,
                      effectPos.y + random.nextFloat() + 0.15f,
                      effectPos.z + random.nextFloat() - 0.5f,
                      lookAngle.x * 0.025f + random.nextFloat() * 0.025f,
                      lookAngle.y * 0.025f + random.nextFloat() * 0.025f,
                      lookAngle.z * 0.025f + random.nextFloat() * 0.025f);
            }

            // ParticleTypes.FLASH does not make sense if you're the source
            if (source.findEntity(level) instanceof Entity entity && !entity.equals(cameraEntity)) {
                level.addParticle(ParticleTypes.FLASH, effectPos.x, effectPos.y, effectPos.z, 0, 0, 0);
            }
        }
    }
}
