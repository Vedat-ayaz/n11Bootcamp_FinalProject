import { Link } from 'react-router-dom'
import { CircleHelp, CreditCard, PackageCheck, RotateCcw, ShieldCheck, Truck } from 'lucide-react'

const faqGroups = [
  {
    title: 'Sipariş',
    icon: PackageCheck,
    questions: [
      {
        question: 'Siparişimi nasıl oluşturabilirim?',
        answer: 'Ürünü sepete ekleyip Sepeti Tamamla adımına geçerek teslimat ve ödeme bilgilerinizi doldurabilirsiniz.',
      },
      {
        question: 'Siparişimi nereden takip ederim?',
        answer: 'Giriş yaptıktan sonra Siparişlerim sayfasından sipariş durumunuzu ve detaylarınızı görüntüleyebilirsiniz.',
      },
    ],
  },
  {
    title: 'Kargo',
    icon: Truck,
    questions: [
      {
        question: 'Kargo süresi ne kadar?',
        answer: 'Demo akışında teslimat süresi 1-3 iş günü olarak gösterilir. Gerçek entegrasyonda süre kargo firmasına göre güncellenir.',
      },
      {
        question: 'Kargo ücreti var mı?',
        answer: 'Platformda 500 TL üzeri siparişler için ücretsiz kargo bilgisi gösterilir.',
      },
    ],
  },
  {
    title: 'Ödeme',
    icon: CreditCard,
    questions: [
      {
        question: 'Hangi ödeme yöntemleri destekleniyor?',
        answer: 'Ödeme akışı iyzico sandbox entegrasyonu üzerinden kredi kartı senaryolarını destekleyecek şekilde hazırlanmıştır.',
      },
      {
        question: 'Ödeme bilgilerim güvende mi?',
        answer: 'Oturum güvenliği JWT ile, ödeme akışı ise SSL ve iyzico altyapısı referans alınarak tasarlanmıştır.',
      },
    ],
  },
  {
    title: 'İade',
    icon: RotateCcw,
    questions: [
      {
        question: 'İade süreci nasıl işler?',
        answer: 'Sipariş tesliminden sonra iade talebi oluşturulabilir. Demo proje kapsamında iade ekranları operasyon akışına temel oluşturacak şekilde modellenmiştir.',
      },
      {
        question: 'Kupon kullandığım siparişi iade edersem ne olur?',
        answer: 'İade senaryosunda sipariş toplamı ve indirim tutarı birlikte değerlendirilir; nihai hesaplama operasyon kurallarına göre yapılır.',
      },
    ],
  },
]

export default function FaqPage() {
  return (
    <div className="bg-white">
      <section className="border-b border-gray-100">
        <div className="max-w-6xl mx-auto px-4 py-12">
          <div className="max-w-3xl">
            <div className="inline-flex items-center gap-2 text-sm font-semibold text-vedat-primary mb-3">
              <CircleHelp className="h-4 w-4" />
              Yardım Merkezi
            </div>
            <h1 className="text-3xl md:text-4xl font-bold text-gray-900 mb-4">Sık Sorulan Sorular</h1>
            <p className="text-gray-600 leading-relaxed text-lg">
              Sipariş, ödeme, kargo ve iade süreçleri hakkında en çok merak edilen başlıkları burada bulabilirsiniz.
            </p>
          </div>
        </div>
      </section>

      <section className="max-w-6xl mx-auto px-4 py-10">
        <div className="grid lg:grid-cols-[1fr_300px] gap-8">
          <div className="space-y-6">
            {faqGroups.map(group => (
              <div key={group.title} className="border border-gray-100 rounded-lg overflow-hidden">
                <div className="px-5 py-4 bg-gray-50 border-b border-gray-100 flex items-center gap-2">
                  <group.icon className="h-5 w-5 text-vedat-primary" />
                  <h2 className="font-bold text-gray-900">{group.title}</h2>
                </div>
                <div className="divide-y divide-gray-100">
                  {group.questions.map(item => (
                    <div key={item.question} className="p-5">
                      <h3 className="font-semibold text-gray-900 mb-2">{item.question}</h3>
                      <p className="text-sm text-gray-600 leading-relaxed">{item.answer}</p>
                    </div>
                  ))}
                </div>
              </div>
            ))}
          </div>

          <aside className="space-y-4">
            <div className="border border-gray-100 rounded-lg p-5">
              <ShieldCheck className="h-7 w-7 text-vedat-primary mb-4" />
              <h2 className="font-bold text-gray-900 mb-2">Hesabınızla devam edin</h2>
              <p className="text-sm text-gray-600 leading-relaxed mb-4">
                Siparişlerinizi görmek, sepetinizi yönetmek ve profil bilgilerinizi düzenlemek için giriş yapın.
              </p>
              <Link to="/login" className="btn-primary block text-center">Giriş Yap</Link>
            </div>

            <div className="bg-gray-50 rounded-lg p-5">
              <h2 className="font-bold text-gray-900 mb-2">Destek</h2>
              <p className="text-sm text-gray-600 leading-relaxed">
                Aradığınız yanıtı bulamadıysanız destek ekibimize e-posta gönderebilirsiniz.
              </p>
              <a href="mailto:destek@vedateticaret.com" className="text-sm text-vedat-primary font-semibold hover:underline mt-3 inline-block">
                destek@vedateticaret.com
              </a>
            </div>
          </aside>
        </div>
      </section>
    </div>
  )
}
