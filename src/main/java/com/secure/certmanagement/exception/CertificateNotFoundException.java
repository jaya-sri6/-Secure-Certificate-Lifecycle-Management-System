package com.secure.certmanagement.exception;

/**
 * Custom exception for certificate not found scenarios.
 */
public class CertificateNotFoundException extends RuntimeException {
    public CertificateNotFoundException(String message) {
        super(message);
    }

    public CertificateNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
