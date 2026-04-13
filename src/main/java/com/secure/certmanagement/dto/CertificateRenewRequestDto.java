package com.secure.certmanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for renewing certificates.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Certificate renewal request")
public class CertificateRenewRequestDto {

    @NotBlank(message = "Certificate data is required")
    @Schema(description = "New PEM-encoded certificate data", example = "-----BEGIN CERTIFICATE-----\n...\n-----END CERTIFICATE-----")
    private String certificateData;

    @NotBlank(message = "Thumbprint is required")
    @Schema(description = "New certificate thumbprint (SHA-256)", example = "d41d8cd98f00b204e9800998ecf8427e")
    private String thumbprint;

    @NotNull(message = "New expiry date is required")
    @Future(message = "Expiry date must be in the future")
    @Schema(description = "New certificate expiry date", example = "2026-01-01T10:00:00")
    private LocalDateTime newExpiryDate;
}
