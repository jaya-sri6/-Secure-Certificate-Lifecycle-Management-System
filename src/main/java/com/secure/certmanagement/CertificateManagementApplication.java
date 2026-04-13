package com.secure.certmanagement;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application entry point for the Secure Certificate Lifecycle Management System.
 * 
 * This application provides a comprehensive REST API for managing the full lifecycle
 * of digital certificates, including issuance, renewal, and revocation operations.
 */
@SpringBootApplication
@OpenAPIDefinition(
    info = @Info(
        title = "Certificate Lifecycle Management API",
        version = "1.0.0",
        description = "API for managing certificate lifecycle operations including issuance, renewal, and revocation"
    )
)
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT",
    description = "JWT token for authentication",
    in = SecuritySchemeIn.HEADER
)
public class CertificateManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(CertificateManagementApplication.class, args);
    }
}
