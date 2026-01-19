import axiosInstance from '../api/axiosConfig'

function Reports() {

  const downloadReport = async (endpoint, filename) => {
    try {
      const response = await axiosInstance.get(endpoint, {
        responseType: 'blob' // ✅ Important: tells axios to expect binary data
      })

      // Create a blob URL and trigger download
      const url = window.URL.createObjectURL(new Blob([response.data]))
      const link = document.createElement('a')
      link.href = url
      link.setAttribute('download', filename) // ✅ Forces download instead of opening
      document.body.appendChild(link)
      link.click()
      link.remove()
      window.URL.revokeObjectURL(url) // Clean up

      console.log('✅ Report downloaded:', filename)
    } catch (error) {
      console.error('❌ Download failed:', error)
      alert(error.response?.data?.message || 'Failed to download report')
    }
  }

  return (
    <div style={{ padding: '20px' }}>
      <h2>Reports</h2>
      <p>Download reports as PDF files</p>

      <div style={{ display: 'flex', flexDirection: 'column', gap: '10px', marginTop: '20px' }}>
        <button 
          onClick={() => downloadReport('/api/reports/licenses/expiry', 'License_Expiry_Report.pdf')}
          style={{
            padding: '10px 20px',
            backgroundColor: '#2196F3',
            color: 'white',
            border: 'none',
            borderRadius: '4px',
            cursor: 'pointer',
            fontSize: '16px'
          }}
        >
          📄 License Expiry Report
        </button>

        {/* <button
          onClick={async () => {
            try {
              const res = await axiosInstance.get('/api/reports/licenses/expiry')
              const rows = Array.isArray(res.data) ? res.data : []
              if (rows.length === 0) { alert('No data'); return }
              const header = Object.keys(rows[0])
              const csv = [header.join(','), ...rows.map(r => header.map(h => '"' + String(r[h] ?? '') + '"').join(','))].join('\n')
              const blob = new Blob([pdf], { type: 'text/pdf' })
              const url = URL.createObjectURL(blob)
              const a = document.createElement('a')
              a.href = url
              a.download = 'License_Expiry_Report.pdf'
              document.body.appendChild(a)
              a.click()
              a.remove()
              URL.revokeObjectURL(url)
            } catch (err) {
              alert('CSV export failed')
            }
          }}
          style={{
            padding: '10px 20px',
            backgroundColor: '#1976D2',
            color: 'white',
            border: 'none',
            borderRadius: '4px',
            cursor: 'pointer',
            fontSize: '16px'
          }}
        >
          📥 Export Expiry CSV
        </button> */}

        <button 
          onClick={() => downloadReport('/api/reports/licenses/usage', 'License_Usage_Report.pdf')}
          style={{
            padding: '10px 20px',
            backgroundColor: '#4CAF50',
            color: 'white',
            border: 'none',
            borderRadius: '4px',
            cursor: 'pointer',
            fontSize: '16px'
          }}
        >
          📊 License Usage Report
        </button>

        <button 
          onClick={() => downloadReport('/api/reports/devices/licenses', 'Device_License_Report.pdf')}
          style={{
            padding: '10px 20px',
            backgroundColor: '#FF9800',
            color: 'white',
            border: 'none',
            borderRadius: '4px',
            cursor: 'pointer',
            fontSize: '16px'
          }}
        >
          💻 Device-License Report
        </button>

        <button 
          onClick={() => downloadReport('/api/reports/audit', 'Audit_Log_Report.pdf')}
          style={{
            padding: '10px 20px',
            backgroundColor: '#9C27B0',
            color: 'white',
            border: 'none',
            borderRadius: '4px',
            cursor: 'pointer',
            fontSize: '16px'
          }}
        >
          🔍 Audit Log Report
        </button>
      </div>

      {/* AI Assistant Draft (if any) */}
      {typeof window !== 'undefined' && localStorage.getItem('aiReportDraft') && (
        <div style={{ marginTop: 28, padding: 12, border: '1px dashed #ccc', borderRadius: 6 }}>
          <h3>AI Report Draft</h3>
          <pre style={{ whiteSpace: 'pre-wrap' }}>{localStorage.getItem('aiReportDraft')}</pre>
          <div style={{ display: 'flex', gap: 8, marginTop: 8 }}>
            <button onClick={() => { navigator.clipboard.writeText(localStorage.getItem('aiReportDraft') || '') && alert('Copied to clipboard') }} style={{ padding: '6px 10px' }}>Copy</button>
            <button onClick={() => { const blob = new Blob([localStorage.getItem('aiReportDraft') || ''], { type: 'text/plain' }); const url = URL.createObjectURL(blob); const a = document.createElement('a'); a.href = url; a.download = 'AI_Report_Draft.txt'; document.body.appendChild(a); a.click(); a.remove(); URL.revokeObjectURL(url) }} style={{ padding: '6px 10px' }}>Export as TXT</button>
            <button onClick={() => { localStorage.removeItem('aiReportDraft'); window.location.reload() }} style={{ padding: '6px 10px' }}>Clear</button>
          </div>
        </div>
      )}

    </div>
  )
}

export default Reports