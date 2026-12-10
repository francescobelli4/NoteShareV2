package app.exceptions;

import errors.StoreError;

/**
 * This exception is thrown whenever there is a problem with a login or a register
 */
public class StoreServiceException extends ServiceException {

    private final transient StoreError storeError;

    public StoreServiceException(StoreError storeError) {
        this.storeError = storeError;
        super(storeError);
    }

    public StoreError getStoreError() {
        return storeError;
    }
}
