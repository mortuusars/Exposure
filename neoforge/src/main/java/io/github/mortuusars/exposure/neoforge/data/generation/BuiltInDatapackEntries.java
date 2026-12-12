package io.github.mortuusars.exposure.neoforge.data.generation;

import io.github.mortuusars.exposure.Exposure;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;

import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class BuiltInDatapackEntries extends DatapackBuiltinEntriesProvider {
    public static final RegistrySetBuilder REGISTRIES = new RegistrySetBuilder();

    public BuiltInDatapackEntries(PackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, provider, REGISTRIES, Set.of(Exposure.ID));
    }
}