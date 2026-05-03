package tr.com.vedatayaz.ecommerce.product.product;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.event.VedatEventEnvelope;
import tr.com.vedatayaz.ecommerce.common.event.VedatEventTypes;
import tr.com.vedatayaz.ecommerce.common.event.payload.StockReservationPayload;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;
import tr.com.vedatayaz.ecommerce.common.exception.VedatNotFoundException;
import tr.com.vedatayaz.ecommerce.common.messaging.VedatRabbitTopology;
import tr.com.vedatayaz.ecommerce.product.config.VedatRedisCacheConfig;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatStockReservationRequest;

import java.util.List;

/**
 * Vedat: stok rezervasyon servisi.
 * Critical: pessimistic lock (findByIdForUpdate) ile yaris durumlari engelleniyor.
 * Tum operasyonlar transactional ve atomik.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VedatStockServiceImpl implements VedatStockService {

    private static final int KRITIK_STOK_ESIGI = 5;

    private final VedatProductRepository productRepository;
    private final RabbitTemplate rabbitTemplate;

    @Override
    @CacheEvict(value = VedatRedisCacheConfig.CACHE_PRODUCT_DETAIL, allEntries = true)
    @Transactional
    public void rezervasyonAl(VedatStockReservationRequest request) {
        // Vedat: deadlock'tan kacinmak icin productId'ye gore sirali kilitleme.
        List<VedatStockReservationRequest.Kalem> sirali = request.kalemler().stream()
                .sorted((a, b) -> Long.compare(a.productId(), b.productId()))
                .toList();

        for (var kalem : sirali) {
            VedatProduct urun = productRepository.findByIdForUpdate(kalem.productId())
                    .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.PRODUCT_NOT_FOUND,
                            "Urun bulunamadi: id=" + kalem.productId()));

            if (!urun.isActive()) {
                throw new VedatBusinessException(VedatErrorCode.PRODUCT_NOT_ACTIVE,
                        "Urun satisa kapali: id=" + urun.getId());
            }

            if (!urun.stokYeterliMi(kalem.quantity())) {
                throw new VedatBusinessException(VedatErrorCode.INSUFFICIENT_STOCK,
                        "Stok yetersiz: urun=%d, istenen=%d, mevcut=%d"
                                .formatted(urun.getId(), kalem.quantity(), urun.satilabilirStok()));
            }

            urun.setReservedStock(urun.getReservedStock() + kalem.quantity());
            productRepository.save(urun);

            // Vedat: kritik stok esigine inilirse Slack bildirimi icin event yayinla.
            if (urun.satilabilirStok() <= KRITIK_STOK_ESIGI) {
                lowStockEventiYayinla(urun);
            }
        }
        log.info("Vedat: rezervasyon alindi - orderId={}, kalemSayisi={}",
                request.orderId(), request.kalemler().size());
    }

    @Override
    @CacheEvict(value = VedatRedisCacheConfig.CACHE_PRODUCT_DETAIL, allEntries = true)
    @Transactional
    public void rezervasyonuSatisaCevir(VedatStockReservationRequest request) {
        for (var kalem : request.kalemler()) {
            VedatProduct urun = productRepository.findByIdForUpdate(kalem.productId())
                    .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.PRODUCT_NOT_FOUND, "Urun yok"));
            urun.setReservedStock(Math.max(0, urun.getReservedStock() - kalem.quantity()));
            urun.setStockQuantity(Math.max(0, urun.getStockQuantity() - kalem.quantity()));
            productRepository.save(urun);
        }
        log.info("Vedat: rezervasyon satisa cevrildi - orderId={}", request.orderId());
    }

    @Override
    @CacheEvict(value = VedatRedisCacheConfig.CACHE_PRODUCT_DETAIL, allEntries = true)
    @Transactional
    public void rezervasyonuSerbestBirak(VedatStockReservationRequest request) {
        for (var kalem : request.kalemler()) {
            VedatProduct urun = productRepository.findByIdForUpdate(kalem.productId())
                    .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.PRODUCT_NOT_FOUND, "Urun yok"));
            urun.setReservedStock(Math.max(0, urun.getReservedStock() - kalem.quantity()));
            productRepository.save(urun);
        }
        log.info("Vedat: rezervasyon serbest birakildi - orderId={}", request.orderId());
    }

    @Override
    @CacheEvict(value = VedatRedisCacheConfig.CACHE_PRODUCT_DETAIL, key = "#productId")
    @Transactional
    public void manuelStokGuncelle(Long productId, int yeniMiktar, String aciklama) {
        if (yeniMiktar < 0) {
            throw new VedatBusinessException(VedatErrorCode.VALIDATION_ERROR, "Stok negatif olamaz");
        }
        VedatProduct urun = productRepository.findByIdForUpdate(productId)
                .orElseThrow(() -> new VedatNotFoundException(VedatErrorCode.PRODUCT_NOT_FOUND, "Urun yok"));
        int onceki = urun.getStockQuantity();
        urun.setStockQuantity(yeniMiktar);
        productRepository.save(urun);
        log.info("Vedat: manuel stok guncelleme - productId={}, {} -> {} (sebep: {})",
                productId, onceki, yeniMiktar, aciklama);
    }

    private void lowStockEventiYayinla(VedatProduct urun) {
        var payload = new StockReservationPayload(
                null,
                List.of(new StockReservationPayload.StockLine(urun.getId(), urun.satilabilirStok()))
        );
        var envelope = VedatEventEnvelope.of(VedatEventTypes.LOW_STOCK, MDC.get("correlationId"), payload);
        rabbitTemplate.convertAndSend(
                VedatRabbitTopology.EXCHANGE_EVENTS,
                VedatRabbitTopology.RK_STOCK_LOW,
                envelope
        );
        log.warn("Vedat: LOW_STOCK event yayinlandi - urun={}, kalan={}",
                urun.getId(), urun.satilabilirStok());
    }
}
