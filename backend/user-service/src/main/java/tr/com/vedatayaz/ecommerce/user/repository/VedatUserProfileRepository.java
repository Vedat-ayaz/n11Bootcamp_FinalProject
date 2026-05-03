package tr.com.vedatayaz.ecommerce.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tr.com.vedatayaz.ecommerce.user.entity.VedatUserProfile;

import java.util.Optional;

public interface VedatUserProfileRepository extends JpaRepository<VedatUserProfile, Long> {
    Optional<VedatUserProfile> findByUserId(Long userId);
    Optional<VedatUserProfile> findByEmail(String email);
    boolean existsByUserId(Long userId);
}
