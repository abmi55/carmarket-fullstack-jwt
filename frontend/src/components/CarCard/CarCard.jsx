import { Link } from 'react-router-dom'
import styles from './CarCard.module.css'
import { extractMileage } from '../../utils/mileage'

const formatPrice = (value) =>
  new Intl.NumberFormat('sv-SE', {
    style: 'currency',
    currency: 'SEK',
    maximumFractionDigits: 0,
  }).format(value)

function CarCard({ listing }) {
  const status = listing.status || 'UNKNOWN'
  const mileage = extractMileage(listing)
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
          <img src="/icons/car.svg" alt="" aria-hidden="true" className={styles.icon} />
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
