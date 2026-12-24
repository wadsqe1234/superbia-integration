package com.superbia.integration.create;

import com.superbia.integration.IntegrationConfig;
import com.superbia.integration.common.IntegrationLog;
import com.superbia.integration.common.MachineItemHandler;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/**
 * Exposes the ItemHandler capability for the Dark Matter Laboratory, Matter Compressor and
 * Origin Analyst. Cleared channels are skipped at registration; all faces share one handler.
 */
public final class CreateAutomation {
    private static final String SUPERBIA_NAMESPACE = "superbia";

    private CreateAutomation() {
    }

    public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        register(event, "dark_matter_lab",
                new int[]{0}, new int[]{1}, new int[0], new int[]{1, 64});
        register(event, "pride_matter_compressor",
                new int[]{0}, new int[]{1}, new int[]{0}, new int[]{64, 64});
        register(event, "pride_origin_analyst",
                new int[]{0, 1}, new int[]{2}, new int[0], new int[]{64, 1, 64});
    }

    private static void register(RegisterCapabilitiesEvent event, String path,
                                 int[] insertSlots, int[] extractSlots, int[] swallowSlots, int[] slotLimits) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(SUPERBIA_NAMESPACE, path);
        BlockEntityType<?> type = BuiltInRegistries.BLOCK_ENTITY_TYPE.get(id);
        if (type == null) {
            IntegrationLog.warn("create automation bridge: block entity type {} not found, skipped", id);
            return;
        }
        registerForType(event, type, insertSlots, extractSlots, swallowSlots, slotLimits);
        IntegrationLog.info("create automation bridge: item handler registered for {}", id);
    }

    private static <BE extends BlockEntity> void registerForType(RegisterCapabilitiesEvent event,
                                                                 BlockEntityType<BE> type,
                                                                 int[] insertSlots, int[] extractSlots,
                                                                 int[] swallowSlots, int[] slotLimits) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> {
            if (!IntegrationConfig.createEnabled() || !IntegrationConfig.createAutomationBridge()) {
                return null;
            }
            if (!(be instanceof Container container)) {
                return null;
            }
            return new MachineItemHandler(container, insertSlots, extractSlots, swallowSlots, slotLimits);
        });
    }
}
