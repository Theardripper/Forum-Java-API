package capstone.user_api.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity representing a user in the system.
 * <p>
 * Maps to the {@code users} table in the database, which is shared
 * with the legacy UsersCLI application.
 * </p>
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    /**
     * Unique identifier of the user.
     * Generated as a UUID string by the application layer.
     * Maximum length of 36 characters to fit the UUID format.
     *
     * @see java.util.UUID
     */
    @Id
    @Column(length = 36)
    private String id;

    /**
     * Full name of the user.
     * Cannot be null. Maximum length of 200 characters.
     */
    @Column(nullable = false, length = 200)
    private String name;

    /**
     * Unique login identifier for the user, typically an email address.
     * Cannot be null and must be unique across al users.
     * Maximum length of 40 caractheres.
     */
    @Column(nullable = false, unique = true, length = 40)
    private String login;

    /**
     * Hashed password of the user.
     * Stored as a BCrypt hash. Never stored or returned as plain text.
     * Maximum length of 100 characters.
     */
    @Column(nullable = false, length = 100)
    private String password;

    /**
     * Indicates whether the user account is active.
     * Inactive users cannot authenticate.
     * Defaults to {@code true} on creation.
     */
    @Column(nullable = false)
    private Boolean active;

    /**
     * Role assigned to the user, defining their access level.
     * Stored as a string in the database.
     * Defaults to {@link UserRole#USER} on creation.
     *
     * @see UserRole
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;




}