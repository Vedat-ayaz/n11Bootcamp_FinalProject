package tr.com.vedatayaz.ecommerce.copilot.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentContext.*;

import java.util.List;

/**
 * Vedat: Mevcut servislerdeki internal diagnostic endpointlere çağrı yapar.
 * Tüm çağrılar X-Internal-Service header ile güvence altında.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VedatInternalDiagnosticClient {

    private final RestTemplate internalRestTemplate;

    // Internal service URLs (service-name based, Eureka resolves)
    private static final String ORDER_URL     = "http://order-service/internal/diagnostic";
    private static final String PAYMENT_URL   = "http://payment-service/internal/diagnostic";
    private static final String INVENTORY_URL = "http://inventory-service/internal/diagnostic";

    public OrderDiagnostic getOrderDiagnostic(String orderId) {
        if (orderId == null || orderId.isBlank()) return null;
        try {
            return internalRestTemplate.getForObject(
                    ORDER_URL + "/orders/{orderId}", OrderDiagnostic.class, orderId);
        } catch (HttpClientErrorException.NotFound e) {
            log.info("Vedat: Order bulunamadı: {}", orderId);
            return null;
        }
    }

    public PaymentDiagnostic getPaymentDiagnostic(String paymentId, String orderId) {
        try {
            if (paymentId != null && !paymentId.isBlank()) {
                return internalRestTemplate.getForObject(
                        PAYMENT_URL + "/payments/{id}", PaymentDiagnostic.class, paymentId);
            } else if (orderId != null && !orderId.isBlank()) {
                return internalRestTemplate.getForObject(
                        PAYMENT_URL + "/payments/by-order/{orderId}", PaymentDiagnostic.class, orderId);
            }
        } catch (Exception e) {
            log.warn("Vedat: Payment diagnostic alınamadı: {}", e.getMessage());
        }
        return null;
    }

    public InventoryDiagnostic getInventoryDiagnostic(String orderId) {
        if (orderId == null || orderId.isBlank()) return null;
        try {
            return internalRestTemplate.getForObject(
                    INVENTORY_URL + "/reservations?orderId={orderId}",
                    InventoryDiagnostic.class, orderId);
        } catch (Exception e) {
            log.warn("Vedat: Inventory diagnostic alınamadı: {}", e.getMessage());
            return null;
        }
    }

    public OutboxDiagnostic getOrderOutbox(String correlationId) {
        if (correlationId == null || correlationId.isBlank()) return null;
        try {
            return internalRestTemplate.getForObject(
                    ORDER_URL + "/outbox?correlationId={id}",
                    OutboxDiagnostic.class, correlationId);
        } catch (Exception e) {
            log.warn("Vedat: Order outbox alınamadı: {}", e.getMessage());
            return null;
        }
    }

    public OutboxDiagnostic getPaymentOutbox(String correlationId) {
        if (correlationId == null || correlationId.isBlank()) return null;
        try {
            return internalRestTemplate.getForObject(
                    PAYMENT_URL + "/outbox?correlationId={id}",
                    OutboxDiagnostic.class, correlationId);
        } catch (Exception e) {
            log.warn("Vedat: Payment outbox alınamadı: {}", e.getMessage());
            return null;
        }
    }

    public OutboxDiagnostic getInventoryOutbox(String correlationId) {
        if (correlationId == null || correlationId.isBlank()) return null;
        try {
            return internalRestTemplate.getForObject(
                    INVENTORY_URL + "/outbox?correlationId={id}",
                    OutboxDiagnostic.class, correlationId);
        } catch (Exception e) {
            log.warn("Vedat: Inventory outbox alınamadı: {}", e.getMessage());
            return null;
        }
    }
}
