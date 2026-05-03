package tr.com.vedatayaz.ecommerce.common.exception;

import tr.com.vedatayaz.ecommerce.common.error.VedatErrorCode;

public class VedatNotFoundException extends VedatBaseException {

    public VedatNotFoundException(VedatErrorCode code, String message) {
        super(code, message);
    }
}
