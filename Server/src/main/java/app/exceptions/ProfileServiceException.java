package app.exceptions;

import errors.ProfileError;

/**
 * This exception is thrown whenever there is a problem with a login or a register
 */
public class ProfileServiceException extends ServiceException {

    private final transient ProfileError profileError;

    public ProfileServiceException(ProfileError profileError) {
        this.profileError = profileError;
        super(profileError);
    }

    public ProfileError getProfileError() {
        return profileError;
    }
}
