import axios from 'axios'
import toast from 'react-hot-toast'
import { useAuthStore } from '@/store/authStore'

const apiClient = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' },
})

apiClient.interceptors.request.use((config) => {
  const token = useAuthStore.getState().accessToken
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

apiClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config
    const isAuthRequest = typeof originalRequest?.url === 'string' && originalRequest.url.startsWith('/auth/')
    const suppressToast = originalRequest?._suppressToast === true

    if (error.response?.status === 401 && !originalRequest._retry && !isAuthRequest) {
      originalRequest._retry = true
      const refreshToken = useAuthStore.getState().refreshToken
      if (refreshToken) {
        try {
          const { data } = await axios.post('/api/auth/refresh-token', { refreshToken })
          useAuthStore.getState().setTokens(data.data.accessToken, data.data.refreshToken)
          originalRequest.headers.Authorization = `Bearer ${data.data.accessToken}`
          return apiClient(originalRequest)
        } catch {
          useAuthStore.getState().logout()
          redirectToLogin()
        }
      } else {
        useAuthStore.getState().logout()
        redirectToLogin()
      }
    }

    const fieldErrors = error.response?.data?.details
    const message = Array.isArray(fieldErrors) && fieldErrors.length > 0
      ? fieldErrors
          .map((fieldError: { field?: string; message?: string }) => {
            const field = fieldError.field ? `${fieldError.field}: ` : ''
            return `${field}${fieldError.message ?? ''}`.trim()
          })
          .filter(Boolean)
          .join('\n')
      : error.response?.data?.message || error.message || 'Bir hata oluştu'
    if (!suppressToast && (error.response?.status !== 401 || isAuthRequest)) {
      toast.error(message)
    }

    return Promise.reject(error)
  },
)

function redirectToLogin() {
  if (window.location.pathname !== '/login') {
    window.location.href = '/login'
  }
}

export default apiClient
