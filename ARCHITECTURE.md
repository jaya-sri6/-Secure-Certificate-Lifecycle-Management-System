# ARCHITECTURE.md - System Architecture

## Overview

The Secure Certificate Lifecycle Management System is built using a **layered architecture** pattern with clear separation of concerns. This design enables scalability, maintainability, and testability.

## Architecture Layers

```
┌─────────────────────────────────────────────────────────────┐
│                    Presentation Layer                        │
│                   (REST Controllers)                         │
│            AuthController | CertificateController            │
└──────────────────────┬──────────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────────┐
│                    Business Logic Layer                      │
│                    (Services)                                │
│             AuthService | CertificateService                │
└──────────────────────┬──────────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────────┐
│                   Data Access Layer                          │
│                  (Repositories)                              │
│          CertificateRepository | UserRepository             │
└──────────────────────┬──────────────────────────────────────┘
                       │
┌──────────────────────▼──────────────────────────────────────┐
│                   Database Layer                             │
│                   PostgreSQL                                 │
│        (Certificate & User Tables with Indices)             │
└─────────────────────────────────────────────────────────────┘
```

## Cross-Cutting Concerns

```
┌─────────────────────────────────────────────────────────────┐
│                  Security Layer                              │
│    JWT Filter | Authentication | Authorization              │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                  Exception Handling                          │
│              Global Exception Handler                        │
└─────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────┐
│                    Logging                                   │
│                   SLF4J Logger                               │
└─────────────────────────────────────────────────────────────┘
```

## Component Details

### 1. Presentation Layer (Controllers)

**Purpose**: Handle HTTP requests and responses

**Components**:
- `AuthController`: Authentication endpoints (register, login, verify)
- `CertificateController`: Certificate CRUD operations

**Responsibilities**:
- Accept HTTP requests
- Validate request format
- Call service layer
- Return appropriate HTTP responses
- Handle specific request mapping

**Example Flow**:
```
POST /api/certificates
  ↓
@PostMapping in CertificateController
  ↓
Call certificateService.issueCertificate()
  ↓
Return 201 with CertificateResponseDto
```

### 2. Business Logic Layer (Services)

**Purpose**: Implement core business rules and workflows

**Components**:
- `CertificateService`: Certificate lifecycle management
- `AuthService`: User authentication and token management

**Responsibilities**:
- Business logic implementation
- Data validation
- Transaction management
- Cross-entity operations
- Error handling and logging

**Certificate Service Methods**:
```java
// Core operations
- issueCertificate(request)
- getCertificateById(id)
- renewCertificate(id, request)
- revokeCertificate(id, request)

// Queries
- getCertificatesByOwner(owner)
- getActiveCertificatesByOwner(owner)
- getCertificatesByStatus(status)
- getExpiringCertificates(startDate, endDate)
- getExpiredCertificates()
```

### 3. Data Access Layer (Repositories)

**Purpose**: Abstract database operations

**Components**:
- `CertificateRepository`: JPA repository for Certificate entity
- `UserRepository`: JPA repository for User entity

**Responsibilities**:
- CRUD operations
- Custom query methods
- Database abstraction
- Transaction handling

**Repository Pattern Benefits**:
- Unit testable (mock repositories)
- Database agnostic
- Centralized data access logic
- Query optimization point

### 4. Security Layer

**Components**:
- `JwtTokenProvider`: Token generation and validation
- `JwtAuthenticationFilter`: Request authentication
- `CustomUserDetailsService`: User loading for Spring Security
- `SecurityConfig`: Security configuration

**Authentication Flow**:
```
1. User sends credentials to /api/auth/login
2. AuthService authenticates user
3. JwtTokenProvider generates token
4. Token returned to client

5. Client sends request with "Authorization: Bearer <token>"
6. JwtAuthenticationFilter intercepts request
7. Validates token with JwtTokenProvider
8. Sets authentication in SecurityContext
9. Request processed with authentication context
```

**Authorization Flow**:
```
1. Request received with user context
2. @PreAuthorize checks user role
3. If authorized, proceed
4. If denied, return 403 Forbidden
```

### 5. Data Transfer Objects (DTOs)

**Purpose**: Decouple entity models from API contracts

**Types**:

- **Request DTOs**: Validate input
  - `CertificateCreateRequestDto`
  - `CertificateRenewRequestDto`
  - `CertificateRevokeRequestDto`
  - `UserRegisterRequestDto`
  - `UserLoginRequestDto`

- **Response DTOs**: Format output
  - `CertificateResponseDto`
  - `AuthResponseDto`
  - `ApiResponseDto<T>` (wrapper)

**Benefits**:
- Input validation at boundary
- API versioning support
- Hides internal entity structure
- Documentation clarity

### 6. Database Schema

```sql
-- Users Table
CREATE TABLE users (
  id UUID PRIMARY KEY,
  username VARCHAR(50) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL,
  active BOOLEAN DEFAULT true,
  created_at TIMESTAMP NOT NULL
);

-- Certificates Table
CREATE TABLE certificates (
  id UUID PRIMARY KEY,
  owner VARCHAR(255) NOT NULL,
  certificate_data TEXT NOT NULL,
  thumbprint VARCHAR(64) UNIQUE NOT NULL,
  status VARCHAR(20) NOT NULL,
  issue_date TIMESTAMP NOT NULL,
  expiry_date TIMESTAMP NOT NULL,
  renewal_date TIMESTAMP,
  revocation_reason VARCHAR(500),
  revocation_date TIMESTAMP,
  created_at TIMESTAMP NOT NULL,
  updated_at TIMESTAMP NOT NULL,
  created_by VARCHAR(255) NOT NULL,
  updated_by VARCHAR(255) NOT NULL
);

-- Indices
CREATE INDEX idx_owner ON certificates(owner);
CREATE INDEX idx_status ON certificates(status);
CREATE INDEX idx_expiry_date ON certificates(expiry_date);
```

## Data Flow Example: Certificate Issuance

```
1. HTTP Request
   POST /api/certificates
   Headers: Authorization: Bearer <token>
   Body: { owner, certificateData, thumbprint, issueDate, expiryDate }
   
2. Controller Layer
   CertificateController.issueCertificate(request)
   - Validates request format (auto by @Valid)
   - Extracts authentication from SecurityContext
   
3. Service Layer
   CertificateService.issueCertificate(request)
   - Check thumbprint uniqueness
   - Validate expiry date
   - Create Certificate entity
   - Call repository.save()
   - Log operation
   - Map to DTO
   
4. Repository Layer
   CertificateRepository.save(certificate)
   - Construct INSERT SQL
   - Execute database transaction
   - Return saved entity
   
5. Response
   CertificateController
   - Map entity to ResponseDto
   - Wrap in ApiResponseDto
   - Return 201 CREATED
   
6. HTTP Response
   {
     status: 201,
     success: true,
     message: "Certificate issued successfully",
     data: { id, owner, status, ... },
     timestamp: "2024-01-01T10:00:00"
   }
```

## Transaction Management

**Key Principles**:
- Read-only operations use `@Transactional(readOnly = true)`
- Write operations use `@Transactional` without readOnly
- No explicit transaction demarcation needed (declarative)

**Example**:
```java
@Transactional
public CertificateResponseDto issueCertificate(CertificateCreateRequestDto request) {
    // All operations in this method are transactional
    // Commits on success, rolls back on exception
    Certificate cert = new Certificate();
    return certificateRepository.save(cert);
}

@Transactional(readOnly = true)
public CertificateResponseDto getCertificateById(String id) {
    // Read-only transaction
    // Optimized for reading only
    return certificateRepository.findById(id);
}
```

## Error Handling Strategy

```
┌─────────────────────────────────────────────────────────────┐
│              Exception Thrown in Service                    │
└────────────────────┬────────────────────────────────────────┘
                     │
         ┌───────────┴────────────┬─────────────────┐
         │                        │                 │
    Business Error         Technical Error    Validation Error
         │                        │                 │
    CertificateException   NullPointerException  Illegal
    NotFoundException      SQLException         ArgumentException
         │                        │                 │
         └────────────┬───────────┴─────────────────┘
                      │
         ┌────────────▼──────────────────┐
         │ GlobalExceptionHandler        │
         │ (catches all exceptions)      │
         └────────────┬──────────────────┘
                      │
         ┌────────────▼──────────────────┐
         │ Formats error response        │
         │ (ApiResponseDto with errors)  │
         └────────────┬──────────────────┘
                      │
         ┌────────────▼──────────────────┐
         │ Returns HTTP response         │
         │ (with appropriate status code)│
         └─────────────────────────────────┘
```

## Security Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    HTTP Request                             │
└────────────────────┬────────────────────────────────────────┘
                     │
         ┌───────────▼────────────────────┐
         │  JwtAuthenticationFilter       │
         │  - Extract token from header   │
         │  - Validate token signature    │
         │  - Check token expiration      │
         └───────────┬────────────────────┘
                     │
   ┌─────────────────┴──────────────────┐
   │                                    │
 Valid                             Invalid
   │                                    │
   │                          ┌────────▼────────┐
   │                          │ Return 401      │
   │                          │ Unauthorized    │
   │                          └─────────────────┘
   │
   ├──────────────────────────────────┐
   │ Load user from SecurityContext   │
   │ (via CustomUserDetailsService)   │
   └──────────────────────────────────┤
                                      │
         ┌────────────────────────────▼───────────┐
         │  Check @PreAuthorize annotation        │
         │  (role-based access control)           │
         └────────────────┬───────────────────────┘
                          │
         ┌────────────────┴─────────────────────┐
         │                                      │
    Authorized                          Not Authorized
         │                                      │
         │                                  ┌───▼────────┐
         │                                  │ Return 403 │
         │                                  │ Forbidden  │
         │                                  └────────────┘
         │
         └──────────────────┐
                            │
         ┌──────────────────▼────────────┐
         │  Process Request              │
         │  (with authentication context)│
         └─────────────────────────────────┘
```

## Design Patterns Used

### 1. **Layered Architecture**
- Separation of concerns
- Independent layer development and testing

### 2. **Repository Pattern**
- Database abstraction
- Query centralization

### 3. **Service Locator Pattern**
- Dependency injection via constructor
- Loose coupling

### 4. **DTO Pattern**
- API-entity separation
- Data transformation

### 5. **Global Exception Handler Pattern**
- Centralized error handling
- Consistent error responses

### 6. **Strategy Pattern**
- Multiple certificate status strategies
- Extensible status handling

## Scalability Considerations

### Horizontal Scaling
- **Stateless Design**: No session state in application
- **Database Connection Pooling**: Configurable pool size
- **Load Balancing**: Application instances can be behind load balancer

### Vertical Scaling
- **Efficient Queries**: Indexed database columns
- **Connection Pooling**: Reduce database connection overhead
- **Caching**: Can be added for frequently accessed data

### Future Enhancements
- Add Redis for caching
- Implement request pagination
- Add query result caching
- Implement background job processing
- Add event streaming

