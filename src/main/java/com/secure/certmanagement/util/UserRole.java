package com.secure.certmanagement.util;

/**
 * Enumeration representing user roles in the system for role-based access control.
 */
public enum UserRole {
    ADMIN("Admin role with full access"),
    USER("User role with limited access");

    private final String description;

    UserRole(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
