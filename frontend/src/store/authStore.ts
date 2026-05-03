import { create } from 'zustand'
import { persist } from 'zustand/middleware'

interface AuthState {
  accessToken: string | null
  refreshToken: string | null
  userId: number | null
  email: string | null
  roles: string[]
  isAuthenticated: boolean

  setAuth: (accessToken: string, refreshToken: string, userId: number, email: string, roles: string[]) => void
  setTokens: (accessToken: string, refreshToken: string) => void
  logout: () => void
  isAdmin: () => boolean
  isSeller: () => boolean
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set, get) => ({
      accessToken: null,
      refreshToken: null,
      userId: null,
      email: null,
      roles: [],
      isAuthenticated: false,

      setAuth: (accessToken, refreshToken, userId, email, roles) =>
        set({ accessToken, refreshToken, userId, email, roles, isAuthenticated: true }),

      setTokens: (accessToken, refreshToken) =>
        set({ accessToken, refreshToken }),

      logout: () =>
        set({ accessToken: null, refreshToken: null, userId: null, email: null, roles: [], isAuthenticated: false }),

      isAdmin: () => get().roles.includes('ROLE_ADMIN'),
      isSeller: () => get().roles.includes('ROLE_SELLER'),
    }),
    {
      name: 'vedat-auth',
      partialize: (state) => ({
        accessToken: state.accessToken,
        refreshToken: state.refreshToken,
        userId: state.userId,
        email: state.email,
        roles: state.roles,
        isAuthenticated: state.isAuthenticated,
      }),
    },
  ),
)
