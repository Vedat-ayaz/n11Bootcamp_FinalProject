import apiClient from './client'
import type { AuthResponse, LoginRequest, RegisterRequest, VedatApiResponse } from '@/types'

export const authApi = {
  login: (data: LoginRequest) =>
    apiClient.post<VedatApiResponse<AuthResponse>>('/auth/login', data).then(r => r.data),

  register: (data: RegisterRequest) =>
    apiClient.post<VedatApiResponse<AuthResponse>>('/auth/register', data).then(r => r.data),

  refresh: (refreshToken: string) =>
    apiClient.post<VedatApiResponse<AuthResponse>>('/auth/refresh-token', { refreshToken }).then(r => r.data),

  logout: (refreshToken: string) =>
    apiClient.post('/auth/logout', { refreshToken }).then(r => r.data),

  forgotPassword: (email: string) =>
    apiClient.post('/auth/forgot-password', { email }).then(r => r.data),

  resetPassword: (token: string, newPassword: string) =>
    apiClient.post('/auth/reset-password', { token, newPassword }).then(r => r.data),
}
