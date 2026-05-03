package tr.com.vedatayaz.ecommerce.product.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorResponse;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBaseException;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBusinessException;
import tr.com.vedatayaz.ecommerce.common.exception.VedatNotFoundException;

import java.time.Instant;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class VedatGlobalExceptionHandler {

    @ExceptionHandler(VedatNotFoundException.class)
    public ResponseEntity<VedatErrorResponse> handleNotFound(VedatNotFoundException ex, HttpServletRequest req) {
        return cevapHazirla(HttpStatus.NOT_FOUND, ex, req);
    }

    @ExceptionHandler(VedatBusinessException.class)
    public ResponseEntity<VedatErrorResponse> handleBusiness(VedatBusinessException ex, HttpServletRequest req) {
        return cevapHazirla(HttpStatus.BAD_REQUEST, ex, req);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<VedatErrorResponse> handleAccess(AccessDeniedException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                VedatErrorResponse.of(403, VedatErrorCode.UNAUTHORIZED_OPERATION,
                        "Bu islem icin yetkiniz yok", req.getRequestURI(), MDC.get("correlationId")));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<VedatErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<VedatErrorResponse.FieldErrorDetail> details = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> new VedatErrorResponse.FieldErrorDetail(fe.getField(), fe.getDefaultMessage()))
                .toList();

        VedatErrorResponse body = new VedatErrorResponse(
                Instant.now(), 400,
                VedatErrorCode.VALIDATION_ERROR.name(),
                "Girilen veriler dogrulamadan gecmedi",
                req.getRequestURI(),
                details,
                MDC.get("correlationId"));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<VedatErrorResponse> handleGeneric(Exception ex, HttpServletRequest req) {
        log.error("Vedat: yakalanmamis hata", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                VedatErrorResponse.of(500, VedatErrorCode.INTERNAL_SERVER_ERROR,
                        "Beklenmedik bir hata olustu", req.getRequestURI(), MDC.get("correlationId")));
    }

    private ResponseEntity<VedatErrorResponse> cevapHazirla(HttpStatus s, VedatBaseException ex, HttpServletRequest req) {
        return ResponseEntity.status(s).body(
                VedatErrorResponse.of(s.value(), ex.getErrorCode(), ex.getMessage(),
                        req.getRequestURI(), MDC.get("correlationId")));
    }
}
