package com.superbia.integration.common;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

/**
 * Shared logger with the {@code [superbia_integration]} prefix.
 *
 * <p>Placeholders use SLF4J {@code {}} syntax (not {@code %s}).</p>
 */
public final class IntegrationLog {
    public static final String PREFIX = "[superbia_integration]";
    private static final Logger LOGGER = LogUtils.getLogger();

    private IntegrationLog() {
    }

    public static void info(String message, Object... args) {
        LOGGER.info(PREFIX + " " + message, args);
    }

    public static void warn(String message, Object... args) {
        LOGGER.warn(PREFIX + " " + message, args);
    }

    public static void error(String message, Object... args) {
        LOGGER.error(PREFIX + " " + message, args);
    }
}
