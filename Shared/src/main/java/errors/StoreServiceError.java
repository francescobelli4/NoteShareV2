package errors;


public enum StoreServiceError implements StoreError {
    USER_NOT_LOGGED_IN,
    USER_CAN_NOT_SELL_NOTES,
    USER_CAN_NOT_UPLOAD_NOTES,
    PENDING_LISTING_ALREADY_EXISTS,
    FAILURE_SAVING_LISTING
}
