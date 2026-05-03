import { Link } from 'react-router-dom'
import { BriefcaseBusiness, Code2, HeartHandshake, Sparkles } from 'lucide-react'

const roles = [
  'Frontend Developer',
  'Backend Developer',
  'DevOps Engineer',
  'Product Designer',
]

export default function CareersPage() {
  return (
    <div className="bg-white">
      <section className="border-b border-gray-100">
        <div className="max-w-6xl mx-auto px-4 py-12">
          <div className="max-w-3xl">
            <div className="inline-flex items-center gap-2 text-sm font-semibold text-vedat-primary mb-3">
              <BriefcaseBusiness className="h-4 w-4" />
              Kariyer
            </div>
            <h1 className="text-3xl md:text-4xl font-bold text-gray-900 mb-4">Birlikte geliştirelim</h1>
            <p className="text-gray-600 leading-relaxed text-lg">
              Vedat E-Ticaret ekibi; ürün, mühendislik ve operasyon disiplinlerini aynı hedefte
              buluşturan öğrenmeye açık bir çalışma kültürü kurar.
            </p>
          </div>
        </div>
      </section>

      <section className="max-w-6xl mx-auto px-4 py-10">
        <div className="grid md:grid-cols-3 gap-5 mb-10">
          {[
            {
              icon: Code2,
              title: 'Güçlü Teknoloji',
              text: 'Spring Boot mikroservisleri, React, Docker ve gözlemlenebilirlik araçlarıyla üretime yakın pratikler.',
            },
            {
              icon: HeartHandshake,
              title: 'Takım Kültürü',
              text: 'Açık iletişim, kod kalitesi ve kullanıcı etkisi üzerinden karar alma alışkanlığı.',
            },
            {
              icon: Sparkles,
              title: 'Gelişim Alanı',
              text: 'Yeni fikirleri denemek, sorumluluk almak ve uçtan uca ürün deneyimi inşa etmek için geniş alan.',
            },
          ].map(item => (
            <div key={item.title} className="border border-gray-100 rounded-lg p-5">
              <item.icon className="h-7 w-7 text-vedat-primary mb-4" />
              <h2 className="font-bold text-gray-900 mb-2">{item.title}</h2>
              <p className="text-sm text-gray-600 leading-relaxed">{item.text}</p>
            </div>
          ))}
        </div>

        <div className="border border-gray-100 rounded-lg overflow-hidden">
          <div className="px-5 py-4 border-b border-gray-100">
            <h2 className="font-bold text-gray-900">Açık Pozisyonlar</h2>
            <p className="text-sm text-gray-500 mt-1">Demo proje kapsamında örnek ekip rolleri.</p>
          </div>
          <div className="divide-y divide-gray-100">
            {roles.map(role => (
              <div key={role} className="px-5 py-4 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
                <div>
                  <h3 className="font-semibold text-gray-900">{role}</h3>
                  <p className="text-sm text-gray-500">Hibrit · İstanbul · Tam zamanlı</p>
                </div>
                <a href="mailto:kariyer@vedateticaret.com" className="btn-secondary text-center text-sm">
                  Başvur
                </a>
              </div>
            ))}
          </div>
        </div>

        <div className="mt-10 bg-gray-50 rounded-lg p-6 flex flex-col md:flex-row md:items-center md:justify-between gap-4">
          <p className="text-sm text-gray-600">Genel başvuru için CV’nizi kariyer ekibimize gönderebilirsiniz.</p>
          <Link to="/about" className="text-vedat-primary font-semibold text-sm hover:underline">Şirketi Tanıyın</Link>
        </div>
      </section>
    </div>
  )
}
