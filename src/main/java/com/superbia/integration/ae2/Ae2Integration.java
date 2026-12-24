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

/** Registers AE2's ME storage capability on the Superbia Black Hole Interface. */
public final class Ae2Integration {
    /** Block entity registry id of the Black Hole Interface. */
    public static final ResourceLocation INTERFACE_BE_ID =
            ResourceLocation.fromNamespaceAndPath("superbia", "artificial_blackhole_interface");

    private Ae2Integration() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(Ae2Integration::onRegisterCapabilities);
        // Log after configs are loaded.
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
