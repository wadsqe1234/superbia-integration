package com.superbia.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.superbia.integration.common.IntegrationLog;
import org.junit.jupiter.api.Test;

/**
 * Skeleton smoke test (B stage). Feature tests belong to C.
 */
class SkeletonTest {
    @Test
    void skeletonIdentityIsWired() {
        assertEquals("superbia_integration", SuperbiaIntegration.MODID);
        assertEquals("[superbia_integration]", IntegrationLog.PREFIX);
        assertTrue(true);
    }
}
