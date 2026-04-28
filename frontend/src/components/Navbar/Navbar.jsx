import styles from './Navbar.module.css'

function Navbar({ onMenuToggle, onUserToggle, menuButtonRef, userButtonRef }) {
  return (
    <header className={styles.navbar}>
      <button
        type="button"
        className={styles.iconButton}
        aria-label="Öppna meny"
        onClick={onMenuToggle}
        ref={menuButtonRef}
      >
        <img src="/icons/menu.svg" alt="" aria-hidden="true" />
      </button>
      <p className={styles.logo}>CAR MARKET</p>
      <button
        type="button"
        className={styles.iconButton}
        aria-label="Öppna användarkort"
        onClick={onUserToggle}
        ref={userButtonRef}
      >
        <img src="/icons/user.svg" alt="" aria-hidden="true" />
      </button>
    </header>
  )
}

export default Navbar
