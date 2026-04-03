package capstone.user_api.entity;

/**
 * Enum representing the possible roles a user can have in the system.
 * <p>
 *     Roles are used to control access levels and permissions throughout the API.
 *     Stored as a string in the database via {@link jakarta.persistence.EnumType#STRING}.
 * </p>
 */
public enum UserRole {
    /**
     * Standard user role.
     * Assigned by default to all newly registered users.
     * Can manage their own profile via {@code /users/me}
     */
    USER,

    /**
     * Administrator role.
     * Has elevated permissions such as managing all users,
     * including updating and deleting any account via {@code /users/{id}}
     */
    ADMIN
}
