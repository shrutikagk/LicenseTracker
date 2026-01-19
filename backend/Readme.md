# Backend Documentation - License Tracker

**Spring Boot REST API for enterprise license and device management system.**

[![Java](https://img.shields.io/badge/Java-17-orange)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.0-green)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.x-lightblue)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-brightgreen)](../LICENSE)

---

## 📋 Table of Contents

- [Overview](#overview)
- [Prerequisites](#prerequisites)
- [Setup & Installation](#setup--installation)
- [Configuration](#configuration)
- [Database Schema](#database-schema)
- [Authentication & Authorization](#authentication--authorization)
- [REST API Endpoints](#rest-api-endpoints)
- [AI Integration](#ai-integration)
- [Audit Logging](#audit-logging)
- [Email Alerts](#email-alerts)
- [Reporting](#reporting)
- [Error Handling](#error-handling)
- [Deployment](#deployment)
- [Troubleshooting](#troubleshooting)

---

## Overview

The License Tracker backend is a Spring Boot 4.0.0 application providing:
- **RESTful API** for license, device, user, and assignment management
- **JWT Authentication** with 24-hour token expiration
- **Role-Based Access Control** (ADMIN, USER, AUDITOR)
- **Comprehensive Audit Logging** for compliance tracking
- **AI Integration** with Google Gemini and Groq LLaMA
- **Email Alerts** for license expiry notifications
- **PDF Report Generation** for compliance and usage reports
- **Swagger Documentation** for interactive API exploration

---

## Prerequisites

### System Requirements
- **Java 17+** (JDK installation required)
- **MySQL 8.x** (running and accessible)
- **Maven 3.8+** (for building)
- **Git** (for version control)

### Environment Setup
```bash
# Verify Java installation
java -version
# Output: java version "17" or higher

# Verify Maven installation
mvn --version
# Output: Maven 3.8.x or higher

# Verify MySQL is running
mysql -u root -p
# Enter password and verify connection
```

---

## Setup & Installation

### 1. Clone the Repository

```bash
git clone <repository-url>
cd License_Tracker/backend
```

### 2. Configure Database

**Create MySQL Database:**
```bash
mysql -u root -p
```

```sql
-- Create database
CREATE DATABASE license_tracker CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Verify creation
SHOW DATABASES;

-- Exit MySQL
EXIT;
```

### 3. Configure Application Properties

Edit `src/main/resources/application.properties`:

```properties
# ==================== DATABASE ====================
spring.datasource.url=jdbc:mysql://localhost:3306/license_tracker
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# ==================== JPA/HIBERNATE ====================
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
spring.jpa.properties.hibernate.format_sql=false

# ==================== SERVER ====================
server.port=7000
server.servlet.context-path=/

# ==================== LOGGING ====================
logging.level.root=INFO
logging.level.com.prodapt.License_Tracker=DEBUG

# ==================== AI APIS ====================
# Google Gemini
gemini.api.key=YOUR_GEMINI_API_KEY
gemini.api.model=gemini-2.5-flash-lite

# Groq LLaMA
groq.api.key=YOUR_GROQ_API_KEY
groq.api.model=llama3-70b-8192
groq.ssl.truststore.path=/path/to/groq-truststore.jks

# ==================== EMAIL ====================
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=YOUR_EMAIL@gmail.com
spring.mail.password=YOUR_APP_PASSWORD
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true

# ==================== CORS ====================
cors.allowed.origins=http://localhost:3000,http://localhost:5173,http://localhost:*

# ==================== JWT ====================
jwt.secret=your-secret-key-change-in-production
jwt.expiration=86400000
```

### 4. Build the Application

```bash
# Clean and build
mvn clean install
```

### 5. Run the Application

```bash
# Option 1: Using Maven
mvn spring-boot:run

# Option 2: Run built JAR
java -jar target/License_Tracker-0.0.1-SNAPSHOT.jar
```

**Expected Output:**
```
...
License_Tracker Application started on port(s): 7000
Application is ready to receive requests.
...
```

### 6. Verify Installation

```bash
# Test health endpoint
curl http://localhost:7000/api/auth/health

# View Swagger UI
# Open in browser: http://localhost:7000/swagger-ui/
```

---

## Configuration

### Security Configuration

**JWT Token Settings:**
```properties
jwt.secret=change-this-in-production-use-strong-key
jwt.expiration=86400000  # 24 hours in milliseconds
```

**CORS Configuration:**
- By default allows: `http://localhost:*`
- Update `cors.allowed.origins` for production
- Frontend must be in allowed origins list

**Password Encoding:**
- Uses BCryptPasswordEncoder
- Strength factor: 10 (default)

### AI API Configuration

**For Google Gemini:**
1. Create account at [Google AI Studio](https://aistudio.google.com)
2. Generate API key
3. Add to `application.properties`:
   ```properties
   gemini.api.key=YOUR_API_KEY
   ```

**For Groq LLaMA:**
1. Sign up at [Groq Console](https://console.groq.com)
2. Generate API key
3. Add to `application.properties`:
   ```properties
   groq.api.key=YOUR_API_KEY
   ```

### Email Configuration

**Using Gmail:**
1. Enable 2-Step Verification in Gmail
2. Create App Password (not regular password)
3. Add to `application.properties`:
   ```properties
   spring.mail.username=your-email@gmail.com
   spring.mail.password=your-app-password
   ```

---

## Database Schema

### Entity Relationship Diagram

```
┌─────────────────┐           ┌──────────────────┐
│     users       │           │     devices      │
├─────────────────┤           ├──────────────────┤
│ id (PK)         │           │ device_id (PK)   │
│ username (UQ)   │           │ ip_address (UQ)  │
│ password        │           │ type             │
│ role (ENUM)     │           │ location         │
│ enabled         │           │ model            │
│ created_at      │           │ status (ENUM)    │
└─────────────────┘           │ lifecycle_note   │
                              │ created_at       │
                              └──────────────────┘
                                      △
                                      │ (FK)
                              ┌───────┴────────┐
                              │                │
                        ┌─────────────────────────┐
                        │   device_licenses       │
                        ├─────────────────────────┤
                        │ id (PK)                 │
                        │ device_id (FK)          │
                        │ license_id (FK)         │
                        │ assigned_at             │
                        │ released_at             │
                        │ status (ENUM)           │
                        └─────────────────────────┘
                                      │ (FK)
                                      │
                              ┌───────▼──────────┐
                              │    licenses      │
                              ├──────────────────┤
                              │ license_id (PK)  │
                              │ license_key (UQ) │
                              │ vendor_name      │
                              │ software_name    │
                              │ license_type     │
                              │ valid_from       │
                              │ valid_to         │
                              │ max_usage        │
                              │ current_usage    │
                              │ status (ENUM)    │
                              └──────────────────┘

┌──────────────────────┐
│    audit_logs        │
├──────────────────────┤
│ log_id (PK)          │
│ user_id (FK)         │
│ username             │
│ entity_type (ENUM)   │
│ entity_id            │
│ action (ENUM)        │
│ timestamp            │
│ details (JSON)       │
│ ip_address           │
└──────────────────────┘
```

### Table Definitions

#### users
```sql
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(255) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  role ENUM('ADMIN', 'USER', 'AUDITOR') DEFAULT 'USER',
  enabled BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

#### devices
```sql
CREATE TABLE devices (
  device_id VARCHAR(30) PRIMARY KEY,
  ip_address VARCHAR(255) UNIQUE NOT NULL,
  type VARCHAR(255) NOT NULL,
  location VARCHAR(255) NOT NULL,
  model VARCHAR(255),
  status ENUM('ACTIVE', 'MAINTENANCE', 'OBSOLETE', 'DECOMMISSIONED') DEFAULT 'ACTIVE',
  lifecycle_note TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

#### licenses
```sql
CREATE TABLE licenses (
  license_id VARCHAR(255) PRIMARY KEY,
  license_key VARCHAR(255) UNIQUE NOT NULL,
  vendor_name VARCHAR(255),
  software_name VARCHAR(255),
  license_type ENUM('PER_DEVICE', 'CONCURRENT'),
  valid_from DATE,
  valid_to DATE,
  max_usage INT,
  current_usage INT DEFAULT 0,
  status ENUM('ACTIVE', 'EXPIRED', 'REVOKED') DEFAULT 'ACTIVE',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

#### device_licenses (Assignment Table)
```sql
CREATE TABLE device_licenses (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  device_id VARCHAR(30) NOT NULL,
  license_id VARCHAR(255) NOT NULL,
  assigned_at TIMESTAMP NOT NULL,
  released_at TIMESTAMP,
  status ENUM('ACTIVE', 'RELEASED') DEFAULT 'ACTIVE',
  FOREIGN KEY (device_id) REFERENCES devices(device_id) ON DELETE CASCADE,
  FOREIGN KEY (license_id) REFERENCES licenses(license_id) ON DELETE CASCADE,
  UNIQUE KEY unique_active_assignment (device_id, license_id, status)
);
```

#### audit_logs
```sql
CREATE TABLE audit_logs (
  log_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT,
  username VARCHAR(255),
  entity_type ENUM('DEVICE', 'LICENSE', 'USER', 'ASSIGNMENT'),
  entity_id VARCHAR(255),
  action ENUM('CREATE', 'UPDATE', 'DELETE'),
  timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  details LONGTEXT,
  ip_address VARCHAR(255),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
  INDEX idx_timestamp (timestamp),
  INDEX idx_entity (entity_type, entity_id),
  INDEX idx_user (user_id)
);
```

---

## Authentication & Authorization

### JWT Token Structure

```
Header: {
  "alg": "HS256",
  "typ": "JWT"
}

Payload: {
  "sub": "username",
  "role": "ADMIN",
  "iat": 1705696800000,
  "exp": 1705783200000
}
```

### Authentication Flow

**Step 1: Login Request**
```bash
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**Step 2: Successful Response**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "admin",
  "role": "ADMIN",
  "message": "Login successful"
}
```

**Step 3: Use in Requests**
```bash
GET /api/licenses
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### Role-Based Authorization

| Role | License | Device | User | Assignment | Audit | Reports |
|------|---------|--------|------|------------|-------|---------|
| **ADMIN** | CRUD | CRUD | CRUD | CRUD | Read | Generate |
| **USER** | CR* | CR* | - | CRUD | Own Only | - |
| **AUDITOR** | Read | Read | - | Read | Read All | Generate |

*CR = Create, Read; Update/Delete only own records

### Default Credentials (Development)

```
Username: admin
Password: admin123
Role: ADMIN
```

⚠️ **Important**: Delete or change these credentials in production!

---

## REST API Endpoints

### 1. Authentication Controller (`/api/auth`)

#### Login
```bash
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}

# Response (200 OK)
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "admin",
  "role": "ADMIN",
  "message": "Login successful"
}
```

#### Health Check
```bash
GET /api/auth/health

# Response (200 OK)
{
  "status": "UP",
  "message": "Application is running"
}
```

---

### 2. License Controller (`/api/licenses`)

#### Get All Licenses
```bash
GET /api/licenses
Authorization: Bearer <token>

# Response (200 OK)
[
  {
    "licenseId": "LIC-001",
    "licenseKey": "ABCD-EFGH-IJKL",
    "vendorName": "Microsoft",
    "softwareName": "Office 365",
    "licenseType": "PER_DEVICE",
    "validFrom": "2025-01-01",
    "validTo": "2026-01-01",
    "maxUsage": 50,
    "currentUsage": 35,
    "status": "ACTIVE"
  }
]
```

#### Get License by ID
```bash
GET /api/licenses/{licenseId}
Authorization: Bearer <token>

# Response (200 OK)
{
  "licenseId": "LIC-001",
  "licenseKey": "ABCD-EFGH-IJKL",
  "vendorName": "Microsoft",
  "softwareName": "Office 365",
  "licenseType": "PER_DEVICE",
  "validFrom": "2025-01-01",
  "validTo": "2026-01-01",
  "maxUsage": 50,
  "currentUsage": 35,
  "status": "ACTIVE"
}
```

#### Create License
```bash
POST /api/licenses
Authorization: Bearer <token>
Content-Type: application/json
# Required role: ADMIN or USER

{
  "licenseKey": "NEW-WXYZ-1234",
  "vendorName": "Adobe",
  "softwareName": "Creative Cloud",
  "licenseType": "PER_DEVICE",
  "validFrom": "2025-02-01",
  "validTo": "2026-02-01",
  "maxUsage": 100
}

# Response (201 Created)
{
  "licenseId": "LIC-002",
  "message": "License created successfully"
}
```

#### Update License
```bash
PUT /api/licenses/{licenseId}
Authorization: Bearer <token>
Content-Type: application/json

{
  "validTo": "2027-02-01",
  "maxUsage": 120
}

# Response (200 OK)
{
  "message": "License updated successfully"
}
```

#### Delete License
```bash
DELETE /api/licenses/{licenseId}
Authorization: Bearer <token>

# Response (200 OK)
{
  "message": "License deleted successfully"
}
```

---

### 3. Device Controller (`/api/devices`)

#### Get All Devices
```bash
GET /api/devices
Authorization: Bearer <token>

# Response (200 OK)
[
  {
    "deviceId": "DEV-001",
    "ipAddress": "192.168.1.100",
    "type": "Laptop",
    "location": "Office-A",
    "model": "Dell XPS 15",
    "status": "ACTIVE"
  }
]
```

#### Get Device by ID
```bash
GET /api/devices/{deviceId}
Authorization: Bearer <token>
```

#### Create Device
```bash
POST /api/devices
Authorization: Bearer <token>
Content-Type: application/json

{
  "ipAddress": "192.168.1.101",
  "type": "Desktop",
  "location": "Office-B",
  "model": "HP ProDesk 600"
}

# Response (201 Created)
{
  "deviceId": "DEV-002",
  "message": "Device created successfully"
}
```

#### Update Device
```bash
PUT /api/devices/{deviceId}
Authorization: Bearer <token>
Content-Type: application/json

{
  "status": "MAINTENANCE",
  "lifecycleNote": "Scheduled maintenance"
}

# Response (200 OK)
{
  "message": "Device updated successfully"
}
```

#### Delete Device
```bash
DELETE /api/devices/{deviceId}
Authorization: Bearer <token>

# Response (200 OK)
{
  "message": "Device deleted successfully"
}
```

---

### 4. Assignment Controller (`/api/assignments`)

#### Assign License to Device
```bash
POST /api/assignments
Authorization: Bearer <token>
Content-Type: application/json

{
  "deviceId": "DEV-001",
  "licenseId": "LIC-001"
}

# Response (201 Created)
{
  "id": 1,
  "deviceId": "DEV-001",
  "licenseId": "LIC-001",
  "status": "ACTIVE",
  "message": "License assigned successfully"
}
```

#### Release License
```bash
PUT /api/assignments/{assignmentId}/release
Authorization: Bearer <token>

# Response (200 OK)
{
  "id": 1,
  "status": "RELEASED",
  "message": "License released successfully"
}
```

#### Get All Assignments
```bash
GET /api/assignments
Authorization: Bearer <token>

# Response (200 OK)
[...]
```

#### Delete Assignment
```bash
DELETE /api/assignments/{assignmentId}
Authorization: Bearer <token>

# Response (200 OK)
{
  "message": "Assignment deleted successfully"
}
```

---

### 5. User Controller (`/api/users`)

#### Get All Users
```bash
GET /api/users
Authorization: Bearer <token>
# Required role: ADMIN

# Response (200 OK)
[
  {
    "id": 1,
    "username": "admin",
    "role": "ADMIN",
    "enabled": true
  }
]
```

#### Create User
```bash
POST /api/users
Authorization: Bearer <token>
# Required role: ADMIN

{
  "username": "newuser",
  "password": "securePassword123",
  "role": "AUDITOR"
}

# Response (201 Created)
{
  "id": 3,
  "username": "newuser",
  "role": "AUDITOR",
  "message": "User created successfully"
}
```

#### Update User Role
```bash
PUT /api/users/{userId}
Authorization: Bearer <token>
# Required role: ADMIN

{
  "role": "ADMIN"
}

# Response (200 OK)
{
  "message": "User updated successfully"
}
```

#### Delete User
```bash
DELETE /api/users/{userId}
Authorization: Bearer <token>
# Required role: ADMIN

# Response (200 OK)
{
  "message": "User deleted successfully"
}
```

---

### 6. Audit Log Controller (`/api/audit`)

#### Get All Audit Logs
```bash
GET /api/audit
Authorization: Bearer <token>
# Required role: ADMIN or AUDITOR

# Response (200 OK)
[
  {
    "logId": 1,
    "userId": 1,
    "username": "admin",
    "entityType": "LICENSE",
    "entityId": "LIC-001",
    "action": "CREATE",
    "timestamp": "2025-01-15T10:30:00",
    "details": {...},
    "ipAddress": "192.168.1.50"
  }
]
```

#### Filter by User
```bash
GET /api/audit/user/{username}
Authorization: Bearer <token>
# Required role: ADMIN or AUDITOR
```

#### Filter by Entity Type
```bash
GET /api/audit/entity?type=DEVICE
Authorization: Bearer <token>
# Valid types: DEVICE, LICENSE, USER, ASSIGNMENT
```

#### Filter by Action
```bash
GET /api/audit/action?action=UPDATE
Authorization: Bearer <token>
# Valid actions: CREATE, UPDATE, DELETE
```

---

### 7. Alert Controller (`/api/alerts`)

#### Send Expiry Alerts
```bash
POST /api/alerts/send-expiry
Authorization: Bearer <token>
Content-Type: application/json
# Required role: ADMIN

{
  "daysUntilExpiry": 30
}

# Response (200 OK)
{
  "sentCount": 5,
  "message": "5 alert emails sent"
}
```

---

### 8. Report Controller (`/api/reports`)

#### Generate License Expiry Report
```bash
GET /api/reports/license-expiry
Authorization: Bearer <token>

# Response (200 OK) - PDF file
```

#### Generate License Usage Report
```bash
GET /api/reports/license-usage
Authorization: Bearer <token>

# Response (200 OK) - PDF file
```

#### Generate Device-License Mapping Report
```bash
GET /api/reports/device-license-mapping
Authorization: Bearer <token>

# Response (200 OK) - PDF file
```

#### Generate Audit Trail Report
```bash
GET /api/reports/audit-trail
Authorization: Bearer <token>

# Response (200 OK) - PDF file
```

---

### 9. Dashboard Controller (`/api/dashboard`)

#### Get Dashboard Metrics
```bash
GET /api/dashboard/metrics
Authorization: Bearer <token>

# Response (200 OK)
{
  "totalDevices": 50,
  "totalLicenses": 75,
  "expiringLicenses": 12,
  "activeAssignments": 65
}
```

---

### 10. AI Query Controller (`/api/ai`)

#### Submit AI Query
```bash
POST /api/ai/query
Authorization: Bearer <token>
Content-Type: application/json

{
  "prompt": "Show licenses expiring in the next 30 days"
}

# Response (200 OK)
{
  "intent": "EXPIRING_LICENSES",
  "summary": "You have 5 licenses expiring within the next 30 days...",
  "data": [...],
  "recommendations": [...]
}
```

**Supported Intents:**
- LICENSE_SUMMARY
- EXPIRING_LICENSES
- RENEWAL_FORECAST
- NON_COMPLIANT_DEVICES
- LICENSE_USAGE
- DEVICE_RISK
- TRAINING_CHECKLIST
- UNKNOWN

---

## AI Integration

### Google Gemini Configuration

**Model:** `gemini-2.5-flash-lite`

**Setup:**
1. Visit [Google AI Studio](https://aistudio.google.com)
2. Generate API key
3. Add to configuration

### Groq LLaMA Configuration

**Model:** `llama3-70b-8192`

**Setup:**
1. Visit [Groq Console](https://console.groq.com)
2. Generate API key
3. Add to configuration

### Intent Resolution

The system analyzes user queries and maps them to 8 intent types. Based on intent, it retrieves relevant data and uses AI to generate insights and recommendations.

---

## Audit Logging

### What Gets Logged

Every CRUD operation is automatically logged with:
- User ID and username
- Entity type and ID
- Action (CREATE, UPDATE, DELETE)
- Timestamp and IP address
- Operation details

### Querying Audit Logs

```bash
# All changes to a specific license
GET /api/audit/entity/LIC-001

# All actions by a user
GET /api/audit/user/admin

# All deletions
GET /api/audit/action?action=DELETE

# Logs from date range
GET /api/audit/date-range?startDate=2025-01-01&endDate=2025-01-31
```

---

## Email Alerts

### Alert Configuration

**Gmail Setup:**
1. Enable 2-Step Verification
2. Generate app password
3. Add to `application.properties`

**Alert Types:**
- License expiry notifications (configurable days)
- Renewal reminders
- Assignment notifications

---

## Reporting

### Report Types

1. **License Expiry Report** - Licenses expiring within X days
2. **License Usage Report** - Current vs. maximum usage
3. **Device-License Mapping** - Complete assignment list
4. **Audit Trail Report** - Change history

### Generating Reports

All reports are generated as PDF files and can be downloaded via the API.

---

## Error Handling

### HTTP Status Codes

| Code | Meaning |
|------|---------|
| 200 | OK |
| 201 | Created |
| 400 | Bad Request |
| 401 | Unauthorized |
| 403 | Forbidden |
| 404 | Not Found |
| 500 | Server Error |

### Error Response Format

```json
{
  "status": 400,
  "message": "Validation failed",
  "errors": [
    {
      "field": "licenseKey",
      "message": "must not be blank"
    }
  ],
  "timestamp": "2025-01-15T14:30:00"
}
```

---

## Deployment

### Production Checklist

- [ ] Change JWT secret in `application.properties`
- [ ] Use externalized configuration
- [ ] Update database credentials securely
- [ ] Configure proper CORS origins
- [ ] Remove/disable default admin user
- [ ] Enable HTTPS for all communication
- [ ] Configure firewall rules
- [ ] Set up database backups
- [ ] Configure logging
- [ ] Set up monitoring and alerting

### Docker Deployment

```dockerfile
FROM openjdk:17-slim
WORKDIR /app
COPY target/License_Tracker-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 7000
ENTRYPOINT ["java", "-jar", "app.jar"]
```

---

## Troubleshooting

### Backend Won't Start

**Port 7000 already in use:**
```bash
# Windows
netstat -ano | findstr :7000

# Change port in application.properties
server.port=7001
```

**Database connection failed:**
- Verify MySQL is running
- Check connection credentials
- Ensure database exists

### Authentication Issues

**401 Unauthorized:**
- Verify JWT token is included in Authorization header
- Check token hasn't expired (24 hours)
- Format: `Authorization: Bearer <token>`

**Default credentials don't work:**
- Check DataInitializer is running on startup
- Manually create admin user if needed

### AI Integration Issues

**Empty responses:**
- Verify API keys are configured
- Check API quotas
- Review logs for errors

---

## API Documentation

### Interactive Swagger UI
```
http://localhost:7000/swagger-ui/
```

### OpenAPI JSON Specification
```
http://localhost:7000/v3/api-docs/
```

---

## Support

For detailed information, see the [root README](../README.md).

Contact: Shrutika GK (shrutikagk@prodapt.com)
