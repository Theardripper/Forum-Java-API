package capstone.user_api.migration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class MigrationLoggerTest {

    private final MigrationLogger logger = new MigrationLogger();

    @Test
    @DisplayName("Should log info without throwing")
    void mustLogInfo() {
        assertDoesNotThrow(() -> logger.info("test message {}", "arg"));
    }

    @Test
    @DisplayName("Should log warn without throwing")
    void mustLogWarn() {
        assertDoesNotThrow(() -> logger.warn("test warning {}", "arg"));
    }

    @Test
    @DisplayName("Should log error without throwing")
    void mustLogError() {
        assertDoesNotThrow(() -> logger.error("test error {}", "arg"));
    }

    @Test
    @DisplayName("Should log success without throwing")
    void mustLogSuccess() {
        assertDoesNotThrow(() -> logger.success("test success {}", "arg"));
    }

    @Test
    @DisplayName("Should log failure without throwing")
    void mustLogFailure() {
        assertDoesNotThrow(() -> logger.failure("test failure {}", "arg"));
    }

    @Test
    @DisplayName("Should print summary without throwing")
    void mustPrintSummary() {
        assertDoesNotThrow(() -> logger.summary(5, 2, 1));
    }
}