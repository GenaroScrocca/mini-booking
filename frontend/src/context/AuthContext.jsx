import { useEffect, useState } from 'react'
import { AuthContext } from './auth.js'
import api from '../services/api.js'

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    const controller = new AbortController()
    const interceptor = api.interceptors.response.use(undefined, (error) => {
      if (error.response?.status === 401) setUser(null)
      return Promise.reject(error)
    })

    api.get('/auth/me', { signal: controller.signal })
      .then(({ data }) => {
        if (!controller.signal.aborted) setUser(data)
      })
      .catch(() => {
        if (!controller.signal.aborted) setUser(null)
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false)
      })

    return () => {
      controller.abort()
      api.interceptors.response.eject(interceptor)
    }
  }, [])

  function login(userResponse) {
    setUser(userResponse)
  }

  async function logout() {
    await api.post('/auth/logout')
    setUser(null)
  }

  const isSuperAdmin = user?.rol?.nombre === 'SUPER_ADMIN'
  const canAdmin = isSuperAdmin || user?.rol?.nombre === 'ADMIN'

  return (
    <AuthContext.Provider value={{ user, loading, canAdmin, isSuperAdmin, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}
