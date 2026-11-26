package io.github.mortuusars.exposure.world.entity.stand;

import io.github.mortuusars.exposure.world.entity.viewfinder.ControlledViewfinderOnStand;
import io.github.mortuusars.exposure.world.entity.viewfinder.ViewfinderOperator;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class SpyglassStand extends ViewfinderStand {
    protected static final EntityDataAccessor<Float> DATA_ID_ZOOM =
          SynchedEntityData.defineId(SpyglassStand.class, EntityDataSerializers.FLOAT);

    public SpyglassStand(EntityType<? extends EquipmentStand> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ID_ZOOM, 0.5f);
    }

    // -- Zoom

    public float getZoom() {
        return getEntityData().get(DATA_ID_ZOOM);
    }

    public void setZoom(float zoom) {
        getEntityData().set(DATA_ID_ZOOM, Mth.clamp(zoom, 0.0f, 1.0f));
    }

    // -- Interact

    @Override
    protected @NotNull InteractionResult handleRegularInteraction(Player player, InteractionHand hand) {
        return scope(player, hand);
    }

    @Override
    protected InteractionResult handleSneakingInteraction(Player player, InteractionHand hand) {
        return scope(player, hand);
    }

    protected @NotNull InteractionResult scope(Player player, InteractionHand hand) {
        if (!isClientSide()) {
            player.openExposureViewfinder(new ControlledViewfinderOnStand(player, this));
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void openViewfinder(ViewfinderOperator operator) {
        super.openViewfinder(operator);
        playSound(SoundEvents.SPYGLASS_USE, 1, 1);
    }

    @Override
    public void closeViewfinder() {
        super.closeViewfinder();
        playSound(SoundEvents.SPYGLASS_STOP_USING, 1, 1);
    }

    // -- Save/Load

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Zoom", getZoom());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setZoom(tag.getFloat("Zoom"));
    }
}
