import axios from 'axios'

export const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  // timeout: 10000,     // ms
  withCredentials: true, // send cookies when cross-domain requests
})

// Optional: attach JSON headers by default
http.defaults.headers.common['Accept'] = 'application/json'

// Normalize errors so UI can show nicer messages
export function parseHttpError(err) {
  if (err.code === 'ECONNABORTED') {
    return { kind: 'timeout', message: 'The request took too long.' }
  }
  if (err.message === 'Network Error') {
    return { kind: 'network', message: 'Could not reach the server.' }
  }
  if (err.response) {
    const status = err.response.status
    const body = err.response.data
    const detail = typeof body === 'string' ? body : body?.message
    return { kind: 'http', status, message: detail ? `HTTP ${status}: ${detail}` : `Server returned an error (HTTP ${status}).` }
  }
  return { kind: 'unknown', message: err.message || 'Unexpected error.' }
}
