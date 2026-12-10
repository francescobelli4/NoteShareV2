package app.exceptions;

import errors.StoreError;

public class StoreException extends RuntimeException {

    private final transient StoreError storeError;

    public StoreException(StoreError storeError) {
        super(storeError.toString());
        this.storeError = storeError;
    }

    public StoreError getStoreError() {
        return storeError;
    }
}
