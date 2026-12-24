package com.superbia.integration.projecte;

import com.superbia.integration.IntegrationConfig;
import com.superbia.integration.common.IntegrationLog;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

/** Registers ProjectE remap diagnostics and logs initialization on common setup. */
public final class ProjectEIntegration {
    private ProjectEIntegration() {
    }

    public static void init(IEventBus modBus) {
        // Isolated so an API change only disables remap diagnostics.
        try {
            ProjectEEvents.register();
        } catch (Throwable t) {
            IntegrationLog.warn("projecte remap diagnostics unavailable: {}", t);
        }

        // SuperbiaEmcMapper is discovered by ProjectE's annotation scan; log after configs load.
        modBus.addListener(FMLCommonSetupEvent.class, event ->
                IntegrationLog.info("projecte integration initialized (emc_values={})",
                        IntegrationConfig.projecteEmcValues()));
    }
}
