package tr.com.vedatayaz.ecommerce.auth.role;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VedatRoleRepository extends JpaRepository<VedatRole, Long> {

    Optional<VedatRole> findByName(VedatRoleName name);
}
