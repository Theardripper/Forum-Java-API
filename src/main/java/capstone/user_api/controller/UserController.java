package capstone.user_api.controller;

import capstone.user_api.dto.request.UserRequestDTO;
import capstone.user_api.dto.response.UserResponseDTO;
import capstone.user_api.entity.User;
import capstone.user_api.services.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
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

    @GetMapping
    public ResponseEntity<Page<UserResponseDTO>> list(@PageableDefault(size = 10) Pageable pageable) {
        Page<UserResponseDTO> page = service.findAll(pageable).map(UserResponseDTO::new);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> findById(@PathVariable Long id) {
        return service.findById(id)
                .map(user -> ResponseEntity.ok(new UserResponseDTO(user)))
                .orElse(ResponseEntity.notFound().build());
}

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody @Valid UserRequestDTO data) {
        try{
            User userUpdated = service.update(id, data);
            return ResponseEntity.ok(new UserResponseDTO(userUpdated));
        }catch(Exception e){
            if(e.getMessage().equals("404 User not found")) return ResponseEntity.notFound().build();
            if(e.getMessage().equals("409 User early exist")) return ResponseEntity.status(HttpStatus.CONFLICT).build();
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try{
            service.delete(id);
            return ResponseEntity.noContent().build();//Will return 204 error
        }catch(Exception e){
            return ResponseEntity.notFound().build();//Will return 404 error
        }
    }
}