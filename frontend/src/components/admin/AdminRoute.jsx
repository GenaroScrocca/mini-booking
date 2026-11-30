import { Navigate } from 'react-router-dom'
import { useAuth } from '../../context/auth.js'

function AdminRoute({ children }) {
  const { canAdmin, loading } = useAuth()
  if (loading) return <p role="status">Verificando sesión...</p>
  return canAdmin ? children : <Navigate to="/" replace />
}

export default AdminRoute
