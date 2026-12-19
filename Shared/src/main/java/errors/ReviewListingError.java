package errors;

public enum ReviewListingError implements StoreError {
    REVIEW_VALUE_NULL,
    FAILED_PARSING_VALUE,
    REVIEW_TOO_HIGH,
    REVIEW_TOO_LOW,
    NOT_A_BOUGHT_NOTE
}
