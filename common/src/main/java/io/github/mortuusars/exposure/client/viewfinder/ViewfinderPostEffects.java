package io.github.mortuusars.exposure.client.viewfinder;

import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.systems.RenderSystem;
import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.mortaar.client.Minecrft;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.Map;
import java.util.TreeMap;

public class ViewfinderPostEffects extends ViewfinderComponent<ViewfinderInterface> implements AutoCloseable {
    protected Map<ResourceLocation, PostChain> effects = new TreeMap<>();
    protected boolean active;

    public ViewfinderPostEffects(ViewfinderInterface viewfinderInterface) {
        super(viewfinderInterface);
    }

    // --

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    // --

    public void apply(ResourceLocation location) {
        if (effects.containsKey(location)) {
            return;
        }

        try {
            Minecraft minecraft = Minecrft.get();
            PostChain effect = new PostChain(
                  minecraft.getTextureManager(),
                  minecraft.getResourceManager(),
                  minecraft.getMainRenderTarget(),
                  location);
            effect.resize(minecraft.getWindow().getWidth(), minecraft.getWindow().getHeight());
            effects.put(location, effect);
        } catch (IOException e) {
            Exposure.LOGGER.warn("Failed to load shader: {}", location, e);
        } catch (JsonSyntaxException e) {
            Exposure.LOGGER.warn("Failed to parse shader: {}", location, e);
        }
    }

    public void applyExclusive(ResourceLocation location) {
        if (effects.size() == 1 && effects.containsKey(location)) {
            return;
        }

        removeAll();
        apply(location);
    }

    public void remove(ResourceLocation location) {
        @Nullable PostChain effect = effects.remove(location);
        if (effect != null) {
            effect.close();
        }
    }

    public void removeAll() {
        effects.values().forEach(PostChain::close);
        effects.clear();
    }

    @Override
    public void close() {
        removeAll();
    }

    // --

    @Override
    public void resize(int width, int height) {
        effects.values().forEach(effect -> effect.resize(width, height));
    }

    @Override
    public void renderTick() {
        setActive(getInterface().isLookingThrough());
        if (isActive()) {
            process();
        }
    }

    /**
     * Processes all current effects (if present).
     */
    public void process() {
        if (!effects.isEmpty()) {
            RenderSystem.disableBlend();
            RenderSystem.disableDepthTest();
            RenderSystem.resetTextureMatrix();
            effects.values().forEach(effect -> effect.process(Minecrft.get().getTimer().getGameTimeDeltaTicks()));
        }
    }
}
