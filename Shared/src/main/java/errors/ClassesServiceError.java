package errors;

public enum ClassesServiceError implements ClassError {
    USER_NOT_LOGGED_IN,
    USER_CAN_NOT_CREATE_CLASSES,
    USER_CAN_NOT_MANAGE_CLASSES,
    FAILED_CREATING_CLASS,
    FAILED_DELETING_CLASS,
    CLASS_NOT_FOUND,
    USER_IS_NOT_OWNER
}
