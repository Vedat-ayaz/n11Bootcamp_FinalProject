import { Link } from 'react-router-dom'
import { Package, Mail, Phone, MapPin, Twitter, Instagram, Linkedin, Youtube, ArrowRight, Shield } from 'lucide-react'
import { useState } from 'react'

import { useAuthStore } from '@/store/authStore'

const FOOTER_LINKS = {
  'Kurumsal': [
    { label: 'Hakkımızda', to: '/about' },
    { label: 'Kariyer', to: '/careers' },
    { label: 'Basın', to: '/press' },
    { label: 'İş Ortaklığı', to: '/partners' },
  ],
  'Yardım': [
    { label: 'Sık Sorulan Sorular', to: '/faq' },
    { label: 'Kargo Takip', to: '/' },
    { label: 'İade & Değişim', to: '/returns' },
    { label: 'Satıcı Ol', to: '/seller-register', isSellerOnly: true },
  ],
  'Politikalar': [
    { label: 'Gizlilik Politikası', to: '/privacy-policy' },
    { label: 'Kullanım Koşulları', to: '/terms-of-service' },
    { label: 'KVKK', to: '/kvkk' },
    { label: 'Güvenlik', to: '/security' },
  ],
}

const SOCIAL_LINKS = [
  { Icon: Twitter,   label: 'Twitter',   href: '#', color: 'hover:bg-sky-500/20   hover:text-sky-400' },
  { Icon: Instagram, label: 'Instagram', href: '#', color: 'hover:bg-pink-500/20  hover:text-pink-400' },
  { Icon: Youtube,   label: 'Youtube',   href: '#', color: 'hover:bg-red-500/20   hover:text-red-400' },
  { Icon: Linkedin,  label: 'LinkedIn',  href: '#', color: 'hover:bg-blue-500/20  hover:text-blue-400' },
]

const PAYMENT_METHODS = ['iyzico', 'Mastercard', 'Visa', 'PayPal', 'TROY']

export default function Footer() {
  const [email, setEmail] = useState('')
  const [subscribed, setSubscribed] = useState(false)
  const { isSeller } = useAuthStore()

  const handleNewsletter = (e: React.FormEvent) => {
    e.preventDefault()
    if (email.trim()) {
      setSubscribed(true)
      setEmail('')
    }
  }

  const filteredFooterLinks = Object.entries(FOOTER_LINKS).reduce((acc, [title, links]) => {
    acc[title] = links.filter(link => {
      if (link.label === 'Satıcı Ol') return !isSeller()
      return true
    })
    return acc
  }, {} as Record<string, typeof FOOTER_LINKS[keyof typeof FOOTER_LINKS]>)

  return (
    <footer className="bg-gray-900 text-gray-400 mt-16">

      {/* Top gradient divider */}
      <div className="h-px bg-gradient-to-r from-transparent via-vedat-primary/50 to-transparent" />

      {/* Newsletter bar */}
      <div className="border-b border-white/5">
        <div className="max-w-7xl mx-auto px-4 py-8 flex flex-col sm:flex-row items-center justify-between gap-6">
          <div>
            <h3 className="text-white font-bold text-lg font-['Outfit']">
              📬 Kampanyalardan haberdar ol!
            </h3>
            <p className="text-sm text-gray-500 mt-0.5">İlk üyelerde %10 indirim + haftalık fırsatlar</p>
          </div>
          {subscribed ? (
            <div className="flex items-center gap-2 text-emerald-400 font-semibold text-sm bg-emerald-500/10 px-5 py-2.5 rounded-xl border border-emerald-500/20">
              ✓ Aboneliğiniz kaydedildi, teşekkürler!
            </div>
          ) : (
            <form onSubmit={handleNewsletter} className="flex gap-2 w-full sm:w-auto">
              <input
                type="email"
                value={email}
                onChange={e => setEmail(e.target.value)}
                placeholder="E-posta adresiniz"
                required
                className="flex-1 sm:w-64 bg-white/10 border border-white/10 text-white placeholder:text-gray-500 rounded-xl px-4 py-2.5 text-sm focus:outline-none focus:ring-2 focus:ring-vedat-primary/40 focus:border-vedat-primary/40 transition-all"
              />
              <button
                type="submit"
                className="flex items-center gap-2 bg-vedat-primary hover:bg-orange-500 text-white font-semibold px-4 py-2.5 rounded-xl transition-all duration-200 hover:scale-105 active:scale-95 whitespace-nowrap shadow-lg shadow-orange-500/20"
              >
                Abone Ol <ArrowRight className="h-4 w-4" />
              </button>
            </form>
          )}
        </div>
      </div>

      {/* Main footer grid */}
      <div className="max-w-7xl mx-auto px-4 py-12 grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-10">

        {/* Brand column */}
        <div className="lg:col-span-2">
          <div className="flex items-center gap-2.5 mb-4">
            <div className="w-9 h-9 rounded-xl bg-gradient-to-br from-vedat-primary to-orange-600 flex items-center justify-center shadow-lg shadow-orange-500/20">
              <Package className="h-5 w-5 text-white" />
            </div>
            <div>
              <span className="text-white font-bold text-xl font-['Outfit'] leading-none">Vedat</span>
              <span className="block text-orange-400 text-[9px] font-semibold tracking-[0.15em] uppercase leading-none">E-TİCARET</span>
            </div>
          </div>

          <p className="text-sm text-gray-500 leading-relaxed mb-6 max-w-xs">
            Türkiye'nin güvenilir e-ticaret platformu. Milyonlarca ürün, güvenli alışveriş ve hızlı teslimat ile yanınızdayız.
          </p>

          {/* Contact info */}
          <ul className="space-y-3 text-sm mb-6">
            <li className="flex items-center gap-3 text-gray-500 hover:text-gray-300 transition-colors">
              <div className="w-7 h-7 rounded-lg bg-white/5 flex items-center justify-center shrink-0">
                <Mail className="h-3.5 w-3.5 text-vedat-primary" />
              </div>
              destek@vedateticaret.com
            </li>
            <li className="flex items-center gap-3 text-gray-500 hover:text-gray-300 transition-colors">
              <div className="w-7 h-7 rounded-lg bg-white/5 flex items-center justify-center shrink-0">
                <Phone className="h-3.5 w-3.5 text-vedat-primary" />
              </div>
              0850 123 45 67
            </li>
            <li className="flex items-center gap-3 text-gray-500">
              <div className="w-7 h-7 rounded-lg bg-white/5 flex items-center justify-center shrink-0">
                <MapPin className="h-3.5 w-3.5 text-vedat-primary" />
              </div>
              İstanbul, Türkiye
            </li>
          </ul>

          {/* Social links */}
          <div className="flex items-center gap-2">
            {SOCIAL_LINKS.map(({ Icon, label, href, color }) => (
              <a key={label} href={href} aria-label={label}
                className={`w-9 h-9 rounded-xl bg-white/5 border border-white/5 flex items-center justify-center text-gray-500 transition-all duration-200 hover:scale-110 active:scale-95 hover:border-transparent ${color}`}>
                <Icon className="h-4 w-4" />
              </a>
            ))}
          </div>
        </div>

        {/* Link columns */}
        {Object.entries(filteredFooterLinks).map(([title, links]) => (
          <div key={title}>
            <h4 className="text-white font-bold text-sm mb-4 font-['Outfit'] uppercase tracking-wide">{title}</h4>
            <ul className="space-y-2.5">
              {links.map(link => (
                <li key={link.label}>
                  <Link to={link.to}
                    className="text-sm text-gray-500 hover:text-white hover:pl-1 transition-all duration-200 flex items-center gap-1 group">
                    <span className="w-0 group-hover:w-2 overflow-hidden transition-all duration-200 text-vedat-primary">›</span>
                    {link.label}
                  </Link>
                </li>
              ))}
            </ul>
          </div>
        ))}
      </div>

      {/* Bottom bar */}
      <div className="border-t border-white/5">
        <div className="max-w-7xl mx-auto px-4 py-5 flex flex-col sm:flex-row items-center justify-between gap-4">
          <p className="text-xs text-gray-600">
            © 2026 Vedat E-Ticaret. Tüm hakları saklıdır.
          </p>

          {/* Payment badges */}
          <div className="flex items-center gap-2">
            <Shield className="h-3.5 w-3.5 text-emerald-500" />
            <span className="text-xs text-gray-600 mr-2">Güvenli ödeme:</span>
            {PAYMENT_METHODS.map(method => (
              <span key={method}
                className="text-[10px] font-bold text-gray-500 bg-white/5 border border-white/10 px-2 py-1 rounded-md hover:border-white/20 hover:text-gray-300 transition-colors cursor-default">
                {method}
              </span>
            ))}
          </div>
        </div>
      </div>
    </footer>
  )
}
