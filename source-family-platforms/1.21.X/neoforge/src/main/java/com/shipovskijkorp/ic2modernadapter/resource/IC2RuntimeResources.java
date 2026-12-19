package com.shipovskijkorp.ic2modernadapter.resource;

import java.io.IOException;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Optional;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.fml.loading.FMLPaths;

/** Installs a read-only, domain-specific in-memory pack. */
public final class IC2RuntimeResources {
    private static final Logger LOGGER = LoggerFactory.getLogger(IC2RuntimeResources.class);
    private static final String PACK_ID = "ic2ma_original_runtime";
    private static final RuntimePackCache PACKS = new RuntimePackCache(
            () -> IC2RuntimeResourceCompiler.compileClient(FMLPaths.GAMEDIR.get(), FluidBucketModels.neoForge()),
            () -> RuntimeRecipeImport.compile(FMLPaths.GAMEDIR.get(), true));

    public static void onAddPackFinders(AddPackFindersEvent event) {
        PackType packType = event.getPackType();
        event.addRepositorySource(consumer -> addRuntimePack(packType, consumer));
    }

    private static void addRuntimePack(PackType packType, Consumer<Pack> consumer) {
        RuntimePackDomain domain = packType == PackType.CLIENT_RESOURCES
                ? RuntimePackDomain.CLIENT : RuntimePackDomain.SERVER_DATA;
        CompiledIc2ResourcePack packData = compiled(domain, domain == RuntimePackDomain.CLIENT);
        if (packData == null) return;
        Component title = Component.literal(domain == RuntimePackDomain.CLIENT
                ? "IC2 Modern Adapter - Original IC2 Resources" : "IC2 Modern Adapter - Runtime Recipes");
        PackLocationInfo location = new PackLocationInfo(PACK_ID, title, PackSource.BUILT_IN, Optional.empty());
        Pack.ResourcesSupplier resources = new Pack.ResourcesSupplier() {
            @Override
            public net.minecraft.server.packs.PackResources openPrimary(PackLocationInfo info) {
                return new NeoForgeMemoryPackResources(info, packData, packType);
            }

            @Override
            public net.minecraft.server.packs.PackResources openFull(PackLocationInfo info, Pack.Metadata metadata) {
                return new NeoForgeMemoryPackResources(info, packData, packType);
            }
        };
        Pack pack = Pack.readMetaAndCreate(location, resources, packType,
                new PackSelectionConfig(true, Pack.Position.TOP, false));
        if (pack == null) {
            throw new IllegalStateException("Unable to create the IC2 Modern Adapter " + domain + " runtime pack");
        }
        consumer.accept(pack);
    }

    /** JEI and other integrations need recipe tables, not client image compilation. */
    public static void ensureCompiled() {
        compiled(RuntimePackDomain.SERVER_DATA, true);
    }

    /** True when a physical client must restart with the required archive installed. */
    public static boolean clientStartupBlocked() {
        return PACKS.clientStartupBlocked();
    }

    private static CompiledIc2ResourcePack compiled(RuntimePackDomain domain, boolean clientStartup) {
        try {
            CompiledIc2ResourcePack value = clientStartup ? PACKS.getForClientStartup(domain) : PACKS.get(domain);
            if (value == null) return null;
            LOGGER.debug("IC2 runtime {} pack: {} resources from {}", domain, value.size(), value.sourceArchive().getFileName());
            return value;
        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException("Unable to initialize IC2 Modern Adapter " + domain
                    + " from the original IC2 archive: " + e.getMessage(), e);
        }
    }

    private IC2RuntimeResources() {}
}
