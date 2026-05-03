package tr.com.vedatayaz.ecommerce.payment.diagnostic;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Vedat: AI Copilot için payment internal diagnostic endpoint.
 * Sadece X-Internal-Service: ai-copilot header ile erişilebilir.
 */
@Slf4j
@RestController
@RequestMapping("/internal/diagnostic")
@RequiredArgsConstructor
public class VedatPaymentDiagnosticController {

    private final VedatPaymentDiagnosticService diagnosticService;

    @org.springframework.beans.factory.annotation.Value("${vedat.internal.secret:vedat-internal-secret-dev}")
    private String internalSecret;

    private void validateSecret(String secret) {
        if (!internalSecret.equals(secret)) {
            throw new org.springframework.security.access.AccessDeniedException("Invalid internal secret");
        }
    }

    @GetMapping("/payments/{paymentId}")
    public ResponseEntity<?> getPaymentDiagnostic(
            @RequestHeader("X-Internal-Secret") String secret,
            @PathVariable String paymentId) {
        validateSecret(secret);
        log.debug("Vedat: AI Copilot payment diagnostic isteği paymentId={}", paymentId);
        Map<String, Object> result = diagnosticService.getPaymentDiagnostic(paymentId);
        if (result == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/payments/by-order/{orderId}")
    public ResponseEntity<?> getPaymentDiagnosticByOrder(
            @RequestHeader("X-Internal-Secret") String secret,
            @PathVariable String orderId) {
        validateSecret(secret);
        log.debug("Vedat: AI Copilot payment diagnostic isteği orderId={}", orderId);
        Map<String, Object> result = diagnosticService.getPaymentDiagnosticByOrder(orderId);
        if (result == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/outbox")
    public ResponseEntity<?> getOutboxDiagnostic(
            @RequestHeader("X-Internal-Secret") String secret,
            @RequestParam String correlationId) {
        validateSecret(secret);
        log.debug("Vedat: AI Copilot payment outbox diagnostic correlationId={}", correlationId);
        return ResponseEntity.ok(diagnosticService.getOutboxDiagnostic(correlationId));
    }
}
