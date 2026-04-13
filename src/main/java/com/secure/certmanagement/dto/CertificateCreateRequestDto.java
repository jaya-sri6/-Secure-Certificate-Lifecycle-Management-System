package com.secure.certmanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for creating new certificates.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Certificate creation request")
public class CertificateCreateRequestDto {

    @NotBlank(message = "Owner name is required")
    @Size(min = 2, max = 255, message = "Owner name must be between 2 and 255 characters")
    @Schema(description = "Certificate owner/issuer name", example = "ACME Corporation")
    private String owner;

    @NotBlank(message = "Certificate data is required")
    @Schema(description = "PEM-encoded certificate data", example = "-----BEGIN CERTIFICATE-----\n...\n-----END CERTIFICATE-----")
    private String certificateData;

    @NotBlank(message = "Thumbprint is required")
    @Schema(description = "Certificate thumbprint (SHA-256)", example = "d41d8cd98f00b204e9800998ecf8427e")
    private String thumbprint;

    @NotNull(message = "Issue date is required")
    @Schema(description = "Certificate issue date", example = "2024-01-01T10:00:00")
    private LocalDateTime issueDate;

    @NotNull(message = "Expiry date is required")
    @Future(message = "Expiry date must be in the future")
    @Schema(description = "Certificate expiry date", example = "2025-01-01T10:00:00")
    private LocalDateTime expiryDate;
}
