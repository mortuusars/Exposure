package io.github.mortuusars.exposure.data.check;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.mortaar.client.Minecrft;
import net.minecraft.server.packs.resources.Resource;
import org.slf4j.Logger;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Reports any subtitle translations that are not used by any sound event defined in 'sounds.json'.
 */
public abstract class UnusedSubtitleTranslationsChecker {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static void checkAndReport() {
        Set<String> translations = new HashSet<>();
        Set<String> requiredSubtitles = new HashSet<>();

        try {
            for (Resource resource : Minecrft.get().getResourceManager().getResourceStack(Exposure.resource("lang/en_us.json"))) {
                translations.addAll(JsonParser.parseReader(resource.openAsReader())
                      .getAsJsonObject()
                      .keySet()
                      .stream()
                      .filter(key -> key.startsWith("subtitles."))
                      .collect(Collectors.toSet()));
            }

            LOGGER.info("Found {} subtitle translations in en_us.json", translations.size());

            for (Resource resource : Minecrft.get().getResourceManager().getResourceStack(Exposure.resource("sounds.json"))) {
                JsonObject obj = JsonParser.parseReader(resource.openAsReader()).getAsJsonObject();
                for (String entry : obj.keySet()) {
                    JsonObject entryObj = obj.getAsJsonObject(entry);
                    if (entryObj.has("subtitle")) {
                        String subtitle = entryObj.getAsJsonPrimitive("subtitle").getAsString();
                        requiredSubtitles.add(subtitle);
                    }
                }
            }

            LOGGER.info("Found {} subtitle(s) in sounds.json", requiredSubtitles.size());
        } catch (Exception e) {
            LOGGER.error("Cannot read sounds.json or en_us.json to check the subtitles.", e);
            return;
        }

        for (String subtitleKey : requiredSubtitles) {
            translations.remove(subtitleKey);
        }

        if (!translations.isEmpty()) {
            LOGGER.warn("{} subtitle translations are unused:", translations.size());

            for (String translation : translations) {
                LOGGER.warn(translation);
            }
        }

        boolean finished = true; // For breakpoint
    }
}
