package capstone.user_api.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.annotation.Id;

/**
 * Entity representing a user in the system.
 * <p>
 * Maps to the {@code users} table in the database, which is shared
 * with the legacy UsersCLI application.
 * </p>
 */
@Document(collection = "users")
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
    private String id;

    /**
     * Full name of the user.
     * Cannot be null. Maximum length of 200 characters.
     */
    @NotBlank(message = "O nome não pode ser nulo ou vazio")
    @Size(max = 200, message = "O nome deve ter no máximo 200 caracteres")
    private String name;

    /**
     * Unique login identifier for the user, typically an email address.
     * Cannot be null and must be unique across al users.
     * Maximum length of 40 caractheres.
     */
    @Indexed(unique = true) // Único no Atlas
    @NotBlank(message = "O login é obrigatório")
    @Size(max = 40, message = "O login deve ter no máximo 40 caracteres")
    private String login;

    /**
     * Hashed password of the user.
     * Stored as a BCrypt hash. Never stored or returned as plain text.
     * Maximum length of 100 characters.
     */
    @NotBlank(message = "A senha é obrigatória")
    @Size(max = 100)
    private String password;

    /**
     * Indicates whether the user account is active.
     * Inactive users cannot authenticate.
     * Defaults to {@code true} on creation.
     */
    @NotNull(message = "O status ativo é obrigatório")
    private Boolean active;

    /**
     * Role assigned to the user, defining their access level.
     * Stored as a string in the database.
     * Defaults to {@link UserRole#USER} on creation.
     *
     * @see UserRole
     */
    @NotNull(message = "O papel (role) é obrigatório")
    private UserRole role;




}