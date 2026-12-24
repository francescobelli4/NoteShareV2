package app.exceptions;

import errors.ModerationError;

public class ModerationException extends RuntimeException {

    private final transient ModerationError moderationError;
    public ModerationException(ModerationError moderationError) {
        super(moderationError.toString());
        this.moderationError = moderationError;
    }

    public ModerationError getModerationError() {
        return moderationError;
    }
}
