package tr.com.vedatayaz.ecommerce.common.exception;

import lombok.Getter;
import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;

/**
 * Vedat: tum domain exception'larin base'i. SOLID-LSP icin
 * RuntimeException uzerinden tek hat kullaniyoruz.
 */
@Getter
public abstract class VedatBaseException extends RuntimeException {

    private final VedatErrorCode errorCode;

    protected VedatBaseException(VedatErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    protected VedatBaseException(VedatErrorCode errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public VedatErrorCode getErrorCode() {
        return this.errorCode;
    }
}
