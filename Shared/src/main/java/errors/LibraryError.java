package errors;

public enum LibraryError implements ErrorCode {
    NAME_EMPTY,
    NAME_TOO_LONG,
    FOLDER_ALREADY_EXISTS,
    NOTE_ALREADY_EXISTS,
    NAME_NOT_VALID,
    PASTE_IN_SAME_OR_DESCENDANT,
    NOT_A_BOUGHT_NOTE,
    NOT_A_NOTE,
    COULD_NOT_GET_FILE
}
