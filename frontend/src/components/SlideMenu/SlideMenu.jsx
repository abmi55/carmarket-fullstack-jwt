import { Link } from 'react-router-dom'
import styles from './SlideMenu.module.css'

function SlideMenu({ isOpen, onOpenUserCard, onClose }) {
  return (
    <>
      <button
        type="button"
        aria-label="Stäng meny"
        className={`${styles.backdrop} ${isOpen ? styles.backdropOpen : ''}`}
        onClick={onClose}
      />
      <aside className={`${styles.menu} ${isOpen ? styles.open : ''}`} aria-hidden={!isOpen}>
        <Link className={styles.item} to="/" onClick={onClose}>
          Home
        </Link>
        <Link className={styles.item} to="/bilar" onClick={onClose}>
          Begagnade bilar
        </Link>
        <Link className={styles.item} to="/skapa-konto" onClick={onClose}>
          Sign up
        </Link>
        <button type="button" className={styles.itemButton} onClick={() => onOpenUserCard(false)}>
          Log in
        </button>
        <button type="button" className={styles.itemButton} onClick={() => onOpenUserCard(true)}>
          Login as Admin
        </button>
      </aside>
    </>
  )
}

export default SlideMenu
