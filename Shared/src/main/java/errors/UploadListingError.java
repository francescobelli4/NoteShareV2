package errors;

public enum UploadListingError implements StoreError {
    FILE_TOO_LARGE,
    FILE_NON_VALID,
    FILE_NOT_A_PDF
}
