package io.github.mortuusars.exposure.world.item.camera;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableMap;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class CameraSettingRegistry {
    private static final Map<ResourceLocation, CameraSetting<?>> REGISTRY = new HashMap<>();

    public static <T> CameraSetting<T> register(ResourceLocation id, CameraSetting<T> setting) {
        Preconditions.checkArgument(!REGISTRY.containsKey(id), "Setting with id '%s' is already registered.", id);
        REGISTRY.put(id, setting);
        return setting;
    }

    public static Map<ResourceLocation, CameraSetting<?>> getAll() {
        return ImmutableMap.copyOf(REGISTRY);
    }

    public static CameraSetting<?> byId(ResourceLocation id) {
        @Nullable CameraSetting<?> setting = REGISTRY.get(id);
        if (setting == null) {
            throw new IllegalStateException("Setting with id '" + id + "' is not registered.");
        }
        return setting;
    }

    public static ResourceLocation idOf(CameraSetting<?> setting) {
        for (Map.Entry<ResourceLocation, CameraSetting<?>> entry : REGISTRY.entrySet()) {
            if (entry.getValue().equals(setting)) {
                return entry.getKey();
            }
        }
        throw new IllegalStateException("Setting is not registered.");
    }
}
