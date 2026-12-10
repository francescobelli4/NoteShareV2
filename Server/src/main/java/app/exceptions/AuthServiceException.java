package app.exceptions;

import errors.AuthError;

/**
 * This exception is thrown whenever there is a problem with a login or a register
 */
public class AuthServiceException extends ServiceException {

    private final transient AuthError authError;

    public AuthServiceException(AuthError authError) {
        this.authError = authError;
        super(authError);
    }

    public AuthError getAuthError() {
        return authError;
    }
}
