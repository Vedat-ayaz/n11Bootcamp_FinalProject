package tr.com.vedatayaz.ecommerce.auth.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VedatUserRepository extends JpaRepository<VedatUser, Long> {

    Optional<VedatUser> findByEmail(String email);

    boolean existsByEmail(String email);
}
