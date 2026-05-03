import { Mail, Megaphone, Newspaper, Radio } from 'lucide-react'

const releases = [
  {
    title: 'Vedat E-Ticaret demo platformu yayında',
    date: '30 Nisan 2026',
    text: 'Mikroservis mimarisiyle hazırlanan platform; katalog, sepet, sipariş ve ödeme akışlarını tek deneyimde topluyor.',
  },
  {
    title: 'Güvenli ödeme ve hızlı alışveriş odağı',
    date: '18 Nisan 2026',
    text: 'JWT tabanlı güvenlik, iyzico entegrasyonu ve izlenebilir servis altyapısıyla uçtan uca alışveriş senaryoları destekleniyor.',
  },
  {
    title: 'Operasyon panelleri ve stok yönetimi eklendi',
    date: '5 Nisan 2026',
    text: 'Admin ürün, kupon, sipariş ve envanter ekranlarıyla operasyonel yönetim deneyimi genişletildi.',
  },
]

export default function PressPage() {
  return (
    <div className="bg-white">
      <section className="border-b border-gray-100">
        <div className="max-w-6xl mx-auto px-4 py-12">
          <div className="max-w-3xl">
            <div className="inline-flex items-center gap-2 text-sm font-semibold text-vedat-primary mb-3">
              <Megaphone className="h-4 w-4" />
              Basın
            </div>
            <h1 className="text-3xl md:text-4xl font-bold text-gray-900 mb-4">Basın Odası</h1>
            <p className="text-gray-600 leading-relaxed text-lg">
              Vedat E-Ticaret hakkında duyurular, proje notları ve medya iletişim bilgileri.
            </p>
          </div>
        </div>
      </section>

      <section className="max-w-6xl mx-auto px-4 py-10">
        <div className="grid lg:grid-cols-[1fr_320px] gap-8">
          <div className="space-y-4">
            {releases.map(item => (
              <article key={item.title} className="border border-gray-100 rounded-lg p-5">
                <div className="flex items-center gap-2 text-xs text-gray-500 mb-2">
                  <Newspaper className="h-4 w-4 text-vedat-primary" />
                  {item.date}
                </div>
                <h2 className="font-bold text-gray-900 mb-2">{item.title}</h2>
                <p className="text-sm text-gray-600 leading-relaxed">{item.text}</p>
              </article>
            ))}
          </div>

          <aside className="space-y-4">
            <div className="border border-gray-100 rounded-lg p-5">
              <Radio className="h-7 w-7 text-vedat-primary mb-4" />
              <h2 className="font-bold text-gray-900 mb-2">Medya Kiti</h2>
              <p className="text-sm text-gray-600 leading-relaxed">
                Logo, ürün ekran görüntüleri ve proje açıklamaları için basın ekibiyle iletişime geçin.
              </p>
            </div>

            <div className="bg-gray-50 rounded-lg p-5">
              <Mail className="h-6 w-6 text-vedat-primary mb-3" />
              <h2 className="font-bold text-gray-900 mb-1">Basın İletişim</h2>
              <a href="mailto:basin@vedateticaret.com" className="text-sm text-vedat-primary font-semibold hover:underline">
                basin@vedateticaret.com
              </a>
              <p className="text-xs text-gray-500 mt-2">Yanıt süresi: 1-2 iş günü</p>
            </div>
          </aside>
        </div>
      </section>
    </div>
  )
}
