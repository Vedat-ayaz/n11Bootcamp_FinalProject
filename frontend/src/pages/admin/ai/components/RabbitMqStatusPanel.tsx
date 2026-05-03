import { RabbitMqInfo } from '../../../../types/aiCopilot';
import { Server, MessageSquare, AlertOctagon } from 'lucide-react';

interface Props {
  rabbitmq: RabbitMqInfo;
}

export default function RabbitMqStatusPanel({ rabbitmq }: Props) {
  if (!rabbitmq) return null;

  return (
    <div className="bg-white dark:bg-gray-800 rounded-xl border border-gray-200 dark:border-gray-700 p-4">
      <div className="flex items-center justify-between mb-4">
        <div className="flex items-center gap-2 text-red-600 dark:text-red-400">
          <Server className="w-5 h-5" />
          <h3 className="font-semibold text-gray-900 dark:text-white">RabbitMQ Durumu</h3>
        </div>
        <div className="flex items-center gap-2">
          <span className={`flex w-3 h-3 rounded-full ${rabbitmq.brokerReachable ? 'bg-green-500' : 'bg-red-500'}`}></span>
          <span className="text-sm font-medium text-gray-600 dark:text-gray-300">
            {rabbitmq.brokerReachable ? 'Broker Aktif' : 'Erişilemiyor'}
          </span>
        </div>
      </div>

      {!rabbitmq.brokerReachable && (
        <div className="p-3 mb-4 bg-red-50 dark:bg-red-900/20 text-red-700 dark:text-red-300 rounded border border-red-200 dark:border-red-800/30 text-sm flex items-start gap-2">
          <AlertOctagon className="w-5 h-5 shrink-0" />
          <span>RabbitMQ Management API'ye bağlanılamadı. Message broker down olabilir.</span>
        </div>
      )}

      {rabbitmq.queues && rabbitmq.queues.length > 0 && (
        <div className="mb-4">
          <h4 className="text-xs font-semibold text-gray-500 uppercase tracking-wider mb-2">Kritik Kuyruklar</h4>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
            {rabbitmq.queues.slice(0, 4).map((q, i) => (
              <div key={i} className="flex justify-between items-center p-2 rounded bg-gray-50 dark:bg-gray-900/50 border border-gray-100 dark:border-gray-800">
                <span className="text-sm font-medium text-gray-700 dark:text-gray-300 truncate pr-2" title={q.name}>
                  {q.name}
                </span>
                <div className="flex gap-3 text-xs">
                  <span className="flex items-center gap-1 text-gray-500" title="Mesaj Sayısı">
                    <MessageSquare className="w-3 h-3" /> {q.messageCount}
                  </span>
                  <span className={`px-1.5 py-0.5 rounded ${q.consumerCount > 0 ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'}`} title="Consumer Sayısı">
                    {q.consumerCount} C
                  </span>
                </div>
              </div>
            ))}
          </div>
        </div>
      )}

      {rabbitmq.dlqEntries && rabbitmq.dlqEntries.length > 0 && (
        <div>
          <h4 className="text-xs font-semibold text-red-500 uppercase tracking-wider mb-2 flex items-center gap-1">
            <AlertOctagon className="w-3 h-3" /> Dead Letter Queue (DLQ) Buluntuları
          </h4>
          <div className="space-y-2">
            {rabbitmq.dlqEntries.map((dlq, i) => (
              <div key={i} className="text-xs p-2 bg-red-50 dark:bg-red-900/10 border border-red-100 dark:border-red-900/30 rounded text-red-700 dark:text-red-400">
                <span className="font-semibold">{dlq.queue}</span> kuyruğunda işlenemeyen mesaj var.
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
