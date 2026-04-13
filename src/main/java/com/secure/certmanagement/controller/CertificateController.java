package com.secure.certmanagement.controller;

import com.secure.certmanagement.dto.*;
import com.secure.certmanagement.service.CertificateService;
import com.secure.certmanagement.util.CertificateStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller for certificate lifecycle management endpoints.
 * Provides REST APIs for issuing, retrieving, renewing, and revoking certificates.
 */
@RestController
@RequestMapping("/api/certificates")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Certificate Management", description = "Certificate lifecycle management endpoints")
@SecurityRequirement(name = "bearerAuth")
public class CertificateController {

    private final CertificateService certificateService;

    /**
     * Issue a new certificate.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Issue new certificate",
        description = "Create and issue a new digital certificate"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Certificate issued successfully",
            content = @Content(schema = @Schema(implementation = CertificateResponseDto.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Insufficient permissions")
    })
    public ResponseEntity<ApiResponseDto<?>> issueCertificate(
            @Valid @RequestBody CertificateCreateRequestDto request) {
        log.info("Issuing certificate for owner: {}", request.getOwner());

        CertificateResponseDto certificateDto = certificateService.issueCertificate(request);

        ApiResponseDto<?> response = ApiResponseDto.builder()
            .status(HttpStatus.CREATED.value())
            .success(true)
            .message("Certificate issued successfully")
            .data(certificateDto)
            .timestamp(LocalDateTime.now())
            .build();

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get certificate by ID.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(
        summary = "Get certificate by ID",
        description = "Retrieve certificate details by unique identifier"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Certificate found",
            content = @Content(schema = @Schema(implementation = CertificateResponseDto.class))),
        @ApiResponse(responseCode = "404", description = "Certificate not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<ApiResponseDto<?>> getCertificateById(@PathVariable String id) {
        log.info("Retrieving certificate with ID: {}", id);

        CertificateResponseDto certificateDto = certificateService.getCertificateById(id);

        ApiResponseDto<?> response = ApiResponseDto.builder()
            .status(HttpStatus.OK.value())
            .success(true)
            .message("Certificate retrieved successfully")
            .data(certificateDto)
            .timestamp(LocalDateTime.now())
            .build();

        return ResponseEntity.ok(response);
    }

    /**
     * Get all certificates for a specific owner.
     */
    @GetMapping("/owner/{owner}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(
        summary = "Get certificates by owner",
        description = "Retrieve all certificates for a specific owner"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Certificates retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<ApiResponseDto<?>> getCertificatesByOwner(@PathVariable String owner) {
        log.info("Retrieving certificates for owner: {}", owner);

        List<CertificateResponseDto> certificates = certificateService.getCertificatesByOwner(owner);

        ApiResponseDto<?> response = ApiResponseDto.builder()
            .status(HttpStatus.OK.value())
            .success(true)
            .message("Certificates retrieved successfully")
            .data(certificates)
            .timestamp(LocalDateTime.now())
            .build();

        return ResponseEntity.ok(response);
    }

    /**
     * Get all active certificates for a specific owner.
     */
    @GetMapping("/owner/{owner}/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(
        summary = "Get active certificates by owner",
        description = "Retrieve all active (non-revoked) certificates for a specific owner"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Active certificates retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<ApiResponseDto<?>> getActiveCertificatesByOwner(@PathVariable String owner) {
        log.info("Retrieving active certificates for owner: {}", owner);

        List<CertificateResponseDto> certificates = certificateService.getActiveCertificatesByOwner(owner);

        ApiResponseDto<?> response = ApiResponseDto.builder()
            .status(HttpStatus.OK.value())
            .success(true)
            .message("Active certificates retrieved successfully")
            .data(certificates)
            .timestamp(LocalDateTime.now())
            .build();

        return ResponseEntity.ok(response);
    }

    /**
     * Get all certificates with a specific status.
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(
        summary = "Get certificates by status",
        description = "Retrieve all certificates with a specific status (ACTIVE, EXPIRED, REVOKED)"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Certificates retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<ApiResponseDto<?>> getCertificatesByStatus(@PathVariable CertificateStatus status) {
        log.info("Retrieving certificates with status: {}", status);

        List<CertificateResponseDto> certificates = certificateService.getCertificatesByStatus(status);

        ApiResponseDto<?> response = ApiResponseDto.builder()
            .status(HttpStatus.OK.value())
            .success(true)
            .message("Certificates retrieved successfully")
            .data(certificates)
            .timestamp(LocalDateTime.now())
            .build();

        return ResponseEntity.ok(response);
    }

    /**
     * Get expired certificates.
     */
    @GetMapping("/expired")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(
        summary = "Get expired certificates",
        description = "Retrieve all expired certificates"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Expired certificates retrieved successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<ApiResponseDto<?>> getExpiredCertificates() {
        log.info("Retrieving expired certificates");

        List<CertificateResponseDto> certificates = certificateService.getExpiredCertificates();

        ApiResponseDto<?> response = ApiResponseDto.builder()
            .status(HttpStatus.OK.value())
            .success(true)
            .message("Expired certificates retrieved successfully")
            .data(certificates)
            .timestamp(LocalDateTime.now())
            .build();

        return ResponseEntity.ok(response);
    }

    /**
     * Renew a certificate.
     */
    @PutMapping("/{id}/renew")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Renew certificate",
        description = "Renew an existing certificate with new expiry date"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Certificate renewed successfully",
            content = @Content(schema = @Schema(implementation = CertificateResponseDto.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request"),
        @ApiResponse(responseCode = "404", description = "Certificate not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Insufficient permissions")
    })
    public ResponseEntity<ApiResponseDto<?>> renewCertificate(
            @PathVariable String id,
            @Valid @RequestBody CertificateRenewRequestDto request) {
        log.info("Renewing certificate with ID: {}", id);

        CertificateResponseDto certificateDto = certificateService.renewCertificate(id, request);

        ApiResponseDto<?> response = ApiResponseDto.builder()
            .status(HttpStatus.OK.value())
            .success(true)
            .message("Certificate renewed successfully")
            .data(certificateDto)
            .timestamp(LocalDateTime.now())
            .build();

        return ResponseEntity.ok(response);
    }

    /**
     * Revoke a certificate.
     */
    @DeleteMapping("/{id}/revoke")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Revoke certificate",
        description = "Revoke an existing certificate with a reason"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Certificate revoked successfully",
            content = @Content(schema = @Schema(implementation = CertificateResponseDto.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request"),
        @ApiResponse(responseCode = "404", description = "Certificate not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Insufficient permissions")
    })
    public ResponseEntity<ApiResponseDto<?>> revokeCertificate(
            @PathVariable String id,
            @Valid @RequestBody CertificateRevokeRequestDto request) {
        log.info("Revoking certificate with ID: {}", id);

        CertificateResponseDto certificateDto = certificateService.revokeCertificate(id, request);

        ApiResponseDto<?> response = ApiResponseDto.builder()
            .status(HttpStatus.OK.value())
            .success(true)
            .message("Certificate revoked successfully")
            .data(certificateDto)
            .timestamp(LocalDateTime.now())
            .build();

        return ResponseEntity.ok(response);
    }
}
