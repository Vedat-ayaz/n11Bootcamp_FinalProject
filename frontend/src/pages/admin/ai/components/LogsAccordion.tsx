import { LogEntry } from '../../../../types/aiCopilot';
import { ChevronDown, ChevronRight, Terminal } from 'lucide-react';
import { useState } from 'react';

interface Props {
  logs: LogEntry[];
}

export default function LogsAccordion({ logs }: Props) {
  const [isOpen, setIsOpen] = useState(false);

  if (!logs || logs.length === 0) return null;

  const getLevelColor = (level: string) => {
    switch (level) {
      case 'ERROR': return 'text-red-400';
      case 'WARN': return 'text-yellow-400';
      case 'DEBUG': return 'text-gray-400';
      default: return 'text-blue-400';
    }
  };

  return (
    <div className="bg-gray-900 rounded-xl overflow-hidden border border-gray-800">
      <button 
        onClick={() => setIsOpen(!isOpen)}
        className="w-full flex items-center justify-between px-4 py-3 bg-gray-800 hover:bg-gray-750 transition-colors text-white"
      >
        <div className="flex items-center gap-3">
          <Terminal className="w-5 h-5 text-gray-400" />
          <span className="font-medium">İlgili Sistem Logları ({logs.length})</span>
        </div>
        {isOpen ? <ChevronDown className="w-5 h-5 text-gray-400" /> : <ChevronRight className="w-5 h-5 text-gray-400" />}
      </button>
      
      {isOpen && (
        <div className="p-4 overflow-x-auto max-h-96 overflow-y-auto custom-scrollbar">
          <table className="w-full text-xs font-mono text-left whitespace-nowrap">
            <tbody>
              {logs.map((log, idx) => (
                <tr key={idx} className="hover:bg-gray-800/50">
                  <td className="py-1 pr-4 text-gray-500">
                    {new Date(log.timestamp).toLocaleTimeString()}
                  </td>
                  <td className="py-1 pr-4">
                    <span className={`font-bold ${getLevelColor(log.level)}`}>{log.level}</span>
                  </td>
                  <td className="py-1 pr-4 text-purple-400">
                    [{log.serviceName}]
                  </td>
                  <td className="py-1 text-gray-300 whitespace-normal break-all">
                    {log.message}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
