package com.superbia.integration;

import com.superbia.api.SuperbiaApi;
import com.superbia.integration.common.loot.KnifeBonusLootModifier;
import com.superbia.integration.common.IntegrationLog;
import com.superbia.integration.common.IntegrationSupportedCondition;
import com.superbia.integration.common.IntegrationGuideEntries;
import com.superbia.integration.create.CreateGoggles;
import com.superbia.integration.pinyin.PinyinIntegration;
import com.mojang.serialization.MapCodec;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Mod entry point; shared code must not reference target-mod classes. */
@Mod(SuperbiaIntegration.MODID)
public class SuperbiaIntegration {
    public static final String MODID = "superbia_integration";
    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MODID);

    static {
        LOOT_MODIFIERS.register("add_item", () -> KnifeBonusLootModifier.CODEC);
    }

    public SuperbiaIntegration(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, IntegrationConfig.SPEC);
        IntegrationLog.info("superbia api version {}", SuperbiaApi.API_VERSION);
        IntegrationSupportedCondition.register(modBus);
        LOOT_MODIFIERS.register(modBus);
        CreateGoggles.registerData(modBus);
        IntegrationGuideEntries.register();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            PinyinIntegration.register();
        }
        Integrations.init(modBus);
    }
}
