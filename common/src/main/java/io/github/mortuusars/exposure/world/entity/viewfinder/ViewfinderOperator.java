package io.github.mortuusars.exposure.world.entity.viewfinder;

import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ViewfinderOperator {
    default @Nullable ControlledViewfinder getExposureViewfinder() {
        throw new IllegalStateException("This method must be implemented.");
    }

    default void openExposureViewfinder(@NotNull ControlledViewfinder viewfinder) {
        throw new IllegalStateException("This method must be implemented.");
    }

    default void closeExposureViewfinder() {
        throw new IllegalStateException("This method must be implemented.");
    }

    // --

//    default float getExposureViewfinderActionAnim(float partialTick) {
//        throw new IllegalStateException("This method must be implemented.");
//    }
//
//    default void performExposureViewfinderAction() {
//        throw new IllegalStateException("This method must be implemented.");
//    }

    // --

    default LivingEntity asOperatorEntity() {
        return (LivingEntity) this;
    }
}
