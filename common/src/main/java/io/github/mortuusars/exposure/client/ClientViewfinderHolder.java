package io.github.mortuusars.exposure.client;

import io.github.mortuusars.exposure.client.viewfinder.ViewfinderInterface;
import org.jetbrains.annotations.Nullable;

public interface ClientViewfinderHolder {
    @Nullable ViewfinderInterface getExposureViewfinderClient();
}
