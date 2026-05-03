import { TraceInfo } from '../../../../types/aiCopilot';
import { Activity, Clock, AlertTriangle } from 'lucide-react';

interface Props {
  trace: TraceInfo;
}

export default function TracePanel({ trace }: Props) {
  if (!trace) return null;

  return (
    <div className="bg-white dark:bg-gray-800 rounded-xl border border-gray-200 dark:border-gray-700 p-4">
      <div className="flex items-center gap-2 mb-4 text-purple-600 dark:text-purple-400">
        <Activity className="w-5 h-5" />
        <h3 className="font-semibold text-gray-900 dark:text-white">Jaeger Trace Özeti</h3>
      </div>
      
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
        <div className="bg-gray-50 dark:bg-gray-900/50 p-3 rounded-lg border border-gray-100 dark:border-gray-700/50">
          <div className="text-xs text-gray-500 mb-1">Toplam Süre</div>
          <div className="font-mono font-medium text-gray-900 dark:text-white flex items-center gap-1">
            <Clock className="w-3 h-3 text-gray-400" />
            {trace.totalDurationMs} ms
          </div>
        </div>
        <div className="bg-gray-50 dark:bg-gray-900/50 p-3 rounded-lg border border-gray-100 dark:border-gray-700/50">
          <div className="text-xs text-gray-500 mb-1">En Yavaş Servis</div>
          <div className="font-medium text-gray-900 dark:text-white truncate">
            {trace.slowestService}
          </div>
        </div>
        <div className="bg-gray-50 dark:bg-gray-900/50 p-3 rounded-lg border border-gray-100 dark:border-gray-700/50">
          <div className="text-xs text-gray-500 mb-1">En Yavaş Span</div>
          <div className="font-mono font-medium text-orange-600 dark:text-orange-400">
            {trace.slowestSpanMs} ms
          </div>
        </div>
        <div className="bg-gray-50 dark:bg-gray-900/50 p-3 rounded-lg border border-gray-100 dark:border-gray-700/50">
          <div className="text-xs text-gray-500 mb-1">Hata Durumu</div>
          <div className="font-medium flex items-center gap-1">
            {trace.hasError ? (
              <span className="text-red-600 dark:text-red-400 flex items-center gap-1">
                <AlertTriangle className="w-3 h-3" /> Hata Var
              </span>
            ) : (
              <span className="text-green-600 dark:text-green-400">Sorun Yok</span>
            )}
          </div>
        </div>
      </div>

      {trace.hasError && trace.errorMessage && (
        <div className="mb-4 p-3 bg-red-50 dark:bg-red-900/20 border border-red-100 dark:border-red-900/30 rounded-lg">
          <div className="text-xs font-semibold text-red-800 dark:text-red-300 mb-1">
            {trace.errorService} Servisinde Hata:
          </div>
          <div className="text-sm font-mono text-red-600 dark:text-red-400 break-all">
            {trace.errorMessage}
          </div>
        </div>
      )}

      {trace.spans && trace.spans.length > 0 && (
        <div>
          <div className="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-2">Span Detayları</div>
          <div className="space-y-2">
            {trace.spans.map((span, idx) => (
              <div key={idx} className="flex items-center justify-between text-sm p-2 rounded hover:bg-gray-50 dark:hover:bg-gray-700/30">
                <div className="flex items-center gap-2 overflow-hidden">
                  <span className={`w-2 h-2 rounded-full ${span.error ? 'bg-red-500' : 'bg-green-500'}`}></span>
                  <span className="font-medium text-gray-700 dark:text-gray-300">{span.service}</span>
                  <span className="text-gray-400 truncate">{span.operation}</span>
                </div>
                <div className="font-mono text-xs text-gray-500 w-16 text-right">
                  {span.durationMs}ms
                </div>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
