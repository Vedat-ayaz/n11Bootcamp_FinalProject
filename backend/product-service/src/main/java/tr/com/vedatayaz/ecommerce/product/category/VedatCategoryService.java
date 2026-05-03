package tr.com.vedatayaz.ecommerce.product.category;

import tr.com.vedatayaz.ecommerce.product.category.dto.VedatCategoryRequest;
import tr.com.vedatayaz.ecommerce.product.category.dto.VedatCategoryResponse;

import java.util.List;

public interface VedatCategoryService {

    List<VedatCategoryResponse> rootKategorileriListele();

    VedatCategoryResponse detayGetir(Long id);

    VedatCategoryResponse olustur(VedatCategoryRequest request);

    VedatCategoryResponse guncelle(Long id, VedatCategoryRequest request);

    void sil(Long id);
}
