package io.github.mortuusars.exposure.client.viewfinder;

import com.google.common.base.Function;
import com.google.common.base.Preconditions;
import io.github.mortuusars.exposure.world.entity.viewfinder.ControlledViewfinder;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public class ViewfinderDefinitions {
    private static final Map<ResourceLocation, Definition> DEFINITIONS = new HashMap<>();

    public static void register(ResourceLocation id, Definition definition) {
        Preconditions.checkState(!DEFINITIONS.containsKey(id), "Viewfinder with id '%s' is already registered.", id);
        DEFINITIONS.put(id, definition);
    }

    public static Definition get(ResourceLocation id) {
        return Preconditions.checkNotNull(DEFINITIONS.get(id), "Viewfinder with id '%s' is not registered.", id);
    }

    public record Definition(Function<ControlledViewfinder, ViewfinderInterface> constructor) {
    }
}
