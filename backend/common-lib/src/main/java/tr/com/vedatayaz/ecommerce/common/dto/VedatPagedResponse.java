package tr.com.vedatayaz.ecommerce.common.dto;

import java.util.List;

public record VedatPagedResponse<T>(
        List<T> content,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages,
        boolean last
) {
}
