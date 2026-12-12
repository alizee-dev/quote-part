package com.example.quote_part.security;

import com.example.quote_part.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter { // Filtre qui s'exécute une seule fois par requête pour authentifier l'utilisateur à partir du token JWT

    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtUtils jwtUtils, UserRepository userRepository) {
        this.jwtUtils = jwtUtils;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader("Authorization"); // Récupère l'en-tête Authorization de la requête HTTP

        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response); // Si l'en-tête est absent ou ne commence pas par "Bearer ", on passe au filtre suivant
            return;
        }

        String token = header.substring(7);

        if (!jwtUtils.isValid(token)) { // Vérifie si le token JWT est valide (signature correcte et non expiré)
            filterChain.doFilter(request, response); // passage au filtre suivant sans authentification
            return;
        }

        String email = jwtUtils.getSubject(token);

        userRepository.findByEmail(email).ifPresent(user -> {
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken( // Crée un objet d'authentification Spring Security avec l'utilisateur trouvé
                            user,
                            null, // pas de mot de passe nécessaire pour l'authentification, le jeton suffit
                            List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))); // Récupère ses droits (définis par son rôle)
            SecurityContextHolder.getContext().setAuthentication(authentication); // Range la fiche dans le contexte de sécurité pour que Spring Security sache que l'utilisateur est authentifié
        });

        filterChain.doFilter(request, response);
    }
}