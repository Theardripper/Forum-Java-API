package capstone.user_api.migration;

import capstone.user_api.entity.User;
import capstone.user_api.repository.UserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.List;

/**
 * Runs automatically on application startup.
 * Migrates all users from MySQL to MongoDB Atlas.
 *
 * Idempotent: uses existsByLogin check before inserting,
 * so running multiple times will not create duplicates.
 *
 * Criteria covered:
 *   - No data loss
 *   - Idempotent execution
 *   - Success and failure logging
 *   - Post-migration integrity validation
 */
@Component
@ConditionalOnProperty(name = "migration.enabled", havingValue = "true", matchIfMissing = false)
public class UserMigrationRunner implements ApplicationRunner {

    private final MySQLUserReader mysqlReader;
    private final UserRepository mongoRepository;
    private final MigrationLogger migrationLog;

    public UserMigrationRunner(MySQLUserReader mysqlReader,
                               UserRepository mongoRepository,
                               MigrationLogger migrationLog) {
        this.mysqlReader = mysqlReader;
        this.mongoRepository = mongoRepository;
        this.migrationLog = migrationLog;
    }

    @Override
    public void run(ApplicationArguments args) {
        migrationLog.info("========== Starting User Migration: MySQL -> MongoDB ==========");

        List<User> mysqlUsers;

        try {
            mysqlUsers = mysqlReader.readAll();
        } catch (SQLException e) {
            migrationLog.failure("Could not connect to MySQL. Migration aborted. Error: {}", e.getMessage());
            return;
        }

        if (mysqlUsers.isEmpty()) {
            migrationLog.warn("No users found in MySQL. Nothing to migrate.");
            return;
        }

        int inserted = 0;
        int skipped = 0;
        int failed = 0;

        for (User user : mysqlUsers) {
            try {
                if (mongoRepository.existsByLogin(user.getLogin())) {
                    migrationLog.info("SKIPPED  | login={} | already exists in MongoDB.", user.getLogin());
                    skipped++;
                } else {
                    mongoRepository.save(user);
                    migrationLog.success("INSERTED | id={} | login={}", user.getId(), user.getLogin());
                    inserted++;
                }
            } catch (Exception e) {
                migrationLog.failure("FAILED   | id={} | login={} | error: {}", user.getId(), user.getLogin(), e.getMessage());
                failed++;
            }
        }

        migrationLog.summary(inserted, skipped, failed);

        validate(mysqlUsers);
    }

    /**
     * Validates data integrity after migration.
     * Checks: count match and that every MySQL login exists in MongoDB.
     */
    private void validate(List<User> mysqlUsers) {
        migrationLog.info("--- Starting integrity validation ---");

        long mongoCount = mongoRepository.count();
        int mysqlCount = mysqlUsers.size();

        migrationLog.info("MySQL  count : {}", mysqlCount);
        migrationLog.info("MongoDB count: {}", mongoCount);

        if (mongoCount >= mysqlCount) {
            migrationLog.success("Count validation OK: MongoDB has {} document(s), MySQL had {}.", mongoCount, mysqlCount);
        } else {
            migrationLog.warn("Count mismatch: MySQL={} | MongoDB={}. Some records may be missing.", mysqlCount, mongoCount);
        }

        List<String> missing = mysqlUsers.stream()
                .map(User::getLogin)
                .filter(login -> mongoRepository.findByLogin(login).isEmpty())
                .toList();

        if (missing.isEmpty()) {
            migrationLog.success("All MySQL logins are present in MongoDB. ✅");
        } else {
            migrationLog.failure("Missing logins in MongoDB: {}", missing);
        }

        migrationLog.info("========== Migration Finished ==========");
    }
}