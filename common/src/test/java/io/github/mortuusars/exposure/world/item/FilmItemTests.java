package io.github.mortuusars.exposure.world.item;

import io.github.mortuusars.exposure.world.camera.ExposureType;
import io.github.mortuusars.exposure.world.camera.frame.Frame;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FilmItemTests {
    private static FilmItem filmWithFrames(List<Frame> frames) {
        return new FilmItem() {
            @Override
            public ExposureType getType() {
                return ExposureType.COLOR;
            }

            @Override
            public List<Frame> getStoredFrames(ItemStack stack) {
                return frames;
            }
        };
    }

    @Test
    void hasFrameAtRejectsNegativeIndices() {
        FilmItem film = filmWithFrames(Collections.nCopies(16, Frame.EMPTY));
        FilmItem emptyFilm = filmWithFrames(Collections.emptyList());

        assertFalse(film.hasFrameAt(null, -1));
        assertFalse(film.hasFrameAt(null, Integer.MIN_VALUE));
        assertFalse(emptyFilm.hasFrameAt(null, -1));
    }

    @Test
    void hasFrameAtChecksValidRange() {
        FilmItem film = filmWithFrames(Collections.nCopies(3, Frame.EMPTY));
        FilmItem emptyFilm = filmWithFrames(Collections.emptyList());

        assertFalse(emptyFilm.hasFrameAt(null, 0));
        assertTrue(film.hasFrameAt(null, 0));
        assertTrue(film.hasFrameAt(null, 2));
        assertFalse(film.hasFrameAt(null, 3));
    }
}
