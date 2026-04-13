package com.secure.certmanagement.repository;

import com.secure.certmanagement.entity.Certificate;
import com.secure.certmanagement.util.CertificateStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Certificate entity providing database operations.
 */
@Repository
public interface CertificateRepository extends JpaRepository<Certificate, String> {

    /**
     * Find certificate by thumbprint (unique identifier).
     */
    Optional<Certificate> findByThumbprint(String thumbprint);

    /**
     * Find all certificates for a specific owner.
     */
    List<Certificate> findByOwner(String owner);

    /**
     * Find all certificates with a specific status.
     */
    List<Certificate> findByStatus(CertificateStatus status);

    /**
     * Find all active certificates for an owner.
     */
    @Query("SELECT c FROM Certificate c WHERE c.owner = :owner AND c.status = 'ACTIVE'")
    List<Certificate> findActiveByOwner(@Param("owner") String owner);

    /**
     * Find certificates expiring within a specific date range.
     */
    @Query("SELECT c FROM Certificate c WHERE c.expiryDate BETWEEN :startDate AND :endDate AND c.status = 'ACTIVE'")
    List<Certificate> findExpiringCertificates(@Param("startDate") LocalDateTime startDate, 
                                                @Param("endDate") LocalDateTime endDate);

    /**
     * Find expired certificates.
     */
    @Query("SELECT c FROM Certificate c WHERE c.expiryDate < :now AND c.status = 'ACTIVE'")
    List<Certificate> findExpiredCertificates(@Param("now") LocalDateTime now);

    /**
     * Check if a certificate with given thumbprint exists.
     */
    boolean existsByThumbprint(String thumbprint);

    /**
     * Find recently created certificates.
     */
    @Query("SELECT c FROM Certificate c WHERE c.createdAt >= :startDate ORDER BY c.createdAt DESC")
    List<Certificate> findRecentCertificates(@Param("startDate") LocalDateTime startDate);
}
