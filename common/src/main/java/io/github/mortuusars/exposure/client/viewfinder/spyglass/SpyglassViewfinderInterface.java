package io.github.mortuusars.exposure.client.viewfinder.spyglass;

import com.mojang.logging.LogUtils;
import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.client.viewfinder.ViewfinderInterface;
import io.github.mortuusars.exposure.client.viewfinder.ViewfinderOverlay;
import io.github.mortuusars.exposure.client.viewfinder.ViewfinderZoom;
import io.github.mortuusars.exposure.network.packet.serverbound.ServerboundSpyglassStandSetZoomPacket;
import io.github.mortuusars.exposure.world.camera.component.FocalRange;
import io.github.mortuusars.exposure.world.entity.viewfinder.ControlledViewfinder;
import io.github.mortuusars.exposure.world.entity.viewfinder.ControlledViewfinderOnStand;
import io.github.mortuusars.exposure.world.entity.stand.SpyglassStand;
import io.github.mortuusars.mortaar.client.Minecrft;
import io.github.mortuusars.mortaar.client.resource.ColorScheme;
import io.github.mortuusars.mortaar.network.Packets;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import org.slf4j.Logger;

public class SpyglassViewfinderInterface extends ViewfinderInterface {
    public static final String SIDE_COLOR = "viewfinder.spyglass.side";

    public static final ResourceLocation SCOPE_TEXTURE = ResourceLocation.withDefaultNamespace("textures/misc/spyglass_scope.png");

    private static final Logger LOGGER = LogUtils.getLogger();

    public SpyglassViewfinderInterface(ControlledViewfinder viewfinder) {
        super(viewfinder);
    }

    @Override
    protected ViewfinderOverlay createOverlay() {
        return new ViewfinderOverlay(this, SCOPE_TEXTURE)
              .setSideColor(ColorScheme.getColorOrDefault(SIDE_COLOR, 0xFA1B1104));
    }

    @Override
    protected ViewfinderZoom createZoom() {
        if (!(getViewfinder() instanceof ControlledViewfinderOnStand viewfinderOnStand)
              || !(viewfinderOnStand.getStand() instanceof SpyglassStand spyglassStand)) {
            LOGGER.error("SpyglassViewfinderInterface works only with SpyglassStand.");
            return new ViewfinderZoom(this, FocalRange.DEFAULT, 0.5);
        }

        return new ViewfinderZoom(this, new FocalRange(35, 200), spyglassStand.getZoom()) {
            @Override
            protected void onChanged() {
                Packets.sendToServer(new ServerboundSpyglassStandSetZoomPacket(spyglassStand.getId(), (float)getZoom()));
                Minecrft.levelOrThrow().playSound(Minecrft.playerOrThrow(), getViewfinder().getHolder().asHolderEntity(),
                      Exposure.SoundEvents.CAMERA_LENS_RING_CLICK.get(), SoundSource.PLAYERS, 0.75f, 1f);
            }
        };
    }
}
