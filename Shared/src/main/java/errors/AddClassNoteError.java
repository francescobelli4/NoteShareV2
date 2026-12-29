package errors;

public enum AddClassNoteError implements ClassError {
    NAME_NULL,
    NAME_NOT_VALID,
    NAME_TOO_SHORT,
    NAME_TOO_LONG,
    NO_CLASS_SELECTED,
    COULD_NOT_READ_FILE,
    FILE_TOO_LARGE,
    FILE_NON_VALID,
    FILE_NOT_A_PDF
}
