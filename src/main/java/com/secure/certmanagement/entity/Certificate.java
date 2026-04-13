package com.secure.certmanagement.entity;

import com.secure.certmanagement.util.CertificateStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Certificate entity representing a digital certificate in the system.
 * 
 * This entity maintains all metadata related to a certificate including
 * ownership, validity dates, and status information.
 */
@Entity
@Table(name = "certificates", indexes = {
    @Index(name = "idx_owner", columnList = "owner"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_expiry_date", columnList = "expiry_date")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Certificate {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(nullable = false)
    private String owner;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String certificateData;

    @Column(nullable = false)
    private String thumbprint;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private CertificateStatus status;

    @Column(nullable = false)
    private LocalDateTime issueDate;

    @Column(nullable = false)
    private LocalDateTime expiryDate;

    @Column
    private LocalDateTime renewalDate;

    @Column
    private String revocationReason;

    @Column
    private LocalDateTime revocationDate;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column(nullable = false)
    private String createdBy;

    @Column(nullable = false)
    private String updatedBy;

    /**
     * Checks if the certificate is currently valid (not expired and not revoked).
     */
    public boolean isValid() {
        return status == CertificateStatus.ACTIVE && 
               LocalDateTime.now().isBefore(expiryDate);
    }

    /**
     * Checks if the certificate is expired.
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiryDate);
    }
}
