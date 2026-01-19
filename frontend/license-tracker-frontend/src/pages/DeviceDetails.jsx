import { useEffect, useState } from 'react'
import { useParams, useNavigate } from 'react-router-dom'
import axiosInstance from '../api/axiosConfig'

function DeviceDetails() {
  const { id } = useParams()
  const navigate = useNavigate()

  const [device, setDevice] = useState(null)
  const [history, setHistory] = useState([])
  const [lifecycle, setLifecycle] = useState('')
  const [note, setNote] = useState('')

  const isAdmin = localStorage.getItem('role') === 'ADMIN'

  useEffect(() => {
    axiosInstance.get(`/api/devices/${id}`).then(res => {
      setDevice(res.data)
      setLifecycle(res.data.status)
    })

    axiosInstance.get(`/api/devices/${id}/lifecycle-history`)
      .then(res => setHistory(res.data))
  }, [id])

  const updateLifecycle = () => {
    axiosInstance.put(`/api/devices/${id}/lifecycle`, { lifecycle, note })
      .then(() => {
        alert('Lifecycle updated')
        navigate('/devices')
      })
      .catch(err =>
        alert(err.response?.data?.message || 'Update failed')
      )
  }

  if (!device) return <p>Loading...</p>

  const badgeColor = status => {
    switch (status) {
      case 'ACTIVE': return 'green'
      case 'MAINTENANCE': return 'orange'
      case 'OBSOLETE': return 'red'
      case 'DECOMMISSIONED': return 'gray'
      default: return 'black'
    }
  }

  return (
    <div style={{ padding: 20 }}>
      <h2>{device.deviceId}</h2>

      <p>
        <strong>Status:</strong>{' '}
        <span style={{ color: badgeColor(device.status), fontWeight: 'bold' }}>
          {device.status}
        </span>
      </p>

      {isAdmin && (
        <>
          <select value={lifecycle} onChange={e => setLifecycle(e.target.value)}>
            <option value="ACTIVE">ACTIVE</option>
            <option value="MAINTENANCE">MAINTENANCE</option>
            <option value="OBSOLETE">OBSOLETE</option>
            <option value="DECOMMISSIONED">DECOMMISSIONED</option>
          </select>

          <textarea
            value={note}
            onChange={e => setNote(e.target.value)}
            placeholder="Lifecycle note"
            style={{ width: '100%', marginTop: 10 }}
          />

          <button onClick={updateLifecycle}>Update Lifecycle</button>
        </>
      )}

      <h3>Lifecycle History</h3>

{history.length === 0 ? (
  <p>No lifecycle changes recorded</p>
) : (
  <ul>
    {history
      .filter(h => h.action === 'UPDATE' && h.details?.includes('status'))
      .map(h => {
        let oldStatus = ''
        let newStatus = ''

        try {
          const parsed = JSON.parse(h.details)
          if (parsed.status) {
            oldStatus = parsed.status.old
            newStatus = parsed.status.new
          }
        } catch {
          return null
        }

        return (
          <li key={h.logId} style={{ marginBottom: 10 }}>
            <strong>
              {oldStatus} → {newStatus}
            </strong>
            <br />
            <small>
              By <em>{h.username}</em> on{' '}
              {new Date(h.timestamp).toLocaleString()}
            </small>
          </li>
        )
      })}
  </ul>
)}


      <button onClick={() => navigate('/devices')}>Back</button>
    </div>
  )
}

export default DeviceDetails
