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

export const AuthProvider = ({ children }) => {
  const initialToken = localStorage.getItem(TOKEN_STORAGE_KEY)
  const [token, setToken] = useState(initialToken)
  const [user, setUser] = useState(initialToken ? decodeUserFromToken(initialToken) : null)

  const login = (newToken) => {
    localStorage.setItem(TOKEN_STORAGE_KEY, newToken)
    setToken(newToken)
    setUser(decodeUserFromToken(newToken))
  }

  const logout = () => {
    localStorage.removeItem(TOKEN_STORAGE_KEY)
    setToken(null)
    setUser(null)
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

