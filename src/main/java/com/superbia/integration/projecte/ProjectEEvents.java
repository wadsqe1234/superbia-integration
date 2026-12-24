package com.superbia.integration.projecte;

import com.superbia.integration.IntegrationConfig;
import com.superbia.integration.common.IntegrationLog;
import moze_intel.projecte.api.event.EMCRemapEvent;
import moze_intel.projecte.api.proxy.IEMCProxy;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.NeoForge;

/** ProjectE EMC remap diagnostic listener (loaded only with ProjectE). */
public final class ProjectEEvents {
    private static final String SUPERBIA_NAMESPACE = "superbia";

    /** Superbia items reported in the remap diagnostic line. */
    private static final String[] REPORTED_ITEMS = {
            "artificial_bedrock",
            "tiny_artificial_blackhole",
            "artificial_dark_matter",
            "pride_diamond_core",
            "superbia_nugget",
            "superbia_ingot",
            "galaxy_in_jar",
            "virtual_universe",
            "unstable_superbia_ingot",
            "superbia_block",
            "superbia_sword",
            "artificial_bedrock_smithing_template"
    };

    private ProjectEEvents() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EMCRemapEvent.class, ProjectEEvents::onEmcRemap);
    }

    /** Logs resolved Superbia EMC values after each ProjectE remap. */
    public static void onEmcRemap(EMCRemapEvent event) {
        if (!IntegrationConfig.projecteEnabled()) {
            return;
        }
        StringBuilder report = new StringBuilder();
        for (String path : REPORTED_ITEMS) {
            if (report.length() > 0) {
                report.append(' ');
            }
            report.append(path).append('=').append(emcOf(path));
        }
        IntegrationLog.info("projecte EMC remapped: {}", report);
    }

    private static long emcOf(String path) {
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(SUPERBIA_NAMESPACE, path));
        return item == null ? 0L : IEMCProxy.INSTANCE.getValue(item);
    }
}
