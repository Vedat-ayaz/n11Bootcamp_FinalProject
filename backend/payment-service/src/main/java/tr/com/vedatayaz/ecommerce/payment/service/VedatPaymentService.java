package tr.com.vedatayaz.ecommerce.payment.service;

import tr.com.vedatayaz.ecommerce.payment.dto.VedatPaymentRequest;
import tr.com.vedatayaz.ecommerce.payment.dto.VedatPaymentResponse;
import tr.com.vedatayaz.ecommerce.payment.dto.VedatSavedPaymentCardResponse;
import tr.com.vedatayaz.ecommerce.payment.entity.VedatPayment;

import java.util.List;

public interface VedatPaymentService {

    VedatPaymentResponse odemeBaslat(Long userId, String userEmail, VedatPaymentRequest request);

    VedatPaymentResponse callback3DS(String callbackToken, String iyzicoToken, String iyzicoPaymentId, String conversationData, String mdStatus, String status);

    String get3DSHtml(String token);

    VedatPaymentResponse siparisBul(String orderNumber);

    List<VedatPaymentResponse> kullanicininOdemeleri(Long userId);

    List<VedatSavedPaymentCardResponse> kayitliKartlar(Long userId);

    void kayitliKartSil(Long userId, Long cardId);
}
