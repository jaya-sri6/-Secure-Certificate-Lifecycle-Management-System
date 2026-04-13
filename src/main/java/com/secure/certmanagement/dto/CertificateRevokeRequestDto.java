package com.secure.certmanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Data Transfer Object for revoking certificates.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Certificate revocation request")
public class CertificateRevokeRequestDto {

    @NotBlank(message = "Revocation reason is required")
    @Size(min = 5, max = 500, message = "Revocation reason must be between 5 and 500 characters")
    @Schema(description = "Reason for certificate revocation", example = "Key compromise")
    private String reason;
}
