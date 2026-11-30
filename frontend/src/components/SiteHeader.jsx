import { useState } from 'react'
import { Link, NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/auth.js'

function SiteHeader() {
  const { user, loading, canAdmin, logout } = useAuth()
  const navigate = useNavigate()
  const [closing, setClosing] = useState(false)
  const [logoutError, setLogoutError] = useState('')

  async function handleLogout() {
    setClosing(true)
    setLogoutError('')
    try {
      await logout()
      navigate('/', { replace: true })
    } catch {
      setLogoutError('No se pudo cerrar la sesión. Intentá nuevamente.')
    } finally {
      setClosing(false)
    }
  }

  return (
    <header className="site-header">
      <div className="header-inner">
        <Link className="brand" to="/">Mini Booking</Link>
        <nav className="site-nav" aria-label="Navegación principal">
          <NavLink to="/" end>Inicio</NavLink>
          {!loading && (user ? (
            <>
              <NavLink to="/mis-reservas">Mis reservas</NavLink>
              {canAdmin && (
                <NavLink to="/administracion">Administración</NavLink>
              )}
              <span className="header-greeting">Hola, {user.nombre}</span>
              <button className="logout-button" type="button" onClick={handleLogout} disabled={closing}>
                Cerrar sesión
              </button>
              {logoutError && <span role="alert">{logoutError}</span>}
            </>
          ) : (
            <>
              <NavLink to="/login">Iniciar sesión</NavLink>
              <NavLink to="/register">Registrarse</NavLink>
            </>
          ))}
        </nav>
      </div>
    </header>
  )
}

export default SiteHeader
