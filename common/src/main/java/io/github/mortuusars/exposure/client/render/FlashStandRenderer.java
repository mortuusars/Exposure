package io.github.mortuusars.exposure.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.mortuusars.exposure.world.entity.stand.FlashStand;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.state.BlockState;

public class FlashStandRenderer<T extends FlashStand> extends EquipmentStandRenderer<T> {
    public FlashStandRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    protected void renderItem(T entity, float entityYaw, float entityPitch, float partialTick,
                              PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();

        float scale = 0.4f;
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-0.5, 0, -0.5);

        BlockState lamp = Blocks.REDSTONE_LAMP.defaultBlockState().setValue(RedstoneLampBlock.LIT, entity.isLit());
        blockRenderer.renderSingleBlock(lamp, poseStack, bufferSource, packedLight, OverlayTexture.NO_OVERLAY);

        poseStack.translate(0, 0.75, 0);
        BlockState torch = Blocks.REDSTONE_TORCH.defaultBlockState().setValue(RedstoneTorchBlock.LIT, entity.isPrimed());
        blockRenderer.renderSingleBlock(torch, poseStack, bufferSource, entity.isPrimed() ? LightTexture.FULL_BRIGHT : packedLight, OverlayTexture.NO_OVERLAY);

        poseStack.popPose();
    }
}
