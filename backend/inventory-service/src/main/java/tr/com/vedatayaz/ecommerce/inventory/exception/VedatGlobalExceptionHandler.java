package tr.com.vedatayaz.ecommerce.inventory.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorResponse;
import tr.com.vedatayaz.ecommerce.common.exception.VedatBaseException;
import tr.com.vedatayaz.ecommerce.common.exception.VedatNotFoundException;

@Slf4j
@RestControllerAdvice
public class VedatGlobalExceptionHandler {

    @ExceptionHandler(VedatNotFoundException.class)
    public ResponseEntity<VedatErrorResponse> handleNotFound(VedatNotFoundException ex, HttpServletRequest req) {
        return cevap(HttpStatus.NOT_FOUND, ex, req);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<VedatErrorResponse> handleAccess(AccessDeniedException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                VedatErrorResponse.of(403, VedatErrorCode.UNAUTHORIZED_OPERATION,
                        "Yetkiniz yok", req.getRequestURI(), MDC.get("correlationId")));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<VedatErrorResponse> handleGeneric(Exception ex, HttpServletRequest req) {
        log.error("Vedat: yakalanmamis hata", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                VedatErrorResponse.of(500, VedatErrorCode.INTERNAL_SERVER_ERROR,
                        "Beklenmedik hata", req.getRequestURI(), MDC.get("correlationId")));
    }

    private ResponseEntity<VedatErrorResponse> cevap(HttpStatus s, VedatBaseException ex, HttpServletRequest req) {
        return ResponseEntity.status(s).body(
                VedatErrorResponse.of(s.value(), ex.getErrorCode(), ex.getMessage(),
                        req.getRequestURI(), MDC.get("correlationId")));
    }
}
