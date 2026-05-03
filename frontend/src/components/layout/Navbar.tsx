import React, { useState, useEffect } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { ShoppingCart, User, Search, Menu, X, LogOut, Package, Settings, Heart, ChevronDown, Store } from 'lucide-react'
import { useAuthStore } from '@/store/authStore'
import { useCartStore } from '@/store/cartStore'
import { useWishlistStore } from '@/store/wishlistStore'
import { authApi } from '@/api/auth'
import toast from 'react-hot-toast'
import { useCatalogCategories } from '@/hooks/useCatalogCategories'

export default function Navbar() {
  const [mobileOpen, setMobileOpen]   = useState(false)
  const [searchQuery, setSearchQuery] = useState('')
  const [userMenuOpen, setUserMenuOpen] = useState(false)
  const [scrolled, setScrolled]       = useState(false)
  const [searchFocused, setSearchFocused] = useState(false)

  const navigate  = useNavigate()
  const { isAuthenticated, email, refreshToken, logout, isAdmin, isSeller } = useAuthStore()
  const { itemCount, openCart, clearCart } = useCartStore()
  const { items: wishlistItems, clearWishlist } = useWishlistStore()
  const { catalogCategories } = useCatalogCategories()

  // Scroll shadow effect
  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 10)
    window.addEventListener('scroll', onScroll, { passive: true })
    return () => window.removeEventListener('scroll', onScroll)
  }, [])

  // Close menus on outside click
  useEffect(() => {
    if (!userMenuOpen) return
    const close = () => setUserMenuOpen(false)
    document.addEventListener('click', close)
    return () => document.removeEventListener('click', close)
  }, [userMenuOpen])

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault()
    if (searchQuery.trim()) {
      navigate(`/products?search=${encodeURIComponent(searchQuery.trim())}`)
      setSearchQuery('')
    }
  }

  const handleLogout = async () => {
    try {
      if (refreshToken) await authApi.logout(refreshToken)
    } catch { /* ignore */ } finally {
      clearCart()
      clearWishlist()
      logout()
      setUserMenuOpen(false)
      navigate('/')
      toast.success('Çıkış yapıldı')
    }
  }

  const count = itemCount()
  const avatarLetter = email?.[0]?.toUpperCase() ?? 'U'

  return (
    <header className={`bg-gray-900 sticky top-0 z-50 transition-all duration-300 ${scrolled ? 'shadow-2xl shadow-black/30' : 'shadow-lg'}`}>

      {/* Top announcement bar */}
      <div className="bg-gradient-to-r from-vedat-primary via-orange-500 to-amber-500 animate-gradient text-white text-xs py-1.5 px-4 text-center font-medium tracking-wide">
        🎉 Türkiye'nin En Büyük E-Ticaret Platformu &nbsp;•&nbsp; 500₺ üzeri siparişlerde
        <span className="font-bold"> ÜCRETSİZ KARGO</span>
      </div>

      {/* Main navbar */}
      <div className="max-w-7xl mx-auto px-4 py-3 flex items-center gap-4">

        {/* Logo */}
        <Link to="/" className="flex items-center gap-2.5 shrink-0 group">
          <div className="relative w-9 h-9 rounded-xl bg-gradient-to-br from-vedat-primary to-orange-600 flex items-center justify-center shadow-lg shadow-orange-500/30 group-hover:shadow-orange-500/50 transition-shadow">
            <Package className="h-5 w-5 text-white" />
            <div className="absolute inset-0 rounded-xl bg-white/10 opacity-0 group-hover:opacity-100 transition-opacity" />
          </div>
          <div className="hidden sm:block">
            <span className="text-white font-bold text-xl font-['Outfit'] tracking-tight leading-none">Vedat</span>
            <span className="block text-orange-400 text-[9px] font-semibold tracking-[0.15em] uppercase leading-none">E-TİCARET</span>
          </div>
        </Link>

        {/* Search bar */}
        <form onSubmit={handleSearch} className="flex-1 max-w-2xl mx-auto">
          <div className={`relative flex items-center transition-all duration-300 ${searchFocused ? 'scale-[1.01]' : ''}`}>
            <input
              type="text"
              value={searchQuery}
              onChange={e => setSearchQuery(e.target.value)}
              onFocus={() => setSearchFocused(true)}
              onBlur={() => setSearchFocused(false)}
              placeholder="Ürün, kategori veya marka ara..."
              className={`w-full bg-white/10 text-white placeholder:text-gray-400 rounded-xl pl-4 pr-14 py-2.5 text-sm
                focus:outline-none focus:bg-white/15 focus:ring-2 focus:ring-vedat-primary/50
                border border-white/10 focus:border-vedat-primary/50
                transition-all duration-300`}
            />
            <button
              type="submit"
              className="absolute right-1.5 top-1/2 -translate-y-1/2 h-7 w-7 bg-vedat-primary hover:bg-orange-500 rounded-lg flex items-center justify-center transition-all duration-200 hover:scale-105 active:scale-95"
            >
              <Search className="h-3.5 w-3.5 text-white" />
            </button>
          </div>
        </form>

        {/* Action icons */}
        <div className="flex items-center gap-1">

          {/* Wishlist */}
          <Link
            to="/wishlist"
            className="hidden md:flex relative p-2.5 rounded-xl text-gray-400 hover:text-pink-400 hover:bg-white/5 transition-all duration-200"
          >
            <Heart className="h-5 w-5" />
            {isAuthenticated && wishlistItems.length > 0 && (
              <span className="absolute -top-0.5 -right-0.5 bg-pink-500 text-white text-[10px] min-w-[18px] h-[18px] rounded-full flex items-center justify-center font-bold shadow-lg">
                {wishlistItems.length > 99 ? '99+' : wishlistItems.length}
              </span>
            )}
          </Link>

          {/* Cart */}
          <button
            onClick={openCart}
            className="relative p-2.5 rounded-xl text-gray-400 hover:text-white hover:bg-white/5 transition-all duration-200 group"
          >
            <ShoppingCart className="h-5 w-5" />
            {isAuthenticated && count > 0 && (
              <span className="absolute -top-0.5 -right-0.5 bg-vedat-primary text-white text-[10px] min-w-[18px] h-[18px] rounded-full flex items-center justify-center font-bold shadow-lg animate-fade-in-down">
                {count > 99 ? '99+' : count}
              </span>
            )}
          </button>

          {/* User */}
          {isAuthenticated ? (
            <div className="relative" onClick={e => e.stopPropagation()}>
              <button
                onClick={() => setUserMenuOpen(v => !v)}
                className="flex items-center gap-2 p-1.5 pr-2.5 rounded-xl hover:bg-white/5 transition-all duration-200 group"
              >
                <div className="w-8 h-8 rounded-lg bg-gradient-to-br from-vedat-primary to-orange-600 flex items-center justify-center shadow-md shadow-orange-500/30 group-hover:shadow-orange-500/50 transition-shadow">
                  <span className="text-xs font-bold text-white uppercase">{avatarLetter}</span>
                </div>
                <ChevronDown className={`h-3.5 w-3.5 text-gray-400 transition-transform duration-200 ${userMenuOpen ? 'rotate-180' : ''}`} />
              </button>

              {userMenuOpen && (
                <div className="absolute right-0 top-full mt-2 w-56 bg-gray-800/95 backdrop-blur-xl rounded-2xl shadow-2xl border border-white/10 py-1.5 z-50 animate-fade-in-down">
                  <div className="px-4 py-3 border-b border-white/10">
                    <p className="text-xs text-gray-500 font-medium">Giriş yapıldı</p>
                    <p className="text-sm font-semibold text-white truncate mt-0.5">{email}</p>
                  </div>
                  <div className="py-1">
                    <Link to="/profile" onClick={() => setUserMenuOpen(false)}
                      className="flex items-center gap-3 px-4 py-2.5 text-sm text-gray-300 hover:text-white hover:bg-white/5 transition-colors rounded-lg mx-1">
                      <User className="h-4 w-4" /> Profilim
                    </Link>
                    <Link to="/orders" onClick={() => setUserMenuOpen(false)}
                      className="flex items-center gap-3 px-4 py-2.5 text-sm text-gray-300 hover:text-white hover:bg-white/5 transition-colors rounded-lg mx-1">
                      <Package className="h-4 w-4" /> Siparişlerim
                    </Link>
                    <Link to="/wishlist" onClick={() => setUserMenuOpen(false)}
                      className="flex items-center gap-3 px-4 py-2.5 text-sm text-gray-300 hover:text-white hover:bg-white/5 transition-colors rounded-lg mx-1">
                      <Heart className="h-4 w-4" /> Favorilerim
                    </Link>
                    {isAdmin() && (
                      <Link to="/admin" onClick={() => setUserMenuOpen(false)}
                        className="flex items-center gap-3 px-4 py-2.5 text-sm text-orange-400 hover:text-orange-300 hover:bg-orange-500/10 transition-colors rounded-lg mx-1">
                        <Settings className="h-4 w-4" /> Admin Panel
                      </Link>
                    )}
                    {isSeller() && (
                      <Link to="/seller" onClick={() => setUserMenuOpen(false)}
                        className="flex items-center gap-3 px-4 py-2.5 text-sm text-emerald-400 hover:text-emerald-300 hover:bg-emerald-500/10 transition-colors rounded-lg mx-1">
                        <Store className="h-4 w-4" /> Satıcı Paneli
                      </Link>
                    )}
                    <hr className="my-1 border-white/10 mx-4" />
                    <button onClick={handleLogout}
                      className="flex items-center gap-3 w-full px-4 py-2.5 text-sm text-red-400 hover:text-red-300 hover:bg-red-500/10 transition-colors rounded-lg mx-1">
                      <LogOut className="h-4 w-4" /> Çıkış Yap
                    </button>
                  </div>
                </div>
              )}
            </div>
          ) : (
            <Link to="/login"
              className="flex items-center gap-2 ml-1 px-4 py-2 rounded-xl bg-vedat-primary hover:bg-orange-500 text-white text-sm font-semibold transition-all duration-200 shadow-lg shadow-orange-500/25 hover:shadow-orange-500/40 active:scale-95">
              <User className="h-4 w-4" />
              <span className="hidden sm:inline">Giriş Yap</span>
            </Link>
          )}

          {/* Mobile toggle */}
          <button className="text-gray-400 hover:text-white md:hidden ml-1 p-2 rounded-xl hover:bg-white/5 transition-all"
            onClick={() => setMobileOpen(v => !v)}>
            {mobileOpen ? <X className="h-5 w-5" /> : <Menu className="h-5 w-5" />}
          </button>
        </div>
      </div>

      {/* Category nav */}
      <nav className="hidden md:block border-t border-white/5">
        <div className="max-w-7xl mx-auto px-4 flex items-center gap-1 py-1.5 overflow-x-auto scrollbar-none">
          <Link to="/products"
            className="text-gray-400 hover:text-white text-xs font-semibold whitespace-nowrap px-3 py-1.5 rounded-lg hover:bg-white/5 transition-all duration-200 mr-2 border-r border-white/10 pr-4">
            Tüm Ürünler
          </Link>
          {catalogCategories.map(cat => (
            <Link
              key={cat.slug}
              to={`/products?category=${cat.slug}`}
              className="flex items-center gap-1.5 text-gray-400 hover:text-white text-xs whitespace-nowrap px-3 py-1.5 rounded-lg hover:bg-white/5 transition-all duration-200 group"
            >
              <span className="text-sm group-hover:scale-110 transition-transform duration-200">{cat.emoji}</span>
              <span className={`${cat.navColor} transition-colors`}>{cat.name}</span>
            </Link>
          ))}
        </div>
      </nav>

      {/* Mobile menu */}
      {mobileOpen && (
        <div className="md:hidden border-t border-white/10 px-4 py-3 flex flex-col gap-1 animate-fade-in-down">
          {catalogCategories.map(cat => (
            <Link key={cat.slug} to={`/products?category=${cat.slug}`}
              onClick={() => setMobileOpen(false)}
              className="flex items-center gap-3 text-gray-300 hover:text-white text-sm py-2 px-3 rounded-xl hover:bg-white/5 transition-all">
              <span>{cat.emoji}</span>
              {cat.name}
            </Link>
          ))}
        </div>
      )}
    </header>
  )
}
