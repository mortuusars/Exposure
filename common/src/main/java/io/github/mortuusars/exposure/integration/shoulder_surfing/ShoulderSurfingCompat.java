package io.github.mortuusars.exposure.integration.shoulder_surfing;

import com.github.exopandora.shouldersurfing.api.client.IShoulderSurfing;
import com.github.exopandora.shouldersurfing.api.client.Perspective;
import io.github.mortuusars.mortaar.client.Minecrft;
import org.jetbrains.annotations.Nullable;

public class ShoulderSurfingCompat {
    private static @Nullable Perspective perspectiveBefore;

    public static void onViewfinderOpen() {
        perspectiveBefore = Perspective.current();
        if (perspectiveBefore != Perspective.FIRST_PERSON
              && (perspectiveBefore == Perspective.SHOULDER_SURFING
                  || perspectiveBefore == Perspective.THIRD_PERSON_BACK
                  || Minecrft.playerOrThrow() != Minecrft.get().getCameraEntity())) { //TODO: this was dependent on camera before (and checked if camera is on stand), need to test again
            IShoulderSurfing.getInstance().changePerspective(Perspective.FIRST_PERSON);
        }
    }

    public static void onViewfinderClose() {
        if (perspectiveBefore != null) {
            IShoulderSurfing.getInstance().changePerspective(perspectiveBefore);
            perspectiveBefore = null;
        }
    }
}
