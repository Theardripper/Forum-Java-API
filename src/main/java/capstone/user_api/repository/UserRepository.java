package capstone.user_api.repository;

import capstone.user_api.entity.User;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;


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