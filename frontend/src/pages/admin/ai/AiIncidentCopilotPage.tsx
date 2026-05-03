import { useState, useEffect } from 'react';
import { Bot, Search, AlertCircle, RefreshCw } from 'lucide-react';
import { aiCopilotApi } from '../../../api/aiCopilot';
import type { IncidentAnalysisRequest, IncidentAnalysisResponse, IncidentType, HealthSnapshot } from '../../../types/aiCopilot';
import AnalysisResultPanel from './components/AnalysisResultPanel';

const INCIDENT_TYPES: { value: IncidentType; label: string }[] = [
  { value: 'PAYMENT_NOT_CONFIRMED', label: 'Ödeme Alındı ama Sipariş Onaylanmadı' },
  { value: 'ORDER_STUCK', label: 'Sipariş Askıda Kaldı (Stuck)' },
  { value: 'STOCK_RESERVATION_PROBLEM', label: 'Stok Rezervasyon Hatası' },
  { value: 'NOTIFICATION_NOT_SENT', label: 'Bildirim Gönderilemedi' },
  { value: 'RABBITMQ_EVENT_FAILED', label: 'RabbitMQ Event İşlenemedi' },
  { value: 'SLOW_CHECKOUT', label: 'Checkout Aşırı Yavaş (Latency)' },
];

export default function AiIncidentCopilotPage() {
  const [request, setRequest] = useState<IncidentAnalysisRequest>({
    incidentType: 'PAYMENT_NOT_CONFIRMED',
    timeRange: '1h'
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [result, setResult] = useState<IncidentAnalysisResponse | null>(null);

  const handleAnalyze = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!request.orderId && !request.correlationId && !request.paymentId) {
      setError('En az bir ID girmelisiniz (Order ID, Payment ID veya Correlation ID)');
      return;
    }
    
    setLoading(true);
    setError(null);
    setResult(null);
    
    try {
      const data = await aiCopilotApi.analyzeIncident(request);
      setResult(data);
    } catch (err: any) {
      console.error(err);
      setError(err.response?.data?.message || 'Analiz sırasında bir hata oluştu. Lütfen ai-copilot-service\'in çalıştığından emin olun.');
    } finally {
      setLoading(false);
    }
  };

  const [health, setHealth] = useState<HealthSnapshot | null>(null);

  useEffect(() => {
    aiCopilotApi.getHealthSnapshot()
      .then(setHealth)
      .catch(err => console.error("Health snapshot fetch failed", err));
  }, []);

  const handleAutoScan = async () => {
    setLoading(true);
    setError(null);
    setResult(null);
    try {
      // Otomatik tarama için varsayılan bir analiz isteği gönderiyoruz
      // Örn: Son 1 saatteki sistem geneli hataları tarar
      const data = await aiCopilotApi.analyzeIncident({
        incidentType: 'RABBITMQ_EVENT_FAILED', // Veya genel bir AUTO_SCAN tipi
        timeRange: '1h',
        correlationId: 'AUTO-SCAN' // Backend'e oto tarama olduğunu belirtmek için
      });
      setResult(data);
    } catch (err: any) {
      console.error(err);
      setError(err.response?.data?.message || 'Otomatik tarama sırasında bir hata oluştu.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-7xl mx-auto py-8 px-4 sm:px-6 lg:px-8">
      {/* Header */}
      <div className="mb-8 flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <div className="flex items-center gap-3 mb-2">
            <div className="p-2 bg-indigo-100 dark:bg-indigo-900/50 rounded-lg">
              <Bot className="w-8 h-8 text-indigo-600 dark:text-indigo-400" />
            </div>
            <h1 className="text-3xl font-bold text-gray-900 dark:text-white tracking-tight">
              AI Incident Copilot
            </h1>
          </div>
          <p className="text-gray-500 dark:text-gray-400 text-lg max-w-3xl">
            Mikroservis mimarisindeki hataları, logları, traceleri ve kuyrukları analiz ederek yapay zeka destekli otomatik kök neden (root cause) teşhisi sağlar.
          </p>
        </div>
        
        {/* Health Snapshot Widget */}
        {health && (
          <div className="bg-white dark:bg-gray-800 rounded-xl p-4 shadow-sm border border-gray-100 dark:border-gray-700 flex gap-4 items-center">
            <div className="flex-1">
              <p className="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-1">Sistem Sağlığı</p>
              <div className="flex gap-1.5">
                {health.services.map(s => (
                  <div 
                    key={s.name}
                    title={`${s.name}: ${s.status}`}
                    className={`w-3 h-8 rounded-sm ${s.status === 'UP' ? 'bg-emerald-500' : s.status === 'DOWN' ? 'bg-red-500' : 'bg-amber-500'}`}
                  />
                ))}
              </div>
            </div>
            <button 
              onClick={handleAutoScan}
              disabled={loading}
              className="bg-indigo-50 text-indigo-600 hover:bg-indigo-100 px-4 py-2 rounded-lg text-sm font-medium transition-colors"
            >
              Otomatik Tara
            </button>
          </div>
        )}
      </div>

      {/* Ana Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-8">
        
        {/* Sol Panel - Arama Formu */}
        <div className="lg:col-span-4 space-y-6">
          <div className="bg-white dark:bg-gray-800 rounded-2xl shadow-sm border border-gray-200 dark:border-gray-700 p-6 relative overflow-hidden">
            {/* Dekoratif Arka Plan */}
            <div className="absolute top-0 right-0 -mr-8 -mt-8 w-32 h-32 bg-indigo-50 dark:bg-indigo-900/20 rounded-full blur-2xl opacity-50 pointer-events-none"></div>
            
            <h2 className="text-lg font-semibold text-gray-900 dark:text-white mb-5 flex items-center gap-2">
              <Search className="w-5 h-5 text-gray-400" />
              Manuel Vaka İnceleme
            </h2>

            <form onSubmit={handleAnalyze} className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
                  Vaka Tipi (Incident Type)
                </label>
                <select
                  value={request.incidentType}
                  onChange={e => setRequest({ ...request, incidentType: e.target.value as IncidentType })}
                  className="w-full bg-gray-50 dark:bg-gray-900 border border-gray-300 dark:border-gray-600 rounded-lg px-4 py-2.5 text-sm focus:ring-2 focus:ring-indigo-500 focus:border-indigo-500"
                >
                  {INCIDENT_TYPES.map(type => (
                    <option key={type.value} value={type.value}>{type.label}</option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
                  Sipariş ID (Order ID)
                </label>
                <input
                  type="text"
                  placeholder="Örn: 10042"
                  value={request.orderId || ''}
                  onChange={e => setRequest({ ...request, orderId: e.target.value })}
                  className="w-full bg-gray-50 dark:bg-gray-900 border border-gray-300 dark:border-gray-600 rounded-lg px-4 py-2.5 text-sm focus:ring-2 focus:ring-indigo-500"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
                  Ödeme ID (Payment ID) <span className="text-xs text-gray-400 font-normal">(Opsiyonel)</span>
                </label>
                <input
                  type="text"
                  value={request.paymentId || ''}
                  onChange={e => setRequest({ ...request, paymentId: e.target.value })}
                  className="w-full bg-gray-50 dark:bg-gray-900 border border-gray-300 dark:border-gray-600 rounded-lg px-4 py-2.5 text-sm focus:ring-2 focus:ring-indigo-500"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
                  Correlation ID <span className="text-xs text-gray-400 font-normal">(Opsiyonel)</span>
                </label>
                <input
                  type="text"
                  placeholder="X-Correlation-ID"
                  value={request.correlationId || ''}
                  onChange={e => setRequest({ ...request, correlationId: e.target.value })}
                  className="w-full bg-gray-50 dark:bg-gray-900 border border-gray-300 dark:border-gray-600 rounded-lg px-4 py-2.5 text-sm focus:ring-2 focus:ring-indigo-500"
                />
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
                  Tarama Aralığı (Lookback)
                </label>
                <select
                  value={request.timeRange}
                  onChange={e => setRequest({ ...request, timeRange: e.target.value })}
                  className="w-full bg-gray-50 dark:bg-gray-900 border border-gray-300 dark:border-gray-600 rounded-lg px-4 py-2.5 text-sm focus:ring-2 focus:ring-indigo-500"
                >
                  <option value="15m">Son 15 Dakika</option>
                  <option value="1h">Son 1 Saat</option>
                  <option value="3h">Son 3 Saat</option>
                  <option value="24h">Son 24 Saat</option>
                </select>
              </div>

              <div className="pt-2">
                <button
                  type="submit"
                  disabled={loading}
                  className="w-full flex items-center justify-center gap-2 bg-indigo-600 hover:bg-indigo-700 text-white font-medium py-3 px-4 rounded-xl transition-all disabled:opacity-70 disabled:cursor-not-allowed shadow-md shadow-indigo-200 dark:shadow-none"
                >
                  {loading ? (
                    <>
                      <RefreshCw className="w-5 h-5 animate-spin" />
                      Yapay Zeka Analiz Ediyor...
                    </>
                  ) : (
                    <>
                      <Bot className="w-5 h-5" />
                      Manuel Analizi Başlat
                    </>
                  )}
                </button>
              </div>
            </form>
          </div>

          {/* Bilgi Kutusu */}
          <div className="bg-blue-50 dark:bg-blue-900/20 border border-blue-200 dark:border-blue-800/30 rounded-xl p-4 text-sm text-blue-800 dark:text-blue-300">
            <h4 className="font-semibold flex items-center gap-2 mb-2">
              <AlertCircle className="w-4 h-4" /> Nasıl Çalışır?
            </h4>
            <p className="leading-relaxed opacity-90">
              Copilot, arka planda <b>Loki (Loglar)</b>, <b>Jaeger (Traceler)</b>, <b>RabbitMQ Management</b> ve <b>Mikroservis Diagnostic Endpoint'lerine</b> paralel istek atarak korelasyon kurar ve bilinen hata paternlerini tespit eder.
            </p>
          </div>
        </div>

        {/* Sağ Panel - Analiz Sonucu */}
        <div className="lg:col-span-8">
          {error && (
            <div className="bg-red-50 dark:bg-red-900/20 text-red-600 dark:text-red-400 p-4 rounded-xl border border-red-200 dark:border-red-800/30 mb-6 flex items-start gap-3 animate-in fade-in">
              <AlertCircle className="w-5 h-5 shrink-0 mt-0.5" />
              <p>{error}</p>
            </div>
          )}

          {!result && !loading && !error && (
            <div className="h-full min-h-[400px] flex flex-col items-center justify-center text-gray-400 dark:text-gray-500 border-2 border-dashed border-gray-200 dark:border-gray-700 rounded-2xl bg-gray-50/50 dark:bg-gray-800/30 p-8 text-center">
              <Bot className="w-16 h-16 mb-4 opacity-50" />
              <h3 className="text-xl font-medium text-gray-900 dark:text-white mb-2">Sistem Analizi Bekleniyor</h3>
              <p className="max-w-md">Sol taraftaki formu doldurarak bir Order ID veya Correlation ID verin, sistemdeki tüm hata izlerini saniyeler içinde sizin için araştırayım.</p>
            </div>
          )}

          {loading && (
            <div className="h-full min-h-[400px] flex flex-col items-center justify-center border-2 border-dashed border-indigo-200 dark:border-indigo-800/50 rounded-2xl bg-indigo-50/30 dark:bg-indigo-900/10 p-8 text-center animate-pulse">
              <div className="relative">
                <div className="absolute inset-0 bg-indigo-500 rounded-full blur animate-ping opacity-20"></div>
                <Bot className="w-16 h-16 mb-4 text-indigo-500 relative z-10 animate-bounce" />
              </div>
              <h3 className="text-xl font-medium text-indigo-900 dark:text-indigo-200 mb-2">Diagnostic Verileri Toplanıyor...</h3>
              <p className="max-w-md text-indigo-700/70 dark:text-indigo-300/70 text-sm">
                Loki logları, Jaeger trace'leri, RabbitMQ outbox eventleri ve servis healt durumları taranıyor. Lütfen bekleyin.
              </p>
            </div>
          )}

          {result && !loading && (
            <AnalysisResultPanel result={result} />
          )}
        </div>

      </div>
    </div>
  );
}
