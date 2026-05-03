package tr.com.vedatayaz.ecommerce.copilot.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.copilot.collector.VedatServiceHealthCollector;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentAnalysisResult;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentContext.ServiceHealthSnapshot;
import tr.com.vedatayaz.ecommerce.copilot.dto.VedatIncidentRequest;
import tr.com.vedatayaz.ecommerce.copilot.service.VedatIncidentAnalysisService;

import java.security.Principal;

/**
 * Vedat: AI Incident Copilot — sadece ROLE_ADMIN erişebilir.
 * Read-only analizler üretir, sistem üzerinde hiçbir değişiklik yapmaz.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/ai")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class VedatAiIncidentController {

    private final VedatIncidentAnalysisService analysisService;
    private final VedatServiceHealthCollector  healthCollector;

    /**
     * Ana incident analiz endpoint'i.
     * POST /api/v1/admin/ai/incident-analysis
     */
    @PostMapping("/incident-analysis")
    public ResponseEntity<VedatIncidentAnalysisResult> analyze(
            @Valid @RequestBody VedatIncidentRequest request,
            Principal principal,
            HttpServletRequest httpRequest) {

        String adminEmail = principal != null ? principal.getName() : "unknown";
        String ipAddress  = extractIp(httpRequest);

        var result = analysisService.analyze(request, adminEmail, ipAddress);
        return ResponseEntity.ok(result);
    }

    /**
     * Tüm servislerin anlık health snapshot'ı.
     * GET /api/v1/admin/ai/health-snapshot
     */
    @GetMapping("/health-snapshot")
    public ResponseEntity<ServiceHealthSnapshot> healthSnapshot() {
        return ResponseEntity.ok(healthCollector.collect());
    }

    private String extractIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
