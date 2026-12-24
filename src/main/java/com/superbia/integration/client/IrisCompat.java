package com.superbia.integration.client;

import com.superbia.integration.IntegrationConfig;

import java.lang.reflect.Method;

/**
 * 附属专用的 Iris 检测（核心零感知）。仅当 Iris 已加载且正在使用光影包时启用烘焙回退渲染。
 * 调试：JVM 参数 -DsuperbiaIrisFallback=force 强制回退（无 Iris 也可验证贴图路径）；=off 强制关闭。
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
        // Iris API v0：IrisApi.getInstance().isShaderPackInUse()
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
