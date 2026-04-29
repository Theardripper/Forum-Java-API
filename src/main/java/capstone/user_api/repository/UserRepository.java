package capstone.user_api.repository;

import capstone.user_api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Repository interface for {@link User} entity operations.
 * <p>
 *     Extends {@link JpaRepository} to privde standard CRUD operations.
 *     The primary key type is {@link String} because user IDs are UUID strings,
 *     matching the format used by the legacy UsersCLI apllication.
 * </p>
 */
@Repository
public interface UserRepository extends MongoRepository<User, String> {

    /**
     *Checks whether a user with the given login already exists in the database.
     * <p>
     *     Used to prevent duplicate logins during registration and updates.
     * </p>
     * @param login the login to check.
     * @return {@code true} if a user with the given login exists, {@code false} otherwise.
     */
    boolean existsByLogin(String login);

    /**
     * Finds a user by their login.
     * <p>
     *     Used during authentication to retrieve the user and validate credentials.
     * </p>
     * @param login the login to search for.
     * @return an {@link Optional} containing the user if found, or empty if not found.
     */
    Optional<User> findByLogin(String login);


}