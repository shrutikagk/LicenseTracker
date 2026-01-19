import { Link } from 'react-router-dom'
import { getRole } from '../utils/auth'

function NavBar({ setAuthenticated }) {
  const role = getRole()

  const logout = () => {
    localStorage.clear()
    setAuthenticated(false)
    window.location.href = '/'
  }

  return (
    <nav
      style={{
        padding: '12px 20px',
        background: '#2c3e50',
        color: 'white',
        display: 'flex',
        alignItems: 'center',
        gap: '15px'
      }}
    >
      <Link to="/dashboard" style={{ color: 'white' }}>Dashboard</Link>
      <Link to="/devices" style={{ color: 'white' }}>Devices</Link>
      <Link to="/licenses" style={{ color: 'white' }}>Licenses</Link>

      {(role === 'ADMIN' || role === 'USER') && (
        <Link to="/assignments" style={{ color: 'white' }}>Assignments</Link>
      )}

      {(role === 'ADMIN' || role === 'AUDITOR') && (
        <Link to="/audit-logs" style={{ color: 'white' }}>Audit Logs</Link>
      )}

      {(role === 'ADMIN' || role === 'AUDITOR') && (
        <Link to="/alerts" style={{ color: 'white' }}>Alerts</Link>
      )}

      {(role === 'ADMIN' || role === 'AUDITOR') && (
        <Link to="/reports" style={{ color: 'white' }}>Reports</Link>
      )}

      {/* AI Assistant available to all authenticated roles */}
      <Link to="/ai" style={{ color: 'white' }}>AI Bot</Link>

      {role === 'ADMIN' && (
        <Link to="/users" style={{ color: 'white' }}>Users</Link>
      )}

      <Link to="/debug" style={{ color: 'white' }}>Debug</Link>

      <button
        onClick={logout}
        style={{
          marginLeft: 'auto',
          backgroundColor: '#e74c3c',
          color: 'white',
          border: 'none',
          padding: '8px 14px',
          borderRadius: '4px',
          cursor: 'pointer'
        }}
      >
        Logout
      </button>
    </nav>
  )
}

export default NavBar