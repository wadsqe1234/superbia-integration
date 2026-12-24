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

/**
 * Curios integration entry point. Only loaded by {@code Integrations} when Curios is
 * present; the {@code init} signature contains no Curios types.
 *
 * <p>Registers the Superbia Portable Black Hole Information Reader as a curio (valid in any
 * slot through the {@code curios:curio} item tag shipped with this mod) and registers a
 * {@link com.superbia.api.PortableReaderSource} backed by the player's equipped curios so
 * the core hotkey can open it while equipped.</p>
 */
public final class CuriosIntegration {
    /** Registry id of the Superbia portable reader item. */
    public static final ResourceLocation PORTABLE_READER_ID =
            ResourceLocation.fromNamespaceAndPath("superbia", "artificial_blackhole_mobile_reader");

    private CuriosIntegration() {
    }

    public static void init(IEventBus modBus) {
        // Registries and configs are ready on common setup; enqueue to the main thread.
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

    /** The Superbia portable reader item, or {@code null} if it is not registered. */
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
