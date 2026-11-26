package io.github.mortuusars.exposure.neoforge.mixin.viewfinder;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.mortuusars.exposure.Config;
import io.github.mortuusars.exposure.client.viewfinder.ViewfinderInterface;
import io.github.mortuusars.exposure.client.viewfinder.camera.CameraViewfinderInterface;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin<T extends LivingEntity, M extends HumanoidModel<T>, A extends HumanoidModel<T>> extends RenderLayer<T, M> {
    public HumanoidArmorLayerMixin(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    @Inject(method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V", at = @At("HEAD"), cancellable = true)
    private void onRenderArmorPiece(PoseStack arg, MultiBufferSource arg2, T arg3, EquipmentSlot arg4, int i,
                                    A arg5, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                                    float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (ViewfinderInterface.getCurrent() instanceof CameraViewfinderInterface cameraInterface
              && cameraInterface.getSelfie().isInSelfieMode()) {
            switch (Config.Client.VIEWFINDER_ARMOR_VISIBILITY.get()) {
                case HIDE_HELMET -> {
                    if (arg4 == EquipmentSlot.HEAD) {
                        ci.cancel();
                    }
                }
                case HIDE_ALL -> {
                    if (arg4.isArmor()) {
                        ci.cancel();
                    }
                }
            }
        }
    }
}
