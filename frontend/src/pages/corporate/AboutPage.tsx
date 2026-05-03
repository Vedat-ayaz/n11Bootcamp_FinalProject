import { Link } from 'react-router-dom'
import { Package, ShieldCheck, Truck, Users } from 'lucide-react'

const stats = [
  { label: 'Aktif kategori', value: '7+' },
  { label: 'Demo ürün', value: '100+' },
  { label: 'Mikroservis', value: '10+' },
  { label: 'Güvenli işlem', value: 'SSL' },
]

export default function AboutPage() {
  return (
    <div className="bg-white">
      <section className="border-b border-gray-100">
        <div className="max-w-6xl mx-auto px-4 py-12">
          <div className="max-w-3xl">
            <div className="inline-flex items-center gap-2 text-sm font-semibold text-vedat-primary mb-3">
              <Package className="h-4 w-4" />
              Vedat E-Ticaret
            </div>
            <h1 className="text-3xl md:text-4xl font-bold text-gray-900 mb-4">Hakkımızda</h1>
            <p className="text-gray-600 leading-relaxed text-lg">
              Vedat E-Ticaret, modern e-ticaret deneyimini güvenli ödeme, hızlı teslimat ve
              sade kullanıcı deneyimiyle bir araya getiren bir alışveriş platformudur.
            </p>
          </div>
        </div>
      </section>

      <section className="max-w-6xl mx-auto px-4 py-10">
        <div className="grid md:grid-cols-4 gap-4 mb-10">
          {stats.map(stat => (
            <div key={stat.label} className="border border-gray-100 rounded-lg p-4">
              <p className="text-2xl font-bold text-gray-900">{stat.value}</p>
              <p className="text-sm text-gray-500 mt-1">{stat.label}</p>
            </div>
          ))}
        </div>

        <div className="grid md:grid-cols-3 gap-5">
          {[
            {
              icon: ShieldCheck,
              title: 'Güvenilir Alışveriş',
              text: 'JWT tabanlı oturum yönetimi, güvenli ödeme altyapısı ve izlenebilir sipariş süreçleriyle çalışıyoruz.',
            },
            {
              icon: Truck,
              title: 'Hızlı Operasyon',
              text: 'Stok, sepet, sipariş ve bildirim süreçleri ayrık servislerle yönetilerek hızlı ve ölçeklenebilir bir yapı sunar.',
            },
            {
              icon: Users,
              title: 'Kullanıcı Odaklılık',
              text: 'Ürün keşfinden ödeme adımına kadar akışı anlaşılır, hızlı ve erişilebilir tutmaya odaklanıyoruz.',
            },
          ].map(item => (
            <div key={item.title} className="border border-gray-100 rounded-lg p-5">
              <item.icon className="h-7 w-7 text-vedat-primary mb-4" />
              <h2 className="font-bold text-gray-900 mb-2">{item.title}</h2>
              <p className="text-sm text-gray-600 leading-relaxed">{item.text}</p>
            </div>
          ))}
        </div>

        <div className="mt-10 bg-gray-50 rounded-lg p-6 flex flex-col md:flex-row md:items-center md:justify-between gap-4">
          <div>
            <h2 className="font-bold text-gray-900">Alışverişe hazır mısınız?</h2>
            <p className="text-sm text-gray-600 mt-1">Öne çıkan ürünleri keşfedin ve güvenli alışverişe başlayın.</p>
          </div>
          <Link to="/products" className="btn-primary text-center">Ürünleri Keşfet</Link>
        </div>
      </section>
    </div>
  )
}
