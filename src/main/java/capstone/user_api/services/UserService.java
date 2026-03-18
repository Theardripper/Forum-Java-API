package capstone.user_api.services;

import capstone.user_api.dto.UserRequestDTO;
import capstone.user_api.entity.User;
import capstone.user_api.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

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
}