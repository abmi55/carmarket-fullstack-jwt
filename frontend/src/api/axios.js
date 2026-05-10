import axios from 'axios'

export const TOKEN_STORAGE_KEY = 'carmarket_token'
export const API_BASE_URL = import.meta.env?.VITE_API_BASE_URL || 'http://localhost:8080'

const publicApi = axios.create({
  baseURL: API_BASE_URL,
})

const authApi = axios.create({
  baseURL: API_BASE_URL,
})

authApi.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_STORAGE_KEY)

  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }

  return config
})

export { publicApi, authApi }
export default publicApi

