import { useEffect, useMemo, useState } from 'react'
import { authApi } from '../../api/axios'
import styles from './AdminPage.module.css'
import { extractMileage } from '../../utils/mileage'

const listingSorters = {
  newest: (a, b) => b.id - a.id,
  priceAsc: (a, b) => a.price - b.price,
  priceDesc: (a, b) => b.price - a.price,
  yearDesc: (a, b) => b.year - a.year,
  yearAsc: (a, b) => a.year - b.year,
}

const userSorters = {
  newest: (a, b) => b.id - a.id,
  oldest: (a, b) => a.id - b.id,
  usernameAsc: (a, b) => a.username.localeCompare(b.username, 'sv'),
  usernameDesc: (a, b) => b.username.localeCompare(a.username, 'sv'),
}

function AdminPage() {
  const [users, setUsers] = useState([])
  const [listings, setListings] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const [listingSearch, setListingSearch] = useState('')
  const [listingSort, setListingSort] = useState('newest')
  const [userSearch, setUserSearch] = useState('')
  const [userSort, setUserSort] = useState('newest')

  const loadAdminData = async () => {
    setLoading(true)
    setError('')

    try {
      const [listingsResponse, usersResponse] = await Promise.all([
        authApi.get('/api/admin/listings'),
        authApi.get('/api/admin/users'),
      ])

      setListings(Array.isArray(listingsResponse.data) ? listingsResponse.data : [])
      setUsers(Array.isArray(usersResponse.data) ? usersResponse.data : [])
    } catch (loadError) {
      const message = loadError?.response?.data?.message || 'Kunde inte hämta admin-data.'
      setError(message)
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadAdminData()
  }, [])

  const stats = useMemo(() => {
    const totalCars = listings.length
    const totalUsers = users.length
    const activeListings = listings.filter((listing) => listing.status === 'ACTIVE').length

    return { totalCars, totalUsers, activeListings }
  }, [listings, users])

  const filteredListings = useMemo(() => {
    const query = listingSearch.trim().toLowerCase()
    const filtered = listings.filter((listing) => {
      if (!query) {
        return true
      }

      return [
        String(listing.id),
        listing.brand,
        listing.model,
        listing.username,
        listing.status,
      ]
        .join(' ')
        .toLowerCase()
        .includes(query)
    })

    const sorter = listingSorters[listingSort] || listingSorters.newest
    return [...filtered].sort(sorter)
  }, [listingSearch, listingSort, listings])

  const filteredUsers = useMemo(() => {
    const query = userSearch.trim().toLowerCase()
    const filtered = users.filter((user) => {
      if (!query) {
        return true
      }

      return [String(user.id), user.username, user.email, user.role].join(' ').toLowerCase().includes(query)
    })

    const sorter = userSorters[userSort] || userSorters.newest
    return [...filtered].sort(sorter)
  }, [userSearch, userSort, users])

  const clearMessages = () => {
    setError('')
    setSuccess('')
  }

  const handleDeleteListing = async (listingId) => {
    clearMessages()

    try {
      await authApi.delete(`/api/admin/listings/${listingId}`)
      setSuccess('Annons borttagen.')
      await loadAdminData()
    } catch (actionError) {
      const message = actionError?.response?.data?.message || 'Det gick inte att ta bort annonsen.'
      setError(message)
    }
  }

  const handleUpdateListingStatus = async (listingId, status) => {
    clearMessages()

    try {
      await authApi.put(`/api/admin/listings/${listingId}/status`, { status })
      setSuccess(`Annons uppdaterad till ${status}.`)
      await loadAdminData()
    } catch (actionError) {
      const message = actionError?.response?.data?.message || 'Det gick inte att uppdatera status.'
      setError(message)
    }
  }

  const handleDeleteUser = async (userId) => {
    clearMessages()

    try {
      await authApi.delete(`/api/admin/users/${userId}`)
      setSuccess('Användare borttagen.')
      await loadAdminData()
    } catch (actionError) {
      const message = actionError?.response?.data?.message || 'Det gick inte att ta bort användaren.'
      setError(message)
    }
  }

  return (
    <main className={styles.page}>
      <div className={styles.container}>
        <header className={styles.header}>
          <h1>Adminpanel</h1>
          <button type="button" className={styles.refreshButton} onClick={loadAdminData}>
            Uppdatera
          </button>
        </header>

        {error && <p className={styles.error}>{error}</p>}
        {success && <p className={styles.success}>{success}</p>}

        <section className={styles.statsGrid}>
          <article className={styles.statCard}>
            <p>Totalt antal bilar</p>
            <strong>{stats.totalCars}</strong>
          </article>
          <article className={styles.statCard}>
            <p>Totalt antal användare</p>
            <strong>{stats.totalUsers}</strong>
          </article>
          <article className={styles.statCard}>
            <p>Aktiva annonser</p>
            <strong>{stats.activeListings}</strong>
          </article>
        </section>

        <section className={styles.panel}>
          <div className={styles.panelHeader}>
            <h2>Annonshantering</h2>
            <div className={styles.controls}>
              <input
                type="search"
                placeholder="Sök annonser"
                value={listingSearch}
                onChange={(event) => setListingSearch(event.target.value)}
              />
              <select value={listingSort} onChange={(event) => setListingSort(event.target.value)}>
                <option value="newest">Nyast först</option>
                <option value="priceAsc">Pris stigande</option>
                <option value="priceDesc">Pris fallande</option>
                <option value="yearDesc">År nyast</option>
                <option value="yearAsc">År äldst</option>
              </select>
            </div>
          </div>

          {loading ? (
            <p>Laddar annonser...</p>
          ) : (
            <div className={styles.tableWrap}>
              <table className={styles.table}>
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Bil</th>
                    <th>Miltal</th>
                    <th>Säljare</th>
                    <th>Pris</th>
                    <th>Status</th>
                    <th>Åtgärder</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredListings.map((listing) => {
                    const mileage = extractMileage(listing)

                    return (
                      <tr key={listing.id}>
                        <td>{listing.id}</td>
                        <td>{listing.brand} {listing.model} ({listing.year})</td>
                        <td>{mileage !== null ? `${new Intl.NumberFormat('sv-SE').format(mileage)} km` : 'Saknas'}</td>
                        <td>{listing.username}</td>
                        <td>{new Intl.NumberFormat('sv-SE').format(listing.price)} kr</td>
                        <td>{listing.status}</td>
                        <td>
                          <div className={styles.actionsRow}>
                            <button type="button" onClick={() => handleUpdateListingStatus(listing.id, 'ACTIVE')}>
                              Aktiv
                            </button>
                            <button type="button" onClick={() => handleUpdateListingStatus(listing.id, 'SOLD')}>
                              Såld
                            </button>
                            <button type="button" onClick={() => handleUpdateListingStatus(listing.id, 'REMOVED')}>
                              Dold
                            </button>
                            <button
                              type="button"
                              className={styles.dangerButton}
                              onClick={() => handleDeleteListing(listing.id)}
                            >
                              Ta bort
                            </button>
                          </div>
                        </td>
                      </tr>
                    )
                  })}
                </tbody>
              </table>
            </div>
          )}
        </section>

        <section className={styles.panel}>
          <div className={styles.panelHeader}>
            <h2>Användarhantering</h2>
            <div className={styles.controls}>
              <input
                type="search"
                placeholder="Sök användare"
                value={userSearch}
                onChange={(event) => setUserSearch(event.target.value)}
              />
              <select value={userSort} onChange={(event) => setUserSort(event.target.value)}>
                <option value="newest">Nyast först</option>
                <option value="oldest">Äldst först</option>
                <option value="usernameAsc">Namn A-Ö</option>
                <option value="usernameDesc">Namn Ö-A</option>
              </select>
            </div>
          </div>

          {loading ? (
            <p>Laddar användare...</p>
          ) : (
            <div className={styles.tableWrap}>
              <table className={styles.table}>
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Användarnamn</th>
                    <th>E-post</th>
                    <th>Roll</th>
                    <th>Åtgärder</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredUsers.map((adminUser) => (
                    <tr key={adminUser.id}>
                      <td>{adminUser.id}</td>
                      <td>{adminUser.username}</td>
                      <td>{adminUser.email}</td>
                      <td>{adminUser.role}</td>
                      <td>
                        <button
                          type="button"
                          className={styles.dangerButton}
                          onClick={() => handleDeleteUser(adminUser.id)}
                        >
                          Ta bort
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      </div>
    </main>
  )
}

export default AdminPage



