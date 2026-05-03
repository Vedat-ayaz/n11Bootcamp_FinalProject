import { Outlet, NavLink, useNavigate } from 'react-router-dom'
import { LayoutDashboard, Package, ShoppingBag, Tag, Warehouse, LogOut, ChevronRight, Bot, RotateCcw, Store } from 'lucide-react'
import { useAuthStore } from '@/store/authStore'
import { useState, useEffect } from 'react'
import { aiCopilotApi } from '@/api/aiCopilot'
import type { HealthSnapshot } from '@/types/aiCopilot'

function SystemHealthWidget() {
  const [health, setHealth] = useState<HealthSnapshot | null>(null)

  useEffect(() => {
    aiCopilotApi.getHealthSnapshot().then(setHealth).catch(() => {})
  }, [])

  if (!health) return null

  const up = health.services.filter(s => s.status === 'UP').length
  const total = health.services.length

  return (
    <div 
      className="flex items-center gap-2 p-1.5 rounded-md bg-black/20" 
      title={`${up}/${total} Servis Çalışıyor`}
    >
      <div className="flex gap-0.5 flex-1">
        {health.services.map(s => (
          <div 
            key={s.name}
            className={`flex-1 h-1.5 rounded-full ${s.status === 'UP' ? 'bg-emerald-500' : s.status === 'DOWN' ? 'bg-red-500' : 'bg-amber-500'}`}
          />
        ))}
      </div>
      <span className="text-[10px] text-white/70 font-mono leading-none">{up}/{total}</span>
    </div>
  )
}

const navItems = [
  { to: '/admin',           label: 'Dashboard',   icon: LayoutDashboard, end: true },
  { to: '/admin/products',  label: 'Ürünler',     icon: Package },
  { to: '/admin/orders',    label: 'Siparişler',  icon: ShoppingBag },
  { to: '/admin/coupons',   label: 'Kuponlar',    icon: Tag },
  { to: '/admin/inventory', label: 'Stok',        icon: Warehouse },
  { to: '/admin/sellers',   label: 'Satıcılar',   icon: Store },
  { to: '/admin/returns',   label: 'İadeler',     icon: RotateCcw },
  { to: '/admin/ai-incident-copilot', label: 'AI Copilot', icon: Bot },
]

export default function AdminLayout() {
  const { logout, email } = useAuthStore()
  const navigate = useNavigate()

  function handleLogout() {
    logout()
    navigate('/login')
  }

  return (
    <div className="flex min-h-screen bg-gray-100">
      {/* Sidebar */}
      <aside className="w-56 bg-vedat-secondary text-white flex flex-col shrink-0">
        <div className="px-4 py-5 border-b border-white/10">
          <p className="text-xs text-white/50 uppercase tracking-wider">Vedat Admin</p>
          <p className="text-sm font-medium truncate mt-0.5 mb-3">{email}</p>
          
          <SystemHealthWidget />
        </div>

        <nav className="flex-1 py-4 space-y-0.5 px-2">
          {navItems.map(({ to, label, icon: Icon, end }) => (
            <NavLink
              key={to}
              to={to}
              end={end}
              className={({ isActive }) =>
                `flex items-center gap-2.5 px-3 py-2 rounded-lg text-sm transition-colors ${
                  isActive ? 'bg-white/15 text-white font-medium' : 'text-white/70 hover:bg-white/10 hover:text-white'
                }`
              }
            >
              <Icon className="h-4 w-4" />
              {label}
            </NavLink>
          ))}
        </nav>

        <div className="px-2 pb-4 border-t border-white/10 pt-4 space-y-1">
          <NavLink to="/" className="flex items-center gap-2 px-3 py-2 text-sm text-white/60 hover:text-white rounded-lg hover:bg-white/10">
            <ChevronRight className="h-4 w-4" /> Siteye Dön
          </NavLink>
          <button onClick={handleLogout} className="w-full flex items-center gap-2 px-3 py-2 text-sm text-white/60 hover:text-red-300 rounded-lg hover:bg-white/10">
            <LogOut className="h-4 w-4" /> Çıkış
          </button>
        </div>
      </aside>

      {/* Main */}
      <main className="flex-1 overflow-auto">
        <Outlet />
      </main>
    </div>
  )
}
