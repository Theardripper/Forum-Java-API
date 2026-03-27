package capstone.user_api.controller;

import capstone.user_api.dto.request.UserRequestDTO;
import capstone.user_api.infra.security.TokenService;
import capstone.user_api.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class LoginController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TokenService tokenService;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PostMapping("/login")
    public ResponseEntity login(@RequestBody @Valid UserRequestDTO.LoginDTO data) {

        var userOptional = userRepository.findByLogin(data.login());

        if (userOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build(); // 401
        }

        var user = userOptional.get();

        if (passwordEncoder.matches(data.password(), user.getPassword())) {
            var token = tokenService.generateToken(user);
            return ResponseEntity.ok(new UserRequestDTO.TokenResponseDTO(token)); // 200
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build(); // 401
    }
}