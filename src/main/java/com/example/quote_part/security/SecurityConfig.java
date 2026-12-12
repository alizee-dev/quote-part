package com.example.quote_part.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // filtre anti csrf désactivé avec JWT car on ne stocke pas de session côté serveur, donc pas de risque d'attaque CSRF
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // aucune session créée côté serveur, on ne stocke pas d'état entre les requêtes (stateless)
                .formLogin(form -> form.disable()) // supprime la page de connexion par défaut de Spring Security, on ne veut pas d'authentification par formulaire. On aura notre propre endpoint /auth/login pour gérer l'authentification
                .httpBasic(basic -> basic.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/**", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**", "/error").permitAll() // toutes les requêtes vers /auth/** et swagger sont autorisées sans authentification (publiques) : on doit pouvoir s'inscrire et se loguer sans être authentifié
                        .anyRequest().authenticated()  // toutes les autres requêtes nécessitent une authentification
                );

        http.exceptionHandling(exception -> exception
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))); // si l'utilisateur n'est pas authentifié et tente d'accéder à une ressource protégée, on renvoie un 401 Unauthorized au lieu d'un 403 Forbidden (par défaut de Spring Security)

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class); // ajoute le filtre d'authentification JWT AVANT le filtre de connexion intégré de Spring Security (UsernamePasswordAuthenticationFilter) pour que notre filtre soit exécuté avant le filtre de Spring Security. Ainsi, si le token JWT est valide, l'utilisateur sera authentifié avant que Spring Security ne traite la requête.

        return http.build(); // transforme les règles en chain de filtres que Spring Security va appliquer à chaque requête
    }
}
