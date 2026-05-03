import { Evidence } from '../../../../types/aiCopilot';
import { Database, FileText, Activity, Layers, Terminal } from 'lucide-react';

interface Props {
  evidence: Evidence[];
}

export default function EvidenceTable({ evidence }: Props) {
  if (!evidence || evidence.length === 0) return null;

  const getIcon = (type: string) => {
    switch (type.toUpperCase()) {
      case 'LOG': return <FileText className="w-4 h-4 text-blue-500" />;
      case 'TRACE': return <Activity className="w-4 h-4 text-purple-500" />;
      case 'OUTBOX': return <Database className="w-4 h-4 text-orange-500" />;
      case 'RABBITMQ': return <Layers className="w-4 h-4 text-red-500" />;
      default: return <Terminal className="w-4 h-4 text-gray-500" />;
    }
  };

  return (
    <div className="bg-white dark:bg-gray-800 rounded-xl border border-gray-200 dark:border-gray-700 overflow-hidden">
      <div className="px-4 py-3 border-b border-gray-200 dark:border-gray-700 bg-gray-50/50 dark:bg-gray-900/50">
        <h3 className="font-semibold text-gray-900 dark:text-white">Tespit Edilen Kanıtlar</h3>
      </div>
      <div className="overflow-x-auto">
        <table className="w-full text-sm text-left">
          <thead className="text-xs text-gray-500 dark:text-gray-400 bg-gray-50 dark:bg-gray-900/30 uppercase">
            <tr>
              <th className="px-4 py-3 font-medium">Kaynak Servis</th>
              <th className="px-4 py-3 font-medium w-32">Veri Tipi</th>
              <th className="px-4 py-3 font-medium">Bulgu / Mesaj</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-gray-200 dark:divide-gray-700">
            {evidence.map((item, idx) => (
              <tr key={idx} className="hover:bg-gray-50 dark:hover:bg-gray-750/50 transition-colors">
                <td className="px-4 py-3 font-medium text-gray-900 dark:text-gray-200">
                  {item.source}
                </td>
                <td className="px-4 py-3">
                  <div className="flex items-center gap-2">
                    {getIcon(item.type)}
                    <span className="text-xs font-semibold bg-gray-100 dark:bg-gray-800 px-2 py-0.5 rounded text-gray-600 dark:text-gray-300">
                      {item.type}
                    </span>
                  </div>
                </td>
                <td className="px-4 py-3 text-gray-600 dark:text-gray-300 font-mono text-xs">
                  {item.message}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
