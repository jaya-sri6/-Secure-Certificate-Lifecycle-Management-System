package com.secure.certmanagement.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;

/**
 * Swagger/OpenAPI configuration for API documentation.
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Certificate Lifecycle Management API")
                .version("1.0.0")
                .description("Comprehensive REST API for managing the full lifecycle of digital certificates. " +
                    "Includes operations for issuance, renewal, and revocation of certificates with role-based access control.")
                .contact(new Contact()
                    .name("Development Team")
                    .email("support@company.com")))
            .addSecurityItem(new SecurityRequirement()
                .addList("bearerAuth", Collections.singletonList("")))
            .components(new io.swagger.v3.oas.models.Components()
                .addSecuritySchemes("bearerAuth", 
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("JWT authentication token")));
    }
}
