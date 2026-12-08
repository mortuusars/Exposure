package io.github.mortuusars.exposure.world.item.camera;

import io.github.mortuusars.exposure.Exposure;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class FlashComponent {
    protected Supplier<SoundEvent> sound = Exposure.SoundEvents.FLASH;
    protected int cooldown = 12;

    public SoundEvent getSound() {
        return sound.get();
    }

    public FlashComponent setSound(Supplier<SoundEvent> sound) {
        this.sound = sound;
        return this;
    }

    public int getCooldown() {
        return cooldown; //Ticks
    }

    public FlashComponent setCooldown(int cooldown) {
        this.cooldown = cooldown;
        return this;
    }

    // --

    public boolean fire(ServerLevel level, Vec3 origin, Vec3 direction,
                        @Nullable ServerPlayer owner, @Nullable Entity entity,
                        double spread, double power) {
        if (Exposure.Blocks.FLASH.get().place(level, origin, direction, spread, power, 3)) {
            applyEffects(level, origin, direction, owner, entity);
            return true;
        }
        return false;
    }

    public void applyEffects(ServerLevel level, Vec3 origin, Vec3 direction, @Nullable ServerPlayer owner, @Nullable Entity entity) {
        Vec3 effectsPos = getEffectsPosition(origin, direction);

        level.playSound(null, effectsPos.x(), effectsPos.y(), effectsPos.z(), getSound(),
              entity != null ? entity.getSoundSource() : SoundSource.NEUTRAL);

        if (entity != null) {
            entity.gameEvent(GameEvent.PRIME_FUSE);
        }

        sendParticlesToOtherPlayers(level, effectsPos, owner);
    }

    public @NotNull Vec3 getEffectsPosition(Vec3 origin, Vec3 direction) {
        return origin.add(direction.scale(0.75));
    }

    public void sendParticlesToOtherPlayers(ServerLevel level, Vec3 pos, @Nullable ServerPlayer exclude) {
        for (ServerPlayer player : level.players()) {
            if (!player.equals(exclude) && pos.distanceToSqr(player.position()) < 16384) { // 128 blocks
                level.sendParticles(player, ParticleTypes.FLASH, false,
                      pos.x, pos.y, pos.z, 0, 0, 0, 0, 0);
                level.sendParticles(player, ParticleTypes.END_ROD, false,
                      pos.x, pos.y, pos.z, 4, 0.2, 0.2, 0.2, 0.1);
            }
        }
    }
}