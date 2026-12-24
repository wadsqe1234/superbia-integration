package com.superbia.integration.client;

import com.superbia.integration.IntegrationConfig;

import java.lang.reflect.Method;

/**
 * Client-side Iris shader-pack detection.
 * Debug overrides: {@code -DsuperbiaIrisFallback=force} enables the baked fallback,
 * {@code -DsuperbiaIrisFallback=off} disables it.
 */
public final class IrisCompat {
    private IrisCompat() {}

    private static long lastCheck;
    private static boolean cachedIrisInUse;

    public static boolean fallbackActive() {
        String mode = System.getProperty("superbiaIrisFallback", "auto");
        if ("off".equalsIgnoreCase(mode)) return false;
        if ("force".equalsIgnoreCase(mode)) return true;
        if (!IntegrationConfig.irisFallbackEnabled()) return false;
        long now = System.currentTimeMillis();
        if (now - lastCheck > 250L) {
            lastCheck = now;
            cachedIrisInUse = detect();
        }
        return cachedIrisInUse;
    }

    private static boolean detect() {
        // Iris API v0.
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object inst = api.getMethod("getInstance").invoke(null);
            Method m = api.getMethod("isShaderPackInUse");
            Object r = m.invoke(inst);
            if (r instanceof Boolean b) return b;
        } catch (Throwable ignored) {
        }
        return false;
    }
}
