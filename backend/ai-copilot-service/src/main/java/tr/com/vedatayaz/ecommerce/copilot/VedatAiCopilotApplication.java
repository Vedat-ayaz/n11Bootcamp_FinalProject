package tr.com.vedatayaz.ecommerce.copilot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Vedat AI Incident Copilot — Mikroservis hata analizi için rule-based tanı motoru.
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableScheduling
public class VedatAiCopilotApplication {
    public static void main(String[] args) {
        SpringApplication.run(VedatAiCopilotApplication.class, args);
    }
}
