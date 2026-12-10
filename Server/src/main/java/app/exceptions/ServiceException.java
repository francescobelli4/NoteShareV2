package app.exceptions;

import errors.ErrorCode;

/**
 * This class is only used to reduce the complexity of MessageHandler.handleMessage and make SonarCloud happy :D
 */
public class ServiceException extends Exception {

    private final transient ErrorCode errorCode;

    public ServiceException(ErrorCode errorCode) {
        this.errorCode = errorCode;
        super(errorCode.toString());
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
