import React, { useState, Suspense } from 'react'
import { BrowserRouter, Routes, Route } from 'react-router-dom'

import Login from './pages/login'
import Dashboard from './pages/Dashboard'
import Devices from './pages/Devices'
import Licenses from './pages/Licenses'
import Assignments from './pages/AssignLicenses'
import Users from './pages/Users'
import AuditLogs from './pages/AuditLogs'
import Alerts from './pages/Alerts'
import DeviceDetails from './pages/DeviceDetails'
import Reports from './pages/Reports'
import ForgotPassword from './pages/ForgotPassword'
import Debug from './pages/Debug'
import AI from './pages/AI'

import MainLayout from './layouts/MainLayouts'
import ErrorBoundary from './components/ErrorBoundary'
import ProtectedRoute from './components/protectedRoute'

function App() {
  const [authenticated, setAuthenticated] = useState(
    !!localStorage.getItem('token')
  )

  return (
    <BrowserRouter>
      <Routes>

        {/* 🔓 PUBLIC ROUTES */}
        <Route
          path="/"
          element={<Login setAuthenticated={setAuthenticated} />}
        />

        <Route
          path="/forgot-password"
          element={<ForgotPassword />}
        />

        {/* 🔐 PROTECTED ROUTES */}
        <Route
          path="/dashboard"
          element={
            <ProtectedRoute>
              <MainLayout setAuthenticated={setAuthenticated}>
                <Dashboard />
              </MainLayout>
            </ProtectedRoute>
          }
        />

        <Route
          path="/devices"
          element={
            <ProtectedRoute>
              <MainLayout setAuthenticated={setAuthenticated}>
                <Devices />
              </MainLayout>
            </ProtectedRoute>
          }
        />

        <Route
          path="/devices/:id"
          element={
            <ProtectedRoute>
              <MainLayout setAuthenticated={setAuthenticated}>
                <DeviceDetails />
              </MainLayout>
            </ProtectedRoute>
          }
        />

        <Route
          path="/licenses"
          element={
            <ProtectedRoute>
              <MainLayout setAuthenticated={setAuthenticated}>
                <Licenses />
              </MainLayout>
            </ProtectedRoute>
          }
        />

        <Route
          path="/assignments"
          element={
            <ProtectedRoute allowedRoles={['ADMIN', 'USER']}>
              <MainLayout setAuthenticated={setAuthenticated}>
                <Assignments />
              </MainLayout>
            </ProtectedRoute>
          }
        />

        <Route
          path="/users"
          element={
            <ProtectedRoute allowedRoles={['ADMIN']}>
              <MainLayout setAuthenticated={setAuthenticated}>
                <Users />
              </MainLayout>
            </ProtectedRoute>
          }
        />

        <Route
          path="/audit-logs"
          element={
            <ProtectedRoute allowedRoles={['ADMIN', 'AUDITOR']}>
              <MainLayout setAuthenticated={setAuthenticated}>
                <AuditLogs />
              </MainLayout>
            </ProtectedRoute>
          }
        />

        <Route
          path="/alerts"
          element={
            <ProtectedRoute allowedRoles={['ADMIN', 'AUDITOR']}>
              <MainLayout setAuthenticated={setAuthenticated}>
                <Alerts />
              </MainLayout>
            </ProtectedRoute>
          }
        />

        <Route
          path="/reports"
          element={
            <ProtectedRoute allowedRoles={['ADMIN', 'AUDITOR']}>
              <MainLayout setAuthenticated={setAuthenticated}>
                <Reports />
              </MainLayout>
            </ProtectedRoute>
          }
        />

        <Route
          path="/ai"
          element={
            <ProtectedRoute>
              <MainLayout setAuthenticated={setAuthenticated}>
                <Suspense fallback={<div>Loading AI...</div>}>
                  <AI />
                </Suspense>
              </MainLayout>
            </ProtectedRoute>
          }
        />

        <Route
          path="/debug"
          element={
            <ProtectedRoute>
              <MainLayout setAuthenticated={setAuthenticated}>
                <Debug />
              </MainLayout>
            </ProtectedRoute>
          }
        />

        {/* ❌ 404 */}
        <Route
          path="*"
          element={
            <MainLayout setAuthenticated={setAuthenticated}>
              <div style={{ padding: 30 }}>
                <h2>404 — Page not found</h2>
                <a href="/dashboard">Go to Dashboard</a>
              </div>
            </MainLayout>
          }
        />

      </Routes>
    </BrowserRouter>
  )
}

export default App
