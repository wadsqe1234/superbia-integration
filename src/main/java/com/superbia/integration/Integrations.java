package com.superbia.integration;

import com.superbia.integration.common.IntegrationLog;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;

/**
 * Target mod detection and dispatch.
 *
 * <p>Shared code: this class must never import or reference any target mod type.
 * A target mod is optional: the integration is active whenever the target mod is
 * installed in the same Minecraft 1.21.1 instance (no target-mod version gate) and is
 * skipped with a log line when absent. Each entry point is isolated in its own
 * {@code try/catch (Throwable)} so one failing integration never prevents the other one
 * (or Superbia) from starting.</p>
 */
public final class Integrations {
    private Integrations() {
    }

    public static void init(IEventBus modBus) {
        IntegrationLog.info("detecting integrations: projecte={}, create={}, ae2={}, curios={}, iris={}",
                present("projecte"), present("create"), present("ae2"), present("curios"), present("iris"));

        if (present("projecte")) {
            IntegrationLog.info("projecte detected (version {})", installedVersion("projecte"));
            try {
                com.superbia.integration.projecte.ProjectEIntegration.init(modBus);
            } catch (Throwable t) {
                IntegrationLog.error("projecte integration failed to start: {}", t);
            }
        } else {
            IntegrationLog.info("projecte integration skipped (mod projecte not loaded)");
        }

        if (present("create")) {
            IntegrationLog.info("create detected (version {})", installedVersion("create"));
            try {
                com.superbia.integration.create.CreateIntegration.init(modBus);
            } catch (Throwable t) {
                IntegrationLog.error("create integration failed to start: {}", t);
            }
        } else {
            IntegrationLog.info("create integration skipped (mod create not loaded)");
        }

        if (present("ae2")) {
            IntegrationLog.info("ae2 detected (version {})", installedVersion("ae2"));
            try {
                com.superbia.integration.ae2.Ae2Integration.init(modBus);
            } catch (Throwable t) {
                IntegrationLog.error("ae2 integration failed to start: {}", t);
            }
        } else {
            IntegrationLog.info("ae2 integration skipped (mod ae2 not loaded)");
        }

        if (present("curios")) {
            IntegrationLog.info("curios detected (version {})", installedVersion("curios"));
            try {
                com.superbia.integration.curios.CuriosIntegration.init(modBus);
            } catch (Throwable t) {
                IntegrationLog.error("curios integration failed to start: {}", t);
            }
        } else {
            IntegrationLog.info("curios integration skipped (mod curios not loaded)");
        }
    }

    static boolean present(String modid) {
        return ModList.get().isLoaded(modid);
    }

    /**
     * True when the optional integration named by its modid is installed. The add-on is
     * built for Minecraft 1.21.1, so any target mod loaded in this instance targets the
     * same game version; no target-mod version comparison is done.
     */
    public static boolean isIntegrationSupported(String modid) {
        return switch (modid) {
            case "projecte", "create", "ae2", "curios", "iris" -> present(modid);
            default -> false;
        };
    }

    static String installedVersion(String modid) {
        return ModList.get().getModContainerById(modid)
                .map(container -> String.valueOf(container.getModInfo().getVersion()))
                .orElse("unknown");
    }
}
