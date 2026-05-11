import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { authApi } from '../../api/axios'
import { useAuth } from '../../context/AuthContext'
import styles from './UserDashboardPage.module.css'
import { extractMileage } from '../../utils/mileage'

const createInitialListingForm = () => ({
  title: '',
  description: '',
  price: '',
  brand: '',
  model: '',
  year: '',
  mileage: '',
  registrationNumber: '',
  fuelType: 'BENSIN',
  gearbox: 'MANUELL',
})

const createInitialPasswordForm = () => ({
  currentPassword: '',
  newPassword: '',
  confirmPassword: '',
})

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

function UserDashboardPage() {
  const { user, isAdmin } = useAuth()
  const [listings, setListings] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')

  const [showCreateForm, setShowCreateForm] = useState(false)
  const [listingForm, setListingForm] = useState(createInitialListingForm)
  const [selectedFiles, setSelectedFiles] = useState([])
  const [submittingCreate, setSubmittingCreate] = useState(false)

  const [editingListingId, setEditingListingId] = useState(null)
  const [editForm, setEditForm] = useState(createInitialEditForm)
  const [editSelectedFiles, setEditSelectedFiles] = useState([])
  const [submittingEdit, setSubmittingEdit] = useState(false)

  const [passwordForm, setPasswordForm] = useState(createInitialPasswordForm)
  const [passwordMessage, setPasswordMessage] = useState('')

  const imagePreviewUrls = useMemo(
    () => selectedFiles.map((file) => URL.createObjectURL(file)),
    [selectedFiles]
  )
  const editImagePreviewUrls = useMemo(
    () => editSelectedFiles.map((file) => URL.createObjectURL(file)),
    [editSelectedFiles]
  )

  useEffect(() => {
    return () => {
      imagePreviewUrls.forEach((url) => URL.revokeObjectURL(url))
    }
  }, [imagePreviewUrls])

  useEffect(() => {
    return () => {
      editImagePreviewUrls.forEach((url) => URL.revokeObjectURL(url))
    }
  }, [editImagePreviewUrls])

  const loadMyListings = async () => {
    setLoading(true)
    setError('')

    try {
      const response = await authApi.get('/api/listings/my-listings')
      setListings(Array.isArray(response.data) ? response.data : [])
    } catch {
      setError('Kunde inte hämta dina annonser.')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    loadMyListings()
  }, [])

  const resetMessages = () => {
    setError('')
    setSuccess('')
  }

  const handleCreateChange = (event) => {
    const { name, value } = event.target
    setListingForm((prev) => ({ ...prev, [name]: value }))
  }

  const handleCreateSubmit = async (event) => {
    event.preventDefault()
    resetMessages()

    const requiredFields = [
      listingForm.title,
      listingForm.price,
      listingForm.brand,
      listingForm.model,
      listingForm.year,
      listingForm.registrationNumber,
      listingForm.fuelType,
      listingForm.gearbox,
    ]

    if (requiredFields.some((value) => String(value).trim() === '')) {
      setError('Fyll i alla obligatoriska fält för annonsen.')
      return
    }

    setSubmittingCreate(true)

    try {
      const createResponse = await authApi.post('/api/listings', {
        title: listingForm.title,
        description: listingForm.description,
        price: Number(listingForm.price),
        brand: listingForm.brand,
        model: listingForm.model,
        year: Number(listingForm.year),
        mileage: Number(listingForm.mileage || 0),
        registrationNumber: listingForm.registrationNumber,
        fuelType: listingForm.fuelType,
        gearbox: listingForm.gearbox,
      })

      const createdListingId = createResponse?.data?.id
      let successMessage = 'Annons skapad.'

      if (selectedFiles.length > 0 && createdListingId) {
        const formData = new FormData()
        selectedFiles.forEach((file) => {
          formData.append('files', file)
        })

        try {
          await authApi.post(`/api/listings/${createdListingId}/images`, formData)
          successMessage = 'Annons och bilder sparade.'
        } catch (uploadError) {
          const uploadMessage = uploadError?.response?.data?.message || 'Annonsen skapades men bilderna kunde inte laddas upp.'
          setError(uploadMessage)
          successMessage = 'Annons skapad utan bilder.'
        }
      }

      setListingForm(createInitialListingForm())
      setSelectedFiles([])
      setShowCreateForm(false)
      setSuccess(successMessage)
      await loadMyListings()
    } catch (submitError) {
      const message = submitError?.response?.data?.message || 'Det gick inte att skapa annonsen.'
      setError(message)
    } finally {
      setSubmittingCreate(false)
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

  const handleEditSubmit = async (event) => {
    event.preventDefault()
    resetMessages()

    if (!editForm.title.trim() || !editForm.price || !editForm.registrationNumber.trim()) {
      setError('Titel, pris och registreringsnummer krävs för uppdatering.')
      return
    }

    if (!REGISTRATION_NUMBER_PATTERN.test(editForm.registrationNumber.trim())) {
      setError('Registreringsnummer måste ha format ABC123 eller ABC 123.')
      return
    }

    const listing = listings.find((item) => item.id === editingListingId)
    const existingImageCount = getListingImageCount(listing)

    if (existingImageCount + editSelectedFiles.length > 6) {
      setError(`Annonsen har redan ${existingImageCount} bilder. Du kan lägga till högst ${Math.max(0, 6 - existingImageCount)} till.`)
      return
    }

    setSubmittingEdit(true)

    try {
      await authApi.put(`/api/listings/${editingListingId}`, {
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
          await authApi.post(`/api/listings/${editingListingId}/images`, formData)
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
      await loadMyListings()
    } catch (submitError) {
      const message = submitError?.response?.data?.message || 'Det gick inte att uppdatera annonsen.'
      setError(message)
    } finally {
      setSubmittingEdit(false)
    }
  }

  const handleDelete = async (listingId) => {
    resetMessages()

    try {
      await authApi.delete(`/api/listings/${listingId}`)
      setSuccess('Annons borttagen.')
      await loadMyListings()
    } catch (submitError) {
      const message = submitError?.response?.data?.message || 'Det gick inte att ta bort annonsen.'
      setError(message)
    }
  }

  const handleMarkSold = async (listingId) => {
    resetMessages()

    if (!isAdmin()) {
      setError('Markera som såld kräver ADMIN-roll i backend just nu.')
      return
    }

    try {
      await authApi.put(`/api/admin/listings/${listingId}/status`, { status: 'SOLD' })
      setSuccess('Annons markerad som såld.')
      await loadMyListings()
    } catch (submitError) {
      const message = submitError?.response?.data?.message || 'Det gick inte att markera annonsen som såld.'
      setError(message)
    }
  }

  const handlePasswordChangeSubmit = (event) => {
    event.preventDefault()

    if (
      !passwordForm.currentPassword ||
      !passwordForm.newPassword ||
      !passwordForm.confirmPassword
    ) {
      setPasswordMessage('Fyll i alla lösenordsfält.')
      return
    }

    if (passwordForm.newPassword !== passwordForm.confirmPassword) {
      setPasswordMessage('Nytt lösenord och bekräftelse matchar inte.')
      return
    }

    setPasswordMessage('Backend saknar endpoint för lösenordsbyte just nu.')
    setPasswordForm(createInitialPasswordForm())
  }

  return (
    <main className={styles.page}>
      <div className={styles.container}>
        <section className={styles.header}>
          <h1>Min sida</h1>
          <button type="button" className={styles.createButton} onClick={() => setShowCreateForm((prev) => !prev)}>
            {showCreateForm ? 'Stäng formulär' : 'Skapa ny annons'}
          </button>
        </section>

        {error && <p className={styles.error}>{error}</p>}
        {success && <p className={styles.success}>{success}</p>}

        {showCreateForm && (
          <section className={styles.panel}>
            <h2>Skapa annons</h2>
            <form className={styles.formGrid} onSubmit={handleCreateSubmit}>
              <label htmlFor="title">Titel</label>
              <input id="title" name="title" value={listingForm.title} onChange={handleCreateChange} />

              <label htmlFor="brand">Märke</label>
              <input id="brand" name="brand" value={listingForm.brand} onChange={handleCreateChange} />

              <label htmlFor="model">Modell</label>
              <input id="model" name="model" value={listingForm.model} onChange={handleCreateChange} />

              <label htmlFor="year">Årsmodell</label>
              <input id="year" name="year" type="number" value={listingForm.year} onChange={handleCreateChange} />

              <label htmlFor="price">Pris</label>
              <input id="price" name="price" type="number" value={listingForm.price} onChange={handleCreateChange} />

              <label htmlFor="mileage">Miltal</label>
              <input
                id="mileage"
                name="mileage"
                type="number"
                value={listingForm.mileage}
                onChange={handleCreateChange}
              />

              <label htmlFor="registrationNumber">Registreringsnummer</label>
              <input
                id="registrationNumber"
                name="registrationNumber"
                value={listingForm.registrationNumber}
                onChange={handleCreateChange}
              />

              <label htmlFor="fuelType">Bränsle</label>
              <select id="fuelType" name="fuelType" value={listingForm.fuelType} onChange={handleCreateChange}>
                <option value="BENSIN">Bensin</option>
                <option value="DIESEL">Diesel</option>
                <option value="HYBRID">Hybrid</option>
                <option value="EL">El</option>
              </select>

              <label htmlFor="gearbox">Växellåda</label>
              <select id="gearbox" name="gearbox" value={listingForm.gearbox} onChange={handleCreateChange}>
                <option value="MANUELL">Manuell</option>
                <option value="AUTOMAT">Automat</option>
              </select>

              <label htmlFor="description">Beskrivning</label>
              <textarea
                id="description"
                name="description"
                rows={4}
                value={listingForm.description}
                onChange={handleCreateChange}
              />

              <label htmlFor="images">Bilder (max 6)</label>
              <input
                id="images"
                type="file"
                accept="image/*"
                multiple
                onChange={(event) => {
                  const files = Array.from(event.target.files || []).slice(0, 6)
                  setSelectedFiles(files)
                }}
              />

              {imagePreviewUrls.length > 0 && (
                <div className={styles.previewRow}>
                  {imagePreviewUrls.map((url, index) => (
                    <img key={`${url}-${index}`} src={url} alt="Förhandsvisning" />
                  ))}
                </div>
              )}

              <button type="submit" className={styles.submitButton} disabled={submittingCreate}>
                {submittingCreate ? 'Skapar...' : 'Spara annons'}
              </button>
            </form>
          </section>
        )}

        <section className={styles.panel}>
          <h2>Mina annonser</h2>

          {loading && <p>Laddar annonser...</p>}
          {!loading && listings.length === 0 && <p>Du har inga annonser ännu.</p>}

          {!loading && listings.length > 0 && (
            <div className={styles.cardGrid}>
              {listings.map((listing) => {
                const mileage = extractMileage(listing)

                return (
                  <article key={listing.id} className={styles.listingCard}>
                    <h3>{listing.brand} {listing.model}</h3>
                    <p>År: {listing.year}</p>
                    <p>Registreringsnummer: {listing.registrationNumber || 'Saknas'}</p>
                    <p>Miltal: {mileage !== null ? `${new Intl.NumberFormat('sv-SE').format(mileage)} km` : 'Saknas'}</p>
                    <p>Pris: {new Intl.NumberFormat('sv-SE').format(listing.price)} kr</p>
                    <p>Status: {listing.status}</p>
                    <Link className={styles.viewLink} to={`/bil/${listing.id}`}>
                      Visa annons
                    </Link>

                    {editingListingId === listing.id ? (
                      <form className={styles.editForm} onSubmit={handleEditSubmit}>
                        <input
                          value={editForm.title}
                          onChange={(event) => setEditForm((prev) => ({ ...prev, title: event.target.value }))}
                          placeholder="Titel"
                        />
                        <input
                          type="number"
                          value={editForm.price}
                          onChange={(event) => setEditForm((prev) => ({ ...prev, price: event.target.value }))}
                          placeholder="Pris"
                        />
                        <input
                          value={editForm.registrationNumber}
                          onChange={(event) => setEditForm((prev) => ({ ...prev, registrationNumber: event.target.value }))}
                          placeholder="Registreringsnummer"
                        />
                        <textarea
                          value={editForm.description}
                          onChange={(event) => setEditForm((prev) => ({ ...prev, description: event.target.value }))}
                          rows={3}
                          placeholder="Beskrivning"
                        />
                        <label htmlFor={`edit-images-${listing.id}`}>Lägg till bilder (max 6 totalt)</label>
                        <input
                          id={`edit-images-${listing.id}`}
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
                        <button type="submit" className={styles.actionButton} disabled={submittingEdit}>
                          {submittingEdit ? 'Sparar...' : 'Spara ändring'}
                        </button>
                        <button
                          type="button"
                          className={styles.secondaryButton}
                          onClick={() => {
                            setEditingListingId(null)
                            setEditForm(createInitialEditForm())
                            setEditSelectedFiles([])
                          }}
                        >
                          Avbryt
                        </button>
                      </form>
                    ) : (
                      <div className={styles.actions}>
                        <button type="button" className={styles.actionButton} onClick={() => handleStartEdit(listing)}>
                          Redigera
                        </button>
                        <button type="button" className={styles.secondaryButton} onClick={() => handleDelete(listing.id)}>
                          Ta bort
                        </button>
                        <button type="button" className={styles.secondaryButton} onClick={() => handleMarkSold(listing.id)}>
                          Markera som såld
                        </button>
                      </div>
                    )}
                  </article>
                )
              })}
            </div>
          )}
        </section>

        <section className={styles.panel}>
          <h2>Kontoinställningar</h2>
          <p><strong>E-post:</strong> {user?.email || 'Okänd'}</p>
          <p><strong>Roll:</strong> {user?.role || 'USER'}</p>

          <form className={styles.passwordForm} onSubmit={handlePasswordChangeSubmit}>
            <h3>Byt lösenord</h3>
            <label htmlFor="currentPassword">Nuvarande lösenord</label>
            <input
              id="currentPassword"
              type="password"
              value={passwordForm.currentPassword}
              onChange={(event) =>
                setPasswordForm((prev) => ({ ...prev, currentPassword: event.target.value }))
              }
            />

            <label htmlFor="newPassword">Nytt lösenord</label>
            <input
              id="newPassword"
              type="password"
              value={passwordForm.newPassword}
              onChange={(event) =>
                setPasswordForm((prev) => ({ ...prev, newPassword: event.target.value }))
              }
            />

            <label htmlFor="confirmPassword">Bekräfta nytt lösenord</label>
            <input
              id="confirmPassword"
              type="password"
              value={passwordForm.confirmPassword}
              onChange={(event) =>
                setPasswordForm((prev) => ({ ...prev, confirmPassword: event.target.value }))
              }
            />

            <button type="submit" className={styles.actionButton}>Uppdatera lösenord</button>
            {passwordMessage && <p className={styles.note}>{passwordMessage}</p>}
          </form>
        </section>
      </div>
    </main>
  )
}

export default UserDashboardPage




