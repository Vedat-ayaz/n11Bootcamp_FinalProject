package tr.com.vedatayaz.ecommerce.common.exception;

import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;

public class VedatAuthException extends VedatBaseException {

    public VedatAuthException(VedatErrorCode code, String message) {
        super(code, message);
    }
}
