package com.superbia.integration.pinyin;

import com.superbia.api.storage.StorageSearchEntry;
import com.superbia.api.storage.StorageSearchProvider;
import java.util.function.BooleanSupplier;

/**
 * Storage search provider backed by {@link PinyinMatcher}. Pure JDK + core API types, so it
 * can be unit tested without Minecraft classes. The enable flag is read on every call.
 */
public final class PinyinSearchProvider implements StorageSearchProvider {
    private final PinyinMatcher matcher;
    private final BooleanSupplier enabled;

    public PinyinSearchProvider(PinyinMatcher matcher, BooleanSupplier enabled) {
        this.matcher = matcher;
        this.enabled = enabled;
    }

    @Override
    public boolean matches(StorageSearchEntry entry, String normalizedQuery) {
        if (entry == null || normalizedQuery == null || normalizedQuery.isEmpty()) {
            return false;
        }
        try {
            if (!enabled.getAsBoolean()) {
                return false;
            }
            return matcher.matches(entry.displayName(), normalizedQuery);
        } catch (RuntimeException e) {
            return false;
        }
    }
}
