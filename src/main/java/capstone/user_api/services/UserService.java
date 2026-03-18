package capstone.user_api.services;

import capstone.user_api.dto.UserRequestDTO;
import capstone.user_api.entity.User;
import capstone.user_api.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User save(UserRequestDTO dto) {
        if (userRepository.existsByLogin(dto.getLogin())) {
            throw new RuntimeException("Conflict: Login already exists");
        }

        User newUser = new User();
        newUser.setLogin(dto.getLogin());
        newUser.setName(dto.getName());
        newUser.setPassword(passwordEncoder.encode(dto.getPassword()));

        return userRepository.save(newUser);
    }

    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    public User update(Long id, @Valid UserRequestDTO data) {

        if (!userRepository.existsById(id)) {
            throw  new RuntimeException("User not found");
        }

        User userUpdated = userRepository.findById(id).get();
        userUpdated.setLogin(data.getLogin());

        return userRepository.save(userUpdated);
    }

    public User delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw  new RuntimeException("User not found");
        }

        User userDeleted = userRepository.findById(id).get();
        userRepository.deleteById(id);

        return userRepository.save(userDeleted);
    }
}