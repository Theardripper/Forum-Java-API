package capstone.user_api.services;

import capstone.user_api.dto.request.RegisterRequestDTO;
import capstone.user_api.dto.request.UpdateUserRequestDTO;
import capstone.user_api.entity.User;
import capstone.user_api.entity.UserRole;
import capstone.user_api.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    // search for id
    public Optional<User> findById(String id) {
        return userRepository.findById(id);
    }

    // search for login
    public Optional<User> findByLogin(String login) {
        return userRepository.findByLogin(login);
    }

    // create for UUID
    public User create(RegisterRequestDTO dto) {
        if (userRepository.existsByLogin(dto.getLogin())) {
            throw new RuntimeException("Email already exists");
        }

        User user = User.builder()
                .id(UUID.randomUUID().toString())
                .name(dto.getUsername())
                .login(dto.getLogin())
                .password(passwordEncoder.encode(dto.getPassword()))
                .active(true)
                .role(UserRole.USER)
                .build();

        return userRepository.save(user);
    }

    // update for ID
    public User update(String id, UpdateUserRequestDTO data) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (data.getUsername() != null) {
            user.setName(data.getUsername());
        }

        if (data.getLogin() != null) {
            // see if the login alredy exists
            if (userRepository.existsByLogin(data.getLogin()) && !user.getLogin().equals(data.getLogin())) {
                throw new RuntimeException("Login already in use");
            }
            user.setLogin(data.getLogin());
        }

        return userRepository.save(user);
    }

    // update of logged user
    public User update(User user) {
        return userRepository.save(user);
    }

    // DELETE
    public void delete(String id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("404 User not found");
        }
        userRepository.deleteById(id);
    }
}