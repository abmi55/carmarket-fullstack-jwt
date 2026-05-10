import test from 'node:test'
import assert from 'node:assert/strict'

import { publicApi } from './axios.js'
import { getCurrentWeather, getForecast } from './weather.js'

const originalGet = publicApi.get

test.afterEach(() => {
  publicApi.get = originalGet
})

test('getCurrentWeather returns response data from the weather endpoint', async () => {
  const weather = { city: 'Uppsala', temperature: 12 }

  publicApi.get = async (url, config) => {
    assert.equal(url, '/api/weather')
    assert.deepEqual(config, { params: { city: 'Uppsala' } })

    return { data: weather }
  }

  const result = await getCurrentWeather('Uppsala')

  assert.deepEqual(result, weather)
})

test('getCurrentWeather maps 404 to a city not found error', async () => {
  publicApi.get = async () => {
    const error = new Error('Not found')
    error.response = { status: 404 }
    throw error
  }

  await assert.rejects(
    () => getCurrentWeather('Unknown'),
    { message: 'Staden hittades inte' },
  )
})

test('getCurrentWeather maps 503 to a provider unavailable error', async () => {
  publicApi.get = async () => {
    const error = new Error('Unavailable')
    error.response = { status: 503 }
    throw error
  }

  await assert.rejects(
    () => getCurrentWeather('Uppsala'),
    { message: 'Vädertjänsten är inte tillgänglig' },
  )
})

test('getForecast returns response data from the forecast endpoint', async () => {
  const forecast = { city: 'Uppsala', days: [] }

  publicApi.get = async (url, config) => {
    assert.equal(url, '/api/weather/forecast')
    assert.deepEqual(config, { params: { city: 'Uppsala' } })

    return { data: forecast }
  }

  const result = await getForecast('Uppsala')

  assert.deepEqual(result, forecast)
})

test('getForecast maps unexpected errors to a generic forecast error', async () => {
  publicApi.get = async () => {
    throw new Error('Network down')
  }

  await assert.rejects(
    () => getForecast('Uppsala'),
    { message: 'Kunde inte hämta prognos' },
  )
})
