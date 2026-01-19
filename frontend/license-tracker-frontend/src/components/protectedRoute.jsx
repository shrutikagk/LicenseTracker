import { Navigate } from 'react-router-dom'
import { getRole, isAuthenticated } from '../utils/auth'

function ProtectedRoute({ children, allowedRoles }) {
  if (!isAuthenticated()) {
    return <Navigate to="/" />
  }

  if (allowedRoles && !allowedRoles.includes(getRole())) {
    // Auditor users should be redirected to Reports instead of Dashboard
    if (getRole() === 'AUDITOR') return <Navigate to="/reports" />
    return <Navigate to="/dashboard" />
  }

  return children
}

export default ProtectedRoute
