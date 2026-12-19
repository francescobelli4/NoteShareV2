package errors;

public enum CreateListingError implements StoreError {
    NAME_TOO_SHORT,
    NAME_TOO_LONG,
    NAME_NOT_VALID,
    PRICE_TOO_LOW,
    PRICE_TOO_HIGH,
    PRICE_NOT_VALID,
    NOT_A_NOTE,
    NOT_A_LOCAL_NOTE,
    COULD_NOT_READ_FILE
}
