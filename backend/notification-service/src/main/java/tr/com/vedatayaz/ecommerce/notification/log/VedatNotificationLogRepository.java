package tr.com.vedatayaz.ecommerce.notification.log;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import tr.com.vedatayaz.ecommerce.common.enums.NotificationLogStatus;

import java.time.Instant;
import java.util.List;

public interface VedatNotificationLogRepository extends JpaRepository<VedatNotificationLog, Long> {

    Page<VedatNotificationLog> findAllByUserId(Long userId, Pageable pageable);

    List<VedatNotificationLog> findAllByStatusAndCreatedAtBefore(
            NotificationLogStatus status, Instant before);

    long countByStatusAndCreatedAtAfter(NotificationLogStatus status, Instant after);
}
