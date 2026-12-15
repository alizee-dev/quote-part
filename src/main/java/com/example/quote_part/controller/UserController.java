package com.example.quote_part.controller;

import com.example.quote_part.dto.UserResponseDTO;
import com.example.quote_part.model.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Users", description = "Profile of the logged-in user")
@RestController
@RequestMapping("/users")
public class UserController {

    @Operation(summary = "Get the logged-in user's profile")
    @GetMapping("/me")
    public UserResponseDTO me(@AuthenticationPrincipal User user) { // Récupère l'utilisateur actuellement authentifié à partir du principal de sécurité
        return new UserResponseDTO(user.getId(), user.getName(), user.getEmail());
    }
}
