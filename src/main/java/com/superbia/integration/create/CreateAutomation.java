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
 * Registers a NeoForge {@code ItemHandler} capability for the three Superbia machine block
 * entity types so Create logistics (funnels, chutes, mechanical arms) can automate them.
 * The block entity types are looked up by registry id (no Superbia class references) and
 * the handler only uses the vanilla {@link Container} interface.
 *
 * <p>Slot roles (from the Superbia block entity sources):</p>
 * <ul>
 *   <li>{@code superbia:dark_matter_lab}: slot 0 = catalyst (1 artificial black hole, insert
 *       only), slot 1 = output (extract only).</li>
 *   <li>{@code superbia:pride_matter_compressor}: slot 0 = input (swallowed on insert),
 *       slot 1 = output (extract only).</li>
 *   <li>{@code superbia:pride_origin_analyst}: slot 0 = material (insert), slot 1 = catalyst
 *       (1 artificial black hole, insert), slot 2 = output (extract only).</li>
 * </ul>
 * <p>All sides share the same handler (no per-face differentiation in this version).</p>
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
