import { useEffect, useMemo, useState } from 'react'
import { authApi } from '../../api/axios'
import styles from './AdminPage.module.css'
import { extractMileage } from '../../utils/mileage'

const createInitialEditForm = () => ({
  title: '',
  description: '',
  price: '',
  registrationNumber: '',
})

const REGISTRATION_NUMBER_PATTERN = /^[A-Za-z]{3}\s?[A-Za-z0-9]{3}$/

const getListingImageCount = (listing) => {
  const imageSources = [
    listing?.images,
    listing?.imageUrls,
    listing?.photos,
    listing?.photoUrls,
    listing?.carImages,
  ]

  const firstArray = imageSources.find(Array.isArray)
  return firstArray?.length || 0
}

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
  const [editingListingId, setEditingListingId] = useState(null)
  const [editForm, setEditForm] = useState(createInitialEditForm)
  const [editSelectedFiles, setEditSelectedFiles] = useState([])
  const [submittingEdit, setSubmittingEdit] = useState(false)

  const editImagePreviewUrls = useMemo(
    () => editSelectedFiles.map((file) => URL.createObjectURL(file)),
    [editSelectedFiles]
  )

  useEffect(() => {
    return () => {
      editImagePreviewUrls.forEach((url) => URL.revokeObjectURL(url))
    }
  }, [editImagePreviewUrls])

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
        listing.registrationNumber,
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

  const handleStartEdit = (listing) => {
    setEditingListingId(listing.id)
    setEditForm({
      title: listing.title || '',
      description: listing.description || '',
      price: String(listing.price || ''),
      registrationNumber: listing.registrationNumber || '',
    })
    setEditSelectedFiles([])
  }

  const handleEditSubmit = async (listing) => {
    clearMessages()

    if (!editForm.title.trim() || !editForm.price || !editForm.registrationNumber.trim()) {
      setError('Titel, pris och registreringsnummer krävs för uppdatering.')
      return
    }

    if (!REGISTRATION_NUMBER_PATTERN.test(editForm.registrationNumber.trim())) {
      setError('Registreringsnummer måste ha format ABC123 eller ABC 123.')
      return
    }

    const existingImageCount = getListingImageCount(listing)

    if (existingImageCount + editSelectedFiles.length > 6) {
      setError(`Annonsen har redan ${existingImageCount} bilder. Du kan lägga till högst ${Math.max(0, 6 - existingImageCount)} till.`)
      return
    }

    setSubmittingEdit(true)

    try {
      await authApi.put(`/api/listings/${listing.id}`, {
        title: editForm.title,
        description: editForm.description,
        price: Number(editForm.price),
        registrationNumber: editForm.registrationNumber,
      })

      let successMessage = 'Annons uppdaterad.'

      if (editSelectedFiles.length > 0) {
        const formData = new FormData()
        editSelectedFiles.forEach((file) => {
          formData.append('files', file)
        })

        try {
          await authApi.post(`/api/listings/${listing.id}/images`, formData)
          successMessage = 'Annons och nya bilder uppdaterade.'
        } catch (uploadError) {
          const uploadMessage = uploadError?.response?.data?.message || 'Annonsen uppdaterades men nya bilder kunde inte laddas upp.'
          setError(uploadMessage)
          successMessage = 'Annons uppdaterad utan nya bilder.'
        }
      }

      setEditingListingId(null)
      setEditForm(createInitialEditForm())
      setEditSelectedFiles([])
      setSuccess(successMessage)
      await loadAdminData()
    } catch (submitError) {
      const message = submitError?.response?.data?.message || 'Det gick inte att uppdatera annonsen.'
      setError(message)
    } finally {
      setSubmittingEdit(false)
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
                      <>
                        <tr key={listing.id}>
                          <td>{listing.id}</td>
                          <td>
                            <div>{listing.brand} {listing.model} ({listing.year})</div>
                            <div className={styles.subValue}>Reg.nr: {listing.registrationNumber || 'Saknas'}</div>
                          </td>
                          <td>{mileage !== null ? `${new Intl.NumberFormat('sv-SE').format(mileage)} km` : 'Saknas'}</td>
                          <td>{listing.username}</td>
                          <td>{new Intl.NumberFormat('sv-SE').format(listing.price)} kr</td>
                          <td>{listing.status}</td>
                          <td>
                            <div className={styles.actionsRow}>
                              <button type="button" onClick={() => handleStartEdit(listing)}>
                                Redigera
                              </button>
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
                        {editingListingId === listing.id && (
                          <tr key={`${listing.id}-edit`}>
                            <td colSpan="7">
                              <form
                                className={styles.editForm}
                                onSubmit={(event) => {
                                  event.preventDefault()
                                  handleEditSubmit(listing)
                                }}
                              >
                                <label htmlFor={`admin-title-${listing.id}`}>Titel</label>
                                <input
                                  id={`admin-title-${listing.id}`}
                                  value={editForm.title}
                                  onChange={(event) => setEditForm((prev) => ({ ...prev, title: event.target.value }))}
                                />
                                <label htmlFor={`admin-price-${listing.id}`}>Pris</label>
                                <input
                                  id={`admin-price-${listing.id}`}
                                  type="number"
                                  value={editForm.price}
                                  onChange={(event) => setEditForm((prev) => ({ ...prev, price: event.target.value }))}
                                />
                                <label htmlFor={`admin-registration-number-${listing.id}`}>Registreringsnummer</label>
                                <input
                                  id={`admin-registration-number-${listing.id}`}
                                  value={editForm.registrationNumber}
                                  onChange={(event) => setEditForm((prev) => ({ ...prev, registrationNumber: event.target.value }))}
                                />
                                <label htmlFor={`admin-description-${listing.id}`}>Beskrivning</label>
                                <textarea
                                  id={`admin-description-${listing.id}`}
                                  rows="3"
                                  value={editForm.description}
                                  onChange={(event) => setEditForm((prev) => ({ ...prev, description: event.target.value }))}
                                />
                                <label htmlFor={`admin-images-${listing.id}`}>Lägg till bilder (max 6 totalt)</label>
                                <input
                                  id={`admin-images-${listing.id}`}
                                  type="file"
                                  accept="image/jpeg,image/png,image/webp"
                                  multiple
                                  onChange={(event) => {
                                    const files = Array.from(event.target.files || [])
                                    setEditSelectedFiles(files)
                                  }}
                                />
                                <p className={styles.note}>
                                  Befintliga bilder: {getListingImageCount(listing)}. Backend tillåter totalt 6 bilder per annons.
                                </p>
                                {editImagePreviewUrls.length > 0 && (
                                  <div className={styles.previewRow}>
                                    {editImagePreviewUrls.map((url, index) => (
                                      <img key={`${url}-${index}`} src={url} alt="Förhandsvisning av ny bild" />
                                    ))}
                                  </div>
                                )}
                                <div className={styles.editActions}>
                                  <button type="submit" disabled={submittingEdit}>
                                    {submittingEdit ? 'Sparar...' : 'Spara ändring'}
                                  </button>
                                  <button
                                    type="button"
                                    onClick={() => {
                                      setEditingListingId(null)
                                      setEditForm(createInitialEditForm())
                                      setEditSelectedFiles([])
                                    }}
                                  >
                                    Avbryt
                                  </button>
                                </div>
                              </form>
                            </td>
                          </tr>
                        )}
                      </>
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



