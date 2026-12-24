package com.superbia.integration;

import com.superbia.api.SuperbiaApi;
import com.superbia.integration.common.IntegrationLog;
import com.superbia.integration.common.IntegrationSupportedCondition;
import com.superbia.integration.common.IntegrationGuideEntries;
import com.superbia.integration.create.CreateGoggles;
import com.superbia.integration.pinyin.PinyinIntegration;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

/**
 * Mod entry point. Always loaded; never references any target mod type.
 */
@Mod(SuperbiaIntegration.MODID)
public class SuperbiaIntegration {
    public static final String MODID = "superbia_integration";

    public SuperbiaIntegration(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, IntegrationConfig.SPEC);
        IntegrationLog.info("superbia api version {}", SuperbiaApi.API_VERSION);
        IntegrationSupportedCondition.register(modBus);
        CreateGoggles.registerData(modBus);
        IntegrationGuideEntries.register();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            PinyinIntegration.register();
        }
        Integrations.init(modBus);
    }
}
