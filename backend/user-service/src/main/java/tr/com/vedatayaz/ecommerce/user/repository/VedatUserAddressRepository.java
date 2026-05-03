package tr.com.vedatayaz.ecommerce.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tr.com.vedatayaz.ecommerce.user.entity.VedatUserAddress;

import java.util.List;
import java.util.Optional;

public interface VedatUserAddressRepository extends JpaRepository<VedatUserAddress, Long> {

    List<VedatUserAddress> findByUserIdOrderByIsDefaultDescCreatedAtDesc(Long userId);

    Optional<VedatUserAddress> findByIdAndUserId(Long id, Long userId);

    Optional<VedatUserAddress> findByUserIdAndIsDefaultTrue(Long userId);

    @Modifying
    @Query("UPDATE VedatUserAddress a SET a.isDefault = false WHERE a.userId = :userId")
    void varsayilaniKaldir(@Param("userId") Long userId);

    /** Vedat: BOLA kontrolü – bu adres bu kullaniciya mi ait? */
    boolean existsByIdAndUserId(Long id, Long userId);
}
