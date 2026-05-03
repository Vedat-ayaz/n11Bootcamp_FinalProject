package tr.com.vedatayaz.ecommerce.user.seller;

import org.springframework.data.jpa.repository.JpaRepository;
import tr.com.vedatayaz.ecommerce.common.enums.SellerStatus;

import java.util.List;
import java.util.Optional;

public interface VedatSellerProfileRepository extends JpaRepository<VedatSellerProfile, Long> {

    Optional<VedatSellerProfile> findByUserId(Long userId);

    Optional<VedatSellerProfile> findByStoreSlug(String storeSlug);

    boolean existsByUserId(Long userId);

    boolean existsByTaxNumber(String taxNumber);

    List<VedatSellerProfile> findAllByStatus(SellerStatus status);
}
