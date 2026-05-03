package tr.com.vedatayaz.ecommerce.payment.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.HtmlUtils;
import tr.com.vedatayaz.ecommerce.common.dto.VedatApiResponse;
import tr.com.vedatayaz.ecommerce.payment.dto.VedatPaymentRequest;
import tr.com.vedatayaz.ecommerce.payment.dto.VedatPaymentResponse;
import tr.com.vedatayaz.ecommerce.payment.dto.VedatSavedPaymentCardResponse;
import tr.com.vedatayaz.ecommerce.payment.security.VedatGatewayUser;
import tr.com.vedatayaz.ecommerce.payment.service.VedatPaymentService;

import java.util.List;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
@Tag(name = "Payment")
public class VedatPaymentController {

    private final VedatPaymentService paymentService;

    @PostMapping("/initiate")
    @Operation(summary = "Ödeme başlat (Iyzico 3DS)")
    public ResponseEntity<VedatApiResponse<VedatPaymentResponse>> odemeBaslat(
            @AuthenticationPrincipal VedatGatewayUser user,
            @Valid @RequestBody VedatPaymentRequest request) {
        var response = paymentService.odemeBaslat(user.userId(), user.email(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(VedatApiResponse.ok(response, "Ödeme başlatıldı"));
    }

    /**
     * 3DS Callback endpoint from Iyzico.
     * IMPORTANT: This endpoint receives POST/GET requests directly from Iyzico servers after 3DS authentication.
     * It must be publicly accessible and match the callbackUrl configured during payment initialization.
     * Returns HTML that communicates payment result back to frontend via postMessage.
     * 
     * Flow:
     * 1. Frontend initiates payment -> Backend sends payment to Iyzico with callback URL
     * 2. Frontend displays 3DS authentication page in iframe
     * 3. After bank verification, Iyzico POSTs to this endpoint
     * 4. This endpoint validates with Iyzico and returns status HTML
     * 5. HTML postMessage sends result to parent window
     * 6. Frontend polling sees updated payment status and redirects user
     */
    @RequestMapping(value = "/callback/{paymentCallbackToken}", method = {RequestMethod.GET, RequestMethod.POST}, produces = MediaType.TEXT_HTML_VALUE)
    @Operation(summary = "Iyzico 3DS callback - Public endpoint, no auth required")
    public ResponseEntity<String> callback3DS(
            @PathVariable("paymentCallbackToken") String callbackToken,
            @RequestParam(value = "token", required = false) String iyzicoToken,
            @RequestParam(value = "paymentId", required = false) String iyzicoPaymentId,
            @RequestParam(value = "conversationData", required = false) String conversationData,
            @RequestParam(value = "mdStatus", required = false) String mdStatus,
            @RequestParam(value = "status", required = false) String status) {
        var response = paymentService.callback3DS(callbackToken, iyzicoToken, iyzicoPaymentId, conversationData, mdStatus, status);
        return ResponseEntity.ok(odemeSonucHtml(response));
    }

    @GetMapping(value = "/3ds/{token}", produces = MediaType.TEXT_HTML_VALUE)
    @Operation(summary = "Iyzico 3DS sayfasını getir")
    public ResponseEntity<String> get3DSHtml(@PathVariable String token) {
        return ResponseEntity.ok(paymentService.get3DSHtml(token));
    }

    @GetMapping("/order/{orderNumber}")
    @Operation(summary = "Siparişin ödemesini sorgula")
    public VedatApiResponse<VedatPaymentResponse> siparisBul(@PathVariable String orderNumber) {
        return VedatApiResponse.ok(paymentService.siparisBul(orderNumber));
    }

    @GetMapping("/my")
    @Operation(summary = "Ödeme geçmişim")
    public VedatApiResponse<List<VedatPaymentResponse>> odemeGecmisim(@AuthenticationPrincipal VedatGatewayUser user) {
        return VedatApiResponse.ok(paymentService.kullanicininOdemeleri(user.userId()));
    }

    @GetMapping("/cards")
    @Operation(summary = "Kayıtlı ödeme kartlarım")
    public VedatApiResponse<List<VedatSavedPaymentCardResponse>> kayitliKartlar(@AuthenticationPrincipal VedatGatewayUser user) {
        return VedatApiResponse.ok(paymentService.kayitliKartlar(user.userId()));
    }

    /** Vedat: BOLA – kullanici sadece kendi kartini silebilir. */
    @DeleteMapping("/cards/{cardId}")
    @Operation(summary = "Kayıtlı ödeme kartını sil")
    @PreAuthorize("@paymentPermissionService.canDeleteCard(#cardId, authentication)")
    public ResponseEntity<VedatApiResponse<Void>> kayitliKartSil(
            @AuthenticationPrincipal VedatGatewayUser user,
            @PathVariable Long cardId) {
        paymentService.kayitliKartSil(user.userId(), cardId);
        return ResponseEntity.ok(VedatApiResponse.ok(null, "Kart silindi"));
    }

    private String odemeSonucHtml(VedatPaymentResponse response) {
        var status = response.status().name();
        var orderNumber = response.orderNumber();
        var failureReason = response.failureReason() != null
                ? response.failureReason()
                : "";
        var success = "SUCCESS".equals(response.status().name());
        var title = success ? "Ödeme başarılı" : "Ödeme tamamlanamadı";
        var message = success
                ? "Sipariş sayfasına yönlendiriliyorsunuz."
                : "Ödeme tamamlanamadı. Sipariş sayfasına yönlendiriliyorsunuz.";

        return """
                <!doctype html>
                <html lang="tr">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1">
                    <title>%s</title>
                    <style>
                        body {
                            margin: 0;
                            min-height: 100vh;
                            display: grid;
                            place-items: center;
                            font-family: Inter, ui-sans-serif, system-ui, -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif;
                            background: #f8fafc;
                            color: #111827;
                        }
                        main {
                            width: min(420px, calc(100%% - 32px));
                            text-align: center;
                            border: 1px solid #e5e7eb;
                            border-radius: 12px;
                            background: white;
                            padding: 28px;
                            box-shadow: 0 12px 30px rgba(15, 23, 42, 0.08);
                        }
                        h1 { margin: 0 0 10px; font-size: 22px; }
                        p { margin: 0; color: #6b7280; line-height: 1.5; }
                    </style>
                </head>
                <body>
                    <main>
                        <h1>%s</h1>
                        <p>%s</p>
                    </main>
                    <script>
                        window.parent.postMessage({
                            type: 'VEDAT_PAYMENT_3DS_RESULT',
                            status: '%s',
                            orderNumber: '%s',
                            failureReason: '%s'
                        }, '*');
                    </script>
                </body>
                </html>
                """.formatted(
                        HtmlUtils.htmlEscape(title),
                        HtmlUtils.htmlEscape(title),
                        HtmlUtils.htmlEscape(message),
                        javascriptString(status),
                        javascriptString(orderNumber),
                        javascriptString(failureReason)
                );
    }

    private String javascriptString(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("'", "\\'")
                .replace("\r", "")
                .replace("\n", "\\n");
    }
}
