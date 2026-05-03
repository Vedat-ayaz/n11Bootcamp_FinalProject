package tr.com.vedatayaz.ecommerce.product.category.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.product.category.VedatCategoryService;
import tr.com.vedatayaz.ecommerce.product.category.dto.VedatCategoryResponse;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Categories (Public)", description = "Vedat: kategori listeleme")
public class VedatCategoryController {

    private final VedatCategoryService categoryService;

    @GetMapping
    @Operation(summary = "Root kategorileri (alt kategorilerle birlikte)")
    public VedatApiResponse<List<VedatCategoryResponse>> tumKategoriler() {
        return VedatApiResponse.ok(categoryService.rootKategorileriListele());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Kategori detay")
    public VedatApiResponse<VedatCategoryResponse> detay(@PathVariable Long id) {
        return VedatApiResponse.ok(categoryService.detayGetir(id));
    }
}
