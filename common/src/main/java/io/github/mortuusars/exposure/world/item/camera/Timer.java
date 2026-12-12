package io.github.mortuusars.exposure.world.item.camera;

import com.mojang.logging.LogUtils;
import io.github.mortuusars.exposure.Config;
import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.world.entity.viewfinder.CameraHolder;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public class Timer {
    private static final Logger LOGGER = LogUtils.getLogger();

    public @Nullable CameraSound tickingSound = new CameraSound(
          Exposure.SoundEvents.CAMERA_TIMER_TICK, Exposure.SoundEvents.CAMERA_TIMER_TICK_MUFFLED);

    protected CameraItem camera;

    public Timer(CameraItem camera) {
        this.camera = camera;
    }

    // --

    public long getStartTick(ItemStack stack) {
        return stack.getOrDefault(Exposure.DataComponents.TIMER_START_TICK, -1L);
    }

    public void setStartTick(ItemStack stack, long tick) {
        stack.set(Exposure.DataComponents.TIMER_START_TICK, tick >= 0 ? tick : null);
    }

    public long getEndTick(ItemStack stack) {
        return stack.getOrDefault(Exposure.DataComponents.TIMER_END_TICK, -1L);
    }

    public void setEndTick(ItemStack stack, long tick) {
        stack.set(Exposure.DataComponents.TIMER_END_TICK, tick >= 0 ? tick : null);
    }

    public long getLastReleaseTick(ItemStack stack) {
        return stack.getOrDefault(Exposure.DataComponents.TIMER_LAST_RELEASE_TICK, -1L);
    }

    public void setLastReleaseTick(ItemStack stack, long tick) {
        stack.set(Exposure.DataComponents.TIMER_LAST_RELEASE_TICK, tick >= 0 ? tick : null);
    }

    // --

    public boolean isTicking(CameraHolder holder, ItemStack stack) {
        return getEndTick(stack) > holder.asHolderEntity().level().getGameTime();
    }

    public int getRemainingTicks(CameraHolder holder, ItemStack stack) {
        return (int)Math.max(-1, getEndTick(stack) - holder.asHolderEntity().level().getGameTime());
    }

    public long getTicksSinceLastRelease(CameraHolder holder, ItemStack stack) {
        return holder.asHolderEntity().level().getGameTime() - getLastReleaseTick(stack);
    }

    // --

    public void start(CameraHolder holder, ItemStack stack, int ticks) {
        if (isTicking(holder, stack)) {
            LOGGER.warn("Camera timer was started when it was already ticking. Timer will be overriden. Holder: {}", holder);
        }

        long gameTime = holder.asHolderEntity().level().getGameTime();
        setStartTick(stack, gameTime);
        setEndTick(stack, gameTime + ticks);
    }

    public void stop(ItemStack stack) {
        // Not checking if the timer was running here, as this method is used as a safeguard in some places
        // (when opening configuration menu, for exaple) and it would spam the log unnecessarily
        setStartTick(stack, -1L);
        setEndTick(stack, -1L);
    }

    /**
     * @return true if state has changed.
     */
    public boolean tick(CameraHolder holder, ServerLevel level, ItemStack stack) {
        long releaseTick = getEndTick(stack);
        if (releaseTick <= -1L) {
            return false;
        }

        long currentTick = level.getGameTime();
        long remainingTicks = releaseTick - currentTick;

        if (remainingTicks < -5) {
            // Ignore if release tick was passed some time ago.
            // To not release when player drops or puts camera in chest or something and then picks up after some time.
            stop(stack);
            return true;
        }

        if (canGrabAttention(holder, level, stack)) {
            grabAttentionOfNearbyMobs(holder, level, stack);
        }

        if (remainingTicks == 0) {
            setEndTick(stack, currentTick); // this is needed for the camera 'release' method to know that to do. //TODO: should rewrite it probably
            setLastReleaseTick(stack, currentTick);
            if (stack.getItem() instanceof CameraItem cameraItem) {
                cameraItem.release(holder, stack);
            }
            stop(stack);
            return true;
        }

        if (remainingTicks % getTickingInterval(remainingTicks) == 0) {
            if (tickingSound != null) {
                float pitch = 0.8f + ((1f - (remainingTicks / 100f)) * 0.2f);
                camera.playServerSound(holder.asHolderEntity(), stack, tickingSound, !camera.isMuffled(stack) ? 1.5f : 1, pitch, 0);
            }
        }

        return false;
    }

    // -- Attention

    public boolean canGrabAttention(CameraHolder holder, ServerLevel level, ItemStack stack) {
        return Config.Server.TIMER_ATTRACTS_MOB_ATTENTION.get()
              && !camera.isMuffled(stack);
    }

    protected void grabAttentionOfNearbyMobs(CameraHolder holder, ServerLevel level, ItemStack stack) {
        Entity holderEntity = holder.asHolderEntity();
        Vec3 cameraPosition = camera.getPointOfView(holder, stack).pos();

        //TODO: fix weird movement, and maybe grab attention later if timer is long, to not force the mob to stand for 10 seconds

        holderEntity.level().getEntities(holderEntity, new AABB(holderEntity.blockPosition())
                    .inflate(Config.Server.TIMER_ATTENTION_RADIUS.get()))
              .stream()
              .filter(entity -> entity instanceof Mob)
              .map(entity -> ((Mob) entity))
              .filter(mob -> canGrabAttentionOf(holder, mob))
              .forEach(mob -> {
                  // Each entity has slightly different delay until looking
                  long startLookingTick = getStartTick(stack) + (mob.getId() % 15);
                  if (mob.level().getGameTime() > startLookingTick) {
                      mob.lookAt(EntityAnchorArgument.Anchor.EYES, cameraPosition);
                  }
              });
    }

    protected boolean canGrabAttentionOf(CameraHolder holder, Mob mob) {
        return mob.isAlive()
              && !mob.isSleeping()
              && !mob.getType().is(Exposure.Tags.Entities.IGNORES_CAMERA)
              && (mob.getTarget() == null || mob.getTarget().equals(holder.asHolderEntity()))
              && !mob.hasEffect(MobEffects.BLINDNESS)
              && mob.hasLineOfSight(holder.asHolderEntity());
    }

    // --

    protected int getTickingInterval(long remainingTicks) {
        if (remainingTicks > 100) return 10;
        if (remainingTicks > 50) return 6;
        if (remainingTicks > 25) return 4;
        return 2;
    }
}
