package com.example.quote_part;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(security =@SecurityRequirement(name = "bearerAuth")) // Indique à Swagger que toutes les routes nécessitent une authentification par token JWT (bearer token)
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT)") // Définit le schéma de sécurité pour Swagger, spécifiant que l'authentification se fait via un token JWT
public class QuotePartApplication {

	public static void main(String[] args) {
		SpringApplication.run(QuotePartApplication.class, args);

	}


}
