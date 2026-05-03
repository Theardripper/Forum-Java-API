package capstone.user_api.migration;

import capstone.user_api.entity.User;
import capstone.user_api.entity.UserRole;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads all users from the legacy MySQL database.
 */
@Component
@ConditionalOnProperty(name = "migration.enabled", havingValue = "true", matchIfMissing = true)
public class MySQLUserReader {

    private static final Logger log = LoggerFactory.getLogger(MySQLUserReader.class);

    @Value("${migration.mysql.url}")
    private String mysqlUrl;

    @Value("${migration.mysql.username}")
    private String mysqlUsername;

    @Value("${migration.mysql.password}")
    private String mysqlPassword;

    /**
     * Connects to MySQL and returns all users from the 'users' table.
     *
     * @return list of User entities ready to be inserted into MongoDB
     * @throws SQLException if the connection or query fails
     */
    public List<User> readAll() throws SQLException {
        List<User> users = new ArrayList<>();

        log.info("[Migration] Connecting to MySQL at {}", mysqlUrl);

        try (Connection conn = DriverManager.getConnection(mysqlUrl, mysqlUsername, mysqlPassword);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id, name, login, password, active, role FROM users")) {

            log.info("[Migration] Connected to MySQL. Reading users...");

            while (rs.next()) {
                User user = User.builder()
                        .id(rs.getString("id"))
                        .name(rs.getString("name"))
                        .login(rs.getString("login"))
                        .password(rs.getString("password"))
                        .active(rs.getBoolean("active"))
                        .role(UserRole.valueOf(rs.getString("role")))
                        .build();

                users.add(user);
            }
        }

        log.info("[Migration] Read {} user(s) from MySQL.", users.size());
        return users;
    }
}