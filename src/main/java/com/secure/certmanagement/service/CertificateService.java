package com.secure.certmanagement.service;

import com.secure.certmanagement.dto.*;
import com.secure.certmanagement.entity.Certificate;
import com.secure.certmanagement.exception.CertificateNotFoundException;
import com.secure.certmanagement.exception.CertificateOperationException;
import com.secure.certmanagement.repository.CertificateRepository;
import com.secure.certmanagement.util.CertificateStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for certificate lifecycle management operations.
 * Handles all business logic for certificate operations including
 * issuance, renewal, and revocation.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CertificateService {

    private final CertificateRepository certificateRepository;

    /**
     * Create and issue a new certificate.
     * Ensures certificate with the same thumbprint doesn't already exist.
     */
    @Transactional
    public CertificateResponseDto issueCertificate(CertificateCreateRequestDto request) {
        log.info("Issuing new certificate for owner: {}", request.getOwner());

        // Check if certificate with this thumbprint already exists
        if (certificateRepository.existsByThumbprint(request.getThumbprint())) {
            log.warn("Certificate with thumbprint {} already exists", request.getThumbprint());
            throw new CertificateOperationException(
                "A certificate with this thumbprint already exists"
            );
        }

        // Validate expiry date is in the future
        if (!request.getExpiryDate().isAfter(LocalDateTime.now())) {
            throw new CertificateOperationException(
                "Certificate expiry date must be in the future"
            );
        }

        Certificate certificate = Certificate.builder()
            .owner(request.getOwner())
            .certificateData(request.getCertificateData())
            .thumbprint(request.getThumbprint())
            .status(CertificateStatus.ACTIVE)
            .issueDate(request.getIssueDate())
            .expiryDate(request.getExpiryDate())
            .createdBy(getCurrentUsername())
            .updatedBy(getCurrentUsername())
            .build();

        Certificate saved = certificateRepository.save(certificate);
        log.info("Certificate issued successfully with ID: {}", saved.getId());

        return mapToResponseDto(saved);
    }

    /**
     * Retrieve a certificate by ID.
     */
    @Transactional(readOnly = true)
    public CertificateResponseDto getCertificateById(String id) {
        log.debug("Retrieving certificate with ID: {}", id);

        Certificate certificate = certificateRepository.findById(id)
            .orElseThrow(() -> {
                log.warn("Certificate not found with ID: {}", id);
                return new CertificateNotFoundException("Certificate not found with ID: " + id);
            });

        return mapToResponseDto(certificate);
    }

    /**
     * Get all certificates for a specific owner.
     */
    @Transactional(readOnly = true)
    public List<CertificateResponseDto> getCertificatesByOwner(String owner) {
        log.debug("Retrieving certificates for owner: {}", owner);

        return certificateRepository.findByOwner(owner)
            .stream()
            .map(this::mapToResponseDto)
            .collect(Collectors.toList());
    }

    /**
     * Get all active certificates for a specific owner.
     */
    @Transactional(readOnly = true)
    public List<CertificateResponseDto> getActiveCertificatesByOwner(String owner) {
        log.debug("Retrieving active certificates for owner: {}", owner);

        return certificateRepository.findActiveByOwner(owner)
            .stream()
            .map(this::mapToResponseDto)
            .collect(Collectors.toList());
    }

    /**
     * Renew a certificate by ID.
     * Creates a new certificate entry while maintaining history.
     */
    @Transactional
    public CertificateResponseDto renewCertificate(String id, CertificateRenewRequestDto request) {
        log.info("Renewing certificate with ID: {}", id);

        Certificate existingCertificate = certificateRepository.findById(id)
            .orElseThrow(() -> {
                log.warn("Certificate not found for renewal with ID: {}", id);
                return new CertificateNotFoundException("Certificate not found with ID: " + id);
            });

        // Check if certificate is already revoked
        if (existingCertificate.getStatus() == CertificateStatus.REVOKED) {
            throw new CertificateOperationException(
                "Cannot renew a revoked certificate"
            );
        }

        // Check if thumbprint already exists
        if (certificateRepository.existsByThumbprint(request.getThumbprint())) {
            throw new CertificateOperationException(
                "A certificate with this thumbprint already exists"
            );
        }

        // Update existing certificate
        existingCertificate.setCertificateData(request.getCertificateData());
        existingCertificate.setThumbprint(request.getThumbprint());
        existingCertificate.setExpiryDate(request.getNewExpiryDate());
        existingCertificate.setRenewalDate(LocalDateTime.now());
        existingCertificate.setUpdatedBy(getCurrentUsername());

        Certificate renewed = certificateRepository.save(existingCertificate);
        log.info("Certificate renewed successfully with ID: {}", renewed.getId());

        return mapToResponseDto(renewed);
    }

    /**
     * Revoke a certificate by ID.
     */
    @Transactional
    public CertificateResponseDto revokeCertificate(String id, CertificateRevokeRequestDto request) {
        log.info("Revoking certificate with ID: {}", id);

        Certificate certificate = certificateRepository.findById(id)
            .orElseThrow(() -> {
                log.warn("Certificate not found for revocation with ID: {}", id);
                return new CertificateNotFoundException("Certificate not found with ID: " + id);
            });

        // Check if already revoked
        if (certificate.getStatus() == CertificateStatus.REVOKED) {
            throw new CertificateOperationException(
                "Certificate is already revoked"
            );
        }

        certificate.setStatus(CertificateStatus.REVOKED);
        certificate.setRevocationDate(LocalDateTime.now());
        certificate.setRevocationReason(request.getReason());
        certificate.setUpdatedBy(getCurrentUsername());

        Certificate revoked = certificateRepository.save(certificate);
        log.info("Certificate revoked successfully with ID: {}", revoked.getId());

        return mapToResponseDto(revoked);
    }

    /**
     * Get all certificates with a specific status.
     */
    @Transactional(readOnly = true)
    public List<CertificateResponseDto> getCertificatesByStatus(CertificateStatus status) {
        log.debug("Retrieving certificates with status: {}", status);

        return certificateRepository.findByStatus(status)
            .stream()
            .map(this::mapToResponseDto)
            .collect(Collectors.toList());
    }

    /**
     * Get certificates expiring within a date range.
     */
    @Transactional(readOnly = true)
    public List<CertificateResponseDto> getExpiringCertificates(LocalDateTime startDate, LocalDateTime endDate) {
        log.debug("Retrieving certificates expiring between {} and {}", startDate, endDate);

        return certificateRepository.findExpiringCertificates(startDate, endDate)
            .stream()
            .map(this::mapToResponseDto)
            .collect(Collectors.toList());
    }

    /**
     * Get all expired certificates.
     */
    @Transactional(readOnly = true)
    public List<CertificateResponseDto> getExpiredCertificates() {
        log.debug("Retrieving expired certificates");

        return certificateRepository.findExpiredCertificates(LocalDateTime.now())
            .stream()
            .map(this::mapToResponseDto)
            .collect(Collectors.toList());
    }

    /**
     * Map Certificate entity to response DTO.
     */
    private CertificateResponseDto mapToResponseDto(Certificate certificate) {
        return CertificateResponseDto.builder()
            .id(certificate.getId())
            .owner(certificate.getOwner())
            .thumbprint(certificate.getThumbprint())
            .status(certificate.getStatus())
            .issueDate(certificate.getIssueDate())
            .expiryDate(certificate.getExpiryDate())
            .renewalDate(certificate.getRenewalDate())
            .revocationReason(certificate.getRevocationReason())
            .revocationDate(certificate.getRevocationDate())
            .createdAt(certificate.getCreatedAt())
            .updatedAt(certificate.getUpdatedAt())
            .createdBy(certificate.getCreatedBy())
            .updatedBy(certificate.getUpdatedBy())
            .isValid(certificate.isValid())
            .isExpired(certificate.isExpired())
            .build();
    }

    /**
     * Get currently authenticated username.
     */
    private String getCurrentUsername() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return principal.toString();
    }
}
