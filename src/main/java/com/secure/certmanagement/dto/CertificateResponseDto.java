package com.secure.certmanagement.dto;

import com.secure.certmanagement.util.CertificateStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for certificate information in API responses.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Certificate information response")
public class CertificateResponseDto {

    @Schema(description = "Unique certificate identifier", example = "550e8400-e29b-41d4-a716-446655440000")
    private String id;

    @Schema(description = "Certificate owner/issuer name", example = "ACME Corporation")
    private String owner;

    @Schema(description = "Certificate thumbprint (hash)", example = "d41d8cd98f00b204e9800998ecf8427e")
    private String thumbprint;

    @Schema(description = "Current status of the certificate", example = "ACTIVE")
    private CertificateStatus status;

    @Schema(description = "Certificate issue date", example = "2024-01-01T10:00:00")
    private LocalDateTime issueDate;

    @Schema(description = "Certificate expiry date", example = "2025-01-01T10:00:00")
    private LocalDateTime expiryDate;

    @Schema(description = "Last renewal date", example = "2024-06-01T10:00:00")
    private LocalDateTime renewalDate;

    @Schema(description = "Revocation reason if applicable", example = "Key compromise")
    private String revocationReason;

    @Schema(description = "Revocation date if applicable", example = "2024-12-01T10:00:00")
    private LocalDateTime revocationDate;

    @Schema(description = "Creation timestamp", example = "2024-01-01T09:00:00")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp", example = "2024-06-01T10:00:00")
    private LocalDateTime updatedAt;

    @Schema(description = "User who created the certificate", example = "admin@company.com")
    private String createdBy;

    @Schema(description = "User who last updated the certificate", example = "admin@company.com")
    private String updatedBy;

    @Schema(description = "Whether the certificate is currently valid", example = "true")
    private Boolean isValid;

    @Schema(description = "Whether the certificate is expired", example = "false")
    private Boolean isExpired;
}
