function UserRoleButton() {
  const role = (localStorage.getItem('role') || 'GUEST').toUpperCase()

  const roleStyle = {
    ADMIN: { background: '#1976d2', label: 'ADMIN 👤' },
    USER: { background: '#2e7d32', label: 'ENGINEER 👷' },
    AUDITOR: { background: '#6a1b9a', label: 'AUDITOR 🕵️' },
    GUEST: { background: '#757575', label: 'GUEST' }
  }

  const { background, label } = roleStyle[role] || roleStyle.GUEST

  return (
    <button
      style={{
        backgroundColor: background,
        color: 'white',
        border: 'none',
        borderRadius: '20px',
        padding: '6px 14px',
        cursor: 'default',
        fontWeight: 'bold'
      }}
      title={`Logged in as ${role}`}
    >
      {label}
    </button>
  )
}

export default UserRoleButton
