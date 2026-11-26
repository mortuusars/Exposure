package io.github.mortuusars.exposure.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.mortuusars.exposure.client.animation.CameraModelPoses;
import io.github.mortuusars.exposure.client.animation.CameraPoses;
import io.github.mortuusars.exposure.integration.Mods;
import io.github.mortuusars.exposure.world.entity.viewfinder.*;
import io.github.mortuusars.exposure.world.item.camera.CameraItem;
import io.github.mortuusars.mortaar.client.Minecrft;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.AgeableListModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin<T extends LivingEntity> extends AgeableListModel<T> {
    @Shadow
    @Final
    public ModelPart leftArm;
    @Shadow
    @Final
    public ModelPart rightArm;

    // Allows reducing/removing arm bobbing. Doing the bobbing in reverse does not work correctly - arms shiver for some reason.
    @Unique
    private float exposure$LeftArmBobbingMultiplier = 1F;
    @Unique
    private float exposure$RightArmBobbingMultiplier = 1F;

    //TODO: improve bobbing cancellation

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/AnimationUtils;bobModelPart(Lnet/minecraft/client/model/geom/ModelPart;FF)V", ordinal = 0))
    void onSetupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (!(entity instanceof ViewfinderOperator operator)) {
            exposure$LeftArmBobbingMultiplier = 1F;
            exposure$RightArmBobbingMultiplier = 1F;
            return;
        }

        if (operator.getExposureViewfinder() instanceof ControlledViewfinder viewfinder
              && viewfinder.getItem().getItem() instanceof CameraItem item) {
            CameraPoses poses = CameraModelPoses.get(item);
            HumanoidArm arm = viewfinder instanceof CameraControlledViewfinderInHand cameraInHand && cameraInHand.getHand() == InteractionHand.OFF_HAND
                    ? Minecrft.options().mainHand().get().getOpposite()
                    : Minecrft.options().mainHand().get();

            if (viewfinder instanceof ControlledViewfinderOnStand viewfinderOnStand) {
                poses.applyStand((HumanoidModel<?>) (Object) this, entity, arm, viewfinderOnStand.getStand());
                exposure$LeftArmBobbingMultiplier = 1F;
                exposure$RightArmBobbingMultiplier = 1F;
                return;
            }

            if (item.isInSelfieMode(viewfinder.getItem())) {
                poses.applySelfie((HumanoidModel<?>) (Object) this, entity, arm, false);

                if (arm == HumanoidArm.LEFT) {
                    exposure$LeftArmBobbingMultiplier = 0F;
                    exposure$RightArmBobbingMultiplier = 1F;
                } else {
                    exposure$LeftArmBobbingMultiplier = 1F;
                    exposure$RightArmBobbingMultiplier = 0F;
                }

                return;
            }

            if (Minecrft.playerOrThrow().equals(entity)
                  && Mods.REAL_CAMERA.isLoaded()) {
                return;
            }

            poses.applyHolding(((HumanoidModel<?>) (Object) this), entity, arm);
            exposure$LeftArmBobbingMultiplier = arm == HumanoidArm.LEFT ? 0.1F : 0.5F;
            exposure$RightArmBobbingMultiplier = arm == HumanoidArm.RIGHT ? 0.1F : 0.5F;
            return;
        }

        if (entity.getMainHandItem().getItem() instanceof CameraItem camera
            && camera.isDisassembled(entity.getMainHandItem())) {
            CameraPoses poses = CameraModelPoses.get(camera);
            poses.applyDisassembled((HumanoidModel<?>) (Object) this, entity, Minecraft.getInstance().options.mainHand().get());
        } else if (entity.getOffhandItem().getItem() instanceof CameraItem camera
              && camera.isDisassembled(entity.getOffhandItem())) {
            CameraPoses poses = CameraModelPoses.get(camera);
            poses.applyDisassembled((HumanoidModel<?>) (Object) this, entity, Minecraft.getInstance().options.mainHand().get().getOpposite());
        }

        exposure$LeftArmBobbingMultiplier = 1F;
        exposure$RightArmBobbingMultiplier = 1F;
    }

    @WrapOperation(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/AnimationUtils;bobModelPart(Lnet/minecraft/client/model/geom/ModelPart;FF)V"))
    private void removeBobbing(ModelPart modelPart, float ageInTicks, float multiplier, Operation<Void> original) {
        if (exposure$LeftArmBobbingMultiplier != 1F && modelPart == leftArm) {
            multiplier = exposure$LeftArmBobbingMultiplier * -1;
        }
        if (exposure$RightArmBobbingMultiplier != 1F && modelPart == rightArm) {
            multiplier = exposure$RightArmBobbingMultiplier;
        }
        original.call(modelPart, ageInTicks, multiplier);
    }
}