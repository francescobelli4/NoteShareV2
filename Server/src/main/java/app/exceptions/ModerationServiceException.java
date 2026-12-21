package app.exceptions;

import errors.ModerationError;

public class ModerationServiceException extends ServiceException {

    private final transient ModerationError moderationError;

    public ModerationServiceException(ModerationError moderationError) {
        this.moderationError = moderationError;
        super(moderationError);
    }

    public ModerationError getModerationError() {
        return moderationError;
    }
}
