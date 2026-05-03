package tr.com.vedatayaz.ecommerce.inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Vedat Inventory Service. Tum stok hareketlerinin audit log'unu tutar.
 * Order/Payment event'lerini RabbitMQ uzerinden dinler ve InventoryTransaction
 * kayitlari olusturur. Admin gorunumu icin transaction history endpoint'i saglar.
 */
@SpringBootApplication
@EnableDiscoveryClient
public class VedatInventoryServiceApplication {

    public static void main(String[] vedatArgs) {
        SpringApplication.run(VedatInventoryServiceApplication.class, vedatArgs);
    }
}
