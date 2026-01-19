import { useEffect, useState } from 'react'
import axiosInstance from '../api/axiosConfig'
import { getRole } from '../utils/auth'

function Users() {
  const [users, setUsers] = useState([])
  const [loading, setLoading] = useState(true)

  const [editingId, setEditingId] = useState(null)
  const [editRole, setEditRole] = useState('')
  const [editStatus, setEditStatus] = useState('')

  // 🆕 Add user form states
  const [showAddForm, setShowAddForm] = useState(false)
  const [newUsername, setNewUsername] = useState('')
  const [newPassword, setNewPassword] = useState('')
  const [newRole, setNewRole] = useState('USER')

  const role = getRole()

  // 🔹 Load users
  const loadUsers = () => {
    axiosInstance.get('/api/users')
      .then(res => {
        setUsers(res.data)
        setLoading(false)
      })
      .catch(err => {
        console.error('Load users failed:', err)
        setLoading(false)
      })
  }

  useEffect(() => {
    loadUsers()
  }, [])

  // 🆕 Add new user
  const handleAddUser = async (e) => {
    e.preventDefault()

    if (!newUsername || !newPassword) {
      alert('Username and password are required')
      return
    }

    try {
      await axiosInstance.post('/api/users', {
        username: newUsername,
        password: newPassword,
        role: newRole
      })

      // Reset form
      setNewUsername('')
      setNewPassword('')
      setNewRole('USER')
      setShowAddForm(false)

      // Reload users
      loadUsers()
      alert('User created successfully!')
    } catch (err) {
      console.error('Add user failed:', err)
      alert(err.response?.data?.message || 'Failed to create user')
    }
  }

  // 🔹 Start edit
  const startEdit = (u) => {
    setEditingId(u.id)
    setEditRole(u.role)
    setEditStatus(u.enabled ? 'ENABLED' : 'DISABLED')
  }

  // 🔹 Cancel edit
  const cancelEdit = () => {
    setEditingId(null)
  }

  // 🔹 Save edit
  const saveEdit = async (user) => {
    try {
      // Update role if changed
      if (user.role !== editRole) {
        await axiosInstance.put(
          `/api/users/${user.id}/role`,
          null,
          { params: { role: editRole } }
        )
      }

      // Update enabled/disabled status if changed
      const newEnabled = editStatus === 'ENABLED'
      if (user.enabled !== newEnabled) {
        await axiosInstance.put(`/api/users/${user.id}/toggle-status`)
      }

      setEditingId(null)
      loadUsers()
    } catch (err) {
      console.error('Save failed:', err)
      alert(err.response?.data?.message || 'Update failed')
    }
  }

  // 🔹 Delete user
  const deleteUser = (id) => {
    if (!window.confirm('Delete this user?')) return

    axiosInstance.delete(`/api/users/${id}`)
      .then(() => {
        loadUsers()
        alert('User deleted successfully!')
      })
      .catch(err =>
        alert(err.response?.data?.message || 'Failed to delete user')
      )
  }

  if (loading) return <p>Loading users...</p>

  return (
    <div style={{ padding: '20px' }}>
      <h2>User Management</h2>

      {/* 🆕 Add User Button */}
      <div style={{ marginBottom: '20px' }}>
        <button 
          onClick={() => setShowAddForm(!showAddForm)}
          style={{
            padding: '10px 20px',
            backgroundColor: '#4CAF50',
            color: 'white',
            border: 'none',
            borderRadius: '4px',
            cursor: 'pointer'
          }}
        >
          {showAddForm ? 'Cancel' : '+ Add New User'}
        </button>
      </div>

      {/* 🆕 Add User Form */}
      {showAddForm && (
        <div style={{
          border: '2px solid #4CAF50',
          padding: '20px',
          marginBottom: '20px',
          borderRadius: '8px',
          backgroundColor: '#f9f9f9'
        }}>
          <h3>Add New User</h3>
          <form onSubmit={handleAddUser}>
            <div style={{ marginBottom: '10px' }}>
              <label>
                Username: 
                <input
                  type="text"
                  value={newUsername}
                  onChange={(e) => setNewUsername(e.target.value)}
                  required
                  minLength={3}
                  style={{
                    marginLeft: '10px',
                    padding: '8px',
                    width: '200px'
                  }}
                />
              </label>
            </div>

            <div style={{ marginBottom: '10px' }}>
              <label>
                Password: 
                <input
                  type="password"
                  value={newPassword}
                  onChange={(e) => setNewPassword(e.target.value)}
                  required
                  minLength={6}
                  style={{
                    marginLeft: '10px',
                    padding: '8px',
                    width: '200px'
                  }}
                />
              </label>
            </div>

            <div style={{ marginBottom: '10px' }}>
              <label>
                Role: 
                <select
                  value={newRole}
                  onChange={(e) => setNewRole(e.target.value)}
                  style={{
                    marginLeft: '10px',
                    padding: '8px',
                    width: '200px'
                  }}
                >
                  <option value="ADMIN">ADMIN</option>
                  <option value="USER">USER</option>
                  <option value="AUDITOR">AUDITOR</option>
                </select>
              </label>
            </div>

            <button
              type="submit"
              style={{
                padding: '10px 20px',
                backgroundColor: '#4CAF50',
                color: 'white',
                border: 'none',
                borderRadius: '4px',
                cursor: 'pointer',
                marginRight: '10px'
              }}
            >
              Create User
            </button>

            <button
              type="button"
              onClick={() => setShowAddForm(false)}
              style={{
                padding: '10px 20px',
                backgroundColor: '#f44336',
                color: 'white',
                border: 'none',
                borderRadius: '4px',
                cursor: 'pointer'
              }}
            >
              Cancel
            </button>
          </form>
        </div>
      )}

      {/* Users Table */}
      <table border="1" cellPadding="10" style={{ width: '100%', borderCollapse: 'collapse' }}>
        <thead>
          <tr style={{ backgroundColor: '#f2f2f2' }}>
            <th>ID</th>
            <th>Username</th>
            <th>Role</th>
            <th>Status</th>
            <th>Actions</th>
          </tr>
        </thead>

        <tbody>
          {users.length === 0 ? (
            <tr>
              <td colSpan="5" style={{ textAlign: 'center' }}>No users found</td>
            </tr>
          ) : (
            users.map(u => (
              <tr key={u.id}>
                <td>{u.id}</td>
                <td>{u.username}</td>

                <td>
                  {editingId === u.id ? (
                    <select
                      value={editRole}
                      onChange={e => setEditRole(e.target.value)}
                    >
                      <option value="ADMIN">ADMIN</option>
                      <option value="USER">USER</option>
                      <option value="AUDITOR">AUDITOR</option>
                    </select>
                  ) : (
                    u.role
                  )}
                </td>

                <td>
                  {editingId === u.id ? (
                    <select
                      value={editStatus}
                      onChange={e => setEditStatus(e.target.value)}
                    >
                      <option value="ENABLED">ENABLED</option>
                      <option value="DISABLED">DISABLED</option>
                    </select>
                  ) : (
                    <span style={{
                      color: u.enabled ? 'green' : 'red',
                      fontWeight: 'bold'
                    }}>
                      {u.enabled ? 'ENABLED' : 'DISABLED'}
                    </span>
                  )}
                </td>

                <td>
                  {editingId === u.id ? (
                    <>
                      <button 
                        onClick={() => saveEdit(u)}
                        style={{
                          padding: '5px 10px',
                          backgroundColor: '#4CAF50',
                          color: 'white',
                          border: 'none',
                          borderRadius: '4px',
                          cursor: 'pointer',
                          marginRight: '5px'
                        }}
                      >
                        Save
                      </button>
                      <button 
                        onClick={cancelEdit}
                        style={{
                          padding: '5px 10px',
                          backgroundColor: '#f44336',
                          color: 'white',
                          border: 'none',
                          borderRadius: '4px',
                          cursor: 'pointer'
                        }}
                      >
                        Cancel
                      </button>
                    </>
                  ) : (
                    <>
                      <button 
                        onClick={() => startEdit(u)}
                        style={{
                          padding: '5px 10px',
                          backgroundColor: '#2196F3',
                          color: 'white',
                          border: 'none',
                          borderRadius: '4px',
                          cursor: 'pointer',
                          marginRight: '5px'
                        }}
                      >
                        Edit
                      </button>
                      <button 
                        onClick={() => deleteUser(u.id)}
                        style={{
                          padding: '5px 10px',
                          backgroundColor: '#f44336',
                          color: 'white',
                          border: 'none',
                          borderRadius: '4px',
                          cursor: 'pointer'
                        }}
                      >
                        Delete
                      </button>
                    </>
                  )}
                </td>
              </tr>
            ))
          )}
        </tbody>
      </table>
    </div>
  )
}

export default Users