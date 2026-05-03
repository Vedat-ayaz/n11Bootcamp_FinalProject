export type IncidentType =
  | 'PAYMENT_NOT_CONFIRMED'
  | 'ORDER_STUCK'
  | 'STOCK_RESERVATION_PROBLEM'
  | 'NOTIFICATION_NOT_SENT'
  | 'RABBITMQ_EVENT_FAILED'
  | 'SLOW_CHECKOUT';

export type Severity = 'CRITICAL' | 'HIGH' | 'MEDIUM' | 'LOW' | 'INFO';

export interface IncidentAnalysisRequest {
  incidentType: IncidentType;
  orderId?: string;
  paymentId?: string;
  correlationId?: string;
  serviceName?: string;
  timeRange?: string; // e.g., '15m', '1h', '24h'
}

export interface Evidence {
  source: string;
  type: string;
  message: string;
}

export interface SafeFix {
  name: string;
  description: string;
  requiresAdminApproval: boolean;
  available: boolean;
}

export interface LogEntry {
  serviceName: string;
  level: string;
  timestamp: string;
  message: string;
  traceId?: string;
}

export interface SpanEntry {
  service: string;
  operation: string;
  durationMs: number;
  error: boolean;
  errorMessage?: string;
}

export interface TraceInfo {
  traceId: string;
  totalDurationMs: number;
  slowestService: string;
  slowestSpanMs: number;
  hasError: boolean;
  errorService?: string;
  errorMessage?: string;
  spans: SpanEntry[];
}

export interface OutboxEntry {
  id: number;
  eventType: string;
  status: string;
  retryCount: number;
  maxRetries: number;
  errorMessage?: string;
  aggregateId: string;
  aggregateType: string;
  createdAt: string;
  publishedAt?: string;
}

export interface QueueInfo {
  name: string;
  messageCount: number;
  consumerCount: number;
  state: string;
}

export interface DlqEntry {
  queue: string;
  routingKey: string;
  correlationId?: string;
  eventType?: string;
  deadLettered?: string;
}

export interface RabbitMqInfo {
  brokerReachable: boolean;
  queues: QueueInfo[];
  dlqEntries: DlqEntry[];
}

export interface ServiceStatus {
  name: string;
  status: string;
  details?: string;
}

export interface HealthSnapshot {
  services: ServiceStatus[];
}

export interface IncidentAnalysisResponse {
  requestId: string;
  severity: Severity;
  summary: string;
  rootCause: string;
  evidence: Evidence[];
  affectedServices: string[];
  recommendedActions: string[];
  safeFixesAvailable: SafeFix[];
  matchedRules: string[];
  analyzedAt: string;
  analysisTimeMs: number;
  relatedLogs: LogEntry[];
  traceInfo?: TraceInfo;
  outboxEvents: OutboxEntry[];
  rabbitmqInfo?: RabbitMqInfo;
  healthSnapshot?: HealthSnapshot;
}
