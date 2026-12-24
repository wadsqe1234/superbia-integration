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
 * ProjectE EMC mapper for Superbia.
 *
 * <p>Superbia items are not given invented EMC values. Crafting recipes are handled by
 * ProjectE's own recipe mapping (including {@link PrideCraftingRecipeTypeMapper} for the
 * Superbia crafting table type), and the Origin Analyst machine recipes are registered
 * below as conversions so that ProjectE computes the core values from vanilla material
 * EMC. Machine outputs that have no fixed material recipe are handled specially: the
 * Compressor's black hole is priced at its current items-per-output config (the cheapest
 * item has EMC 1), and the Dark Matter Lab's artificial dark matter uses a fixed low
 * reference value (2048, the default gold ingot EMC).</p>
 *
 * <p>Discovered by ProjectE's {@code AnnotationHelper.getEMCMappers()} through the
 * {@link EMCMapper} annotation (public class + public no-arg constructor).</p>
 */
@EMCMapper(requiredMods = {"superbia"})
public class SuperbiaEmcMapper implements IEMCMapper<NormalizedSimpleStack, Long> {
    /** Namespace of all Superbia items. */
    public static final String MOD_NAMESPACE = "superbia";

    /** Fixed reference EMC for the time-only Dark Matter Lab output. */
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
        // Matter Compressor: arbitrary items, so the cheapest input (EMC 1) sets the price;
        // follow the current items-per-output config instead of a hard-coded default.
        mappingCollector.setValueBefore(blackhole, (long) SuperbiaMachines.compressorItemsPerOutput());
        // Dark Matter Lab: time-only output, fixed low reference value.
        mappingCollector.setValueBefore(darkMatter, EMC_ARTIFICIAL_DARK_MATTER);

        // Origin Analyst: perCore units of the vanilla material + 1 black hole -> 1 core.
        // Uses the core-side conversion table and config so EMC follows the machine rules.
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
