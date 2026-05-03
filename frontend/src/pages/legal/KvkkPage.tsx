export default function KvkkPage() {
  return (
    <div className="max-w-4xl mx-auto px-4 py-12">
      <h1 className="text-3xl font-bold text-gray-900 mb-2">KVKK Aydınlatma Metni</h1>
      <p className="text-gray-500 mb-8">Son güncelleme: Ocak 2026</p>

      <div className="prose prose-gray max-w-none space-y-6 text-gray-700">
        <section>
          <h2 className="text-xl font-semibold text-gray-900 mb-3">Veri Sorumlusu</h2>
          <p>Vedat E-Ticaret A.Ş. ("Şirket"), 6698 sayılı Kişisel Verilerin Korunması Kanunu ("KVKK") kapsamında veri sorumlusu sıfatıyla hareket etmektedir.</p>
        </section>

        <section>
          <h2 className="text-xl font-semibold text-gray-900 mb-3">İşlenen Kişisel Veriler</h2>
          <ul className="list-disc pl-5 space-y-1">
            <li><strong>Kimlik:</strong> Ad, soyad, T.C. kimlik numarası (ödeme doğrulaması)</li>
            <li><strong>İletişim:</strong> E-posta, telefon numarası, adres</li>
            <li><strong>Finansal:</strong> Banka/kart bilgileri (şifreli), fatura bilgileri</li>
            <li><strong>İşlem:</strong> Sipariş geçmişi, iade talepleri</li>
            <li><strong>Teknik:</strong> IP adresi, çerez verileri, oturum bilgileri</li>
          </ul>
        </section>

        <section>
          <h2 className="text-xl font-semibold text-gray-900 mb-3">İşleme Amaçları ve Hukuki Dayanaklar</h2>
          <ul className="list-disc pl-5 space-y-1">
            <li>Sözleşmenin ifası: Sipariş ve teslimat yönetimi</li>
            <li>Yasal yükümlülük: Vergi ve muhasebe kayıtları</li>
            <li>Meşru menfaat: Dolandırıcılık önleme, güvenlik</li>
            <li>Açık rıza: E-posta pazarlama iletişimleri</li>
          </ul>
        </section>

        <section>
          <h2 className="text-xl font-semibold text-gray-900 mb-3">Haklarınız (KVKK Md. 11)</h2>
          <ul className="list-disc pl-5 space-y-1">
            <li>Kişisel verilerinizin işlenip işlenmediğini öğrenme</li>
            <li>İşlenen veriler hakkında bilgi talep etme</li>
            <li>Verilerin işlenme amacını öğrenme</li>
            <li>Yurt içi veya yurt dışı aktarım bilgisi alma</li>
            <li>Eksik veya yanlış verilerin düzeltilmesini isteme</li>
            <li>Silme veya yok edilme talep etme</li>
            <li>Otomatik sistemler aracılığıyla analiz edilmeye itiraz etme</li>
            <li>Zarara uğramanız durumunda tazminat talep etme</li>
          </ul>
        </section>

        <section>
          <h2 className="text-xl font-semibold text-gray-900 mb-3">Başvuru Yöntemi</h2>
          <p>Haklarınızı kullanmak için <a href="mailto:kvkk@vedat-ecommerce.local" className="text-orange-600 hover:underline">kvkk@vedat-ecommerce.local</a> adresine kimliğinizi doğrular bilgilerle yazılı başvuruda bulunabilirsiniz. Başvurunuz en geç 30 gün içinde yanıtlanacaktır.</p>
        </section>
      </div>
    </div>
  )
}
