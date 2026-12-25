package com.superbia.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.superbia.integration.common.IntegrationLog;
import org.junit.jupiter.api.Test;

/** Basic smoke test. */
class SkeletonTest {
    @Test
    void modIdentityAndLogPrefix() {
        assertEquals("superbia_integration", SuperbiaIntegration.MODID);
        assertEquals("[superbia_integration]", IntegrationLog.PREFIX);
    }
}
