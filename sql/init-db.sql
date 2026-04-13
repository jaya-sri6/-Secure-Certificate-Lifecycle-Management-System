-- PostgreSQL Database Initialization Script
-- Run this script to initialize the certificate management database schema

-- Drop existing tables if they exist (WARNING: This will delete all data!)
-- DROP TABLE IF EXISTS certificates CASCADE;
-- DROP TABLE IF EXISTS users CASCADE;

-- Create Users Table
CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    role VARCHAR(20) NOT NULL DEFAULT 'USER' CHECK (role IN ('ADMIN', 'USER')),
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT username_length CHECK (length(username) >= 3)
);

-- Create Certificates Table
CREATE TABLE IF NOT EXISTS certificates (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    owner VARCHAR(255) NOT NULL,
    certificate_data TEXT NOT NULL,
    thumbprint VARCHAR(64) UNIQUE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'EXPIRED', 'REVOKED')),
    issue_date TIMESTAMP NOT NULL,
    expiry_date TIMESTAMP NOT NULL,
    renewal_date TIMESTAMP,
    revocation_reason VARCHAR(500),
    revocation_date TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(255) NOT NULL,
    updated_by VARCHAR(255) NOT NULL,
    CONSTRAINT valid_dates CHECK (issue_date < expiry_date),
    CONSTRAINT valid_revocation CHECK (
        (status = 'REVOKED' AND revocation_date IS NOT NULL AND revocation_reason IS NOT NULL)
        OR (status != 'REVOKED')
    )
);

-- Create Indices for Performance
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_certificates_owner ON certificates(owner);
CREATE INDEX idx_certificates_status ON certificates(status);
CREATE INDEX idx_certificates_expiry_date ON certificates(expiry_date);
CREATE INDEX idx_certificates_thumbprint ON certificates(thumbprint);
CREATE INDEX idx_certificates_created_by ON certificates(created_by);
CREATE INDEX idx_certificates_created_at ON certificates(created_at DESC);

-- Create Admin User (username: admin, password: admin123456)
-- NOTE: Password is bcrypt encrypted. For production, generate new password:
-- Use an online bcrypt generator or: echo -n "yourpassword" | openssl passwd -1 -stdin
INSERT INTO users (username, password, email, role, active)
VALUES ('admin', 
        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcg7b3XeKeUxWdeS86E36gBS/O.', 
        'admin@company.com', 
        'ADMIN', 
        true)
ON CONFLICT (username) DO NOTHING;

-- Create Sample User (username: user1, password: user12345)
INSERT INTO users (username, password, email, role, active)
VALUES ('user1', 
        '$2a$10$SlFQKGrLCR.RlkODWXhUUu2dwxLEGx6Js0F3tnCOu9oJ8eHPFT6EK', 
        'user1@company.com', 
        'USER', 
        true)
ON CONFLICT (username) DO NOTHING;

-- Grant permissions (adjust as needed for your PostgreSQL user)
-- GRANT ALL PRIVILEGES ON TABLE users, certificates TO cert_user;
-- GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO cert_user;

-- Display created tables
\dt

-- Display created indices
\di
