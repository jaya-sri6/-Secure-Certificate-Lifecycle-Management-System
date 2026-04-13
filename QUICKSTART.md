# QUICKSTART.md - Quick Start Guide

## 🚀 5-Minute Setup

### Prerequisites Check
```bash
# Verify Java 17+
java -version

# Verify Maven 3.8+
mvn -version

# Verify PostgreSQL installed
psql --version
```

### Step 1: Start PostgreSQL
```bash
# Option A: Using Docker (Recommended)
docker run -d \
  --name cert_db \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_DB=cert_management_db \
  -p 5432:5432 \
  postgres:15-alpine

# Option B: Using local PostgreSQL
psql -U postgres -c "CREATE DATABASE cert_management_db;"
```

### Step 2: Initialize Database
```bash
# Connect and run SQL
psql -U postgres -d cert_management_db -f sql/init-db.sql
```

### Step 3: Build Project
```bash
mvn clean install
```

### Step 4: Run Application
```bash
mvn spring-boot:run
```

### Step 5: Access Application
- **API Base**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/v3/api-docs

## 🔐 Test Credentials

### Admin User
- Username: `admin`
- Password: `admin123456`
- Role: ADMIN

### Regular User
- Username: `user1`
- Password: `user12345`
- Role: USER

## 📝 First API Call

### 1. Get Authentication Token

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123456"
  }'
```

**Response**:
```json
{
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "expiresIn": 86400,
    "username": "admin",
    "role": "ADMIN"
  }
}
```

### 2. Issue a Certificate

```bash
curl -X POST http://localhost:8080/api/certificates \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <your-token>" \
  -d '{
    "owner": "ACME Corp",
    "certificateData": "-----BEGIN CERTIFICATE-----\ntest\n-----END CERTIFICATE-----",
    "thumbprint": "abc123def456",
    "issueDate": "2024-01-01T10:00:00",
    "expiryDate": "2025-01-01T10:00:00"
  }'
```

### 3. Retrieve Certificate

```bash
curl -X GET http://localhost:8080/api/certificates/{certificate-id} \
  -H "Authorization: Bearer <your-token>"
```

## 🐳 Docker Option

### Using Docker Compose (Easiest)

```bash
# Start everything
docker-compose up -d

# Check status
docker-compose ps

# View logs
docker-compose logs -f app

# Stop
docker-compose down
```

## 🧪 Run Tests

```bash
# All tests
mvn test

# Specific test
mvn test -Dtest=CertificateServiceTest

# With coverage
mvn test jacoco:report
```

## 📚 Documentation

- **Main README**: Full setup and API documentation
- **ARCHITECTURE.md**: System design and components
- **DEPLOYMENT.md**: Production deployment guide
- **API_COLLECTION.json**: Postman collection for testing
- **PROJECT_SUMMARY.md**: Complete feature list

## ⚙️ Configuration

### Update Database Credentials

Edit `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/cert_management_db
    username: postgres
    password: postgres
```

### Change JWT Secret (Important for Production!)

Edit `src/main/resources/application.yml`:

```yaml
app:
  jwt:
    secret: your-new-secret-minimum-32-characters-long
```

## 🆘 Troubleshooting

### Port 8080 in Use
```bash
# Change port in application.yml
server:
  port: 8081
```

### Database Connection Error
```bash
# Verify PostgreSQL running
psql -U postgres -d cert_management_db

# Check connection settings
# Edit application.yml datasource configuration
```

### Tests Failing
```bash
# Clean and rebuild
mvn clean install

# Run with verbose output
mvn test -X
```

## 📦 Build JAR for Release

```bash
# Build executable JAR
mvn clean package

# Run JAR
java -jar target/cert-lifecycle-management-1.0.0.jar
```

## ✨ Key Features

✅ Certificate Issuance, Renewal, Revocation
✅ JWT-based Authentication
✅ Role-based Authorization (ADMIN/USER)
✅ Comprehensive REST API
✅ PostgreSQL Database
✅ Automatic API Documentation (Swagger)
✅ Exception Handling & Logging
✅ Docker Ready
✅ Production Code Quality

## 🎯 Next Steps

1. Review [README.md](README.md) for complete API documentation
2. Check [ARCHITECTURE.md](ARCHITECTURE.md) for system design
3. Explore [API_COLLECTION.json](API_COLLECTION.json) in Postman
4. Read [DEPLOYMENT.md](DEPLOYMENT.md) for production setup

## 💡 Development Tips

### View Application Logs
```bash
tail -f logs/application.log
```

### Test Admin Operations (Certificate Creation)
```bash
# Login as admin to get token
# Then issue certificates with that token
```

### Test User Read-Only Access
```bash
# Login as user1 to get token
# Try to create certificate (will fail with 403)
# Try to read certificate (will succeed)
```

## 📞 Support

- Check [README.md](README.md) troubleshooting section
- Review [CONTRIBUTING.md](CONTRIBUTING.md) for development guidelines
- Check application logs: `logs/application.log`

## 🎉 You're Ready!

Your **Secure Certificate Lifecycle Management System** is now running!

Start by:
1. Getting a token via `/api/auth/login`
2. Issuing certificates via `/api/certificates`
3. Exploring the Swagger UI at `/swagger-ui.html`

Happy coding! 🚀
