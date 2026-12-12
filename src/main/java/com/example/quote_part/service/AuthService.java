package com.example.quote_part.service;

import com.example.quote_part.dto.RegisterRequestDTO;
import com.example.quote_part.dto.UserResponseDTO;
import com.example.quote_part.exception.EmailAlreadyExistsException;
import com.example.quote_part.model.User;
import com.example.quote_part.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponseDTO register(RegisterRequestDTO request) {
        if(userRepository.existsByEmail(request.email().trim().toLowerCase())) {
            throw new EmailAlreadyExistsException(request.email()); // transformée en 409 par le GlobalExceptionHandler
        }

        String hashedPassword = passwordEncoder.encode(request.password());

        User user = new User(request.name(), request.email(), hashedPassword);

        User savedUser = userRepository.save(user);

        return new UserResponseDTO(savedUser.getId(), savedUser.getName(), savedUser.getEmail());
    }
}
