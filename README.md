# License Tracker

**Enterprise-grade application for managing software licenses and network devices with compliance tracking, audit logging, and AI-powered insights.**

[![Java](https://img.shields.io/badge/Java-17-orange)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.0-green)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-19.2.0-blue)](https://react.dev)
[![MySQL](https://img.shields.io/badge/MySQL-8.x-lightblue)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-brightgreen)](LICENSE)

---

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Project Structure](#project-structure)
- [Quick Start](#quick-start)
- [Architecture](#architecture)
- [Configuration](#configuration)
- [Documentation](#documentation)
- [Troubleshooting](#troubleshooting)
- [Support](#support)

---

## Overview

**License Tracker** is a centralized platform designed for enterprises to:
- 📊 **Track & manage** software licenses across the organization
- 💻 **Monitor devices** and license assignments
- ✅ **Ensure compliance** with licensing agreements
- 📝 **Audit all changes** for regulatory requirements
- 🤖 **Gain insights** through AI-powered natural language queries
- 📧 **Receive alerts** for expiring licenses

### Key Use Cases
- **IT Administrators**: Track licenses, manage device-license mappings, prevent compliance violations
- **Finance Teams**: Monitor license costs, plan renewals, optimize spending
- **Compliance Officers**: Generate audit reports, track change history, verify license legality
- **Auditors**: Review detailed logs, generate compliance reports, ensure regulations are met

---

## Features

### 🔐 **Authentication & Authorization**
- JWT-based stateless authentication with 24-hour token expiration
- Role-based access control (ADMIN, USER, AUDITOR)
- Bcrypt password hashing for security
- Method-level authorization on all endpoints

### 📊 **License Management**
- Create, read, update, delete licenses
- Track license type (PER_DEVICE, CONCURRENT)
- Monitor validity dates and usage quotas
- Automatic expiry tracking and alerts

### 💾 **Device Management**
- Register and track network devices
- Monitor device status (ACTIVE, MAINTENANCE, OBSOLETE, DECOMMISSIONED)
- Store device metadata (IP, type, location, model)
- Bulk operations support

### 🔗 **License Assignment**
- Assign licenses to devices with validation
- Release licenses and track assignment history
- Prevent over-allocation with usage limits
- Device-to-license mapping with compliance checks

### 📋 **User Management**
- Create users with role assignment (ADMIN only)
- Manage user roles and permissions
- Delete users and audit access
- User activity tracking

### 📝 **Audit Logging**
- Comprehensive audit trail of all CRUD operations
- Capture timestamps, user, action, entity, and IP address
- Filter logs by user, entity type, action, date range
- Regulatory compliance ready

### 🚨 **Alerts & Notifications**
- Email alerts for expiring licenses
- Configurable notification thresholds
- Scheduled alert processing
- Audit trail of sent notifications

### 📄 **Reporting**
- License expiry reports (PDF)
- License usage reports (PDF)
- Device-license mapping reports (PDF)
- Audit trail reports (PDF)
- On-demand report generation and download

### 🤖 **AI Assistant**
- Natural language query interface
- Integration with Google Gemini and Groq APIs
- Intent resolution for 8 different query types
- Smart recommendations and insights
- License renewal forecasting

### 📊 **Dashboard**
- Real-time metrics (device count, license count, expiring licenses)
- Quick access to critical information
- Expiring licenses table
- System health status

---

## Tech Stack

### Backend
| Component | Technology | Version |
|-----------|-----------|---------|
| Framework | Spring Boot | 4.0.0 |
| Language | Java | 17 |
| Database | MySQL | 8.x |
| ORM | Spring Data JPA + Hibernate | Latest |
| Security | Spring Security + JWT | 0.11.5 |
| API Docs | Springdoc OpenAPI | Latest |
| PDF Generation | OpenPDF | 1.3.30 |
| Build Tool | Maven | 3.8+ |

### Frontend
| Component | Technology | Version |
|-----------|-----------|---------|
| Framework | React | 19.2.0 |
| Build Tool | Vite | 7.2.4 |
| Routing | React Router DOM | 6.30.2 |
| HTTP Client | Axios | 1.13.2 |
| Icons | Lucide React | 0.562.0 |
| Code Quality | ESLint | 9.39.1 |

### Infrastructure
- **Database**: MySQL 8.x running on localhost:3306
- **Backend Server**: Spring Boot on localhost:7000
- **Frontend Dev Server**: Vite on localhost:5173
- **External APIs**: Google Gemini, Groq LLaMA, Gmail SMTP

---

## Project Structure

```
License_Tracker/
├── backend/                          # Spring Boot Application
│   ├── src/
│   │   ├── main/java/com/prodapt/License_Tracker/
│   │   │   ├── LicenseTrackerApplication.java     # Main entry point
│   │   │   ├── AI/                                # AI integration
│   │   │   │   ├── AIIntentResolver.java
│   │   │   │   ├── AIPromptRouter.java
│   │   │   │   ├── GeminiClient.java
│   │   │   │   └── GroqClient.java
│   │   │   ├── Audit/                             # Audit logging
│   │   │   │   ├── AuditAspect.java
│   │   │   │   ├── AuditService.java
│   │   │   │   └── AuditServiceImpl.java
│   │   │   ├── Config/                            # Configuration
│   │   │   │   ├── AppConfig.java
│   │   │   │   ├── DataInitializer.java
│   │   │   │   ├── SwaggerConfig.java
│   │   │   │   └── WebConfig.java
│   │   │   ├── Controller/                        # REST controllers
│   │   │   ├── DTO/                               # Data transfer objects
│   │   │   ├── Entity/                            # JPA entities
│   │   │   ├── Exception/                         # Custom exceptions
│   │   │   ├── Mapper/                            # Entity-DTO mappers
│   │   │   ├── Repository/                        # Spring Data repositories
│   │   │   ├── Security/                          # Security config
│   │   │   ├── Service/                           # Business logic
│   │   │   ├── ServiceImpl/                        # Service implementations
│   │   │   └── Util/                              # Utility classes
│   │   └── resources/
│   │       ├── application.properties              # Config & credentials
│   │       ├── static/                             # Static assets
│   │       └── templates/                          # Email templates
│   ├── pom.xml                      # Maven dependencies
│   ├── mvnw / mvnw.cmd              # Maven wrapper
│   ├── README.md                    # Backend documentation
│   └── target/                      # Build artifacts
│
├── frontend/                        # React Application
│   ├── license-tracker-frontend/
│   │   ├── src/
│   │   │   ├── App.jsx              # Root component
│   │   │   ├── main.jsx             # Entry point
│   │   │   ├── api/
│   │   │   │   ├── aiApi.js         # AI endpoint wrapper
│   │   │   │   └── axiosConfig.js   # Axios configuration
│   │   │   ├── components/          # Reusable components
│   │   │   │   ├── ErrorBoundary.jsx
│   │   │   │   ├── Navbar.jsx
│   │   │   │   ├── Sidebar.jsx
│   │   │   │   └── ...
│   │   │   ├── layouts/             # Layout components
│   │   │   │   └── MainLayouts.jsx
│   │   │   ├── pages/               # Page components
│   │   │   │   ├── Dashboard.jsx
│   │   │   │   ├── Licenses.jsx
│   │   │   │   ├── Devices.jsx
│   │   │   │   ├── AI.jsx
│   │   │   │   └── ...
│   │   │   ├── styles/              # CSS styles
│   │   │   └── utils/               # Utility functions
│   │   │       └── auth.js          # Auth helpers
│   │   ├── vite.config.js           # Vite configuration
│   │   ├── package.json             # Dependencies
│   │   ├── README.md                # Frontend documentation
│   │   └── index.html               # HTML template
│   └── package.json
│
├── README.md                        # This file
├── HELP.md                          # Additional help
└── Readme.md                        # Project notes

```

---

## Quick Start

### Prerequisites
- **Java 17+** installed
- **MySQL 8.x** running and accessible
- **Node.js 16+** and **npm 8+** installed
- **Git** for version control

### 1. Clone & Setup Database

```bash
# Clone repository
git clone <repository-url>
cd License_Tracker

# Create MySQL database
mysql -u root -p
> CREATE DATABASE license_tracker CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
> EXIT;
```

### 2. Backend Setup

```bash
cd backend

# Configure database connection in src/main/resources/application.properties
# Update: spring.datasource.username, spring.datasource.password

# Build and run
mvn clean install
mvn spring-boot:run

# Server starts on http://localhost:7000
# Default credentials: admin / admin123 (development only)
```

### 3. Frontend Setup

```bash
cd frontend/license-tracker-frontend

# Install dependencies
npm install

# Start development server
npm run dev

# Frontend available at http://localhost:5173
```

### 4. Access the Application

1. Open browser: `http://localhost:5173`
2. Login with default credentials:
   - **Username**: `admin`
   - **Password**: `admin123`
3. Navigate to Dashboard and explore features

### 5. View API Documentation

- **Swagger UI**: `http://localhost:7000/swagger-ui/`
- **OpenAPI Spec**: `http://localhost:7000/v3/api-docs/`

---

## Architecture

### System Overview

```
┌─────────────────────────────────────────────────────────────┐
│                     Client Browser                          │
│              (React 19.2.0 + Vite 7.2.4)                   │
│                   http://localhost:5173                    │
└────────────────────────┬────────────────────────────────────┘
                         │
                    HTTP/REST/JSON
                   JWT Bearer Token
                         │
┌────────────────────────▼────────────────────────────────────┐
│            Spring Boot API Server (Port 7000)               │
│  ┌──────────────────────────────────────────────────────┐  │
│  │           REST Controllers                           │  │
│  │  (Auth, License, Device, User, Assignment, etc.)    │  │
│  └──────────────┬───────────────────────────────────────┘  │
│                 │                                           │
│  ┌──────────────▼───────────────────────────────────────┐  │
│  │    Spring Security + JWT Authentication              │  │
│  │    Role-Based Authorization (ADMIN/USER/AUDITOR)    │  │
│  └──────────────┬───────────────────────────────────────┘  │
│                 │                                           │
│  ┌──────────────▼───────────────────────────────────────┐  │
│  │    Business Logic Layer (Services)                   │  │
│  │    - License Management                             │  │
│  │    - Device Management                              │  │
│  │    - Assignment Processing                          │  │
│  │    - Audit Logging                                  │  │
│  │    - Alert Processing                               │  │
│  └──────────────┬───────────────────────────────────────┘  │
│                 │                                           │
│  ┌──────────────▼───────────────────────────────────────┐  │
│  │         Data Access Layer (JPA/Repositories)        │  │
│  └──────────────┬───────────────────────────────────────┘  │
└────────────────┼──────────────────────────────────────────┘
                 │
              JDBC/SQL
                 │
┌────────────────▼────────────────────────────────────────────┐
│              MySQL Database (Port 3306)                      │
│              Database: license_tracker                       │
│  ┌──────────────────────────────────────────────────────┐  │
│  │ Tables:                                              │  │
│  │  - users          (authentication & roles)           │  │
│  │  - devices        (network devices)                  │  │
│  │  - licenses       (software licenses)                │  │
│  │  - device_licenses (assignments)                     │  │
│  │  - audit_logs     (compliance tracking)              │  │
│  └──────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘

External Services:
┌─────────────────────────────────────────────────────────────┐
│  ┌──────────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │ Google Gemini    │  │  Groq LLaMA  │  │ Gmail SMTP   │  │
│  │ (AI Insights)    │  │  (Alt AI)    │  │ (Alerts)     │  │
│  └──────────────────┘  └──────────────┘  └──────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

### Request/Response Flow

**Authentication Flow**:
```
1. User submits credentials (login page)
   ↓
2. POST /api/auth/login with username & password
   ↓
3. Backend validates credentials (bcrypt comparison)
   ↓
4. JWT token generated (24-hour expiration)
   ↓
5. Token stored in localStorage (frontend)
   ↓
6. Subsequent requests include: Authorization: Bearer <token>
   ↓
7. Spring Security validates token for each request
```

**Authorization Flow**:
```
1. Request arrives with JWT token
   ↓
2. Token validated (signature, expiration)
   ↓
3. User role extracted from token
   ↓
4. Endpoint's @PreAuthorize checked
   ↓
5. If authorized → process request
   If denied → return 403 Forbidden
```

---

## Configuration

### Database Configuration
Edit `backend/src/main/resources/application.properties`:

```properties
# MySQL Connection
spring.datasource.url=jdbc:mysql://localhost:3306/license_tracker
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
```

### Server Configuration
```properties
# Server Port
server.port=7000

# Logging
logging.level.root=INFO
logging.level.com.prodapt.License_Tracker=DEBUG
```

### AI Configuration
```properties
# Google Gemini API
gemini.api.key=YOUR_GEMINI_API_KEY
gemini.api.model=gemini-2.5-flash-lite

# Groq LLaMA API
groq.api.key=YOUR_GROQ_API_KEY
groq.api.model=llama3-70b-8192
groq.ssl.truststore.path=D:/path/to/groq-truststore.jks
```

### Email Configuration
```properties
# Gmail SMTP (for alerts)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=YOUR_EMAIL@gmail.com
spring.mail.password=YOUR_APP_PASSWORD
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
spring.mail.properties.mail.smtp.starttls.required=true
```

### Frontend Configuration
Edit `frontend/license-tracker-frontend/src/api/axiosConfig.js`:

```javascript
const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:7000';
// Update for production deployments
```

---

## Documentation

### Detailed Guides

- **[Backend Documentation](backend/README.md)** - Spring Boot setup, API endpoints, database schema, deployment
- **[Frontend Documentation](frontend/license-tracker-frontend/README.md)** - React setup, components, routing, build process

### API Documentation

- **Interactive Swagger UI**: Available at `http://localhost:7000/swagger-ui/`
- **OpenAPI Specification**: Available at `http://localhost:7000/v3/api-docs/`
- **Backend README**: Comprehensive endpoint documentation with request/response examples

### Role-Based Access Control

| Role | Permissions |
|------|-------------|
| **ADMIN** | Full CRUD on all entities; user management; audit logs; reports |
| **USER** | Create/update licenses & devices; assign/release licenses; view own audit trail |
| **AUDITOR** | Read-only access to all; view all audit logs; generate reports |

---

## Troubleshooting

### Backend Issues

**Q: Backend won't start - port 7000 already in use**
```bash
# Find process using port 7000
netstat -ano | findstr :7000

# Kill the process or change port in application.properties
server.port=7001
```

**Q: Database connection fails**
- Ensure MySQL is running: `mysql -u root -p`
- Check credentials in `application.properties`
- Verify database exists: `CREATE DATABASE license_tracker;`

**Q: Default admin user not created**
- `DataInitializer.java` creates admin/admin123 on startup
- Check logs for errors
- Manually create user via POST /api/auth/register if needed

### Frontend Issues

**Q: Frontend can't connect to backend**
- Ensure backend is running on port 7000
- Check `axiosConfig.js` for correct API_BASE_URL
- Check browser console for CORS errors
- Backend CORS is configured for `http://localhost:*`

**Q: Login fails but backend is running**
- Verify credentials: admin / admin123 (default)
- Check browser Network tab for 401 response
- Clear localStorage and try again

**Q: Vite dev server not starting**
```bash
cd frontend/license-tracker-frontend
rm -rf node_modules package-lock.json
npm install
npm run dev
```

### Common Errors

**JWT Token Expired (401 Unauthorized)**
- Token expires after 24 hours
- Log out and log back in to get new token

**403 Forbidden on Endpoint**
- Check user role has permission
- View role-based access control table above
- Admin users have full access

**Email Alerts Not Sending**
- Verify Gmail credentials in `application.properties`
- Use app-specific password (not regular Gmail password)
- Enable "Less secure app access" or use 2FA app password

**AI Query Returns Empty Response**
- Verify Gemini/Groq API keys are configured
- Check API key has required permissions
- Review backend logs for integration errors

---

## Environment Variables (Production)

For production deployment, externalize sensitive configuration:

```bash
# Backend
export DB_URL=jdbc:mysql://prod-db.example.com:3306/license_tracker
export DB_USER=production_user
export DB_PASSWORD=secure_password
export JWT_SECRET=production_jwt_secret_key
export GEMINI_API_KEY=production_gemini_key
export GROQ_API_KEY=production_groq_key
export MAIL_USERNAME=alerts@example.com
export MAIL_PASSWORD=mail_app_password

# Frontend
export REACT_APP_API_URL=https://api.example.com
```

---

## Deployment

### Docker Deployment

Coming soon: Docker Compose configuration for full-stack deployment.

### Cloud Deployment

See detailed guides in:
- `backend/README.md` - Spring Boot deployment to cloud
- `frontend/license-tracker-frontend/README.md` - React app deployment to CDN/cloud

---

## Support & Contact

- **Documentation**: See [Backend README](backend/README.md) and [Frontend README](frontend/license-tracker-frontend/README.md)
- **Swagger API Docs**: `http://localhost:7000/swagger-ui/`
- **Issues**: Check troubleshooting section or review application logs
- **Contributors**: Shrutika GK (shrutikagk@prodapt.com)

---

## License

This project is licensed under the MIT License - see LICENSE file for details.

---

## Changelog

### Version 1.0.0 (Current)
- ✅ Full license management system
- ✅ Device tracking and assignment
- ✅ JWT authentication with role-based authorization
- ✅ Comprehensive audit logging
- ✅ AI-powered insights (Gemini & Groq integration)
- ✅ Email alerts for expiring licenses
- ✅ PDF report generation
- ✅ User management with role assignment
- ✅ Swagger API documentation

---

## Next Steps

1. **Configure Development Environment**: Set up MySQL and update connection strings
2. **Run Backend**: `mvn spring-boot:run` from backend directory
3. **Run Frontend**: `npm run dev` from frontend/license-tracker-frontend directory
4. **Access Application**: Open `http://localhost:5173` in browser
5. **Review Documentation**: See [Backend README](backend/README.md) for API details
6. **Explore Features**: Log in with default credentials and explore all pages

For detailed setup instructions, refer to the Backend and Frontend README files in their respective directories.
