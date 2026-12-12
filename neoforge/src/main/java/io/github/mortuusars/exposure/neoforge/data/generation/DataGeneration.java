package io.github.mortuusars.exposure.neoforge.data.generation;

import io.github.mortuusars.exposure.Exposure;
import io.github.mortuusars.exposure.neoforge.data.generation.client.SoundsDatagen;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = Exposure.ID)
public class DataGeneration {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper helper = event.getExistingFileHelper();

        CompletableFuture<HolderLookup.Provider> registries = new BuiltInDatapackEntries(output, event.getLookupProvider()).getRegistryProvider();
        DatapackBuiltinEntriesProvider datapackEntries = new BuiltInDatapackEntries(output, registries);
        CompletableFuture<HolderLookup.Provider> datapackRegistries = datapackEntries.getRegistryProvider();

        // -- Server

        // -- Client
        generator.addProvider(event.includeClient(), new SoundsDatagen(output, helper));
    }
}
