# Frontend Documentation - License Tracker

**React + Vite application for enterprise license and device management UI.**

[![React](https://img.shields.io/badge/React-19.2.0-blue)](https://react.dev)
[![Vite](https://img.shields.io/badge/Vite-7.2.4-purple)](https://vitejs.dev)
[![Node.js](https://img.shields.io/badge/Node.js-16+-green)](https://nodejs.org)
[![License](https://img.shields.io/badge/License-MIT-brightgreen)](../LICENSE)

---

## 📋 Table of Contents

- [Overview](#overview)
- [Prerequisites](#prerequisites)
- [Setup & Installation](#setup--installation)
- [Project Structure](#project-structure)
- [Routing & Pages](#routing--pages)
- [Authentication Flow](#authentication-flow)
- [Components](#components)
- [State Management](#state-management)
- [API Integration](#api-integration)
- [Pages & Features](#pages--features)
- [Building & Deployment](#building--deployment)
- [Troubleshooting](#troubleshooting)

---

## Overview

The License Tracker frontend is a React 19.2.0 application built with Vite 7.2.4 that provides:
- **Interactive Dashboard** with real-time metrics
- **License Management** (view, create, update, delete)
- **Device Management** with status tracking
- **License Assignment** to devices
- **User Management** (ADMIN only)
- **Audit Logs** for compliance tracking
- **Reports Generation** in PDF format
- **AI Assistant** for natural language queries
- **Responsive Design** for desktop and tablet
- **Role-Based Access Control** enforcement

---

## Prerequisites

### System Requirements
- **Node.js 16+** (recommended: 18+ or 20 LTS)
- **npm 8+** (or yarn 3+)
- **Git** (for version control)

### Environment Setup
```bash
# Verify Node.js installation
node --version
# Output: v16.x or higher

# Verify npm installation
npm --version
# Output: 8.x or higher
```

---

## Setup & Installation

### 1. Clone the Repository

```bash
git clone <repository-url>
cd License_Tracker/frontend/license-tracker-frontend
```

### 2. Install Dependencies

```bash
# Install npm packages
npm install
```

### 3. Configure API Endpoint

Edit `src/api/axiosConfig.js`:

```javascript
const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:7000';
```

### 4. Start Development Server

```bash
npm run dev

# Server starts on http://localhost:5173
```

### 5. Access the Application

```
Open browser: http://localhost:5173
Login with: admin / admin123
```

---

## Project Structure

```
src/
├── App.jsx                      # Root component & routing
├── main.jsx                     # Entry point
├── index.css                    # Global styles
│
├── api/
│   ├── axiosConfig.js          # Axios instance & configuration
│   └── aiApi.js                # AI endpoint wrapper
│
├── components/
│   ├── Navbar.jsx              # Header navigation
│   ├── Sidebar.jsx             # Left navigation menu
│   ├── ErrorBoundary.jsx       # Error handling
│   ├── ProtectedRoute.jsx      # Authentication wrapper
│   └── UserRoleButton.jsx      # User profile & logout
│
├── layouts/
│   └── MainLayouts.jsx         # Main layout wrapper
│
├── pages/
│   ├── login.jsx               # Login page
│   ├── ForgotPassword.jsx      # Password recovery
│   ├── Dashboard.jsx           # Main dashboard
│   ├── Licenses.jsx            # License management
│   ├── Devices.jsx             # Device management
│   ├── DeviceDetails.jsx       # Device detail view
│   ├── AssignLicenses.jsx      # License assignments
│   ├── Users.jsx               # User management (ADMIN)
│   ├── AuditLogs.jsx           # Audit trail
│   ├── Alerts.jsx              # Alert management
│   ├── Reports.jsx             # Report generation
│   ├── AI.jsx                  # AI assistant
│   └── Debug.jsx               # Developer debugging
│
├── styles/
│   ├── App.css                 # Component styles
│   └── themes.css              # Theme variables
│
└── utils/
    └── auth.js                 # Authentication helpers
```

---

## Routing & Pages

### Public Routes
- `/` - Login page
- `/forgot-password` - Password recovery

### Protected Routes (All require authentication)

| Route | Component | Roles |
|-------|-----------|-------|
| `/dashboard` | Dashboard | All |
| `/licenses` | Licenses | All |
| `/devices` | Devices | All |
| `/devices/:id` | Device Details | All |
| `/assignments` | Assignments | ADMIN, USER |
| `/users` | Users | ADMIN only |
| `/audit-logs` | Audit Logs | ADMIN, AUDITOR |
| `/alerts` | Alerts | ADMIN, AUDITOR |
| `/reports` | Reports | ADMIN, AUDITOR |
| `/ai` | AI Assistant | All |
| `/debug` | Debug | All |

---

## Authentication Flow

### Login Process

```
1. User enters credentials
   ↓
2. POST /api/auth/login
   ↓
3. Backend returns JWT token
   ↓
4. Store in localStorage:
   - jwtToken
   - userRole
   - username
   ↓
5. Redirect to dashboard
   ↓
6. All requests include Authorization header
```

### Token Storage

**localStorage Keys:**
- `jwtToken` - JWT authentication token
- `userRole` - User's role (ADMIN, USER, AUDITOR)
- `username` - Current user's username

**Token Expiration:** 24 hours

### Authentication Helpers

File: `src/utils/auth.js`

```javascript
isAuthenticated()  // Check if user is logged in
getUserRole()      // Get current user's role
getToken()         // Get JWT token
getUsername()      // Get username
isAdmin()          // Check if user is ADMIN
logout()           // Clear authentication
```

---

## Components

### Navbar Component
- Application logo and title
- Main navigation links
- User profile dropdown
- Responsive hamburger menu

### Sidebar Component
- Navigation menu with role-based links
- Collapse/expand functionality
- Active page highlighting
- Icon indicators

**Visible Links by Role:**
```
All Users:
- Dashboard
- Licenses
- Devices
- AI Assistant

ADMIN/USER:
- Assignments

ADMIN/AUDITOR:
- Audit Logs
- Alerts
- Reports

ADMIN only:
- Users
```

### ProtectedRoute Component
- Checks authentication
- Enforces role-based access
- Redirects unauthorized users
- Prevents unauthorized access

### ErrorBoundary Component
- Catches React component errors
- Displays error messages
- Provides error recovery

---

## State Management

### localStorage-Based State
```javascript
localStorage.getItem('jwtToken')
localStorage.getItem('userRole')
localStorage.getItem('username')
```

### Component State (React Hooks)
- **useState**: Local component state
- **useEffect**: Side effects and data fetching
- **useContext**: Global state (future)

---

## API Integration

### Axios Configuration

File: `src/api/axiosConfig.js`

**Features:**
- Automatic JWT token injection
- Base URL configuration
- Error handling interceptors
- CORS support

**Headers automatically added:**
```javascript
{
  "Authorization": "Bearer <jwtToken>",
  "Content-Type": "application/json"
}
```

### Error Handling

```javascript
try {
  const response = await axios.get('/api/licenses');
  return response.data;
} catch (error) {
  if (error.response?.status === 401) {
    // Redirect to login
  } else if (error.response?.status === 403) {
    // Show permission denied
  }
}
```

---

## Pages & Features

### Dashboard
- Total devices count
- Total licenses count
- Expiring licenses (30 days)
- Quick links to main features

### Licenses Page
- View all licenses
- Create new license
- Edit license details
- Delete licenses
- Filter and search

**Columns:**
- Software Name
- Vendor Name
- License Type
- Valid From / To
- Usage (Current / Max)
- Status
- Actions

### Devices Page
- View all devices
- Add new device
- Edit device info
- Delete devices
- Filter by status (ACTIVE, MAINTENANCE, OBSOLETE, DECOMMISSIONED)
- View device details

**Columns:**
- Device ID
- IP Address
- Type
- Location
- Model
- Status

### Device Details
- Complete device information
- Assigned licenses table
- Lifecycle notes
- Edit device form

### License Assignments
- Assign license to device
- Release license from device
- View all assignments
- Filter by device/license

### User Management (ADMIN only)
- Create new users
- View all users
- Update user roles
- Delete users

### Audit Logs (ADMIN/AUDITOR)
- View complete audit trail
- Filter by username
- Filter by entity type
- Filter by action
- Filter by date range

**Filters:**
- Username
- Entity Type (DEVICE, LICENSE, USER, ASSIGNMENT)
- Action (CREATE, UPDATE, DELETE)
- Date Range

### Alerts (ADMIN/AUDITOR)
- View alert history
- Trigger expiry alerts
- Configure thresholds
- Track email status

### Reports (ADMIN/AUDITOR)
- License Expiry Report (PDF)
- License Usage Report (PDF)
- Device-License Mapping (PDF)
- Audit Trail Report (PDF)
- Generate on-demand
- Download reports

### AI Assistant
- Natural language query input
- AI-powered response
- Intent classification
- Data display
- Recommendations

**Supported Intents:**
- LICENSE_SUMMARY
- EXPIRING_LICENSES
- RENEWAL_FORECAST
- NON_COMPLIANT_DEVICES
- LICENSE_USAGE
- DEVICE_RISK
- TRAINING_CHECKLIST

**Example Queries:**
```
"Show licenses expiring in 15 days"
"Which devices have non-compliant licenses?"
"License renewal forecast"
```

---

## Building & Deployment

### Development Build

```bash
npm run dev

# Server: http://localhost:5173
```

### Production Build

```bash
npm run build

# Output: dist/ folder
```

### Preview Production Build

```bash
npm run build
npm run preview

# Server: http://localhost:4173
```

### Deployment Options

**Vercel:**
```bash
npm install -g vercel
vercel
```

**Netlify:**
```bash
netlify deploy --prod --dir=dist
```

**Docker:**
```dockerfile
FROM node:20-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

FROM node:20-alpine
WORKDIR /app
RUN npm install -g serve
COPY --from=build /app/dist ./dist
EXPOSE 3000
CMD ["serve", "-s", "dist", "-l", "3000"]
```

---

## Troubleshooting

### Port 5173 Already in Use
```bash
# Change port
npm run dev -- --port 5174
```

### Can't Connect to Backend

**Check CORS:**
```properties
# backend/application.properties
cors.allowed.origins=http://localhost:5173
```

**Test API:**
```bash
curl http://localhost:7000/api/auth/health
```

### Module Not Found
```bash
rm -rf node_modules package-lock.json
npm install
npm run dev
```

### Login Fails
- Verify backend is running on port 7000
- Check credentials: admin / admin123
- Clear localStorage and try again

### Blank Page
- Check browser console for errors
- Verify all imports are correct
- Clear cache: rm -rf dist node_modules

---

## Code Quality

### Linting
```bash
npm run lint
npm run lint -- --fix
```

---

## Browser Support

- Chrome 90+
- Firefox 88+
- Safari 14+
- Edge 90+

---

## Environment Variables

Create `.env.local` (development):
```
REACT_APP_API_URL=http://localhost:7000
```

Create `.env.production`:
```
REACT_APP_API_URL=https://api.yourdomain.com
```

---

## Useful Commands

```bash
# Development
npm run dev              # Start dev server
npm run build            # Build for production
npm run preview          # Preview production build
npm run lint             # Run ESLint

# Maintenance
npm install              # Install dependencies
npm update               # Update packages
npm audit                # Check vulnerabilities
npm audit fix            # Fix vulnerabilities
```

---

## Additional Resources

- **React:** https://react.dev
- **Vite:** https://vitejs.dev
- **React Router:** https://reactrouter.com
- **Axios:** https://axios-http.com
- **Lucide Icons:** https://lucide.dev

---

## Support

For backend documentation, see [Backend README](../README.md).

For overall project details, see [Root README](../../README.md).

Contact: Shrutika GK (shrutikagk@prodapt.com)
