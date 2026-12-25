package com.superbia.integration;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Common config; values must only be read at runtime, not during mod construction. */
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
    public static final ModConfigSpec.BooleanValue MEKANISM_ENABLED;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("ProjectE integration").push("projecte");
        PROJECTE_ENABLED = builder
                .comment("Enable ProjectE hooks (EMC values and remap diagnostics).")
                .define("enabled", true);
        PROJECTE_EMC_VALUES = builder
                .comment("Contribute Superbia EMC mappings.")
                .define("emc_values", true);
        builder.pop();

        builder.comment("Create integration").push("create");
        CREATE_ENABLED = builder
                .comment("Enable Create hooks (automation and goggles).")
                .define("enabled", true);
        CREATE_AUTOMATION_BRIDGE = builder
                .comment("Expose machine ItemHandler capability for Create logistics.")
                .define("automation_bridge", true);
        builder.pop();

        builder.comment("AE2 integration").push("ae2");
        AE2_ENABLED = builder
                .comment("Enable AE2 hooks.")
                .define("enabled", true);
        AE2_STORAGE_BUS_BRIDGE = builder
                .comment("Expose bound Black Hole Interface channels to AE2 Storage Buses.")
                .define("storage_bus_bridge", true);
        builder.pop();

        builder.comment("Curios integration").push("curios");
        CURIOS_ENABLED = builder
                .comment("Allow the Portable Black Hole Reader as a Curio and hotkey reader.")
                .define("enabled", true);
        builder.pop();

        builder.comment("Mekanism integration").push("mekanism");
        MEKANISM_ENABLED = builder
                .comment("Enable Superbia armor radiation shielding and full-set radiation healing.")
                .define("enabled", true);
        builder.pop();

        builder.comment("Storage search (client-side)").push("search");
        PINYIN_SEARCH_ENABLED = builder
                .comment("Enable the pinyin search provider for Superbia storage terminals.")
                .define("pinyin_enabled", true);
        builder.pop();

        builder.comment("Iris shader compatibility (client)").push("iris");
        IRIS_FALLBACK_ENABLED = builder
                .comment("Use baked fallback rendering while an Iris shader pack is active.")
                .define("baked_fallback", true);
        builder.pop();

        SPEC = builder.build();
    }

    // Runtime getters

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

    public static boolean mekanismEnabled() {
        return MEKANISM_ENABLED.get();
    }

    public static boolean irisFallbackEnabled() {
        try {
            return IRIS_FALLBACK_ENABLED.get();
        } catch (IllegalStateException e) {
            return true;
        }
    }
}
