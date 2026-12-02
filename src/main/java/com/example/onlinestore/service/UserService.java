package com.example.onlinestore.service;
import com.example.onlinestore.model.User;
import com.example.onlinestore.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    public User register(String username, String password){
        if (userRepository.existsByUsername(username)){
            throw new RuntimeException("Username already exists");
        }
        User user = new User(
                username,
                passwordEncoder.encode(password),
                "USER"
        );
        return userRepository.save(user);
    }
}
