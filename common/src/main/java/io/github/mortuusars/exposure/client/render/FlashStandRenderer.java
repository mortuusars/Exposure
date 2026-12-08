package io.github.mortuusars.exposure.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.mortuusars.exposure.ExposureClient;
import io.github.mortuusars.exposure.world.entity.stand.FlashStand;
import io.github.mortuusars.mortaar.Platform;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;

public class FlashStandRenderer<T extends FlashStand> extends EquipmentStandRenderer<T> {
    public FlashStandRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    protected void renderItem(T entity, float entityYaw, float entityPitch, float partialTick,
                              PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(-0.5f, 0f, -0.5f);

        BakedModel flashModel = Platform.Client.getModel(entity.isLit()
              ? ExposureClient.Models.FLASH_ON_STAND_LIT
              : ExposureClient.Models.FLASH_ON_STAND);
        blockRenderer.getModelRenderer().renderModel(poseStack.last(), bufferSource.getBuffer(RenderType.solid()),
              null, flashModel, 1.0f, 1.0f, 1.0f, packedLight, OverlayTexture.NO_OVERLAY);

        BakedModel sensorModel = Platform.Client.getModel(entity.isPrimed()
              ? ExposureClient.Models.FLASH_ON_STAND_SENSOR_PRIMED
              : ExposureClient.Models.FLASH_ON_STAND_SENSOR);
        int sensorLight = entity.isPrimed()
              ? LightTexture.pack(Math.max(LightTexture.block(packedLight), 13), LightTexture.sky(packedLight))
              : packedLight;
        blockRenderer.getModelRenderer().renderModel(poseStack.last(), bufferSource.getBuffer(RenderType.solid()),
              null, sensorModel, 1.0f, 1.0f, 1.0f, sensorLight, OverlayTexture.NO_OVERLAY);

        poseStack.popPose();
    }
}
