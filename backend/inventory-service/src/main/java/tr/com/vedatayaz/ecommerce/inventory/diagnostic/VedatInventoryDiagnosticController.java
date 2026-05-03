package tr.com.vedatayaz.ecommerce.inventory.diagnostic;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Vedat: AI Copilot için inventory internal diagnostic endpoint.
 * Sadece X-Internal-Service: ai-copilot header ile erişilebilir.
 */
@Slf4j
@RestController
@RequestMapping("/internal/diagnostic")
@RequiredArgsConstructor
public class VedatInventoryDiagnosticController {

    private final VedatInventoryDiagnosticService diagnosticService;

    @org.springframework.beans.factory.annotation.Value("${vedat.internal.secret:vedat-internal-secret-dev}")
    private String internalSecret;

    private void validateSecret(String secret) {
        if (!internalSecret.equals(secret)) {
            throw new org.springframework.security.access.AccessDeniedException("Invalid internal secret");
        }
    }

    @GetMapping("/reservations")
    public ResponseEntity<?> getInventoryDiagnostic(
            @RequestHeader("X-Internal-Secret") String secret,
            @RequestParam String orderId) {
        validateSecret(secret);
        log.debug("Vedat: AI Copilot inventory diagnostic isteği orderId={}", orderId);
        Map<String, Object> result = diagnosticService.getInventoryDiagnostic(orderId);
        if (result == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/outbox")
    public ResponseEntity<?> getOutboxDiagnostic(
            @RequestHeader("X-Internal-Secret") String secret,
            @RequestParam String correlationId) {
        validateSecret(secret);
        log.debug("Vedat: AI Copilot inventory outbox diagnostic correlationId={}", correlationId);
        return ResponseEntity.ok(diagnosticService.getOutboxDiagnostic(correlationId));
    }
}
