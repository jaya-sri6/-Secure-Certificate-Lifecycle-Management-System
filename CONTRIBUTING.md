# CONTRIBUTING.md - Contributing Guidelines

## Code of Conduct

We are committed to providing a welcoming and inspiring community. Please read and adhere to our Code of Conduct:

- Be respectful and inclusive
- Welcome different perspectives
- Report unacceptable behavior

## Getting Started

### Development Setup

1. **Clone Repository**
   ```bash
   git clone <repository-url>
   cd "Secure Certificate Lifecycle Management System"
   ```

2. **Install Dependencies**
   ```bash
   mvn clean install
   ```

3. **Setup PostgreSQL**
   ```bash
   # Using Docker
   docker run -d \
     --name cert_db \
     -e POSTGRES_USER=postgres \
     -e POSTGRES_PASSWORD=postgres \
     -e POSTGRES_DB=cert_management_db \
     -p 5432:5432 \
     postgres:15-alpine
   ```

4. **Run Application**
   ```bash
   mvn spring-boot:run
   ```

## Making Changes

### Branch Naming Convention

Use descriptive branch names:
- `feature/certificate-renewal` - New feature
- `fix/jwt-validation-bug` - Bug fix
- `docs/update-readme` - Documentation
- `refactor/simplify-service-layer` - Code refactoring
- `test/add-integration-tests` - Tests

```bash
git checkout -b feature/new-feature
```

### Code Style Guide

#### Java Code Style

**Naming Conventions**:
- Classes: `PascalCase` (e.g., `CertificateService`)
- Methods: `camelCase` (e.g., `issueCertificate()`)
- Constants: `UPPER_CASE` (e.g., `DEFAULT_EXPIRY_DAYS`)
- Variables: `camelCase` (e.g., `certificateId`)

**Code Organization**:

```java
public class CertificateService {
    // 1. Private fields
    private final CertificateRepository repository;
    
    // 2. Constructors
    public CertificateService(CertificateRepository repository) {
        this.repository = repository;
    }
    
    // 3. Public methods
    public CertificateResponseDto issueCertificate(CertificateCreateRequestDto request) {
        // Implementation
    }
    
    // 4. Private helper methods
    private void validateRequest(CertificateCreateRequestDto request) {
        // Implementation
    }
}
```

**Documentation**:

```java
/**
 * Issue a new certificate.
 * 
 * Validates the request, checks for duplicate thumbprints,
 * and creates a new certificate in ACTIVE status.
 * 
 * @param request the certificate creation request
 * @return the issued certificate response
 * @throws CertificateOperationException if validation fails
 */
@Transactional
public CertificateResponseDto issueCertificate(CertificateCreateRequestDto request) {
    // Implementation
}
```

**Formatting**:
- 4-space indentation (not tabs)
- Max line length: 120 characters
- Use curly braces for single-line blocks
- One blank line between methods

### Testing Requirements

#### Unit Tests
- Test business logic in isolation
- Mock external dependencies
- Aim for >80% code coverage

**Example**:
```java
@ExtendWith(MockitoExtension.class)
class CertificateServiceTest {
    @Mock
    private CertificateRepository repository;
    
    @InjectMocks
    private CertificateService service;
    
    @Test
    @DisplayName("Should successfully issue certificate")
    void testIssueCertificate() {
        // Arrange
        when(repository.existsByThumbprint(any())).thenReturn(false);
        
        // Act
        CertificateResponseDto response = service.issueCertificate(request);
        
        // Assert
        assertNotNull(response);
        assertEquals("ACME Corp", response.getOwner());
    }
}
```

#### Integration Tests
- Test component interactions
- Use test containers (H2 in-memory DB)
- Focus on workflows

**Example**:
```java
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CertificateControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void testIssueCertificateEndpoint() throws Exception {
        mockMvc.perform(post("/api/certificates")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated());
    }
}
```

**Run Tests**:
```bash
# All tests
mvn test

# Specific test
mvn test -Dtest=CertificateServiceTest

# With coverage
mvn test jacoco:report
```

### Commit Guidelines

#### Commit Message Format

```
<type>(<scope>): <subject>

<body>

<footer>
```

**Type** (required):
- `feat`: New feature
- `fix`: Bug fix
- `docs`: Documentation
- `style`: Code style changes (no logic change)
- `refactor`: Code refactoring
- `test`: Test additions/modifications
- `chore`: Build, dependencies, tooling

**Scope** (optional):
- `certificate`: Certificate operations
- `auth`: Authentication
- `security`: Security
- `database`: Database
- `api`: API endpoints

**Subject** (required):
- Imperative mood ("add" not "added")
- Lowercase first letter
- No period at end
- Max 50 characters

**Body** (optional):
- Wrap at 72 characters
- Explain what and why, not how
- Reference issues: `Fixes #123`

**Examples**:

```
feat(certificate): add certificate renewal endpoint

Implement PUT /api/certificates/{id}/renew endpoint
to support certificate renewal with new expiry dates.

Fixes #42

---

fix(auth): correct JWT token expiration validation

The token expiration check was using wrong timestamp,
causing premature token invalidation.

Fixes #156

---

docs(readme): update installation instructions

Add missing PostgreSQL setup steps and database creation
commands for clarity.
```

**Commit**:
```bash
git add .
git commit -m "feat(certificate): add renewal endpoint"
```

## Pull Request Process

### Before Submitting PR

1. **Update from main**
   ```bash
   git fetch origin
   git rebase origin/main
   ```

2. **Run all tests**
   ```bash
   mvn clean test
   ```

3. **Check code quality**
   ```bash
   mvn clean verify
   ```

4. **Run application**
   ```bash
   mvn spring-boot:run
   ```

### PR Template

```markdown
## Description
Brief description of changes

## Type of Change
- [ ] New feature
- [ ] Bug fix
- [ ] Documentation update
- [ ] Code refactoring

## Related Issues
Fixes #(issue number)

## Changes Made
- Change 1
- Change 2
- Change 3

## Testing
- [ ] Unit tests added/updated
- [ ] Integration tests added/updated
- [ ] Manual testing performed

## Screenshots (if applicable)
[Add screenshots for UI changes]

## Checklist
- [ ] Code follows style guidelines
- [ ] Self-review completed
- [ ] Comments added for complex logic
- [ ] Documentation updated
- [ ] No breaking changes
- [ ] Tests pass locally
```

### PR Guidelines

1. **Keep PRs Focused**
   - One feature or fix per PR
   - Smaller PRs are easier to review

2. **Clear Description**
   - Explain what changed and why
   - Reference related issues

3. **Meaningful Commits**
   - Logical commit history
   - Clean git log

4. **Code Quality**
   - Follow style guide
   - Add comments for complex logic
   - Remove debug code

5. **Tests Complete**
   - Unit tests
   - Integration tests
   - Existing tests pass

## Code Review Process

### Reviewer Responsibilities
- Check code functionality
- Verify test coverage
- Ensure style compliance
- Validate documentation

### Author Responsibilities
- Respond to comments
- Make requested changes
- Request re-review after changes

## Documentation

### Code Comments
- Explain "why", not "what"
- Use JavaDoc for public APIs
- Keep comments updated

```java
// Good: Explains why
// Using SHA-256 for thumbprint as it's faster than MD5
// and provides better collision resistance
String thumbprint = generateThumbprint(certificateData);

// Bad: Just repeats code
// Generate thumbprint
String thumbprint = generateThumbprint(certificateData);
```

### Update README
- Document new features
- Add new endpoints to API documentation
- Update setup instructions if needed

### CHANGELOG
Keep `CHANGELOG.md` updated:

```markdown
## [Unreleased]

### Added
- Certificate renewal endpoint
- JWT token verification endpoint

### Fixed
- JWT token expiration validation bug

### Changed
- Improved certificate status query performance
```

## Reporting Issues

### Bug Reports
Include:
- Clear description
- Steps to reproduce
- Expected behavior
- Actual behavior
- Environment details
- Screenshots if applicable

### Feature Requests
Include:
- Clear use case
- Expected behavior
- Possible implementation approach
- Related issues/PRs

## Questions?

- Open an issue
- Check documentation
- Review existing discussions
- Contact maintainers

## License

By contributing, you agree that your contributions will be licensed under the same license as the project.

---

Thank you for contributing to the Secure Certificate Lifecycle Management System!

