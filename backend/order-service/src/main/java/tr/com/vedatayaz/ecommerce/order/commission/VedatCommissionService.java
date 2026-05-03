package tr.com.vedatayaz.ecommerce.order.commission;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.common.enums.CommissionStatus;

import java.math.BigDecimal;
import java.util.List;

/**
 * Vedat: Komisyon hesaplama ve yönetim servisi.
 *
 * Sipariş ödendiğinde her satıcı kalemi için komisyon oluşturulur.
 * İade/iptal durumunda ilgili komisyon CANCELLED yapılır.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VedatCommissionService {

    /** Varsayılan komisyon oranı — satıcı profilinde override edilebilir */
    private static final BigDecimal DEFAULT_COMMISSION_RATE = BigDecimal.valueOf(10.00);

    private final VedatCommissionRepository commissionRepository;

    /**
     * Sipariş onaylandığında satıcı komisyonlarını oluştur.
     */
    @Transactional
    public void komisyonlariOlustur(Long orderId, List<CommissionItemDto> items) {
        for (CommissionItemDto item : items) {
            if (item.sellerId() == null) continue; // Platform ürünü → komisyon yok

            BigDecimal rate = item.commissionRate() != null
                    ? item.commissionRate()
                    : DEFAULT_COMMISSION_RATE;

            VedatSellerCommission commission = VedatSellerCommission.hesapla(
                    orderId, item.orderItemId(), item.sellerId(),
                    item.productId(), item.itemTotal(), rate);

            commissionRepository.save(commission);
            log.info("Vedat: Komisyon oluşturuldu — orderId={}, sellerId={}, tutar={}, kazanc={}",
                    orderId, item.sellerId(),
                    commission.getCommissionAmount(), commission.getSellerEarning());
        }
    }

    /**
     * Ödeme onaylandığında tüm komisyonları CONFIRMED yap.
     */
    @Transactional
    public void komisyonlariOnayla(Long orderId) {
        List<VedatSellerCommission> list = commissionRepository.findAllByOrderId(orderId);
        list.forEach(c -> {
            c.onayla();
            commissionRepository.save(c);
        });
        log.info("Vedat: {} komisyon CONFIRMED — orderId={}", list.size(), orderId);
    }

    /**
     * İade/iptal durumunda komisyonları iptal et.
     */
    @Transactional
    public void komisyonlariIptalEt(Long orderId) {
        List<VedatSellerCommission> list = commissionRepository.findAllByOrderId(orderId);
        list.stream()
                .filter(c -> c.getStatus() != CommissionStatus.PAID)
                .forEach(c -> {
                    c.iptalEt();
                    commissionRepository.save(c);
                });
        log.info("Vedat: Komisyonlar CANCELLED — orderId={}", orderId);
    }

    /**
     * Satıcı kazanç özeti.
     */
    @Transactional(readOnly = true)
    public SellerEarningsSummary kazancOzeti(Long sellerId) {
        BigDecimal paid    = commissionRepository.toplamOdenenKazanc(sellerId, CommissionStatus.PAID);
        
        List<CommissionStatus> pendingStatuses = List.of(
                CommissionStatus.CONFIRMED
                // , CommissionStatus.READY_TO_PAY // Not: Eğer enum içinde bu değer de tanımlıysa başındaki yorumu kaldırın
        );
        BigDecimal pending = commissionRepository.bekleyenKazanc(sellerId, pendingStatuses);
        
        BigDecimal safePaid = paid != null ? paid : BigDecimal.ZERO;
        BigDecimal safePending = pending != null ? pending : BigDecimal.ZERO;
        
        return new SellerEarningsSummary(sellerId, safePaid, safePending, safePaid.add(safePending));
    }

    // ── DTO'lar ───────────────────────────────────────────────────────

    public record CommissionItemDto(
            Long orderItemId,
            Long sellerId,
            Long productId,
            BigDecimal itemTotal,
            BigDecimal commissionRate
    ) {}

    public record SellerEarningsSummary(
            Long sellerId,
            BigDecimal totalPaid,
            BigDecimal pendingEarnings,
            BigDecimal totalEarnings
    ) {}
}
