package tr.com.vedatayaz.ecommerce.product.category;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VedatCategoryRepository extends JpaRepository<VedatCategory, Long> {

    Optional<VedatCategory> findBySlug(String slug);

    boolean existsBySlug(String slug);

    List<VedatCategory> findByParentIsNullAndActiveTrue();

    List<VedatCategory> findByParentIdAndActiveTrue(Long parentId);
}
