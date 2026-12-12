package com.example.quote_part.controller;

import com.example.quote_part.dto.UserResponseDTO;
import com.example.quote_part.model.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    @GetMapping("/me")
    public UserResponseDTO me(@AuthenticationPrincipal User user) { // Récupère l'utilisateur actuellement authentifié à partir du principal de sécurité
        return new UserResponseDTO(user.getId(), user.getName(), user.getEmail());
    }
}
