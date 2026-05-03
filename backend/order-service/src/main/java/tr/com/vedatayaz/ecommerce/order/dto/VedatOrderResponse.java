package tr.com.vedatayaz.ecommerce.order.dto;

import tr.com.vedatayaz.ecommerce.order.entity.VedatOrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record VedatOrderResponse(
        Long id,
        String orderNumber,
        VedatOrderStatus status,
        String couponCode,
        BigDecimal subtotal,
        BigDecimal discountAmount,
        BigDecimal shippingFee,
        BigDecimal totalAmount,
        String shippingFullName,
        String shippingPhone,
        String shippingAddressLine,
        String shippingCity,
        String shippingDistrict,
        List<VedatOrderItemResponse> items,
        String cancelledReason,
        Instant createdAt
) {}
