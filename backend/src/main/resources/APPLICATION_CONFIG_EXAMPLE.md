# License Tracker - Application Configuration Example

This file shows how to configure the License Tracker application with API keys and secrets.

## Quick Setup

### Option 1: Environment Variables (Recommended for Production)

Set environment variables before running the application:

```bash
# Linux/macOS
export DB_URL=jdbc:mysql://localhost:3306/license_tracker
export DB_USER=root
export DB_PASSWORD=root
export GROQ_API_KEY=your-groq-api-key
export GEMINI_API_KEY=your-gemini-api-key
export MAIL_USERNAME=your-email@gmail.com
export MAIL_PASSWORD=your-app-password
export TRUSTSTORE_PATH=/path/to/groq-truststore.jks
export TRUSTSTORE_PASSWORD=changeit

# Windows (PowerShell)
$env:DB_URL="jdbc:mysql://localhost:3306/license_tracker"
$env:DB_USER="root"
$env:DB_PASSWORD="root"
$env:GROQ_API_KEY="your-groq-api-key"
$env:GEMINI_API_KEY="your-gemini-api-key"
$env:MAIL_USERNAME="your-email@gmail.com"
$env:MAIL_PASSWORD="your-app-password"
```

### Option 2: Environment File (.env.local)

Create `backend/src/main/resources/.env.local` (ignored by git):

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/license_tracker
spring.datasource.username=root
spring.datasource.password=root

# AI API Keys
groq.api.key=gsk_XXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX
gemini.api.key=AIzaSyXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXXX

# SSL/TLS for Groq
javax.net.ssl.trustStore=D:/path/to/groq-truststore.jks
javax.net.ssl.trustStorePassword=changeit

# Email Configuration
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
```

### Option 3: application-dev.properties

Create `backend/src/main/resources/application-dev.properties` for development:

```properties
# Development Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/license_tracker
spring.datasource.username=root
spring.datasource.password=root
spring.jpa.hibernate.ddl-auto=update

# AI APIs
groq.api.key=your-groq-api-key
gemini.api.key=your-gemini-api-key

# Email
spring.mail.username=dev-email@gmail.com
spring.mail.password=dev-app-password
```

Then run with: `mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"`

---

## Getting API Keys

### 1. Google Gemini API

1. Visit: https://aistudio.google.com
2. Click "Get API Key"
3. Create new API key
4. Copy and configure in your environment

**Format:** Starts with `AIzaSy` followed by alphanumeric characters

### 2. Groq LLaMA API

1. Visit: https://console.groq.com
2. Sign up / Log in
3. Go to API Keys section
4. Create new API key
5. Copy and configure in your environment

**Format:** Starts with `gsk_` followed by alphanumeric characters

**SSL Configuration:**
- Generate SSL truststore for HTTPS
- Or disable SSL verification for development

### 3. Gmail App Password

1. Enable 2-Step Verification: https://myaccount.google.com/security
2. Go to App Passwords: https://myaccount.google.com/apppasswords
3. Create app password for "Mail" and "Windows Computer"
4. Use the generated 16-character password

---

## Development Setup

### For Local Development with Secrets

```bash
# Create .env.local in backend directory
cd backend/src/main/resources
echo "groq.api.key=YOUR_KEY_HERE" > .env.local
echo "gemini.api.key=YOUR_KEY_HERE" >> .env.local
echo "spring.mail.password=YOUR_PASSWORD_HERE" >> .env.local

# Run application
mvn spring-boot:run
```

### Database Configuration

```properties
# Default (uses root:root)
spring.datasource.url=jdbc:mysql://localhost:3306/license_tracker
spring.datasource.username=root
spring.datasource.password=root

# Custom configuration
spring.datasource.url=jdbc:mysql://localhost:3306/license_tracker
spring.datasource.username=prod_user
spring.datasource.password=secure_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

### Email Configuration

```properties
# Gmail (Recommended for testing)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-16-char-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# Other SMTP Providers
spring.mail.host=smtp.outlook.com
spring.mail.port=587
spring.mail.username=your-email@outlook.com
spring.mail.password=your-password
```

---

## Production Deployment

### Best Practices

1. **Never commit secrets to git** ✅ (Using placeholders)
2. **Use environment variables** for sensitive data
3. **Use secrets management tools:**
   - AWS Secrets Manager
   - Azure Key Vault
   - HashiCorp Vault
   - GitHub Secrets (for CI/CD)

### Example for Docker/Kubernetes

```bash
# Pass secrets as environment variables
docker run -e GROQ_API_KEY=gsk_XXX \
           -e GEMINI_API_KEY=AIzaSyXXX \
           -e MAIL_PASSWORD=app-password \
           license-tracker-backend:latest
```

### GitHub Actions CI/CD

```yaml
# .github/workflows/deploy.yml
env:
  DB_PASSWORD: ${{ secrets.DB_PASSWORD }}
  GROQ_API_KEY: ${{ secrets.GROQ_API_KEY }}
  GEMINI_API_KEY: ${{ secrets.GEMINI_API_KEY }}
  MAIL_PASSWORD: ${{ secrets.MAIL_PASSWORD }}
```

---

## .gitignore Pattern

The project's `.gitignore` already excludes:

```
.env
.env.local
.env.*.local
*.key
*.pem
*.jks
application-dev.properties
application-prod.properties
```

So your secrets are safe even if you accidentally create these files!

---

## Testing

### Run with Test Configuration

```bash
# Create application-test.properties
cd backend/src/main/resources
cp application.properties application-test.properties

# Update test configuration
spring.datasource.url=jdbc:mysql://localhost:3306/license_tracker_test
groq.api.key=test-key
gemini.api.key=test-key

# Run tests
mvn test -Dspring.profiles.active=test
```

---

## Security Checklist

- ✅ No API keys in application.properties
- ✅ No database passwords hardcoded
- ✅ No email passwords exposed
- ✅ Placeholders with environment variable fallbacks
- ✅ .gitignore prevents accidental commits
- ✅ Example file for developers

---

## Support

For detailed configuration, see:
- [Backend README](../../backend/README.md#configuration)
- [Root README](../../README.md#configuration)

---

**Last Updated:** January 19, 2026
**Project:** License Tracker
