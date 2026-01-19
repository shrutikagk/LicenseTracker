import { useEffect, useState } from 'react'
import axiosInstance from '../api/axiosConfig'

function AuditLogs() {
  const [logs, setLogs] = useState([])

  useEffect(() => {
    axiosInstance.get('/api/audit-logs')
      .then(res => setLogs(res.data))
      .catch(err => console.error(err))
  }, [])

  return (
    <div className="Table-Container"style={{ padding: '20px' }}>
      <h2>Audit Logs</h2>

      <table border="1" cellPadding="10">
        <thead>
          <tr>
            <th>Log ID</th>
            <th>Entity Type</th>
            <th>Entity ID</th>
            <th>Action</th>
            <th>User</th>
            <th>IP</th>
            <th>Timestamp</th>
            <th>Details</th>
          </tr>
        </thead>

        <tbody>
          {logs.map(log => (
            <tr key={log.logId}>
              <td>{log.logId}</td>
              <td>{log.entityType}</td>
              <td>{log.entityId}</td>
              <td>{log.action}</td>
              <td>{log.username}</td>
              <td>{log.ipAddress}</td>
              <td>{log.timestamp}</td>
              <td>{log.details}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

export default AuditLogs
