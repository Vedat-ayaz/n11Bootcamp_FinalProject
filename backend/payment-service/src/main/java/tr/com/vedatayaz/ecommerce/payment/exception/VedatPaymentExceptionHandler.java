package tr.com.vedatayaz.ecommerce.payment.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorResponse;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;
import tr.com.vedatayaz.ecommerce.common.exception.VedatNotFoundException;

import java.time.Instant;
import java.util.List;

@RestControllerAdvice
@Slf4j
public class VedatPaymentExceptionHandler {

    @ExceptionHandler(VedatNotFoundException.class)
    public ResponseEntity<VedatErrorResponse> bulunamadi(VedatNotFoundException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(VedatErrorResponse.of(HttpStatus.NOT_FOUND.value(), ex.getErrorCode(), ex.getMessage(), req.getRequestURI(), null));
    }

    @ExceptionHandler(VedatBusinessException.class)
    public ResponseEntity<VedatErrorResponse> isHatasi(VedatBusinessException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(VedatErrorResponse.of(HttpStatus.UNPROCESSABLE_ENTITY.value(), ex.getErrorCode(), ex.getMessage(), req.getRequestURI(), null));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<VedatErrorResponse> erisimEngellendi(HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(VedatErrorResponse.of(HttpStatus.FORBIDDEN.value(), VedatErrorCode.UNAUTHORIZED_OPERATION, "Erişim engellendi", req.getRequestURI(), null));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<VedatErrorResponse> dogrulamaHatasi(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<VedatErrorResponse.FieldErrorDetail> detaylar = ex.getBindingResult().getFieldErrors().stream()
                .map(f -> new VedatErrorResponse.FieldErrorDetail(f.getField(),
                        f.getDefaultMessage() != null ? f.getDefaultMessage() : "Geçersiz"))
                .toList();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new VedatErrorResponse(Instant.now(), HttpStatus.BAD_REQUEST.value(),
                        VedatErrorCode.VALIDATION_ERROR.name(), "Doğrulama hatası", req.getRequestURI(), detaylar, null));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<VedatErrorResponse> genelHata(Exception ex, HttpServletRequest req) {
        log.error("Beklenmeyen ödeme hatası: {}", ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(VedatErrorResponse.of(HttpStatus.INTERNAL_SERVER_ERROR.value(), VedatErrorCode.INTERNAL_SERVER_ERROR,
                        "Sunucu hatası", req.getRequestURI(), null));
    }
}
