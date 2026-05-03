import { Severity } from '../../../../types/aiCopilot';
import { AlertCircle, AlertTriangle, Info, ShieldAlert } from 'lucide-react';

interface Props {
  severity: Severity;
  summary: string;
}

export default function SeverityBanner({ severity, summary }: Props) {
  const configMap: Record<string, any> = {
    CRITICAL: {
      colors: 'bg-red-50 text-red-900 border-red-200 dark:bg-red-900/20 dark:text-red-200 dark:border-red-800/30',
      icon: <ShieldAlert className="w-6 h-6 text-red-600 dark:text-red-400" />,
      badge: 'bg-red-100 text-red-800 dark:bg-red-900/50 dark:text-red-300',
      label: 'KRİTİK',
      animation: 'animate-pulse',
    },
    HIGH: {
      colors: 'bg-orange-50 text-orange-900 border-orange-200 dark:bg-orange-900/20 dark:text-orange-200 dark:border-orange-800/30',
      icon: <AlertTriangle className="w-6 h-6 text-orange-600 dark:text-orange-400" />,
      badge: 'bg-orange-100 text-orange-800 dark:bg-orange-900/50 dark:text-orange-300',
      label: 'YÜKSEK',
      animation: '',
    },
    MEDIUM: {
      colors: 'bg-yellow-50 text-yellow-900 border-yellow-200 dark:bg-yellow-900/20 dark:text-yellow-200 dark:border-yellow-800/30',
      icon: <AlertCircle className="w-6 h-6 text-yellow-600 dark:text-yellow-400" />,
      badge: 'bg-yellow-100 text-yellow-800 dark:bg-yellow-900/50 dark:text-yellow-300',
      label: 'ORTA',
      animation: '',
    },
    LOW: {
      colors: 'bg-blue-50 text-blue-900 border-blue-200 dark:bg-blue-900/20 dark:text-blue-200 dark:border-blue-800/30',
      icon: <Info className="w-6 h-6 text-blue-600 dark:text-blue-400" />,
      badge: 'bg-blue-100 text-blue-800 dark:bg-blue-900/50 dark:text-blue-300',
      label: 'DÜŞÜK',
      animation: '',
    },
    INFO: {
      colors: 'bg-gray-50 text-gray-900 border-gray-200 dark:bg-gray-800/50 dark:text-gray-200 dark:border-gray-700',
      icon: <Info className="w-6 h-6 text-gray-500 dark:text-gray-400" />,
      badge: 'bg-gray-200 text-gray-800 dark:bg-gray-700 dark:text-gray-300',
      label: 'BİLGİ',
      animation: '',
    },
  };
  const config = configMap[severity] || configMap.INFO;

  return (
    <div className={`p-4 rounded-xl border ${config.colors} flex items-start gap-4 transition-all duration-300`}>
      <div className={`mt-1 ${config.animation}`}>
        {config.icon}
      </div>
      <div className="flex-1">
        <div className="flex items-center gap-3 mb-2">
          <span className={`px-2.5 py-0.5 rounded-full text-xs font-bold tracking-wider ${config.badge}`}>
            {config.label}
          </span>
          <h3 className="font-semibold text-lg">Yapay Zeka Teşhisi</h3>
        </div>
        <p className="text-sm leading-relaxed opacity-90">{summary}</p>
      </div>
    </div>
  );
}
