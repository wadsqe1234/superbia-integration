package com.superbia.integration;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Common config ({@code config/superbia_integration-common.toml}).
 *
 * <p>Values must only be read at runtime (event callbacks, providers, item methods),
 * never during construction/registration: the config file is loaded after mod
 * construction (see {@code CommonModLoader.begin()}).</p>
 */
public final class IntegrationConfig {
    private IntegrationConfig() {
    }

    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue PROJECTE_ENABLED;
    public static final ModConfigSpec.BooleanValue PROJECTE_EMC_VALUES;
    public static final ModConfigSpec.BooleanValue CREATE_ENABLED;
    public static final ModConfigSpec.BooleanValue CREATE_AUTOMATION_BRIDGE;
    public static final ModConfigSpec.BooleanValue PINYIN_SEARCH_ENABLED;
    public static final ModConfigSpec.BooleanValue AE2_ENABLED;
    public static final ModConfigSpec.BooleanValue AE2_STORAGE_BUS_BRIDGE;
    public static final ModConfigSpec.BooleanValue CURIOS_ENABLED;
    public static final ModConfigSpec.BooleanValue IRIS_FALLBACK_ENABLED;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("ProjectE integration").push("projecte");
        PROJECTE_ENABLED = builder
                .comment("Master switch for runtime ProjectE integration hooks (EMC values and EMC remap diagnostics) (default true)")
                .define("enabled", true);
        PROJECTE_EMC_VALUES = builder
                .comment("Write fixed EMC values for Superbia items via the EMC mapper (default true)")
                .define("emc_values", true);
        builder.pop();

        builder.comment("Create integration").push("create");
        CREATE_ENABLED = builder
                .comment("Master switch for runtime Create integration hooks (default true)")
                .define("enabled", true);
        CREATE_AUTOMATION_BRIDGE = builder
                .comment("Expose the NeoForge ItemHandler capability on Superbia machines for Create logistics (default true)")
                .define("automation_bridge", true);
        builder.pop();

        builder.comment("AE2 integration").push("ae2");
        AE2_ENABLED = builder
                .comment("Master switch for runtime AE2 integration hooks (default true)")
                .define("enabled", true);
        AE2_STORAGE_BUS_BRIDGE = builder
                .comment("Expose the bound channel of a Black Hole Interface as an AE2 storage bus target for direct read/write access (default true)")
                .define("storage_bus_bridge", true);
        builder.pop();

        builder.comment("Curios integration").push("curios");
        CURIOS_ENABLED = builder
                .comment("Make the Portable Black Hole Information Reader an equippable curio (any slot) that still opens from the storage hotkey while equipped (default true)")
                .define("enabled", true);
        builder.pop();

        builder.comment("Storage search (client-side)").push("search");
        PINYIN_SEARCH_ENABLED = builder
                .comment("Enable the built-in pinyin search provider for Superbia storage terminals (default true)")
                .define("pinyin_enabled", true);
        builder.pop();

        builder.comment("Iris shader compatibility (client)").push("iris");
        IRIS_FALLBACK_ENABLED = builder
                .comment("Use baked fallback rendering for Superbia custom shader effects while an Iris shader pack is active (default true)")
                .define("baked_fallback", true);
        builder.pop();

        SPEC = builder.build();
    }

    // ---- Runtime getters ----

    public static boolean projecteEnabled() {
        return PROJECTE_ENABLED.get();
    }

    public static boolean projecteEmcValues() {
        return PROJECTE_EMC_VALUES.get();
    }

    public static boolean createEnabled() {
        return CREATE_ENABLED.get();
    }

    public static boolean createAutomationBridge() {
        return CREATE_AUTOMATION_BRIDGE.get();
    }

    public static boolean pinyinSearchEnabled() {
        return PINYIN_SEARCH_ENABLED.get();
    }

    public static boolean ae2Enabled() {
        return AE2_ENABLED.get();
    }

    public static boolean ae2StorageBusBridgeEnabled() {
        return AE2_STORAGE_BUS_BRIDGE.get();
    }

    public static boolean curiosEnabled() {
        return CURIOS_ENABLED.get();
    }


    public static boolean irisFallbackEnabled() {
        try {
            return IRIS_FALLBACK_ENABLED.get();
        } catch (IllegalStateException e) {
            return true;
        }
    }
}
