package com.superbia.integration.create;

import com.superbia.integration.IntegrationConfig;
import com.superbia.integration.common.IntegrationLog;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Create integration entry point. Only loaded by {@code Integrations} when Create is
 * present; the {@code init} signature contains no Create types.
 */
public final class CreateIntegration {
    private CreateIntegration() {
    }

    public static void init(IEventBus modBus) {
        // Capability registration runs on the mod bus after config loading; the provider
        // itself checks create.enabled / create.automation_bridge at runtime.
        modBus.addListener(RegisterCapabilitiesEvent.class, CreateAutomation::onRegisterCapabilities);

        // Engineer's Goggles hook (the only non-API Create class used). Isolated so a
        // changed or removed Create API only disables this feature; the capability bridge
        // and the rest of the game keep working.
        try {
            CreateGogglesHook.register();
        } catch (Throwable t) {
            IntegrationLog.warn("create goggles hook unavailable: {}", t);
        }

        // The "initialized" line is emitted on common setup, after configs are loaded
        // (config values are not readable during mod construction).
        modBus.addListener(FMLCommonSetupEvent.class, event ->
                IntegrationLog.info("create integration initialized (automation_bridge={})",
                        IntegrationConfig.createAutomationBridge()));
    }
}
