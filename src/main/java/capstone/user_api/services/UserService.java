package capstone.user_api.services;

import capstone.user_api.dto.request.RegisterRequestDTO;
import capstone.user_api.dto.request.UpdateUserRequestDTO;
import capstone.user_api.dto.request.UserRequestDTO;
import capstone.user_api.entity.User;
import capstone.user_api.entity.UserRole;
import capstone.user_api.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.validation.Valid;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User create(RegisterRequestDTO dto) {

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new RuntimeException("Email already exists");
        }

        User user = User.builder()
                .name(dto.getUsername())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .role(UserRole.USER)
                .createdAt(LocalDateTime.now())
                .build();

        return userRepository.save(user);
    }


    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // only admin
    public User update(Long id, UpdateUserRequestDTO data) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (data.getUsername() != null) {
            user.setName(data.getUsername());
        }

        if (data.getEmail() != null) {
            if (userRepository.existsByEmail(data.getEmail()) && !user.getEmail().equals(data.getEmail())) {
                throw new RuntimeException("Email already in use");
            }

            user.setEmail(data.getEmail());
        }

        return userRepository.save(user);
    }

    // user logged in
    public User update(User user) {
        return userRepository.save(user);
    }



    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw  new RuntimeException("404 User not found");
        }

        userRepository.deleteById(id);
    }
}