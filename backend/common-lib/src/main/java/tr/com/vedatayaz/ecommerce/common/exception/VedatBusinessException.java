package tr.com.vedatayaz.ecommerce.common.exception;

import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;

public class VedatBusinessException extends VedatBaseException {

    public VedatBusinessException(VedatErrorCode code, String message) {
        super(code, message);
    }

    public VedatBusinessException(VedatErrorCode code, String message, Throwable cause) {
        super(code, message, cause);
    }
}
