import { useEffect, useState } from 'react'
import axiosInstance from '../api/axiosConfig'
import UserRoleButton from '../components/UserRoleButton'


function Dashboard() {

  const [data, setData] = useState(null)
  const [error, setError] = useState(null)
  const [expiring, setExpiring] = useState([])
  const [licensesFetchedCount, setLicensesFetchedCount] = useState(null)
  const [sampleLicenses, setSampleLicenses] = useState([])
  const [showFetchedSamples, setShowFetchedSamples] = useState(false)

  useEffect(() => {
    axiosInstance.get('/api/dashboard/summary')
      .then(res => setData(res.data))
      .catch(err => {
        console.error(err)
        setError('Failed to load dashboard data')
      })
  }, [])

  useEffect(() => {
    axiosInstance.get('/api/licenses')
      .then(res => {
        const list = res.data || []
        setLicensesFetchedCount(list.length)
        setSampleLicenses(list.slice(0, 5))
        const now = new Date()
        const in30 = new Date()
        in30.setDate(now.getDate() + 30)
        const filtered = list.filter(l => {
          // license DTO uses validTo; fall back to expiry-like fields if present
          const v = l.validTo || l.expiry || l.expiryDate || l.valid_to
          if (!v) return false
          const d = new Date(v)
          // include licenses expiring in the next 30 days (inclusive) and not already expired
          return d >= now && d <= in30
        })
        setExpiring(filtered)
      })
      .catch(err => {
        console.error(err)
        setLicensesFetchedCount(0)
        setSampleLicenses([])
        setExpiring([])
      })
  }, [])

  if (error) return <p style={{ color: 'red' }}>{error}</p>
  if (!data) return <p>Loading dashboard...</p>

  return (
    <div style={{ padding: '20px' }}>
    <div>
      <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
        <UserRoleButton />
      </div>

      <h2>Dashboard</h2>
    </div>

      <div style={{ display: 'flex', gap: '15px', flexWrap: 'wrap' }}>
        <Card title="Total Devices" value={data.totalDevices} />
        <Card title="Total Licenses" value={data.totalLicenses} />
        <Card title="Expiring Licenses" value={expiring.length || data.expiringLicenses} />
      </div>

      <hr style={{ margin: '20px 0' }} />

      <h3>Expiring Licenses This Month</h3>
      <div style={{ overflowX: 'auto' }}>
        <table style={{ width: '100%', borderCollapse: 'collapse' }}>
          <thead>
            <tr style={{ textAlign: 'left', borderBottom: '1px solid #ddd' }}>
              <th>Software</th>
              <th>Vendor</th>
              <th>Devices Used</th>
              <th>Expiry Date</th>
            </tr>
          </thead>
          <tbody>
            {expiring.length === 0 ? (
              <tr><td colSpan={4} style={{ padding: 12 }}>
                No expiring licenses found
                {data && data.expiringLicenses > 0 && (
                  <div style={{ color: '#b35', marginTop: 8 }}>
                    Server reports <strong>{data.expiringLicenses}</strong> expiring licenses, but no details were returned by <code>/api/licenses</code>. Ensure licenses exist in backend and are accessible (auth).
                    {licensesFetchedCount !== null && (
                      <div style={{ marginTop: 8 }}>
                        Fetched licenses: {licensesFetchedCount} 
                        {sampleLicenses.length > 0 && (
                          <button style={{ marginLeft: 12 }} onClick={() => setShowFetchedSamples(s => !s)}>
                            {showFetchedSamples ? 'Hide' : 'Show'} sample
                          </button>
                        )}
                      </div>
                    )}
                  </div>
                )}
              </td></tr>
            ) : (
              expiring.map((r, idx) => (
                <tr key={idx} style={{ borderBottom: '1px solid #f0f0f0' }}>
                  <td style={{ padding: 10 }}>{r.softwareName || r.software || r.name || '-'}</td>
                  <td style={{ padding: 10 }}>{r.vendorName || r.vendor || '-'}</td>
                  <td style={{ padding: 10 }}>{r.currentUsage ?? r.devicesUsed ?? r.count ?? 0}</td>
                  <td style={{ padding: 10 }}>{r.validTo || r.expiryDate || r.expiry || '-'}</td> 
                </tr>
              ))
            )}
          </tbody>
        </table>
        {showFetchedSamples && sampleLicenses.length > 0 && (
          <pre style={{ marginTop: 12, background: '#f9f9f9', padding: 12, borderRadius: 6, maxHeight: 240, overflow: 'auto' }}>{JSON.stringify(sampleLicenses, null, 2)}</pre>
        )}
      </div>
    </div>
  )
}

function Card({ title, value }) {
  return (
    <div style={{
      padding: '15px',
      border: '1px solid #ccc',
      borderRadius: '8px',
      width: '200px'
    }}>
      <h4>{title}</h4>
      <h2>{value}</h2>
    </div>
  )
}

export default Dashboard
