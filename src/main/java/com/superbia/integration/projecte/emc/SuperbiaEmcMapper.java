package com.superbia.integration.projecte.emc;

import com.superbia.api.SuperbiaMachines;
import com.superbia.integration.IntegrationConfig;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import moze_intel.projecte.api.mapper.EMCMapper;
import moze_intel.projecte.api.mapper.IEMCMapper;
import moze_intel.projecte.api.mapper.collector.IMappingCollector;
import moze_intel.projecte.api.nss.NSSItem;
import moze_intel.projecte.api.nss.NormalizedSimpleStack;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * ProjectE EMC mapper for Superbia: crafting recipes via ProjectE mapping, Origin Analyst
 * conversions, and configured prices for Compressor and Dark Matter Lab outputs.
 */
@EMCMapper(requiredMods = {"superbia"})
public class SuperbiaEmcMapper implements IEMCMapper<NormalizedSimpleStack, Long> {
    /** Namespace of all Superbia items. */
    public static final String MOD_NAMESPACE = "superbia";

    /** Fixed reference EMC for the time-based Dark Matter Lab output. */
    public static final long EMC_ARTIFICIAL_DARK_MATTER = 2_048L;

    @Override
    public void addMappings(IMappingCollector<NormalizedSimpleStack, Long> mappingCollector,
                            ReloadableServerResources serverResources,
                            RegistryAccess registryAccess,
                            ResourceManager resourceManager) {
        if (!IntegrationConfig.projecteEnabled() || !IntegrationConfig.projecteEmcValues()) {
            return;
        }

        NormalizedSimpleStack blackhole = NSSItem.createItem(
                ResourceLocation.fromNamespaceAndPath(MOD_NAMESPACE, "tiny_artificial_blackhole"));
        NormalizedSimpleStack darkMatter = NSSItem.createItem(
                ResourceLocation.fromNamespaceAndPath(MOD_NAMESPACE, "artificial_dark_matter"));
        // Compressor: cheapest input has EMC 1; follow the current items-per-output config.
        mappingCollector.setValueBefore(blackhole, (long) SuperbiaMachines.compressorItemsPerOutput());
        mappingCollector.setValueBefore(darkMatter, EMC_ARTIFICIAL_DARK_MATTER);

        // Origin Analyst: configured vanilla material count + 1 black hole -> 1 core.
        int perCore = SuperbiaMachines.originAnalystItemsPerCore();
        for (SuperbiaMachines.Conversion conversion : SuperbiaMachines.originAnalystConversions()) {
            NormalizedSimpleStack material = NSSItem.createItem(conversion.material());
            NormalizedSimpleStack core = NSSItem.createItem(conversion.core());
            Object2IntOpenHashMap<NormalizedSimpleStack> inputs = new Object2IntOpenHashMap<>(2);
            inputs.mergeInt(material, perCore, Integer::sum);
            inputs.mergeInt(blackhole, 1, Integer::sum);
            mappingCollector.addConversion(1, core, inputs);
        }
    }

    @Override
    public String getName() {
        return "superbia-emc-mapper";
    }

    @Override
    public String getTranslationKey() {
        return "superbia_integration.mapping.superbia_emc_mapper";
    }

    @Override
    public String getDescription() {
        return "Adds Superbia machine conversions and direct values for machine-only outputs; "
                + "crafting recipes are derived by ProjectE's recipe mapping.";
    }
}
