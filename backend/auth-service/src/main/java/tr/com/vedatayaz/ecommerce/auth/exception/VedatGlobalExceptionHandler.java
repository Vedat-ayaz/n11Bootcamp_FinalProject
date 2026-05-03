package tr.com.vedatayaz.ecommerce.auth.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorResponse;
import tr.com.vedatayaz.ecommerce.common.exception.VedatAuthException;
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

    @ExceptionHandler(VedatAuthException.class)
    public ResponseEntity<VedatErrorResponse> handleAuth(VedatAuthException ex, HttpServletRequest req) {
        return cevapHazirla(HttpStatus.UNAUTHORIZED, ex, req);
    }

    @ExceptionHandler(VedatBusinessException.class)
    public ResponseEntity<VedatErrorResponse> handleBusiness(VedatBusinessException ex, HttpServletRequest req) {
        return cevapHazirla(HttpStatus.BAD_REQUEST, ex, req);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<VedatErrorResponse> handleBadCreds(BadCredentialsException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                VedatErrorResponse.of(401, VedatErrorCode.INVALID_CREDENTIALS,
                        "Email veya sifre hatali", req.getRequestURI(), MDC.get("correlationId"))
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<VedatErrorResponse> handleAccessDenied(AccessDeniedException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                VedatErrorResponse.of(403, VedatErrorCode.UNAUTHORIZED_OPERATION,
                        "Bu islem icin yetkiniz yok", req.getRequestURI(), MDC.get("correlationId"))
        );
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<VedatErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest req) {
        List<VedatErrorResponse.FieldErrorDetail> details = ex.getBindingResult().getFieldErrors().stream()
                .map(this::fieldErrorMap)
                .toList();

        VedatErrorResponse body = new VedatErrorResponse(
                Instant.now(), 400,
                VedatErrorCode.VALIDATION_ERROR.name(),
                "Girilen veriler dogrulamadan gecmedi",
                req.getRequestURI(),
                details,
                MDC.get("correlationId")
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<VedatErrorResponse> handleGeneric(Exception ex, HttpServletRequest req) {
        log.error("Vedat: yakalanmamis hata", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                VedatErrorResponse.of(500, VedatErrorCode.INTERNAL_SERVER_ERROR,
                        "Beklenmedik bir hata olustu", req.getRequestURI(), MDC.get("correlationId"))
        );
    }

    private ResponseEntity<VedatErrorResponse> cevapHazirla(HttpStatus status, VedatBaseException ex, HttpServletRequest req) {
        return ResponseEntity.status(status).body(
                VedatErrorResponse.of(status.value(), ex.getErrorCode(), ex.getMessage(),
                        req.getRequestURI(), MDC.get("correlationId"))
        );
    }

    private VedatErrorResponse.FieldErrorDetail fieldErrorMap(FieldError fe) {
        return new VedatErrorResponse.FieldErrorDetail(fe.getField(), fe.getDefaultMessage());
    }
}
