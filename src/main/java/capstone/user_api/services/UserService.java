package capstone.user_api.services;

import capstone.user_api.dto.request.RegisterRequestDTO;
import capstone.user_api.dto.request.UpdateUserRequestDTO;
import capstone.user_api.entity.User;
import capstone.user_api.entity.UserRole;
import capstone.user_api.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

/**
 * Service layer responsible for all business logic related to users.
 * <p>
 *     Acts as the intermediary between the controllers and the repository,
 *     handling validation, password enconding, UUID generation, and
 *     persistence operations.
 * </p>
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Constructs the service with its required dependencies.
     *
     * @param userRepository repository for user persistence operations
     * @param passwordEncoder encoder used to hash passwords before saving
     */
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    /**
     * Returns a paginated list of all users.
     *
     * @param pageable pagination and sorting parameters
     * @return a {@link Page} of {@link User} entities
     */
    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    /**
     * Finds a user by their unique ID.
     *
     * @param id the UUID string of the user
     * @return an {@link Optional} containing the user if found, or empty if not
     */
    public Optional<User> findById(String id) {
        return userRepository.findById(id);
    }

    /**
     * Finds a user by their login.
     * <p>
     * Used during authentication in {@code AuthController} to retrieve
     * the user and validate their credentials.
     * </p>
     *
     * @param login the login to search for
     * @return an {@link Optional} containing the user if found, or empty if not
     */
    public Optional<User> findByLogin(String login) {
        return userRepository.findByLogin(login);
    }

    /**
     * Creates a new user from the given registration data.
     * <p>
     * The following defaults are applied automatically:
     * <ul>
     *   <li>{@code id}: generated as a random UUID</li>
     *   <li>{@code role}: set to {@link UserRole#USER}</li>
     *   <li>{@code active}: set to {@code true}</li>
     *   <li>{@code password}: encoded with BCrypt before persisting</li>
     * </ul>
     * </p>
     *
     * @param dto the registration request containing username, login and password
     * @return the newly created and persisted {@link User}
     * @throws RuntimeException if the login is already registered
     */
    public User create(RegisterRequestDTO dto) {
        if (userRepository.existsByLogin(dto.getLogin())) {
            throw new RuntimeException("Email already exists");
        }

        User user = User.builder()
                .id(UUID.randomUUID().toString())
                .name(dto.getUsername())
                .login(dto.getLogin())
                .password(passwordEncoder.encode(dto.getPassword()))
                .active(true)
                .role(UserRole.USER)
                .build();

        return userRepository.save(user);
    }

    /**
     * Updates an existing user identified by their ID.
     * <p>
     * Only non-null fields in the request are applied, null fields are ignored,
     * allowing partial updates. If a new login is provided, it must not
     * already be in use by another user.
     * </p>
     *
     * @param id   the UUID string of the user to update
     * @param data the update request containing the new username and/or login
     * @return the updated and persisted {@link User}
     * @throws RuntimeException if the user is not found
     * @throws RuntimeException if the new login is already in use by another user
     */
    public User update(String id, UpdateUserRequestDTO data) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (data.getUsername() != null) {
            user.setName(data.getUsername());
        }

        if (data.getLogin() != null) {
            // see if the login alredy exists
            if (userRepository.existsByLogin(data.getLogin()) && !user.getLogin().equals(data.getLogin())) {
                throw new RuntimeException("Login already in use");
            }
            user.setLogin(data.getLogin());
        }

        return userRepository.save(user);
    }

    /**
     * Saves an already-loaded user entity directly.
     * <p>
     * Used when the authenticated user updates their own profile via
     * {@code PUT /users/me}, where the {@link User} object is retrieved
     * from the security context and modified in the controller before saving.
     * </p>
     *
     * @param user the user entity with updated fields
     * @return the saved {@link User}
     */
    public User update(User user) {
        return userRepository.save(user);
    }

    /**
     * Deletes a user by their ID.
     * <p>
     * Performs a hard delete, the record is permanently removed from the database.
     * </p>
     *
     * @param id the UUID string of the user to delete
     * @throws RuntimeException if no user with the given ID exists
     */
    public void delete(String id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("404 User not found");
        }
        userRepository.deleteById(id);
    }
}