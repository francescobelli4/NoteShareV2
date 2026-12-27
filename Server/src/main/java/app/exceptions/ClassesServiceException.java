package app.exceptions;

import errors.ClassError;
import errors.ModerationError;

public class ClassesServiceException extends ServiceException {

    private final transient ClassError classError;

    public ClassesServiceException(ClassError classError) {
        this.classError = classError;
        super(classError);
    }

    public ClassError getClassError() {
        return classError;
    }
}
