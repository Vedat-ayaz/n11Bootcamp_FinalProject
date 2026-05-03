package tr.com.vedatayaz.ecommerce.product.product;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;
import tr.com.vedatayaz.ecommerce.product.product.dto.VedatStockReservationRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VedatStockServiceImplTest {

    @Mock VedatProductRepository productRepository;
    @Mock RabbitTemplate rabbitTemplate;

    @InjectMocks VedatStockServiceImpl stockService;

    @Test
    @DisplayName("Yetersiz stokta VedatBusinessException firlatilir, hicbir kayit guncellenmez")
    void rezervasyon_stokYetersiz_hataFirlatir() {
        var urun = VedatProduct.builder()
                .id(1L).name("X").price(BigDecimal.TEN)
                .stockQuantity(2).reservedStock(0).active(true).deleted(false)
                .build();
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(urun));

        var req = new VedatStockReservationRequest(99L,
                List.of(new VedatStockReservationRequest.Kalem(1L, 5)));

        assertThatThrownBy(() -> stockService.rezervasyonAl(req))
                .isInstanceOf(VedatBusinessException.class)
                .hasMessageContaining("Stok yetersiz");
    }

    @Test
    @DisplayName("Basarili rezervasyon reservedStock'u artirir")
    void rezervasyon_basarili() {
        var urun = VedatProduct.builder()
                .id(1L).name("X").price(BigDecimal.TEN)
                .stockQuantity(20).reservedStock(0).active(true).deleted(false)
                .build();
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(urun));
        lenient().when(productRepository.save(any())).thenReturn(urun);

        var req = new VedatStockReservationRequest(99L,
                List.of(new VedatStockReservationRequest.Kalem(1L, 3)));

        stockService.rezervasyonAl(req);

        assertThat(urun.getReservedStock()).isEqualTo(3);
        assertThat(urun.satilabilirStok()).isEqualTo(17);
        verify(productRepository).save(urun);
    }

    @Test
    @DisplayName("Rezervasyon serbest birakma reservedStock'u dusurur")
    void rezervasyon_release() {
        var urun = VedatProduct.builder()
                .id(1L).stockQuantity(20).reservedStock(5).active(true).deleted(false)
                .build();
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(urun));

        var req = new VedatStockReservationRequest(99L,
                List.of(new VedatStockReservationRequest.Kalem(1L, 3)));

        stockService.rezervasyonuSerbestBirak(req);

        assertThat(urun.getReservedStock()).isEqualTo(2);
        assertThat(urun.getStockQuantity()).isEqualTo(20);
    }

    @Test
    @DisplayName("Rezervasyon commit hem reserved hem stockQuantity dusurur")
    void rezervasyon_commit() {
        var urun = VedatProduct.builder()
                .id(1L).stockQuantity(20).reservedStock(5).active(true).deleted(false)
                .build();
        when(productRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(urun));

        var req = new VedatStockReservationRequest(99L,
                List.of(new VedatStockReservationRequest.Kalem(1L, 3)));

        stockService.rezervasyonuSatisaCevir(req);

        assertThat(urun.getReservedStock()).isEqualTo(2);
        assertThat(urun.getStockQuantity()).isEqualTo(17);
    }
}
