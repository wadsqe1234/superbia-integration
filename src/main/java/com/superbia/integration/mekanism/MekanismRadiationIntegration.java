package com.superbia.integration.mekanism;

import com.superbia.api.SuperbiaItems;
import com.superbia.event.SuperbiaSetGuard;
import com.superbia.integration.IntegrationConfig;
import mekanism.api.radiation.IRadiationManager;
import mekanism.api.radiation.capability.IRadiationEntity;
import mekanism.api.radiation.capability.IRadiationShielding;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Mekanism radiation compatibility: Superbia armor uses the hazmat-suit shielding values
 * per slot (100% with the full set). Healing follows the core's {@code isGuarded}
 * full-set state, including its 20-tick grace period after a piece is removed.
 */
public final class MekanismRadiationIntegration {
    private static final double HELMET_SHIELDING = 0.25D;
    private static final double CHESTPLATE_SHIELDING = 0.40D;
    private static final double LEGGINGS_SHIELDING = 0.20D;
    private static final double BOOTS_SHIELDING = 0.15D;

    // Same name, interface and Void context as Mekanism's own capability tokens.
    private static final ItemCapability<IRadiationShielding, Void> RADIATION_SHIELDING =
            ItemCapability.createVoid(ResourceLocation.fromNamespaceAndPath("mekanism", "radiation_shielding"),
                    IRadiationShielding.class);
    private static final EntityCapability<IRadiationEntity, Void> RADIATION_ENTITY =
            EntityCapability.createVoid(ResourceLocation.fromNamespaceAndPath("mekanism", "radiation"),
                    IRadiationEntity.class);

    private MekanismRadiationIntegration() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(MekanismRadiationIntegration::onRegisterCapabilities);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, PlayerTickEvent.Post.class,
                MekanismRadiationIntegration::onPlayerTick);
    }

    private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        register(event, SuperbiaItems.SUPERBIA_HELMET.get(), HELMET_SHIELDING);
        register(event, SuperbiaItems.SUPERBIA_CHESTPLATE.get(), CHESTPLATE_SHIELDING);
        register(event, SuperbiaItems.SUPERBIA_LEGGINGS.get(), LEGGINGS_SHIELDING);
        register(event, SuperbiaItems.SUPERBIA_BOOTS.get(), BOOTS_SHIELDING);
    }

    private static void register(RegisterCapabilitiesEvent event, Item item, double shieldingValue) {
        IRadiationShielding shielding = () -> shieldingValue;
        event.registerItem(RADIATION_SHIELDING,
                (stack, ctx) -> IntegrationConfig.mekanismEnabled() ? shielding : null,
                item);
    }

    private static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && IntegrationConfig.mekanismEnabled()) {
            healExistingRadiation(player);
        }
    }

    static void healExistingRadiation(ServerPlayer player) {
        if (!SuperbiaSetGuard.isGuarded(player)) {
            return;
        }
        IRadiationEntity radiation = player.getCapability(RADIATION_ENTITY);
        if (radiation == null) {
            return;
        }
        double baseline = IRadiationManager.INSTANCE.baselineRadiation();
        if (radiation.getRadiation() > baseline) {
            radiation.set(baseline);
        }
    }
}
