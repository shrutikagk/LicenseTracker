import { useEffect, useState } from 'react'
import axiosInstance from '../api/axiosConfig'
import { getRole } from '../utils/auth'

function Licenses() {
  const [licenses, setLicenses] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)

  // 🔐 ROLE CHECK
  const isAdmin = getRole() === 'ADMIN'

  // ADD form state
  const [licenseId, setLicenseId] = useState('')
  const [licenseKey, setLicenseKey] = useState('')
  const [vendor, setVendor] = useState('')
  const [software, setSoftware] = useState('')
  const [type, setType] = useState('PER_DEVICE')
  const [validFrom, setValidFrom] = useState('')
  const [validTo, setValidTo] = useState('')
  const [maxUsage, setMaxUsage] = useState(1)

  // EDIT state
  const [editingId, setEditingId] = useState(null)
  const [editValidTo, setEditValidTo] = useState('')
  const [editMaxUsage, setEditMaxUsage] = useState(1)

  // LOAD licenses
  const loadLicenses = () => {
    axiosInstance.get('/api/licenses')
      .then(res => {
        setLicenses(res.data)
        setLoading(false)
      })
      .catch(() => {
        setError('Failed to load licenses')
        setLoading(false)
      })
  }

  useEffect(() => {
    loadLicenses()
  }, [])

  // ADD license (ADMIN ONLY)
  const addLicense = () => {
    if (
      !licenseId ||
      !licenseKey ||
      !vendor ||
      !software ||
      !validFrom ||
      !validTo
    ) {
      alert('All fields are required')
      return
    }

    axiosInstance.post('/api/licenses', {
      licenseId: licenseId.trim(),
      licenseKey: licenseKey.trim(),
      vendorName: vendor.trim(),
      softwareName: software.trim(),
      licenseType: type,
      validFrom,
      validTo,
      maxUsage: Number(maxUsage)
    })
      .then(() => {
        setLicenseId('')
        setLicenseKey('')
        setVendor('')
        setSoftware('')
        setType('PER_DEVICE')
        setValidFrom('')
        setValidTo('')
        setMaxUsage(1)
        loadLicenses()
      })
      .catch(err =>
        alert(err.response?.data?.message || 'Failed to add license')
      )
  }

  // START edit
  const startEdit = (l) => {
    setEditingId(l.licenseId)
    setEditValidTo(l.validTo)
    setEditMaxUsage(l.maxUsage)
  }

  // CANCEL edit
  const cancelEdit = () => {
    setEditingId(null)
  }

  // SAVE edit (ADMIN ONLY)
  const saveEdit = (l) => {
    axiosInstance.put(`/api/licenses/${l.licenseId}`, {
      licenseId: l.licenseId,
      licenseKey: l.licenseKey,
      vendorName: l.vendorName,
      softwareName: l.softwareName,
      licenseType: l.licenseType,
      validFrom: l.validFrom,
      validTo: editValidTo,
      maxUsage: Number(editMaxUsage)
    })
      .then(() => {
        setEditingId(null)
        loadLicenses()
      })
      .catch(err =>
        alert(err.response?.data?.message || 'Failed to update license')
      )
  }

  // DELETE license (ADMIN ONLY)
  const deleteLicense = (licenseId) => {
    if (!window.confirm('Delete this license?')) return

    axiosInstance.delete(`/api/licenses/${licenseId}`)
      .then(() => loadLicenses())
      .catch(err =>
        alert(err.response?.data?.message || 'Failed to delete license')
      )
  }

  if (error) return <p style={{ color: 'red' }}>{error}</p>
  if (loading) return <p>Loading licenses...</p>

  return (
    <div style={{ padding: '20px' }}>
      <h2>Licenses</h2>

      {/* ✅ ADD LICENSE – ADMIN ONLY */}
      {isAdmin && (
        <div
          style={{
            border: '2px solid #4CAF50',
            padding: '20px',
            marginBottom: '30px',
            borderRadius: '8px',
            backgroundColor: '#f9f9f9'
          }}
        >
          <h3>Add New License</h3>

          <div style={{ display: 'flex', flexWrap: 'wrap', gap: '10px' }}>
            <input placeholder="License ID *" value={licenseId} onChange={e => setLicenseId(e.target.value)} />
            <input placeholder="License Key *" value={licenseKey} onChange={e => setLicenseKey(e.target.value)} />
            <input placeholder="Vendor *" value={vendor} onChange={e => setVendor(e.target.value)} />
            <input placeholder="Software *" value={software} onChange={e => setSoftware(e.target.value)} />

            <select value={type} onChange={e => setType(e.target.value)}>
              <option value="PER_DEVICE">PER_DEVICE</option>
              <option value="ENTERPRISE">ENTERPRISE</option>
            </select>

            <input type="date" value={validFrom} onChange={e => setValidFrom(e.target.value)} />
            <input type="date" value={validTo} onChange={e => setValidTo(e.target.value)} />

            <input type="number" min="1" value={maxUsage} onChange={e => setMaxUsage(e.target.value)} />
          </div>

          <button onClick={addLicense} style={{ marginTop: '10px' }}>
            Add License
          </button>
        </div>
      )}

      {/* LICENSE TABLE */}
      <table border="1" cellPadding="10">
        <thead>
          <tr>
            <th>ID</th>
            <th>Key</th>
            <th>Vendor</th>
            <th>Software</th>
            <th>Type</th>
            <th>Valid To</th>
            <th>Max Usage</th>
          </tr>
        </thead>

        <tbody>
          {licenses.map(l => (
            <tr key={l.licenseId}>
              <td>{l.licenseId}</td>
              <td>{l.licenseKey}</td>
              <td>{l.vendorName}</td>
              <td>{l.softwareName}</td>
              <td>{l.licenseType}</td>

              <td>
                {editingId === l.licenseId && isAdmin
                  ? <input type="date" value={editValidTo} onChange={e => setEditValidTo(e.target.value)} />
                  : l.validTo}
              </td>

              <td>
                {editingId === l.licenseId && isAdmin
                  ? <input type="number" value={editMaxUsage} onChange={e => setEditMaxUsage(e.target.value)} />
                  : l.maxUsage}
              </td>

              <td>
                {editingId === l.licenseId && isAdmin ? (
                  <>
                    <button onClick={() => saveEdit(l)}>Save</button>
                    <button onClick={cancelEdit}>Cancel</button>
                  </>
                ) : (
                  isAdmin && (
                    <>
                      <button onClick={() => startEdit(l)}>Edit</button>
                      <button onClick={() => deleteLicense(l.licenseId)}>Delete</button>
                    </>
                  )
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

export default Licenses
