package tr.com.vedatayaz.ecommerce.auth.token;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VedatPasswordResetTokenRepository extends JpaRepository<VedatPasswordResetToken, Long> {

    Optional<VedatPasswordResetToken> findByToken(String token);
}
