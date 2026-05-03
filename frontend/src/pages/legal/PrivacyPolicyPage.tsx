export default function PrivacyPolicyPage() {
  return (
    <div className="max-w-4xl mx-auto px-4 py-12">
      <h1 className="text-3xl font-bold text-gray-900 mb-2">Gizlilik Politikası</h1>
      <p className="text-gray-500 mb-8">Son güncelleme: Ocak 2026</p>

      <div className="prose prose-gray max-w-none space-y-6 text-gray-700">
        <section>
          <h2 className="text-xl font-semibold text-gray-900 mb-3">1. Kişisel Verilerin İşlenmesi</h2>
          <p>Vedat E-Ticaret olarak kişisel verilerinizi 6698 sayılı Kişisel Verilerin Korunması Kanunu (KVKK) kapsamında işlemekteyiz. Topladığımız kişisel veriler; ad-soyad, e-posta adresi, telefon numarası, teslimat adresi ve ödeme bilgilerini kapsamaktadır.</p>
        </section>

        <section>
          <h2 className="text-xl font-semibold text-gray-900 mb-3">2. Veri Toplama Amaçları</h2>
          <ul className="list-disc pl-5 space-y-1">
            <li>Sipariş işleme ve teslimat süreçlerini yönetmek</li>
            <li>Müşteri hizmetleri desteği sağlamak</li>
            <li>Yasal yükümlülükleri yerine getirmek</li>
            <li>Pazarlama faaliyetleri (açık rızanız dahilinde)</li>
            <li>Platform güvenliğini sağlamak</li>
          </ul>
        </section>

        <section>
          <h2 className="text-xl font-semibold text-gray-900 mb-3">3. Veri Güvenliği</h2>
          <p>Kişisel verileriniz şifreleme teknolojileri ile korunmaktadır. Ödeme bilgileriniz Iyzico güvencesi altında işlenmekte olup kartınız bilgileri sunucularımızda saklanmamaktadır.</p>
        </section>

        <section>
          <h2 className="text-xl font-semibold text-gray-900 mb-3">4. Üçüncü Taraflarla Paylaşım</h2>
          <p>Kişisel verileriniz; kargo şirketleri, ödeme altyapı sağlayıcıları ve yasal zorunluluklar dışında üçüncü taraflarla paylaşılmamaktadır.</p>
        </section>

        <section>
          <h2 className="text-xl font-semibold text-gray-900 mb-3">5. Haklarınız</h2>
          <p>KVKK kapsamında kişisel verilerinize erişme, düzeltme, silme ve işlemenin kısıtlanmasını talep etme haklarına sahipsiniz. Talepleriniz için <a href="mailto:kvkk@vedat-ecommerce.local" className="text-orange-600 hover:underline">kvkk@vedat-ecommerce.local</a> adresine başvurabilirsiniz.</p>
        </section>

        <section>
          <h2 className="text-xl font-semibold text-gray-900 mb-3">6. Çerezler</h2>
          <p>Platformumuz oturum yönetimi ve analitik amaçlı çerezler kullanmaktadır. Çerez tercihlerinizi tarayıcı ayarlarınızdan yönetebilirsiniz.</p>
        </section>
      </div>
    </div>
  )
}
