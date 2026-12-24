package com.superbia.integration.pinyin;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.superbia.api.storage.StorageSearchApi;
import com.superbia.api.storage.StorageSearchEntry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class PinyinSearchApiTest {
    private static final String PROVIDER_ID = "superbia_integration:test-pinyin";
    private static PinyinMatcher matcher;

    @BeforeAll
    static void loadDictionary() {
        matcher = PinyinMatcher.loadDefault();
    }

    @AfterEach
    void unregisterProvider() {
        StorageSearchApi.unregister(PROVIDER_ID);
    }

    @Test
    void registersAndMatchesThroughCoreApi() {
        StorageSearchApi.register(PROVIDER_ID, 100, new PinyinSearchProvider(matcher, () -> true));
        assertTrue(StorageSearchApi.providerIds().contains(PROVIDER_ID));

        StorageSearchEntry iron = new StorageSearchEntry("minecraft:iron_ingot", "铁锭", "minecraft");
        assertTrue(StorageSearchApi.matchesOptional(iron, "tieding"));
        assertTrue(StorageSearchApi.matchesOptional(iron, "td"));
        assertFalse(StorageSearchApi.matchesOptional(iron, "yangmao"));

        assertTrue(StorageSearchApi.unregister(PROVIDER_ID));
        assertFalse(StorageSearchApi.providerIds().contains(PROVIDER_ID));
        assertFalse(StorageSearchApi.matchesOptional(iron, "tieding"));
    }

    @Test
    void disabledFlagTurnsMatchingOff() {
        StorageSearchApi.register(PROVIDER_ID, 100, new PinyinSearchProvider(matcher, () -> false));
        StorageSearchEntry iron = new StorageSearchEntry("minecraft:iron_ingot", "铁锭", "minecraft");
        assertFalse(StorageSearchApi.matchesOptional(iron, "tieding"));
    }

    @Test
    void emptyNameOrQueryIsSafe() {
        StorageSearchApi.register(PROVIDER_ID, 100, new PinyinSearchProvider(matcher, () -> true));
        assertFalse(StorageSearchApi.matchesOptional(new StorageSearchEntry("", "", ""), "tieding"));
        assertFalse(StorageSearchApi.matchesOptional(
                new StorageSearchEntry("minecraft:iron_ingot", "铁锭", "minecraft"), ""));
    }
}
