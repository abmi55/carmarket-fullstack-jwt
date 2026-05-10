import { useEffect, useState } from 'react'
import { getCurrentWeather, getForecast } from '../../api/weather.js'
import styles from './WeatherSidebar.module.css'

const DEFAULT_CITY = 'Uppsala'

const formatTemperature = (temperature) => `${Math.round(temperature)}°`

const getIconUrl = (icon) => `https://openweathermap.org/img/wn/${icon}@2x.png`

function WeatherSidebar({ isOpen = true, onClose }) {
  const [city, setCity] = useState(DEFAULT_CITY)
  const [currentWeather, setCurrentWeather] = useState(null)
  const [forecast, setForecast] = useState(null)
  const [selectedDay, setSelectedDay] = useState(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const loadWeather = async (searchCity) => {
    const normalizedCity = searchCity.trim() || DEFAULT_CITY

    setLoading(true)
    setError('')

    try {
      const [currentResponse, forecastResponse] = await Promise.all([
        getCurrentWeather(normalizedCity),
        getForecast(normalizedCity),
      ])

      setCity(normalizedCity)
      setCurrentWeather(currentResponse)
      setForecast(forecastResponse)
      setSelectedDay(null)
    } catch (loadError) {
      setError(loadError.message || 'Kunde inte hämta väder')
    } finally {
      setLoading(false)
    }
  }

  useEffect(() => {
    if (!isOpen || currentWeather) {
      return
    }

    loadWeather(DEFAULT_CITY)
  }, [currentWeather, isOpen])

  const handleSubmit = async (event) => {
    event.preventDefault()
    await loadWeather(city)
  }

  const isHourlyView = selectedDay !== null

  return (
    <>
      <button
        type="button"
        aria-label="Stäng väderpanel"
        className={`${styles.backdrop} ${isOpen ? styles.backdropOpen : ''}`}
        onClick={onClose}
      />

      <aside className={`${styles.sidebar} ${isOpen ? styles.open : ''}`} aria-hidden={!isOpen}>
        <div className={styles.header}>
          <div>
            <p className={styles.eyebrow}>Data från OpenWeatherMap</p>
            <h2 className={styles.title}>Väder</h2>
          </div>
          <button
            type="button"
            className={styles.closeButton}
            aria-label="Stäng väderpanel"
            onClick={onClose}
          >
            ×
          </button>
        </div>

        <form className={styles.searchForm} onSubmit={handleSubmit}>
          <input
            className={styles.input}
            type="text"
            value={city}
            onChange={(event) => setCity(event.target.value)}
            placeholder="Sök stad"
            aria-label="Sök stad"
          />
          <button type="submit" className={styles.searchButton} disabled={loading}>
            {loading ? 'Laddar...' : 'Sök'}
          </button>
        </form>

        {error && <p className={styles.error}>{error}</p>}

        {!error && loading && !currentWeather && (
          <div className={styles.statusCard}>
            <p className={styles.statusText}>Hämtar väder för {city.trim() || DEFAULT_CITY}...</p>
          </div>
        )}

        {!error && currentWeather && (
          <>
            {!isHourlyView && (
              <div className={styles.content}>
                <section className={styles.currentCard}>
                  <div className={styles.currentTop}>
                    <div>
                      <p className={styles.cityName}>{currentWeather.city}</p>
                      <p className={styles.description}>{currentWeather.description}</p>
                    </div>
                    {currentWeather.icon && (
                      <img
                        className={styles.currentIcon}
                        src={getIconUrl(currentWeather.icon)}
                        alt={currentWeather.description}
                      />
                    )}
                  </div>

                  <p className={styles.temperature}>{formatTemperature(currentWeather.temperature)}</p>

                  <dl className={styles.stats}>
                    <div className={styles.statRow}>
                      <dt>Luftfuktighet</dt>
                      <dd>{currentWeather.humidity}%</dd>
                    </div>
                    <div className={styles.statRow}>
                      <dt>Vind</dt>
                      <dd>{currentWeather.windSpeed} m/s</dd>
                    </div>
                  </dl>
                </section>

                <section className={styles.forecastSection}>
                  <div className={styles.sectionHeader}>
                    <h3 className={styles.sectionTitle}>Kommande dagar</h3>
                    {loading && <span className={styles.inlineStatus}>Uppdaterar...</span>}
                  </div>

                  <div className={styles.dayList}>
                    {forecast?.days?.map((day) => (
                      <button
                        key={day.date}
                        type="button"
                        className={styles.dayButton}
                        onClick={() => setSelectedDay(day)}
                      >
                        <div>
                          <p className={styles.dayName}>{day.dayName}</p>
                          <p className={styles.dayDate}>{day.date}</p>
                        </div>
                        <div className={styles.dayMeta}>
                          {day.icon && (
                            <img
                              className={styles.dayIcon}
                              src={getIconUrl(day.icon)}
                              alt={day.dayName}
                            />
                          )}
                          <p className={styles.dayRange}>
                            {formatTemperature(day.minTemp)} / {formatTemperature(day.maxTemp)}
                          </p>
                        </div>
                      </button>
                    ))}
                  </div>
                </section>
              </div>
            )}

            {isHourlyView && (
              <div className={styles.content}>
                <div className={styles.sectionHeader}>
                  <button
                    type="button"
                    className={styles.backButton}
                    onClick={() => setSelectedDay(null)}
                  >
                    Tillbaka
                  </button>
                </div>

                <section className={styles.hourlyCard}>
                  <p className={styles.dayName}>{selectedDay.dayName}</p>
                  <p className={styles.dayDate}>{selectedDay.date}</p>

                  <div className={styles.hourlyList}>
                    {selectedDay.hourly.map((hour) => (
                      <div key={`${selectedDay.date}-${hour.time}`} className={styles.hourlyRow}>
                        <div className={styles.hourlyTimeBlock}>
                          <p className={styles.hourlyTime}>{hour.time}</p>
                          <p className={styles.hourlyDescription}>{hour.description}</p>
                        </div>

                        <div className={styles.hourlyMeta}>
                          {hour.icon && (
                            <img
                              className={styles.hourlyIcon}
                              src={getIconUrl(hour.icon)}
                              alt={hour.description}
                            />
                          )}
                          <p className={styles.hourlyTemp}>{formatTemperature(hour.temperature)}</p>
                        </div>
                      </div>
                    ))}
                  </div>
                </section>
              </div>
            )}
          </>
        )}
      </aside>
    </>
  )
}

export default WeatherSidebar
