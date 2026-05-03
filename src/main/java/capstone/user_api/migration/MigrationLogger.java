package capstone.user_api.migration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Centralized logger for the migration process.
 * Logs to both console and the configured log file (via logback/application config).
 */
@Component
public class MigrationLogger {

    private static final Logger log = LoggerFactory.getLogger(MigrationLogger.class);

    public void info(String message, Object... args) {
        log.info("[Migration] " + message, args);
    }

    public void warn(String message, Object... args) {
        log.warn("[Migration] " + message, args);
    }

    public void error(String message, Object... args) {
        log.error("[Migration] " + message, args);
    }

    public void success(String message, Object... args) {
        log.info("[Migration][SUCCESS] " + message, args);
    }

    public void failure(String message, Object... args) {
        log.error("[Migration][FAILURE] " + message, args);
    }

    public void summary(int inserted, int skipped, int failed) {
        log.info("========== Migration Summary ==========");
        log.info("[Migration] Inserted : {}", inserted);
        log.info("[Migration] Skipped  : {} (already existed)", skipped);
        log.info("[Migration] Failed   : {}", failed);
        log.info("=======================================");
    }
}