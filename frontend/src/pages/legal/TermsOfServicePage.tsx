export default function TermsOfServicePage() {
  return (
    <div className="max-w-4xl mx-auto px-4 py-12">
      <h1 className="text-3xl font-bold text-gray-900 mb-2">Kullanım Koşulları</h1>
      <p className="text-gray-500 mb-8">Son güncelleme: Ocak 2026</p>

      <div className="prose prose-gray max-w-none space-y-6 text-gray-700">
        <section>
          <h2 className="text-xl font-semibold text-gray-900 mb-3">1. Hizmet Kapsamı</h2>
          <p>Vedat E-Ticaret platformu, alıcı ve satıcıları bir araya getiren çevrimiçi bir pazar yeri hizmetidir. Platformu kullanarak işbu kullanım koşullarını kabul etmiş sayılırsınız.</p>
        </section>

        <section>
          <h2 className="text-xl font-semibold text-gray-900 mb-3">2. Üyelik ve Hesap</h2>
          <ul className="list-disc pl-5 space-y-1">
            <li>18 yaşını doldurmuş olmak zorunludur.</li>
            <li>Hesap bilgilerinizin gizliliğinden siz sorumlusunuz.</li>
            <li>Tek bir kişiye ait birden fazla hesap açılamaz.</li>
            <li>Sahte veya yanıltıcı bilgi vermek hesabınızın kapatılmasına yol açar.</li>
          </ul>
        </section>

        <section>
          <h2 className="text-xl font-semibold text-gray-900 mb-3">3. Satın Alma Süreci</h2>
          <p>Sipariş onayı e-posta ile bildirilir. Ödeme onayının ardından satıcı ürünü kargoya verir. Teslimat süresi satıcıya göre değişmekle birlikte ortalama 2-5 iş günüdür.</p>
        </section>

        <section>
          <h2 className="text-xl font-semibold text-gray-900 mb-3">4. İptal ve İade</h2>
          <p>Teslimattan itibaren 14 gün içinde iade talebinde bulunabilirsiniz. İade koşulları için <a href="/returns" className="text-orange-600 hover:underline">İade & Değişim</a> sayfamızı inceleyiniz.</p>
        </section>

        <section>
          <h2 className="text-xl font-semibold text-gray-900 mb-3">5. Satıcı Yükümlülükleri</h2>
          <p>Satıcılar ürün bilgilerinin doğruluğundan ve zamanında kargo yapılmasından sorumludur. Yasadışı, telif hakkı ihlali içeren veya sağlığa zararlı ürünlerin satışı yasaktır.</p>
        </section>

        <section>
          <h2 className="text-xl font-semibold text-gray-900 mb-3">6. Sorumluluk Sınırlaması</h2>
          <p>Platform, satıcı ve alıcı arasındaki anlaşmazlıklarda arabuluculuk hizmeti sunmakla birlikte nihai sorumluluğu üstlenmemektedir.</p>
        </section>
      </div>
    </div>
  )
}
