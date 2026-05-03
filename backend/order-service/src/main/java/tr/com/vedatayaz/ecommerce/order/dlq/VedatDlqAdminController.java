package tr.com.vedatayaz.ecommerce.order.dlq;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;

import java.util.List;
import java.util.Map;

/**
 * Vedat: DLQ (Dead Letter Queue) yönetim REST API.
 * Sadece ROLE_ADMIN erişebilir.
 *
 * GET  /api/admin/dlq/count           → DLQ mesaj sayısı
 * GET  /api/admin/dlq/messages        → İlk N mesajı listele (peek)
 * POST /api/admin/dlq/requeue         → Belirli routing key ile yeniden gönder
 * DELETE /api/admin/dlq               → Tüm DLQ'yu temizle (dikkatli!)
 */
@RestController
@RequestMapping("/api/admin/dlq")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class VedatDlqAdminController {

    private final VedatDlqAdminService dlqAdminService;

    /** DLQ'daki toplam mesaj sayısı. */
    @GetMapping("/count")
    public ResponseEntity<VedatApiResponse<Map<String, Long>>> dlqSayisi() {
        long count = dlqAdminService.dlqMesajSayisi();
        return ResponseEntity.ok(VedatApiResponse.basarili(Map.of("messageCount", count)));
    }

    /**
     * DLQ'daki mesajları listele (peek — kuyruğa geri koyar).
     * @param count Maksimum kaç mesaj gösterilsin (varsayılan 10, max 100)
     */
    @GetMapping("/messages")
    public ResponseEntity<VedatApiResponse<List<VedatDlqMessage>>> dlqMesajlari(
            @RequestParam(defaultValue = "10") int count) {
        int guvenliCount = Math.min(count, 100);
        List<VedatDlqMessage> mesajlar = dlqAdminService.dlqMesajlariniGetir(guvenliCount);
        return ResponseEntity.ok(VedatApiResponse.basarili(mesajlar));
    }

    /**
     * DLQ'dan bir mesajı alıp orijinal exchange'e yeniden gönder.
     * @param routingKey Mesajın gönderileceği routing key (event type)
     */
    @PostMapping("/requeue")
    public ResponseEntity<VedatApiResponse<String>> yenidenGonder(
            @RequestParam String routingKey) {
        boolean basarili = dlqAdminService.mesajiYenidenGonder(routingKey);
        if (basarili) {
            return ResponseEntity.ok(VedatApiResponse.basarili("Mesaj yeniden gönderildi: " + routingKey));
        }
        return ResponseEntity.ok(VedatApiResponse.basarili("DLQ boş veya mesaj gönderilemedi"));
    }

    /**
     * DLQ'yu tamamen temizle.
     * DİKKAT: Tüm mesajlar kalıcı olarak silinir, geri alınamaz!
     */
    @DeleteMapping
    public ResponseEntity<VedatApiResponse<String>> dlqTemizle() {
        boolean basarili = dlqAdminService.dlqTemizle();
        String mesaj = basarili ? "DLQ temizlendi" : "DLQ temizleme başarısız";
        return ResponseEntity.ok(VedatApiResponse.basarili(mesaj));
    }
}
