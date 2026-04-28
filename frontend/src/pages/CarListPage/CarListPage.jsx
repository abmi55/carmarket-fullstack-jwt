import { useEffect, useMemo, useState } from 'react'
import api from '../../api/axios'
import CarCard from '../../components/CarCard/CarCard'
import styles from './CarListPage.module.css'

const initialFilters = {
  brand: '',
  model: '',
  minPrice: '',
  maxPrice: '',
  year: '',
  fuelType: '',
}

function CarListPage() {
  const [filters, setFilters] = useState(initialFilters)
  const [listings, setListings] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const hasFilters = useMemo(
    () => Object.values(filters).some((value) => String(value).trim() !== ''),
    [filters]
  )

  const fetchListings = async (currentFilters = filters) => {
    setLoading(true)
    setError('')

    try {
      if (Object.values(currentFilters).some((value) => String(value).trim() !== '')) {
        const params = {}

        Object.entries(currentFilters).forEach(([key, value]) => {
          if (String(value).trim() !== '') {
            params[key] = value
          }
        })

        const response = await api.get('/api/listings/search', { params })
        setListings(Array.isArray(response.data) ? response.data : [])
      } else {
        const response = await api.get('/api/listings')
        setListings(Array.isArray(response.data) ? response.data : [])
      }
    } catch {
      setError('Kunde inte hämta annonser. Försök igen.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    fetchListings(initialFilters)
  }, [])

  const handleFilterChange = (event) => {
    const { name, value } = event.target
    setFilters((prev) => ({ ...prev, [name]: value }))
  }

  const handleSearch = (event) => {
    event.preventDefault()
    fetchListings(filters)
  }

  const handleClear = () => {
    setFilters(initialFilters)
    fetchListings(initialFilters)
  }

  return (
    <main className={styles.page}>
      <div className={styles.container}>
        <aside className={styles.filters}>
          <h2>Filtrera bilar</h2>

          <form onSubmit={handleSearch}>
            <label htmlFor="brand">Märke</label>
            <input id="brand" name="brand" value={filters.brand} onChange={handleFilterChange} />

            <label htmlFor="model">Modell</label>
            <input id="model" name="model" value={filters.model} onChange={handleFilterChange} />

            <label htmlFor="year">År</label>
            <input id="year" name="year" type="number" value={filters.year} onChange={handleFilterChange} />

            <label htmlFor="minPrice">Min pris</label>
            <input id="minPrice" name="minPrice" type="number" value={filters.minPrice} onChange={handleFilterChange} />

            <label htmlFor="maxPrice">Max pris</label>
            <input id="maxPrice" name="maxPrice" type="number" value={filters.maxPrice} onChange={handleFilterChange} />

            <label htmlFor="fuelType">Bränsle</label>
            <select id="fuelType" name="fuelType" value={filters.fuelType} onChange={handleFilterChange}>
              <option value="">Alla</option>
              <option value="BENSIN">Bensin</option>
              <option value="DIESEL">Diesel</option>
              <option value="HYBRID">Hybrid</option>
              <option value="EL">El</option>
            </select>

            <button type="submit" className={styles.searchButton}>Sök</button>
            <button type="button" className={styles.clearButton} onClick={handleClear}>
              Rensa
            </button>
          </form>
        </aside>

        <section className={styles.results}>
          <header className={styles.resultsHeader}>
            <h1>Alla bilar</h1>
            <p>{hasFilters ? 'Filtrerade resultat' : 'Alla tillgängliga annonser'}</p>
          </header>

          {loading && <p className={styles.state}>Laddar annonser...</p>}
          {error && <p className={styles.error}>{error}</p>}
          {!loading && !error && listings.length === 0 && <p className={styles.state}>Inga bilar matchade filtren.</p>}

          {!loading && !error && listings.length > 0 && (
            <div className={styles.grid}>
              {listings.map((listing) => (
                <CarCard key={listing.id} listing={listing} />
              ))}
            </div>
          )}
        </section>
      </div>
    </main>
  )
}

export default CarListPage
