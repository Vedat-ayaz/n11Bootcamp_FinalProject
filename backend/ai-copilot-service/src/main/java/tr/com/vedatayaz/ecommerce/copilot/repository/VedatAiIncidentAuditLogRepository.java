package tr.com.vedatayaz.ecommerce.copilot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tr.com.vedatayaz.ecommerce.copilot.entity.VedatAiIncidentAuditLog;

import java.util.List;

public interface VedatAiIncidentAuditLogRepository extends JpaRepository<VedatAiIncidentAuditLog, Long> {
    List<VedatAiIncidentAuditLog> findTop20ByOrderByCreatedAtDesc();
    List<VedatAiIncidentAuditLog> findByRequestedByOrderByCreatedAtDesc(String requestedBy);
    List<VedatAiIncidentAuditLog> findByOrderIdOrderByCreatedAtDesc(String orderId);
}
