import { Link } from 'react-router-dom'
import { API_BASE_URL } from '../../api/axios'
import styles from './CarCard.module.css'
import { extractMileage } from '../../utils/mileage'

const ABSOLUTE_URL_PATTERN = /^https?:\/\//i

const formatPrice = (value) =>
  new Intl.NumberFormat('sv-SE', {
    style: 'currency',
    currency: 'SEK',
    maximumFractionDigits: 0,
  }).format(value)

const normalizeImageUrl = (url) => {
  if (typeof url !== 'string' || url.trim() === '') {
    return '/icons/car.svg'
  }

  const trimmedUrl = url.trim()
  return ABSOLUTE_URL_PATTERN.test(trimmedUrl) ? trimmedUrl : `${API_BASE_URL}${trimmedUrl}`
}

function CarCard({ listing }) {
  const status = listing.status || 'UNKNOWN'
  const mileage = extractMileage(listing)
  const primaryImage = normalizeImageUrl(listing.images?.[0]?.url)
  const statusClass =
    status === 'ACTIVE'
      ? styles.active
      : status === 'SOLD'
        ? styles.sold
        : styles.removed

  return (
    <Link to={`/bil/${listing.id}`} className={styles.linkCard}>
      <article className={styles.card}>
        <div className={styles.imageWrap}>
          <img src={primaryImage} alt={`${listing.brand} ${listing.model}`} className={styles.icon} />
        </div>

        <div className={styles.body}>
          <h3>{listing.brand} {listing.model}</h3>
          <p className={styles.year}>Årsmodell {listing.year}</p>
          <p className={styles.year}>Miltal {mileage !== null ? `${new Intl.NumberFormat('sv-SE').format(mileage)} km` : 'saknas'}</p>
          <p className={styles.price}>{formatPrice(listing.price)}</p>
          <span className={`${styles.status} ${statusClass}`}>{status}</span>
        </div>
      </article>
    </Link>
  )
}

export default CarCard
