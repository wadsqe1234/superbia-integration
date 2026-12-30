package com.superbia.integration.farmersdelight;

import com.superbia.integration.SuperbiaIntegration;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.player.Player;

/** Armor-bypassing damage source for the Blade of Reality Collapse; tagged in data. */
final class RealityCollapseDamage {
    static final ResourceKey<DamageType> TYPE = ResourceKey.create(Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(SuperbiaIntegration.MODID, "reality_collapse"));

    private RealityCollapseDamage() {
    }

    static DamageSource source(Player attacker) {
        Holder<DamageType> holder = attacker.level().registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(TYPE);
        return new DamageSource(holder, attacker);
    }
}
