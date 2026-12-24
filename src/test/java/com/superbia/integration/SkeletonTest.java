package com.superbia.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.superbia.integration.common.IntegrationLog;
import org.junit.jupiter.api.Test;

/** Basic smoke test. */
class SkeletonTest {
    @Test
    void skeletonIdentityIsWired() {
        assertEquals("superbia_integration", SuperbiaIntegration.MODID);
        assertEquals("[superbia_integration]", IntegrationLog.PREFIX);
        assertTrue(true);
    }
}
