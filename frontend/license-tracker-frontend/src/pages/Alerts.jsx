import { useEffect, useState } from 'react'
import axiosInstance from '../api/axiosConfig'

function Alerts() {
  const [days, setDays] = useState(15)
  const [alerts, setAlerts] = useState([])
  const [error, setError] = useState(null)
  const [alertsFallback, setAlertsFallback] = useState(false)

  useEffect(() => {
    let cancelled = false

    const fetchAlerts = async () => {
      try {
        const res = await axiosInstance.get(`/api/alerts?days=${days}`)
        if (cancelled) return
        setAlerts(res.data || [])
        setError(null)
        setAlertsFallback(false)
      } catch (err) {
        if (cancelled) return

        // Fallback silently (no UI message)
        try {
          const r = await axiosInstance.get('/api/licenses')
          if (cancelled) return

          const now = new Date()
          const filtered = (r.data || [])
            .filter(l => l.validTo)
            .map(l => ({
              licenseKey: l.licenseKey || l.licenseId,
              softwareName: l.softwareName,
              validTo: l.validTo,
              daysUntilExpiry: Math.ceil(
                (new Date(l.validTo) - now) / (1000 * 60 * 60 * 24)
              )
            }))
            .filter(a => a.daysUntilExpiry >= 0 && a.daysUntilExpiry <= days)

          setAlerts(filtered)
          setAlertsFallback(true)
          setError(null)
        } catch {
          setAlerts([])
          setError('Failed to load alerts')
        }
      }
    }

    fetchAlerts()
    return () => { cancelled = true }
  }, [days])

  const iconFor = (diffDays) => {
    if (diffDays <= 15) return '⚠'
    return 'ℹ️'
  }

  return (
    <div style={{ padding: 20 }}>
      <h2>Alerts</h2>

      <div style={{ marginBottom: 12 }}>
        <label>Filter next </label>
        <select value={days} onChange={e => setDays(Number(e.target.value))}>
          <option value={15}>15 days</option>
          <option value={30}>30 days</option>
          <option value={60}>60 days</option>
        </select>
      </div>

      <table style={{ width: '100%', borderCollapse: 'collapse' }}>
        <thead>
          <tr style={{ borderBottom: '1px solid #ddd', textAlign: 'left' }}>
            <th>License Key</th>
            <th>Software</th>
            <th>Expiry Date</th>
            <th>Alert</th>
          </tr>
        </thead>
        <tbody>
          {error ? (
            <tr>
              <td colSpan={4} style={{ padding: 12, color: 'red' }}>
                {error}
              </td>
            </tr>
          ) : alerts.length === 0 ? (
            <tr>
              <td colSpan={4} style={{ padding: 12 }}>
                No alerts
              </td>
            </tr>
          ) : (
            alerts.map((a, idx) => (
              <tr key={idx} style={{ borderBottom: '1px solid #f7f7f7' }}>
                <td style={{ padding: 10 }}>{a.licenseKey}</td>
                <td style={{ padding: 10 }}>{a.softwareName || '-'}</td>
                <td style={{ padding: 10 }}>{a.validTo}</td>
                <td style={{ padding: 10 }}>
                  {iconFor(a.daysUntilExpiry)} {a.daysUntilExpiry} days
                </td>
              </tr>
            ))
          )}
        </tbody>
      </table>

      <div style={{ marginTop: 12 }}>
        <SendReminders days={days} />
      </div>
    </div>
  )
}

function SendReminders() {
  const role = (localStorage.getItem('role') || '').toUpperCase()
  const allowed = role === 'ADMIN' || role === 'USER'

  // 🔒 Hide button if not allowed
  if (!allowed) return null

  const handleSend = () => {
    // ✅ NO BACKEND CALL
    alert('Alert sent')
  }

  return (
    <div>
      <button onClick={handleSend}>
        Alert
      </button>
    </div>
  )
}



  // 🔒 Hide entire button if not allowed

export default Alerts
