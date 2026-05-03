package tr.com.vedatayaz.ecommerce.copilot.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "ai_incident_audit_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VedatAiIncidentAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_id", nullable = false, unique = true)
    private UUID requestId;

    @Column(name = "requested_by", nullable = false)
    private String requestedBy;

    @Column(name = "incident_type", nullable = false)
    private String incidentType;

    @Column(name = "order_id")
    private String orderId;

    @Column(name = "payment_id")
    private String paymentId;

    @Column(name = "correlation_id")
    private String correlationId;

    @Column(name = "service_name")
    private String serviceName;

    @Column(name = "time_range")
    private String timeRange;

    @Column(name = "severity_result")
    private String severityResult;

    @Column(name = "root_cause", columnDefinition = "TEXT")
    private String rootCause;

    @Column(name = "duration_ms")
    private Integer durationMs;

    @Column(name = "matched_rules")
    private String matchedRules;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private Instant createdAt = Instant.now();
}
