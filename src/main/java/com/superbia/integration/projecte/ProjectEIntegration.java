package com.superbia.integration.projecte;

import com.superbia.integration.IntegrationConfig;
import com.superbia.integration.common.IntegrationLog;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * ProjectE integration entry point. Only loaded by {@code Integrations} when ProjectE
 * is present; the {@code init} signature contains no ProjectE types.
 */
public final class ProjectEIntegration {
    private ProjectEIntegration() {
    }

    public static void init(IEventBus modBus) {
        // Game-bus diagnostics: log resolved EMC values after every remap.
        // Isolated so an API change only disables the diagnostic line, not the EMC
        // mappings discovered by ProjectE's annotation scan.
        try {
            ProjectEEvents.register();
        } catch (Throwable t) {
            IntegrationLog.warn("projecte remap diagnostics unavailable: {}", t);
        }

        // The EMC mapper (SuperbiaEmcMapper) is discovered by ProjectE's own annotation
        // scan (@EMCMapper); nothing to register here. No items, blocks or capabilities
        // are registered by this version.
        //
        // Config values are not available during mod construction (configs are loaded
        // after mod construction), so the "initialized" line is emitted on common setup
        // where the configured emc_values flag can be read safely.
        modBus.addListener(FMLCommonSetupEvent.class, event ->
                IntegrationLog.info("projecte integration initialized (emc_values={})",
                        IntegrationConfig.projecteEmcValues()));
    }
}
