package com.superbia.integration.create;

import com.superbia.integration.IntegrationConfig;
import com.superbia.integration.common.IntegrationLog;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Registers Create automation and goggles compatibility when Create is loaded. */
public final class CreateIntegration {
    private CreateIntegration() {
    }

    public static void init(IEventBus modBus) {
        // The provider checks create.enabled and create.automation_bridge at lookup time.
        modBus.addListener(RegisterCapabilitiesEvent.class, CreateAutomation::onRegisterCapabilities);

        // Isolate the GogglesItem hook so a Create API change does not affect automation.
        try {
            CreateGogglesHook.register();
        } catch (Throwable t) {
            IntegrationLog.warn("create goggles hook unavailable: {}", t);
        }

        // Log on common setup, when config values are available.
        modBus.addListener(FMLCommonSetupEvent.class, event ->
                IntegrationLog.info("create integration initialized (automation_bridge={})",
                        IntegrationConfig.createAutomationBridge()));
    }
}
