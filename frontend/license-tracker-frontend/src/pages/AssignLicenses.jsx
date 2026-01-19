import { useEffect, useState } from 'react'
import axiosInstance from '../api/axiosConfig'

function Assignments() {

  const [licenses, setLicenses] = useState([])
  const [devices, setDevices] = useState([])
  const [assignments, setAssignments] = useState([])
  const [loading, setLoading] = useState(true)

  const [licenseId, setLicenseId] = useState('')
  const [deviceId, setDeviceId] = useState('')

  // 🔄 LOAD ALL DATA
  const loadData = () => {
    Promise.all([
      axiosInstance.get('/api/licenses'),
      axiosInstance.get('/api/devices'),
      axiosInstance.get('/api/assignments')
    ])
      .then(([licenseRes, deviceRes, assignmentRes]) => {
        setLicenses(licenseRes.data)
        setDevices(deviceRes.data)
        setAssignments(assignmentRes.data)
        setLoading(false)
      })
      .catch(err => {
        console.error(err)
        alert('Failed to load data')
        setLoading(false)
      })
  }

  useEffect(() => {
    loadData()
  }, [])

  // ✅ ASSIGN
  const assignLicense = () => {
    if (!licenseId || !deviceId) {
      alert('Please select both License and Device')
      return
    }

    const selected = licenses.find(l => l.licenseId === licenseId)
    if (selected && selected.currentUsage >= (selected.maxUsage || Infinity)) {
      alert('Max usage reached for selected license')
      return
    }

    axiosInstance.post('/api/assignments', {
      licenseId,
      deviceId
    })
      .then(() => {
        alert('License assigned successfully')
        setLicenseId('')
        setDeviceId('')
        loadData()
      })
      .catch(err => {
        alert(err.response?.data?.message || 'Assignment failed')
      })
  }

  // ❌ DELETE (UNASSIGN)
  const unassignLicense = (assignmentId) => {
    if (!window.confirm('Unassign this license?')) return

    axiosInstance
      .delete(`/api/assignments/${assignmentId}`)
      .then(() => loadData())
      .catch(err =>
        alert(err.response?.data?.message || 'Failed to unassign')
      )
  }

  if (loading) return <p>Loading assignments...</p>

  return (
    <div style={{ padding: '20px' }}>
      <h2>Assign License to Device</h2>

      {/* ASSIGN FORM */}
      <div style={{ marginBottom: '15px' }}>
        <label>License:&nbsp;</label>
        <select value={licenseId} onChange={e => setLicenseId(e.target.value)}>
          <option value="">Select License</option>
          {licenses.map(l => (
            <option key={l.licenseId} value={l.licenseId}>
              {l.licenseId} | {l.softwareName} | Used {l.currentUsage}/{l.maxUsage}
            </option>
          ))}
        </select>
      </div>

      <div style={{ marginBottom: '15px' }}>
        <label>Device:&nbsp;</label>
        <select value={deviceId} onChange={e => setDeviceId(e.target.value)}>
          <option value="">Select Device</option>
          {devices.map(d => (
            <option key={d.deviceId} value={d.deviceId}>
              {d.deviceId} | {d.model} | {d.location}
            </option>
          ))}
        </select>
      </div>

      <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
        <button onClick={assignLicense} disabled={!!(licenses.find(l => l.licenseId === licenseId) && licenses.find(l => l.licenseId === licenseId).currentUsage >= (licenses.find(l => l.licenseId === licenseId).maxUsage || Infinity))}>
          Assign
        </button>
        {licenseId && (() => {
          const sel = licenses.find(l => l.licenseId === licenseId)
          if (!sel) return null
          if (sel.currentUsage >= (sel.maxUsage || Infinity)) return <span style={{ color: 'red' }}>Max Usage Exceeded</span>
          return <span style={{ color: 'green' }}>Available: {sel.maxUsage - (sel.currentUsage || 0)}</span>
        })()}
      </div>

      <hr />

      {/* ASSIGNMENTS TABLE */}
      <h3>Current Assignments</h3>

      <table border="1" cellPadding="10">
        <thead>
          <tr>
            <th>Assignment ID</th>
            <th>Device</th>
            <th>License</th>
            <th>Status</th>
            <th>Assigned At</th>
            <th>Action</th>
          </tr>
        </thead>

        <tbody>
          {assignments.map(a => (
            <tr key={a.assignmentId}>
              <td>{a.assignmentId}</td>
              <td>{a.deviceId}</td>
              <td>{a.licenseId}</td>
              <td>{a.status}</td>
              <td>{a.assignedAt}</td>
              <td>
                {a.status === 'ACTIVE' && (
                  <button onClick={() => unassignLicense(a.assignmentId)}>
                    Unassign
                  </button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

export default Assignments
