package errors;

public enum ModerationServiceError implements ModerationError {
    USER_NOT_LOGGED_IN,
    USER_NOT_FOUND,
    USER_CAN_NOT_QUERY_USERS,
    USER_CAN_NOT_EDIT_USERS,
    NOT_A_USER,
    TARGET_USER_IS_NOT_OFFLINE,
    ROLE_NOT_VALID,
    FAILED_UPDATING_ROLE
}
