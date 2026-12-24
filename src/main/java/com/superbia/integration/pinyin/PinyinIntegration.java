package com.superbia.integration.pinyin;

import com.superbia.api.storage.StorageSearchApi;
import com.superbia.integration.IntegrationConfig;
import com.superbia.integration.common.IntegrationLog;

/** Loads the pinyin dictionary and registers the search provider on the physical client. */
public final class PinyinIntegration {
    /** Provider id registered with {@link StorageSearchApi}. */
    public static final String PROVIDER_ID = "superbia_integration:pinyin";
    /** Provider priority; lower values are queried first. */
    public static final int PRIORITY = 100;

    private PinyinIntegration() {
    }

    public static void register() {
        try {
            PinyinMatcher matcher = PinyinMatcher.loadDefault();
            StorageSearchApi.register(PROVIDER_ID, PRIORITY,
                    new PinyinSearchProvider(matcher, IntegrationConfig::pinyinSearchEnabled));
            IntegrationLog.info("pinyin search provider registered ({} characters, priority {})",
                    matcher.dictionarySize(), PRIORITY);
        } catch (Throwable t) {
            IntegrationLog.error("pinyin search provider unavailable: {}", t);
        }
    }
}
