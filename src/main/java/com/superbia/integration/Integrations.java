package com.superbia.integration;

import com.superbia.integration.common.IntegrationLog;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;

/**
 * Detects optional mods and dispatches their integration entry points.
 * Shared code must not reference target-mod classes; each entry point is isolated in try/catch.
 */
public final class Integrations {
    private Integrations() {
    }

    public static void init(IEventBus modBus) {
        IntegrationLog.info("detecting integrations: projecte={}, create={}, ae2={}, curios={}, iris={}, mekanism={}, farmersdelight={}",
                present("projecte"), present("create"), present("ae2"), present("curios"), present("iris"),
                present("mekanism"), present("farmersdelight"));

        if (present("projecte")) {
            IntegrationLog.info("projecte detected (version {})", installedVersion("projecte"));
            try {
                com.superbia.integration.projecte.ProjectEIntegration.init(modBus);
            } catch (Throwable t) {
                IntegrationLog.error("projecte integration failed to start", t);
            }
        } else {
            IntegrationLog.info("projecte integration skipped (mod projecte not loaded)");
        }

        if (present("create")) {
            IntegrationLog.info("create detected (version {})", installedVersion("create"));
            try {
                com.superbia.integration.create.CreateIntegration.init(modBus);
            } catch (Throwable t) {
                IntegrationLog.error("create integration failed to start", t);
            }
        } else {
            IntegrationLog.info("create integration skipped (mod create not loaded)");
        }

        if (present("ae2")) {
            IntegrationLog.info("ae2 detected (version {})", installedVersion("ae2"));
            try {
                com.superbia.integration.ae2.Ae2Integration.init(modBus);
            } catch (Throwable t) {
                IntegrationLog.error("ae2 integration failed to start", t);
            }
        } else {
            IntegrationLog.info("ae2 integration skipped (mod ae2 not loaded)");
        }

        if (present("curios")) {
            IntegrationLog.info("curios detected (version {})", installedVersion("curios"));
            try {
                com.superbia.integration.curios.CuriosIntegration.init(modBus);
            } catch (Throwable t) {
                IntegrationLog.error("curios integration failed to start", t);
            }
        } else {
            IntegrationLog.info("curios integration skipped (mod curios not loaded)");
        }

        if (present("mekanism")) {
            IntegrationLog.info("mekanism detected (version {})", installedVersion("mekanism"));
            try {
                com.superbia.integration.mekanism.MekanismRadiationIntegration.init(modBus);
            } catch (Throwable t) {
                IntegrationLog.error("mekanism integration failed to start", t);
            }
        } else {
            IntegrationLog.info("mekanism integration skipped (mod mekanism not loaded)");
        }

        if (present("farmersdelight")) {
            IntegrationLog.info("farmersdelight detected (version {})", installedVersion("farmersdelight"));
            try {
                com.superbia.integration.farmersdelight.FarmersDelightIntegration.init(modBus);
            } catch (Throwable t) {
                IntegrationLog.error("farmersdelight integration failed to start", t);
            }
        } else {
            IntegrationLog.info("farmersdelight integration skipped (mod farmersdelight not loaded)");
        }
    }

    static boolean present(String modid) {
        return ModList.get().isLoaded(modid);
    }

    /** True when the optional mod with this id is loaded. */
    public static boolean isIntegrationSupported(String modid) {
        return switch (modid) {
            case "projecte", "create", "ae2", "curios", "iris", "mekanism", "farmersdelight" -> present(modid);
            default -> false;
        };
    }

    static String installedVersion(String modid) {
        return ModList.get().getModContainerById(modid)
                .map(container -> String.valueOf(container.getModInfo().getVersion()))
                .orElse("unknown");
    }
}
