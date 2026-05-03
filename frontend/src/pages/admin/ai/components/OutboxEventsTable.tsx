import { OutboxEntry } from '../../../../types/aiCopilot';
import { Database, AlertCircle, CheckCircle, Clock, XCircle } from 'lucide-react';

interface Props {
  events: OutboxEntry[];
}

export default function OutboxEventsTable({ events }: Props) {
  if (!events || events.length === 0) return null;

  const getStatusIcon = (status: string) => {
    switch (status) {
      case 'PENDING': return <Clock className="w-4 h-4 text-blue-500" />;
      case 'PUBLISHED': return <CheckCircle className="w-4 h-4 text-green-500" />;
      case 'FAILED': return <AlertCircle className="w-4 h-4 text-orange-500" />;
      case 'DEAD': return <XCircle className="w-4 h-4 text-red-500" />;
      default: return <Database className="w-4 h-4 text-gray-500" />;
    }
  };

  const getStatusStyle = (status: string) => {
    switch (status) {
      case 'PENDING': return 'bg-blue-100 text-blue-800 dark:bg-blue-900/30 dark:text-blue-300';
      case 'PUBLISHED': return 'bg-green-100 text-green-800 dark:bg-green-900/30 dark:text-green-300';
      case 'FAILED': return 'bg-orange-100 text-orange-800 dark:bg-orange-900/30 dark:text-orange-300';
      case 'DEAD': return 'bg-red-100 text-red-800 dark:bg-red-900/30 dark:text-red-300';
      default: return 'bg-gray-100 text-gray-800 dark:bg-gray-800 dark:text-gray-300';
    }
  };

  return (
    <div className="bg-white dark:bg-gray-800 rounded-xl border border-gray-200 dark:border-gray-700 overflow-hidden">
      <div className="px-4 py-3 border-b border-gray-200 dark:border-gray-700 bg-gray-50/50 dark:bg-gray-900/50 flex items-center gap-2">
        <Database className="w-5 h-5 text-gray-500" />
        <h3 className="font-semibold text-gray-900 dark:text-white">İlgili Outbox Kayıtları</h3>
      </div>
      <div className="overflow-x-auto">
        <table className="w-full text-sm text-left">
          <thead className="text-xs text-gray-500 dark:text-gray-400 bg-gray-50 dark:bg-gray-900/30 uppercase">
            <tr>
              <th className="px-4 py-3 font-medium">Event Type</th>
              <th className="px-4 py-3 font-medium">Aggregate ID</th>
              <th className="px-4 py-3 font-medium">Durum</th>
              <th className="px-4 py-3 font-medium text-center">Deneme</th>
              <th className="px-4 py-3 font-medium">Hata Mesajı</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-gray-200 dark:divide-gray-700">
            {events.map((event, idx) => (
              <tr key={idx} className="hover:bg-gray-50 dark:hover:bg-gray-750/50 transition-colors">
                <td className="px-4 py-3 font-medium text-gray-900 dark:text-gray-200 whitespace-nowrap">
                  {event.eventType}
                </td>
                <td className="px-4 py-3 text-gray-500 font-mono text-xs whitespace-nowrap">
                  {event.aggregateId}
                </td>
                <td className="px-4 py-3">
                  <div className="flex items-center gap-1.5">
                    {getStatusIcon(event.status)}
                    <span className={`px-2 py-0.5 rounded text-xs font-semibold ${getStatusStyle(event.status)}`}>
                      {event.status}
                    </span>
                  </div>
                </td>
                <td className="px-4 py-3 text-center">
                  <span className={`${event.retryCount >= event.maxRetries ? 'text-red-500 font-bold' : 'text-gray-600 dark:text-gray-400'}`}>
                    {event.retryCount} / {event.maxRetries}
                  </span>
                </td>
                <td className="px-4 py-3 text-xs text-red-500 max-w-xs truncate" title={event.errorMessage}>
                  {event.errorMessage || '-'}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
