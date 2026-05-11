import { useEffect, useMemo, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import api, { API_BASE_URL } from '../../api/axios'
import { useAuth } from '../../context/AuthContext'
import styles from './CarDetailPage.module.css'
import { extractMileage } from '../../utils/mileage'

const FALLBACK_IMAGES = ['/pics/Copilot_20260426_170410.png', '/icons/car.svg']
const ABSOLUTE_URL_PATTERN = /^https?:\/\//i

const normalizeImageUrl = (url) => {
  if (typeof url !== 'string' || url.trim() === '') {
    return null
  }

  const trimmedUrl = url.trim()
  return ABSOLUTE_URL_PATTERN.test(trimmedUrl) ? trimmedUrl : `${API_BASE_URL}${trimmedUrl}`
}

function CarDetailPage() {
  const { id } = useParams()
  const { token } = useAuth()
  const [listing, setListing] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [activeImageIndex, setActiveImageIndex] = useState(0)

  useEffect(() => {
    let isMounted = true

    const fetchListing = async () => {
      setLoading(true)
      setError('')

      try {
        const response = await api.get(`/api/listings/${id}`)

        if (isMounted) {
          setListing(response.data)
          setActiveImageIndex(0)
        }
      } catch {
        if (isMounted) {
          setError('Kunde inte hämta bilens detaljer.')
        }
      } finally {
        if (isMounted) {
          setLoading(false)
        }
      }
    }

    fetchListing()

    return () => {
      isMounted = false
    }
  }, [id])

  const images = useMemo(() => {
    const dynamicImages = Array.isArray(listing?.images)
      ? listing.images
      : listing?.imageUrls || listing?.photos || listing?.photoUrls || listing?.carImages || []

    const valid = Array.isArray(dynamicImages)
      ? dynamicImages
        .map((image) => {
          if (typeof image === 'string') {
            return normalizeImageUrl(image)
          }

          if (image && typeof image === 'object') {
            return normalizeImageUrl(image.url)
          }

          return null
        })
        .filter(Boolean)
      : []

    const result = valid.length > 0 ? valid.slice(0, 6) : FALLBACK_IMAGES
    return result.slice(0, 6)
  }, [listing])

  const currentImage = images[activeImageIndex] || FALLBACK_IMAGES[0]
  const mileage = extractMileage(listing)

  const nextImage = () => {
    setActiveImageIndex((prev) => (prev + 1) % images.length)
  }

  const prevImage = () => {
    setActiveImageIndex((prev) => (prev - 1 + images.length) % images.length)
  }

  return (
    <main className={styles.page}>
      <div className={styles.container}>
        <Link to="/bilar" className={styles.backLink}>
          ← Tillbaka till alla bilar
        </Link>

        {loading && <p className={styles.state}>Laddar bildetaljer...</p>}
        {error && <p className={styles.error}>{error}</p>}

        {!loading && !error && listing && (
          <section className={styles.layout}>
            <article className={styles.gallery}>
              <div className={styles.imageStage}>
                <img src={currentImage} alt={`${listing.brand} ${listing.model}`} className={styles.mainImage} />

                {images.length > 1 && (
                  <>
                    <button type="button" className={styles.navArrow} onClick={prevImage} aria-label="Föregående bild">
                      ←
                    </button>
                    <button
                      type="button"
                      className={`${styles.navArrow} ${styles.navArrowRight}`}
                      onClick={nextImage}
                      aria-label="Nästa bild"
                    >
                      →
                    </button>
                  </>
                )}
              </div>

              <div className={styles.thumbnailRow}>
                {images.map((image, index) => (
                  <button
                    key={`${image}-${index}`}
                    type="button"
                    className={index === activeImageIndex ? `${styles.thumb} ${styles.thumbActive}` : styles.thumb}
                    onClick={() => setActiveImageIndex(index)}
                    aria-label={`Visa bild ${index + 1}`}
                  >
                    <img src={image} alt="" aria-hidden="true" />
                  </button>
                ))}
              </div>
            </article>

            <article className={styles.details}>
              <h1>{listing.brand} {listing.model}</h1>
              <p className={styles.price}>{new Intl.NumberFormat('sv-SE').format(listing.price)} kr</p>

              <ul className={styles.detailList}>
                <li><strong>Märke:</strong> {listing.brand}</li>
                <li><strong>Modell:</strong> {listing.model}</li>
                <li><strong>År:</strong> {listing.year}</li>
                <li><strong>Registreringsnummer:</strong> {listing.registrationNumber || 'Saknas'}</li>
                <li><strong>Miltal:</strong> {mileage !== null ? `${new Intl.NumberFormat('sv-SE').format(mileage)} km` : 'Saknas'}</li>
                <li><strong>Pris:</strong> {new Intl.NumberFormat('sv-SE').format(listing.price)} kr</li>
                <li><strong>Beskrivning:</strong> {listing.description || 'Ingen beskrivning tillagd.'}</li>
                <li><strong>Säljare:</strong> {listing.username || 'Okänd'}</li>
                <li><strong>Status:</strong> {listing.status}</li>
              </ul>

              {token ? (
                <button type="button" className={styles.contactButton}>
                  Kontakta säljare
                </button>
              ) : (
                <p className={styles.loginHint}>Logga in för att kontakta säljaren.</p>
              )}
            </article>
          </section>
        )}
      </div>
    </main>
  )
}

export default CarDetailPage
