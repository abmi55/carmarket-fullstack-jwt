import { publicApi } from './axios.js'

const getWeatherErrorMessage = (error, fallbackMessage) => {
  const status = error?.response?.status

  if (status === 404) {
    throw new Error('Staden hittades inte')
  }

  if (status === 503) {
    throw new Error('Vädertjänsten är inte tillgänglig')
  }

  throw new Error(fallbackMessage)
}

export const getCurrentWeather = async (city) => {
  try {
    const response = await publicApi.get('/api/weather', {
      params: { city },
    })

    return response.data
  } catch (error) {
    getWeatherErrorMessage(error, 'Kunde inte hämta väder')
  }
}

export const getForecast = async (city) => {
  try {
    const response = await publicApi.get('/api/weather/forecast', {
      params: { city },
    })

    return response.data
  } catch (error) {
    getWeatherErrorMessage(error, 'Kunde inte hämta prognos')
  }
}
