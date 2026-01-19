import { useState, useEffect } from 'react'

function Debug() {
  const [token, setToken] = useState(null)
  const [role, setRole] = useState(null)
  const [username, setUsername] = useState(null)

  useEffect(() => {
    setToken(localStorage.getItem('token'))
    setRole(localStorage.getItem('role'))
    setUsername(localStorage.getItem('username'))
  }, [])

  const clearAuth = () => {
    localStorage.removeItem('token')
    localStorage.removeItem('role')
    localStorage.removeItem('username')
    alert('Cleared auth. You will need to login again.')
    window.location.href = '/'
  }

  const routes = [
    '/dashboard', '/devices', '/devices/RTR-BLR-001', '/licenses', '/assignments', '/reports', '/alerts', '/ai', '/debug'
  ]

  return (
    <div style={{ padding: 20 }}>
      <h2>Debug Info</h2>

      <div style={{ marginBottom: 10 }}>
        <strong>Token:</strong>
        <div style={{ wordBreak: 'break-all', marginTop: 6 }}>{token || <em>Not set</em>}</div>
      </div>

      <div style={{ marginBottom: 10 }}>
        <strong>Role:</strong> <span style={{ marginLeft: 6 }}>{role || <em>Not set</em>}</span>
      </div>



      <h3>Quick Links</h3>
      <ul>
        {routes.map(r => (
          <li key={r}><a href={r}>{r}</a></li>
        ))}
      </ul>

      <div style={{ marginTop: 12, display: 'flex', gap: 8 }}>
        <button onClick={clearAuth} style={{ backgroundColor: '#e53935', color: '#fff', padding: '8px 12px', border: 'none', borderRadius: 4 }}>Clear Auth</button>
        <button onClick={() => { localStorage.removeItem('aiReportDraft'); alert('Cleared AI draft') }} style={{ padding: '8px 12px' }}>Clear AI Draft</button>
      </div>
    </div>
  )
}

export default Debug
