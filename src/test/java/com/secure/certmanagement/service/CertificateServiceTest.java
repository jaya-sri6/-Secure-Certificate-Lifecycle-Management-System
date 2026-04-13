package com.secure.certmanagement.service;

import com.secure.certmanagement.dto.CertificateCreateRequestDto;
import com.secure.certmanagement.dto.CertificateResponseDto;
import com.secure.certmanagement.entity.Certificate;
import com.secure.certmanagement.exception.CertificateNotFoundException;
import com.secure.certmanagement.exception.CertificateOperationException;
import com.secure.certmanagement.repository.CertificateRepository;
import com.secure.certmanagement.util.CertificateStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for CertificateService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CertificateService Unit Tests")
class CertificateServiceTest {

    @Mock
    private CertificateRepository certificateRepository;

    @InjectMocks
    private CertificateService certificateService;

    private CertificateCreateRequestDto createRequestDto;
    private Certificate testCertificate;

    @BeforeEach
    void setUp() {
        // Mock security context
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn("testuser");
        
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        // Initialize test data
        LocalDateTime now = LocalDateTime.now();
        createRequestDto = CertificateCreateRequestDto.builder()
            .owner("ACME Corporation")
            .certificateData("-----BEGIN CERTIFICATE-----\ntest\n-----END CERTIFICATE-----")
            .thumbprint("abc123def456")
            .issueDate(now)
            .expiryDate(now.plusYears(1))
            .build();

        testCertificate = Certificate.builder()
            .id("cert-123")
            .owner("ACME Corporation")
            .certificateData("-----BEGIN CERTIFICATE-----\ntest\n-----END CERTIFICATE-----")
            .thumbprint("abc123def456")
            .status(CertificateStatus.ACTIVE)
            .issueDate(now)
            .expiryDate(now.plusYears(1))
            .createdBy("testuser")
            .updatedBy("testuser")
            .createdAt(now)
            .updatedAt(now)
            .build();
    }

    @Test
    @DisplayName("Should successfully issue a new certificate")
    void testIssueCertificate() {
        // Arrange
        when(certificateRepository.existsByThumbprint(any())).thenReturn(false);
        when(certificateRepository.save(any(Certificate.class))).thenReturn(testCertificate);

        // Act
        CertificateResponseDto response = certificateService.issueCertificate(createRequestDto);

        // Assert
        assertNotNull(response);
        assertEquals("ACME Corporation", response.getOwner());
        assertEquals(CertificateStatus.ACTIVE, response.getStatus());
        assertTrue(response.getIsValid());
        
        verify(certificateRepository, times(1)).save(any(Certificate.class));
    }

    @Test
    @DisplayName("Should throw exception when issuing certificate with duplicate thumbprint")
    void testIssueCertificate_DuplicateThumbprint() {
        // Arrange
        when(certificateRepository.existsByThumbprint(any())).thenReturn(true);

        // Act & Assert
        assertThrows(CertificateOperationException.class, 
            () -> certificateService.issueCertificate(createRequestDto));
        
        verify(certificateRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should throw exception when issuing certificate with expiry in past")
    void testIssueCertificate_PastExpiry() {
        // Arrange
        CertificateCreateRequestDto invalidRequest = CertificateCreateRequestDto.builder()
            .owner("ACME Corporation")
            .certificateData("test data")
            .thumbprint("abc123def456")
            .issueDate(LocalDateTime.now())
            .expiryDate(LocalDateTime.now().minusDays(1))
            .build();

        // Act & Assert
        assertThrows(CertificateOperationException.class, 
            () -> certificateService.issueCertificate(invalidRequest));
    }

    @Test
    @DisplayName("Should successfully retrieve certificate by ID")
    void testGetCertificateById() {
        // Arrange
        when(certificateRepository.findById("cert-123")).thenReturn(Optional.of(testCertificate));

        // Act
        CertificateResponseDto response = certificateService.getCertificateById("cert-123");

        // Assert
        assertNotNull(response);
        assertEquals("cert-123", response.getId());
        assertEquals("ACME Corporation", response.getOwner());
        
        verify(certificateRepository, times(1)).findById("cert-123");
    }

    @Test
    @DisplayName("Should throw exception when certificate not found")
    void testGetCertificateById_NotFound() {
        // Arrange
        when(certificateRepository.findById("nonexistent")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(CertificateNotFoundException.class, 
            () -> certificateService.getCertificateById("nonexistent"));
    }

    @Test
    @DisplayName("Should successfully revoke certificate")
    void testRevokeCertificate() {
        // Arrange
        when(certificateRepository.findById("cert-123")).thenReturn(Optional.of(testCertificate));
        when(certificateRepository.save(any(Certificate.class))).thenReturn(testCertificate);

        var revokeRequest = new com.secure.certmanagement.dto.CertificateRevokeRequestDto("Key compromise");

        // Act
        CertificateResponseDto response = certificateService.revokeCertificate("cert-123", revokeRequest);

        // Assert
        assertNotNull(response);
        assertEquals("Key compromise", testCertificate.getRevocationReason());
        
        verify(certificateRepository, times(1)).findById("cert-123");
        verify(certificateRepository, times(1)).save(any(Certificate.class));
    }

    @Test
    @DisplayName("Should throw exception when revoking already revoked certificate")
    void testRevokeCertificate_AlreadyRevoked() {
        // Arrange
        testCertificate.setStatus(CertificateStatus.REVOKED);
        when(certificateRepository.findById("cert-123")).thenReturn(Optional.of(testCertificate));

        var revokeRequest = new com.secure.certmanagement.dto.CertificateRevokeRequestDto("Key compromise");

        // Act & Assert
        assertThrows(CertificateOperationException.class, 
            () -> certificateService.revokeCertificate("cert-123", revokeRequest));
    }
}
