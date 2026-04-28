import { useEffect, useState } from 'react'
import { Navigate } from 'react-router-dom'
import { isTokenExpired, useAuth } from '../context/AuthContext'

function ProtectedRoute({ children, requireAdmin = false }) {
  const { token, logout, isAdmin } = useAuth()
  const [expired, setExpired] = useState(false)

  useEffect(() => {
    if (token && isTokenExpired(token)) {
      logout()
      setExpired(true)
    }
  }, [token, logout])

  if (!token || expired) {
    return <Navigate to="/" replace />
  }

  if (requireAdmin && !isAdmin()) {
    return <Navigate to="/" replace />
  }

  return children
}

export default ProtectedRoute

