package io.github.mortuusars.exposure.world.block;

import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.util.Vec3Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FlashBlock extends LightBlock {
    public static final int LIFETIME_TICKS = 8;
    public static boolean DEBUG = false;

    public FlashBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        level.scheduleTick(pos, this, LIFETIME_TICKS);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockState newState = state.getValue(WATERLOGGED)
              ? Blocks.WATER.defaultBlockState()
              : Blocks.AIR.defaultBlockState();
        level.setBlock(pos, newState, Block.UPDATE_ALL);
    }

    // --

    public boolean place(ServerLevel level, Vec3 origin, Vec3 direction, double spread, double power, double step) {
        Set<BlockPos> positions = new HashSet<>();

        List<Vec3> rays = Vec3Util.createCone(direction, spread, 45 / (spread / 45 * (power / 8)));
        for (Vec3 ray : rays) {
            ray = ray.normalize();
            BlockHitResult hitResult = level.clip(new ClipContext(origin, origin.add(ray.scale(power)),
                  ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty()));

            double rayMaxDistance = power;
            if (hitResult.getType() != HitResult.Type.MISS) {
                rayMaxDistance = Math.min(power, origin.subtract(hitResult.getLocation()).length());
            }

            for (double i = 0; i < rayMaxDistance; i += step) {
                BlockPos pos = BlockPos.containing(origin.add(ray.scale(i)));

                if (positions.contains(pos)) {
                    continue;
                }

                if (canPlaceAt(level, pos)) {
                    positions.add(pos);
                } else {
                    if (level.getBlockState(pos).canOcclude()) {
                        break;
                    }
                }
            }
        }

        if (positions.isEmpty()) {
            // This is a fallback of sorts, to spawn the flash at least somewhere
            @Nullable BlockPos posNearCamera = findClosestValidPosition(level, origin);
            if (posNearCamera != null) {
                positions.add(posNearCamera);
            }
        }

        for (BlockPos pos : positions) {
            double fallOff = Mth.clamp((origin.distanceTo(Vec3.atCenterOf(pos)) - 1) / power, 0.01, 1.0);
            double strength = 1.0 - fallOff;
            int lightLevel = Mth.ceil(strength * 15);

            BlockState state = Exposure.Blocks.FLASH.get().defaultBlockState()
                  .setValue(FlashBlock.LEVEL, lightLevel)
                  .setValue(FlashBlock.WATERLOGGED, level.getFluidState(pos).isSourceOfType(Fluids.WATER));
            level.setBlock(pos, state, Block.UPDATE_ALL_IMMEDIATE);

            if (DEBUG) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK_MARKER, state),
                      pos.getX() + 0.5f, pos.getY() + 0.5f, pos.getZ() + 0.5f, 1, 0, 0, 0, 0);
            }
        }

        if (DEBUG) {
            Exposure.LOGGER.info("Flash blocks placed: {}", positions.size());
        }

        return !positions.isEmpty();
    }

    public @Nullable BlockPos findClosestValidPosition(Level level, Vec3 origin) {
        BlockPos originPos = BlockPos.containing(origin);
        if (canPlaceAt(level, originPos))
            return originPos;
        else {
            for (Direction direction : Direction.values()) {
                BlockPos relative = originPos.relative(direction);
                if (canPlaceAt(level, relative)) {
                    return relative;
                }
            }
        }
        return null;
    }

    public boolean canPlaceAt(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || (state.is(Blocks.WATER) && level.getFluidState(pos).isSourceOfType(Fluids.WATER));
    }
}
