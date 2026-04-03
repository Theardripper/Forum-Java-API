package capstone.user_api.controller;

import capstone.user_api.dto.request.UpdateUserRequestDTO;
import capstone.user_api.dto.response.UserResponseDTO;
import capstone.user_api.entity.User;
import capstone.user_api.services.UserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Controller responsible for user management endpoints.
 * <p>
 * Handles CRUD operations on users under the {@code /users} base path.
 * All endpoints require a valid JWT token passed via the
 * {@code Authorization: Bearer <token>} header.
 * </p>
 */
@RestController
@RequestMapping("/users")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService service;

    /**
     * Constructs the controller with its required dependency.
     *
     * @param service the service layer for user operations
     */
    public UserController(UserService service) {
        this.service = service;
    }

    /**
     * Returns a paginated list of all users.
     *
     * @param pageable pagination and sorting parameters.
     * Valid sort fields: {@code id}, {@code name}, {@code login},
     *  {@code role}, {@code active}.
     * @return {@code 200 OK} with a {@link Page} of {@link UserResponseDTO}
     */
    @GetMapping
    public ResponseEntity<Page<UserResponseDTO>> list(@PageableDefault(size = 10) Pageable pageable) {
        Page<UserResponseDTO> page = service.findAll(pageable).map(UserResponseDTO::from);
        return ResponseEntity.ok(page);
    }

    /**
     * Returns the profile of the currently authenticated user.
     * <p>
     * The user is extracted directly from the security context,
     * avoiding an extra database query.
     * </p>
     *
     * @param authentication the current authentication context injected by Spring Security
     * @return {@code 200 OK} with the authenticated user as {@link UserResponseDTO}
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> me(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        return ResponseEntity.ok(UserResponseDTO.from(user));
    }

    /**
     * Updates the profile of the currently authenticated user.
     * <p>
     * Only non-null fields in the request body are applied.
     * The user is retrieved from the security context and updated directly.
     * </p>
     *
     * @param data the fields to update (username and/or login)
     * @param authentication the current authentication context injected by Spring Security
     * @return {@code 200 OK} with the updated user as {@link UserResponseDTO}
     */
    @PutMapping("/me")
    public ResponseEntity<UserResponseDTO> updateMe(
            @RequestBody @Valid UpdateUserRequestDTO data,
            Authentication authentication) {

        User user = (User) authentication.getPrincipal();

        if (data.getUsername() != null) {
            user.setName(data.getUsername());
        }

        if (data.getLogin() != null) {
            user.setLogin(data.getLogin());
        }

        User updated = service.update(user);
        return ResponseEntity.ok(UserResponseDTO.from(updated));
    }

    /**
     * Finds a user by their ID.
     *
     * @param id the UUID string of the user to retrieve
     * @return {@code 200 OK} with the user as {@link UserResponseDTO},
     *   or {@code 404 Not Found} if no user exists with the given ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> findById(@PathVariable String id) {
        return service.findById(id)
                .map(UserResponseDTO::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Updates an existing user by their ID.
     * <p>
     * Only non-null fields in the request body are applied.
     * Intended for administrative use to manage any user account.
     * </p>
     *
     * @param id   the UUID string of the user to update
     * @param data the fields to update (username and/or login)
     * @return {@code 200 OK} with the updated user as {@link UserResponseDTO}
     * @throws RuntimeException if the user is not found or the new login is already in use
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> update(@PathVariable String id, @RequestBody @Valid UpdateUserRequestDTO data) {
        User updated = service.update(id, data);
        return ResponseEntity.ok(UserResponseDTO.from(updated));
    }

    /**
     * Deletes a user by their ID.
     * <p>
     * Performs a hard delete the record is permanently removed from the database.
     * </p>
     *
     * @param id the UUID string of the user to delete
     * @return {@code 204 No Content} on success
     * @throws RuntimeException if no user with the given ID exists
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}