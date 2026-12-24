package com.superbia.integration.ae2;

import appeng.api.AECapabilities;
import appeng.api.storage.MEStorage;
import com.superbia.integration.IntegrationConfig;
import com.superbia.integration.common.IntegrationLog;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * AE2 integration entry point. Only loaded by {@code Integrations} when AE2 is present;
 * the {@code init} signature contains no AE2 types.
 *
 * <p>Registers the {@code AECapabilities.ME_STORAGE} capability on the Superbia Black Hole
 * Interface block entity type (looked up by registry id, so no core internal class is
 * referenced). The capability exposes the interface's bound storage channel directly.</p>
 */
public final class Ae2Integration {
    /** Registry id of the Superbia Black Hole Interface block entity type. */
    public static final ResourceLocation INTERFACE_BE_ID =
            ResourceLocation.fromNamespaceAndPath("superbia", "artificial_blackhole_interface");

    private Ae2Integration() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(Ae2Integration::onRegisterCapabilities);
        // The "initialized" line is emitted on common setup, after configs are loaded.
        modBus.addListener(FMLCommonSetupEvent.class, event ->
                IntegrationLog.info("ae2 integration initialized (storage_bus_bridge={})",
                        IntegrationConfig.ae2StorageBusBridgeEnabled()));
    }

    private static <BE extends BlockEntity> void registerTyped(RegisterCapabilitiesEvent event, BlockEntityType<BE> type) {
        event.registerBlockEntity(AECapabilities.ME_STORAGE, type, (be, side) -> provideStorage(be, side));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        BlockEntityType<?> interfaceType = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(INTERFACE_BE_ID);
        if (interfaceType == null) {
            IntegrationLog.warn("ae2 storage bus bridge: block entity type {} is not registered", INTERFACE_BE_ID);
            return;
        }
        registerTyped(event, (BlockEntityType) interfaceType);
    }

    private static MEStorage provideStorage(BlockEntity be, Direction side) {
        if (!IntegrationConfig.ae2Enabled() || !IntegrationConfig.ae2StorageBusBridgeEnabled()) {
            return null;
        }
        if (be == null || be.isRemoved() || !(be.getLevel() instanceof ServerLevel serverLevel)) {
            return null;
        }
        return new Ae2InterfaceStorage(serverLevel, be.getBlockPos());
    }
}
