package tr.com.vedatayaz.ecommerce.product.product;

import tr.com.vedatayaz.ecommerce.product.product.dto.VedatStockReservationRequest;

public interface VedatStockService {

    /**
     * Vedat: bir siparise ait tum kalemler icin stok rezervasyonu yapar.
     * Atomik (tek transaction). Bir kalem yetersizse hicbir kalem rezerve edilmez.
     */
    void rezervasyonAl(VedatStockReservationRequest request);

    /**
     * Odeme basariliysa cagrilir. Reserved stoktan dusulur, gercek stok da azalir.
     */
    void rezervasyonuSatisaCevir(VedatStockReservationRequest request);

    /**
     * Odeme basarisiz veya iptal durumunda cagrilir. Reserved stok geri birakilir,
     * gercek stok degismez.
     */
    void rezervasyonuSerbestBirak(VedatStockReservationRequest request);

    /**
     * Admin tarafindan manuel stok set'i.
     */
    void manuelStokGuncelle(Long productId, int yeniMiktar, String aciklama);
}
