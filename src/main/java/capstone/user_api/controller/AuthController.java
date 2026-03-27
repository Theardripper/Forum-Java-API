package capstone.user_api.controller;

import capstone.user_api.dto.request.LoginRequestDTO;
import capstone.user_api.dto.request.RegisterRequestDTO;
import capstone.user_api.dto.request.UserRequestDTO;
import capstone.user_api.dto.response.UserResponseDTO;
import capstone.user_api.entity.User;
import capstone.user_api.entity.UserRole;
import capstone.user_api.infra.security.TokenService;
import capstone.user_api.repository.UserRepository;
import capstone.user_api.services.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/auth")
public class AuthController {


    private final UserService userService;
    private final TokenService tokenService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthController(UserService userService, TokenService tokenService) {
        this.userService = userService;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequestDTO data) {

        var user = userService.findByEmail(data.getEmail());

        if (user.isEmpty() || !passwordEncoder.matches(data.getPassword(), user.get().getPassword())) {
            return ResponseEntity.status(401).build();
        }

        String token = tokenService.generateToken(user.get());

        return ResponseEntity.ok().body(token);
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@RequestBody @Valid RegisterRequestDTO data) {
        User user = userService.create(data);

        return ResponseEntity.status(HttpStatus.CREATED).body(UserResponseDTO.from(user));
    }
}