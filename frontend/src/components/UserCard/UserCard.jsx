import { useState } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import { publicApi } from '../../api/axios'
import styles from './UserCard.module.css'

function UserCard({ onClose, adminIntent = false }) {
  const { user, login, logout, isAdmin } = useAuth()
  const [identifier, setIdentifier] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const handleSubmit = async (event) => {
    event.preventDefault()

    if (!identifier.trim() || !password) {
      setError('Fyll i användarnamn och lösenord.')
      return
    }

    setLoading(true)
    setError('')

    try {
      const response = await publicApi.post('/api/auth/login', {
        username: identifier.trim(),
        password,
      })

      login(response.data.token)
      onClose()
      setIdentifier('')
      setPassword('')
    } catch {
      setError('Fel användarnamn/lösenord. Försök igen.')
    } finally {
      setLoading(false)
    }
  }

  if (user) {
    return (
      <section className={styles.card} role="dialog" aria-label="Användarkort">
        <p className={styles.title}>Inloggad</p>
        <p className={styles.welcome}>Välkommen, {user.email || 'användare'}.</p>

        <Link className={styles.linkButton} to="/min-sida" onClick={onClose}>
          Min sida
        </Link>

        {isAdmin() && (
          <Link className={styles.linkButton} to="/admin" onClick={onClose}>
            Adminpanel
          </Link>
        )}

        <button
          type="button"
          className={styles.logoutButton}
          onClick={() => {
            logout()
            onClose()
          }}
        >
          Logga ut
        </button>
      </section>
    )
  }

  return (
    <section className={styles.card} role="dialog" aria-label="Loginkort">
      <p className={styles.title}>{adminIntent ? 'Login as Admin' : 'Logga in'}</p>
      <form className={styles.form} onSubmit={handleSubmit}>
        <label className={styles.label} htmlFor="emailInput">
          Användarnamn
        </label>
        <input
          id="emailInput"
          className={styles.input}
          type="text"
          value={identifier}
          onChange={(event) => setIdentifier(event.target.value)}
          autoComplete="username"
        />

        <label className={styles.label} htmlFor="passwordInput">
          Lösenord
        </label>
        <input
          id="passwordInput"
          className={styles.input}
          type="password"
          value={password}
          onChange={(event) => setPassword(event.target.value)}
          autoComplete="current-password"
        />

        {error && <p className={styles.error}>{error}</p>}

        <button type="submit" className={styles.loginButton} disabled={loading}>
          {loading ? 'Loggar in...' : 'Logga in'}
        </button>
      </form>

      <Link className={styles.signUpLink} to="/skapa-konto" onClick={onClose}>
        Inget konto? Sign up
      </Link>
    </section>
  )
}

export default UserCard
