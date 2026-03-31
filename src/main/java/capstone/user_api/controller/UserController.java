package capstone.user_api.controller;

import capstone.user_api.dto.request.UpdateUserRequestDTO;
import capstone.user_api.dto.request.UserRequestDTO;
import capstone.user_api.dto.response.UserResponseDTO;
import capstone.user_api.entity.User;
import capstone.user_api.services.UserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }


    @GetMapping
    public ResponseEntity<Page<UserResponseDTO>> list(@PageableDefault(size = 10) Pageable pageable) {
        Page<UserResponseDTO> page = service.findAll(pageable).map(UserResponseDTO::from);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> me(Authentication authentication) {
        User user = (User) authentication.getPrincipal();

        return ResponseEntity.ok(UserResponseDTO.from(user));
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponseDTO> updateMe(
            @RequestBody @Valid UpdateUserRequestDTO data,
            Authentication authentication) {

        User user = (User) authentication.getPrincipal();

        if (data.getUsername() != null) {
            user.setName(data.getUsername());
        }

        if (data.getEmail() != null) {
            user.setEmail(data.getEmail());
        }

        User updated = service.update(user);

        return ResponseEntity.ok(UserResponseDTO.from(updated));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> findById(@PathVariable Long id) {
        return service.findById(id)
                .map(UserResponseDTO::from)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
}

    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> update(@PathVariable Long id, @RequestBody @Valid UpdateUserRequestDTO data) {

        User updated = service.update(id, data);

        return ResponseEntity.ok(UserResponseDTO.from(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
            service.delete(id);
            return ResponseEntity.noContent().build();//Will return 204 error

    }
}