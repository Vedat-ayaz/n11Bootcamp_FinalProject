/**
 * Vedat: Favori ürünler için Zustand store.
 * Kullanıcı ID'sine göre ayrı localStorage key'i kullanır.
 * Çıkış yapılınca clearWishlist() çağrılmalı.
 */
import { create } from 'zustand'
import { persist, createJSONStorage } from 'zustand/middleware'

export interface WishlistItem {
  id: number
  name: string
  price: number
  mainImageUrl: string | null
  brand: string
  categorySlug: string
  addedAt: string
}

interface WishlistState {
  items: WishlistItem[]
  userId: number | null
  addToWishlist: (item: WishlistItem) => void
  removeFromWishlist: (productId: number) => void
  isInWishlist: (productId: number) => boolean
  clearWishlist: () => void
  initForUser: (userId: number | null) => void
}

const buildStorageKey = (userId: number | null) =>
  userId ? `vedat-wishlist-${userId}` : 'vedat-wishlist-guest'

export const useWishlistStore = create<WishlistState>()(
  persist(
    (set, get) => ({
      items: [],
      userId: null,

      addToWishlist: (item) => {
        const already = get().items.some((i) => i.id === item.id)
        if (already) return
        set((state) => ({ items: [item, ...state.items] }))
      },

      removeFromWishlist: (productId) => {
        set((state) => ({
          items: state.items.filter((i) => i.id !== productId),
        }))
      },

      isInWishlist: (productId) => get().items.some((i) => i.id === productId),

      clearWishlist: () => set({ items: [], userId: null }),

      initForUser: (userId) => {
        const key = buildStorageKey(userId)
        const raw = localStorage.getItem(key)
        const items = raw ? (JSON.parse(raw) as { state: { items: WishlistItem[] } }).state?.items ?? [] : []
        set({ items, userId })
      },
    }),
    {
      name: 'vedat-wishlist-active',
      storage: createJSONStorage(() => localStorage),
      partialize: (state) => ({ items: state.items, userId: state.userId }),
      onRehydrateStorage: () => (state) => {
        if (state) {
          // Rehydrate user-specific key if userId is known
          if (state.userId) {
            const key = buildStorageKey(state.userId)
            const raw = localStorage.getItem(key)
            if (raw) {
              try {
                const parsed = JSON.parse(raw) as { state: { items: WishlistItem[] } }
                state.items = parsed.state?.items ?? []
              } catch { /* ignore */ }
            }
          }
        }
      },
    }
  )
)
