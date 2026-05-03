import { Shield, Lock, Eye, AlertTriangle } from 'lucide-react'

export default function SecurityPage() {
  const features = [
    {
      icon: Lock,
      title: 'SSL/TLS Şifreleme',
      desc: 'Tüm veri iletimi 256-bit SSL/TLS şifreleme ile korunmaktadır. Tarayıcı adres çubuğundaki kilit simgesi bağlantınızın güvenli olduğunu gösterir.',
    },
    {
      icon: Shield,
      title: 'Iyzico Güvenli Ödeme',
      desc: 'Ödeme işlemleri PCI-DSS sertifikalı Iyzico altyapısı üzerinden gerçekleştirilmektedir. Kart bilgileriniz sunucularımızda depolanmamaktadır.',
    },
    {
      icon: Eye,
      title: '3D Secure Doğrulama',
      desc: 'Tüm kart ödemeleri için 3D Secure (OTP) doğrulaması zorunludur. Bu sayede yetkisiz işlemlerin önüne geçilmektedir.',
    },
    {
      icon: AlertTriangle,
      title: 'Dolandırıcılık Önleme',
      desc: 'Şüpheli işlem paternleri otomatik sistemlerimiz tarafından tespit edilmekte; anormal aktiviteler için hesabınız geçici olarak korunma moduna alınmaktadır.',
    },
  ]

  return (
    <div className="max-w-4xl mx-auto px-4 py-12">
      <h1 className="text-3xl font-bold text-gray-900 mb-2">Güvenlik</h1>
      <p className="text-gray-500 mb-10">Verilerinizi ve işlemlerinizi nasıl koruduğumuzu öğrenin.</p>

      <div className="grid sm:grid-cols-2 gap-6 mb-12">
        {features.map(({ icon: Icon, title, desc }) => (
          <div key={title} className="bg-white border border-gray-100 rounded-2xl p-6 shadow-sm hover:shadow-md transition-shadow">
            <div className="w-12 h-12 bg-orange-50 rounded-xl flex items-center justify-center mb-4">
              <Icon className="w-6 h-6 text-orange-500" />
            </div>
            <h3 className="font-semibold text-gray-900 mb-2">{title}</h3>
            <p className="text-gray-600 text-sm leading-relaxed">{desc}</p>
          </div>
        ))}
      </div>

      <div className="bg-amber-50 border border-amber-200 rounded-2xl p-6">
        <h3 className="font-semibold text-amber-900 mb-2">Güvenlik İhlali Bildirimi</h3>
        <p className="text-amber-800 text-sm">
          Hesabınızda yetkisiz erişim şüphesi yaşıyorsanız hemen{' '}
          <a href="mailto:security@vedat-ecommerce.local" className="font-semibold underline">
            security@vedat-ecommerce.local
          </a>{' '}
          adresine bildirin ve şifrenizi değiştirin.
        </p>
      </div>
    </div>
  )
}
