# Secure Certificate Lifecycle Management System

A production-ready backend system for managing the complete lifecycle of digital certificates. Built with Java 17, Spring Boot 3.2, and PostgreSQL.

## Table of Contents

- [Features](#features)
- [Architecture](#architecture)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Configuration](#configuration)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)
- [API Examples](#api-examples)
- [Testing](#testing)
- [Project Structure](#project-structure)
- [Security](#security)
- [Troubleshooting](#troubleshooting)

## Features

### Core Functionality
- ✅ **Certificate Issuance**: Create and issue new digital certificates
- ✅ **Certificate Renewal**: Extend certificate validity periods
- ✅ **Certificate Revocation**: Revoke certificates with detailed reasoning
- ✅ **Lifecycle Tracking**: Monitor complete certificate lifecycle with status tracking
- ✅ **Advanced Queries**: Filter certificates by owner, status, expiry dates

### Security
- ✅ **JWT Authentication**: Secure token-based authentication
- ✅ **Role-Based Access Control**: Admin and User roles with specific permissions
- ✅ **Input Validation**: Comprehensive request validation and sanitization
- ✅ **Password Encryption**: BCrypt password hashing for security
- ✅ **CORS Configuration**: Configurable cross-origin requests

### Reliability & Scalability
- ✅ **Global Exception Handling**: Standardized error responses
- ✅ **Logging**: SLF4J with DEBUG and INFO levels
- ✅ **Transactional Operations**: Ensure data consistency
- ✅ **Stateless APIs**: RESTful design for horizontal scalability
- ✅ **DTOs**: Complete separation of concerns with Data Transfer Objects

### Documentation
- ✅ **Swagger/OpenAPI**: Interactive API documentation
- ✅ **Comprehensive Comments**: Well-documented codebase
- ✅ **Sample Requests**: Real-world usage examples

## Architecture

```
Certificate Lifecycle Management System
├── Controller Layer
│   ├── AuthController          (Authentication endpoints)
│   └── CertificateController   (Certificate management endpoints)
├── Service Layer
│   ├── AuthService             (User authentication & authorization)
│   └── CertificateService      (Certificate business logic)
├── Repository Layer
│   ├── CertificateRepository   (Certificate database operations)
│   └── UserRepository          (User database operations)
├── Entity Layer
│   ├── Certificate             (Certificate entity)
│   └── User                    (User entity with Spring Security integration)
└── Security Layer
    ├── JwtTokenProvider        (JWT token generation & validation)
    ├── JwtAuthenticationFilter (JWT filter for request authentication)
    └── CustomUserDetailsService (Spring Security UserDetails implementation)
```

### Layered Architecture Benefits
- Clear separation of concerns
- Easy testing and maintenance
- Scalability and flexibility
- Independent development of layers

## Prerequisites

- **Java Development Kit (JDK) 17 or higher**
  ```bash
  java -version
  # Should show Java 17+
  ```

- **Apache Maven 3.8.0 or higher**
  ```bash
  mvn -version
  # Should show Maven 3.8.0+
  ```

- **PostgreSQL 12 or higher**
  ```bash
  psql --version
  # Should show PostgreSQL 12+
  ```

- **Git**
  ```bash
  git --version
  ```

## Installation

### Step 1: Clone the Repository

```bash
git clone <repository-url>
cd "Secure Certificate Lifecycle Management System"
```

### Step 2: Create PostgreSQL Database

```bash
# Connect to PostgreSQL
psql -U postgres

# Create database and user
CREATE DATABASE cert_management_db;
CREATE USER cert_user WITH PASSWORD 'cert_password123';
ALTER ROLE cert_user SET client_encoding TO 'utf8';
ALTER ROLE cert_user SET default_transaction_isolation TO 'read committed';
ALTER ROLE cert_user SET default_transaction_deferrable TO on;
ALTER ROLE cert_user SET timezone TO 'UTC';
GRANT ALL PRIVILEGES ON DATABASE cert_management_db TO cert_user;

# Exit psql
\q
```

### Step 3: Build the Application

```bash
# Clean and build the project
mvn clean install

# Skip tests (optional)
mvn clean install -DskipTests
```

## Configuration

### Update Database Configuration

Edit `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/cert_management_db
    username: postgres          # Your PostgreSQL username
    password: postgres          # Your PostgreSQL password
```

### Update JWT Secret (IMPORTANT for Production)

Edit `src/main/resources/application.yml`:

```yaml
app:
  jwt:
    secret: your-secret-key-change-this-in-production-environment  # ⚠️ Change this!
    expiration: 86400000  # 24 hours in milliseconds
```

**Security Note**: In production, use a strong random secret (at least 32 characters) and store it securely (environment variables or secret manager).

### Logging Configuration

The application uses SLF4J logging. Configure logging levels in `application.yml`:

```yaml
logging:
  level:
    root: INFO
    com.secure.certmanagement: DEBUG
  file:
    name: logs/application.log
```

## Running the Application

### Option 1: Maven

```bash
# Run the application
mvn spring-boot:run
```

### Option 2: JAR Execution

```bash
# Build JAR
mvn clean package

# Run JAR
java -jar target/cert-lifecycle-management-1.0.0.jar
```

### Option 3: IDE

- Open the project in your IDE (IntelliJ IDEA, Eclipse, VS Code)
- Run `CertificateManagementApplication` main class

### Verify Application Startup

```
Successfully started application in X seconds
Listening on port 8080
```

Access the application:
- API Base URL: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- API Docs: `http://localhost:8080/v3/api-docs`

## API Documentation

### OpenAPI/Swagger

Interactive API documentation is available at: `http://localhost:8080/swagger-ui.html`

### Authentication Endpoints

#### Register New User
- **Endpoint**: `POST /api/auth/register`
- **Required Role**: None (public)
- **Request Body**:
  ```json
  {
    "username": "john_doe",
    "password": "SecurePass123!",
    "email": "john@example.com"
  }
  ```

#### Login User
- **Endpoint**: `POST /api/auth/login`
- **Required Role**: None (public)
- **Request Body**:
  ```json
  {
    "username": "john_doe",
    "password": "SecurePass123!"
  }
  ```

#### Verify Token
- **Endpoint**: `POST /api/auth/verify`
- **Required Role**: None
- **Header**: `Authorization: Bearer <token>`

### Certificate Management Endpoints

#### Issue Certificate
- **Endpoint**: `POST /api/certificates`
- **Required Role**: ADMIN
- **Header**: `Authorization: Bearer <token>`

#### Get Certificate by ID
- **Endpoint**: `GET /api/certificates/{id}`
- **Required Role**: ADMIN, USER
- **Header**: `Authorization: Bearer <token>`

#### Get Certificates by Owner
- **Endpoint**: `GET /api/certificates/owner/{owner}`
- **Required Role**: ADMIN, USER
- **Header**: `Authorization: Bearer <token>`

#### Get Active Certificates by Owner
- **Endpoint**: `GET /api/certificates/owner/{owner}/active`
- **Required Role**: ADMIN, USER
- **Header**: `Authorization: Bearer <token>`

#### Get Certificates by Status
- **Endpoint**: `GET /api/certificates/status/{status}`
- **Required Role**: ADMIN, USER
- **Header**: `Authorization: Bearer <token>`
- **Status Values**: ACTIVE, EXPIRED, REVOKED

#### Get Expired Certificates
- **Endpoint**: `GET /api/certificates/expired`
- **Required Role**: ADMIN, USER
- **Header**: `Authorization: Bearer <token>`

#### Renew Certificate
- **Endpoint**: `PUT /api/certificates/{id}/renew`
- **Required Role**: ADMIN
- **Header**: `Authorization: Bearer <token>`

#### Revoke Certificate
- **Endpoint**: `DELETE /api/certificates/{id}/revoke`
- **Required Role**: ADMIN
- **Header**: `Authorization: Bearer <token>`

## API Examples

### Example 1: Complete User Registration & Login Flow

#### Step 1: Register User

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "SecurePass123!",
    "email": "john@example.com"
  }'
```

**Response (201)**:
```json
{
  "status": 201,
  "success": true,
  "message": "User registered successfully",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400,
    "username": "john_doe",
    "role": "USER"
  },
  "timestamp": "2024-01-01T10:00:00"
}
```

#### Step 2: Login User

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "SecurePass123!"
  }'
```

**Response (200)**:
```json
{
  "status": 200,
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400,
    "username": "john_doe",
    "role": "USER"
  },
  "timestamp": "2024-01-01T10:05:00"
}
```

### Example 2: Issue Certificate (ADMIN only)

**Note**: Only ADMIN users can issue certificates. Contact your system administrator to create an ADMIN account.

```bash
curl -X POST http://localhost:8080/api/certificates \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <your-jwt-token>" \
  -d '{
    "owner": "ACME Corporation",
    "certificateData": "-----BEGIN CERTIFICATE-----\nMIIC...\n-----END CERTIFICATE-----",
    "thumbprint": "d41d8cd98f00b204e9800998ecf8427e",
    "issueDate": "2024-01-01T10:00:00",
    "expiryDate": "2025-01-01T10:00:00"
  }'
```

**Response (201)**:
```json
{
  "status": 201,
  "success": true,
  "message": "Certificate issued successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "owner": "ACME Corporation",
    "thumbprint": "d41d8cd98f00b204e9800998ecf8427e",
    "status": "ACTIVE",
    "issueDate": "2024-01-01T10:00:00",
    "expiryDate": "2025-01-01T10:00:00",
    "renewalDate": null,
    "revocationReason": null,
    "revocationDate": null,
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T10:00:00",
    "createdBy": "admin",
    "updatedBy": "admin",
    "isValid": true,
    "isExpired": false
  },
  "timestamp": "2024-01-01T10:00:00"
}
```

### Example 3: Get Certificate by ID

```bash
curl -X GET http://localhost:8080/api/certificates/550e8400-e29b-41d4-a716-446655440000 \
  -H "Authorization: Bearer <your-jwt-token>"
```

**Response (200)**:
```json
{
  "status": 200,
  "success": true,
  "message": "Certificate retrieved successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "owner": "ACME Corporation",
    "thumbprint": "d41d8cd98f00b204e9800998ecf8427e",
    "status": "ACTIVE",
    "issueDate": "2024-01-01T10:00:00",
    "expiryDate": "2025-01-01T10:00:00",
    "renewalDate": null,
    "revocationReason": null,
    "revocationDate": null,
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T10:00:00",
    "createdBy": "admin",
    "updatedBy": "admin",
    "isValid": true,
    "isExpired": false
  },
  "timestamp": "2024-01-01T10:00:00"
}
```

### Example 4: Renew Certificate (ADMIN only)

```bash
curl -X PUT http://localhost:8080/api/certificates/550e8400-e29b-41d4-a716-446655440000/renew \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <admin-jwt-token>" \
  -d '{
    "certificateData": "-----BEGIN CERTIFICATE-----\nNEW...\n-----END CERTIFICATE-----",
    "thumbprint": "new-thumbprint-hash",
    "newExpiryDate": "2026-01-01T10:00:00"
  }'
```

**Response (200)**:
```json
{
  "status": 200,
  "success": true,
  "message": "Certificate renewed successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "owner": "ACME Corporation",
    "thumbprint": "new-thumbprint-hash",
    "status": "ACTIVE",
    "issueDate": "2024-01-01T10:00:00",
    "expiryDate": "2026-01-01T10:00:00",
    "renewalDate": "2024-06-01T15:30:00",
    "revocationReason": null,
    "revocationDate": null,
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-06-01T15:30:00",
    "createdBy": "admin",
    "updatedBy": "admin",
    "isValid": true,
    "isExpired": false
  },
  "timestamp": "2024-06-01T15:30:00"
}
```

### Example 5: Revoke Certificate (ADMIN only)

```bash
curl -X DELETE http://localhost:8080/api/certificates/550e8400-e29b-41d4-a716-446655440000/revoke \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <admin-jwt-token>" \
  -d '{
    "reason": "Key compromise"
  }'
```

**Response (200)**:
```json
{
  "status": 200,
  "success": true,
  "message": "Certificate revoked successfully",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "owner": "ACME Corporation",
    "thumbprint": "d41d8cd98f00b204e9800998ecf8427e",
    "status": "REVOKED",
    "issueDate": "2024-01-01T10:00:00",
    "expiryDate": "2025-01-01T10:00:00",
    "renewalDate": null,
    "revocationReason": "Key compromise",
    "revocationDate": "2024-07-01T12:00:00",
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-07-01T12:00:00",
    "createdBy": "admin",
    "updatedBy": "admin",
    "isValid": false,
    "isExpired": false
  },
  "timestamp": "2024-07-01T12:00:00"
}
```

### Example 6: Error Responses

#### Invalid Credentials
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "WrongPassword"
  }'
```

**Response (401)**:
```json
{
  "status": 401,
  "success": false,
  "message": "Invalid username or password",
  "errors": null,
  "timestamp": "2024-01-01T10:10:00"
}
```

#### Certificate Not Found
```bash
curl -X GET http://localhost:8080/api/certificates/invalid-id \
  -H "Authorization: Bearer <your-jwt-token>"
```

**Response (404)**:
```json
{
  "status": 404,
  "success": false,
  "message": "Certificate not found with ID: invalid-id",
  "timestamp": "2024-01-01T10:10:00"
}
```

#### Insufficient Permissions
```bash
curl -X POST http://localhost:8080/api/certificates \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <user-jwt-token>" \
  -d '{...}'
```

**Response (403)**:
```json
{
  "status": 403,
  "success": false,
  "message": "Access denied: insufficient permissions",
  "timestamp": "2024-01-01T10:10:00"
}
```

#### Validation Error
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "ab",
    "password": "short",
    "email": "invalid-email"
  }'
```

**Response (400)**:
```json
{
  "status": 400,
  "success": false,
  "message": "Validation failed",
  "errors": {
    "username": "Username must be between 3 and 50 characters",
    "password": "Password must be at least 8 characters long",
    "email": "Email should be valid"
  },
  "timestamp": "2024-01-01T10:10:00"
}
```

## Testing

### Run All Tests

```bash
mvn test
```

### Run Specific Test Class

```bash
mvn test -Dtest=CertificateServiceTest
```

### Run Tests with Coverage

```bash
mvn test jacoco:report
# View coverage report at: target/site/jacoco/index.html
```

### Test Files Location

- Unit Tests: `src/test/java/com/secure/certmanagement/`
- Test Configuration: `src/main/resources/application-test.yml`

### Included Test Cases

- `CertificateServiceTest`: Certificate lifecycle operations
- `CustomUserDetailsServiceTest`: User authentication

## Project Structure

```
Secure Certificate Lifecycle Management System/
├── src/
│   ├── main/
│   │   ├── java/com/secure/certmanagement/
│   │   │   ├── CertificateManagementApplication.java (Main entry point)
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java
│   │   │   │   └── CertificateController.java
│   │   │   ├── service/
│   │   │   │   ├── AuthService.java
│   │   │   │   └── CertificateService.java
│   │   │   ├── repository/
│   │   │   │   ├── CertificateRepository.java
│   │   │   │   └── UserRepository.java
│   │   │   ├── entity/
│   │   │   │   ├── Certificate.java
│   │   │   │   └── User.java
│   │   │   ├── dto/
│   │   │   │   ├── CertificateResponseDto.java
│   │   │   │   ├── CertificateCreateRequestDto.java
│   │   │   │   ├── CertificateRenewRequestDto.java
│   │   │   │   ├── CertificateRevokeRequestDto.java
│   │   │   │   ├── UserRegisterRequestDto.java
│   │   │   │   ├── UserLoginRequestDto.java
│   │   │   │   ├── AuthResponseDto.java
│   │   │   │   └── ApiResponseDto.java
│   │   │   ├── security/
│   │   │   │   ├── JwtTokenProvider.java
│   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   └── CustomUserDetailsService.java
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   └── SwaggerConfig.java
│   │   │   ├── exception/
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── CertificateNotFoundException.java
│   │   │   │   ├── CertificateOperationException.java
│   │   │   │   ├── AuthenticationException.java
│   │   │   │   ├── UserNotFoundException.java
│   │   │   │   └── UserAlreadyExistsException.java
│   │   │   └── util/
│   │   │       ├── CertificateStatus.java
│   │   │       └── UserRole.java
│   │   └── resources/
│   │       ├── application.yml (Main configuration)
│   │       └── application-test.yml (Test configuration)
│   └── test/
│       └── java/com/secure/certmanagement/
│           ├── service/
│           │   └── CertificateServiceTest.java
│           └── security/
│               └── CustomUserDetailsServiceTest.java
├── pom.xml (Maven configuration)
├── README.md (This file)
└── .gitignore
```

## Security

### Authentication & Authorization

- **JWT Token**: Secure token-based authentication with configurable expiration
- **Role-Based Access Control**: Two roles implemented:
  - **ADMIN**: Full access to all operations
  - **USER**: Read-only access to certificates

### Password Security

- **BCrypt Hashing**: Passwords are hashed using BCrypt with configurable strength
- **Validation**: Password must be at least 8 characters long

### Input Validation

- **Request Validation**: All inputs validated using Jakarta Bean Validation
- **Sanitization**: Request data is sanitized to prevent injection attacks
- **Type Safety**: Strong typing prevents data corruption

### HTTPS Configuration

For production, enable HTTPS:

```yaml
server:
  ssl:
    key-store: classpath:keystore.jks
    key-store-password: your-password
    key-store-type: JKS
    key-alias: tomcat
```

### Environment Variables

For production, use environment variables for sensitive data:

```bash
export JWT_SECRET=<your-secure-secret>
export DB_USERNAME=<database-user>
export DB_PASSWORD=<database-password>
```

Then update `application.yml`:

```yaml
app:
  jwt:
    secret: ${JWT_SECRET}
spring:
  datasource:
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
```

## Troubleshooting

### Issue: Database Connection Error

**Error**: `org.postgresql.util.PSQLException: Connection refused`

**Solution**:
1. Verify PostgreSQL is running: `pg_isready -h localhost -p 5432`
2. Check database credentials in `application.yml`
3. Ensure database and user exist
4. Verify PostgreSQL is listening on port 5432

### Issue: Port 8080 Already in Use

**Error**: `Address already in use: bind`

**Solution**:
```bash
# Find process using port 8080
netstat -ano | findstr :8080  # Windows
lsof -i :8080                  # macOS/Linux

# Kill process or use different port
# In application.yml:
server:
  port: 8081
```

### Issue: JWT Token Expired

**Error**: `JWT Token has expired`

**Solution**: Use the login endpoint to get a new token. Token expiration is set to 24 hours by default.

### Issue: Invalid JWT Secret

**Error**: `JWT signature does not match`

**Solution**: 
1. Ensure JWT secret is at least 32 characters (production)
2. Secret must be the same between token generation and validation
3. If changed, all existing tokens become invalid

### Issue: Tests Failing

**Error**: Tests not running or failing

**Solution**:
```bash
# Run tests with verbose output
mvn test -X

# Skip tests and build
mvn clean install -DskipTests

# Run specific test
mvn test -Dtest=CertificateServiceTest
```

### Issue: Swagger UI Not Loading

**Error**: Blank page or 404 at `/swagger-ui.html`

**Solution**:
1. Verify springdoc-openapi dependency in `pom.xml`
2. Restart application
3. Clear browser cache
4. Check application logs for errors

### Issue: Access Denied on Certificate Operations

**Error**: 403 Forbidden when creating certificates

**Solution**:
1. User must have ADMIN role to create/modify certificates
2. Contact system administrator to upgrade user role
3. Verify JWT token is valid and includes correct role

### Issue: Application Won't Start

**Error**: Application startup fails

**Solution**:
1. Check all prerequisites are installed
2. Check logs: `tail -f logs/application.log`
3. Verify all configuration values in `application.yml`
4. Ensure no port conflicts
5. Clean Maven cache: `mvn clean`

## Next Steps

1. **Deploy to Kubernetes**: Containerize with Docker and deploy to K8s
2. **API Gateway**: Add Kong, AWS API Gateway, or similar
3. **Monitoring**: Integrate with Prometheus and Grafana
4. **Logging**: Centralize logs with ELK Stack
5. **CI/CD**: Setup GitHub Actions or GitLab CI
6. **Database Backups**: Configure automated PostgreSQL backups
7. **Load Testing**: Use JMeter or Gatling for load testing

## Support & Documentation

- **API Documentation**: `http://localhost:8080/swagger-ui.html`
- **Spring Boot Docs**: https://spring.io/projects/spring-boot
- **PostgreSQL Docs**: https://www.postgresql.org/docs/
- **JWT Documentation**: https://jwt.io/

## License

This project is proprietary and confidential. Unauthorized copying or distribution is prohibited.

## Changelog

### Version 1.0.0 (Initial Release)
- Certificate lifecycle management (CRUD operations)
- JWT authentication with refresh tokens
- Role-based access control
- Database schema with proper indexing
- Comprehensive exception handling
- Swagger/OpenAPI documentation
- Unit tests for core functionality
- Production-ready logging

---

**Last Updated**: January 2024
**Developed by**: Development Team
**Contact**: support@company.com
