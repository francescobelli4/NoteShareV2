package errors;

public sealed interface StoreError extends ErrorCode permits CreateListingError, DeleteListingError, StoreServiceError { }
