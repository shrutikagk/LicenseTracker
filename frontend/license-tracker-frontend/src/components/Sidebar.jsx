import { NavLink, useNavigate } from 'react-router-dom'
import {
  LayoutDashboard,
  Server,
  KeyRound,
  Link2,
  Bell,
  FileText,
  ShieldCheck,
  Bot,
  Users,
  Bug,
  LogOut
} from 'lucide-react'

export default function Sidebar() {
  const navigate = useNavigate()
  const role = (localStorage.getItem('role') || 'USER').toUpperCase()

  const logout = () => {
    localStorage.clear()
    navigate('/')
  }

  // ✅ CENTRAL MENU CONFIG (THIS WAS MISSING)
  const menuItems = [
    { label: 'Dashboard', path: '/dashboard', icon: LayoutDashboard, roles: ['ADMIN', 'USER', 'AUDITOR'] },
    { label: 'Devices', path: '/devices', icon: Server, roles: ['ADMIN', 'USER', 'AUDITOR'] },
    { label: 'Licenses', path: '/licenses', icon: KeyRound, roles: ['ADMIN', 'USER'] },
    { label: 'Assignments', path: '/assignments', icon: Link2, roles: ['ADMIN', 'USER'] },
    { label: 'Alerts', path: '/alerts', icon: Bell, roles: ['ADMIN', 'AUDITOR'] },
    { label: 'Reports', path: '/reports', icon: FileText, roles: ['ADMIN', 'AUDITOR'] },
    { label: 'Audit Logs', path: '/audit-logs', icon: ShieldCheck, roles: ['ADMIN', 'AUDITOR'] },
    { label: 'AI Bot', path: '/ai', icon: Bot, roles: ['ADMIN', 'USER', 'AUDITOR'] },
    { label: 'Users', path: '/users', icon: Users, roles: ['ADMIN'] },
    { label: 'Debug', path: '/debug', icon: Bug, roles: ['ADMIN'] }
  ]

  return (
    <aside style={styles.sidebar}>
      {/* BRAND */}
      <div style={styles.brand}>
        <div style={styles.logo}>LT</div>
        <div>
          <div style={styles.appName}>License Tracker</div>
          <div style={styles.role}>{role}</div>
        </div>
      </div>

      {/* MENU */}
      <nav style={styles.menu}>
        {menuItems
          .filter(item => item.roles.includes(role))
          .map(({ label, path, icon: Icon }) => (
            <NavLink
              key={path}
              to={path}
              style={({ isActive }) => ({
                ...styles.item,
                ...(isActive ? styles.active : {})
              })}
            >
              <Icon size={18} />
              {label}
            </NavLink>
          ))}
      </nav>

      {/* FOOTER */}
      <div style={styles.footer}>
        <button onClick={logout} style={styles.logout}>
          <LogOut size={16} />
          Logout
        </button>
      </div>
    </aside>
  )
}

/* ===================== STYLES ===================== */

const styles = {
  sidebar: {
    width: 260,
    height: '100vh',
    background: 'linear-gradient(180deg, #0f172a, #020617)',
    color: '#e5e7eb',
    display: 'flex',
    flexDirection: 'column',
    padding: '16px',
    boxShadow: '4px 0 20px rgba(0,0,0,0.4)'
  },

  brand: {
    display: 'flex',
    gap: 12,
    alignItems: 'center',
    marginBottom: 30
  },

  logo: {
    background: 'linear-gradient(135deg, #38bdf8, #6366f1)',
    color: '#020617',
    fontWeight: 900,
    borderRadius: 10,
    width: 42,
    height: 42,
    display: 'flex',
    alignItems: 'center',
    justifyContent: 'center'
  },

  appName: {
    fontSize: 16,
    fontWeight: 700
  },

  role: {
    fontSize: 12,
    color: '#94a3b8'
  },

  menu: {
    display: 'flex',
    flexDirection: 'column',
    gap: 6,
    flex: 1
  },

  item: {
    display: 'flex',
    alignItems: 'center',
    gap: 12,
    padding: '10px 14px',
    borderRadius: 10,
    textDecoration: 'none',
    color: '#cbd5f5',
    fontSize: 14,
    transition: 'all 0.2s ease'
  },

  active: {
    background: 'rgba(99,102,241,0.15)',
    color: '#fff',
    boxShadow: 'inset 3px 0 0 #6366f1'
  },

  footer: {
    borderTop: '1px solid rgba(255,255,255,0.1)',
    paddingTop: 12
  },

  logout: {
    width: '100%',
    background: 'transparent',
    border: '1px solid rgba(255,255,255,0.15)',
    color: '#fca5a5',
    padding: '10px',
    borderRadius: 10,
    cursor: 'pointer',
    display: 'flex',
    gap: 10,
    alignItems: 'center',
    justifyContent: 'center'
  }
}
