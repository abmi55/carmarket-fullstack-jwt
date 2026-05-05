import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { publicApi } from '../../api/axios'
import { useAuth } from '../../context/AuthContext'
import styles from './RegisterPage.module.css'

function RegisterPage() {
  const navigate = useNavigate()
  const { login } = useAuth()
  const [formData, setFormData] = useState({
    firstName: '',
    lastName: '',
    email: '',
    password: '',
    confirmPassword: '',
  })
  const [error, setError] = useState('')
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [createdUsername, setCreatedUsername] = useState('')

  const buildUsername = () => {
    const base = `${formData.firstName}${formData.lastName}`.toLowerCase()
    const normalized = base.replace(/[^a-z0-9]/g, '')

    if (normalized.length >= 3) {
      return normalized
    }

    const emailPrefix = formData.email.split('@')[0]?.toLowerCase() || 'user'
    return emailPrefix.replace(/[^a-z0-9]/g, '')
  }

  const handleChange = (event) => {
    const { name, value } = event.target
    setFormData((prev) => ({ ...prev, [name]: value }))
  }

  const handleSubmit = async (event) => {
    event.preventDefault()

    const { firstName, lastName, email, password, confirmPassword } = formData

    if (!firstName || !lastName || !email || !password || !confirmPassword) {
      setError('Alla fält är obligatoriska.')
      return
    }

    if (password !== confirmPassword) {
      setError('Lösenorden matchar inte.')
      return
    }

    setError('')
    setIsSubmitting(true)
    const username = buildUsername()

    try {
      const response = await publicApi.post('/api/auth/register', {
        username,
        email,
        password,
      })

      login(response.data.token)
      setCreatedUsername(username)
    } catch (submitError) {
      const message = submitError?.response?.data?.message || 'Registrering misslyckades. Försök igen.'
      setError(message)
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <main className={styles.page}>
      <section className={styles.card}>
        <h1>Skapa konto</h1>
        <form className={styles.form} onSubmit={handleSubmit}>
          <label htmlFor="firstName">Förnamn</label>
          <input id="firstName" name="firstName" value={formData.firstName} onChange={handleChange} />

          <label htmlFor="lastName">Efternamn</label>
          <input id="lastName" name="lastName" value={formData.lastName} onChange={handleChange} />

          <label htmlFor="email">E-post</label>
          <input id="email" type="email" name="email" value={formData.email} onChange={handleChange} />

          <label htmlFor="password">Lösenord</label>
          <input id="password" type="password" name="password" value={formData.password} onChange={handleChange} />

          <label htmlFor="confirmPassword">Bekräfta lösenord</label>
          <input
            id="confirmPassword"
            type="password"
            name="confirmPassword"
            value={formData.confirmPassword}
            onChange={handleChange}
          />

          {error && <p className={styles.error}>{error}</p>}

          <button type="submit" disabled={isSubmitting}>
            {isSubmitting ? 'Skapar konto...' : 'Skapa konto'}
          </button>
        </form>

        <Link to="/?openLogin=1" className={styles.loginLink}>
          Har du redan ett konto? Logga in
        </Link>
      </section>

      {createdUsername && (
        <>
          <button
            type="button"
            aria-label="Stäng bekräftelse"
            className={styles.overlay}
            onClick={() => setCreatedUsername('')}
          />
          <section className={styles.successCard} role="dialog" aria-label="Kontot har skapats">
            <h2>Konto skapat</h2>
            <p>Ditt konto har skapats.</p>
            <p>
              Ditt användarnamn är <strong>{createdUsername}</strong>.
            </p>
            <p>Använd detta användarnamn när du loggar in, inte din e-postadress.</p>
            <button
              type="button"
              className={styles.successButton}
              onClick={() => navigate('/min-sida', { replace: true })}
            >
              Gå till min sida
            </button>
          </section>
        </>
      )}
    </main>
  )
}

export default RegisterPage
