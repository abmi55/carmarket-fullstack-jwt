import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import '../../App.css'
import styles from './HomePage.module.css'
import api from '../../api/axios'

function HomePage() {
  const [listingCount, setListingCount] = useState(null)

  useEffect(() => {
    let isMounted = true

    const fetchListingCount = async () => {
      try {
        const response = await api.get('/api/listings')

        if (isMounted && Array.isArray(response.data)) {
          setListingCount(response.data.length)
        }
      } catch {
        if (isMounted) {
          setListingCount(null)
        }
      }
    }

    fetchListingCount()

    return () => {
      isMounted = false
    }
  }, [])

  return (
    <div className={styles.page}>
      <main className="page-shell">
        <section className={styles.heroWrap}>
          <section className="hero">
            <div className="hero-copy">
              <p className="hero-intro">Välkommen till Car Market</p>
              <h1>HITTA DIN NÄSTA BIL</h1>
              <p className="hero-text">
                Sök bland noggrant utvalda annonser, filtrera på sekunder
                <br />
                och hitta bilen som matchar din vardag.
              </p>
              <Link to="/bilar" className={`${styles.actionLink} hero-button`}>
                {listingCount !== null ? `${listingCount} bilar till salu` : 'Antal bilar till salu'}
              </Link>
            </div>
          </section>
        </section>

        <section className="category-strip" aria-label="Car categories">
          <Link to="/bilar" className={`${styles.actionLink} category-item`}>
            <img src="/icons/car.svg" alt="" aria-hidden="true" className="category-car" />
            <span>Begagnade bilar</span>
          </Link>
        </section>

        <section className="seller-section" aria-label="For sellers">
          <article className="seller-card">
            <p className="seller-eyebrow">FÖR SÄLJARE</p>
            <h2>Annonsera din bil - helt gratis</h2>
            <p className="seller-copy">
              Nå tusentals bilköpare på CarMarket. Kom igång på
              <br />
              några minuter.
            </p>

            <div className="steps">
              <div className="step">
                <div className="step-icon">
                  <svg viewBox="0 0 24 24" aria-hidden="true">
                    <path d="M12 3.5a4 4 0 1 1-4 4 4 4 0 0 1 4-4Zm0 9c3.6 0 6.5 2.2 6.5 5v.5H5.5V17.5c0-2.8 2.9-5 6.5-5Z" />
                  </svg>
                </div>
                <span className="step-number">1</span>
                <h3>Skapa ett konto</h3>
                <p>Registrera dig gratis på bara några sekunder.</p>
              </div>

              <div className="step">
                <div className="step-icon">
                  <svg viewBox="0 0 24 24" aria-hidden="true">
                    <path d="M12 5a1 1 0 0 1 1 1v5h5a1 1 0 1 1 0 2h-5v5a1 1 0 1 1-2 0v-5H6a1 1 0 1 1 0-2h5V6a1 1 0 0 1 1-1Z" />
                  </svg>
                </div>
                <span className="step-number">2</span>
                <h3>Lägg upp din annons</h3>
                <p>Fyll i bilens uppgifter, bilder och ditt pris.</p>
              </div>
            </div>

            <Link to="/skapa-konto" className={`${styles.actionLink} seller-cta`}>
              Skapa konto och sälj nu
            </Link>
          </article>
        </section>
      </main>
    </div>
  )
}

export default HomePage
