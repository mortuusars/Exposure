package io.github.mortuusars.exposure.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.mortuusars.exposure.world.entity.stand.SpyglassStand;
import io.github.mortuusars.mortaar.client.Minecrft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class SpyglassStandRenderer<T extends SpyglassStand> extends EquipmentStandRenderer<T> {
    public SpyglassStandRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    protected void renderItem(T entity, float entityYaw, float entityPitch, float partialTick,
                              PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();

        float scale = 2f;
        poseStack.scale(scale, scale, scale);
        poseStack.translate(0, 0.075, 0);
        poseStack.mulPose(Axis.XP.rotationDegrees(90));

        //BakedModel bakedModel = Minecrft.get().getItemRenderer().getItemModelShaper()
//              .getModelManager().getModel(ItemRenderer.SPYGLASS_IN_HAND_MODEL);
//        Minecrft.get().getItemRenderer().render(new ItemStack(Items.SPYGLASS), ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, false,
//              poseStack, bufferSource, packedLight, OverlayTexture.NO_OVERLAY, bakedModel);

        Minecrft.get().getItemRenderer().renderStatic(entity.getItem(), ItemDisplayContext.NONE, packedLight,
              OverlayTexture.NO_OVERLAY, poseStack, bufferSource, entity.level(), 0);

        poseStack.popPose();
    }
}
