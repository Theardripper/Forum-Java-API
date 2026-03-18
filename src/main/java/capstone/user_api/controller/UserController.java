package capstone.user_api.controller;

import capstone.user_api.entity.User;
import capstone.user_api.services.UserService;
import capstone.user_api.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<UserResponseDTO> create(@RequestBody @Valid UserRequestDTO data) {
        User user = service.save(data);
        return ResponseEntity.status(HttpStatus.CREATED).body(new UserResponseDTO(user));
    }
}