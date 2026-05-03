import { IncidentAnalysisResponse } from '../../../../types/aiCopilot';
import SeverityBanner from './SeverityBanner';
import EvidenceTable from './EvidenceTable';
import TracePanel from './TracePanel';
import OutboxEventsTable from './OutboxEventsTable';
import RabbitMqStatusPanel from './RabbitMqStatusPanel';
import LogsAccordion from './LogsAccordion';
import { Cpu, ShieldCheck, Wrench, ArrowRightCircle, ListChecks } from 'lucide-react';

interface Props {
  result: IncidentAnalysisResponse;
}

export default function AnalysisResultPanel({ result }: Props) {
  if (!result) return null;

  return (
    <div className="space-y-6 animate-in fade-in slide-in-from-bottom-4 duration-500">
      
      {/* Üst Bilgi / Severity */}
      <SeverityBanner severity={result.severity} summary={result.summary} />

      {/* Root Cause & Affected Services */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 bg-white dark:bg-gray-800 rounded-xl border border-gray-200 dark:border-gray-700 p-5 shadow-sm">
          <h3 className="flex items-center gap-2 text-lg font-semibold text-gray-900 dark:text-white mb-3">
            <Cpu className="w-5 h-5 text-indigo-500" />
            Kök Neden (Root Cause) Analizi
          </h3>
          <p className="text-gray-700 dark:text-gray-300 leading-relaxed">
            {result.rootCause}
          </p>
          
          {result.matchedRules && result.matchedRules.length > 0 && (
            <div className="mt-4 pt-4 border-t border-gray-100 dark:border-gray-700 flex items-center gap-2 text-sm text-gray-500">
              <span className="font-semibold">Eşleşen Kural:</span>
              <span className="bg-indigo-50 dark:bg-indigo-900/30 text-indigo-600 dark:text-indigo-400 px-2 py-0.5 rounded font-mono">
                {result.matchedRules.join(', ')}
              </span>
              <span className="ml-auto text-xs opacity-70">
                Çözümleme Süresi: {result.analysisTimeMs}ms
              </span>
            </div>
          )}
        </div>

        <div className="bg-white dark:bg-gray-800 rounded-xl border border-gray-200 dark:border-gray-700 p-5 shadow-sm">
          <h3 className="flex items-center gap-2 font-semibold text-gray-900 dark:text-white mb-4">
            <ShieldCheck className="w-5 h-5 text-teal-500" />
            Etkilenen Servisler
          </h3>
          <div className="flex flex-wrap gap-2">
            {result.affectedServices.map(service => (
              <span key={service} className="px-3 py-1 bg-gray-100 dark:bg-gray-700 text-gray-700 dark:text-gray-300 rounded-full text-sm font-medium border border-gray-200 dark:border-gray-600">
                {service}
              </span>
            ))}
            {result.affectedServices.length === 0 && (
              <span className="text-gray-500 text-sm italic">Belirlenemedi</span>
            )}
          </div>
        </div>
      </div>

      {/* Aksiyon Planı */}
      <div className="bg-gradient-to-br from-indigo-50 to-blue-50 dark:from-indigo-900/10 dark:to-blue-900/10 rounded-xl border border-indigo-100 dark:border-indigo-800/30 p-5">
        <h3 className="flex items-center gap-2 text-lg font-semibold text-indigo-900 dark:text-indigo-300 mb-4">
          <ListChecks className="w-5 h-5" />
          Önerilen Aksiyon Planı
        </h3>
        <ul className="space-y-3">
          {result.recommendedActions.map((action, idx) => (
            <li key={idx} className="flex items-start gap-3 text-indigo-800 dark:text-indigo-200/80">
              <ArrowRightCircle className="w-5 h-5 text-indigo-400 shrink-0 mt-0.5" />
              <span className="leading-relaxed">{action}</span>
            </li>
          ))}
        </ul>

        {result.safeFixesAvailable && result.safeFixesAvailable.length > 0 && (
          <div className="mt-6 pt-5 border-t border-indigo-200/50 dark:border-indigo-800/50">
            <h4 className="flex items-center gap-2 text-sm font-semibold text-indigo-900 dark:text-indigo-300 mb-3 uppercase tracking-wider">
              <Wrench className="w-4 h-4" /> Güvenli Çözümler (Safe Fixes)
            </h4>
            <div className="flex flex-wrap gap-3">
              {result.safeFixesAvailable.map((fix, idx) => (
                <button
                  key={idx}
                  disabled={!fix.available}
                  className={`px-4 py-2 rounded-lg font-medium text-sm transition-all shadow-sm flex items-center gap-2
                    ${fix.available 
                      ? 'bg-indigo-600 hover:bg-indigo-700 text-white shadow-indigo-200 dark:shadow-none' 
                      : 'bg-gray-200 dark:bg-gray-700 text-gray-500 cursor-not-allowed'
                    }`}
                  title={fix.description}
                >
                  <Wrench className="w-4 h-4" />
                  {fix.name}
                  {fix.requiresAdminApproval && <span className="ml-1 text-[10px] bg-black/20 px-1.5 py-0.5 rounded">ONAY</span>}
                </button>
              ))}
            </div>
            <p className="mt-2 text-xs text-indigo-600/70 dark:text-indigo-400/50">
              * Butonlar prototip aşamasındadır, işlem uygulamak için backend servisine entegre edilmelidir.
            </p>
          </div>
        )}
      </div>

      {/* Veri Panelleri */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {result.traceInfo && <TracePanel trace={result.traceInfo} />}
        {result.rabbitmqInfo && <RabbitMqStatusPanel rabbitmq={result.rabbitmqInfo} />}
      </div>

      <OutboxEventsTable events={result.outboxEvents} />
      
      <EvidenceTable evidence={result.evidence} />

      <LogsAccordion logs={result.relatedLogs} />

    </div>
  );
}
