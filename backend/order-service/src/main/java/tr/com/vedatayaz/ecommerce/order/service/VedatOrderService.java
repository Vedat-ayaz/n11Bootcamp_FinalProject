package tr.com.vedatayaz.ecommerce.order.service;

import org.springframework.data.domain.Pageable;
import tr.com.vedatayaz.ecommerce.common.dto.VedatPagedResponse;
import tr.com.vedatayaz.ecommerce.order.dto.VedatCreateOrderRequest;
import tr.com.vedatayaz.ecommerce.order.dto.VedatOrderResponse;

public interface VedatOrderService {

    VedatOrderResponse siparisOlustur(Long userId, String userEmail, VedatCreateOrderRequest request);

    VedatPagedResponse<VedatOrderResponse> siparislerim(Long userId, Pageable pageable);

    VedatOrderResponse siparisDetay(Long orderId, Long userId);

    VedatOrderResponse siparisBul(String orderNumber);

    void odemeOnaylandi(String orderNumber);

    void odemeBasarisiz(String orderNumber, String neden);

    void siparisIptal(Long orderId, Long userId, String neden);

    VedatPagedResponse<VedatOrderResponse> tumSiparisler(String status, Pageable pageable);

    void adminDurumGuncelle(Long orderId, String yeniDurum, String neden, String changedBy);
}
