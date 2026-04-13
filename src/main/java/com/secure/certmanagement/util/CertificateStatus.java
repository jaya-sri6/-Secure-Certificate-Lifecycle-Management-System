package com.secure.certmanagement.util;

/**
 * Enumeration representing the possible statuses of a certificate
 * throughout its lifecycle.
 */
public enum CertificateStatus {
    ACTIVE("Certificate is currently active and valid"),
    EXPIRED("Certificate has expired"),
    REVOKED("Certificate has been revoked");

    private final String description;

    CertificateStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
