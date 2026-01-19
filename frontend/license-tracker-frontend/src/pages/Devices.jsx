import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import axiosInstance from '../api/axiosConfig'

function Devices() {
  const [devices, setDevices] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  const navigate = useNavigate()

  // 🔐 ADMIN CHECK
  const isAdmin = localStorage.getItem('role') === 'ADMIN'

  // Add form state
  const [deviceId, setDeviceId] = useState('')
  const [ipAddress, setIpAddress] = useState('')
  const [type, setType] = useState('')
  const [location, setLocation] = useState('')
  const [status, setStatus] = useState('ACTIVE')

  // Edit state
  const [editingDeviceId, setEditingDeviceId] = useState(null)
  const [editIpAddress, setEditIpAddress] = useState('')
  const [editType, setEditType] = useState('')
  const [editLocation, setEditLocation] = useState('')
  const [editStatus, setEditStatus] = useState('ACTIVE')

  // Load devices
  const loadDevices = () => {
    axiosInstance.get('/api/devices')
      .then(res => {
        setDevices(res.data)
        setLoading(false)
      })
      .catch(() => {
        setError('Failed to load devices')
        setLoading(false)
      })
  }

  useEffect(() => {
    loadDevices()
  }, [])

  // Add device (ADMIN ONLY)
  const handleAddDevice = () => {
    if (!deviceId || !ipAddress || !type || !location) {
      alert('Please fill in all required fields')
      return
    }

    const payload = { deviceId, ipAddress, type, location, status }

    axiosInstance.post('/api/devices', payload)
      .then(() => {
        setDeviceId('')
        setIpAddress('')
        setType('')
        setLocation('')
        setStatus('ACTIVE')
        loadDevices()
        alert('Device added successfully!')
      })
      .catch(err =>
        alert(err.response?.data?.message || 'Failed to add device')
      )
  }

  // Start edit
  const startEdit = (device) => {
    setEditingDeviceId(device.deviceId)
    setEditIpAddress(device.ipAddress)
    setEditType(device.type)
    setEditLocation(device.location)
    setEditStatus(device.status)
  }

  // Cancel edit
  const cancelEdit = () => {
    setEditingDeviceId(null)
  }

  // Save edit (ADMIN ONLY)
  const saveEdit = (device) => {
    const payload = {
      deviceId: device.deviceId,
      ipAddress: editIpAddress,
      type: editType,
      location: editLocation,
      status: editStatus
    }

    axiosInstance.put(`/api/devices/${device.deviceId}`, payload)
      .then(() => {
        setEditingDeviceId(null)
        loadDevices()
        alert('Device updated successfully!')
      })
      .catch(err =>
        alert(err.response?.data?.message || 'Failed to update device')
      )
  }

  // Delete device (ADMIN ONLY)
  const deleteDevice = (deviceId) => {
    if (!window.confirm('Delete this device?')) return

    axiosInstance.delete(`/api/devices/${deviceId}`)
      .then(() => {
        loadDevices()
        alert('Device deleted successfully!')
      })
      .catch(err =>
        alert(err.response?.data?.message || 'Failed to delete device')
      )
  }

  if (error) return <p style={{ color: 'red' }}>{error}</p>
  if (loading) return <p>Loading devices...</p>

  return (
    <div style={{ padding: '20px' }}>
      <h2>Devices Management</h2>

      {/* ✅ ADD DEVICE – ADMIN ONLY */}
      {isAdmin && (
        <div style={{
          border: '2px solid #4CAF50',
          padding: '20px',
          marginBottom: '30px',
          borderRadius: '8px',
          backgroundColor: '#f9f9f9'
        }}>
          <h3>Add New Device</h3>

          <div style={{ display: 'flex', flexWrap: 'wrap', gap: '10px' }}>
            <input placeholder="Device ID *" value={deviceId} onChange={e => setDeviceId(e.target.value)} />
            <input placeholder="IP Address *" value={ipAddress} onChange={e => setIpAddress(e.target.value)} />
            <input placeholder="Type *" value={type} onChange={e => setType(e.target.value)} />
            <input placeholder="Location *" value={location} onChange={e => setLocation(e.target.value)} />

            <select value={status} onChange={e => setStatus(e.target.value)}>
              <option value="ACTIVE">ACTIVE</option>
              <option value="MAINTENANCE">MAINTENANCE</option>
              <option value="OBSOLETE">OBSOLETE</option>
            </select>
          </div>

          <button onClick={handleAddDevice} style={{ marginTop: '10px' }}>
            Add Device
          </button>
        </div>
      )}

      {/* DEVICE TABLE */}
      <table border="1" cellPadding="10" style={{ width: '100%' }}>
        <thead>
          <tr>
            <th>Device ID</th>
            <th>IP Address</th>
            <th>Type</th>
            <th>Location</th>
            <th>Status</th>
            <th>Actions</th>
          </tr>
        </thead>

        <tbody>
          {devices.map(device => (
            <tr key={device.deviceId}>
              <td>{device.deviceId}</td>

              <td>
                {editingDeviceId === device.deviceId && isAdmin
                  ? <input value={editIpAddress} onChange={e => setEditIpAddress(e.target.value)} />
                  : device.ipAddress}
              </td>

              <td>
                {editingDeviceId === device.deviceId && isAdmin
                  ? <input value={editType} onChange={e => setEditType(e.target.value)} />
                  : device.type}
              </td>

              <td>
                {editingDeviceId === device.deviceId && isAdmin
                  ? <input value={editLocation} onChange={e => setEditLocation(e.target.value)} />
                  : device.location}
              </td>

              <td>
                {editingDeviceId === device.deviceId && isAdmin
                  ? (
                    <select value={editStatus} onChange={e => setEditStatus(e.target.value)}>
                      <option value="ACTIVE">ACTIVE</option>
                      <option value="MAINTENANCE">MAINTENANCE</option>
                      <option value="OBSOLETE">OBSOLETE</option>
                    </select>
                  )
                  : device.status}
              </td>

              <td>
                {/* ADMIN ACTIONS */}
                {editingDeviceId === device.deviceId && isAdmin ? (
                  <>
                    <button onClick={() => saveEdit(device)}>Save</button>
                    <button onClick={cancelEdit}>Cancel</button>
                  </>
                ) : (
                  <>
                    {isAdmin && (
                      <>
                        <button onClick={() => startEdit(device)}>Edit</button>
                        <button onClick={() => deleteDevice(device.deviceId)}>Delete</button>
                      </>
                    )}
                    <button onClick={() => navigate(`/devices/${device.deviceId}`)}>
                      View
                    </button>
                  </>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

export default Devices
