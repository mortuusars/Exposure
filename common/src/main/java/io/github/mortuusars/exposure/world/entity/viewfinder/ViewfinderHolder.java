package io.github.mortuusars.exposure.world.entity.viewfinder;

import net.minecraft.world.entity.Entity;

public interface ViewfinderHolder {
    default Entity asHolderEntity() {
        return ((Entity) this);
    }
}
