package errors;

public enum CreateClassError implements ClassError {
    NAME_NULL,
    NAME_NOT_VALID,
    NAME_TOO_SHORT,
    NAME_TOO_LONG
}
