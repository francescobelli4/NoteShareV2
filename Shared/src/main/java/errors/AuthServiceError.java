package errors;

public enum AuthServiceError implements AuthError {
    USERNAME_TAKEN,
    INVALID_ROLE,
    USER_NOT_FOUND,
    WRONG_PASSWORD,
    PASSWORDS_DO_NOT_MATCH,
    USER_NOT_LOGGED_IN,
    USER_CAN_NOT_VIEW_ALL_USERS
}
