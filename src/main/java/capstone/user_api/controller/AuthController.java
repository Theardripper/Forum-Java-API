package capstone.user_api.controller;

import capstone.user_api.dto.request.LoginRequestDTO;
import capstone.user_api.dto.request.RegisterRequestDTO;
import capstone.user_api.dto.response.LoginResponseDTO;
import capstone.user_api.dto.response.UserResponseDTO;
import capstone.user_api.entity.User;
import capstone.user_api.infra.security.TokenService;
import capstone.user_api.services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller responsible for authentication endpoints.
 * <p>
 * Handles user login and registration under the {@code /auth} base path.
 * These endpoints are publicly accessible and do not require a JWT token.
 * </p>
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;

    /**
     * Constructs the controller with its required dependencies.
     *
     * @param userService     service for user lookup and creation
     * @param tokenService    service for JWT generation
     * @param passwordEncoder encoder used to verify the user's password
     */
    public AuthController(UserService userService, TokenService tokenService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.tokenService = tokenService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Authenticates a user and returns a JWT token.
     * <p>
     * Looks up the user by login, then verifies the provided password
     * against the stored BCrypt hash. Returns a signed JWT token on success.
     * </p>
     *
     * @param data the login credentials containing login and password
     * @return {@code 200 OK} with the JWT token string in the body,
     *  or {@code 401 Unauthorized} if credentials are invalid
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequestDTO data) {
        var user = userService.findByLogin(data.getLogin());

        if (user.isEmpty() || !passwordEncoder.matches(data.getPassword(), user.get().getPassword())) {
            return ResponseEntity.status(401).build();
        }

        String token = tokenService.generateToken(user.get());
        return ResponseEntity.ok(LoginResponseDTO.from(token));
    }

    /**
     * Registers a new user account.
     * <p>
     * Delegates creation to {@link UserService#create(RegisterRequestDTO)},
     * which generates the UUID, encodes the password, and assigns the default role.
     * </p>
     *
     * @param data the registration data containing username, login and password
     * @return {@code 201 Created} with the created user as {@link UserResponseDTO}
     * @throws RuntimeException if the login is already registered
     */
    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@RequestBody @Valid RegisterRequestDTO data) {
        User user = userService.create(data);

        return ResponseEntity.status(HttpStatus.CREATED).body(UserResponseDTO.from(user));
    }

}