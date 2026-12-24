package com.superbia.integration.curios;

import com.superbia.api.PortableReaderApi;
import com.superbia.integration.IntegrationConfig;
import com.superbia.integration.common.IntegrationLog;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import top.theillusivec4.curios.api.CuriosApi;

/** Registers the Portable Black Hole Reader as a Curio and as an equipped-reader source. */
public final class CuriosIntegration {
    /** Registry id of the Superbia portable reader item. */
    public static final ResourceLocation PORTABLE_READER_ID =
            ResourceLocation.fromNamespaceAndPath("superbia", "artificial_blackhole_mobile_reader");

    private CuriosIntegration() {
    }

    public static void init(IEventBus modBus) {
        // Enqueue until registries and configs are ready.
        modBus.addListener(FMLCommonSetupEvent.class, event -> event.enqueueWork(CuriosIntegration::register));
    }

    private static void register() {
        if (!IntegrationConfig.curiosEnabled()) {
            IntegrationLog.info("curios integration disabled by config (enabled=false)");
            return;
        }
        Item reader = portableReader();
        if (reader == null || reader == Items.AIR) {
            IntegrationLog.warn("curios integration: item {} is not registered", PORTABLE_READER_ID);
            return;
        }
        CuriosApi.registerCurio(reader, PortableReaderCurio.INSTANCE);
        PortableReaderApi.registerSource(CuriosReaderSource.INSTANCE);
        IntegrationLog.info("curios integration initialized (portable reader equippable in any slot)");
    }

    /** Registered portable reader item, or {@code null} when absent. */
    static Item portableReader() {
        return BuiltInRegistries.ITEM.get(PORTABLE_READER_ID);
    }

    static boolean isPortableReader(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Item reader = portableReader();
        return reader != null && reader != Items.AIR && stack.is(reader);
    }
}
