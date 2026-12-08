package io.github.mortuusars.exposure.client.capture.action;

import io.github.mortuusars.exposure.Config;
import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.world.block.FlashBlock;
import io.github.mortuusars.mortaar.client.Minecrft;

//TODO: use instead of combined FlashAction
public class FlashDelayAction implements CaptureAction {
    protected long initializedAt;

    @Override
    public int requiredDelayTicks() {
        // Without the delay, light from the flash block might not apply in time,
        // resulting in the light not being visible on the photo.
        return Config.Client.FLASH_CAPTURE_DELAY_TICKS.get();
    }

    @Override
    public void initialize() {
        initializedAt = Minecrft.levelOrThrow().getGameTime();
    }

    @Override
    public void beforeCapture() {
        long ticksPassed = Minecrft.levelOrThrow().getGameTime() - initializedAt;
        if (ticksPassed > FlashBlock.LIFETIME_TICKS) {
            Exposure.LOGGER.warn("Capturing with delay of '{}' ticks can be too long for a flash to have an effect. " +
                  "The flash might disappear in that time. Try lowering the flash delay in config if flash is not applied.", ticksPassed);
        }
    }
}
