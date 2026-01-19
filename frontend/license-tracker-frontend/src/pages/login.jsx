import { useState } from 'react'
import axiosInstance from '../api/axiosConfig'

function Login({ setAuthenticated }) {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')

  const handleLogin = async (e) => {
    e.preventDefault()
    setError('')

    try {
      const res = await axiosInstance.post('/api/auth/login', {
        username,
        password,
      })

      localStorage.setItem('token', res.data.token)
      localStorage.setItem('role', res.data.role)
      localStorage.setItem('username', res.data.username)

      setAuthenticated(true)
      // Role-based redirect: Auditor -> Reports, Admin/others -> Dashboard
      const role = res.data.role || localStorage.getItem('role')
      if (role === 'AUDITOR') {
        window.location.href = '/reports'
      } else {
        window.location.href = '/dashboard'
      }
    } catch (err) {
      setError('Invalid username or password')
    }
  }

  return (
    <div style={styles.container}>
      <form onSubmit={handleLogin} style={styles.card}>
        <h1 style={styles.title}>License Tracker</h1>
        <p style={styles.subtitle}>Secure Enterprise Access</p>

        {error && <p style={styles.error}>{error}</p>}

        <input
          type="text"
          placeholder="Username"
          value={username}
          onChange={(e) => setUsername(e.target.value)}
          style={styles.input}
          required
        />

        <input
          type="password"
          placeholder="Password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          style={styles.input}
          required
        />



        <button type="submit" style={styles.button}
  onMouseOver={e => e.currentTarget.style.transform = 'translateY(-2px)'}
  onMouseOut={e => e.currentTarget.style.transform = 'translateY(0)'}
>
          Login
        </button>

        <div style={{ marginTop: 12, textAlign: 'left' }}>
          <a href="/forgot-password" style={{ color: '#cbd5e1', fontSize: 13 }}>ⓘ Forgot Password?</a>
        </div>
      </form>
    </div>
  )
}

const styles = {
  container: {
    height: '100vh',
    background: 'linear-gradient(135deg, #0f2027, #203a43, #2c5364)',
    display: 'flex',
    justifyContent: 'center',
    alignItems: 'center',
    fontFamily: 'Segoe UI, sans-serif',
  },

  card: {
    background: 'rgba(255, 255, 255, 0.15)',
    backdropFilter: 'blur(12px)',
    WebkitBackdropFilter: 'blur(12px)',
    padding: '45px',
    borderRadius: '16px',
    width: '360px',
    boxShadow: '0 20px 40px rgba(0,0,0,0.3)',
    border: '1px solid rgba(255,255,255,0.25)',
    textAlign: 'center',
    color: '#fff',
  },

  title: {
    marginBottom: '8px',
    fontSize: '28px',
    fontWeight: '700',
    letterSpacing: '0.5px',
  },

  subtitle: {
    color: '#d1d5db',
    marginBottom: '25px',
    fontSize: '14px',
  },

  input: {
    width: '100%',
    padding: '12px',
    marginBottom: '18px',
    borderRadius: '8px',
    border: 'none',
    outline: 'none',
    fontSize: '14px',
    background: 'rgba(255,255,255,0.9)',
  },

  button: {
    width: '100%',
    padding: '12px',
    background: 'linear-gradient(135deg, #667eea, #764ba2)',
    color: '#fff',
    border: 'none',
    borderRadius: '8px',
    cursor: 'pointer',
    fontWeight: '600',
    fontSize: '15px',
    transition: 'transform 0.2s ease, box-shadow 0.2s ease',
    boxShadow: '0 8px 20px rgba(0,0,0,0.25)',
  },

  error: {
    color: '#ffb4b4',
    marginBottom: '12px',
    fontSize: '13px',
  },
}


export default Login
