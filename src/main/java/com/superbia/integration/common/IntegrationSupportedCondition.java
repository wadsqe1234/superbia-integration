package com.superbia.integration.common;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.superbia.integration.Integrations;
import com.superbia.integration.SuperbiaIntegration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Data-pack condition that passes when the named optional mod is loaded. */
public record IntegrationSupportedCondition(String modId) implements ICondition {
    public static final MapCodec<IntegrationSupportedCondition> CODEC = RecordCodecBuilder.mapCodec(inst ->
            inst.group(Codec.STRING.fieldOf("modid").forGetter(IntegrationSupportedCondition::modId))
                    .apply(inst, IntegrationSupportedCondition::new));

    public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITION_CODECS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, SuperbiaIntegration.MODID);

    public static void register(IEventBus modBus) {
        CONDITION_CODECS.register("integration_supported", () -> CODEC);
        CONDITION_CODECS.register(modBus);
    }

    @Override
    public boolean test(IContext context) {
        return Integrations.isIntegrationSupported(modId);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
