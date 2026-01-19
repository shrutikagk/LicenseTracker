import { useState } from 'react'
import axiosInstance from '../api/axiosConfig'

function ForgotPassword() {
  const [email, setEmail] = useState('')
  const [sent, setSent] = useState(false)

  const handleSubmit = async (e) => {
    e.preventDefault()
    try {
      await axiosInstance.post('/api/auth/forgot-password', { email })
      setSent(true)
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to send reset email')
    }
  }

  if (sent) return (
    <div style={{ padding: 30 }}>
      <h2>Forgot Password</h2>
      <p>If an account exists for <strong>{email}</strong>, a reset link has been sent.</p>
    </div>
  )

  return (
    <div style={{ padding: 30 }}>
      <h2>Forgot Password</h2>
      <p>Enter your email to receive a password reset link.</p>
      <form onSubmit={handleSubmit} style={{ maxWidth: 480 }}>
        <input
          type="email"
          placeholder="email@example.com"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          required
          style={{ width: '100%', padding: 10, marginBottom: 12 }}
        />
        <button type="submit" style={{ padding: '10px 14px' }}>Send Reset Email</button>
      </form>
    </div>
  )
}

export default ForgotPassword
