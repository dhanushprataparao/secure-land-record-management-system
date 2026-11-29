package com.slrms;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Verifies that the Spring application context loads successfully.
 */
@SpringBootTest
@ActiveProfiles("test")
class SecureLandRecordApplicationTests {

    @Test
    void contextLoads() {
        // This test verifies the application context starts without errors
    }
}
