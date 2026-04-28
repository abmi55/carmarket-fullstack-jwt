import './App.css'

function App() {
  return (
    <main className="page-shell">
      <section className="hero">
        <header className="top-nav" aria-label="Main navigation">
          <button type="button" className="nav-icon" aria-label="Open menu">
            <img src="/icons/menu.svg" alt="" aria-hidden="true" />
          </button>
          <p className="logo">CAR MARKET</p>
          <button type="button" className="nav-icon" aria-label="Open account">
            <img src="/icons/user.svg" alt="" aria-hidden="true" />
          </button>
        </header>

        <div className="hero-copy">
          <p className="hero-intro">VÃ¤lkommen till Car Market</p>
          <h1>HITTA DIN NÃ„STA BIL</h1>
          <p className="hero-text">
            SÃ¶k bland noggrant utvalda annonser, filtrera pÃ¥ sekunder
            <br />
            och hitta bilen som matchar din vardag.
          </p>
          <button type="button" className="hero-button">
            Antal bilar till salu
          </button>
        </div>
      </section>

      <section className="category-strip" aria-label="Car categories">
        <img src="/icons/car.svg" alt="" aria-hidden="true" className="category-car" />
        <button type="button" className="used-car-button">
          Begagnade bilar
        </button>
      </section>

      <section className="seller-section" aria-label="For sellers">
        <article className="seller-card">
          <p className="seller-eyebrow">FÃ–R SÃ„LJARE</p>
          <h2>Annonsera din bil - helt gratis</h2>
          <p className="seller-copy">
            NÃ¥ tusentals bilkÃ¶pare pÃ¥ CarMarket. Kom igÃ¥ng pÃ¥
            <br />
            nÃ¥gra minuter.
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
              <p>Registrera dig gratis pÃ¥ bara nÃ¥gra sekunder.</p>
            </div>

            <div className="step">
              <div className="step-icon">
                <svg viewBox="0 0 24 24" aria-hidden="true">
                  <path d="M12 5a1 1 0 0 1 1 1v5h5a1 1 0 1 1 0 2h-5v5a1 1 0 1 1-2 0v-5H6a1 1 0 1 1 0-2h5V6a1 1 0 0 1 1-1Z" />
                </svg>
              </div>
              <span className="step-number">2</span>
              <h3>LÃ¤gg upp din annons</h3>
              <p>Fyll i bilens uppgifter, bilder och ditt pris.</p>
            </div>
          </div>

          <button type="button" className="seller-cta">
            Skapa konto och sÃ¤lj nu
          </button>
        </article>
      </section>
    </main>
  )
}

export default App

