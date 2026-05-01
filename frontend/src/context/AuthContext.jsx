import { createContext, useContext, useMemo, useState } from 'react'
import { TOKEN_STORAGE_KEY } from '../api/axios'

const AuthContext = createContext(null)

const parseJwtPayload = (token) => {
  try {
    const parts = token.split('.')

    if (parts.length < 2) {
      return null
    }

    const base64 = parts[1].replace(/-/g, '+').replace(/_/g, '/')
    const padded = base64.padEnd(Math.ceil(base64.length / 4) * 4, '=')
    const decoded = atob(padded)
    const utf8 = decodeURIComponent(
      decoded
        .split('')
        .map((char) => `%${char.charCodeAt(0).toString(16).padStart(2, '0')}`)
        .join('')
    )

    return JSON.parse(utf8)
  } catch {
    return null
  }
}

const normalizeExpToMs = (exp) => {
  if (!exp || Number.isNaN(Number(exp))) {
    return null
  }

  const numericExp = Number(exp)
  return numericExp > 1_000_000_000_000 ? numericExp : numericExp * 1000
}

export const isTokenExpired = (token) => {
  const payload = parseJwtPayload(token)

  if (!payload?.exp) {
    return false
  }

  const expMs = normalizeExpToMs(payload.exp)

  if (!expMs) {
    return false
  }

  return Date.now() >= expMs
}

const decodeUserFromToken = (token) => {
  const payload = parseJwtPayload(token)

  if (!payload) {
    return null
  }

  return {
    id: payload.id ?? payload.userId ?? null,
    email: payload.email ?? payload.sub ?? '',
    role: payload.role ?? null,
  }
}

const readStoredAuth = () => {
  const storedToken = localStorage.getItem(TOKEN_STORAGE_KEY)

  if (!storedToken || isTokenExpired(storedToken)) {
    localStorage.removeItem(TOKEN_STORAGE_KEY)
    return { token: null, user: null }
  }

  const storedUser = decodeUserFromToken(storedToken)

  if (!storedUser) {
    localStorage.removeItem(TOKEN_STORAGE_KEY)
    return { token: null, user: null }
  }

  return { token: storedToken, user: storedUser }
}

export const AuthProvider = ({ children }) => {
  const [authState, setAuthState] = useState(readStoredAuth)
  const { token, user } = authState

  const login = (newToken) => {
    const nextUser = decodeUserFromToken(newToken)

    if (!nextUser || isTokenExpired(newToken)) {
      localStorage.removeItem(TOKEN_STORAGE_KEY)
      setAuthState({ token: null, user: null })
      return
    }

    localStorage.setItem(TOKEN_STORAGE_KEY, newToken)
    setAuthState({ token: newToken, user: nextUser })
  }

  const logout = () => {
    localStorage.removeItem(TOKEN_STORAGE_KEY)
    setAuthState({ token: null, user: null })
  }

  const isAdmin = () => user?.role === 'ADMIN'

  const value = useMemo(
    () => ({
      user,
      token,
      login,
      logout,
      isAdmin,
    }),
    [user, token]
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export const useAuth = () => {
  const context = useContext(AuthContext)

  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider')
  }

  return context
}

