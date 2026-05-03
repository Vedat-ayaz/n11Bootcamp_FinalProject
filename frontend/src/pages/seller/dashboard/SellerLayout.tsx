import { Outlet, NavLink, useNavigate } from 'react-router-dom'
import { LayoutDashboard, Package, Settings, LogOut, ChevronRight, Store, RotateCcw } from 'lucide-react'
import { useAuthStore } from '@/store/authStore'

const navItems = [
  { to: '/seller',           label: 'Dashboard',       icon: LayoutDashboard, end: true },
  { to: '/seller/products',  label: 'Ürünlerim',       icon: Package },
  { to: '/seller/returns',   label: 'İade Talepleri',  icon: RotateCcw },
  { to: '/seller/profile',   label: 'Mağaza Ayarları', icon: Settings },
]

export default function SellerLayout() {
  const { logout, email } = useAuthStore()
  const navigate = useNavigate()

  function handleLogout() {
    logout()
    navigate('/login')
  }

  return (
    <div className="flex min-h-screen bg-gray-50">
      {/* Sidebar */}
      <aside className="w-64 bg-slate-900 text-white flex flex-col shrink-0">
        <div className="px-5 py-6 border-b border-white/10 flex items-center gap-3">
          <Store className="h-8 w-8 text-blue-400" />
          <div>
            <p className="text-sm font-semibold tracking-wide">Satıcı Paneli</p>
            <p className="text-xs text-white/50 truncate max-w-[150px]">{email}</p>
          </div>
        </div>

        <nav className="flex-1 py-6 space-y-1 px-3">
          {navItems.map(({ to, label, icon: Icon, end }) => (
            <NavLink
              key={to}
              to={to}
              end={end}
              className={({ isActive }) =>
                `flex items-center gap-3 px-4 py-3 rounded-xl text-sm font-medium transition-all duration-200 ${
                  isActive ? 'bg-blue-600 text-white shadow-md shadow-blue-900/20' : 'text-slate-400 hover:bg-white/5 hover:text-white'
                }`
              }
            >
              <Icon className="h-5 w-5" />
              {label}
            </NavLink>
          ))}
        </nav>

        <div className="px-3 pb-6 border-t border-white/10 pt-6 space-y-2">
          <NavLink to="/" className="flex items-center gap-3 px-4 py-3 text-sm font-medium text-slate-400 hover:text-white rounded-xl hover:bg-white/5 transition-all">
            <ChevronRight className="h-5 w-5" /> Siteye Dön
          </NavLink>
          <button onClick={handleLogout} className="w-full flex items-center gap-3 px-4 py-3 text-sm font-medium text-slate-400 hover:text-red-400 rounded-xl hover:bg-white/5 transition-all">
            <LogOut className="h-5 w-5" /> Çıkış Yap
          </button>
        </div>
      </aside>

      {/* Main Content */}
      <main className="flex-1 overflow-auto bg-slate-50/50">
        <Outlet />
      </main>
    </div>
  )
}
