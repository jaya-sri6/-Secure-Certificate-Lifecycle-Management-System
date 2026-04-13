package com.secure.certmanagement.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility class for certificate-related operations.
 * Provides helper methods for certificate processing and validation.
 */
public class CertificateUtils {

    /**
     * Generate SHA-256 thumbprint for certificate data.
     * 
     * @param certificateData PEM-encoded certificate data
     * @return SHA-256 thumbprint as hex string
     */
    public static String generateThumbprint(String certificateData) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(certificateData.getBytes());
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalArgumentException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Convert byte array to hexadecimal string.
     * 
     * @param bytes byte array
     * @return hexadecimal representation
     */
    public static String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }

    /**
     * Validate PEM certificate format.
     * 
     * @param certificateData certificate data to validate
     * @return true if valid PEM format
     */
    public static boolean isValidPemFormat(String certificateData) {
        return certificateData != null &&
               certificateData.contains("-----BEGIN CERTIFICATE-----") &&
               certificateData.contains("-----END CERTIFICATE-----");
    }
}
