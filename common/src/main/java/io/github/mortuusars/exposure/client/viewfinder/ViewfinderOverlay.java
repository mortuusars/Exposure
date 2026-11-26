package io.github.mortuusars.exposure.client.viewfinder;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.mortuusars.mortaar.client.Minecrft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class ViewfinderOverlay extends ViewfinderComponent<ViewfinderInterface> {
    protected ResourceLocation overlayTexture;
    protected Rect2i opening;
    protected int sideColor;
    protected float scale;
    protected float bobX = 0f;
    protected float bobY = 0f;
    protected float attackAnim = 0f;
    protected float xRot;
    protected float yRot;
    protected float xRotO;
    protected float yRotO;

    public ViewfinderOverlay(ViewfinderInterface viewfinder, ResourceLocation overlayTexture) {
        super(viewfinder);
        this.overlayTexture = overlayTexture;
        this.opening = createOpening();
        this.sideColor = 0xFA1A1917;
        this.scale = 0.5f;
        this.xRot = Minecrft.get().getCameraEntity() instanceof Entity entity ? entity.getXRot() : 0f;
        this.yRot = Minecrft.get().getCameraEntity() instanceof Entity entity ? entity.getYRot() : 0f;
        this.xRotO = xRot;
        this.yRotO = yRot;
    }

    public ResourceLocation getOverlayTexture() {
        return overlayTexture;
    }

    public int getSideColor() {
        return sideColor;
    }

    public ViewfinderOverlay setSideColor(int sideColor) {
        this.sideColor = sideColor;
        return this;
    }

    public Rect2i getOpening() {
        return opening;
    }

    public float getScale() {
        return scale;
    }

    protected Rect2i createOpening() {
        int width = Minecrft.get().getWindow().getGuiScaledWidth();
        int height = Minecrft.get().getWindow().getGuiScaledHeight();
        int size = Math.min(width, height);
        return new Rect2i((width - size) / 2, (height - size) / 2, size, size);
    }

    // --

    @Override
    public void resize(int windowWidth, int windowHeight) {
        opening = createOpening();
    }

    @Override
    public void update(DeltaTracker deltaTracker) {
        scale = Mth.lerp(Mth.clamp(Minecrft.get().getTimer().getGameTimeDeltaTicks(), 0, 1), scale, 1.0f);
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Rect2i opening = getOpening();

        graphics.pose().pushPose();

        // Set "pivot" to the opening center to animate scale and other effect around it, instead of top left corner.
        float openingCenterX = opening.getX() + opening.getWidth() / 2f;
        float openingCenterY = opening.getY() + opening.getHeight() / 2f;
        graphics.pose().translate(openingCenterX, openingCenterY, 0);
        graphics.pose().scale(scale, scale, scale);
        applyBob(graphics.pose(), deltaTracker);
        applyAttackAnimation(graphics.pose(), deltaTracker);
        applyMovementDelay(graphics.pose(), deltaTracker);
        graphics.pose().translate(-(openingCenterX), -(openingCenterY), 0);

        RenderSystem.enableDepthTest();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

        renderSideCovers(graphics, deltaTracker);

        graphics.pose().pushPose();
        graphics.pose().translate(opening.getX(), opening.getY(), 0);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        renderOpening(graphics, deltaTracker);
        graphics.pose().popPose();

        graphics.pose().popPose();

        renderWidgets(graphics, deltaTracker);

        RenderSystem.disableDepthTest();
    }

    public void renderSideCovers(GuiGraphics graphics, DeltaTracker deltaTracker) {
        // -9999 to cover all screen when overlay is scaled down
        Rect2i opening = getOpening();
        // Left
        graphics.fill(RenderType.guiOverlay(),
              -9999, -9999, opening.getX(),
              opening.getY() + opening.getHeight() + 9999,
              sideColor);
        // Top
        graphics.fill(RenderType.guiOverlay(),
              opening.getX(), opening.getY() - 9999,
              opening.getX() + opening.getWidth(), opening.getY(),
              sideColor);
        // Right
        graphics.fill(RenderType.guiOverlay(),
              opening.getX() + opening.getWidth(), opening.getY() - 9999,
              opening.getX() + opening.getWidth() + 9999, opening.getY() + opening.getHeight() + 9999,
              sideColor);
        // Bottom
        graphics.fill(RenderType.guiOverlay(),
              opening.getX(), opening.getY() + opening.getHeight(),
              opening.getX() + opening.getWidth(), opening.getY() + opening.getHeight() + 9999,
              sideColor);
    }

    public void renderOpening(GuiGraphics graphics, DeltaTracker deltaTracker) {
        renderOverlayTexture(graphics, deltaTracker);
    }

    public void renderOverlayTexture(GuiGraphics graphics, DeltaTracker deltaTracker) {
        RenderSystem.enableBlend();
        graphics.blit(getOverlayTexture(), 0, 0, 0, 0, opening.getWidth(), opening.getHeight(), opening.getWidth(), opening.getHeight());
        RenderSystem.disableBlend();
    }

    protected void renderWidgets(GuiGraphics graphics, DeltaTracker deltaTracker) {
    }

    // --

    public void applyBob(PoseStack poseStack, DeltaTracker deltaTracker) {
        if (!Minecrft.options().bobView().get() || !(Minecrft.get().getCameraEntity() instanceof Player player)) {
            return;
        }

        float walkDist = Mth.lerp(deltaTracker.getGameTimeDeltaTicks(), player.walkDistO, player.walkDist);
        float strength = Mth.lerp(deltaTracker.getGameTimeDeltaTicks(), player.oBob, player.bob);
        float x = Mth.sin(walkDist * (float) Math.PI) * strength;
        float y = Math.abs(Mth.cos(walkDist * (float) Math.PI) * strength);

        float delta = Math.min(deltaTracker.getGameTimeDeltaTicks(), 1f);
        bobX = Mth.lerp(delta, bobX, x);
        bobY = Mth.lerp(delta, bobY, y);
        double guiScale = Minecrft.get().getWindow().getGuiScale();
        poseStack.translate(bobX * 100 / guiScale, bobY * 200 / guiScale, 0.0F);
        float scale = this.scale - (bobY * 0.25f);
        poseStack.scale(scale, scale, scale);
    }

    public void applyAttackAnimation(PoseStack poseStack, DeltaTracker deltaTracker) {
        if (!(Minecrft.get().getCameraEntity() instanceof LivingEntity entity)) {
            return;
        }

        float attack = entity.attackAnim;
        if (attack > 0.1f) {
            attack = 1f - attack;
        }

        float delta = Math.min(deltaTracker.getGameTimeDeltaTicks(), 1f);
        attackAnim = Mth.lerp(delta, attackAnim, attack);

        poseStack.scale(1f - attackAnim * 0.1f, 1f - attackAnim * 0.2f, 1f - attackAnim * 0.1f);
        poseStack.mulPose(Axis.ZN.rotationDegrees(Mth.lerp(attackAnim, 0, 5)));
        double guiScale = Minecrft.get().getWindow().getGuiScale();
        poseStack.translate(0, 60f / guiScale * attackAnim, 0);
    }

    public void applyMovementDelay(PoseStack poseStack, DeltaTracker deltaTracker) {
        float delta = Math.min(deltaTracker.getGameTimeDeltaTicks() * 0.6f, 1.0f);
        xRotO = Mth.lerp(delta, xRotO, xRot);
        yRotO = Mth.lerp(delta, yRotO, yRot);
        xRot = Minecrft.get().gameRenderer.getMainCamera().getXRot();
        yRot = Minecrft.get().gameRenderer.getMainCamera().getYRot();
        double guiScale = Minecrft.get().getWindow().getGuiScale();
        double horizontalDelay = (yRot - yRotO) / guiScale * 3;
        double verticalDelay = (xRot - xRotO) / guiScale * 3;
        poseStack.translate(-horizontalDelay, -verticalDelay, 0);
    }
}
