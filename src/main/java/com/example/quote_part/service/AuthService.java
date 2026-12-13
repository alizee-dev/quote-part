package com.example.quote_part.service;

import com.example.quote_part.dto.AuthResponseDTO;
import com.example.quote_part.dto.LoginRequestDTO;
import com.example.quote_part.dto.RegisterRequestDTO;
import com.example.quote_part.dto.UserResponseDTO;
import com.example.quote_part.exception.EmailAlreadyExistsException;
import com.example.quote_part.exception.InvalidCredentialsException;
import com.example.quote_part.model.User;
import com.example.quote_part.repository.UserRepository;
import com.example.quote_part.security.JwtUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtils jwtUtils) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils; // injecte la dépendance JwtUtils pour générer des tokens JWT lors de la connexion
    }

    // Register : vérifier si l'email existe déjà > hasher le mot de passe > créer un nouvel utilisateur > sauvegarder l'utilisateur > renvoyer les infos de l'utilisateur
    public UserResponseDTO register(RegisterRequestDTO request) {
        if(userRepository.existsByEmail(request.email().trim().toLowerCase())) {
            throw new EmailAlreadyExistsException(request.email()); // transformée en 409 par le GlobalExceptionHandler
        }

        String hashedPassword = passwordEncoder.encode(request.password());

        User user = new User(request.name(), request.email(), hashedPassword);

        User savedUser = userRepository.save(user);

        return new UserResponseDTO(savedUser.getId(), savedUser.getName(), savedUser.getEmail());
    }

    // Login : retrouver l'user par son email > vérifier le mot de passe > générer un token JWT > renvoyer le token
    public AuthResponseDTO login(LoginRequestDTO request) {
        User user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(InvalidCredentialsException::new); // transformée en 401 par le GlobalExceptionHandler

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        String token = jwtUtils.generateToken(user);

        return new AuthResponseDTO(token);
    }
}
