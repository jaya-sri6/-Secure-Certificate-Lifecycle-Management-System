package com.secure.certmanagement.exception;

/**
 * Custom exception for certificate operation failures.
 */
public class CertificateOperationException extends RuntimeException {
    public CertificateOperationException(String message) {
        super(message);
    }

    public CertificateOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}
