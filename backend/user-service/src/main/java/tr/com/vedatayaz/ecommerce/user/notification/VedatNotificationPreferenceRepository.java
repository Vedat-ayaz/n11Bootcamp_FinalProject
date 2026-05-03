package tr.com.vedatayaz.ecommerce.user.notification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VedatNotificationPreferenceRepository
        extends JpaRepository<VedatNotificationPreference, Long> {

    Optional<VedatNotificationPreference> findByUserId(Long userId);
}
