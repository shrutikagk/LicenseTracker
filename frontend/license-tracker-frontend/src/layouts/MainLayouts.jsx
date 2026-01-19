import Sidebar from '../components/Sidebar'

export default function MainLayout({ children, setAuthenticated }) {
  return (
    <div style={layout.container}>
      {/* ✅ NEW SIDEBAR */}
      <Sidebar />

      {/* ✅ MAIN CONTENT */}
      <main style={layout.content}>
        {children}
      </main>
    </div>
  )
}

const layout = {
  container: {
    display: 'flex',
    minHeight: '100vh',
    background: '#020617'
  },
  content: {
    flex: 1,
    padding: '24px',
    overflowY: 'auto'
  }
}
